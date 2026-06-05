package com.dementia.hometracker.service

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.dementia.hometracker.domain.usecase.GetMissingDevicesUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first

@HiltWorker
class AlertCheckWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted workerParams: WorkerParameters,
    private val getMissingDevicesUseCase: GetMissingDevicesUseCase,
    private val notificationHelper: NotificationHelper
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        val now = System.currentTimeMillis()
        val missingDevices = getMissingDevicesUseCase(now).first()

        missingDevices.forEach { device ->
            val threshold = device.alertAfterMinutes * 60_000L
            if (now - device.lastSeenAt > threshold) {
                notificationHelper.sendMissingDeviceAlert(device)
            }
        }

        return Result.success()
    }
}
