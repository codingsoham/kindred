package com.example.kindred.data.mapper

import com.example.kindred.data.remote.model.FirestoreMember
import com.example.kindred.domain.model.AnonProfile

fun FirestoreMember.toDomain(): AnonProfile {
    return AnonProfile(
        anonymousId = this.anonymousId,
        displayName = this.anonDisplayName,
        mood = this.mood,
        avatarColor = "Blue",
        avatarAnimal = "Wolf"
    )
}

fun AnonProfile.toFirestoreMap(): Map<String, Any> {
    return mapOf(
        "anonymousId" to this.anonymousId,
        "anonDisplayName" to this.displayName,
        "mood" to this.mood,
        "joinedAt" to com.google.firebase.Timestamp.now(),
        "isTyping" to false
    )
}


