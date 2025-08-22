package com.jayas.dm_assistant.ui.armor

import androidx.lifecycle.*
import com.jayas.dm_assistant.data.model.Armor
import com.jayas.dm_assistant.data.repository.EntityRepository
import kotlinx.coroutines.launch
import java.util.Locale

class ArmorDetailViewModel(private val repository: EntityRepository) : ViewModel() {

    private val _armor = MutableLiveData<Armor?>()
    val armor: LiveData<Armor?> = _armor

    fun loadArmor(slug: String) {
        viewModelScope.launch {
            _armor.value = repository.getArmorBySlug(slug)
        }
    }

    private fun generateSlug(from: String): String {
        return from.lowercase(Locale.getDefault()).replace(" ", "-").replace(Regex("[^a-z0-9-]"), "")
    }

    fun saveArmor(slug: String?, name: String, type: String, ac: String, strength: String, desc: String) {
        viewModelScope.launch {
            val slugToSave = slug ?: generateSlug(name)
            val armorToSave = Armor(
                slug = slugToSave,
                name = name,
                type = type,
                acString = ac,
                strengthRequirement = strength,
                desc = desc,
                isCustom = true
            )
            repository.insertArmor(armorToSave)
        }
    }

    fun deleteArmor(slug: String) {
        viewModelScope.launch {
            repository.deleteArmorBySlug(slug)
        }
    }
}

class ArmorDetailViewModelFactory(private val repository: EntityRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ArmorDetailViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ArmorDetailViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}