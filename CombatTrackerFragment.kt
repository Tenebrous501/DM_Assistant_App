package com.jayas.dm_assistant.ui.combat

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.jayas.dm_assistant.R
import com.jayas.dm_assistant.data.model.Monster
import com.jayas.dm_assistant.databinding.FragmentCombatTrackerBinding
import com.jayas.dm_assistant.ui.SharedViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class CombatTrackerFragment : Fragment() {

    private var _binding: FragmentCombatTrackerBinding? = null
    private val binding get() = _binding!!

    private val viewModel: CombatTrackerViewModel by viewModels()
    private val sharedViewModel: SharedViewModel by activityViewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentCombatTrackerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // UPDATED: Pass the new onInitiativeClick lambda to the adapter

        val roundResetButton: Button = view.findViewById(R.id.button_round_reset)

        roundResetButton.setOnClickListener {
            resetCombatRound()
        }
        val adapter = CombatantAdapter(
            onInitiativeClick = { combatant -> showEditInitiativeDialog(combatant) },
            onDamageClick = { combatant -> showDamageHealDialog(combatant, isDamage = true) },
            onHealClick = { combatant -> showDamageHealDialog(combatant, isDamage = false) },
            onRemoveClick = { combatant -> viewModel.removeCombatant(combatant.id) }
        )

        binding.combatantsRecyclerView.layoutManager = LinearLayoutManager(context)
        binding.combatantsRecyclerView.adapter = adapter

        // Setup observers
        viewModel.combatants.observe(viewLifecycleOwner) { combatants -> adapter.submitList(combatants) }
        viewModel.roundNumber.observe(viewLifecycleOwner) { round -> binding.roundCounterLabel.text = "Round: $round" }
        viewModel.currentTurnIndex.observe(viewLifecycleOwner) { index -> adapter.setCurrentTurnIndex(index) }

        // Setup button click listeners
        binding.addCombatantButton.setOnClickListener { showAddCombatantDialog() }
        binding.addMonsterButton.setOnClickListener {
            MonsterSelectionDialogFragment().show(childFragmentManager, "MonsterSelectionDialog")
        }
        binding.nextTurnButton.setOnClickListener { viewModel.nextTurn() }

        collectMapEvents()

    }

    // ADDED: This new function shows a dialog to edit the initiative
    private fun showEditInitiativeDialog(combatant: Combatant) {
        val dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_number_input, null)
        val numberInput = dialogView.findViewById<EditText>(R.id.number_input_editText)
        numberInput.hint = "New Initiative"
        // Pre-fill the input with the current initiative
        numberInput.setText(combatant.initiative.toString())

        AlertDialog.Builder(requireContext())
            .setTitle("Edit Initiative for ${combatant.name}")
            .setView(dialogView)
            .setPositiveButton("Save") { _, _ ->
                val newInitiative = numberInput.text.toString().toIntOrNull()
                if (newInitiative != null) {
                    viewModel.editInitiative(combatant.id, newInitiative)
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    // ... (The rest of your CombatTrackerFragment code remains the same)

    private fun collectMapEvents() {
        viewLifecycleOwner.lifecycleScope.launch {
            sharedViewModel.addMonstersToCombatEvent.collectLatest { monsters ->
                showInitiativeDialogForGroup(monsters)
            }
        }
    }
    private fun resetCombatRound() {
        viewModel.resetCombat()
        Toast.makeText(context, "Combat round has been reset!", Toast.LENGTH_SHORT).show()
    }

    private fun showInitiativeDialogForGroup(monsters: List<Monster>) {
        val dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_number_input, null)
        val numberInput = dialogView.findViewById<EditText>(R.id.number_input_editText)
        numberInput.hint = "Initiative Roll for the group"
        val monsterName = monsters.first().name

        AlertDialog.Builder(requireContext())
            .setTitle("Set Initiative for ${monsters.size} x $monsterName")
            .setView(dialogView)
            .setPositiveButton("Add to Combat") { _, _ ->
                val initiative = numberInput.text.toString().toIntOrNull()
                if (initiative != null) {
                    monsters.forEach { monster ->
                        viewModel.addCombatant(monster.name ?: "Unknown", monster.hitPoints ?: 1, initiative)
                    }
                    Toast.makeText(context, "${monsters.size} monster(s) added!", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "Please enter a valid initiative.", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showAddCombatantDialog() {
        val dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_add_combatant, null)
        val nameEditText = dialogView.findViewById<EditText>(R.id.name_editText)
        val hpEditText = dialogView.findViewById<EditText>(R.id.hp_editText)
        val initiativeEditText = dialogView.findViewById<EditText>(R.id.initiative_editText)

        AlertDialog.Builder(requireContext())
            .setTitle("Add Custom Combatant")
            .setView(dialogView)
            .setPositiveButton("Add") { _, _ ->
                val name = nameEditText.text.toString()
                val hp = hpEditText.text.toString().toIntOrNull()
                val initiative = initiativeEditText.text.toString().toIntOrNull()

                if (name.isNotBlank() && hp != null && initiative != null) {
                    viewModel.addCombatant(name, hp, initiative)
                } else {
                    Toast.makeText(context, "Please fill out all fields correctly.", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showDamageHealDialog(combatant: Combatant, isDamage: Boolean) {
        val dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_number_input, null)
        val numberInput = dialogView.findViewById<EditText>(R.id.number_input_editText)
        val title = if (isDamage) "Deal Damage" else "Heal"

        AlertDialog.Builder(requireContext())
            .setTitle("$title to ${combatant.name}")
            .setView(dialogView)
            .setPositiveButton(title) { _, _ ->
                val amount = numberInput.text.toString().toIntOrNull()
                if (amount != null) {
                    if (isDamage) {
                        viewModel.damageCombatant(combatant.id, amount)
                    } else {
                        viewModel.healCombatant(combatant.id, amount)
                    }
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}