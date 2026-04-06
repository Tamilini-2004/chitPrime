package com.example.chitprime.ui.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.chitprime.databinding.FragmentGroupsBinding
import com.example.chitprime.viewmodel.DashboardViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class GroupsFragment : Fragment() {

    private var _binding: FragmentGroupsBinding? = null
    private val binding get() = _binding!!
    private val viewModel: DashboardViewModel by viewModels()
    private lateinit var adapter: GroupAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentGroupsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        observeViewModel()
    }

    private fun setupRecyclerView() {
        adapter = GroupAdapter { group ->
            joinGroup(group.groupId)
        }
        binding.rvAvailableGroups.layoutManager = LinearLayoutManager(requireContext())
        binding.rvAvailableGroups.adapter = adapter
    }

    private fun observeViewModel() {
        viewModel.availableGroups.observe(viewLifecycleOwner) { groups ->
            adapter.submitList(groups)
        }

        viewModel.joinStatus.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is com.example.chitprime.utils.Resource.Success -> {
                    Toast.makeText(requireContext(), resource.data ?: "Joined successfully", Toast.LENGTH_SHORT).show()
                    // Refresh the list
                    viewModel.refreshData()
                }
                is com.example.chitprime.utils.Resource.Error -> {
                    Toast.makeText(requireContext(), resource.message ?: "Failed to join", Toast.LENGTH_SHORT).show()
                }
                is com.example.chitprime.utils.Resource.Loading -> {
                    // Show loading if needed
                }
            }
        }
    }

    private fun joinGroup(groupId: String) {
        viewModel.joinGroup(groupId)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
