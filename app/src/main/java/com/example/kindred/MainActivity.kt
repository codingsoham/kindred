package com.example.kindred

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.rememberNavController
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.kindred.platform.location.LocationCleanupWorker
import com.example.kindred.presentation.MainViewModel
import com.example.kindred.ui.KindredNavGraph
import com.example.kindred.ui.theme.KindredTheme
import dagger.hilt.android.AndroidEntryPoint
import java.util.concurrent.TimeUnit

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
         val cleanupRequest = PeriodicWorkRequestBuilder<LocationCleanupWorker>(
             15, TimeUnit.MINUTES
         ).build()
         WorkManager.getInstance(applicationContext).enqueueUniquePeriodicWork(
             "LocationCleanupJob",
             androidx.work.ExistingPeriodicWorkPolicy.KEEP,
             cleanupRequest
         )

        setContent {
            KindredTheme {
                val navController = rememberNavController()
                val mainViewModel: MainViewModel = hiltViewModel()

                KindredNavGraph(
                    navController = navController,
                    startDestination = mainViewModel.startDestination,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}
