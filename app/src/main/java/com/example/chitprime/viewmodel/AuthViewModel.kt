package com.example.chitprime.viewmodel

import android.app.Activity
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.chitprime.model.User
import com.example.chitprime.repository.AuthRepository
import com.example.chitprime.utils.Constants
import com.example.chitprime.utils.LocalDatabase
import com.example.chitprime.utils.Resource
import com.example.chitprime.utils.SessionManager
import com.example.chitprime.utils.Validators
import com.google.firebase.auth.FirebaseUser
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val repository: AuthRepository,
    private val sessionManager: SessionManager,
    private val localDatabase: LocalDatabase
) : ViewModel() {

    private val _otpStatus = MutableLiveData<Resource<String>>()
    val otpStatus: LiveData<Resource<String>> = _otpStatus

    private val _loginStatus = MutableLiveData<Resource<User>>()
    val loginStatus: LiveData<Resource<User>> = _loginStatus

    private val _registerStatus = MutableLiveData<Resource<String>>()
    val registerStatus: LiveData<Resource<String>> = _registerStatus

    private var currentPhoneNumber: String? = null

    fun sendOtp(phoneNumber: String, activity: Activity) {
        val rawPhone = phoneNumber.replace(" ", "").replace("+91", "")
        if (!Validators.isValidPhone(rawPhone)) {
            _otpStatus.value = Resource.Error("Please enter a valid 10-digit number")
            return
        }

        _otpStatus.value = Resource.Loading()
        viewModelScope.launch {
            // Check for Mock Users
            val normalizedPhone = if (phoneNumber.startsWith("+91")) phoneNumber else "+91$phoneNumber"
            if (Constants.MOCK_PHONE_USERS.containsKey(normalizedPhone)) {
                delay(1000) // Simulate network delay
                currentPhoneNumber = normalizedPhone
                _otpStatus.value = Resource.Success("mock_verification_id")
                return@launch
            }

            // Fallback to real Firebase Auth (if configured)
            repository.sendOtp(normalizedPhone, activity).collectLatest { result ->
                when (result) {
                    is AuthRepository.AuthResult.CodeSent -> {
                        currentPhoneNumber = normalizedPhone
                        _otpStatus.value = Resource.Success(result.verificationId)
                    }
                    is AuthRepository.AuthResult.Error -> {
                        _otpStatus.value = Resource.Error(result.message)
                    }
                    is AuthRepository.AuthResult.VerificationCompleted -> {
                        // For simplicity in prototype, we'll handle this as a successful login
                        // but ideally it would trigger verifyOtp flow
                    }
                }
            }
        }
    }

    fun verifyOtp(otp: String) {
        if (!Validators.isValidOtp(otp)) {
            _loginStatus.value = Resource.Error("Please enter a valid 6-digit OTP")
            return
        }

        _loginStatus.value = Resource.Loading()
        viewModelScope.launch {
            delay(1500) // Simulate processing

            // Mock Verification Logic
            if (otp == "123456" && currentPhoneNumber != null) {
                val mockUser = Constants.MOCK_PHONE_USERS[currentPhoneNumber]
                if (mockUser != null) {
                    sessionManager.setLogin(true, mockUser.uid, mockUser.role)
                    _loginStatus.value = Resource.Success(mockUser)
                    return@launch
                }
            }

            // In a real app, you'd call repository.signInWithCredential(credential)
            _loginStatus.value = Resource.Error("Invalid OTP. Try 123456")
        }
    }

    fun loginAdmin(email: String, pass: String) {
        _loginStatus.value = Resource.Loading()
        viewModelScope.launch {
            delay(1000)
            val admin = Constants.MOCK_USERS.find { it.role == "admin" && it.email == email }
            if (admin != null && pass == "admin123") {
                sessionManager.setLogin(true, admin.uid, "admin")
                _loginStatus.value = Resource.Success(admin)
            } else {
                _loginStatus.value = Resource.Error("Invalid credentials")
            }
        }
    }

    fun setRememberMe(enabled: Boolean, phone: String) {
        sessionManager.setRememberMe(enabled)
        if (enabled) {
            sessionManager.savePhoneNumber(phone)
        }
    }

    fun getRememberedPhone(): String? {
        return if (sessionManager.isRememberMe()) sessionManager.getSavedPhoneNumber() else null
    }

    fun logout() {
        repository.logout()
        sessionManager.logout()
    }

    fun registerUser(user: User) {
        _registerStatus.value = Resource.Loading()
        viewModelScope.launch {
            try {
                // Save user to local database first
                localDatabase.updateUser(user)
                _registerStatus.value = Resource.Success("User registered successfully")
            } catch (e: Exception) {
                _registerStatus.value = Resource.Error("Failed to register user: ${e.message}")
            }
        }
    }
}
