package com.jayas.dm_assistant.ui.notes

import androidx.lifecycle.*
import com.jayas.dm_assistant.data.model.Note
import com.jayas.dm_assistant.data.repository.EntityRepository
import kotlinx.coroutines.launch

class NoteDetailViewModel(private val repository: EntityRepository) : ViewModel() {
    private val _note = MutableLiveData<Note?>()
    val note: LiveData<Note?> = _note

    fun loadNote(noteId: Int) {
        viewModelScope.launch {
            _note.value = repository.getNoteById(noteId)
        }
    }

    fun saveNote(noteId: Int?, title: String, content: String) {
        viewModelScope.launch {
            if (noteId == null || noteId == -1) { // New note
                val newNote = Note(title = title, content = content)
                repository.insertNote(newNote)
            } else { // Existing note
                val updatedNote = Note(id = noteId, title = title, content = content)
                repository.updateNote(updatedNote)
            }
        }
    }
}

class NoteDetailViewModelFactory(private val repository: EntityRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(NoteDetailViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return NoteDetailViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}