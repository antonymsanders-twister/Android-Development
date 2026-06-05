package com.dementia.hometracker.di

import com.dementia.hometracker.data.repository.DeviceRepositoryImpl
import com.dementia.hometracker.data.repository.LocationEventRepositoryImpl
import com.dementia.hometracker.data.repository.RoomRepositoryImpl
import com.dementia.hometracker.domain.repository.DeviceRepository
import com.dementia.hometracker.domain.repository.LocationEventRepository
import com.dementia.hometracker.domain.repository.RoomRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindDeviceRepository(impl: DeviceRepositoryImpl): DeviceRepository

    @Binds
    @Singleton
    abstract fun bindRoomRepository(impl: RoomRepositoryImpl): RoomRepository

    @Binds
    @Singleton
    abstract fun bindLocationEventRepository(impl: LocationEventRepositoryImpl): LocationEventRepository
}
