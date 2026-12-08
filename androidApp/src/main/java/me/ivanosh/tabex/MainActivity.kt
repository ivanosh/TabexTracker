package me.ivanosh.tabex

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import me.ivanosh.tabex.ui.TabexRoot
import me.ivanosh.tabex.ui.theme.TabexTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val course = tabexCourse
        val updater = appUpdater
        setContent {
            TabexTheme {
                TabexRoot(course, updater)
            }
        }
    }
}
