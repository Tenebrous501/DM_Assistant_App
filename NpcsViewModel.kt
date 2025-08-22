package com.jayas.dm_assistant.ui.npcs

import androidx.lifecycle.*
import com.jayas.dm_assistant.data.model.NPC
import com.jayas.dm_assistant.data.repository.EntityRepository
import kotlinx.coroutines.launch

class NpcsViewModel(private val repository: EntityRepository) : ViewModel() {
    private var fullNpcList = listOf<NPC>()

    private val _npcs = MutableLiveData<List<NPC>>()
    val npcs: LiveData<List<NPC>> = _npcs

    fun loadNpcs() {
        viewModelScope.launch {
            fullNpcList = repository.getAllNpcs()
            _npcs.value = fullNpcList
        }
    }

    fun filterNpcs(query: String) {
        if (query.isEmpty()) {
            _npcs.value = fullNpcList
        } else {
            _npcs.value = fullNpcList.filter { it.name.contains(query, ignoreCase = true) }
        }
    }
}
