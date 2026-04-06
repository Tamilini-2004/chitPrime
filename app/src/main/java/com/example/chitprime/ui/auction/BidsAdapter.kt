package com.example.chitprime.ui.auction

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.chitprime.databinding.ItemBidBinding
import com.example.chitprime.model.Bid
import java.text.SimpleDateFormat
import java.util.*

class BidsAdapter : ListAdapter<Bid, BidsAdapter.BidViewHolder>(BidDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BidViewHolder {
        val binding = ItemBidBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return BidViewHolder(binding)
    }

    override fun onBindViewHolder(holder: BidViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class BidViewHolder(private val binding: ItemBidBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(bid: Bid) {
            binding.tvBidAmount.text = "₹${String.format("%,.0f", bid.amount)}"
            binding.tvBidTime.text = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(bid.timestamp))
            binding.tvBidderId.text = "User: ${bid.userId.take(8)}..."
        }
    }

    class BidDiffCallback : DiffUtil.ItemCallback<Bid>() {
        override fun areItemsTheSame(oldItem: Bid, newItem: Bid): Boolean {
            return oldItem.bidId == newItem.bidId
        }

        override fun areContentsTheSame(oldItem: Bid, newItem: Bid): Boolean {
            return oldItem == newItem
        }
    }
}
