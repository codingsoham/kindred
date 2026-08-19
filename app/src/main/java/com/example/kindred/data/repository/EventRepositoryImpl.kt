package com.example.kindred.data.repository

import com.example.kindred.data.mapper.toDomain
import com.example.kindred.data.mapper.toFirestoreMap
import com.example.kindred.data.remote.FirestoreEventDataSource
import com.example.kindred.domain.model.Event
import com.example.kindred.domain.repository.EventRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class EventRepositoryImpl @Inject constructor(
    private val eventDataSource: FirestoreEventDataSource
): EventRepository {
    override fun observeEvents(hotspotId: String): Flow<List<Event>> {
        return eventDataSource.observeEvents(hotspotId).map{list->
            list.map{event->
                event.toDomain()
            }
        }
    }
    override suspend fun createEvent(hotspotId: String,event: Event): Result<Unit>{
        return try{
            eventDataSource.createEvent(hotspotId,event.toFirestoreMap())
            Result.success(Unit)
        }catch (e: Exception) {
            Result.failure(e)
        }
    }
    override suspend fun rsvp(eventId: String,hotspotId: String,uid: String): Result<Unit>{
        return try{
            eventDataSource.rsvp(hotspotId,eventId,uid)
            Result.success(Unit)
        }catch (e: Exception) {
            Result.failure(e)
        }
    }
    override suspend fun cancelRsvp(eventId: String,hotspotId: String, uid: String): Result<Unit>{
        return try{
            eventDataSource.cancelRsvp(hotspotId, eventId, uid)
            Result.success(Unit)
        }catch (e: Exception) {
            Result.failure(e)
        }
    }
}