package com.jayas.dm_assistant.ui.monsters

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.jayas.dm_assistant.data.repository.EntityRepository

class MonstersViewModelFactory(private val repository: EntityRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MonstersViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MonstersViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}