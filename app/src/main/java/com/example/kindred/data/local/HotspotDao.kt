package com.example.kindred.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface HotspotDao {
    @Query("SELECT * FROM hotspots")
    fun observeAllHotspots(): Flow<List<HotspotEntity>>

    @Query("SELECT * FROM hotspots WHERE id = :hotspotId")
    fun observeHotspotById(hotspotId: String): Flow<HotspotEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHotspots(hotspots: List<HotspotEntity>)

    @Query("DELETE FROM hotspots")
    suspend fun deleteAllHotspots()
}