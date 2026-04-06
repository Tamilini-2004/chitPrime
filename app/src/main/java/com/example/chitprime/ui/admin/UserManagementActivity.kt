package com.example.chitprime.ui.admin

import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.chitprime.databinding.ActivityUserManagementBinding
import com.example.chitprime.model.User
import com.example.chitprime.viewmodel.AdminViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class UserManagementActivity : AppCompatActivity() {

    private lateinit var binding: ActivityUserManagementBinding
    private val viewModel: AdminViewModel by viewModels()
    private lateinit var adapter: UserAdminAdapter
    private var allUsersList: List<User> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityUserManagementBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupFilters()
        observeViewModel()
        viewModel.fetchAllUsers()
    }

    private fun setupRecyclerView() {
        adapter = UserAdminAdapter(
            onBlockToggle = { user ->
                val newBlockStatus = !user.isBlocked
                viewModel.updateBlockStatus(user.uid, newBlockStatus)
                Toast.makeText(this, if(newBlockStatus) "User Blocked" else "User Unblocked", Toast.LENGTH_SHORT).show()
            },
            onViewDetails = { user ->
                // Show a dialog or navigate to detail screen
                Toast.makeText(this, "Viewing details for ${user.name}", Toast.LENGTH_SHORT).show()
            }
        )
        binding.rvUsers.layoutManager = LinearLayoutManager(this)
        binding.rvUsers.adapter = adapter
    }

    private fun setupFilters() {
        binding.chipGroupFilter.setOnCheckedStateChangeListener { _, checkedIds ->
            filterUsers(checkedIds.firstOrNull())
        }
    }

    private fun filterUsers(checkedId: Int?) {
        val filteredList = when (checkedId) {
            binding.chipVerified.id -> allUsersList.filter { it.verified }
            binding.chipBlocked.id -> allUsersList.filter { it.isBlocked }
            else -> allUsersList
        }
        adapter.submitList(filteredList)
    }

    private fun observeViewModel() {
        viewModel.allUsers.observe(this) { users ->
            allUsersList = users
            filterUsers(binding.chipGroupFilter.checkedChipId)
        }
    }
}
