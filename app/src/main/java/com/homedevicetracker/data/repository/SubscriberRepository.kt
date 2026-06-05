package com.homedevicetracker.data.repository

import androidx.lifecycle.LiveData
import com.homedevicetracker.data.dao.SubscriberDao
import com.homedevicetracker.data.model.Subscriber

class SubscriberRepository(private val dao: SubscriberDao) {
    val allSubscribers: LiveData<List<Subscriber>> = dao.getAllSubscribers()
    val activeSubscriberCount: LiveData<Int> = dao.getActiveSubscriberCount()

    suspend fun insert(subscriber: Subscriber): Long = dao.insertSubscriber(subscriber)
    suspend fun update(subscriber: Subscriber) = dao.updateSubscriber(subscriber)
    suspend fun delete(subscriber: Subscriber) = dao.deleteSubscriber(subscriber)
    suspend fun getEmailSubscribers(): List<Subscriber> = dao.getEmailSubscribers()
    suspend fun getSmsSubscribers(): List<Subscriber> = dao.getSmsSubscribers()
}
