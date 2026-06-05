package com.dementia.hometracker.di

import android.content.Context
import androidx.room.Room
import com.dementia.hometracker.data.local.dao.DeviceDao
import com.dementia.hometracker.data.local.dao.LocationEventDao
import com.dementia.hometracker.data.local.dao.RoomDao
import com.dementia.hometracker.data.local.db.AppDatabase
import com.dementia.hometracker.data.local.db.converter.DateConverters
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
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, AppDatabase.DATABASE_NAME)
            .addTypeConverter(DateConverters())
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    fun provideDeviceDao(db: AppDatabase): DeviceDao = db.deviceDao()

    @Provides
    fun provideRoomDao(db: AppDatabase): RoomDao = db.roomDao()

    @Provides
    fun provideLocationEventDao(db: AppDatabase): LocationEventDao = db.locationEventDao()
}
