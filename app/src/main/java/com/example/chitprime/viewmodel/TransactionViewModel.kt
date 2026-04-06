package com.example.chitprime.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.chitprime.model.Bid
import com.example.chitprime.model.Transaction
import com.example.chitprime.repository.FirestoreRepository
import com.example.chitprime.utils.Resource
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.*
import javax.inject.Inject

@HiltViewModel
class TransactionViewModel @Inject constructor(
    private val repository: FirestoreRepository,
    private val auth: FirebaseAuth,
    private val sessionManager: com.example.chitprime.utils.SessionManager
) : ViewModel() {

    private val userId: String
        get() = sessionManager.getUserId() ?: auth.currentUser?.uid ?: ""

    val transactions: LiveData<List<Transaction>> = repository.getTransactions(userId).asLiveData()

    private val _transactionStatus = MutableLiveData<Resource<String>>()
    val transactionStatus: LiveData<Resource<String>> = _transactionStatus

    private val _paymentCheckStatus = MutableLiveData<Resource<Boolean>>()
    val paymentCheckStatus: LiveData<Resource<Boolean>> = _paymentCheckStatus

    // Payment summary calculations
    private val _totalPaid = MutableLiveData<Double>()
    val totalPaid: LiveData<Double> = _totalPaid

    private val _pendingPayments = MutableLiveData<Double>()
    val pendingPayments: LiveData<Double> = _pendingPayments

    private val _nextPaymentDue = MutableLiveData<Pair<String, Long>?>()
    val nextPaymentDue: LiveData<Pair<String, Long>?> = _nextPaymentDue

    private val _contributionStatus = MutableLiveData<Resource<String>>()
    val contributionStatus: LiveData<Resource<String>> = _contributionStatus

    private val _bidStatus = MutableLiveData<Resource<String>>()
    val bidStatus: LiveData<Resource<String>> = _bidStatus

    fun checkPaymentStatus(groupId: String, currentMonth: Int) {
        _paymentCheckStatus.value = Resource.Loading()
        viewModelScope.launch {
            try {
                val userTransactions = repository.getTransactions(userId).asLiveData().value ?: emptyList()
                val hasPaid = userTransactions.any {
                    it.groupId == groupId && it.month == currentMonth && it.status == "PAID"
                }
                _paymentCheckStatus.value = Resource.Success(hasPaid)
            } catch (e: Exception) {
                _paymentCheckStatus.value = Resource.Error(e.message ?: "Failed to check payment status")
            }
        }
    }

    fun payContribution(groupId: String, amount: Double, month: Int, paymentMethod: String) {
        _transactionStatus.value = Resource.Loading()
        _contributionStatus.value = Resource.Loading()
        viewModelScope.launch {
            // Simulate payment processing
            delay(2000)

            // Random failure simulation (10% chance)
            if (Random().nextInt(10) == 0) {
                val errorMsg = "Payment failed. Please try again."
                _transactionStatus.value = Resource.Error(errorMsg)
                _contributionStatus.value = Resource.Error(errorMsg)
                return@launch
            }

            try {
                val transaction = Transaction(
                    transactionId = "TXN${System.currentTimeMillis()}",
                    userId = userId,
                    groupId = groupId,
                    amount = amount,
                    status = "PAID",
                    date = System.currentTimeMillis(),
                    month = month
                )
                repository.postContribution(transaction)
                val successMsg = "Payment Successful! Transaction ID: ${transaction.transactionId}"
                _transactionStatus.value = Resource.Success(successMsg)
                _contributionStatus.value = Resource.Success(successMsg)

                // Recalculate payment summaries
                calculatePaymentSummaries()
            } catch (e: Exception) {
                val errorMsg = e.message ?: "Payment Failed"
                _transactionStatus.value = Resource.Error(errorMsg)
                _contributionStatus.value = Resource.Error(errorMsg)
            }
        }
    }

    fun makeContribution(groupId: String, amount: Double) {
        val currentMonth = java.util.Calendar.getInstance().get(java.util.Calendar.MONTH) + 1
        payContribution(groupId, amount, currentMonth, "UPI")
    }

    fun placeBid(groupId: String, amount: Double) {
        _bidStatus.value = Resource.Loading()
        viewModelScope.launch {
            // Simulate bid placement
            delay(1000)

            // Random failure simulation (10% chance)
            if (Random().nextInt(10) == 0) {
                val errorMsg = "Bid placement failed. Please try again."
                _bidStatus.value = Resource.Error(errorMsg)
                return@launch
            }

            try {
                val bid = Bid(
                    bidId = UUID.randomUUID().toString(),
                    userId = userId,
                    groupId = groupId,
                    amount = amount,
                    timestamp = System.currentTimeMillis()
                )
                repository.placeBid(bid)
                _bidStatus.value = Resource.Success("Bid placed successfully! Bid ID: ${bid.bidId}")
            } catch (e: Exception) {
                val errorMsg = e.message ?: "Failed to place bid"
                _bidStatus.value = Resource.Error(errorMsg)
            }
        }
    }

    fun getBids(groupId: String): LiveData<List<Bid>> {
        return repository.getBidsForGroup(groupId).asLiveData()
    }

    fun calculatePaymentSummaries() {
        viewModelScope.launch {
            try {
                val userTransactions = repository.getTransactions(userId).asLiveData().value ?: emptyList()
                val allGroups = repository.getAllGroups().asLiveData().value ?: emptyList()
                val userGroups = allGroups.filter { it.membersList.contains(userId) && it.status == "active" }

                // Calculate total paid
                val totalPaidAmount = userTransactions.filter { it.status == "PAID" }.sumOf { it.amount }
                _totalPaid.value = totalPaidAmount

                // Calculate pending payments (simplified - assuming monthly payments)
                var pendingAmount = 0.0
                val currentTime = System.currentTimeMillis()
                userGroups.forEach { group ->
                    val monthsActive = ((currentTime - group.startDate) / (30L * 24 * 60 * 60 * 1000)).toInt() + 1
                    for (month in 1..monthsActive) {
                        val hasPaid = userTransactions.any {
                            it.groupId == group.groupId && it.month == month && it.status == "PAID"
                        }
                        if (!hasPaid) {
                            pendingAmount += group.contributionAmount
                        }
                    }
                }
                _pendingPayments.value = pendingAmount

                // Find next payment due
                var nextDue: Pair<String, Long>? = null
                userGroups.forEach { group ->
                    val monthsActive = ((currentTime - group.startDate) / (30L * 24 * 60 * 60 * 1000)).toInt() + 1
                    val nextMonth = monthsActive + 1
                    val nextDueDate = group.startDate + (nextMonth * 30L * 24 * 60 * 60 * 1000)
                    if (nextDueDate > currentTime && (nextDue == null || nextDueDate < nextDue.second)) {
                        nextDue = Pair(group.groupName, nextDueDate)
                    }
                }
                _nextPaymentDue.value = nextDue

            } catch (e: Exception) {
                // Handle error
            }
        }
    }

    init {
        calculatePaymentSummaries()
    }
}
