package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class OperatorDivision(val label: String, val code: String) {
  BIOME_ARCHITECT("Biome Architect", "DIV-01"),
  HYDRO_GRID_LEAD("Hydro-Grid Lead", "DIV-02"),
  GEO_ANALYST("Geo-Terrain Analyst", "DIV-03"),
  ORBITAL_TELEMETRY("Orbital Telemetry", "DIV-04");

  companion object {
    fun fromRaw(raw: String?): OperatorDivision =
      entries.firstOrNull { it.name == raw } ?: BIOME_ARCHITECT
  }
}

enum class BiomeType(
  val label: String,
  val baseYieldScore: Int,
  val summary: String,
) {
  TERRARIUM("Bio-Terrarium", 84, "Closed-loop atmospheric & botanical dome"),
  HYDRO_ARRAY("Hydro-Array", 91, "Desalination & precision watershed grid"),
  SOLAR_CANOPY("Solar Canopy", 88, "Photovoltaic microclimate shelter"),
  ALPINE_DOME("Alpine Dome", 79, "High-altitude permafrost stabilizer"),
  OCEAN_REEF("Ocean Reef", 93, "Tidal carbon sink & marine sanctuary");

  companion object {
    fun fromRaw(raw: String?): BiomeType =
      entries.firstOrNull { it.name == raw } ?: TERRARIUM
  }
}

enum class ProjectStatus(val label: String) {
  SIMULATING("Simulating"),
  ACTIVE("Active"),
  DEPLOYED("Deployed");

  companion object {
    fun fromRaw(raw: String?): ProjectStatus =
      entries.firstOrNull { it.name == raw } ?: SIMULATING
  }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
  @DocumentId val id: String = "",
  val userId: String = "",
  val callsign: String = "",
  val division: String = OperatorDivision.BIOME_ARCHITECT.name,
  val email: String? = null,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  fun resolvedDivision(): OperatorDivision = OperatorDivision.fromRaw(division)
}

@Keep
@IgnoreExtraProperties
data class EarthcraftProject(
  @DocumentId val id: String = "",
  val userId: String = "",
  val title: String = "",
  val sector: String = "",
  val biomeType: String = BiomeType.TERRARIUM.name,
  val elevationMeters: Long = 0L,
  val hydrationPercent: Long = 0L,
  val carbonOffsetTons: Long = 0L,
  val status: String = ProjectStatus.SIMULATING.name,
  val notes: String? = null,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  fun resolvedBiome(): BiomeType = BiomeType.fromRaw(biomeType)

  fun resolvedStatus(): ProjectStatus = ProjectStatus.fromRaw(status)

  fun craftFeasibilityScore(): Int {
    val biomeBonus = resolvedBiome().baseYieldScore
    val hydrationFactor = (hydrationPercent.coerceIn(0L, 100L) * 0.2f).toInt()
    val carbonFactor = ((carbonOffsetTons.coerceIn(0L, 50000L) / 5000f) * 2f).toInt()
    return ((biomeBonus * 0.72f) + hydrationFactor + carbonFactor).toInt().coerceIn(45, 99)
  }
}

data class RegistrationDraft(
  val callsign: String = "",
  val division: OperatorDivision = OperatorDivision.BIOME_ARCHITECT,
  val isRegistrationFlow: Boolean = false,
)
