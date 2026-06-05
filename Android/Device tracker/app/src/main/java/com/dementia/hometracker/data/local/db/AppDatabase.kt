package com.dementia.hometracker.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.dementia.hometracker.data.local.dao.DeviceDao
import com.dementia.hometracker.data.local.dao.LocationEventDao
import com.dementia.hometracker.data.local.dao.RoomDao
import com.dementia.hometracker.data.local.db.converter.DateConverters
import com.dementia.hometracker.data.local.entity.DeviceEntity
import com.dementia.hometracker.data.local.entity.LocationEventEntity
import com.dementia.hometracker.data.local.entity.RoomEntity

@Database(
    entities = [DeviceEntity::class, RoomEntity::class, LocationEventEntity::class],
    version = 1,
    exportSchema = true
)
@TypeConverters(DateConverters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun deviceDao(): DeviceDao
    abstract fun roomDao(): RoomDao
    abstract fun locationEventDao(): LocationEventDao

    companion object {
        const val DATABASE_NAME = "home_tracker.db"
    }
}
