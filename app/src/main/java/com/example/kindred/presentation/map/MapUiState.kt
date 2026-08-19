package com.example.kindred.presentation.map

import com.example.kindred.domain.model.Hotspot
import com.example.kindred.domain.model.HotspotCategory
import com.google.android.gms.maps.model.LatLng

data class MapUiState(
    val userLocation: LatLng? = null,
    val hotspots: List<Hotspot> = emptyList(),
    val isLoading: Boolean = true,
    
    // UI State
    val hasLocationPermission: Boolean = false,
    val isGpsEnabled: Boolean = true,
    val selectedCategory: String? = null,
    val selectedHotspotId: String? = null,
    val searchRadiusKm: Double = 5.0,
    
    // Static / Domain data
    val categories: List<HotspotCategory> = emptyList()
)
