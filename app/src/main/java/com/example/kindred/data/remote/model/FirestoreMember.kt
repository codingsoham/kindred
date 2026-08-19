package com.example.kindred.data.remote.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId

data class FirestoreMember(
    @DocumentId
    val id: String="",
    val anonymousId: String="",
    val anonDisplayName: String="",
    val mood: String="",
    val joinedAt: Timestamp=Timestamp.now(),
    val isTyping: Boolean=false,
    val realName: String? = null,
    val realPhotoUrl: String? = null,
    val revealRequestedBy: List<String> = emptyList(),
    val revealedTo: List<String> = emptyList(),
)
