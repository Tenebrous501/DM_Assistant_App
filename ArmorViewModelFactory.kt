package com.jayas.dm_assistant.ui.armor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.jayas.dm_assistant.data.repository.EntityRepository

class ArmorViewModelFactory(private val repository: EntityRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ArmorViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ArmorViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}