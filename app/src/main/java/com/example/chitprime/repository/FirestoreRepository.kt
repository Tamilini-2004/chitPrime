package com.example.chitprime.repository

import com.example.chitprime.model.*
import com.example.chitprime.utils.LocalDatabase
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirestoreRepository @Inject constructor(
    private val localDatabase: LocalDatabase,
    private val firestore: FirebaseFirestore
) {

    fun getUserData(userId: String): Flow<User?> = callbackFlow {
        // Check local mock users first for prototype
        val mockUser = localDatabase.getUser(userId)
        if (mockUser != null) {
            trySend(mockUser)
            awaitClose { }
            return@callbackFlow
        }

        val listener = firestore.collection("users").document(userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(null)
                    return@addSnapshotListener
                }
                val user = snapshot?.toObject(User::class.java)
                trySend(user)
            }
        awaitClose { listener.remove() }
    }

    fun getActiveGroups(userId: String): Flow<List<Group>> = callbackFlow {
        // For prototype, also check local data
        val localGroups = localDatabase.getGroups().filter { group ->
            group.membersList.contains(userId) && group.status == "active"
        }
        if (localGroups.isNotEmpty()) {
            trySend(localGroups)
        }

        val listener = firestore.collection("groups")
            .whereArrayContains("membersList", userId)
            .whereEqualTo("status", "active")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val firebaseGroups = snapshot?.toObjects(Group::class.java) ?: emptyList()
                trySend(firebaseGroups)
            }
        awaitClose { listener.remove() }
    }

    fun getAvailableGroups(): Flow<List<Group>> = callbackFlow {
        // First emit local data immediately
        val localGroups = localDatabase.getGroups().filter { group ->
            group.status == "open" || group.status == "pending"
        }
        trySend(localGroups)

        // Then listen to Firebase and merge with local data
        val listener = firestore.collection("groups")
            .whereIn("status", listOf("open", "pending"))
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    // Keep local data if Firebase fails
                    trySend(localGroups)
                    return@addSnapshotListener
                }
                val firebaseGroups = snapshot?.toObjects(Group::class.java) ?: emptyList()

                // Merge Firebase and local data, preferring Firebase for duplicates
                val mergedGroups = (firebaseGroups + localGroups).distinctBy { it.groupId }
                trySend(mergedGroups)
            }
        awaitClose { listener.remove() }
    }

    suspend fun joinGroup(groupId: String, userId: String): String {
        // Try Firebase first
        try {
            val groupRef = firestore.collection("groups").document(groupId)
            val result = firestore.runTransaction { transaction ->
                val snapshot = transaction.get(groupRef)
                val group = snapshot.toObject(Group::class.java) ?: return@runTransaction "Group not found"

                val members = group.membersList.toMutableList()

                if (members.contains(userId)) {
                    return@runTransaction "Already a member"
                }

                if (members.size >= group.totalMembers) {
                    return@runTransaction "Group is full"
                }

                members.add(userId)
                transaction.update(groupRef, "membersList", members)

                if (members.size == group.totalMembers) {
                    transaction.update(groupRef, "status", "active")
                }

                "Success"
            }.await()
            return result
        } catch (e: Exception) {
            // Fallback to local database for prototype
            val group = localDatabase.getGroup(groupId) ?: return "Group not found"

            val members = group.membersList.toMutableList()

            if (members.contains(userId)) {
                return "Already a member"
            }

            if (members.size >= group.totalMembers) {
                return "Group is full"
            }

            members.add(userId)
            val updatedGroup = group.copy(
                membersList = members,
                status = if (members.size == group.totalMembers) "active" else group.status
            )
            localDatabase.updateGroup(updatedGroup)

            return "Success"
        }
    }

    suspend fun scheduleAuction(groupId: String, date: Long) {
        try {
            firestore.collection("groups").document(groupId).update(
                mapOf(
                    "auctionDate" to date,
                    "status" to "scheduled"
                )
            ).await()
        } catch (e: Exception) {
            // Fallback to local
            val group = localDatabase.getGroup(groupId) ?: return
            val updatedGroup = group.copy(
                auctionDate = date,
                status = "scheduled"
            )
            localDatabase.updateGroup(updatedGroup)
        }
    }

    suspend fun postContribution(transaction: Transaction) {
        try {
            firestore.collection("transactions").document(transaction.transactionId).set(transaction).await()
        } catch (e: Exception) {
            // Fallback to local
            localDatabase.addPayment(transaction)
        }
    }

    fun getTransactions(userId: String): Flow<List<Transaction>> = callbackFlow {
        // For prototype, also check local data
        val localTransactions = localDatabase.getUserPayments(userId)
        if (localTransactions.isNotEmpty()) {
            trySend(localTransactions)
        }

        val listener = firestore.collection("transactions")
            .whereEqualTo("userId", userId)
            .orderBy("date", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val firebaseTransactions = snapshot?.toObjects(Transaction::class.java) ?: emptyList()
                trySend(firebaseTransactions)
            }
        awaitClose { listener.remove() }
    }

    suspend fun placeBid(bid: Bid) {
        try {
            firestore.collection("bids").document(bid.bidId).set(bid).await()
        } catch (e: Exception) {
            // Fallback to local
            localDatabase.addBid(bid)
        }
    }

    fun getBidsForGroup(groupId: String): Flow<List<Bid>> = callbackFlow {
        // For prototype, also check local data
        val localBids = localDatabase.getBidsForGroup(groupId)
        if (localBids.isNotEmpty()) {
            trySend(localBids)
        }

        val listener = firestore.collection("bids")
            .whereEqualTo("groupId", groupId)
            .orderBy("amount", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val firebaseBids = snapshot?.toObjects(Bid::class.java) ?: emptyList()
                trySend(firebaseBids)
            }
        awaitClose { listener.remove() }
    }

    fun getNotifications(userId: String): Flow<List<Notification>> = flow {
        emit(localDatabase.getUserNotifications(userId))
    }

    suspend fun markNotificationAsRead(notificationId: String) {
        localDatabase.markNotificationAsRead(notificationId)
    }

    suspend fun createGroup(group: Group): String {
        try {
            firestore.collection("groups").document(group.groupId).set(group).await()
            return group.groupId
        } catch (e: Exception) {
            // Fallback to local database for prototype
            val groups = localDatabase.getGroups().toMutableList()
            groups.add(group)
            localDatabase.saveGroups(groups)
            return group.groupId
        }
    }

    fun getAllGroups(): Flow<List<Group>> = callbackFlow {
        // For prototype, also check local data
        val localGroups = localDatabase.getGroups()
        if (localGroups.isNotEmpty()) {
            trySend(localGroups)
        }

        val listener = firestore.collection("groups")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val firebaseGroups = snapshot?.toObjects(Group::class.java) ?: emptyList()
                trySend(firebaseGroups)
            }
        awaitClose { listener.remove() }
    }

    fun getAllUsers(): Flow<List<User>> = callbackFlow {
        // For prototype, also check local data
        val localUsers = localDatabase.getUsers()
        if (localUsers.isNotEmpty()) {
            trySend(localUsers)
        }

        val listener = firestore.collection("users")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val firebaseUsers = snapshot?.toObjects(User::class.java) ?: emptyList()
                trySend(firebaseUsers)
            }
        awaitClose { listener.remove() }
    }

    fun getAllTransactions(): Flow<List<Transaction>> = callbackFlow {
        // For prototype, also check local data
        val localTransactions = localDatabase.getPayments()
        if (localTransactions.isNotEmpty()) {
            trySend(localTransactions)
        }

        val listener = firestore.collection("transactions")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val firebaseTransactions = snapshot?.toObjects(Transaction::class.java) ?: emptyList()
                trySend(firebaseTransactions)
            }
        awaitClose { listener.remove() }
    }

    suspend fun updateUser(user: User) {
        try {
            firestore.collection("users").document(user.uid).set(user).await()
        } catch (e: Exception) {
            // Fallback to local
            localDatabase.updateUser(user)
        }
    }

    suspend fun updateGroup(group: Group) {
        try {
            firestore.collection("groups").document(group.groupId).set(group).await()
        } catch (e: Exception) {
            // Fallback to local
            localDatabase.updateGroup(group)
        }
    }
}
