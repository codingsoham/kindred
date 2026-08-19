package com.example.kindred.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MessageDao {
    @Query("SELECT * FROM messages WHERE hotspotId = :hotspotId ORDER BY timestamp DESC LIMIT 50")
    fun observeMessages(hotspotId: String): Flow<List<MessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessages(messages: List<MessageEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: MessageEntity)

    @Query("DELETE FROM messages WHERE hotspotId = :hotspotId")
    suspend fun deleteMessagesForHotspot(hotspotId: String)

    @Query("""
        DELETE FROM messages 
        WHERE hotspotId = :hotspotId 
        AND id NOT IN (
            SELECT id FROM messages 
            WHERE hotspotId = :hotspotId 
            ORDER BY timestamp DESC 
            LIMIT :keepCount
        )
    """)
    suspend fun trimMessages(hotspotId: String, keepCount: Int = 50)

    @Query("SELECT COUNT(*) FROM messages WHERE hotspotId = :hotspotId")
    suspend fun getMessageCount(hotspotId: String): Int
}