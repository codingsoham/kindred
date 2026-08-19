package com.example.kindred.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.kindred.ui.auth.PhoneAuthScreen
import com.example.kindred.ui.chat.ChatScreen
import com.example.kindred.ui.hotspot.CreateHotspotScreen
import com.example.kindred.ui.hotspot.PickLocationScreen
import com.example.kindred.ui.map.MapScreen

@Composable
fun KindredNavGraph(
    navController: NavHostController,
    startDestination: String = "auth",
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable("auth") {
            PhoneAuthScreen(
                onNavigateToMap = {
                    navController.navigate("map") {
                        popUpTo("auth") { inclusive = true }
                    }
                }
            )
        }
        composable("map") {
            MapScreen(
                onNavigateToCreateHotspot = {
                    navController.navigate("create-hotspot")
                },
                onNavigateToChat = {hotspotId->
                    navController.navigate("chat/$hotspotId")
                }
            )
        }
        composable("create-hotspot") { backStackEntry ->
            // Observe result from pick-location screen
            val savedStateHandle = backStackEntry.savedStateHandle
            val pickedLat = savedStateHandle.get<Double>("picked_lat")
            val pickedLng = savedStateHandle.get<Double>("picked_lng")

            CreateHotspotScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onOpenMapPicker = {
                    navController.navigate("pick-location")
                },
                pickedLat = pickedLat,
                pickedLng = pickedLng
            )
        }
        composable("pick-location") {
            PickLocationScreen(
                onLocationPicked = { latLng ->
                    navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.set("picked_lat", latLng.latitude)
                    navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.set("picked_lng", latLng.longitude)
                    navController.popBackStack()
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
        composable("chat/{hotspotId}"){
            ChatScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
