package com.jayas.dm_assistant.ui.spells

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.jayas.dm_assistant.data.local.AppDatabase
import com.jayas.dm_assistant.data.remote.Open5eApiClient
import com.jayas.dm_assistant.data.repository.EntityRepository
import com.jayas.dm_assistant.databinding.FragmentSpellDetailBinding

class SpellDetailFragment : Fragment() {
    private var _binding: FragmentSpellDetailBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: SpellDetailViewModel

    // Corrected: The argument from your nav_graph should be named 'spellSlug'
    private val args: SpellDetailFragmentArgs by navArgs()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSpellDetailBinding.inflate(inflater, container, false)

        val database = AppDatabase.getDatabase(requireContext())
        val repository = EntityRepository(
            database.monsterDao(), database.spellDao(), database.npcDao(),
            database.magicItemDao(), database.armorDao(), database.weaponDao(),
            database.noteDao(),  database.savedMapDao(), Open5eApiClient.service
        )
        val viewModelFactory = SpellDetailViewModelFactory(repository)
        viewModel = ViewModelProvider(this, viewModelFactory).get(SpellDetailViewModel::class.java)

        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Corrected: Use the 'spellSlug' from the navigation arguments
        val spellSlug = args.spellSlug
        if (spellSlug != null) {
            viewModel.loadSpell(spellSlug)
        }

        viewModel.spell.observe(viewLifecycleOwner) { spell ->
            spell?.let {
                binding.editTextSpellName.setText(it.name)
                binding.editTextSpellLevel.setText(it.level.toString())
                binding.editTextSpellSchool.setText(it.school)
                binding.editTextSpellDesc.setText(it.desc)
            }
        }

        binding.buttonSaveSpell.setOnClickListener {
            // Corrected: Pass the 'spellSlug' to the save function
            saveSpell(spellSlug)
        }

        if (spellSlug != null) {
            binding.buttonDeleteSpell.visibility = View.VISIBLE
            binding.buttonDeleteSpell.setOnClickListener {
                AlertDialog.Builder(requireContext())
                    .setTitle("Delete Spell")
                    .setMessage("Are you sure you want to delete this spell permanently?")
                    .setPositiveButton("Delete") { _, _ ->
                        viewModel.deleteSpell(spellSlug)
                        findNavController().navigateUp()
                    }
                    .setNegativeButton("Cancel", null)
                    .show()
            }
        }
    }

    private fun saveSpell(spellSlug: String?) {
        val name = binding.editTextSpellName.text.toString()
        val level = binding.editTextSpellLevel.text.toString().toIntOrNull() ?: 0
        val school = binding.editTextSpellSchool.text.toString()
        val desc = binding.editTextSpellDesc.text.toString()

        // Corrected: Removed the check for level.isBlank()
        if (name.isBlank() || school.isBlank() || desc.isBlank()) {
            Toast.makeText(context, "Name, School, and Description are required.", Toast.LENGTH_SHORT).show()
            return
        }

        viewModel.saveSpell(spellSlug, name, level, school, desc)
        findNavController().navigateUp()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}