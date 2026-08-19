package com.example.kindred.domain.usecase.hotspot

import com.example.kindred.domain.model.Hotspot
import com.example.kindred.domain.repository.HotspotRepository
import javax.inject.Inject

class CreateHotspotUseCase @Inject constructor(
    private val hotspotRepository: HotspotRepository

) {
    suspend operator fun invoke(hotspot: Hotspot): Result<String>{
        return hotspotRepository.createHotspot(hotspot)
    }
}