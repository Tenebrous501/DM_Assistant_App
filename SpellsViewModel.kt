package com.jayas.dm_assistant.ui.spells

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jayas.dm_assistant.data.model.Spell
import com.jayas.dm_assistant.data.repository.EntityRepository
import com.jayas.dm_assistant.data.util.NetworkState // IMPORTANT: Import NetworkState
import kotlinx.coroutines.launch

class SpellsViewModel(private val repository: EntityRepository) : ViewModel() {

    // REPLACED: This now holds the NetworkState, not just the list
    private val _spellState = MutableLiveData<NetworkState<List<Spell>>>()
    val spellState: LiveData<NetworkState<List<Spell>>> = _spellState

    // LiveData for populating the filter dropdowns
    private val _levels = MutableLiveData<List<String>>()
    val levels: LiveData<List<String>> = _levels
    private val _schools = MutableLiveData<List<String>>()
    val schools: LiveData<List<String>> = _schools
    private val _classes = MutableLiveData<List<String>>()
    val classes: LiveData<List<String>> = _classes

    fun loadInitialData() {
        viewModelScope.launch {
            _spellState.value = NetworkState.Loading // 1. Set state to Loading
            try {
                val spells = repository.getSpells()
                _spellState.value = NetworkState.Success(spells) // 2. Set state to Success with data
                loadFilterOptions()
            } catch (e: Exception) {
                _spellState.value = NetworkState.Error("Failed to load spells: ${e.message}") // 3. Set state to Error
            }
        }
    }

    private fun loadFilterOptions() {
        viewModelScope.launch {
            _levels.value = repository.getSpellLevels().map { it.toString() }
            _schools.value = repository.getSpellSchools()
            _classes.value = repository.getSpellClasses()
        }
    }

    fun filterSpells(query: String, level: String, school: String, className: String) {
        viewModelScope.launch {
            val levelFilter = if (level == "All Levels") "%" else level
            val schoolFilter = if (school == "All Schools") "%" else school
            val classFilter = if (className == "All Classes") "" else className

            // When filtering, we wrap the result in a Success state
            val filteredSpells = repository.getFilteredSpells(query, levelFilter, schoolFilter, classFilter)
            _spellState.value = NetworkState.Success(filteredSpells)
        }
    }
}