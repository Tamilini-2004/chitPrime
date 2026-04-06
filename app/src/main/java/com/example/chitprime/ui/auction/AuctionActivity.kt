package com.example.chitprime.ui.auction

import android.os.Bundle
import android.os.CountDownTimer
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.chitprime.databinding.ActivityAuctionBinding
import com.example.chitprime.viewmodel.TransactionViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class AuctionActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAuctionBinding
    private val viewModel: TransactionViewModel by viewModels()
    private lateinit var bidsAdapter: BidsAdapter
    private var countDownTimer: CountDownTimer? = null
    private var auctionEndTime: Long = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAuctionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val groupId = intent.getStringExtra("groupId") ?: return

        setupRecyclerView()
        setupUI(groupId)
        observeViewModel(groupId)
        startAuctionTimer()
    }

    private fun setupRecyclerView() {
        bidsAdapter = BidsAdapter()
        binding.rvBids.layoutManager = LinearLayoutManager(this)
        binding.rvBids.adapter = bidsAdapter
    }

    private fun setupUI(groupId: String) {
        binding.btnPlaceBid.setOnClickListener {
            val bidAmount = binding.etBidAmount.text?.toString()?.toDoubleOrNull()
            if (bidAmount != null && bidAmount > 0) {
                viewModel.placeBid(groupId, bidAmount)
                binding.etBidAmount.text?.clear()
            } else {
                Toast.makeText(this, "Please enter a valid bid amount", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun observeViewModel(groupId: String) {
        viewModel.getBids(groupId).observe(this) { bids ->
            bidsAdapter.submitList(bids.sortedByDescending { it.amount })
            binding.tvCurrentHighestBid.text = bids.maxByOrNull { it.amount }?.amount?.toString() ?: "0"
        }

        viewModel.bidStatus.observe(this) { resource ->
            when (resource) {
                is com.example.chitprime.utils.Resource.Success -> {
                    Toast.makeText(this, "Bid placed successfully", Toast.LENGTH_SHORT).show()
                }
                is com.example.chitprime.utils.Resource.Error -> {
                    Toast.makeText(this, resource.message ?: "Failed to place bid", Toast.LENGTH_SHORT).show()
                }
                is com.example.chitprime.utils.Resource.Loading -> {
                    // Show loading
                }
            }
        }
    }

    private fun startAuctionTimer() {
        auctionEndTime = System.currentTimeMillis() + (5 * 60 * 1000) // 5 minutes from now

        countDownTimer = object : CountDownTimer(auctionEndTime - System.currentTimeMillis(), 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val minutes = millisUntilFinished / 60000
                val seconds = (millisUntilFinished % 60000) / 1000
                binding.tvTimer.text = String.format("%02d:%02d", minutes, seconds)
            }

            override fun onFinish() {
                binding.tvTimer.text = "00:00"
                Toast.makeText(this@AuctionActivity, "Auction ended!", Toast.LENGTH_SHORT).show()
                // Handle auction end logic
            }
        }.start()
    }

    override fun onDestroy() {
        super.onDestroy()
        countDownTimer?.cancel()
    }
}
