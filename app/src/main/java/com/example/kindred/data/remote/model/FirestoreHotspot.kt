package com.example.kindred.data.remote.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.GeoPoint

data class FirestoreHotspot(
    @DocumentId
    val id: String="",
    val name: String="",
    val category: String="",
    val createdBy: String="",
    val center: GeoPoint = GeoPoint(0.0,0.0),
    val geohash: String="",
    val radiusMeters: Int=0,
    val expiresAt: Timestamp = Timestamp.now(),
    val memberCount: Int=0,
    val type: String="",
)