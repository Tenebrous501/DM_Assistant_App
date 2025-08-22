package com.jayas.dm_assistant.ui.map

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.jayas.dm_assistant.data.local.AppDatabase
import com.jayas.dm_assistant.data.remote.Open5eApiClient
import com.jayas.dm_assistant.data.repository.EntityRepository
import com.jayas.dm_assistant.databinding.FragmentMapGeneratorBinding
import com.jayas.dm_assistant.ui.SharedViewModel

class MapGeneratorFragment : Fragment(), OnTileTappedListener {

    private val args: MapGeneratorFragmentArgs by navArgs()
    private var _binding: FragmentMapGeneratorBinding? = null
    private val binding get() = _binding!!
    private val sharedViewModel: SharedViewModel by activityViewModels()

    // Correct ViewModel initialization using the property delegate
    private val viewModel: MapGeneratorViewModel by viewModels {
        MapGeneratorViewModelFactory(
            EntityRepository(
                AppDatabase.getDatabase(requireContext()).monsterDao(),
                AppDatabase.getDatabase(requireContext()).spellDao(),
                AppDatabase.getDatabase(requireContext()).npcDao(),
                AppDatabase.getDatabase(requireContext()).magicItemDao(),
                AppDatabase.getDatabase(requireContext()).armorDao(),
                AppDatabase.getDatabase(requireContext()).weaponDao(),
                AppDatabase.getDatabase(requireContext()).noteDao(),
                AppDatabase.getDatabase(requireContext()).savedMapDao(),
                Open5eApiClient.service
            )
        )
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMapGeneratorBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.mapView.setOnTileTappedListener(this)
        setupEnvironmentSpinner()

        // Observe the map LiveData from the ViewModel
        viewModel.map.observe(viewLifecycleOwner) { newMap ->
            binding.mapView.setMap(newMap)
        }

        val savedMapId = args.savedMapId
        if (savedMapId != -1) {
            viewModel.loadMapById(savedMapId)
        } else {
            if (viewModel.map.value?.isEmpty() == true) {
                generateNewMap()
            }
        }

        binding.buttonGenerate.setOnClickListener { generateNewMap() }
        binding.buttonSave.setOnClickListener { showSaveMapDialog() }
        binding.buttonLoad.setOnClickListener {
            findNavController().navigate(MapGeneratorFragmentDirections.actionMapGeneratorFragmentToSavedMapsFragment())
        }
    }

    private fun setupEnvironmentSpinner() {
        val environments = listOf("Dungeon", "Forest", "Cave", "Swamp", "Mountain", "Desert", "Urban", "Underdark")
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, environments)
        binding.spinnerEnvironment.adapter = adapter
    }

    private fun handleTileTapped(tile: MapTile) {
        tile.entity?.let { entity ->
            if (entity !is MapEntity.Player) {
                val (title, message) = when (entity) {
                    is MapEntity.MonsterEntity -> {
                        val firstMonster = entity.monsters.first()
                        "Encounter: ${entity.monsters.size} x ${firstMonster.name}" to "AC: ${firstMonster.armorClass}, HP: ${firstMonster.hitPoints}, CR: ${firstMonster.challengeRating}"
                    }
                    is MapEntity.ItemEntity -> "Item: ${entity.item.name}" to "Rarity: ${entity.item.rarity}\n\n${entity.item.desc}"
                    else -> "" to ""
                }

                val builder = AlertDialog.Builder(requireContext())
                    .setTitle(title)
                    .setMessage(message)
                    .setPositiveButton("OK", null)

                if (entity is MapEntity.MonsterEntity) {
                    builder.setNeutralButton("Add to Combat") { _, _ ->
                        sharedViewModel.onAddMonstersToCombatClicked(entity.monsters)
                        Toast.makeText(context, "${entity.monsters.size} monster(s) sent to Combat Tracker!", Toast.LENGTH_SHORT).show()
                    }
                }
                builder.show()
            }
        }
    }

    private fun showSaveMapDialog() {
        val input = EditText(requireContext()).apply { hint = "Map Name" }
        AlertDialog.Builder(requireContext())
            .setTitle("Save Map")
            .setView(input)
            .setPositiveButton("Save") { _, _ ->
                val name = input.text.toString()
                if (name.isNotBlank()) {
                    viewModel.saveCurrentMap(name)
                    Toast.makeText(context, "Map saved!", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "Name cannot be empty.", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun generateNewMap() {
        val widthStr = binding.editTextWidth.text.toString()
        val heightStr = binding.editTextHeight.text.toString()
        val partyLevelStr = binding.editTextPartyLevel.text.toString()
        val monstersStr = binding.editTextMonsters.text.toString()
        val itemsStr = binding.editTextItems.text.toString()
        val environment = binding.spinnerEnvironment.selectedItem.toString()

        if (widthStr.isNotEmpty() && heightStr.isNotEmpty() && monstersStr.isNotEmpty() && itemsStr.isNotEmpty() && partyLevelStr.isNotEmpty()) {
            val width = widthStr.toInt()
            val height = heightStr.toInt()
            val partyLevel = partyLevelStr.toInt()
            val monsterCount = monstersStr.toInt()
            val itemCount = itemsStr.toInt()

            if (width > 0 && height > 0 && monsterCount >= 0 && itemCount >= 0 && partyLevel > 0) {
                viewModel.generateMap(width, height, partyLevel, monsterCount, itemCount, environment)
            } else {
                Toast.makeText(context, "Values must be positive.", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(context, "Please fill out all fields.", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    // You will need to override onTileTapped in the class, as defined by the interface.
    override fun onTileTapped(tile: MapTile) {
        handleTileTapped(tile)
    }
}