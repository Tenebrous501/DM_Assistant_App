package com.jayas.dm_assistant.ui.magicItems

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jayas.dm_assistant.data.model.MagicItem
import com.jayas.dm_assistant.data.repository.EntityRepository
import com.jayas.dm_assistant.data.util.NetworkState
import kotlinx.coroutines.launch

class MagicItemsViewModel(private val repository: EntityRepository) : ViewModel() {

    private var fullMagicItemList = listOf<MagicItem>()

    // This now holds the NetworkState, not just the list
    private val _magicItemState = MutableLiveData<NetworkState<List<MagicItem>>>()
    val magicItemState: LiveData<NetworkState<List<MagicItem>>> = _magicItemState

    // LiveData to hold the list of rarity filter options
    private val _rarities = MutableLiveData<List<String>>()
    val rarities: LiveData<List<String>> = _rarities

    fun loadMagicItems(forceRefresh: Boolean = false) {
        viewModelScope.launch {
            _magicItemState.value = NetworkState.Loading
            try {
                val items = repository.getMagicItems(forceRefresh)
                fullMagicItemList = items
                _magicItemState.value = NetworkState.Success(items)
                loadRarities()
            } catch (e: Exception) {
                _magicItemState.value = NetworkState.Error("Failed to load magic items: ${e.message}")
            }
        }
    }

    private fun loadRarities() {
        viewModelScope.launch {
            _rarities.value = repository.getMagicItemRarities()
        }
    }


    fun filterMagicItems(query: String = "", rarity: String? = null) {
        var filteredList = fullMagicItemList

        if (rarity != null && rarity != "All") {
            filteredList = filteredList.filter { it.rarity.equals(rarity, ignoreCase = true) }
        }

        if (query.isNotEmpty()) {
            // FIX: Use the safe call operator (?.) to handle a potentially null name
            filteredList = filteredList.filter { it.name?.contains(query, ignoreCase = true) == true }
        }

        _magicItemState.value = NetworkState.Success(filteredList)
    }
}