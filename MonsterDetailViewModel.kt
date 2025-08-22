package com.jayas.dm_assistant.ui.monsters

import androidx.lifecycle.*
import com.jayas.dm_assistant.data.model.Monster
import com.jayas.dm_assistant.data.repository.EntityRepository
import kotlinx.coroutines.launch
import java.util.Locale

class MonsterDetailViewModel(private val repository: EntityRepository) : ViewModel() {

    private val _monster = MutableLiveData<Monster?>()
    val monster: LiveData<Monster?> = _monster

    fun loadMonster(monsterSlug: String) {
        viewModelScope.launch {
            _monster.value = repository.getMonsterBySlug(monsterSlug)
        }
    }

    private fun generateSlug(from: String): String {
        return from.lowercase(Locale.getDefault()).replace(" ", "-").replace(Regex("[^a-z0-9-]"), "")
    }

    fun saveMonster(
        monsterSlug: String?,
        name: String,
        ac: Int,
        hp: Int,
        str: Int,
        dex: Int,
        con: Int,
        int: Int,
        wis: Int,
        cha: Int
    ) {
        viewModelScope.launch {
            val slugToSave = monsterSlug ?: generateSlug(name)

            val monsterToSave = Monster(
                slug = slugToSave,
                name = name,
                armorClass = ac,
                hitPoints = hp,
                strength = str,
                dexterity = dex,
                constitution = con,
                intelligence = int,
                wisdom = wis,
                charisma = cha,
                isCustom = true,
                // FIX: Provide an empty list for the 'environments' of a custom monster
                environments = emptyList(),
                // Preserve other details if they exist (for editing)
                size = _monster.value?.size,
                type = _monster.value?.type,
                subtype = _monster.value?.subtype,
                alignment = _monster.value?.alignment,
                hitDice = _monster.value?.hitDice,
                speed = _monster.value?.speed,
                challengeRating = _monster.value?.challengeRating
            )

            repository.insertMonster(monsterToSave)
        }
    }

    fun deleteMonster(monsterSlug: String) {
        viewModelScope.launch {
            repository.deleteMonsterBySlug(monsterSlug)
        }
    }
}

class MonsterDetailViewModelFactory(private val repository: EntityRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MonsterDetailViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MonsterDetailViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}