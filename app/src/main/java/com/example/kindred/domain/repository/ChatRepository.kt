package com.example.kindred.domain.repository

import com.example.kindred.domain.model.AnonProfile
import com.example.kindred.domain.model.Message
import kotlinx.coroutines.flow.Flow

interface ChatRepository {
    fun observeMessages(hotspotId: String,limit: Long): Flow<List<Message>>
    suspend fun sendMessage(hotspotId: String,text: String, anonProfile: AnonProfile): Result<Unit>
    suspend fun sendImage(hotspotId: String, imageBytes: ByteArray, anonProfile: AnonProfile): Result<Unit>
    suspend fun updateTypingStatus(hotspotId: String,uid:String, isTyping: Boolean)
    fun observeTypingMembers(hotspotId: String): Flow<List<String>>
}