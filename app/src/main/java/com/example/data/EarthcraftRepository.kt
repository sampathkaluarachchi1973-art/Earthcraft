package com.example.data

import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class EarthcraftRepository(
  private val db: FirebaseFirestore,
  private val auth: FirebaseAuth = Firebase.auth,
) {
  private fun requireUserId(): String =
    auth.currentUser?.uid
      ?: throw IllegalStateException("User must be signed in with Google before accessing EARTHCRAFT cloud data.")

  fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
    if (userId.isBlank()) {
      emit(null)
      return@flow
    }
    val path = "users/$userId"
    emitAll(
      db.collection("users")
        .document(userId)
        .snapshots()
        .map { snapshot ->
          if (snapshot.exists()) {
            snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
          } else {
            null
          }
        }
        .catch { error ->
          val firestoreError =
            generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val exceptionToLog = firestoreError ?: (error as? Exception)
          if (exceptionToLog != null && auth.currentUser?.uid == userId) {
            handleFirestoreError(exceptionToLog, OperationType.GET, path)
          }
          throw error
        }
    )
  }

  fun observeProjects(userId: String): Flow<List<EarthcraftProject>> = flow {
    if (userId.isBlank()) {
      emit(emptyList())
      return@flow
    }
    val path = "users/$userId/projects"
    emitAll(
      db.collection("users")
        .document(userId)
        .collection("projects")
        .orderBy("updatedAt", Query.Direction.DESCENDING)
        .snapshots()
        .map { querySnapshot ->
          querySnapshot.toObjects(
            EarthcraftProject::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
          )
        }
        .catch { error ->
          val firestoreError =
            generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val exceptionToLog = firestoreError ?: (error as? Exception)
          if (exceptionToLog != null && auth.currentUser?.uid == userId) {
            handleFirestoreError(exceptionToLog, OperationType.LIST, path)
          }
          throw error
        }
    )
  }

  suspend fun ensureProfileInitialized(
    userId: String,
    draft: RegistrationDraft,
    fallbackDisplayName: String?,
    email: String?,
  ): Result<Unit> {
    val path = "users/$userId"
    return try {
      val uid = requireUserId()
      check(uid == userId) { "Signed-in user mismatch." }
      val docRef = db.collection("users").document(uid)
      val existing = docRef.get().await()
      val sanitizedEmail = email?.take(120)?.takeIf { it.isNotBlank() }

      if (!existing.exists()) {
        val rawCallsign =
          draft.callsign.trim().ifBlank {
            fallbackDisplayName?.trim()?.take(36)?.ifBlank { "RK-Operator" } ?: "RK-Operator"
          }
        val finalCallsign =
          if (rawCallsign.length < 2) "${rawCallsign}RK" else rawCallsign.take(40)

        val payload =
          mapOf(
            "userId" to uid,
            "callsign" to finalCallsign,
            "division" to draft.division.name,
            "email" to sanitizedEmail,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
          ).filterValues { it != null }
        docRef.set(payload).await()
        seedStarterBlueprintsIfEmpty(uid)
      } else if (draft.isRegistrationFlow && draft.callsign.trim().length >= 2) {
        val updatePayload =
          mapOf(
            "callsign" to draft.callsign.trim().take(40),
            "division" to draft.division.name,
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        docRef.update(updatePayload).await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, path)
      Result.failure(e)
    }
  }

  private suspend fun seedStarterBlueprintsIfEmpty(uid: String) {
    val projectsCollection = db.collection("users").document(uid).collection("projects")
    val existing = projectsCollection.limit(1).get().await()
    if (!existing.isEmpty) return

    val starters = listOf(
      mapOf(
        "userId" to uid,
        "title" to "Aether Hydro-Array Alpha",
        "sector" to "SECTOR-7G • 34.05°N",
        "biomeType" to BiomeType.HYDRO_ARRAY.name,
        "elevationMeters" to 420L,
        "hydrationPercent" to 88L,
        "carbonOffsetTons" to 14200L,
        "status" to ProjectStatus.ACTIVE.name,
        "notes" to "Closed-loop coastal desalination and aquifer recharge grid engineered on RK Core.",
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
      ),
      mapOf(
        "userId" to uid,
        "title" to "Pacific Kelp & Reef Sink",
        "sector" to "SECTOR-2M • 18.42°S",
        "biomeType" to BiomeType.OCEAN_REEF.name,
        "elevationMeters" to 15L,
        "hydrationPercent" to 98L,
        "carbonOffsetTons" to 22800L,
        "status" to ProjectStatus.DEPLOYED.name,
        "notes" to "Autonomous marine mineral reef capturing atmospheric carbon across deep shelf currents.",
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
      ),
    )

    starters.forEach { payload ->
      projectsCollection.document().set(payload).await()
    }
  }

  suspend fun updateUserProfile(
    userId: String,
    callsign: String,
    division: OperatorDivision,
  ): Result<Unit> {
    val path = "users/$userId"
    return try {
      val uid = requireUserId()
      check(uid == userId) { "Signed-in user mismatch." }
      val trimmed = callsign.trim()
      require(trimmed.length in 2..40) { "Callsign must be between 2 and 40 characters." }
      db.collection("users")
        .document(uid)
        .update(
          mapOf(
            "callsign" to trimmed,
            "division" to division.name,
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        )
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  suspend fun saveProject(
    userId: String,
    projectId: String?,
    title: String,
    sector: String,
    biomeType: BiomeType,
    elevationMeters: Int,
    hydrationPercent: Int,
    carbonOffsetTons: Int,
    status: ProjectStatus,
    notes: String?,
  ): Result<Unit> {
    val cleanTitle = title.trim()
    val cleanSector = sector.trim()
    val cleanNotes = notes?.trim()?.take(300)?.takeIf { it.isNotBlank() }
    var docPath = "users/$userId/projects"
    return try {
      val uid = requireUserId()
      check(uid == userId) { "Signed-in user mismatch." }
      require(cleanTitle.length in 2..60) { "Blueprint title must be 2–60 characters." }
      require(cleanSector.length in 2..40) { "Sector coordinates must be 2–40 characters." }
      val safeElevation = elevationMeters.coerceIn(0, 9000).toLong()
      val safeHydration = hydrationPercent.coerceIn(0, 100).toLong()
      val safeCarbon = carbonOffsetTons.coerceIn(0, 50000).toLong()

      val collection = db.collection("users").document(uid).collection("projects")
      if (projectId.isNullOrBlank()) {
        val docRef = collection.document()
        docPath = docRef.path
        val payload =
          mapOf(
            "userId" to uid,
            "title" to cleanTitle,
            "sector" to cleanSector,
            "biomeType" to biomeType.name,
            "elevationMeters" to safeElevation,
            "hydrationPercent" to safeHydration,
            "carbonOffsetTons" to safeCarbon,
            "status" to status.name,
            "notes" to cleanNotes,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
          ).filterValues { it != null }
        docRef.set(payload).await()
      } else {
        val docRef = collection.document(projectId)
        docPath = docRef.path
        val updateMap = mutableMapOf<String, Any>(
          "title" to cleanTitle,
          "sector" to cleanSector,
          "biomeType" to biomeType.name,
          "elevationMeters" to safeElevation,
          "hydrationPercent" to safeHydration,
          "carbonOffsetTons" to safeCarbon,
          "status" to status.name,
          "updatedAt" to FieldValue.serverTimestamp(),
        )
        if (cleanNotes != null) {
          updateMap["notes"] = cleanNotes
        }
        docRef.update(updateMap).await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(
        e,
        if (projectId.isNullOrBlank()) OperationType.CREATE else OperationType.UPDATE,
        docPath,
      )
      Result.failure(e)
    }
  }

  suspend fun cycleProjectStatus(userId: String, project: EarthcraftProject): Result<Unit> {
    val nextStatus =
      when (project.resolvedStatus()) {
        ProjectStatus.SIMULATING -> ProjectStatus.ACTIVE
        ProjectStatus.ACTIVE -> ProjectStatus.DEPLOYED
        ProjectStatus.DEPLOYED -> ProjectStatus.SIMULATING
      }
    val docPath = "users/$userId/projects/${project.id}"
    return try {
      val uid = requireUserId()
      check(uid == userId) { "Signed-in user mismatch." }
      require(project.id.isNotBlank()) { "Project ID is required." }
      db.collection("users")
        .document(uid)
        .collection("projects")
        .document(project.id)
        .update(
          mapOf(
            "status" to nextStatus.name,
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        )
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun deleteProject(userId: String, projectId: String): Result<Unit> {
    val docPath = "users/$userId/projects/$projectId"
    return try {
      val uid = requireUserId()
      check(uid == userId) { "Signed-in user mismatch." }
      require(projectId.isNotBlank()) { "Project ID is required." }
      db.collection("users")
        .document(uid)
        .collection("projects")
        .document(projectId)
        .delete()
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, docPath)
      Result.failure(e)
    }
  }
}
