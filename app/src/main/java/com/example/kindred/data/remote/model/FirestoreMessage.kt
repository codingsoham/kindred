package com.example.kindred.data.remote.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId

data class FirestoreMessage(
    @DocumentId
    val id: String="",
    val text: String="",
    val imageUrl: String?="",
    val anonymousId: String="",
    val anonDisplayName: String="",
    val timestamp: Timestamp=Timestamp.now()
)