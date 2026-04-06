package com.example.chitprime.ui.admin

import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.chitprime.databinding.ActivityGroupManagementBinding
import com.example.chitprime.model.Group
import com.example.chitprime.viewmodel.AdminViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.AndroidEntryPoint
import java.util.UUID

@AndroidEntryPoint
class GroupManagementActivity : AppCompatActivity() {

    private lateinit var binding: ActivityGroupManagementBinding
    private val viewModel: AdminViewModel by viewModels()
    private lateinit var adapter: GroupAdminAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityGroupManagementBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupClickListeners()
        observeViewModel()
        viewModel.fetchAllGroups()
        
        // Check if there's any data, if not add fake data
        checkAndAddFakeData()
    }

    private fun setupRecyclerView() {
        adapter = GroupAdminAdapter { group ->
            Toast.makeText(this, "Managing members for ${group.groupName}", Toast.LENGTH_SHORT).show()
        }
        binding.rvGroupsAdmin.layoutManager = LinearLayoutManager(this)
        binding.rvGroupsAdmin.adapter = adapter
    }

    private fun setupClickListeners() {
        binding.fabAddGroup.setOnClickListener {
            Toast.makeText(this, "Opening Create Group screen...", Toast.LENGTH_SHORT).show()
            val intent = android.content.Intent(this, CreateGroupActivity::class.java)
            startActivity(intent)
        }
    }

    private fun observeViewModel() {
        viewModel.allGroups.observe(this) { groups ->
            adapter.submitList(groups)
        }
    }

    private fun checkAndAddFakeData() {
        val firestore = FirebaseFirestore.getInstance()
        firestore.collection("groups").limit(1).get().addOnSuccessListener { snapshot ->
            if (snapshot.isEmpty) {
                addFakeGroups()
            }
        }
    }

    private fun addFakeGroups() {
        val adminId = FirebaseAuth.getInstance().currentUser?.uid ?: "system_admin"
        val fakeGroups = listOf(
            Group(UUID.randomUUID().toString(), "Elite Savings Group", "auction", 10, 5000.0, 10, System.currentTimeMillis(), "open", emptyList(), adminId),
            Group(UUID.randomUUID().toString(), "Festival Fund 2024", "festival", 20, 2000.0, 12, System.currentTimeMillis(), "open", emptyList(), adminId),
            Group(UUID.randomUUID().toString(), "Quick Lottery Chit", "lottery", 5, 10000.0, 5, System.currentTimeMillis(), "open", emptyList(), adminId)
        )

        fakeGroups.forEach { viewModel.createGroup(it) }
        Toast.makeText(this, "Initial demo data added", Toast.LENGTH_SHORT).show()
    }
}
