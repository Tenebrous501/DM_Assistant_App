package com.jayas.dm_assistant.ui.combat

import androidx.lifecycle.*
import com.jayas.dm_assistant.data.model.Monster
import com.jayas.dm_assistant.data.repository.EntityRepository
import kotlinx.coroutines.launch

// This ViewModel just manages fetching and filtering the monster list for our dialog
class MonsterSelectionViewModel(private val repository: EntityRepository) : ViewModel() {

    private var fullMonsterList = listOf<Monster>()

    private val _filteredMonsters = MutableLiveData<List<Monster>>()
    val filteredMonsters: LiveData<List<Monster>> = _filteredMonsters

    init {
        loadMonsters()
    }

    private fun loadMonsters() {
        viewModelScope.launch {
            fullMonsterList = repository.getMonsters()
            _filteredMonsters.value = fullMonsterList
        }
    }

    fun filterMonsters(query: String) {
        if (query.isEmpty()) {
            _filteredMonsters.value = fullMonsterList
        } else {
            _filteredMonsters.value = fullMonsterList.filter {
                it.name?.contains(query, ignoreCase = true) == true
            }
        }
    }
}

// A factory is needed to create this ViewModel with the repository
class MonsterSelectionViewModelFactory(private val repository: EntityRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MonsterSelectionViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MonsterSelectionViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}