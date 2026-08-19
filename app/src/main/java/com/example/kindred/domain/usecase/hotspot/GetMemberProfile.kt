package com.example.kindred.domain.usecase.hotspot

import com.example.kindred.domain.model.AnonProfile
import com.example.kindred.domain.repository.HotspotRepository
import javax.inject.Inject

class GetMemberProfile @Inject constructor(
    private val hotspotRepository: HotspotRepository
) {
    suspend operator fun invoke(hotspotId: String, uid: String): Result<AnonProfile?>{
        return hotspotRepository.getMemberProfile(hotspotId,uid)
    }

}