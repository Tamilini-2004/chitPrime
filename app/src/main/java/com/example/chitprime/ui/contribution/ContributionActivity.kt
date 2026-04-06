package com.example.chitprime.ui.contribution

import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.chitprime.databinding.ActivityContributionBinding
import com.example.chitprime.viewmodel.TransactionViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ContributionActivity : AppCompatActivity() {
    private lateinit var binding: ActivityContributionBinding
    private val viewModel: TransactionViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityContributionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupUI()
        observeViewModel()
    }

    private fun setupUI() {
        binding.btnMakePayment.setOnClickListener {
            val amount = binding.etAmount.text?.toString()?.toDoubleOrNull()
            val groupId = intent.getStringExtra("groupId") ?: ""
            if (amount != null && amount > 0 && groupId.isNotEmpty()) {
                viewModel.makeContribution(groupId, amount)
            } else {
                Toast.makeText(this, "Please enter a valid amount and ensure group is selected", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun observeViewModel() {
        viewModel.contributionStatus.observe(this) { resource ->
            when (resource) {
                is com.example.chitprime.utils.Resource.Success -> {
                    Toast.makeText(this, "Contribution successful", Toast.LENGTH_SHORT).show()
                    finish()
                }
                is com.example.chitprime.utils.Resource.Error -> {
                    binding.btnMakePayment.isEnabled = true
                    binding.btnMakePayment.text = "Make Payment"
                    Toast.makeText(this, resource.message ?: "Contribution failed", Toast.LENGTH_SHORT).show()
                }
                is com.example.chitprime.utils.Resource.Loading -> {
                    binding.btnMakePayment.isEnabled = false
                    binding.btnMakePayment.text = "Processing..."
                }
            }
        }
    }
}
