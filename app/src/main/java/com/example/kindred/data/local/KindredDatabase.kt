package com.example.kindred.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [MessageEntity::class, HotspotEntity::class], version = 2)
abstract class KindredDatabase: RoomDatabase() {
    abstract fun hotspotDao(): HotspotDao
    abstract fun messageDao(): MessageDao
}