package com.example.chitprime.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.chitprime.model.Notification
import com.example.chitprime.repository.FirestoreRepository
import com.example.chitprime.utils.Resource
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NotificationViewModel @Inject constructor(
    private val firestoreRepository: FirestoreRepository,
    private val auth: FirebaseAuth,
    private val sessionManager: com.example.chitprime.utils.SessionManager
) : ViewModel() {

    private val userId: String
        get() = sessionManager.getUserId() ?: auth.currentUser?.uid ?: ""

    val notifications: LiveData<List<Notification>> = MutableLiveData<List<Notification>>().apply {
        viewModelScope.launch {
            firestoreRepository.getNotifications(userId).collect { notifications ->
                (this@apply as MutableLiveData).value = notifications
            }
        }
    }

    private val _markAsReadStatus = MutableLiveData<Resource<String>>()
    val markAsReadStatus: LiveData<Resource<String>> = _markAsReadStatus

    private val _unreadCount = MutableLiveData<Int>()
    val unreadCount: LiveData<Int> = _unreadCount

    fun markAsRead(notificationId: String) {
        viewModelScope.launch {
            try {
                firestoreRepository.markNotificationAsRead(notificationId)
                _markAsReadStatus.value = Resource.Success("Marked as read")
                updateUnreadCount()
            } catch (e: Exception) {
                _markAsReadStatus.value = Resource.Error(e.message ?: "Failed to mark as read")
            }
        }
    }

    fun markAllAsRead() {
        viewModelScope.launch {
            try {
                val currentNotifications = notifications.value ?: emptyList()
                currentNotifications.filter { !it.read }.forEach { notification ->
                    firestoreRepository.markNotificationAsRead(notification.id)
                }
                _markAsReadStatus.value = Resource.Success("All notifications marked as read")
                updateUnreadCount()
            } catch (e: Exception) {
                _markAsReadStatus.value = Resource.Error(e.message ?: "Failed to mark all as read")
            }
        }
    }

    private fun updateUnreadCount() {
        val currentNotifications = notifications.value ?: emptyList()
        _unreadCount.value = currentNotifications.count { !it.read }
    }

    fun getNotificationsByType(type: String): List<Notification> {
        return notifications.value?.filter { it.type == type } ?: emptyList()
    }

    fun getRecentNotifications(limit: Int = 10): List<Notification> {
        return notifications.value?.sortedByDescending { it.timestamp }?.take(limit) ?: emptyList()
    }

    init {
        updateUnreadCount()
    }
}
