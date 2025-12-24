package com.example.practice

import android.app.Application
import com.example.practice.di.AppContainer

class PracticeApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        AppContainer.initialize(this)
    }
}

