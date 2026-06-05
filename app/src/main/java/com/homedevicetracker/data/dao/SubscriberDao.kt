package com.homedevicetracker.data.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.homedevicetracker.data.model.Subscriber

@Dao
interface SubscriberDao {
    @Query("SELECT * FROM subscribers ORDER BY name ASC")
    fun getAllSubscribers(): LiveData<List<Subscriber>>

    @Query("SELECT * FROM subscribers WHERE isActive = 1")
    suspend fun getActiveSubscribersList(): List<Subscriber>

    @Query("SELECT * FROM subscribers WHERE receiveEmailAlerts = 1 AND isActive = 1")
    suspend fun getEmailSubscribers(): List<Subscriber>

    @Query("SELECT * FROM subscribers WHERE receiveSmsAlerts = 1 AND isActive = 1")
    suspend fun getSmsSubscribers(): List<Subscriber>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubscriber(subscriber: Subscriber): Long

    @Update
    suspend fun updateSubscriber(subscriber: Subscriber)

    @Delete
    suspend fun deleteSubscriber(subscriber: Subscriber)

    @Query("SELECT COUNT(*) FROM subscribers WHERE isActive = 1")
    fun getActiveSubscriberCount(): LiveData<Int>
}
