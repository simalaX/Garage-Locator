package com.garagelocator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.garagelocator.navigation.GarageBottomBar
import com.garagelocator.navigation.GarageNavHost
import com.garagelocator.ui.theme.NavyDark        // adjust if your Theme.kt lives elsewhere
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.CompositionLocalProvider

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GarageLocatorTheme(darkTheme = true) {
                val navController = rememberNavController()
                // FIX: removed all TODO() scaffold parameters — they have defaults in Material3
                Scaffold(
                    modifier    = Modifier.fillMaxSize(),
                    bottomBar   = { GarageBottomBar(navController) }
                ) { innerPadding ->
                    GarageNavHost(
                        navController = navController,
                        modifier      = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

// FIX: was `enum class GarageLocatorTheme(...)` — enums cannot be instantiated as functions
//      and cannot hold a @Composable lambda parameter.
//      Replaced with a proper @Composable function wrapping MaterialTheme.
@Composable
fun GarageLocatorTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) {
        darkColorScheme()   // swap in your custom scheme here if you have one
    } else {
        lightColorScheme()
    }
    MaterialTheme(
        colorScheme = colorScheme,
        content     = content
    )
}