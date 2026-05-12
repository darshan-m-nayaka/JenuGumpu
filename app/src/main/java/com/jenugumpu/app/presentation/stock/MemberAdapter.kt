package com.jenugumpu.app.presentation.stock

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.jenugumpu.app.databinding.ItemMemberBinding
import com.jenugumpu.app.domain.model.Member
import com.jenugumpu.app.domain.model.MemberRole

class MemberAdapter(
    private val onEdit: (Member) -> Unit,
    private val onDelete: (Member) -> Unit
) : ListAdapter<MemberWithHarvestInfo, MemberAdapter.MemberViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MemberViewHolder {
        val binding = ItemMemberBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MemberViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MemberViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class MemberViewHolder(private val binding: ItemMemberBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: MemberWithHarvestInfo) {
            val member = item.member
            binding.tvName.text = member.name
            binding.tvPhone.text = member.phone
            binding.tvHoneyName.text = item.honeyName
            binding.tvHoneyKg.text = String.format("%.1f kg", item.totalKg)
            binding.tvRole.text = if (member.role == MemberRole.GROUP_LEADER) "Group Leader" else "Hunter"
            binding.tvInitial.text = member.name.firstOrNull()?.uppercase() ?: "?"
            binding.btnEdit.setOnClickListener { onEdit(member) }
            binding.btnDelete.setOnClickListener { onDelete(member) }
        }
    }

    companion object DiffCallback : DiffUtil.ItemCallback<MemberWithHarvestInfo>() {
        override fun areItemsTheSame(oldItem: MemberWithHarvestInfo, newItem: MemberWithHarvestInfo) = oldItem.member.id == newItem.member.id
        override fun areContentsTheSame(oldItem: MemberWithHarvestInfo, newItem: MemberWithHarvestInfo) = oldItem == newItem
    }
}
