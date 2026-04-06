package com.example.chitprime.utils

import android.content.Context
import android.content.SharedPreferences
import com.example.chitprime.model.*
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LocalDatabase @Inject constructor(
    @ApplicationContext context: Context
) {
    private val prefs: SharedPreferences = context.getSharedPreferences("chitprime_local_db", Context.MODE_PRIVATE)
    private val gson = Gson()

    companion object {
        private const val KEY_USERS = "chitprime_users"
        private const val KEY_GROUPS = "chitprime_groups"
        private const val KEY_PAYMENTS = "chitprime_payments"
        private const val KEY_NOTIFICATIONS = "chitprime_notifications"
        private const val KEY_AUCTIONS = "chitprime_auctions"
        private const val KEY_CREDIT_SCORES = "chitprime_credit_scores"
        private const val KEY_BIDS = "chitprime_bids"
    }

    init {
        if (getUsers().isEmpty()) {
            generateMockData()
        }
    }

    private fun generateMockData() {
        // Generate mock users
        val mockUsers = listOf(
            User(
                uid = "user_1",
                name = "Rajesh Kumar",
                email = "rajesh@example.com",
                phone = "+919876543210",
                password = "password123",
                role = "user",
                creditScore = 78,
                joinedDate = "2024-01-15",
                memberSince = "2024-01-15",
                kycCompleted = true,
                isAdmin = false
            ),
            User(
                uid = "user_2",
                name = "Priya Sharma",
                email = "priya@example.com",
                phone = "+919876543211",
                password = "password123",
                role = "user",
                creditScore = 85,
                joinedDate = "2024-02-01",
                memberSince = "2024-02-01",
                kycCompleted = true,
                isAdmin = false
            ),
            User(
                uid = "user_3",
                name = "Amit Singh",
                email = "amit@example.com",
                phone = "+919876543212",
                password = "password123",
                role = "user",
                creditScore = 72,
                joinedDate = "2024-01-20",
                memberSince = "2024-01-20",
                kycCompleted = true,
                isAdmin = false
            ),
            User(
                uid = "admin_1",
                name = "Admin User",
                email = "admin@chitprime.com",
                phone = "+919999900000",
                password = "admin123",
                role = "admin",
                creditScore = 95,
                joinedDate = "2023-06-01",
                memberSince = "2023-06-01",
                kycCompleted = true,
                isAdmin = true
            )
        )
        saveUsers(mockUsers)

        // Generate mock groups
        val currentTime = System.currentTimeMillis()
        val mockGroups = listOf(
            Group(
                groupId = "grp_001",
                groupName = "Monthly Savings Group",
                groupType = "auction",
                totalMembers = 5,
                contributionAmount = 5000.0,
                durationMonths = 6,
                startDate = currentTime - (30 * 24 * 60 * 60 * 1000L), // 30 days ago
                status = "active",
                membersList = listOf("user_1", "user_2", "user_3"),
                adminId = "user_1",
                auctionDate = currentTime + (7 * 24 * 60 * 60 * 1000L), // 7 days from now
                winningAmount = 25000.0
            ),
            Group(
                groupId = "grp_002",
                groupName = "Festival Chit Fund",
                groupType = "lottery",
                totalMembers = 10,
                contributionAmount = 2000.0,
                durationMonths = 12,
                startDate = currentTime - (60 * 24 * 60 * 60 * 1000L), // 60 days ago
                status = "active",
                membersList = listOf("user_1", "user_2"),
                adminId = "user_2"
            ),
            Group(
                groupId = "grp_003",
                groupName = "Emergency Fund",
                groupType = "auction",
                totalMembers = 8,
                contributionAmount = 3000.0,
                durationMonths = 8,
                startDate = currentTime - (15 * 24 * 60 * 60 * 1000L), // 15 days ago
                status = "pending",
                membersList = listOf("user_3"),
                adminId = "user_3"
            )
        )
        saveGroups(mockGroups)

        // Generate mock transactions
        val mockTransactions = listOf(
            Transaction(
                transactionId = "txn_001",
                userId = "user_1",
                groupId = "grp_001",
                amount = 5000.0,
                status = "PAID",
                date = currentTime - (30 * 24 * 60 * 60 * 1000L),
                month = 1
            ),
            Transaction(
                transactionId = "txn_002",
                userId = "user_2",
                groupId = "grp_001",
                amount = 5000.0,
                status = "PAID",
                date = currentTime - (30 * 24 * 60 * 60 * 1000L),
                month = 1
            ),
            Transaction(
                transactionId = "txn_003",
                userId = "user_1",
                groupId = "grp_002",
                amount = 2000.0,
                status = "PAID",
                date = currentTime - (60 * 24 * 60 * 60 * 1000L),
                month = 1
            )
        )
        savePayments(mockTransactions)

        // Generate mock notifications
        val mockNotifications = listOf(
            Notification(
                id = "notif_001",
                type = "payment",
                title = "Payment Successful",
                description = "₹5,000 paid to Monthly Savings Group",
                timestamp = currentTime - (1 * 24 * 60 * 60 * 1000L),
                read = false,
                relatedId = "txn_001",
                relatedType = "payment",
                icon = "CheckCircle"
            ),
            Notification(
                id = "notif_002",
                type = "auction",
                title = "Auction Starting Soon",
                description = "Monthly Savings Group auction starts in 7 days",
                timestamp = currentTime - (2 * 24 * 60 * 60 * 1000L),
                read = false,
                relatedId = "grp_001",
                relatedType = "group",
                icon = "Gavel"
            )
        )
        saveNotifications(mockNotifications)
    }

    // Users
    fun saveUsers(users: List<User>) {
        prefs.edit().putString(KEY_USERS, gson.toJson(users)).apply()
    }

    fun getUsers(): List<User> {
        val json = prefs.getString(KEY_USERS, null) ?: return emptyList()
        val type = object : TypeToken<List<User>>() {}.type
        return gson.fromJson(json, type)
    }

    fun getUser(uid: String): User? = getUsers().find { it.uid == uid }

    fun updateUser(user: User) {
        val users = getUsers().toMutableList()
        val index = users.indexOfFirst { it.uid == user.uid }
        if (index != -1) {
            users[index] = user
        } else {
            users.add(user)
        }
        saveUsers(users)
    }

    // Groups
    fun saveGroups(groups: List<Group>) {
        prefs.edit().putString(KEY_GROUPS, gson.toJson(groups)).apply()
    }

    fun getGroups(): List<Group> {
        val json = prefs.getString(KEY_GROUPS, null) ?: return emptyList()
        val type = object : TypeToken<List<Group>>() {}.type
        return gson.fromJson(json, type)
    }

    fun getGroup(groupId: String): Group? = getGroups().find { it.groupId == groupId }

    fun updateGroup(group: Group) {
        val groups = getGroups().toMutableList()
        val index = groups.indexOfFirst { it.groupId == group.groupId }
        if (index != -1) {
            groups[index] = group
        } else {
            groups.add(group)
        }
        saveGroups(groups)
    }

    // Transactions/Payments
    fun savePayments(payments: List<Transaction>) {
        prefs.edit().putString(KEY_PAYMENTS, gson.toJson(payments)).apply()
    }

    fun getPayments(): List<Transaction> {
        val json = prefs.getString(KEY_PAYMENTS, null) ?: return emptyList()
        val type = object : TypeToken<List<Transaction>>() {}.type
        return gson.fromJson(json, type)
    }

    fun getUserPayments(userId: String): List<Transaction> = getPayments().filter { it.userId == userId }

    fun addPayment(payment: Transaction) {
        val payments = getPayments().toMutableList()
        payments.add(payment)
        savePayments(payments)
    }

    // Notifications
    fun saveNotifications(notifications: List<Notification>) {
        prefs.edit().putString(KEY_NOTIFICATIONS, gson.toJson(notifications)).apply()
    }

    fun getNotifications(): List<Notification> {
        val json = prefs.getString(KEY_NOTIFICATIONS, null) ?: return emptyList()
        val type = object : TypeToken<List<Notification>>() {}.type
        return gson.fromJson(json, type)
    }

    fun getUserNotifications(userId: String): List<Notification> = getNotifications().filter { it.userId == userId }

    fun addNotification(notification: Notification) {
        val notifications = getNotifications().toMutableList()
        notifications.add(0, notification) // Add to beginning
        // Keep only last 100 notifications
        if (notifications.size > 100) {
            notifications.removeAt(notifications.size - 1)
        }
        saveNotifications(notifications)
    }

    fun markNotificationAsRead(notificationId: String) {
        val notifications = getNotifications().toMutableList()
        val index = notifications.indexOfFirst { it.id == notificationId }
        if (index != -1) {
            notifications[index] = notifications[index].copy(read = true)
            saveNotifications(notifications)
        }
    }

    // Auctions
    fun saveAuctions(auctions: List<Auction>) {
        prefs.edit().putString(KEY_AUCTIONS, gson.toJson(auctions)).apply()
    }

    fun getAuctions(): List<Auction> {
        val json = prefs.getString(KEY_AUCTIONS, null) ?: return emptyList()
        val type = object : TypeToken<List<Auction>>() {}.type
        return gson.fromJson(json, type)
    }

    // Bids
    fun saveBids(bids: List<Bid>) {
        prefs.edit().putString(KEY_BIDS, gson.toJson(bids)).apply()
    }

    fun getBids(): List<Bid> {
        val json = prefs.getString(KEY_BIDS, null) ?: return emptyList()
        val type = object : TypeToken<List<Bid>>() {}.type
        return gson.fromJson(json, type)
    }

    fun getBidsForGroup(groupId: String): List<Bid> = getBids().filter { it.groupId == groupId }

    fun addBid(bid: Bid) {
        val bids = getBids().toMutableList()
        bids.add(bid)
        saveBids(bids)
    }

    // Credit Scores
    fun saveCreditScores(scores: List<CreditScore>) {
        prefs.edit().putString(KEY_CREDIT_SCORES, gson.toJson(scores)).apply()
    }

    fun getCreditScores(): List<CreditScore> {
        val json = prefs.getString(KEY_CREDIT_SCORES, null) ?: return emptyList()
        val type = object : TypeToken<List<CreditScore>>() {}.type
        return gson.fromJson(json, type)
    }

    fun getUserCreditScore(userId: String): CreditScore? = getCreditScores().find { it.userId == userId }

    fun updateCreditScore(score: CreditScore) {
        val scores = getCreditScores().toMutableList()
        val index = scores.indexOfFirst { it.userId == score.userId }
        if (index != -1) {
            scores[index] = score
        } else {
            scores.add(score)
        }
        saveCreditScores(scores)
    }
}
