package com.example.kindred.domain.repository

import com.example.kindred.domain.model.AnonProfile
import com.example.kindred.domain.model.Hotspot
import kotlinx.coroutines.flow.Flow

interface HotspotRepository {
    fun observeNearbyHotspots(lat: Double, lng: Double, radiusKm: Double): Flow<List<Hotspot>>
    suspend fun createHotspot(hotspot: Hotspot): Result<String>
    suspend fun getHotspot(id: String): Result<Hotspot>
    suspend fun joinHotspot(hotspotId: String,uid: String, profile: AnonProfile): Result<Unit>
    suspend fun leaveHotspot(hotspotId: String, uid: String): Result<Unit>
    suspend fun getMemberProfile(hotspotId: String, uid: String): Result<AnonProfile?>
}