package com.example.chitprime.ui.admin

import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.chitprime.databinding.ActivityKycManagementBinding
import com.example.chitprime.viewmodel.AdminViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class KycManagementActivity : AppCompatActivity() {

    private lateinit var binding: ActivityKycManagementBinding
    private val viewModel: AdminViewModel by viewModels()
    private lateinit var adapter: KycRequestAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityKycManagementBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        observeViewModel()
        viewModel.fetchPendingKyc()
    }

    private fun setupRecyclerView() {
        adapter = KycRequestAdapter(
            onViewDocs = { user ->
                // Show dialog with Aadhaar and PAN images
                Toast.makeText(this, "Opening documents for ${user.name}", Toast.LENGTH_SHORT).show()
            },
            onApprove = { user ->
                viewModel.updateKycStatus(user.uid, "APPROVED")
                Toast.makeText(this, "Approved ${user.name}", Toast.LENGTH_SHORT).show()
            },
            onReject = { user ->
                // Typically show a dialog to enter a reason
                viewModel.updateKycStatus(user.uid, "REJECTED", "Documents are not clear")
                Toast.makeText(this, "Rejected ${user.name}", Toast.LENGTH_SHORT).show()
            }
        )
        binding.rvKycRequests.layoutManager = LinearLayoutManager(this)
        binding.rvKycRequests.adapter = adapter
    }

    private fun observeViewModel() {
        viewModel.pendingKycUsers.observe(this) { users ->
            adapter.submitList(users)
        }
    }
}
