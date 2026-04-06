package com.example.chitprime.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.chitprime.model.Group
import com.example.chitprime.repository.FirestoreRepository
import com.example.chitprime.repository.GroupRepository
import com.example.chitprime.utils.Resource
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import java.util.*
import javax.inject.Inject

@HiltViewModel
class GroupViewModel @Inject constructor(
    private val repository: GroupRepository,
    private val firestoreRepository: FirestoreRepository,
    private val auth: FirebaseAuth
) : ViewModel() {

    private val _groups = MutableLiveData<Resource<List<Group>>>()
    val groups: LiveData<Resource<List<Group>>> = _groups

    private val _createGroupStatus = MutableLiveData<Resource<String>>()
    val createGroupStatus: LiveData<Resource<String>> = _createGroupStatus

    private val _groupDetails = MutableLiveData<Resource<Group>>()
    val groupDetails: LiveData<Resource<Group>> = _groupDetails

    fun fetchGroups() {
        _groups.value = Resource.Loading()
        viewModelScope.launch {
            try {
                val result = repository.getGroups()
                _groups.value = Resource.Success(result)
            } catch (e: Exception) {
                _groups.value = Resource.Error(e.message ?: "Failed to fetch groups")
            }
        }
    }

    fun createGroup(
        groupName: String,
        description: String,
        monthlyContribution: Double,
        totalMembers: Int,
        durationMonths: Int,
        auctionType: String,
        startDate: Long
    ) {
        val userId = auth.currentUser?.uid ?: return
        _createGroupStatus.value = Resource.Loading()

        viewModelScope.launch {
            try {
                // Generate unique group ID
                val groupId = "GRP-${System.currentTimeMillis()}"

                val group = Group(
                    groupId = groupId,
                    groupName = groupName,
                    groupType = auctionType,
                    totalMembers = totalMembers,
                    contributionAmount = monthlyContribution,
                    durationMonths = durationMonths,
                    startDate = startDate,
                    status = "pending",
                    membersList = listOf(userId),
                    adminId = userId
                )

                val result = firestoreRepository.createGroup(group)
                if (result.isNotEmpty()) {
                    _createGroupStatus.value = Resource.Success("Group created successfully with code: ${groupId}")
                } else {
                    _createGroupStatus.value = Resource.Error("Failed to create group")
                }
            } catch (e: Exception) {
                _createGroupStatus.value = Resource.Error(e.message ?: "Failed to create group")
            }
        }
    }

    fun getGroupDetails(groupId: String) {
        _groupDetails.value = Resource.Loading()
        viewModelScope.launch {
            try {
                val group = firestoreRepository.getAllGroups().collect { groups ->
                    val foundGroup = groups.find { it.groupId == groupId }
                    if (foundGroup != null) {
                        _groupDetails.value = Resource.Success(foundGroup)
                    } else {
                        _groupDetails.value = Resource.Error("Group not found")
                    }
                }
            } catch (e: Exception) {
                _groupDetails.value = Resource.Error(e.message ?: "Failed to load group details")
            }
        }
    }

    fun joinGroup(groupId: String) {
        val userId = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            try {
                val result = firestoreRepository.joinGroup(groupId, userId)
                if (result == "Success") {
                    getGroupDetails(groupId) // Refresh group details
                }
            } catch (e: Exception) {
                // Handle error
            }
        }
    }
}
