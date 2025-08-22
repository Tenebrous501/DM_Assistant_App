package com.jayas.dm_assistant.ui.combat

import java.util.UUID

data class Combatant(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val hp: Int,
    val initiative: Int,
    val ailments: List<String> = emptyList()
)