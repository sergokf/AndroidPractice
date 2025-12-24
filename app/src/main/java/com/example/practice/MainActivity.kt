package com.example.practice

import android.os.Bundle
import androidx.activity.ComponentActivity
import com.example.practice.ui.theme.PracticeTheme
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.practice.ui.PracticeApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PracticeTheme {
                PracticeApp()
                }
            }
    }
}