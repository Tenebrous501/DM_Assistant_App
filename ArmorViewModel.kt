package com.jayas.dm_assistant.ui.armor

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jayas.dm_assistant.data.model.Armor
import com.jayas.dm_assistant.data.repository.EntityRepository
import kotlinx.coroutines.launch

class ArmorViewModel(private val repository: EntityRepository) : ViewModel() {

    private val _armors = MutableLiveData<List<Armor>>()
    val armors: LiveData<List<Armor>> = _armors

    fun loadArmor(forceRefresh: Boolean = false) {
        viewModelScope.launch {
            _armors.value = repository.getArmor(forceRefresh)
        }
    }
}
