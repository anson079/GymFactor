package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.lifecycleScope
import com.example.data.local.GymDatabase
import com.example.data.repository.GymRepository
import com.example.ui.navigation.GymAppContainer
import com.example.ui.theme.AppTheme
import com.example.ui.theme.rememberGymThemeState
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = GymDatabase.getInstance(applicationContext)
        val repository = GymRepository(database)

        lifecycleScope.launch {
            repository.ensureInitialDataLoaded()
        }

        setContent {
            val gymThemeState = rememberGymThemeState()
            AppTheme(gymThemeState = gymThemeState) {
                GymAppContainer(repository = repository)
            }
        }
    }
}
