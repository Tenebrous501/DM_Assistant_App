package com.jayas.dm_assistant.ui.map

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.jayas.dm_assistant.data.repository.EntityRepository

class MapGeneratorViewModelFactory(private val repository: EntityRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MapGeneratorViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MapGeneratorViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}