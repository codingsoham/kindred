package com.example.kindred.platform.location

import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

class LocationCleanupWorker(
    private val appContext: Context,
    workerParams: WorkerParameters
) :  CoroutineWorker(appContext,workerParams) {

    override suspend fun doWork(): Result {
        Log.d("CleanupWorker", "Checking if we should stop the Foreground Service...")

        // TODO: In Phase 2, you would query your local database here to check:
        // "Are there any Geofences currently active?"

        // For Phase 1 MVP, let's just assume we want to kill the service if this worker runs
        // to prove the concept works!
        val activeHotspotsCount = 0

        if (activeHotspotsCount == 0) {
            Log.d("CleanupWorker", "No hotspots nearby. Shutting down GPS Service to save battery!")
            val stopIntent = Intent(appContext, LocationForegroundService::class.java).apply {
                action = LocationForegroundService.ACTION_STOP
            }
            appContext.startService(stopIntent)
        }
        return Result.success()
    }
}