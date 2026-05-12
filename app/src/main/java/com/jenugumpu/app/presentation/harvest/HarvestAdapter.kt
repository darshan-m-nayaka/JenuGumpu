package com.jenugumpu.app.presentation.harvest

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.jenugumpu.app.databinding.ItemHarvestBinding
import com.jenugumpu.app.domain.model.HarvestEntry
import java.text.SimpleDateFormat
import java.util.*

class HarvestAdapter(
    private val onEdit: (HarvestEntry) -> Unit,
    private val onLocationClick: (HarvestEntry) -> Unit = {}
) : ListAdapter<HarvestEntry, HarvestAdapter.HarvestViewHolder>(DiffCallback) {

    fun getItemAt(position: Int): HarvestEntry = getItem(position)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HarvestViewHolder {
        val binding = ItemHarvestBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return HarvestViewHolder(binding)
    }

    override fun onBindViewHolder(holder: HarvestViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class HarvestViewHolder(
        private val binding: ItemHarvestBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        private val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

        fun bind(entry: HarvestEntry) {
            binding.tvDate.text = dateFormat.format(entry.date)
            binding.tvQuantity.text = "${entry.quantityKg} kg"
            binding.tvFloralSource.text = entry.floralSource
            if (entry.latitude != 0.0) {
                binding.tvLocation.text =
                    "${String.format("%.4f", entry.latitude)}, ${String.format("%.4f", entry.longitude)}"
                binding.tvLocation.setOnClickListener { onLocationClick(entry) }
            } else {
                binding.tvLocation.text = "Location unavailable"
                binding.tvLocation.setOnClickListener(null)
            }
            binding.tvNotes.text = entry.notes.ifBlank { "—" }
            binding.btnEdit.setOnClickListener { onEdit(entry) }
        }
    }

    companion object DiffCallback : DiffUtil.ItemCallback<HarvestEntry>() {
        override fun areItemsTheSame(oldItem: HarvestEntry, newItem: HarvestEntry) =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: HarvestEntry, newItem: HarvestEntry) =
            oldItem == newItem
    }
}
