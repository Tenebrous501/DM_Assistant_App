package com.jayas.dm_assistant.ui.map

import com.jayas.dm_assistant.data.model.MagicItem
import com.jayas.dm_assistant.data.model.Monster

sealed class MapEntity {
    object Player : MapEntity()
    // FIX: This now holds a list of monsters to represent a group
    data class MonsterEntity(val monsters: List<Monster>) : MapEntity()
    data class ItemEntity(val item: MagicItem) : MapEntity()
}