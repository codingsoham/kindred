package com.example.kindred.data.repository

import com.example.kindred.data.local.HotspotDao
import com.example.kindred.data.mapper.toDomain
import com.example.kindred.data.mapper.toEntity
import com.example.kindred.data.mapper.toFirestoreMap
import com.example.kindred.data.remote.FirestoreHotspotDataSource
import com.example.kindred.domain.model.AnonProfile
import com.example.kindred.domain.model.Hotspot
import com.example.kindred.domain.repository.HotspotRepository
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlinx.coroutines.launch

class HotspotRepositoryImpl @Inject constructor(
    private val hotspotDataSource: FirestoreHotspotDataSource,
    private val hotspotDao: HotspotDao
): HotspotRepository {
    override fun observeNearbyHotspots(lat: Double, lng: Double, radiusKm: Double): Flow<List<Hotspot>>{
        return kotlinx.coroutines.flow.channelFlow {

            val firestoreJob = launch {
                hotspotDataSource.observeHotspots(lat, lng, radiusKm).collect { firestoreHotspots ->
                    val entities = firestoreHotspots.map { it.toDomain().toEntity() }

                    hotspotDao.deleteAllHotspots()
                    hotspotDao.insertHotspots(entities)
                }
            }
            hotspotDao.observeAllHotspots().collect { roomHotspots ->
                send(roomHotspots.map { it.toDomain() })
            }
            awaitClose {
                firestoreJob.cancel()
            }
        }
    }

    override suspend fun createHotspot(hotspot: Hotspot): Result<String>{
        return try{
            Result.success(hotspotDataSource.createHotspot(hotspot.toFirestoreMap()))
        }catch(e: Exception){
            Result.failure(e)
        }
    }
    override suspend fun getHotspot(id: String): Result<Hotspot>{
        return try{
            val firestoreHotspot = hotspotDataSource.getHotspot(id)
            if (firestoreHotspot != null) {
                Result.success(firestoreHotspot.toDomain())
            } else {
                Result.failure(Exception("Hotspot not found"))
            }
        }catch(e: Exception){
            Result.failure(e)
        }
    }
    override suspend fun joinHotspot(hotspotId: String,uid: String, profile: AnonProfile): Result<Unit>{
        return try{
            hotspotDataSource.joinHotspot(hotspotId, uid, profile.toFirestoreMap())
            Result.success(Unit)
        }catch(e: Exception){
            Result.failure(e)
        }
    }
    
    override suspend fun leaveHotspot(hotspotId: String, uid: String): Result<Unit>{
        return try{
            hotspotDataSource.leaveHotspot(hotspotId, uid)
            Result.success(Unit)
        }catch(e: Exception){
            Result.failure(e)
        }
    }
    override suspend fun getMemberProfile(hotspotId: String, uid: String): Result<AnonProfile?> {
        return try {
            val data = hotspotDataSource.getMemberProfile(hotspotId, uid)
            if (data != null) {
                val profile = AnonProfile(
                    anonymousId = data["anonymousId"] as? String ?: "",
                    displayName = data["displayName"] as? String ?: "",
                    mood = data["mood"] as? String ?: "",
                    avatarColor = data["avatarColor"] as? String ?: "",
                    avatarAnimal = data["avatarAnimal"] as? String ?: ""
                )
                Result.success(profile)
            } else {
                Result.success(null)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

}