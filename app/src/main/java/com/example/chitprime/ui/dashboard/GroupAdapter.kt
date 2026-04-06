package com.example.chitprime.ui.dashboard

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.chitprime.databinding.ItemGroupBinding
import com.example.chitprime.model.Group
import java.text.NumberFormat
import java.util.Locale

class GroupAdapter(private val onGroupClick: (Group) -> Unit) :
    ListAdapter<Group, GroupAdapter.GroupViewHolder>(GroupDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GroupViewHolder {
        val binding = ItemGroupBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return GroupViewHolder(binding)
    }

    override fun onBindViewHolder(holder: GroupViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class GroupViewHolder(private val binding: ItemGroupBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(group: Group) {
            binding.tvGroupName.text = group.groupName
            val format = NumberFormat.getCurrencyInstance(Locale("en", "IN"))
            val totalValue = group.contributionAmount * group.totalMembers
            binding.tvAmount.text = format.format(totalValue)
            binding.tvMembers.text = "${group.membersList.size} Members"
            binding.root.setOnClickListener { onGroupClick(group) }
        }
    }

    class GroupDiffCallback : DiffUtil.ItemCallback<Group>() {
        override fun areItemsTheSame(oldItem: Group, newItem: Group): Boolean =
            oldItem.groupId == newItem.groupId

        override fun areContentsTheSame(oldItem: Group, newItem: Group): Boolean =
            oldItem == newItem
    }
}
