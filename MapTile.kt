package com.jayas.dm_assistant.ui.map

data class MapTile(
    val type: TileType,
    var entity: MapEntity? = null // This property can hold an entity
)

enum class TileType {
    WALL, FLOOR
}