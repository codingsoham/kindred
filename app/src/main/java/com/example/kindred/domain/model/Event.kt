package com.example.kindred.domain.model

data class Event(
    val id: String,
    val title: String,
    val time: Long,
    val venueId: String,
    val venueName: String,
    val rsvpList: List<String>,
    val hotspotId: String
)
