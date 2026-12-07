package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.caliform.data.CaliformRepository
import com.example.caliform.ui.CaliformApp
import com.example.caliform.util.configureAppCheck
import com.example.ui.theme.CaliFormTheme

class MainActivity : ComponentActivity() {
    private val repository by lazy(LazyThreadSafetyMode.NONE) {
        CaliformRepository(applicationContext)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        setContent {
            val isDarkTheme by repository.isDarkTheme.collectAsStateWithLifecycle()
            CaliFormTheme(darkTheme = isDarkTheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    CaliformApp(externalRepository = repository)
                }
            }
        }
    }
}
