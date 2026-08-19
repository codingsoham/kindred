package com.example.kindred.domain.usecase.hotspot

import com.example.kindred.domain.model.Hotspot
import com.example.kindred.domain.repository.HotspotRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveNearbyHotspotsUseCase @Inject constructor(
    private val hotspotRepository: HotspotRepository
) {
     operator fun invoke(lat: Double, lng: Double, radiusKm: Double): Flow<List<Hotspot>>{
        return hotspotRepository.observeNearbyHotspots(lat,lng,radiusKm)
    }
}