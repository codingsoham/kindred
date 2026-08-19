package com.example.kindred.domain.usecase.hotspot

import com.example.kindred.domain.model.AnonProfile
import com.example.kindred.domain.repository.AuthRepository
import com.example.kindred.domain.repository.HotspotRepository
import javax.inject.Inject

class JoinHotspotUseCase @Inject constructor(
    private val hotspotRepository: HotspotRepository,
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(hotspotId: String, profile: AnonProfile): Result<Unit>{
        val uid = authRepository.getCurrentUserId()
            ?: return Result.failure(Exception("User not logged in"))

        return hotspotRepository.joinHotspot(hotspotId, uid, profile)    }
}