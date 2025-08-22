package com.jayas.dm_assistant.ui.npcs

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.jayas.dm_assistant.data.model.NPC
import com.jayas.dm_assistant.databinding.ListItemEntityBinding

class NpcAdapter(private val onClick: (NPC) -> Unit) :
    ListAdapter<NPC, NpcAdapter.NpcViewHolder>(NpcDiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NpcViewHolder {
        val binding = ListItemEntityBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return NpcViewHolder(binding, onClick)
    }

    override fun onBindViewHolder(holder: NpcViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class NpcViewHolder(
        private val binding: ListItemEntityBinding,
        private val onClick: (NPC) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(npc: NPC) {
            binding.text1.text = npc.name
            binding.text2.text = npc.location ?: "Unknown Location"
            binding.root.setOnClickListener { onClick(npc) }
        }
    }

    companion object NpcDiffCallback : DiffUtil.ItemCallback<NPC>() {
        override fun areItemsTheSame(oldItem: NPC, newItem: NPC) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: NPC, newItem: NPC) = oldItem == newItem
    }
}