package com.example.chitprime.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.chitprime.model.Group
import com.example.chitprime.model.Transaction
import com.example.chitprime.model.User
import com.example.chitprime.repository.FirestoreRepository
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

@HiltViewModel
class AdminViewModel @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val firestoreRepository: FirestoreRepository
) : ViewModel() {

    private val _pendingKycUsers = MutableLiveData<List<User>>()
    val pendingKycUsers: LiveData<List<User>> = _pendingKycUsers

    private val _allUsers = MutableLiveData<List<User>>()
    val allUsers: LiveData<List<User>> = _allUsers

    private val _allGroups = MutableLiveData<List<Group>>()
    val allGroups: LiveData<List<Group>> = _allGroups

    private val _allTransactions = MutableLiveData<List<Transaction>>()
    val allTransactions: LiveData<List<Transaction>> = _allTransactions

    // Dashboard metrics
    private val _totalUsers = MutableLiveData<Int>()
    val totalUsers: LiveData<Int> = _totalUsers

    private val _totalGroups = MutableLiveData<Int>()
    val totalGroups: LiveData<Int> = _totalGroups

    private val _totalTransactionVolume = MutableLiveData<Double>()
    val totalTransactionVolume: LiveData<Double> = _totalTransactionVolume

    private val _activeAuctions = MutableLiveData<Int>()
    val activeAuctions: LiveData<Int> = _activeAuctions

    private val _successRate = MutableLiveData<Double>()
    val successRate: LiveData<Double> = _successRate

    fun fetchPendingKyc() {
        viewModelScope.launch {
            try {
                val snapshot = firestore.collection("users")
                    .whereEqualTo("kycStatus", "PENDING")
                    .get()
                    .await()
                _pendingKycUsers.value = snapshot.toObjects(User::class.java)
            } catch (e: Exception) {
                // Handle error
            }
        }
    }

    fun fetchAllUsers() {
        viewModelScope.launch {
            try {
                val users = firestoreRepository.getAllUsers().collect { users ->
                    _allUsers.value = users
                    _totalUsers.value = users.size
                }
            } catch (e: Exception) {
                // Handle error
            }
        }
    }

    fun fetchAllGroups() {
        viewModelScope.launch {
            try {
                val groups = firestoreRepository.getAllGroups().collect { groups ->
                    _allGroups.value = groups
                    _totalGroups.value = groups.size
                    _activeAuctions.value = groups.count { it.status == "active" && it.auctionDate != null }
                }
            } catch (e: Exception) {
                // Handle error
            }
        }
    }

    fun fetchAllTransactions() {
        viewModelScope.launch {
            try {
                val transactions = firestoreRepository.getAllTransactions().collect { transactions ->
                    _allTransactions.value = transactions

                    // Calculate metrics
                    val totalVolume = transactions.filter { it.status == "PAID" }.sumOf { it.amount }
                    _totalTransactionVolume.value = totalVolume

                    val totalTransactions = transactions.size
                    val successfulTransactions = transactions.count { it.status == "PAID" }
                    _successRate.value = if (totalTransactions > 0) (successfulTransactions.toDouble() / totalTransactions) * 100 else 0.0
                }
            } catch (e: Exception) {
                // Handle error
            }
        }
    }

    fun updateKycStatus(uid: String, status: String, reason: String? = null) {
        viewModelScope.launch {
            val updates = hashMapOf<String, Any>(
                "kycStatus" to status,
                "verified" to (status == "APPROVED")
            )
            reason?.let { updates["rejectionReason"] = it }

            firestore.collection("users").document(uid).update(updates).await()
            fetchPendingKyc()
            fetchAllUsers()
        }
    }

    fun updateBlockStatus(uid: String, isBlocked: Boolean) {
        viewModelScope.launch {
            firestore.collection("users").document(uid).update("isBlocked", isBlocked).await()
            fetchAllUsers()
        }
    }

    fun suspendUser(uid: String) {
        updateBlockStatus(uid, true)
    }

    fun deleteUser(uid: String) {
        viewModelScope.launch {
            try {
                firestore.collection("users").document(uid).delete().await()
                fetchAllUsers()
            } catch (e: Exception) {
                // Handle error
            }
        }
    }

    fun createGroup(group: Group) {
        viewModelScope.launch {
            firestore.collection("groups").document(group.groupId).set(group).await()
            fetchAllGroups()
        }
    }

    fun deleteGroup(groupId: String) {
        viewModelScope.launch {
            try {
                firestore.collection("groups").document(groupId).delete().await()
                fetchAllGroups()
            } catch (e: Exception) {
                // Handle error
            }
        }
    }

    fun forceCompleteGroup(groupId: String) {
        viewModelScope.launch {
            try {
                firestore.collection("groups").document(groupId).update("status", "completed").await()
                fetchAllGroups()
            } catch (e: Exception) {
                // Handle error
            }
        }
    }

    fun resetToDemoData() {
        // This would reset all data to demo state
        // Implementation would depend on specific requirements
    }

    init {
        fetchAllUsers()
        fetchAllGroups()
        fetchAllTransactions()
        fetchPendingKyc()
    }
}
