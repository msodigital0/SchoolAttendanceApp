package com.school.attendance.utils

import android.content.Context
import android.content.pm.PackageManager
import android.telephony.SmsManager
import androidx.core.content.ContextCompat

object SmsHelper {

    fun hasSmsPermission(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.SEND_SMS
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun sendSms(context: Context, phoneNumber: String, message: String): Result<Unit> {
        val cleanPhone = phoneNumber.trim()
        if (cleanPhone.isEmpty() || message.isBlank()) {
            return Result.failure(IllegalArgumentException("فون نمبر یا پیغام خالی ہے۔"))
        }
        if (!hasSmsPermission(context)) {
            return Result.failure(SecurityException("SMS بھیجنے کی اجازت درکار ہے۔"))
        }
        return try {
            @Suppress("DEPRECATION")
            val smsManager = SmsManager.getDefault()
            val parts = smsManager.divideMessage(message)
            if (parts.size > 1) {
                smsManager.sendMultipartTextMessage(cleanPhone, null, parts, null, null)
            } else {
                smsManager.sendTextMessage(cleanPhone, null, message, null, null)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
