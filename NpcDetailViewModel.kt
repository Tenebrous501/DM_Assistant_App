package com.jayas.dm_assistant.ui.npcs

import androidx.lifecycle.*
import com.jayas.dm_assistant.data.model.NPC
import com.jayas.dm_assistant.data.repository.EntityRepository
import kotlinx.coroutines.launch

class NpcDetailViewModel(private val repository: EntityRepository) : ViewModel() {

    private val _npc = MutableLiveData<NPC?>()
    val npc: LiveData<NPC?> = _npc

    fun loadNpc(id: Int) {
        viewModelScope.launch {
            _npc.value = repository.getNpcById(id)
        }
    }

    fun saveNpc(npc: NPC) {
        viewModelScope.launch {
            repository.insertNpc(npc)
        }
    }

    fun deleteNpc(npc: NPC) {
        viewModelScope.launch {
            repository.deleteNpc(npc)
        }
    }
}

class NpcDetailViewModelFactory(private val repository: EntityRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(NpcDetailViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return NpcDetailViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}