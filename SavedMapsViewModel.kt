package com.jayas.dm_assistant.ui.map

import androidx.lifecycle.*
import com.jayas.dm_assistant.data.model.SavedMap
import com.jayas.dm_assistant.data.repository.EntityRepository
import kotlinx.coroutines.launch

class SavedMapsViewModel(private val repository: EntityRepository) : ViewModel() {
    private val _savedMaps = MutableLiveData<List<SavedMap>>()
    val savedMaps: LiveData<List<SavedMap>> = _savedMaps

    fun loadSavedMaps() {
        viewModelScope.launch {
            _savedMaps.value = repository.getAllSavedMaps()
        }
    }
}

class SavedMapsViewModelFactory(private val repository: EntityRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SavedMapsViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return SavedMapsViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}