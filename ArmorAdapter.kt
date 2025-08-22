package com.jayas.dm_assistant.ui.armor

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.jayas.dm_assistant.data.model.Armor
import com.jayas.dm_assistant.databinding.ListItemEntityBinding

class ArmorAdapter(private val onClick: (Armor) -> Unit) : ListAdapter<Armor, ArmorAdapter.ArmorViewHolder>(ArmorDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ArmorViewHolder {
        val binding = ListItemEntityBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ArmorViewHolder(binding, onClick)
    }

    override fun onBindViewHolder(holder: ArmorViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class ArmorViewHolder(private val binding: ListItemEntityBinding, val onClick: (Armor) -> Unit) : RecyclerView.ViewHolder(binding.root) {
        fun bind(armor: Armor) {
            binding.root.setOnClickListener { onClick(armor) }
            binding.text1.text = armor.name
            // FIX: Use camelCase for acString
            binding.text2.text = armor.acString
        }
    }
}

class ArmorDiffCallback : DiffUtil.ItemCallback<Armor>() {
    override fun areItemsTheSame(oldItem: Armor, newItem: Armor): Boolean {
        // FIX: Compare by slug, not id
        return oldItem.slug == newItem.slug
    }

    override fun areContentsTheSame(oldItem: Armor, newItem: Armor): Boolean {
        return oldItem == newItem
    }
}