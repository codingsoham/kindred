package com.example.kindred.presentation.hotspot

import androidx.lifecycle.ViewModel
import com.example.kindred.domain.model.Hotspot
import com.example.kindred.domain.usecase.hotspot.CreateHotspotUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import org.orbitmvi.orbit.ContainerHost
import org.orbitmvi.orbit.viewmodel.container
import javax.inject.Inject

@HiltViewModel
class CreateHotspotViewModel @Inject constructor(
    private val createHotspotUseCase: CreateHotspotUseCase
) : ContainerHost<CreateHotspotUiState, CreateHotspotSideEffect>, ViewModel() {
    override val container = container<CreateHotspotUiState, CreateHotspotSideEffect>(CreateHotspotUiState())

    fun onIntent(intent: CreateHotspotIntent) {
        when (intent) {
            is CreateHotspotIntent.SetCenter -> intent {
                reduce { state.copy(center = intent.latLng, centerError = null) }
            }
            is CreateHotspotIntent.SetRadius -> intent {
                reduce { state.copy(radiusMeters = intent.meters) }
            }
            is CreateHotspotIntent.SetName -> intent {
                reduce { state.copy(name = intent.name, nameError = null) }
            }
            is CreateHotspotIntent.SetCategory -> intent {
                reduce { state.copy(category = intent.category, categoryError = null) }
            }
            is CreateHotspotIntent.SetType -> intent {
                reduce { state.copy(type = intent.type) }
            }
            is CreateHotspotIntent.SetExpiryHours -> intent {
                reduce { state.copy(expiryHours = intent.hours) }
            }
            is CreateHotspotIntent.Submit -> submitHotspot()
        }
    }

    private fun submitHotspot() = intent {
        val currentState = state

        // Validate all fields and set inline errors
        val centerError = if (currentState.center == null) "Tap the map to place your hotspot" else null
        val nameError = when {
            currentState.name.isBlank() -> "Name cannot be empty"
            currentState.name.length > 50 -> "Name must be 50 characters or less"
            else -> null
        }
        val categoryError = if (currentState.category.isBlank()) "Pick a category" else null

        // If any validation failed, set the errors and stop
        if (centerError != null || nameError != null || categoryError != null) {
            reduce {
                state.copy(
                    centerError = centerError,
                    nameError = nameError,
                    categoryError = categoryError
                )
            }
            // Also post the first error as a snackbar for visibility
            val firstError = centerError ?: nameError ?: categoryError ?: ""
            postSideEffect(CreateHotspotSideEffect.ShowError(firstError))
            return@intent
        }

        reduce { state.copy(isCreating = true, error = null) }

        val expiresAt = if (currentState.type == "temporary") {
            System.currentTimeMillis() + (currentState.expiryHours * 60 * 60 * 1000L)
        } else {
            null
        }

        val hotspot = Hotspot(
            id = "",
            name = currentState.name,
            category = currentState.category,
            createdBy = "",
            latitude = currentState.center!!.latitude,
            longitude = currentState.center.longitude,
            geohash = "",
            radiusMeters = currentState.radiusMeters,
            expiresAt = expiresAt,
            memberCount = 0,
            type = currentState.type
        )

        val result = createHotspotUseCase(hotspot)
        result.onSuccess { id ->
            reduce { state.copy(isCreating = false) }
            postSideEffect(CreateHotspotSideEffect.HotspotCreated(id))
        }.onFailure { error ->
            reduce { state.copy(isCreating = false, error = error.message) }
            postSideEffect(CreateHotspotSideEffect.ShowError(error.message ?: "Failed to create hotspot"))
        }
    }
}