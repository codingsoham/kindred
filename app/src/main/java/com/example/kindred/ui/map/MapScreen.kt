package com.example.kindred.ui.map

import android.Manifest
import android.Manifest.permission.ACCESS_BACKGROUND_LOCATION
import android.Manifest.permission.ACCESS_FINE_LOCATION
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.location.LocationManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CompassCalibration
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.BottomSheetScaffoldState
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.material3.rememberStandardBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.kindred.constants.MapConfig
import com.example.kindred.domain.model.Hotspot
import com.example.kindred.domain.model.HotspotCategory
import com.example.kindred.presentation.map.MapViewModel
import com.firebase.geofire.GeoFireUtils
import com.firebase.geofire.GeoLocation
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMapOptions
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.Circle
import com.google.maps.android.compose.ComposeMapColorScheme
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapType
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.MarkerComposable
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.rememberMarkerState
import com.google.maps.android.compose.rememberUpdatedMarkerState
import kotlinx.coroutines.launch

fun categoryToColor(category: String): Color = when (category) {
    "music"      -> Color(0xFF7C4DFF)  // Purple
    "gaming"     -> Color(0xFF00E676)  // Green
    "gym"        -> Color(0xFFFF5252)  // Red
    "books"      -> Color(0xFFFFAB40)  // Orange
    "food"       -> Color(0xFFFF6E40)  // Deep Orange
    "travel"     -> Color(0xFF40C4FF)  // Light Blue
    "work"       -> Color(0xFF448AFF)  // Blue
    "just_talk"  -> Color(0xFFE040FB)  // Pink
    "nightlife"  -> Color(0xFFFFD740)  // Amber
    else         -> Color(0xFF90A4AE)  // Grey
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapScreen(
    onNavigateToCreateHotspot: () -> Unit = {},
    onNavigateToChat: (String) -> Unit,
    viewModel: MapViewModel = hiltViewModel(),
    modifier: Modifier = Modifier
) {
    val state by viewModel.container.stateFlow.collectAsState()
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val startLocation = LatLng(28.6139, 77.2090)
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(startLocation, 14f)
    }
    var showBackgroundPermissionDialog by remember { mutableStateOf(false) }


    var hasCentered by remember { mutableStateOf(false) }
    LaunchedEffect(state.userLocation) {
        val location = state.userLocation
        if (location != null && !hasCentered) {
            cameraPositionState.animate(
                update = CameraUpdateFactory.newLatLngZoom(location, 15f),
                durationMs = 1500
            )
            hasCentered = true
        }
    }

    val backgroundPermissionLauncher= rememberLauncherForActivityResult(
        contract= ActivityResultContracts.RequestPermission(),
        onResult = {granted->
            if(granted){
                Toast.makeText(context, "Background location granted! Geofencing ready.", Toast.LENGTH_SHORT).show()
            }else{
                Toast.makeText(context, "Background location denied. Hotspot notifications won't work.", Toast.LENGTH_LONG).show()
            }
        }
    )
    val foregroundPermissionLauncher= rememberLauncherForActivityResult(
        contract= ActivityResultContracts.RequestMultiplePermissions(),
        onResult = {permissions->
            val foregroundGranted = permissions[ACCESS_FINE_LOCATION] == true ||
                    permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true

            viewModel.onPermissionResult(foregroundGranted)

            if (foregroundGranted && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val hasBackground = ContextCompat.checkSelfPermission(
                    context,
                    ACCESS_BACKGROUND_LOCATION
                ) == PackageManager.PERMISSION_GRANTED

                if (!hasBackground) {
                    showBackgroundPermissionDialog = true
                }
            }

        }
    )

    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner, context) {
        // Listen for GPS toggles while the app is open
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                if (intent?.action == LocationManager.PROVIDERS_CHANGED_ACTION) {
                    viewModel.checkGpsStatus()
                }
            }
        }
        context.registerReceiver(
            receiver,
            IntentFilter(LocationManager.PROVIDERS_CHANGED_ACTION)
        )

        // Also check when returning from the background
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.checkGpsStatus()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        
        onDispose {
            context.unregisterReceiver(receiver)
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LaunchedEffect(Unit) {
        val hasForeground = ContextCompat.checkSelfPermission(
            context,
            ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        
        viewModel.onPermissionResult(hasForeground)

        if (!hasForeground) {
            val permissionsToAsk = mutableListOf(
                ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                permissionsToAsk.add(Manifest.permission.POST_NOTIFICATIONS)
            }

            foregroundPermissionLauncher.launch(
                permissionsToAsk.toTypedArray()
            )
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val hasBackground = ContextCompat.checkSelfPermission(
                context,
                ACCESS_BACKGROUND_LOCATION
            ) == PackageManager.PERMISSION_GRANTED

            if (!hasBackground) {
                showBackgroundPermissionDialog = true
            }
        }
    }

    val scaffoldState = rememberBottomSheetScaffoldState(
        bottomSheetState = rememberStandardBottomSheetState(
            initialValue = SheetValue.PartiallyExpanded
        )
    )

    if (showBackgroundPermissionDialog) {
        AlertDialog(
            onDismissRequest = { showBackgroundPermissionDialog = false },
            title = { Text("Background Location Needed") },
            text = {
                Text("To notify you when you walk near a Hotspot even while your phone is in your pocket, Kindred needs 'Allow all the time' location access.\n\nPlease select 'Allow all the time' on the next screen.")
            },
            confirmButton = {
                TextButton(onClick = {
                    showBackgroundPermissionDialog = false
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        backgroundPermissionLauncher.launch(ACCESS_BACKGROUND_LOCATION)
                    }
                }) {
                    Text("Continue")
                }
            },
            dismissButton = {
                TextButton(onClick = { showBackgroundPermissionDialog = false }) {
                    Text("No thanks")
                }
            }
        )
    }

    BottomSheetScaffold(
        scaffoldState = scaffoldState,
        sheetPeekHeight = 115.dp,
        sheetContainerColor = MaterialTheme.colorScheme.surface,
        sheetContentColor = MaterialTheme.colorScheme.onSurface,
        sheetShadowElevation = 16.dp,
        sheetContent = {
            BottomSheetContent(
                scaffoldState = scaffoldState,
                selectedCategory = state.selectedCategory,
                onCategorySelected = { category ->
                    viewModel.onCategorySelected(if (state.selectedCategory == category) null else category)
                },
                hotspots = state.hotspots,
                categories = state.categories,
                selectedHotspotId = state.selectedHotspotId,
                searchRadiusKm = state.searchRadiusKm,
                onSearchRadiusChanged = { viewModel.onSearchRadiusChanged(it) },
                onHotspotDeselected = { viewModel.onHotspotSelected(null) },
                onCreateHotspotClick = onNavigateToCreateHotspot,
                onNavigateChat = onNavigateToChat,
                userLocation=state.userLocation
            )
        },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Kindred",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)
                )
            )
        },
        modifier = modifier.fillMaxSize()
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            GoogleMap(
                googleMapOptionsFactory = {
                    GoogleMapOptions().mapId(MapConfig.MAP_ID)
                },
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cameraPositionState,
                mapColorScheme = ComposeMapColorScheme.FOLLOW_SYSTEM,
                properties = MapProperties(
                    isMyLocationEnabled = false,
                    mapType = MapType.NORMAL
                ),
                uiSettings = MapUiSettings(
                    zoomControlsEnabled = false,
                    compassEnabled = true,
                    myLocationButtonEnabled = true,
                    mapToolbarEnabled = false
                ),
                onMapClick = { latLng -> 
                    viewModel.onHotspotSelected(null)
                }
            ) {
                state.userLocation?.let { location ->
                    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
                    val pulseScale by infiniteTransition.animateFloat(
                        initialValue = 1f,
                        targetValue = 2.5f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(1500),
                            repeatMode = RepeatMode.Restart
                        ),
                        label = "pulseScale"
                    )
                    
                    val pulseAlpha by infiniteTransition.animateFloat(
                        initialValue = 0.5f,
                        targetValue = 0f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(1500),
                            repeatMode = RepeatMode.Restart
                        ),
                        label = "pulseAlpha"
                    )

                    MarkerComposable(
                        state = rememberUpdatedMarkerState(position = location),
                        title = "You",
                        zIndex = 100f
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .scale(pulseScale)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = pulseAlpha))
                            )
                            

                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary)
                                    .border(2.dp, Color.White, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = "Profile",
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    }
                }


                state.hotspots.forEach { hotspot ->
                    key(hotspot.id) {
                        val categoryColor = categoryToColor(hotspot.category)
                        val categoryEmoji = state.categories.find { it.name.lowercase() == hotspot.category }?.emoji ?: "📍"
                        val dynamicAlpha = (0.15f + (hotspot.memberCount * 0.05f)).coerceAtMost(0.5f)
                        
                        Circle(
                            center = LatLng(hotspot.latitude, hotspot.longitude),
                            radius = hotspot.radiusMeters.toDouble(),
                            fillColor = categoryColor.copy(alpha = dynamicAlpha),
                            strokeColor = categoryColor.copy(alpha = 0.6f),
                            strokeWidth = 2f + (hotspot.memberCount * 0.5f)
                        )

                        MarkerComposable(
                            state = rememberMarkerState(position = LatLng(hotspot.latitude, hotspot.longitude)),
                            title = hotspot.name,
                            anchor = Offset(0.5f, 0.5f), 
                            onClick = {
                                viewModel.onHotspotSelected(if (state.selectedHotspotId == hotspot.id) null else hotspot.id)
                                true
                            }
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(categoryColor, CircleShape)
                                    .border(2.dp, Color.White, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = hotspot.memberCount.toString(),
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            if (state.userLocation != null) {
                FloatingActionButton(
                    onClick = {
                        coroutineScope.launch {
                            cameraPositionState.animate(
                                update = CameraUpdateFactory.newLatLngZoom(state.userLocation!!, 15f),
                                durationMs = 1000
                            )
                        }
                    },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(bottom = 50.dp, end = 16.dp),
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.primary
                ) {
                    Icon(
                        imageVector = Icons.Default.CompassCalibration,
                        contentDescription = "Center on me"
                    )
                }
            }

            if (!state.hasLocationPermission || !state.isGpsEnabled) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .align(Alignment.TopCenter),
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = MaterialTheme.shapes.medium,
                    shadowElevation = 4.dp
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "Location required",
                            tint = MaterialTheme.colorScheme.onErrorContainer
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Text(
                            text = if (!state.hasLocationPermission) 
                                     "Kindred needs your location to find hotspots near you. Please enable it in Settings." 
                                   else 
                                     "Your GPS is turned off. Please enable Location Services in your phone's quick settings.",
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BottomSheetContent(
    scaffoldState: BottomSheetScaffoldState,
    selectedCategory: String?,
    onCategorySelected: (String) -> Unit,
    hotspots: List<Hotspot>,
    categories: List<HotspotCategory>,
    selectedHotspotId: String?,
    searchRadiusKm: Double,
    onSearchRadiusChanged: (Double) -> Unit,
    onHotspotDeselected: () -> Unit,
    onCreateHotspotClick: () -> Unit,
    onNavigateChat: (String)-> Unit,
    userLocation: LatLng?
) {
    val selectedHotspot = hotspots.find { it.id == selectedHotspotId }
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp).padding(bottom = 20.dp)
    ) {
        if (selectedHotspot != null) {
            // SHOW SELECTED HOTSPOT DETAILS
            val categoryColor = categoryToColor(selectedHotspot.category)
            val categoryEmoji = categories.find { it.name.lowercase() == selectedHotspot.category }?.emoji ?: "📍"
            
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                IconButton(onClick = onHotspotDeselected) {
                    Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "Hotspot Details", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(categoryColor.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = categoryEmoji, fontSize = 24.sp)
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = selectedHotspot.name, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(if (selectedHotspot.type == "permanent") Color(0xFF4CAF50) else Color(0xFFFF9800))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = selectedHotspot.type.uppercase(),
                                fontSize = 10.sp,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "${selectedHotspot.memberCount} members active right now", style = MaterialTheme.typography.bodyMedium)
                    
                    if (selectedHotspot.type != "permanent") {
                        val expiresAt = selectedHotspot.expiresAt ?: 0L
                        val minutesLeft = ((expiresAt - System.currentTimeMillis()) / 60000).coerceAtLeast(0)
                        Text(
                            text = "Expires in $minutesLeft mins",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = {
                    if(userLocation!=null){
                        val distanceInMeters = GeoFireUtils.getDistanceBetween(
                            GeoLocation(userLocation.latitude, userLocation.longitude),
                            GeoLocation(selectedHotspot.latitude, selectedHotspot.longitude)
                        )

                        if (distanceInMeters <= selectedHotspot.radiusMeters) {
                            onNavigateChat(selectedHotspot.id)
                        } else {
                            Toast.makeText(
                                context,
                                "You are too far away! Get within ${selectedHotspot.radiusMeters}m to join.",
                                android.widget.Toast.LENGTH_SHORT
                            ).show()
                        }

                    }
              },
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Text("Join Hotspot", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(16.dp))
            
        } else {
            // SHOW LIST AND FILTERS
        // ── Anonymous Profile Summary ──
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Avatar circle
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Profile",
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Amber Wolf",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "🧘 Chill vibes",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Create Hotspot FAB
            FloatingActionButton(
                onClick = onCreateHotspotClick,
                containerColor = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Create Hotspot"
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Search Radius: ${searchRadiusKm.toInt()} km",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
            Slider(
                value = searchRadiusKm.toFloat(),
                onValueChange = { onSearchRadiusChanged(it.toDouble()) },
                valueRange = 1f..50f,
                steps = 48,
                modifier = Modifier.fillMaxWidth()
            )
        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Filter by interest",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(8.dp))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(end = 8.dp)
        ) {
            items(categories) { category ->
                val catColor = categoryToColor(category.name.lowercase())
                FilterChip(
                    selected = selectedCategory == category.name,
                    onClick = { onCategorySelected(category.name) },
                    label = {
                        Text("${category.emoji} ${category.name}")
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = catColor.copy(alpha = 0.2f),
                        selectedLabelColor = catColor
                    )
                )
            }
        }


        Text(
            text = "Nearby Hotspots",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))

        val filteredHotspots = if (selectedCategory != null) {
            hotspots.filter { it.category == selectedCategory }
        } else {
            hotspots
        }

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 32.dp)
            ) {
                items(filteredHotspots) { hotspot ->
                    HotspotCard(hotspot = hotspot, categories = categories)
                }
            }
        }
    }
}

// ── Single Hotspot Card ──
@Composable
private fun HotspotCard(hotspot: Hotspot, categories: List<HotspotCategory>) {
    val category = categories.find { it.name.lowercase() == hotspot.category }
    val categoryColor = categoryToColor(hotspot.category)

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Category color indicator
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(categoryColor.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = category?.emoji ?: "📍",
                    style = MaterialTheme.typography.titleMedium
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = hotspot.name,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "${hotspot.memberCount} people · ${hotspot.type}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            // Active indicator dot
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(
                        if (hotspot.memberCount > 10) Color(0xFF00E676)
                        else Color(0xFFFFAB40)
                    )
            )
        }
    }
}