package com.example.practice

import android.app.Application
import com.example.practice.di.AppContainer
import com.example.practice.feature.profile.NotificationHelper

class PracticeApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        AppContainer.initialize(this)
        NotificationHelper.createNotificationChannel(this)
    }
}

