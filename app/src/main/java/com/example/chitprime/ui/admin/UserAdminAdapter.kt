package com.example.chitprime.ui.admin

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.chitprime.R
import com.example.chitprime.databinding.ItemUserAdminBinding
import com.example.chitprime.model.User

class UserAdminAdapter(
    private val onBlockToggle: (User) -> Unit,
    private val onViewDetails: (User) -> Unit
) : ListAdapter<User, UserAdminAdapter.UserViewHolder>(UserDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserViewHolder {
        val binding = ItemUserAdminBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return UserViewHolder(binding)
    }

    override fun onBindViewHolder(holder: UserViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class UserViewHolder(private val binding: ItemUserAdminBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(user: User) {
            binding.tvUserName.text = user.name
            binding.tvUserEmail.text = user.email
            binding.tvKycStatus.text = user.kycStatus
            
            // Status Tag color
            binding.tvKycStatus.setBackgroundColor(when(user.kycStatus) {
                "APPROVED" -> Color.parseColor("#E8F5E9")
                "REJECTED" -> Color.parseColor("#FFEBEE")
                else -> Color.parseColor("#FFF3E0")
            })
            binding.tvKycStatus.setTextColor(when(user.kycStatus) {
                "APPROVED" -> Color.parseColor("#4CAF50")
                "REJECTED" -> Color.parseColor("#F44336")
                else -> Color.parseColor("#FF9800")
            })

            binding.btnBlock.text = if (user.isBlocked) "Unblock" else "Block User"
            binding.btnBlock.setTextColor(if (user.isBlocked) Color.GRAY else Color.RED)

            Glide.with(binding.ivUserImage.context)
                .load(user.profileImage)
                .placeholder(R.drawable.ic_profile_placeholder)
                .circleCrop()
                .into(binding.ivUserImage)

            binding.btnBlock.setOnClickListener { onBlockToggle(user) }
            binding.btnViewDetails.setOnClickListener { onViewDetails(user) }
        }
    }

    class UserDiffCallback : DiffUtil.ItemCallback<User>() {
        override fun areItemsTheSame(oldItem: User, newItem: User): Boolean = oldItem.uid == newItem.uid
        override fun areContentsTheSame(oldItem: User, newItem: User): Boolean = oldItem == newItem
    }
}
