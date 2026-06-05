package com.homedevicetracker.ui.subscribers

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.homedevicetracker.DeviceTrackerApp
import com.homedevicetracker.data.model.Subscriber
import kotlinx.coroutines.launch

class SubscriberViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = (application as DeviceTrackerApp).subscriberRepository
    val allSubscribers = repo.allSubscribers

    fun addSubscriber(subscriber: Subscriber) = viewModelScope.launch { repo.insert(subscriber) }
    fun updateSubscriber(subscriber: Subscriber) = viewModelScope.launch { repo.update(subscriber) }
    fun deleteSubscriber(subscriber: Subscriber) = viewModelScope.launch { repo.delete(subscriber) }
}
