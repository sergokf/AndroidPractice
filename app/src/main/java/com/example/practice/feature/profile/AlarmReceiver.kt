package com.example.practice.feature.profile

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        Log.d(TAG, "AlarmReceiver: onReceive called")
        val userName = intent.getStringExtra(EXTRA_USER_NAME) ?: "Студент"
        Log.d(TAG, "AlarmReceiver: Showing notification for user: $userName")
        NotificationHelper.showNotification(context, userName)
    }

    companion object {
        const val EXTRA_USER_NAME = "user_name"
        private const val TAG = "AlarmReceiver"
    }
}

