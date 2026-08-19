package com.example.kindred.data.remote

import com.example.kindred.data.remote.model.FirestoreMessage
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class FirestoreChatDataSource @Inject constructor(
    private val firebaseFirestore: FirebaseFirestore
) {
    fun observeMessages(hotspotId: String,limit: Long): Flow<List<FirestoreMessage>> = callbackFlow{
        val listenerRegistration=firebaseFirestore
                .collection("hotspots")
                .document(hotspotId)
                .collection("messages")
                .orderBy("timestamp")
                .limitToLast(limit)
                .addSnapshotListener { snapshots, error ->
                    if(error!=null){
                        close(error)
                        return@addSnapshotListener
                    }

                    if(snapshots!=null){
                        val message=snapshots.documents.mapNotNull {doc->
                            doc.toObject(FirestoreMessage::class.java)
                        }
                        trySend(message)
                    }
                }

        awaitClose {
            listenerRegistration.remove()
        }
    }
    suspend fun sendMessage(hotspotId: String, message: Map<String, Any>){
        firebaseFirestore.collection("hotspots").document(hotspotId).collection("messages").add(message).await()
    }
    
    suspend fun updateTypingStatus(hotspotId: String, uid: String, isTyping: Boolean){
        firebaseFirestore
            .collection("hotspots")
            .document(hotspotId)
            .collection("members")
            .document(uid)
            .update("isTyping", isTyping)
            .await()
    }

    fun observeTypingMembers(hotspotId: String): Flow<List<String>> =callbackFlow {
        val listenerRegistration= firebaseFirestore
            .collection("hotspots")
            .document(hotspotId)
            .collection("members")
            .whereEqualTo("isTyping", true)
            .addSnapshotListener { snapshot, error ->
                if(error != null){
                    close(error)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val typists = snapshot.documents.mapNotNull { doc ->
                        doc.getString("anonDisplayName")
                    }
                    trySend(typists)
                }
            }

        awaitClose {
            listenerRegistration.remove()
        }
    }
}