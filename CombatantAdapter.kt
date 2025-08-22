package com.jayas.dm_assistant.ui.combat

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.jayas.dm_assistant.databinding.ListItemCombatantBinding

class CombatantAdapter(
    // ADDED: A new click listener for the initiative number
    private val onInitiativeClick: (Combatant) -> Unit,
    private val onDamageClick: (Combatant) -> Unit,
    private val onHealClick: (Combatant) -> Unit,
    private val onRemoveClick: (Combatant) -> Unit
) : ListAdapter<Combatant, CombatantAdapter.CombatantViewHolder>(CombatantDiffCallback()) {

    private var currentTurnIndex = 0

    fun setCurrentTurnIndex(index: Int) {
        currentTurnIndex = index
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CombatantViewHolder {
        val binding = ListItemCombatantBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CombatantViewHolder(binding, onInitiativeClick, onDamageClick, onHealClick, onRemoveClick)
    }

    override fun onBindViewHolder(holder: CombatantViewHolder, position: Int) {
        val combatant = getItem(position)
        holder.bind(combatant, position == currentTurnIndex)
    }

    class CombatantViewHolder(
        private val binding: ListItemCombatantBinding,
        // ADDED: Pass the new listener
        private val onInitiativeClick: (Combatant) -> Unit,
        private val onDamageClick: (Combatant) -> Unit,
        private val onHealClick: (Combatant) -> Unit,
        private val onRemoveClick: (Combatant) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(combatant: Combatant, isCurrentTurn: Boolean) {
            binding.initiativeTextView.text = combatant.initiative.toString()
            binding.nameTextView.text = combatant.name
            binding.hpTextView.text = "HP: ${combatant.hp}"
            binding.ailmentsTextView.text = combatant.ailments.joinToString(", ")

            // ADDED: Set the click listener for the initiative TextView
            binding.initiativeTextView.setOnClickListener { onInitiativeClick(combatant) }

            binding.damageButton.setOnClickListener { onDamageClick(combatant) }
            binding.healButton.setOnClickListener { onHealClick(combatant) }
            binding.removeButton.setOnClickListener { onRemoveClick(combatant) }

            if (isCurrentTurn) {
                binding.root.setBackgroundColor(Color.LTGRAY)
            } else {
                binding.root.setBackgroundColor(Color.TRANSPARENT)
            }
        }
    }
}

class CombatantDiffCallback : DiffUtil.ItemCallback<Combatant>() {
    override fun areItemsTheSame(oldItem: Combatant, newItem: Combatant): Boolean {
        return oldItem.id == newItem.id
    }

    override fun areContentsTheSame(oldItem: Combatant, newItem: Combatant): Boolean {
        return oldItem == newItem
    }
}