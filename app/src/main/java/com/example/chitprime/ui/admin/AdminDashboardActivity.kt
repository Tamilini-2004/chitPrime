package com.example.chitprime.ui.admin

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.chitprime.databinding.ActivityAdminDashboardBinding
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class AdminDashboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminDashboardBinding

    @Inject
    lateinit var firestore: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupClickListeners()
        fetchStats()
    }

    private fun setupClickListeners() {
        binding.btnManageKyc.setOnClickListener {
            startActivity(Intent(this, KycManagementActivity::class.java))
        }
        binding.btnManageUsers.setOnClickListener {
            startActivity(Intent(this, UserManagementActivity::class.java))
        }
        binding.btnManageGroups.setOnClickListener {
            startActivity(Intent(this, GroupManagementActivity::class.java))
        }
    }

    private fun fetchStats() {
        firestore.collection("users").addSnapshotListener { snapshot, _ ->
            binding.tvTotalUsers.text = snapshot?.size()?.toString() ?: "0"
        }

        firestore.collection("users")
            .whereEqualTo("kycStatus", "PENDING")
            .addSnapshotListener { snapshot, _ ->
                binding.tvPendingKyc.text = snapshot?.size()?.toString() ?: "0"
            }
    }
}
