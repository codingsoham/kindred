package com.example.kindred.domain.usecase.hotspot

import com.example.kindred.domain.repository.HotspotRepository
import javax.inject.Inject

class LeaveHotspotUseCase @Inject constructor(
    private val hotspotRepository: HotspotRepository
) {
    suspend operator fun invoke(hotspotId: String, uid: String){
        hotspotRepository.leaveHotspot(hotspotId,uid)
    }
}