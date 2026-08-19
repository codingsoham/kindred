package com.example.kindred.di

import com.example.kindred.data.repository.AuthRepositoryImpl
import com.example.kindred.data.repository.ChatRepositoryImpl
import com.example.kindred.data.repository.EventRepositoryImpl
import com.example.kindred.data.repository.HotspotRepositoryImpl
import com.example.kindred.domain.repository.AuthRepository
import com.example.kindred.domain.repository.ChatRepository
import com.example.kindred.domain.repository.EventRepository
import com.example.kindred.domain.repository.HotspotRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule{
    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds
    @Singleton
    abstract fun bindHotspotRepository(impl: HotspotRepositoryImpl): HotspotRepository

    @Binds
    @Singleton
    abstract fun bindChatRepository(impl: ChatRepositoryImpl): ChatRepository

    @Binds
    @Singleton
    abstract fun bindEventRepository(impl: EventRepositoryImpl): EventRepository
}