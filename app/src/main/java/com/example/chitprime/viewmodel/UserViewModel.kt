package com.example.chitprime.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.chitprime.model.User
import com.example.chitprime.repository.UserRepository
import com.example.chitprime.utils.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class UserViewModel @Inject constructor(
    private val repository: UserRepository
) : ViewModel() {

    private val _userProfile = MutableLiveData<Resource<User>>()
    val userProfile: LiveData<Resource<User>> = _userProfile

    fun getUserProfile(uid: String) {
        _userProfile.value = Resource.Loading()
        viewModelScope.launch {
            val user = repository.getUserProfile(uid)
            if (user != null) {
                _userProfile.value = Resource.Success(user)
            } else {
                _userProfile.value = Resource.Error("User not found")
            }
        }
    }
}
