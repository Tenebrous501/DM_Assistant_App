package com.jayas.dm_assistant.ui.monsters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.jayas.dm_assistant.data.model.Monster
import com.jayas.dm_assistant.databinding.ListItemEntityBinding

class MonsterAdapter(private val onClick: (Monster) -> Unit) : ListAdapter<Monster, MonsterAdapter.MonsterViewHolder>(MonsterDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MonsterViewHolder {
        val binding = ListItemEntityBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MonsterViewHolder(binding, onClick)
    }

    override fun onBindViewHolder(holder: MonsterViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class MonsterViewHolder(private val binding: ListItemEntityBinding, val onClick: (Monster) -> Unit) : RecyclerView.ViewHolder(binding.root) {
        fun bind(monster: Monster) {
            binding.root.setOnClickListener { onClick(monster) }
            binding.text1.text = monster.name
            // FIX: Use camelCase for challengeRating
            binding.text2.text = "CR: ${monster.challengeRating}"
        }
    }
}

class MonsterDiffCallback : DiffUtil.ItemCallback<Monster>() {
    override fun areItemsTheSame(oldItem: Monster, newItem: Monster): Boolean {
        // FIX: Compare by slug, not id
        return oldItem.slug == newItem.slug
    }

    override fun areContentsTheSame(oldItem: Monster, newItem: Monster): Boolean {
        return oldItem == newItem
    }
}