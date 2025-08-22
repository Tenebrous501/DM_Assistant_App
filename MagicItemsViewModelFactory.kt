package com.jayas.dm_assistant.ui.magicItems

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.jayas.dm_assistant.data.repository.EntityRepository

class MagicItemsViewModelFactory(private val repository: EntityRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        // This factory creates the LIST ViewModel
        if (modelClass.isAssignableFrom(MagicItemsViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MagicItemsViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}