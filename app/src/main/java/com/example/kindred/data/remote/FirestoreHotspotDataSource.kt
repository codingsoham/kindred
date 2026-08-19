package com.example.kindred.data.remote

import com.example.kindred.data.remote.model.FirestoreHotspot
import com.example.kindred.util.GeoHashUtil
import com.firebase.geofire.GeoFireUtils
import com.firebase.geofire.GeoLocation
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class FirestoreHotspotDataSource @Inject constructor(
    private val firebaseFirestore: FirebaseFirestore
) {
    fun observeHotspots(lat: Double, lng: Double, radiusKm: Double): Flow<List<FirestoreHotspot>> {
        val bounds= GeoHashUtil.queryBounds(lat, lng, radiusKm)

        val flows:List<Flow<List<FirestoreHotspot>>> = bounds.map {bound->
            callbackFlow {
                val listenerRegistration = firebaseFirestore
                    .collection("hotspots")
                    .orderBy("geohash")
                    .startAt(bound.first)
                    .endAt(bound.second)
                    .addSnapshotListener { snapshot, error ->
                        if (error != null) {
                            close(error)
                            return@addSnapshotListener
                        }

                        if (snapshot != null) {
                            val hotspot = snapshot.documents.mapNotNull { doc ->
                                doc.toObject(FirestoreHotspot::class.java)
                            }

                            trySend((hotspot))
                        }
                    }

                awaitClose {
                    listenerRegistration.remove()
                }
            }
        }

        return combine(flows){ arrayOfLists ->
            val allHotspots = arrayOfLists.flatMap { it.toList()}

            val center = GeoLocation(lat, lng)
            val radiusInMeters = radiusKm * 1000.0
            val currentTime = Timestamp.now()
            allHotspots.filter { hotspot ->
                val docLocation = GeoLocation(hotspot.center.latitude, hotspot.center.longitude)
                val distanceInMeters = GeoFireUtils.getDistanceBetween(docLocation, center)

                distanceInMeters <= radiusInMeters && (hotspot.type == "permanent" || hotspot.expiresAt > currentTime)
            }
        }
    }

    suspend fun createHotspot(data: Map<String,Any>): String{
        val documentReference=firebaseFirestore.collection("hotspots").add(data).await()

        return documentReference.id
    }

    suspend fun getHotspot(id: String): FirestoreHotspot?{
        val hotspotReference= firebaseFirestore.collection("hotspots").document(id).get().await()
        return hotspotReference.toObject(FirestoreHotspot::class.java)
    }
    suspend fun joinHotspot(hotspotId: String,uid: String,memberData: Map<String, Any>){
        val memberRef=firebaseFirestore.collection("hotspots").document(hotspotId).collection("members").document(uid)
        val hotspotRef=firebaseFirestore.collection("hotspots").document(hotspotId)

        val batch=firebaseFirestore.batch()

        batch.set(memberRef,memberData)
        batch.update(hotspotRef,"memberCount", FieldValue.increment(1))

        batch.commit().await()
    }
    suspend fun leaveHotspot(hotspotId: String,uid: String){
        val memberRef=firebaseFirestore.collection("hotspots").document(hotspotId).collection("members").document(uid)
        val hotspotRef=firebaseFirestore.collection("hotspots").document(hotspotId)

        val batch=firebaseFirestore.batch()

        batch.delete(memberRef)
        batch.update(hotspotRef,"memberCount", FieldValue.increment(-1))

        batch.commit().await()
    }

    suspend fun requestIdentityReveal(hotspotId: String,currentUid: String,targetUid: String) {
        val currentMemberRef = firebaseFirestore
            .collection("hotspots").document(hotspotId)
            .collection("members").document(currentUid)

        val targetMemberRef = firebaseFirestore
            .collection("hotspots").document(hotspotId)
            .collection("members").document(targetUid)

        firebaseFirestore.runTransaction { transaction ->
            val currentMemberSnapshot = transaction.get(currentMemberRef)
            val targetMemberSnapshot = transaction.get(targetMemberRef)

            val currentRequestedBy =
                currentMemberSnapshot.get("revealRequestedBy") as? List<String> ?: emptyList()
            val currentRevealedTo =
                currentMemberSnapshot.get("revealedTo") as? List<String> ?: emptyList()
            val targetRevealedTo =
                targetMemberSnapshot.get("revealedTo") as? List<String> ?: emptyList()


            if (currentRequestedBy.contains(targetUid)) {
                val newCurrentRevealedTo = currentRevealedTo + targetUid
                val newCurrentRequestedBy = currentRequestedBy - targetUid
                val newTargetRevealedTo = targetRevealedTo + currentUid

                transaction.update(currentMemberRef, "revealedTo", newCurrentRevealedTo)
                transaction.update(currentMemberRef, "revealRequestedBy", newCurrentRequestedBy)
                transaction.update(targetMemberRef, "revealedTo", newTargetRevealedTo)


            } else {
                transaction.update(
                    targetMemberRef,
                    "revealRequestedBy",
                    FieldValue.arrayUnion(currentUid)
                )
            }
        }.await()
    }
    suspend fun getMemberProfile(hotspotId: String, uid: String): Map<String, Any>? {
        val snapshot = firebaseFirestore.collection("hotspots")
            .document(hotspotId)
            .collection("members")
            .document(uid)
            .get()
            .await()

        return if (snapshot.exists()) snapshot.data else null
    }
}