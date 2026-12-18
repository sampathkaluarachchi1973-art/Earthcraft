package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BiomeType
import com.example.data.EarthcraftProject
import com.example.data.EarthcraftRepository
import com.example.data.OperatorDivision
import com.example.data.ProjectStatus
import com.example.data.RegistrationDraft
import com.example.data.UserProfile
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface EarthcraftUiState {
  data object Loading : EarthcraftUiState

  data class Ready(
    val profile: UserProfile?,
    val projects: List<EarthcraftProject>,
  ) : EarthcraftUiState {
    val activeCount: Int
      get() = projects.count { it.resolvedStatus() == ProjectStatus.ACTIVE }

    val deployedCount: Int
      get() = projects.count { it.resolvedStatus() == ProjectStatus.DEPLOYED }

    val totalCarbonOffsetTons: Long
      get() = projects.sumOf { it.carbonOffsetTons }

    val averageHydration: Int
      get() =
        if (projects.isEmpty()) 0
        else projects.map { it.hydrationPercent }.average().toInt()

    val planetaryCraftIndex: Int
      get() =
        if (projects.isEmpty()) 78
        else projects.map { it.craftFeasibilityScore() }.average().toInt()
  }

  data class Error(val message: String) : EarthcraftUiState
}

class EarthcraftViewModel(
  private val repository: EarthcraftRepository,
  private val currentUserId: String,
  private val registrationDraft: RegistrationDraft,
  private val fallbackDisplayName: String?,
  private val userEmail: String?,
) : ViewModel() {

  private val _actionMessage = MutableStateFlow<String?>(null)
  val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

  private val _isSaving = MutableStateFlow(false)
  val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

  val uiState: StateFlow<EarthcraftUiState> =
    combine(
        repository.observeUserProfile(currentUserId),
        repository.observeProjects(currentUserId),
      ) { profile, projects ->
        EarthcraftUiState.Ready(profile = profile, projects = projects) as EarthcraftUiState
      }
      .catch { error ->
        val firestoreError =
          generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w(TAG, "Error observing EARTHCRAFT workspace", rootError)
        emit(
          EarthcraftUiState.Error(
            rootError.message ?: "Unable to synchronize EARTHCRAFT cloud telemetry."
          )
        )
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = EarthcraftUiState.Loading,
      )

  init {
    viewModelScope.launch {
      val result =
        repository.ensureProfileInitialized(
          userId = currentUserId,
          draft = registrationDraft,
          fallbackDisplayName = fallbackDisplayName,
          email = userEmail,
        )
      result.onFailure { err ->
        _actionMessage.value = err.message ?: "Failed to initialize operator profile."
      }
    }
  }

  fun clearMessage() {
    _actionMessage.value = null
  }

  fun saveProject(
    projectId: String?,
    title: String,
    sector: String,
    biomeType: BiomeType,
    elevationMeters: Int,
    hydrationPercent: Int,
    carbonOffsetTons: Int,
    status: ProjectStatus,
    notes: String?,
    onSaved: () -> Unit = {},
  ) {
    viewModelScope.launch {
      _isSaving.value = true
      val result =
        repository.saveProject(
          userId = currentUserId,
          projectId = projectId,
          title = title,
          sector = sector,
          biomeType = biomeType,
          elevationMeters = elevationMeters,
          hydrationPercent = hydrationPercent,
          carbonOffsetTons = carbonOffsetTons,
          status = status,
          notes = notes,
        )
      _isSaving.value = false
      result
        .onSuccess {
          _actionMessage.value =
            if (projectId == null) "Blueprint crafted and synced to RK Cloud."
            else "Blueprint updated on RK Cloud."
          onSaved()
        }
        .onFailure { err ->
          _actionMessage.value = err.message ?: "Could not save blueprint."
        }
    }
  }

  fun cycleProjectStatus(project: EarthcraftProject) {
    viewModelScope.launch {
      repository
        .cycleProjectStatus(currentUserId, project)
        .onSuccess {
          _actionMessage.value = "${project.title} status updated."
        }
        .onFailure { err ->
          _actionMessage.value = err.message ?: "Failed to update status."
        }
    }
  }

  fun deleteProject(project: EarthcraftProject) {
    viewModelScope.launch {
      repository
        .deleteProject(currentUserId, project.id)
        .onSuccess {
          _actionMessage.value = "${project.title} removed from Forge."
        }
        .onFailure { err ->
          _actionMessage.value = err.message ?: "Failed to delete blueprint."
        }
    }
  }

  fun updateOperatorProfile(
    callsign: String,
    division: OperatorDivision,
    onDone: () -> Unit = {},
  ) {
    viewModelScope.launch {
      _isSaving.value = true
      val result = repository.updateUserProfile(currentUserId, callsign, division)
      _isSaving.value = false
      result
        .onSuccess {
          _actionMessage.value = "Operator profile updated."
          onDone()
        }
        .onFailure { err ->
          _actionMessage.value = err.message ?: "Could not update profile."
        }
    }
  }

  private companion object {
    const val TAG = "EarthcraftVM"
    const val STOP_TIMEOUT_MILLIS = 5000L
  }
}
