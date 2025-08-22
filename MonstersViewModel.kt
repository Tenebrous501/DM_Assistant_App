package com.jayas.dm_assistant.ui.monsters

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jayas.dm_assistant.data.model.Monster
import com.jayas.dm_assistant.data.repository.EntityRepository
import com.jayas.dm_assistant.data.util.NetworkState // IMPORTANT: Import NetworkState
import kotlinx.coroutines.launch

class MonstersViewModel(private val repository: EntityRepository) : ViewModel() {

    private var fullMonsterList = listOf<Monster>()

    // REPLACED: This now holds the NetworkState, not just the list
    private val _monsterState = MutableLiveData<NetworkState<List<Monster>>>()
    val monsterState: LiveData<NetworkState<List<Monster>>> = _monsterState

    // LiveData for populating the filter dropdowns (remains the same)
    private val _challengeRatings = MutableLiveData<List<String>>()
    val challengeRatings: LiveData<List<String>> = _challengeRatings
    private val _types = MutableLiveData<List<String>>()
    val types: LiveData<List<String>> = _types
    private val _sizes = MutableLiveData<List<String>>()
    val sizes: LiveData<List<String>> = _sizes

    fun loadInitialData() {
        viewModelScope.launch {
            // 1. Immediately post the Loading state to the UI
            _monsterState.value = NetworkState.Loading
            try {
                // 2. Fetch the data from the repository
                val monsters = repository.getMonsters()
                fullMonsterList = monsters
                // 3. On success, post the Success state with the data
                _monsterState.value = NetworkState.Success(monsters)
                // Also load the filter options
                loadFilterOptions()
            } catch (e: Exception) {
                // 4. On failure, post the Error state
                _monsterState.value = NetworkState.Error("Failed to load monsters: ${e.message}")
            }
        }
    }

    private fun loadFilterOptions() {
        viewModelScope.launch {
            _challengeRatings.value = repository.getMonsterChallengeRatings()
            _types.value = repository.getMonsterTypes()
            _sizes.value = repository.getMonsterSizes()
        }
    }

    fun filterMonsters(query: String, cr: String, type: String, size: String) {
        // When filtering, we don't need a loading state, we just update the list
        // Note: This now uses the local fullMonsterList for filtering, which is very fast.

        var filteredList = fullMonsterList

        if (cr != "All CR") {
            filteredList = filteredList.filter { it.challengeRating == cr }
        }
        if (type != "All Types") {
            filteredList = filteredList.filter { it.type.equals(type, ignoreCase = true) }
        }
        if (size != "All Sizes") {
            filteredList = filteredList.filter { it.size.equals(size, ignoreCase = true) }
        }
        if (query.isNotEmpty()) {
            filteredList = filteredList.filter { it.name?.contains(query, ignoreCase = true) == true }
        }

        _monsterState.value = NetworkState.Success(filteredList)
    }
}