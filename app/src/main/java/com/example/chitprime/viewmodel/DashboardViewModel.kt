package com.example.chitprime.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.chitprime.model.Group
import com.example.chitprime.model.User
import com.example.chitprime.repository.FirestoreRepository
import com.example.chitprime.utils.Resource
import com.example.chitprime.utils.SessionManager
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val repository: FirestoreRepository,
    private val auth: FirebaseAuth,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _userId = MutableStateFlow(getCurrentUserId())

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val userData: LiveData<User?> = _userId.flatMapLatest { uid ->
        repository.getUserData(uid)
    }.asLiveData()

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val activeGroups: LiveData<List<Group>> = _userId.flatMapLatest { uid ->
        repository.getActiveGroups(uid)
    }.asLiveData()

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val availableGroups: LiveData<List<Group>> = repository.getAvailableGroups().asLiveData()

    private val _joinStatus = MutableLiveData<Resource<String>>()
    val joinStatus: LiveData<Resource<String>> = _joinStatus

    // Dashboard calculations
    private val _totalActiveGroups = MutableLiveData<Int>()
    val totalActiveGroups: LiveData<Int> = _totalActiveGroups

    private val _totalContributions = MutableLiveData<Double>()
    val totalContributions: LiveData<Double> = _totalContributions

    private val _upcomingAuctions = MutableLiveData<Int>()
    val upcomingAuctions: LiveData<Int> = _upcomingAuctions

    private val _creditScore = MutableLiveData<Int>()
    val creditScore: LiveData<Int> = _creditScore

    private fun getCurrentUserId(): String {
        // First try to get from SessionManager (for mock users)
        val sessionUserId = sessionManager.getUserId()
        if (!sessionUserId.isNullOrEmpty()) {
            return sessionUserId
        }
        // Fallback to Firebase Auth
        return auth.currentUser?.uid ?: ""
    }

    fun joinGroup(groupId: String) {
        val uid = getCurrentUserId()
        if (uid.isEmpty()) {
            _joinStatus.value = Resource.Error("User not logged in")
            return
        }

        _joinStatus.value = Resource.Loading()
        viewModelScope.launch {
            try {
                val result = repository.joinGroup(groupId, uid)
                if (result == "Success") {
                    _joinStatus.value = Resource.Success("Joined successfully")
                    refreshData()
                } else {
                    _joinStatus.value = Resource.Error(result)
                }
            } catch (e: Exception) {
                _joinStatus.value = Resource.Error(e.message ?: "Failed to join group")
            }
        }
    }

    fun refreshData() {
        _userId.value = getCurrentUserId()
        calculateDashboardMetrics()
    }

    private fun calculateDashboardMetrics() {
        val uid = getCurrentUserId()
        if (uid.isEmpty()) return

        viewModelScope.launch {
            try {
                // Get user's active groups
                val activeGroups = repository.getActiveGroups(uid).asLiveData().value ?: emptyList()
                _totalActiveGroups.value = activeGroups.size

                // Calculate total contributions
                val transactions = repository.getTransactions(uid).asLiveData().value ?: emptyList()
                val totalPaid = transactions.filter { it.status == "PAID" }.sumOf { it.amount }
                _totalContributions.value = totalPaid

                // Count upcoming auctions (within next 7 days)
                val currentTime = System.currentTimeMillis()
                val sevenDaysFromNow = currentTime + (7 * 24 * 60 * 60 * 1000L)
                val upcomingAuctionCount = activeGroups.count { group ->
                    group.auctionDate != null && group.auctionDate!! in currentTime..sevenDaysFromNow
                }
                _upcomingAuctions.value = upcomingAuctionCount

                // Get user's credit score
                val user = repository.getUserData(uid).asLiveData().value
                _creditScore.value = user?.creditScore ?: 0

            } catch (e: Exception) {
                // Handle error silently for now
            }
        }
    }

    init {
        calculateDashboardMetrics()
    }
}
