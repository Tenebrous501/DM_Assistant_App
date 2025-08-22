package com.jayas.dm_assistant.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.jayas.dm_assistant.data.model.Armor

@Dao
interface ArmorDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(armor: Armor) // ADDED this function

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(armors: List<Armor>)

    @Query("SELECT * FROM armors")
    suspend fun getAll(): List<Armor>

    @Query("SELECT * FROM armors WHERE slug = :slug")
    suspend fun getBySlug(slug: String): Armor? // RENAMED this function

    @Query("DELETE FROM armors WHERE slug = :slug")
    suspend fun deleteBySlug(slug: String) // ADDED this function
}