package com.dementia.hometracker.service

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.dementia.hometracker.data.preferences.AppPreferences
import com.dementia.hometracker.domain.repository.LocationEventRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first
import java.util.concurrent.TimeUnit

@HiltWorker
class HistoryCleanupWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted workerParams: WorkerParameters,
    private val locationEventRepository: LocationEventRepository,
    private val appPreferences: AppPreferences
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        val cleanupDays = appPreferences.cleanupDays.first()
        val cutoffMillis = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(cleanupDays.toLong())
        locationEventRepository.deleteEventsOlderThan(cutoffMillis)
        return Result.success()
    }
}
