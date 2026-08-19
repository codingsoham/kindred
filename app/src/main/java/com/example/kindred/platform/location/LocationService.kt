package com.example.kindred.platform.location

import android.annotation.SuppressLint
import android.location.Location
import android.os.Looper
import android.util.Log
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.Priority
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class LocationService @Inject constructor(
    private val client: FusedLocationProviderClient
){
    @SuppressLint("MissingPermission")
    fun observeLocation(isBackground: Boolean=false): Flow<Location> = callbackFlow {
        val priority = if (isBackground) {
            Priority.PRIORITY_BALANCED_POWER_ACCURACY
        } else {
            Priority.PRIORITY_HIGH_ACCURACY
        }

        val intervalMs = if (isBackground) 60000L else 5000L

        val request= LocationRequest.Builder(priority,intervalMs).setMinUpdateDistanceMeters(10f).build()

        val locationCallback= object: LocationCallback(){
            override fun onLocationResult(result: LocationResult) {
                result.lastLocation?.let {location->
                    Log.d("LocationService", "Live GPS Update: lat=${location.latitude}, lng=${location.longitude}")
                    trySend(location)
                }
            }
        }

        client.requestLocationUpdates(request,locationCallback, Looper.getMainLooper())

        awaitClose {
            client.removeLocationUpdates(locationCallback)
        }
    }
    @SuppressLint("MissingPermission")
    suspend fun getLastLocation(): Location?{
        return client.lastLocation.await()
    }
}