package com.example.chitprime.ui.admin

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.chitprime.databinding.ItemGroupAdminBinding
import com.example.chitprime.model.Group
import java.text.NumberFormat
import java.util.Locale

class GroupAdminAdapter(
    private val onManageMembers: (Group) -> Unit
) : ListAdapter<Group, GroupAdminAdapter.GroupViewHolder>(GroupDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GroupViewHolder {
        val binding = ItemGroupAdminBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return GroupViewHolder(binding)
    }

    override fun onBindViewHolder(holder: GroupViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class GroupViewHolder(private val binding: ItemGroupAdminBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(group: Group) {
            binding.tvGroupNameAdmin.text = group.groupName
            val format = NumberFormat.getCurrencyInstance(Locale("en", "IN"))
            val totalValue = group.contributionAmount * group.totalMembers
            binding.tvGroupDetailsAdmin.text = "Total Value: ${format.format(totalValue)} | Members: ${group.membersList.size}/${group.totalMembers}"
            
            binding.btnManageMembers.setOnClickListener { onManageMembers(group) }
        }
    }

    class GroupDiffCallback : DiffUtil.ItemCallback<Group>() {
        override fun areItemsTheSame(oldItem: Group, newItem: Group): Boolean = oldItem.groupId == newItem.groupId
        override fun areContentsTheSame(oldItem: Group, newItem: Group): Boolean = oldItem == newItem
    }
}
