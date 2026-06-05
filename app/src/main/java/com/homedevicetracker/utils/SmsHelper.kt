package com.homedevicetracker.utils

import android.content.Context
import android.telephony.SmsManager
import android.util.Log

object SmsHelper {
    private const val TAG = "SmsHelper"

    fun sendSms(phoneNumber: String, message: String): Boolean {
        if (phoneNumber.isBlank()) return false
        return runCatching {
            val smsManager = SmsManager.getDefault()
            val parts = smsManager.divideMessage(message)
            if (parts.size > 1) {
                smsManager.sendMultipartTextMessage(phoneNumber, null, parts, null, null)
            } else {
                smsManager.sendTextMessage(phoneNumber, null, message, null, null)
            }
            true
        }.getOrElse {
            Log.e(TAG, "Failed to send SMS to $phoneNumber", it)
            false
        }
    }
}
