package com.example.kindred.presentation.hotspot

import com.google.android.gms.maps.model.LatLng

sealed class CreateHotspotIntent {
    data class SetCenter(val latLng: LatLng) : CreateHotspotIntent()
    data class SetRadius(val meters: Int) : CreateHotspotIntent()
    data class SetName(val name: String) : CreateHotspotIntent()
    data class SetCategory(val category: String) : CreateHotspotIntent()
    data class SetType(val type: String) : CreateHotspotIntent()
    data class SetExpiryHours(val hours: Int) : CreateHotspotIntent()
    data object Submit : CreateHotspotIntent()
}