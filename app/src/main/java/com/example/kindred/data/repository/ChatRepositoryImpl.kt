package com.example.kindred.data.repository

import com.example.kindred.data.local.MessageDao
import com.example.kindred.data.mapper.toDomain
import com.example.kindred.data.mapper.toEntity
import com.example.kindred.data.mapper.toFirestoreMap
import com.example.kindred.data.remote.CloudinaryImageDataSource
import com.example.kindred.data.remote.FirestoreChatDataSource
import com.example.kindred.domain.model.AnonProfile
import com.example.kindred.domain.model.Message
import com.example.kindred.domain.repository.ChatRepository
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

class ChatRepositoryImpl @Inject constructor(
    private val chatDataSource: FirestoreChatDataSource,
    private val cloudinaryImageDataSource: CloudinaryImageDataSource,
    private val messageDao: MessageDao
): ChatRepository {

    override fun observeMessages(hotspotId: String,limit: Long): Flow<List<Message>>{
        return channelFlow {
            val firestoreJob = launch {
                chatDataSource.observeMessages(hotspotId, limit).collect { firestoreMessages ->
                    val entities = firestoreMessages.map { it.toDomain().toEntity(hotspotId) }
                    messageDao.deleteMessagesForHotspot(hotspotId)
                    messageDao.insertMessages(entities)
                }
            }

            messageDao.observeMessages(hotspotId).collect { roomMessages ->
                val domainMessages = roomMessages.map { it.toDomain() }.reversed()
                send(domainMessages)
            }

            awaitClose {
                firestoreJob.cancel()
            }
        }
    }
    override suspend fun sendMessage(hotspotId: String,text: String, anonProfile: AnonProfile): Result<Unit>{
        return try{
            chatDataSource.sendMessage(hotspotId, Message(id = "", text = text, imageUrl = null, anonymousId = anonProfile.anonymousId, anonDisplayName = anonProfile.displayName, timestamp = System.currentTimeMillis()).toFirestoreMap())
            Result.success(Unit)
        }catch (e: Exception) {
            Result.failure(e)
        }
    }
    override suspend fun sendImage(hotspotId: String, imageBytes: ByteArray, anonProfile: AnonProfile): Result<Unit>{
        return try{
            val secureUrl = cloudinaryImageDataSource.uploadChatImage(imageBytes)
            val messageMap = Message(
                id = "",
                text = "",
                imageUrl = secureUrl,
                anonymousId = anonProfile.anonymousId,
                anonDisplayName = anonProfile.displayName,
                timestamp = System.currentTimeMillis()
            ).toFirestoreMap()
            chatDataSource.sendMessage(hotspotId, messageMap)
            Result.success(Unit)
        }catch (e: Exception) {
            Result.failure(e)
        }
    }
    override suspend fun updateTypingStatus(hotspotId: String,uid: String, isTyping: Boolean){
        chatDataSource.updateTypingStatus(hotspotId,uid,isTyping)
    }

    override fun observeTypingMembers(hotspotId: String): Flow<List<String>>{
        return chatDataSource.observeTypingMembers(hotspotId)
    }

}