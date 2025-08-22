package com.jayas.dm_assistant.ui.npcs

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.jayas.dm_assistant.data.repository.EntityRepository

class NpcsViewModelFactory(private val repository: EntityRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(NpcsViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return NpcsViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}