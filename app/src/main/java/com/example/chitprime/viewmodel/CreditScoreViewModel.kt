package com.example.chitprime.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.chitprime.model.CreditScore
import com.example.chitprime.repository.FirestoreRepository
import com.example.chitprime.repository.UserRepository
import com.example.chitprime.utils.Resource
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CreditScoreViewModel @Inject constructor(
    private val repository: UserRepository,
    private val firestoreRepository: FirestoreRepository,
    private val auth: FirebaseAuth,
    private val sessionManager: com.example.chitprime.utils.SessionManager
) : ViewModel() {

    private val _creditScore = MutableLiveData<Resource<CreditScore>>()
    val creditScore: LiveData<Resource<CreditScore>> = _creditScore

    private val _scoreFactors = MutableLiveData<ScoreFactors>()
    val scoreFactors: LiveData<ScoreFactors> = _scoreFactors

    private val _improvementTips = MutableLiveData<List<String>>()
    val improvementTips: LiveData<List<String>> = _improvementTips

    data class ScoreFactors(
        val paymentHistory: Double = 0.0,
        val contributionConsistency: Double = 0.0,
        val groupParticipation: Double = 0.0,
        val defaultRate: Double = 0.0
    )

    fun calculateCreditScore(userId: String = getCurrentUserId()) {
        _creditScore.value = Resource.Loading()
        viewModelScope.launch {
            try {
                // For prototype, we'll use mock calculations since we're using local storage
                // In a real app, this would fetch from a credit scoring service
                val mockScore = (Math.random() * 100).toInt()
                val scoreFactors = ScoreFactors(
                    paymentHistory = 85.0,
                    contributionConsistency = 78.0,
                    groupParticipation = 92.0,
                    defaultRate = 88.0
                )

                _scoreFactors.value = scoreFactors

                val creditScore = CreditScore(
                    userId = userId,
                    score = mockScore,
                    lastUpdated = System.currentTimeMillis(),
                    factors = scoreFactors
                )

                _creditScore.value = Resource.Success(creditScore)

                // Generate improvement tips
                generateImprovementTips(scoreFactors)

            } catch (e: Exception) {
                _creditScore.value = Resource.Error(e.message ?: "Failed to calculate credit score")
            }
        }
    }

    private fun generateImprovementTips(factors: ScoreFactors) {
        val tips = mutableListOf<String>()

        if (factors.paymentHistory < 70) {
            tips.add("Make payments on time to improve your payment history score")
        }

        if (factors.contributionConsistency < 70) {
            tips.add("Maintain regular monthly contributions across all your groups")
        }

        if (factors.groupParticipation < 70) {
            tips.add("Join more active groups to diversify your participation")
        }

        if (factors.defaultRate < 70) {
            tips.add("Clear any pending payments immediately to reduce default rate")
        }

        if (tips.isEmpty()) {
            tips.add("Great job! Keep maintaining your excellent credit score")
            tips.add("Consider joining more groups to further strengthen your profile")
        }

        _improvementTips.value = tips.take(3) // Return top 3 tips
    }

    fun refreshCreditScore(uid: String) {
        calculateCreditScore(uid)
    }

    private fun getCurrentUserId(): String {
        return sessionManager.getUserId() ?: auth.currentUser?.uid ?: ""
    }
}
