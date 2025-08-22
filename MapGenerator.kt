package com.jayas.dm_assistant.ui.map

import com.jayas.dm_assistant.data.repository.EntityRepository
import kotlin.random.Random
import kotlin.math.sqrt

class MapGenerator(private val repository: EntityRepository) {

    suspend fun generateMap(width: Int, height: Int, partyLevel: Int, monsterCount: Int, itemCount: Int, environment: String): Array<Array<MapTile>> {
        // Start with a grid of all walls
        val grid = Array(width) { Array(height) { MapTile(TileType.WALL) } }
        val rooms = mutableListOf<Room>()

        // Try to generate rooms
        val numRoomTries = (width * height) / 50
        for (i in 0 until numRoomTries) {
            val roomWidth = Random.nextInt(4, 8)
            val roomHeight = Random.nextInt(4, 8)
            val x = Random.nextInt(1, width - roomWidth - 1)
            val y = Random.nextInt(1, height - roomHeight - 1)
            val newRoom = Room(x, y, roomWidth, roomHeight)
            if (rooms.none { it.intersects(newRoom) }) {
                rooms.add(newRoom)
            }
        }
        rooms.forEach { createRoom(grid, it) }

        // --- FIX: Check if rooms were created before proceeding ---
        if (rooms.isEmpty()) {
            // If no rooms were generated, return an empty map of floors so the user doesn't see a blank screen
            for (x in grid.indices) {
                for (y in grid[x].indices) {
                    grid[x][y] = MapTile(TileType.FLOOR)
                }
            }
            return grid
        }

        // (The rest of the logic to connect rooms and place entities remains the same)
        val connectedRooms = mutableSetOf<Room>()
        var currentRoom = rooms.random()
        connectedRooms.add(currentRoom)
        while(connectedRooms.size < rooms.size) {
            var nearestRoom: Room? = null
            var minDistance = Double.MAX_VALUE
            for (room in rooms) {
                if (room !in connectedRooms) {
                    val dist = currentRoom.distanceTo(room)
                    if (dist < minDistance) {
                        minDistance = dist
                        nearestRoom = room
                    }
                }
            }
            nearestRoom?.let {
                connectRooms(grid, currentRoom, it)
                connectedRooms.add(it)
                currentRoom = it
            }
        }

        placeEntities(grid, rooms, partyLevel, monsterCount, itemCount, environment)
        return grid
    }

    private suspend fun placeEntities(grid: Array<Array<MapTile>>, rooms: List<Room>, partyLevel: Int, monsterCount: Int, itemCount: Int, environment: String) {
        if (rooms.isEmpty()) return

        val playerRoom = rooms.first()
        grid[playerRoom.center().first][playerRoom.center().second].entity = MapEntity.Player

        val spawnableRooms = rooms.drop(1).shuffled().toMutableList()

        val allMonsters = repository.getMonsters(false)

        // --- UPDATED MONSTER FILTERING LOGIC ---
        var appropriateMonsters = allMonsters.filter { monster ->
            val cr = parseCr(monster.challengeRating)
            // First, check if the monster's environments list contains the selected environment
            val isInEnvironment = monster.environments.any { it.equals(environment, ignoreCase = true) }
            // Then, check if the CR is appropriate
            cr > 0 && cr <= partyLevel && isInEnvironment
        }.shuffled()

        // If no monsters match the environment, fall back to just CR-appropriate monsters
        if (appropriateMonsters.isEmpty()) {
            appropriateMonsters = allMonsters.filter { monster ->
                val cr = parseCr(monster.challengeRating)
                cr > 0 && cr <= partyLevel
            }.shuffled()
        }
        // --- END OF UPDATED LOGIC ---

        repeat(monsterCount) {
            if (spawnableRooms.isEmpty() || appropriateMonsters.isEmpty()) return@repeat

            val room = spawnableRooms.removeFirst()
            val baseMonster = appropriateMonsters.random()
            val baseCr = parseCr(baseMonster.challengeRating)

            val numMonstersInGroup = if (baseCr > 0) (partyLevel / baseCr).toInt().coerceIn(1, 8) else 1
            val monsterGroup = List(numMonstersInGroup) { baseMonster }
            grid[room.center().first][room.center().second].entity = MapEntity.MonsterEntity(monsterGroup)
        }

        val allItems = repository.getMagicItems(false)
        val appropriateRarity = when {
            partyLevel <= 4 -> "Common"
            partyLevel <= 10 -> "Uncommon"
            partyLevel <= 16 -> "Rare"
            else -> "Very Rare"
        }
        val appropriateItems = allItems.filter { it.rarity?.contains(appropriateRarity, ignoreCase = true) == true }.shuffled()

        repeat(itemCount) {
            if (spawnableRooms.isNotEmpty() && appropriateItems.isNotEmpty()) {
                val room = spawnableRooms.removeFirst()
                val item = appropriateItems.random()
                grid[room.center().first][room.center().second].entity = MapEntity.ItemEntity(item)
            }
        }
    }

    private fun parseCr(cr: String?): Double {
        return when (cr) {
            null -> 0.0
            "1/8" -> 0.125
            "1/4" -> 0.25
            "1/2" -> 0.5
            else -> cr.toDoubleOrNull() ?: 0.0
        }
    }

    // (createRoom, connectRooms, and Room class are unchanged)
    private fun createRoom(grid: Array<Array<MapTile>>, room: Room) {
        for (x in room.x1 until room.x2) {
            for (y in room.y1 until room.y2) {
                grid[x][y] = MapTile(TileType.FLOOR)
            }
        }
    }

    private fun connectRooms(grid: Array<Array<MapTile>>, roomA: Room, roomB: Room) {
        val centerA = roomA.center()
        val centerB = roomB.center()
        if (Random.nextBoolean()) {
            createHorizontalCorridor(grid, centerA.first, centerB.first, centerA.second)
            createVerticalCorridor(grid, centerA.second, centerB.second, centerB.first)
        } else {
            createVerticalCorridor(grid, centerA.second, centerB.second, centerA.first)
            createHorizontalCorridor(grid, centerA.first, centerB.first, centerB.second)
        }
    }

    private fun createHorizontalCorridor(grid: Array<Array<MapTile>>, x1: Int, x2: Int, y: Int) {
        for (x in minOf(x1, x2)..maxOf(x1, x2)) {
            if(x < grid.size && y < grid[0].size) grid[x][y] = MapTile(TileType.FLOOR)
        }
    }

    private fun createVerticalCorridor(grid: Array<Array<MapTile>>, y1: Int, y2: Int, x: Int) {
        for (y in minOf(y1, y2)..maxOf(y1, y2)) {
            if(x < grid.size && y < grid[0].size) grid[x][y] = MapTile(TileType.FLOOR)
        }
    }

    data class Room(val x1: Int, val y1: Int, val width: Int, val height: Int) {
        val x2 = x1 + width
        val y2 = y1 + height
        fun center(): Pair<Int, Int> = Pair((x1 + x2) / 2, (y1 + y2) / 2)
        fun intersects(other: Room): Boolean = (x1 <= other.x2 && x2 >= other.x1 && y1 <= other.y2 && y2 >= other.y1)
        fun distanceTo(other: Room): Double {
            val dx = center().first - other.center().first
            val dy = center().second - other.center().second
            return sqrt((dx * dx + dy * dy).toDouble())
        }
    }
}