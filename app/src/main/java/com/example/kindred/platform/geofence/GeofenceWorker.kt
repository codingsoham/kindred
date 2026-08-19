package com.example.kindred.platform.geofence

import android.content.Context
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.kindred.domain.model.AnonProfile
import com.example.kindred.domain.usecase.hotspot.JoinHotspotUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.util.UUID


@HiltWorker
class GeofenceWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val joinHotspotUseCase: JoinHotspotUseCase
) : CoroutineWorker(appContext, workerParams){

    override suspend fun doWork():Result {
        val hotspotId=inputData.getString("HOTSPOT_ID")?: return Result.failure()
        val action= inputData.getString("ACTION")?: return Result.failure()

        Log.d("GeofenceWorker", "Starting background work: $action for Hotspot: $hotspotId")


        return try{
            if(action=="Enter"){

                val randomProfile = AnonProfile(
                    anonymousId = UUID.randomUUID().toString(),
                    displayName = "Anonymous Explorer", // A temporary default name
                    mood = "Happy",                     // A temporary default mood
                    avatarColor = "#7C4DFF",            // Hex code for a color (e.g. Purple)
                    avatarAnimal = "Fox"                // A temporary animal avatar
                )

                joinHotspotUseCase(
                    hotspotId, randomProfile
                )
                Log.d("GeofenceWorker", "Successfully joined hotspot in the background!")
            }else if (action == "EXIT") {
                // hotspotRepository.leaveHotspot(hotspotId, "temp_uid")
                Log.d("GeofenceWorker", "Successfully left hotspot in the background!")
            }
            Result.success()
        }catch (e: Exception) {
            Log.e("GeofenceWorker", "Network failed, telling WorkManager to retry later", e)
            Result.retry()
        }
    }
}