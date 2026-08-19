package com.example.kindred.platform.geofence

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.work.Data
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.google.android.gms.location.Geofence
import com.google.android.gms.location.GeofenceStatusCodes
import com.google.android.gms.location.GeofencingEvent
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class GeofenceBroadcastReceiver: BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val geofencingEvent= GeofencingEvent.fromIntent(intent)

        if(geofencingEvent==null || geofencingEvent.hasError()){
            val errorMessage= GeofenceStatusCodes.getStatusCodeString(
                geofencingEvent?.errorCode ?: GeofenceStatusCodes.DEVELOPER_ERROR
            )
            Log.e("GeofenceReceiver", "Geofencing error: $errorMessage")
            return
        }

        val geofenceTransition= geofencingEvent.geofenceTransition

        val triggeringGeofences= geofencingEvent.triggeringGeofences?: return
        for (geofence in triggeringGeofences) {
            val hotspotId = geofence.requestId
            val actionString = when (geofenceTransition) {
                Geofence.GEOFENCE_TRANSITION_ENTER -> "ENTER"
                Geofence.GEOFENCE_TRANSITION_EXIT -> "EXIT"
                else -> null
            }
            if (actionString != null) {
                val workData = Data.Builder()
                    .putString("HOTSPOT_ID", hotspotId)
                    .putString("ACTION", actionString)
                    .build()
                val workRequest = OneTimeWorkRequestBuilder<GeofenceWorker>()
                    .setInputData(workData)
                    .build()
                WorkManager.getInstance(context).enqueue(workRequest)
                Log.d("GeofenceReceiver", "Queued $actionString work for $hotspotId")
            }
        }
    }
}