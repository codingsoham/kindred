package com.example.kindred.data.mapper

import com.example.kindred.data.local.MessageEntity
import com.example.kindred.data.remote.model.FirestoreMessage
import com.example.kindred.domain.model.Message
import com.google.firebase.Timestamp
import java.util.Date

fun FirestoreMessage.toDomain(): Message {
    return Message(
        id = this.id,
        text = this.text,
        imageUrl = this.imageUrl,
        anonymousId = this.anonymousId,
        anonDisplayName = this.anonDisplayName,
        timestamp = this.timestamp.toDate().time
    )
}

fun Message.toFirestoreMap(): Map<String, Any> {
    return mapOf(
        "text" to this.text,
        "imageUrl" to this.imageUrl,
        "anonymousId" to this.anonymousId,
        "anonDisplayName" to this.anonDisplayName,
        "timestamp" to Timestamp(Date(this.timestamp))
    ) as Map<String, Any>
}

fun MessageEntity.toDomain(): Message {
    return Message(
        id = this.id,
        text = this.text,
        imageUrl = this.imageUrl,
        anonymousId = this.anonymousId,
        anonDisplayName = this.anonDisplayName,
        timestamp = this.timestamp
    )
}
fun Message.toEntity(hotspotId: String): MessageEntity {
    return MessageEntity(
        id = this.id,
        hotspotId = hotspotId,
        text = this.text,
        imageUrl = this.imageUrl,
        anonymousId = this.anonymousId,
        anonDisplayName = this.anonDisplayName,
        timestamp = this.timestamp
    )
}

