package com.carecircle.app

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.carecircle.app.data.CareCircleRepository
import com.carecircle.app.ui.RootScreen
import com.carecircle.app.ui.theme.CareCircleTheme

private class CareCircleRepositoryHolder : ViewModel() {
    val repository = CareCircleRepository()
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val paperArgb = Color.parseColor("#F7F5EF")
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(paperArgb, paperArgb),
            navigationBarStyle = SystemBarStyle.light(paperArgb, paperArgb)
        )

        val holder = ViewModelProvider(this)[CareCircleRepositoryHolder::class.java]

        setContent {
            CareCircleTheme {
                RootScreen(repository = holder.repository)
            }
        }
    }
}
