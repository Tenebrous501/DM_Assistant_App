package com.jayas.dm_assistant.ui.notes

import androidx.lifecycle.*
import com.jayas.dm_assistant.data.model.Note
import com.jayas.dm_assistant.data.repository.EntityRepository
import kotlinx.coroutines.launch

class NoteListViewModel(private val repository: EntityRepository) : ViewModel() {
    private val _notes = MutableLiveData<List<Note>>()
    val notes: LiveData<List<Note>> = _notes

    fun loadNotes() {
        viewModelScope.launch {
            _notes.value = repository.getAllNotes()
        }
    }
}