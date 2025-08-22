package com.jayas.dm_assistant.ui.combat

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class CombatTrackerViewModel : ViewModel() {

    // The private, mutable list of combatants that we will manage.
    private val _combatantList = mutableListOf<Combatant>()

    // The public LiveData that the UI will observe to display the combatants.
    private val _combatants = MutableLiveData<List<Combatant>>()
    val combatants: LiveData<List<Combatant>> = _combatants

    // LiveData to track the current round number.
    private val _roundNumber = MutableLiveData(1)
    val roundNumber: LiveData<Int> = _roundNumber

    // LiveData to track the index of the creature whose turn it is.
    private val _currentTurnIndex = MutableLiveData(0)
    val currentTurnIndex: LiveData<Int> = _currentTurnIndex

    // Adds a new combatant, sorts the list by initiative, and updates the UI.
    fun addCombatant(name: String, hp: Int, initiative: Int) {
        val newCombatant = Combatant(name = name, hp = hp, initiative = initiative)
        _combatantList.add(newCombatant)
        // Sort the list by initiative in descending order (highest goes first).
        _combatantList.sortByDescending { it.initiative }
        // Post a new copy of the list to the LiveData to trigger UI updates.
        _combatants.value = _combatantList.toList()
    }

    // Removes a combatant from the encounter.
    fun removeCombatant(combatantId: String) {
        _combatantList.removeAll { it.id == combatantId }
        _combatants.value = _combatantList.toList()
        // Adjust turn index if the removed combatant was before the current one.
        if (_currentTurnIndex.value ?: 0 >= _combatantList.size) {
            _currentTurnIndex.value = 0
        }
    }

    // Applies damage to a specific combatant.
    fun damageCombatant(combatantId: String, damage: Int) {
        val index = _combatantList.indexOfFirst { it.id == combatantId }
        if (index != -1) {
            val oldCombatant = _combatantList[index]
            val newHp = oldCombatant.hp - damage
            _combatantList[index] = oldCombatant.copy(hp = newHp)
            _combatants.value = _combatantList.toList()
        }
    }

    // Heals a specific combatant.
    fun healCombatant(combatantId: String, healing: Int) {
        val index = _combatantList.indexOfFirst { it.id == combatantId }
        if (index != -1) {
            val oldCombatant = _combatantList[index]
            val newHp = oldCombatant.hp + healing
            _combatantList[index] = oldCombatant.copy(hp = newHp)
            _combatants.value = _combatantList.toList()
        }
    }

    // Advances to the next turn, or the next round if the turn order resets.
    fun nextTurn() {
        if (_combatantList.isEmpty()) return

        var nextIndex = (_currentTurnIndex.value ?: 0) + 1

        // If the next index is out of bounds, it's a new round.
        if (nextIndex >= _combatantList.size) {
            nextIndex = 0
            _roundNumber.value = (_roundNumber.value ?: 0) + 1
        }
        _currentTurnIndex.value = nextIndex
    }
    fun editInitiative(combatantId: String, newInitiative: Int) {
        val index = _combatantList.indexOfFirst { it.id == combatantId }
        if (index != -1) {
            val oldCombatant = _combatantList[index]
            // Create an updated combatant with the new initiative
            _combatantList[index] = oldCombatant.copy(initiative = newInitiative)
            // Re-sort the entire list based on the new initiative order
            _combatantList.sortByDescending { it.initiative }
            // Update the LiveData to refresh the UI
            _combatants.value = _combatantList.toList()
        }
    }
    // Add this new function to your CombatTrackerViewModel
    fun resetCombat() {
        // Reset round number
        _roundNumber.value = 1
        // Reset the current turn index
        _currentTurnIndex.value = 0
        // Sort combatants by initiative to prepare for the new round
        // This assumes you have a private property like `_combatants` that you can modify
        val sortedList = _combatants.value?.sortedByDescending { it.initiative }
        _combatants.value = sortedList
    }
}