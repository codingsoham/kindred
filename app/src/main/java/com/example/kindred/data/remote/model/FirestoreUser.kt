package com.example.kindred.data.remote.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId

data class FirestoreUser(
    @DocumentId
    val uid: String = "",
    val trustScore: Int = 0,
    val createdAt: Timestamp = Timestamp.now(),
    val activeHotspotId: String? = null
)
