const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_rk_001";
const BOB_UID = "bob_rk_002";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated user: denied all reads and writes on profiles and projects", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("projects").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      callsign: "Rogue",
      division: "BIOME_ARCHITECT",
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Owner: valid Kotlin-aligned UserProfile create and partial update succeed", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      callsign: "RK-Commander",
      division: "BIOME_ARCHITECT",
      email: "operator@rktech.io",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      callsign: "RK-Lead",
      division: "ORBITAL_TELEMETRY",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field / immutable createdAt overwrite
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Owner: valid EarthcraftProject create, partial update, status toggle, and list succeed", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("projects")
      .doc("proj_1")
      .set({
        userId: ALICE_UID,
        title: "Aurora Hydro-Dome",
        sector: "SECTOR-7G • 34.05N",
        biomeType: "HYDRO_ARRAY",
        elevationMeters: 420,
        hydrationPercent: 86,
        carbonOffsetTons: 12400,
        status: "SIMULATING",
        notes: "Primary water reclamation grid",
        createdAt: now,
        updatedAt: now,
      })
  );

  // List matches repository query: users/{uid}/projects
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("projects").get()
  );

  // Status update action
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("projects")
      .doc("proj_1")
      .update({
        status: "DEPLOYED",
        updatedAt: new Date(Date.now() - 1000),
      })
  );

  // Reject @DocumentId "id" inside payload or out-of-range metrics
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("projects")
      .doc("proj_2")
      .set({
        id: "proj_2",
        userId: ALICE_UID,
        title: "Invalid ID Field",
        sector: "SECTOR-1A",
        biomeType: "TERRARIUM",
        elevationMeters: 100,
        hydrationPercent: 50,
        carbonOffsetTons: 500,
        status: "ACTIVE",
        createdAt: now,
        updatedAt: now,
      })
  );
});

test("Cross-user isolation: Bob cannot read or mutate Alice profile or projects", async () => {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const adminDb = context.firestore();
    const now = new Date(Date.now() - 5000);
    await adminDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      callsign: "Alice-RK",
      division: "GEO_ANALYST",
      createdAt: now,
      updatedAt: now,
    });
    await adminDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("projects")
      .doc("alice_proj")
      .set({
        userId: ALICE_UID,
        title: "Alice Canopy",
        sector: "SECTOR-2B",
        biomeType: "SOLAR_CANOPY",
        elevationMeters: 300,
        hydrationPercent: 60,
        carbonOffsetTons: 4000,
        status: "ACTIVE",
        createdAt: now,
        updatedAt: now,
      });
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("projects").get()
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("projects")
      .doc("alice_proj")
      .update({
        status: "DEPLOYED",
        updatedAt: new Date(Date.now() - 1000),
      })
  );
});
