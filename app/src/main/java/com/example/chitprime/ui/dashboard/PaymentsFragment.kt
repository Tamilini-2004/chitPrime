package com.example.chitprime.ui.dashboard

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.chitprime.databinding.FragmentPaymentsBinding
import com.example.chitprime.viewmodel.DashboardViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class PaymentsFragment : Fragment() {

    private var _binding: FragmentPaymentsBinding? = null
    private val binding get() = _binding!!
    private val viewModel: DashboardViewModel by viewModels()
    private lateinit var adapter: GroupAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentPaymentsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        observeViewModel()
    }

    private fun setupRecyclerView() {
        adapter = GroupAdapter { group ->
            // Navigate to contribution screen for this group
            navigateToContribution(group.groupId)
        }
        binding.rvPaymentGroups.layoutManager = LinearLayoutManager(requireContext())
        binding.rvPaymentGroups.adapter = adapter
    }

    private fun navigateToContribution(groupId: String) {
        val intent = Intent(requireContext(), com.example.chitprime.ui.contribution.ContributionActivity::class.java)
        intent.putExtra("groupId", groupId)
        startActivity(intent)
    }

    private fun observeViewModel() {
        viewModel.activeGroups.observe(viewLifecycleOwner) { groups ->
            adapter.submitList(groups)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
