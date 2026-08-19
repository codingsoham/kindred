package com.example.kindred.presentation.map

sealed class MapSideEffect {
    data class ShowError(val message: String) : MapSideEffect()
}