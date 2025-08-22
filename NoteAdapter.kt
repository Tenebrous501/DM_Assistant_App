package com.jayas.dm_assistant.ui.notes

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.jayas.dm_assistant.data.model.Note
import com.jayas.dm_assistant.databinding.ListItemNoteBinding

class NoteAdapter(private val onClick: (Note) -> Unit) :
    ListAdapter<Note, NoteAdapter.NoteViewHolder>(NoteDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoteViewHolder {
        val binding = ListItemNoteBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return NoteViewHolder(binding, onClick)
    }

    override fun onBindViewHolder(holder: NoteViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class NoteViewHolder(private val binding: ListItemNoteBinding, private val onClick: (Note) -> Unit) :
        RecyclerView.ViewHolder(binding.root) {

        private var currentNote: Note? = null

        init {
            itemView.setOnClickListener { currentNote?.let(onClick) }
        }

        fun bind(note: Note) {
            currentNote = note
            binding.noteTitle.text = note.title
            binding.noteContentPreview.text = note.content
        }
    }
}

class NoteDiffCallback : DiffUtil.ItemCallback<Note>() {
    override fun areItemsTheSame(oldItem: Note, newItem: Note): Boolean = oldItem.id == newItem.id
    override fun areContentsTheSame(oldItem: Note, newItem: Note): Boolean = oldItem == newItem
}