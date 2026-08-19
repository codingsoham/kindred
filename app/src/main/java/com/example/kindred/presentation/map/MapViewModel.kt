package com.example.kindred.presentation.map

import android.content.Context
import android.content.Intent
import androidx.lifecycle.ViewModel
import com.example.kindred.domain.model.HotspotCategory
import com.example.kindred.domain.repository.HotspotRepository
import com.example.kindred.domain.usecase.GetNearbyHotspotsUseCase
import com.example.kindred.domain.usecase.hotspot.ObserveNearbyHotspotsUseCase
import com.example.kindred.platform.geofence.GeofenceManager
import com.example.kindred.platform.location.LocationForegroundService
import com.example.kindred.platform.location.LocationService
import com.firebase.geofire.GeoFireUtils
import com.firebase.geofire.GeoLocation
import com.google.android.gms.maps.model.LatLng
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import org.orbitmvi.orbit.ContainerHost
import org.orbitmvi.orbit.viewmodel.container
import javax.inject.Inject

@HiltViewModel
class MapViewModel  @Inject constructor(
    private val locationService: LocationService,
    private val getNearbyHotspotsUseCase: GetNearbyHotspotsUseCase,
    private val observeNearbyHotspotsUseCase: ObserveNearbyHotspotsUseCase,
    private val hotspotRepository: HotspotRepository,
    private val geofenceManager: GeofenceManager,
    @ApplicationContext private val context: Context
): ContainerHost<MapUiState, MapSideEffect>, ViewModel(){

    private val activeGeofenceIds = mutableSetOf<String>()
    override val container = container<MapUiState, MapSideEffect>(MapUiState())

    init{
        observeLocation()
        loadInitialData()
    }

    private fun loadInitialData() = intent {
        // Mock Categories
        val mockCategories = listOf(
            HotspotCategory("Music", "🎵"),
            HotspotCategory("Gaming", "🎮"),
            HotspotCategory("Gym", "💪"),
            HotspotCategory("Books", "📚"),
            HotspotCategory("Food", "🍕"),
            HotspotCategory("Travel", "✈️"),
            HotspotCategory("Work", "💼"),
            HotspotCategory("Just Talk", "💬"),
            HotspotCategory("Nightlife", "🌙")
        )

        reduce { state.copy(categories = mockCategories, isLoading = true) }
    }

    fun checkGpsStatus() = intent {
        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as android.location.LocationManager
        val isGpsEnabled = locationManager.isProviderEnabled(android.location.LocationManager.GPS_PROVIDER) || 
                           locationManager.isProviderEnabled(android.location.LocationManager.NETWORK_PROVIDER)
        reduce { state.copy(isGpsEnabled = isGpsEnabled) }
    }

    fun onPermissionResult(isGranted: Boolean) = intent {
        if (isGranted) {
            val serviceIntent = Intent(context, LocationForegroundService::class.java).apply {
                action = LocationForegroundService.ACTION_START
            }
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                context.startForegroundService(serviceIntent)
            } else {
                context.startService(serviceIntent)
            }
        }
        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as android.location.LocationManager
        val isGpsEnabled = locationManager.isProviderEnabled(android.location.LocationManager.GPS_PROVIDER) || 
                           locationManager.isProviderEnabled(android.location.LocationManager.NETWORK_PROVIDER)
        reduce { state.copy(hasLocationPermission = isGranted, isGpsEnabled = isGpsEnabled) }
    }

    fun onCategorySelected(category: String?) = intent {
        reduce { state.copy(selectedCategory = category) }
    }

    fun onHotspotSelected(id: String?) = intent {
        reduce { state.copy(selectedHotspotId = id) }
    }

    fun onSearchRadiusChanged(radius: Double) = intent {
        reduce { state.copy(searchRadiusKm = radius) }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun observeLocation() = intent {
        val radiusFlow = container.stateFlow.map { it.searchRadiusKm }.distinctUntilChanged()

        val locationFlow = locationService.observeLocation()
            .onEach { location ->
                reduce {
                    state.copy(
                        userLocation = LatLng(location.latitude, location.longitude),
                        isLoading = false
                    )
                }
            }
            .distinctUntilChanged { old, new ->
                val oldLoc = GeoLocation(old.latitude, old.longitude)
                val newLoc = GeoLocation(new.latitude, new.longitude)
                GeoFireUtils.getDistanceBetween(oldLoc, newLoc) < 500.0
            }

        combine(locationFlow, radiusFlow) { location, radius ->
            Pair(location, radius)
        }
        .flatMapLatest { (location, radius) ->
            observeNearbyHotspotsUseCase(location.latitude, location.longitude, radius)
        }
        .collectLatest { newHotspots ->
            reduce {
                val currentLocation = container.stateFlow.value.userLocation

                if (currentLocation != null) {
                    val currentGeoLoc =GeoLocation(currentLocation.latitude, currentLocation.longitude)
                    val closestHotspots = newHotspots.sortedBy { hotspot ->
                        val hotspotLoc = GeoLocation(hotspot.latitude, hotspot.longitude)
                        GeoFireUtils.getDistanceBetween(currentGeoLoc, hotspotLoc)
                    }.take(50)

                    val closestHotspotIds = closestHotspots.map { it.id }.toSet()
                    val idsToRemove = activeGeofenceIds - closestHotspotIds
                    idsToRemove.forEach { id ->
                        geofenceManager.unregisterGeofence(id)
                        activeGeofenceIds.remove(id)
                    }

                    val hotspotsToAdd = closestHotspots.filter { it.id !in activeGeofenceIds }
                    hotspotsToAdd.forEach { hotspot ->
                        geofenceManager.registerGeofence(
                            hotspotId = hotspot.id,
                            lat = hotspot.latitude,
                            lng = hotspot.longitude,
                            radiusMeters = hotspot.radiusMeters.toFloat()
                        )
                        activeGeofenceIds.add(hotspot.id)
                    }
                }

                    state.copy(hotspots = newHotspots)
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        geofenceManager.unregisterAll()
    }


}