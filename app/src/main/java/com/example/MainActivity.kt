package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.ui.YaWahabApp
import com.example.ui.theme.YaWahabTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.parseColor("#21409A")),
            navigationBarStyle = SystemBarStyle.light(
                Color.WHITE,
                Color.parseColor("#21409A")
            )
        )
        setContent {
            YaWahabTheme {
                YaWahabApp()
            }
        }
    }
}
