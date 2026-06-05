package com.homedevicetracker.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.homedevicetracker.data.dao.AlertDao
import com.homedevicetracker.data.dao.DeviceDao
import com.homedevicetracker.data.dao.SubscriberDao
import com.homedevicetracker.data.model.AlertEvent
import com.homedevicetracker.data.model.AlertType
import com.homedevicetracker.data.model.Device
import com.homedevicetracker.data.model.DeviceStatus
import com.homedevicetracker.data.model.DeviceType
import com.homedevicetracker.data.model.Subscriber

class Converters {
    @TypeConverter fun fromDeviceStatus(value: DeviceStatus): String = value.name
    @TypeConverter fun toDeviceStatus(value: String): DeviceStatus = DeviceStatus.valueOf(value)
    @TypeConverter fun fromDeviceType(value: DeviceType): String = value.name
    @TypeConverter fun toDeviceType(value: String): DeviceType = DeviceType.valueOf(value)
    @TypeConverter fun fromAlertType(value: AlertType): String = value.name
    @TypeConverter fun toAlertType(value: String): AlertType = AlertType.valueOf(value)
}

@Database(
    entities = [Device::class, Subscriber::class, AlertEvent::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun deviceDao(): DeviceDao
    abstract fun subscriberDao(): SubscriberDao
    abstract fun alertDao(): AlertDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, "device_tracker_db")
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
