package com.jayas.dm_assistant.ui.spells

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.jayas.dm_assistant.data.model.Spell
import com.jayas.dm_assistant.databinding.ListItemEntityBinding

class SpellAdapter(private val onClick: (Spell) -> Unit) : ListAdapter<Spell, SpellAdapter.SpellViewHolder>(SpellDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SpellViewHolder {
        val binding = ListItemEntityBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return SpellViewHolder(binding, onClick)
    }

    override fun onBindViewHolder(holder: SpellViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class SpellViewHolder(private val binding: ListItemEntityBinding, val onClick: (Spell) -> Unit) : RecyclerView.ViewHolder(binding.root) {
        fun bind(spell: Spell) {
            binding.root.setOnClickListener { onClick(spell) }
            binding.text1.text = spell.name
            binding.text2.text = "Level ${spell.level} ${spell.school}"
        }
    }
}

class SpellDiffCallback : DiffUtil.ItemCallback<Spell>() {
    override fun areItemsTheSame(oldItem: Spell, newItem: Spell): Boolean {
        // FIX: Compare by slug, not id
        return oldItem.slug == newItem.slug
    }

    override fun areContentsTheSame(oldItem: Spell, newItem: Spell): Boolean {
        return oldItem == newItem
    }
}