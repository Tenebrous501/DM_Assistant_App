package com.jayas.dm_assistant.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jayas.dm_assistant.data.model.Monster
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch

class SharedViewModel : ViewModel() {

    // FIX: Added replay=1 and onBufferOverflow to ensure the event is held
    // until a listener is ready to receive it.
    private val _addMonstersToCombatEvent = MutableSharedFlow<List<Monster>>(
        replay = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )
    val addMonstersToCombatEvent = _addMonstersToCombatEvent.asSharedFlow()

    fun onAddMonstersToCombatClicked(monsters: List<Monster>) {
        viewModelScope.launch {
            _addMonstersToCombatEvent.emit(monsters)
        }
    }
}