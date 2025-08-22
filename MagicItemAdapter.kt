package com.jayas.dm_assistant.ui.magicItems

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.jayas.dm_assistant.data.model.MagicItem
import com.jayas.dm_assistant.databinding.ListItemEntityBinding

class MagicItemAdapter(private val onClick: (MagicItem) -> Unit) : ListAdapter<MagicItem, MagicItemAdapter.MagicItemViewHolder>(MagicItemDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MagicItemViewHolder {
        val binding = ListItemEntityBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MagicItemViewHolder(binding, onClick)
    }

    override fun onBindViewHolder(holder: MagicItemViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class MagicItemViewHolder(private val binding: ListItemEntityBinding, val onClick: (MagicItem) -> Unit) : RecyclerView.ViewHolder(binding.root) {
        fun bind(magicItem: MagicItem) {
            binding.root.setOnClickListener { onClick(magicItem) }
            binding.text1.text = magicItem.name
            binding.text2.text = magicItem.rarity
        }
    }
}

class MagicItemDiffCallback : DiffUtil.ItemCallback<MagicItem>() {
    override fun areItemsTheSame(oldItem: MagicItem, newItem: MagicItem): Boolean {
        // FIX: Compare by slug, not id
        return oldItem.slug == newItem.slug
    }

    override fun areContentsTheSame(oldItem: MagicItem, newItem: MagicItem): Boolean {
        return oldItem == newItem
    }
}