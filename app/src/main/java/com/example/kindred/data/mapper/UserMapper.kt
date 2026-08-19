package com.example.kindred.data.mapper

import com.example.kindred.data.remote.model.FirestoreUser
import com.example.kindred.domain.model.User
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseUser
import java.util.Date

fun FirebaseUser.toDomain(): User {
    return User(
        uid=uid,
        trustScore = 0,
        createdAt = metadata?.creationTimestamp ?:0L,
        activeHotspotId = null
    )
}

fun FirestoreUser.toDomain(): User {
    return User(
        uid = this.uid,
        trustScore = this.trustScore,
        createdAt = this.createdAt.toDate().time,
        activeHotspotId = this.activeHotspotId
    )
}

fun User.toFirestoreMap(): Map<String, Any> {
    return mapOf(
        "trustScore" to this.trustScore,
        "createdAt" to Timestamp(Date(this.createdAt)),
        "activeHotspotId" to this.activeHotspotId
    ) as Map<String, Any>
}
