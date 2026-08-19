package com.example.kindred.domain.usecase

import com.example.kindred.domain.model.Hotspot
import kotlinx.coroutines.delay
import javax.inject.Inject

class GetNearbyHotspotsUseCase @Inject constructor() {
    
    // Mocking a network/database call
    suspend operator fun invoke(): List<Hotspot> {
        delay(500) // Simulate network delay
        return listOf(
            // Connaught Place
            Hotspot("1", "Chill Music Corner", "music", "user1", 28.6304, 77.2177, "", 300, null, 12, "permanent"),
            // Hauz Khas Village
            Hotspot("2", "Gamers Hub", "gaming", "user2", 28.5494, 77.2001, "", 250, null, 8, "temporary"),
            // India Gate
            Hotspot("3", "Morning Run Club", "gym", "user3", 28.6129, 77.2295, "", 400, null, 5, "permanent"),
            // Majnu ka Tilla
            Hotspot("4", "Book Exchange", "books", "user4", 28.7027, 77.2267, "", 200, null, 3, "temporary"),
            // Vasant Kunj
            Hotspot("5", "Late Night Vibes", "nightlife", "user5", 28.5245, 77.1565, "", 350, null, 19, "permanent")
        )
    }
}
