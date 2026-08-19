package com.example.kindred.presentation.hotspot

import com.google.android.gms.maps.model.LatLng


data class CreateHotspotUiState(
    val center: LatLng? = null,
    val radiusMeters: Int = 100,
    val name: String = "",
    val category: String = "",
    val type: String = "temporary",
    val expiryHours: Int = 3,
    val isCreating: Boolean = false,
    val error: String? = null,

    // Inline validation errors
    val nameError: String? = null,
    val categoryError: String? = null,
    val centerError: String? = null
) {
    val isFormValid: Boolean
        get() = center != null &&
                name.isNotBlank() && name.length <= 50 &&
                category.isNotBlank() &&
                radiusMeters in 50..500
}
