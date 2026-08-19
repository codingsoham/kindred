package com.example.kindred.data.remote.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId

data class FirestoreEvent(
    @DocumentId
    val id: String = "",
    val title: String = "",
    val time: Timestamp = Timestamp.now(),
    val venueId: String = "",
    val venueName: String = "",
    val rsvpList: List<String> = emptyList(),
    val hotspotId: String = ""
)
