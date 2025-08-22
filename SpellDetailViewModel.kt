package com.jayas.dm_assistant.ui.spells

import androidx.lifecycle.*
import com.jayas.dm_assistant.data.model.Spell
import com.jayas.dm_assistant.data.repository.EntityRepository
import kotlinx.coroutines.launch
import java.util.Locale

class SpellDetailViewModel(private val repository: EntityRepository) : ViewModel() {

    private val _spell = MutableLiveData<Spell?>()
    val spell: LiveData<Spell?> = _spell

    fun loadSpell(spellSlug: String) {
        viewModelScope.launch {
            _spell.value = repository.getSpellBySlug(spellSlug)
        }
    }

    // A helper function to create a URL-friendly slug from a name
    private fun generateSlug(from: String): String {
        return from.lowercase(Locale.getDefault()).replace(" ", "-").replace(Regex("[^a-z0-9-]"), "")
    }

    fun saveSpell(
        spellSlug: String?,
        name: String,
        level: Int,
        school: String,
        desc: String
    ) {
        viewModelScope.launch {
            val slugToSave = spellSlug ?: generateSlug(name)

            val spellToSave = Spell(
                slug = slugToSave,
                name = name,
                level = level,
                school = school,
                desc = desc,
                isCustom = true,
                // Set other API-specific fields to null
                higherLevel = null, range = null, components = null, material = null,
                ritual = null, duration = null, concentration = null, castingTime = null,
                dndClass = null, archetype = null, circles = null
            )

            repository.insertSpell(spellToSave) // Room's insert will handle update on conflict
        }
    }

    fun deleteSpell(spellSlug: String) {
        viewModelScope.launch {
            repository.deleteSpellBySlug(spellSlug)
        }
    }
}

// The ViewModelFactory doesn't need any changes
class SpellDetailViewModelFactory(private val repository: EntityRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SpellDetailViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return SpellDetailViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}