package com.example.chitprime.ui.admin

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.chitprime.databinding.ItemKycRequestBinding
import com.example.chitprime.model.User

class KycRequestAdapter(
    private val onViewDocs: (User) -> Unit,
    private val onApprove: (User) -> Unit,
    private val onReject: (User) -> Unit
) : ListAdapter<User, KycRequestAdapter.KycViewHolder>(UserDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): KycViewHolder {
        val binding = ItemKycRequestBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return KycViewHolder(binding)
    }

    override fun onBindViewHolder(holder: KycViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class KycViewHolder(private val binding: ItemKycRequestBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(user: User) {
            binding.tvUserName.text = user.name
            binding.tvUserEmail.text = user.email
            
            binding.btnViewDocs.setOnClickListener { onViewDocs(user) }
            binding.btnApprove.setOnClickListener { onApprove(user) }
            binding.btnReject.setOnClickListener { onReject(user) }
        }
    }

    class UserDiffCallback : DiffUtil.ItemCallback<User>() {
        override fun areItemsTheSame(oldItem: User, newItem: User): Boolean = oldItem.uid == newItem.uid
        override fun areContentsTheSame(oldItem: User, newItem: User): Boolean = oldItem == newItem
    }
}
