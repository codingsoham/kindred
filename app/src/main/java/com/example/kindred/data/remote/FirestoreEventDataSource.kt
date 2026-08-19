package com.example.kindred.data.remote

import com.example.kindred.data.remote.model.FirestoreEvent
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class FirestoreEventDataSource @Inject constructor(
    private val firebaseFirestore: FirebaseFirestore
) {
    fun observeEvents(hotspotId: String): Flow<List<FirestoreEvent>> = callbackFlow{
        val listenerRegistration= firebaseFirestore
            .collection("hotspots")
            .document(hotspotId)
            .collection("events")
            .addSnapshotListener { snapshots, error ->
                if(error!=null){
                    close(error)
                    return@addSnapshotListener
                }

                if(snapshots!=null){
                    val event=snapshots.documents.mapNotNull {doc->
                        doc.toObject(FirestoreEvent::class.java)
                    }

                    trySend(event)
                }
            }
            
        awaitClose {
            listenerRegistration.remove()
        }
    }
    suspend fun createEvent(hotspotId: String, eventData: Map<String, Any>){
        firebaseFirestore.collection("hotspots").document(hotspotId).collection("events").add(eventData).await()
    }
    
    suspend fun rsvp(hotspotId: String, eventId: String, uid: String){
        // Uses arrayUnion to safely add the uid to the rsvpList array in Firestore
        firebaseFirestore.collection("hotspots").document(hotspotId).collection("events").document(eventId)
            .update("rsvpList", FieldValue.arrayUnion(uid))
            .await()
    }
    
    suspend fun cancelRsvp(hotspotId: String, eventId: String, uid: String){
        // Uses arrayRemove to safely remove the uid from the rsvpList array in Firestore
        firebaseFirestore.collection("hotspots").document(hotspotId).collection("events").document(eventId)
            .update("rsvpList", FieldValue.arrayRemove(uid))
            .await()
    }
}