package com.jayas.dm_assistant.ui.npcs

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
import com.jayas.dm_assistant.data.model.NPC
import com.jayas.dm_assistant.data.remote.Open5eApiClient
import com.jayas.dm_assistant.data.repository.EntityRepository
import com.jayas.dm_assistant.databinding.FragmentNpcDetailBinding

class NpcDetailFragment : Fragment() {

    private var _binding: FragmentNpcDetailBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: NpcDetailViewModel
    private val args: NpcDetailFragmentArgs by navArgs()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentNpcDetailBinding.inflate(inflater, container, false)
        val database = AppDatabase.getDatabase(requireContext())
        val repository = EntityRepository(database.monsterDao(), database.spellDao(), database.npcDao(), database.magicItemDao(), database.armorDao(), database.weaponDao(), database.noteDao(), database.savedMapDao(), Open5eApiClient.service)
        val viewModelFactory = NpcDetailViewModelFactory(repository)
        viewModel = ViewModelProvider(this, viewModelFactory).get(NpcDetailViewModel::class.java)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val npcId = args.npcId
        // If we are editing an existing NPC, load it.
        if (npcId != -1) {
            viewModel.loadNpc(npcId)
        }

        viewModel.npc.observe(viewLifecycleOwner) { npc ->
            npc?.let {
                binding.editTextNpcName.setText(it.name)
                binding.editTextNpcRace.setText(it.race)
                binding.editTextNpcClass.setText(it.npc_class)
                binding.editTextNpcLocation.setText(it.location)

                // Add these lines to populate the new fields
                binding.editTextNpcAlignment.setText(it.alignment)
                binding.editTextNpcStatus.setText(it.status)
                binding.editTextNpcQuirks.setText(it.quirks)

                binding.editTextNpcDescription.setText(it.description)
                binding.editTextNpcNotes.setText(it.notes)
                binding.buttonDeleteNpc.visibility = View.VISIBLE
            }
        }

        binding.buttonSaveNpc.setOnClickListener {
            saveNpc(npcId)
        }

        binding.buttonDeleteNpc.setOnClickListener {
            viewModel.npc.value?.let { npcToDelete ->
                showDeleteConfirmationDialog(npcToDelete)
            }
        }
    }

    private fun saveNpc(npcId: Int) {
        val name = binding.editTextNpcName.text.toString()
        if (name.isBlank()) {
            Toast.makeText(context, "Name is required.", Toast.LENGTH_SHORT).show()
            return
        }

        val npc = NPC(
            id = if (npcId == -1) 0 else npcId,
            name = name,
            race = binding.editTextNpcRace.text.toString(),
            npc_class = binding.editTextNpcClass.text.toString(),
            location = binding.editTextNpcLocation.text.toString(),
            description = binding.editTextNpcDescription.text.toString(),
            notes = binding.editTextNpcNotes.text.toString(),

            // Add these lines to save the new fields from the EditTexts
            alignment = binding.editTextNpcAlignment.text.toString(),
            status = binding.editTextNpcStatus.text.toString(),
            quirks = binding.editTextNpcQuirks.text.toString()
        )
        viewModel.saveNpc(npc)
        findNavController().navigateUp()
    }

    private fun showDeleteConfirmationDialog(npc: NPC) {
        AlertDialog.Builder(requireContext())
            .setTitle("Delete NPC")
            .setMessage("Are you sure you want to delete ${npc.name} permanently?")
            .setPositiveButton("Delete") { _, _ ->
                viewModel.deleteNpc(npc)
                findNavController().navigateUp()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}