package com.example.kindred.domain.repository

import com.example.kindred.domain.model.Event
import kotlinx.coroutines.flow.Flow

interface EventRepository {
    fun observeEvents(hotspotId: String): Flow<List<Event>>
    suspend fun createEvent(hotspotId: String,event: Event): Result<Unit>
    suspend fun rsvp(eventId: String,hotspotId: String,uid:String): Result<Unit>
    suspend fun cancelRsvp(eventId: String,hotspotId: String,uid:String): Result<Unit>
}