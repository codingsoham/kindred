package com.example.kindred.presentation.hotspot

sealed class CreateHotspotSideEffect {
    data class HotspotCreated(val id: String): CreateHotspotSideEffect()
    data class ShowError(val msg: String): CreateHotspotSideEffect()
    data class message(val msg: String): CreateHotspotSideEffect()
}