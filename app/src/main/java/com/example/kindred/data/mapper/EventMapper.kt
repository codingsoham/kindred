package com.example.kindred.data.mapper

import com.example.kindred.data.remote.model.FirestoreEvent
import com.example.kindred.domain.model.Event

fun FirestoreEvent.toDomain(): Event {
    return Event(
        id = this.id,
        title = this.title,
        time = this.time.toDate().time,
        venueId = this.venueId,
        venueName = this.venueName,
        rsvpList = this.rsvpList,
        hotspotId = this.hotspotId
    )
}

fun Event.toFirestoreMap(): Map<String, Any> {
    return mapOf(
        "title" to this.title,
        "time" to com.google.firebase.Timestamp(java.util.Date(this.time)),
        "venueId" to this.venueId,
        "venueName" to this.venueName,
        "rsvpList" to this.rsvpList,
        "hotspotId" to this.hotspotId
    )
}
