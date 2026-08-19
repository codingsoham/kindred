package com.example.kindred.platform.location

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.util.Log
import android.content.pm.ServiceInfo
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject

@AndroidEntryPoint
class LocationForegroundService: Service() {
    @Inject
    lateinit var locationClient: LocationService

    private val serviceScope= CoroutineScope(SupervisorJob()+ Dispatchers.IO)

    override fun onBind(intent: Intent?): IBinder?{
        return null
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> startService()
            ACTION_STOP -> stopService()
        }
        return START_STICKY
    }

    private fun startService(){
        Log.d("LocationForeground", "Starting Foreground Service...")
        val notificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "location_channel",
                "Location Tracking",
                NotificationManager.IMPORTANCE_LOW // LOW importance so it doesn't vibrate every second
            )
            notificationManager.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(this, "location_channel")
            .setContentTitle("Kindred")
            .setContentText("Looking for nearby hotspots...")
            .setSmallIcon(com.example.kindred.R.drawable.ic_launcher_foreground)
            .setOngoing(true)
            .build()

        ServiceCompat.startForeground(
            this,
            1,
            notification,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION
            } else {
                0
            }
        )

        locationClient.observeLocation(isBackground = true)
            .onEach { location ->
                Log.d("LocationForeground", "Background GPS update: ${location.latitude}")
                // In a production app, you might emit this to a global SharedFlow,
                // but since Geofences handle the hotspot joining, just keeping the GPS chip awake is enough for now!
            }
            .launchIn(serviceScope)


    }
    private fun stopService() {
        Log.d("LocationForeground", "Stopping Foreground Service...")
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }

    companion object {
        const val ACTION_START = "ACTION_START"
        const val ACTION_STOP = "ACTION_STOP"
    }
}