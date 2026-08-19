package com.example.kindred.platform.geofence

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.google.android.gms.location.Geofence
import com.google.android.gms.location.GeofencingRequest
import com.google.android.gms.location.LocationServices
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class GeofenceManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val registeredIds = mutableSetOf<String>()
    private val geofencingClient = LocationServices.getGeofencingClient(context)

    private val geofencePendingIntent: PendingIntent by lazy{
        val intent= Intent(context, GeofenceBroadcastReceiver::class.java)

        PendingIntent.getBroadcast(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
        )
    }

    fun registerGeofence(hotspotId: String, lat: Double, lng: Double,radiusMeters: Float){
        if (registeredIds.contains(hotspotId)) return
        if (registeredIds.size >= 99) return

        val geofence= Geofence.Builder()
            .setRequestId(hotspotId)
            .setCircularRegion(lat,lng,radiusMeters)
            .setExpirationDuration(Geofence.NEVER_EXPIRE)
            .setTransitionTypes(Geofence.GEOFENCE_TRANSITION_ENTER or Geofence.GEOFENCE_TRANSITION_EXIT)
            .build()

        val geofencingRequest= GeofencingRequest.Builder()
            .setInitialTrigger(GeofencingRequest.INITIAL_TRIGGER_ENTER)
            .addGeofence(geofence)
            .build()

        try {
            geofencingClient.addGeofences(geofencingRequest, geofencePendingIntent)
                .addOnSuccessListener {
                    registeredIds.add(hotspotId)
                }
                .addOnFailureListener { e ->
                    // Handle error (common: no background location permission)
                }

        } catch (e: SecurityException) {
            e.printStackTrace()
        }
    }

    fun unregisterGeofence(hotspotId: String) {
        geofencingClient.removeGeofences(listOf(hotspotId))
        registeredIds.remove(hotspotId)
    }

    fun unregisterAll() {
        geofencingClient.removeGeofences(geofencePendingIntent)
        registeredIds.clear()
    }
}