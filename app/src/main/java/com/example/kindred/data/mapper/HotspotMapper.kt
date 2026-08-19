package com.example.kindred.data.mapper

import com.example.kindred.data.local.HotspotEntity
import com.example.kindred.data.remote.model.FirestoreHotspot
import com.example.kindred.domain.model.Hotspot
import com.example.kindred.util.GeoHashUtil
import com.google.firebase.Timestamp
import com.google.firebase.firestore.GeoPoint
import java.util.Date


fun FirestoreHotspot.toDomain(): Hotspot {
    return Hotspot(
        id = this.id,
        name = this.name,
        category = this.category,
        createdBy = this.createdBy,
        latitude = this.center.latitude,
        longitude = this.center.longitude,
        geohash = this.geohash,
        expiresAt = this.expiresAt.toDate().time,
        radiusMeters = this.radiusMeters,
        memberCount = this.memberCount,
        type = this.type,
    )
}

fun Hotspot.toFirestoreMap(): Map<String, Any> {
    return mapOf(
        "name" to this.name,
        "category" to this.category,
        "createdBy" to this.createdBy,
        "center" to GeoPoint(this.latitude, this.longitude),
        "geohash" to GeoHashUtil.encode(this.latitude, this.longitude,9),
        "radiusMeters" to this.radiusMeters,
        "expiresAt" to if (this.expiresAt != null) {
            Timestamp(Date(this.expiresAt))
        } else {
            Timestamp.now()
        },
        "memberCount" to this.memberCount,
        "type" to this.type
    )
}


fun HotspotEntity.toDomain(): Hotspot {
    return Hotspot(
        id = this.id, name = this.name, category = this.category, createdBy = this.createdBy,
        latitude = this.latitude, longitude = this.longitude, geohash = this.geohash,
        radiusMeters = this.radiusMeters, expiresAt = this.expiresAt,
        memberCount = this.memberCount, type = this.type
    )
}

fun Hotspot.toEntity(): HotspotEntity {
    return HotspotEntity(
        id = this.id, name = this.name, category = this.category, createdBy = this.createdBy,
        latitude = this.latitude, longitude = this.longitude, geohash = this.geohash,
        radiusMeters = this.radiusMeters, expiresAt = this.expiresAt,
        memberCount = this.memberCount, type = this.type
    )
}
