package com.example.mindbridgeapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.mindbridgeapp.core.designsystem.theme.CalmWeekTheme
import com.example.mindbridgeapp.core.navigation.CalmWeekNavHost
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CalmWeekTheme {
                CalmWeekNavHost()
            }
        }
    }
}
