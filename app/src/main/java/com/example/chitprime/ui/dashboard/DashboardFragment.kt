package com.example.chitprime.ui.dashboard

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.example.chitprime.R
import com.example.chitprime.databinding.FragmentDashboardBinding
import com.example.chitprime.viewmodel.DashboardViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class DashboardFragment : Fragment() {

    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!
    private val viewModel: DashboardViewModel by viewModels()
    private lateinit var adapter: GroupAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        observeViewModel()
        
        binding.swipeRefresh.setOnRefreshListener {
            viewModel.refreshData()
            binding.swipeRefresh.isRefreshing = false
        }
    }

    private fun setupRecyclerView() {
        adapter = GroupAdapter { group ->
            // Navigate to contribution screen for this group
            navigateToContribution(group.groupId)
        }
        binding.rvGroups.layoutManager = LinearLayoutManager(requireContext())
        binding.rvGroups.adapter = adapter
    }

    private fun navigateToContribution(groupId: String) {
        val intent = android.content.Intent(requireContext(), com.example.chitprime.ui.contribution.ContributionActivity::class.java)
        intent.putExtra("groupId", groupId)
        startActivity(intent)
    }

    private fun observeViewModel() {
        viewModel.userData.observe(viewLifecycleOwner) { user ->
            if (user != null) {
                binding.tvUserName.text = user.name
                binding.tvMemberSince.text = "Member since ${user.memberSince}"

                if (user.verified) {
                    binding.ivVerified.visibility = View.VISIBLE
                }

                Glide.with(this)
                    .load(user.profileImage)
                    .circleCrop()
                    .placeholder(R.drawable.ic_profile_placeholder)
                    .into(binding.ivProfile)
            }
        }

        viewModel.activeGroups.observe(viewLifecycleOwner) { groups ->
            adapter.submitList(groups)
        }

        // Observe dashboard calculations
        viewModel.totalActiveGroups.observe(viewLifecycleOwner) { count ->
            binding.tvActiveGroupsCount.text = count.toString()
        }

        viewModel.totalContributions.observe(viewLifecycleOwner) { amount ->
            binding.tvTotalContributions.text = "₹${String.format("%,.0f", amount)}"
        }

        viewModel.upcomingAuctions.observe(viewLifecycleOwner) { count ->
            binding.tvUpcomingAuctionsCount.text = count.toString()
        }

        viewModel.creditScore.observe(viewLifecycleOwner) { score ->
            binding.tvCreditScore.text = score.toString()
            binding.tvCreditScore.setTextColor(when {
                score >= 70 -> Color.parseColor("#14B8A6") // Teal
                score >= 40 -> Color.parseColor("#F59E0B") // Gold/Orange
                else -> Color.parseColor("#EF4444") // Red
            })

            // Update credit score label
            binding.tvCreditScoreLabel.text = when {
                score >= 70 -> "Excellent"
                score >= 40 -> "Good"
                else -> "Poor"
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
