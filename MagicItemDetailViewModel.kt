package com.jayas.dm_assistant.ui.magicItems

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jayas.dm_assistant.data.model.MagicItem
import com.jayas.dm_assistant.data.repository.EntityRepository
import kotlinx.coroutines.launch
import java.util.Locale

// This is the correct ViewModel for your DETAIL screen.
class MagicItemDetailViewModel(private val repository: EntityRepository) : ViewModel() {

    private val _magicItem = MutableLiveData<MagicItem?>()
    val magicItem: LiveData<MagicItem?> = _magicItem

    fun loadMagicItem(slug: String) {
        viewModelScope.launch {
            _magicItem.value = repository.getMagicItemBySlug(slug)
        }
    }

    private fun generateSlug(from: String): String {
        return from.lowercase(Locale.getDefault()).replace(" ", "-").replace(Regex("[^a-z0-9-]"), "")
    }

    fun saveMagicItem(slug: String?, name: String, type: String, rarity: String, desc: String, attunement: String) {
        viewModelScope.launch {
            val slugToSave = slug ?: generateSlug(name)
            val itemToSave = MagicItem(
                slug = slugToSave,
                name = name,
                type = type,
                rarity = rarity,
                desc = desc,
                requiresAttunement = attunement,
                isCustom = true
            )
            repository.insertMagicItem(itemToSave)
        }
    }

    fun deleteMagicItem(slug: String) {
        viewModelScope.launch {
            repository.deleteMagicItemBySlug(slug)
        }
    }
}