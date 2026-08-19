package com.example.kindred.presentation

import androidx.lifecycle.ViewModel
import com.example.kindred.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    val startDestination: String = if (authRepository.getCurrentUserId() != null) "map" else "auth"
}
