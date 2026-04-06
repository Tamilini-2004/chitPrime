package com.example.chitprime.repository

import com.example.chitprime.model.Group
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GroupRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    private val groupCollection = firestore.collection("groups")

    suspend fun createGroup(group: Group) {
        groupCollection.document(group.groupId).set(group).await()
    }

    suspend fun getGroups() = groupCollection.get().await().toObjects(Group::class.java)

    // Logic for joining groups, bidding, etc.
}
