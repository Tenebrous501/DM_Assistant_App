package com.jayas.dm_assistant.ui.map

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.jayas.dm_assistant.data.model.SavedMap
import com.jayas.dm_assistant.databinding.ListItemSavedMapBinding
import java.text.SimpleDateFormat
import java.util.*

class SavedMapsAdapter(private val onClick: (SavedMap) -> Unit) :
    ListAdapter<SavedMap, SavedMapsAdapter.SavedMapViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SavedMapViewHolder {
        val binding = ListItemSavedMapBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return SavedMapViewHolder(binding, onClick)
    }

    override fun onBindViewHolder(holder: SavedMapViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class SavedMapViewHolder(
        private val binding: ListItemSavedMapBinding,
        private val onClick: (SavedMap) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(savedMap: SavedMap) {
            binding.mapNameTextView.text = savedMap.name
            val sdf = SimpleDateFormat("MMM dd, yyyy, h:mm a", Locale.getDefault())
            binding.mapTimestampTextView.text = "Saved on: ${sdf.format(Date(savedMap.timestamp))}"
            binding.root.setOnClickListener { onClick(savedMap) }
        }
    }

    companion object DiffCallback : DiffUtil.ItemCallback<SavedMap>() {
        override fun areItemsTheSame(oldItem: SavedMap, newItem: SavedMap) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: SavedMap, newItem: SavedMap) = oldItem == newItem
    }
}