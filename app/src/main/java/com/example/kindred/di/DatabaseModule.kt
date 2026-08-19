package com.example.kindred.di

import android.content.Context
import androidx.room.Room
import com.example.kindred.data.local.HotspotDao
import com.example.kindred.data.local.KindredDatabase
import com.example.kindred.data.local.MessageDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton


@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideKindredDatabase(@ApplicationContext context: Context): KindredDatabase{
        return Room.databaseBuilder(context, KindredDatabase::class.java,"kindred-db").fallbackToDestructiveMigration().build()
    }
    @Provides
    fun provideHotspotDao(database: KindredDatabase): HotspotDao {
        return database.hotspotDao()
    }
    @Provides
    fun provideMessageDao(database: KindredDatabase): MessageDao {
        return database.messageDao()
    }
}