package com.jayas.dm_assistant.ui

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import com.jayas.dm_assistant.data.local.AppDatabase
import com.jayas.dm_assistant.data.remote.Open5eApiClient
import com.jayas.dm_assistant.data.repository.EntityRepository
import com.jayas.dm_assistant.databinding.ActivityEntityDetailBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class EntityDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEntityDetailBinding
    private lateinit var repository: EntityRepository

    companion object {
        const val EXTRA_ENTITY_TYPE = "entity_type"
        const val EXTRA_ENTITY_SLUG = "entity_slug" // Corrected: Using SLUG now
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEntityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val database = AppDatabase.getDatabase(this)
        repository = EntityRepository(
            database.monsterDao(),
            database.spellDao(),
            database.npcDao(),
            database.magicItemDao(),
            database.armorDao(),
            database.weaponDao(),
            database.noteDao(),
            database.savedMapDao(),
            Open5eApiClient.service
        )

        // Corrected: Reading the entity slug from the intent
        val entityType = intent.getStringExtra(EXTRA_ENTITY_TYPE)
        val entitySlug = intent.getStringExtra(EXTRA_ENTITY_SLUG)

        if (entityType != null && entitySlug != null) {
            loadEntityDetails(entityType, entitySlug)
        }
    }

    private fun loadEntityDetails(entityType: String, entitySlug: String) {
        // Use a background thread for database/network operations
        CoroutineScope(Dispatchers.IO).launch {
            // This is now much more efficient, fetching only the specific item.
            val details = when (entityType) {
                "monster" -> {
                    // Use the new repository function
                    val monster = repository.getMonsterBySlug(entitySlug)
                    if (monster != null) {
                        // Corrected: Using camelCase properties
                        "Name: ${monster.name}\n\nType: ${monster.type}\nSize: ${monster.size}\nAC: ${monster.armorClass}\nHP: ${monster.hitPoints}"
                    } else {
                        "Monster not found"
                    }
                }
                "spell" -> {
                    val spell = repository.getSpellBySlug(entitySlug)
                    if (spell != null) {
                        // Corrected: Using camelCase properties
                        "Name: ${spell.name}\n\nLevel: ${spell.level}\nSchool: ${spell.school}\nCasting Time: ${spell.castingTime}\n\nDescription:\n${spell.desc}"
                    } else {
                        "Spell not found"
                    }
                }
                "npc" -> {
                    // NPCs use a local numeric ID, so this part is different
                    val npc = repository.getAllNpcs().find { it.id.toString() == entitySlug }
                    if (npc != null) {
                        "Name: ${npc.name}\n\nRace: ${npc.race}\nClass: ${npc.npc_class}\nLocation: ${npc.location}"
                    } else {
                        "NPC not found"
                    }
                }
                "magic_item" -> {
                    // This assumes you have added `getBySlug` to MagicItemDao and the repository
                    val magicItem = repository.getMagicItemBySlug(entitySlug) // You will need to create this function
                    if (magicItem != null) {
                        "Name: ${magicItem.name}\n\nRarity: ${magicItem.rarity}\n\n${magicItem.desc}"
                    } else {
                        "Magic Item not found"
                    }
                }
                "armor" -> {
                    // This assumes you have added `getBySlug` to ArmorDao and the repository
                    val armor = repository.getArmorBySlug(entitySlug) // You will need to create this function
                    if (armor != null) {
                        // Corrected: Using camelCase properties
                        "Name: ${armor.name}\n\nAC: ${armor.acString}\nStrength Req: ${armor.strengthRequirement}\n\n${armor.desc}"
                    } else {
                        "Armor not found"
                    }
                }
                "weapon" -> {
                    // This assumes you have added `getBySlug` to WeaponDao and the repository
                    val weapon = repository.getWeaponBySlug(entitySlug) // You will need to create this function
                    if (weapon != null) {
                        // Corrected: Using camelCase properties
                        "Name: ${weapon.name}\n\nDamage: ${weapon.damageDice} ${weapon.damageType}\nProperties: ${weapon.properties}"
                    } else {
                        "Weapon not found"
                    }
                }
                else -> "Unknown entity type"
            }
            // Switch back to the main thread to update the UI
            withContext(Dispatchers.Main) {
                binding.detailsTextView.text = details
            }
        }
    }
}