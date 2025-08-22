package com.jayas.dm_assistant.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters // Import the new annotation
import com.jayas.dm_assistant.data.model.*
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

// Add the @TypeConverters annotation here and increment the version number
@TypeConverters(Converters::class)
@Database(
    entities = [Monster::class, Spell::class, MagicItem::class, Armor::class, Weapon::class, NPC::class, Note::class, SavedMap::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    // ... (rest of the file is unchanged)

    abstract fun monsterDao(): MonsterDao
    abstract fun spellDao(): SpellDao
    abstract fun npcDao(): NpcDao
    abstract fun magicItemDao(): MagicItemDao
    abstract fun armorDao(): ArmorDao
    abstract fun weaponDao(): WeaponDao
    abstract fun noteDao(): NoteDao
    abstract fun savedMapDao(): SavedMapDao

    companion object {
        // STEP 2: Create the Migration object
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE npcs ADD COLUMN alignment TEXT")
                db.execSQL("ALTER TABLE npcs ADD COLUMN status TEXT")
                db.execSQL("ALTER TABLE npcs ADD COLUMN quirks TEXT")
            }
        }

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "dm_assistant_database"
                )
                    // STEP 3: Add the migration
                    .addMigrations(MIGRATION_1_2)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}