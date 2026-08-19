package com.example.kindred.util

import com.firebase.geofire.GeoFireUtils
import com.firebase.geofire.GeoLocation

object GeoHashUtil {
    fun encode(latitude: Double, longitude: Double, precision: Int = 9): String {
        val fullHash = GeoFireUtils.getGeoHashForLocation(GeoLocation(latitude, longitude))
        return fullHash.take(precision)
    }
    fun queryBounds(latitude: Double, longitude: Double, radiusKm: Double): List<Pair<String, String>>{
        val center = GeoLocation(latitude, longitude)

        val radiusInMeters = radiusKm * 1000.0

        val bounds = GeoFireUtils.getGeoHashQueryBounds(center, radiusInMeters)

        return bounds.map { bound ->
            Pair(bound.startHash, bound.endHash)
        }
    }
}