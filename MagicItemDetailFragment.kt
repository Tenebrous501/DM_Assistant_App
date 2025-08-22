package com.jayas.dm_assistant.ui.magicItems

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
import com.jayas.dm_assistant.databinding.FragmentMagicItemDetailBinding

class MagicItemDetailFragment : Fragment() {
    private var _binding: FragmentMagicItemDetailBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: MagicItemDetailViewModel

    private val args: MagicItemDetailFragmentArgs by navArgs()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentMagicItemDetailBinding.inflate(inflater, container, false)

        // Initialize repository and ViewModel
        val database = AppDatabase.getDatabase(requireContext())
        val repository = EntityRepository(database.monsterDao(), database.spellDao(), database.npcDao(), database.magicItemDao(), database.armorDao(), database.weaponDao(), database.noteDao(),  database.savedMapDao(), Open5eApiClient.service)
        val viewModelFactory = MagicItemDetailViewModelFactory(repository)
        viewModel = ViewModelProvider(this, viewModelFactory).get(MagicItemDetailViewModel::class.java)

        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val magicItemSlug = args.magicItemSlug
        if (magicItemSlug != null) {
            viewModel.loadMagicItem(magicItemSlug)
        }

        // Observe the LiveData from the ViewModel to populate the UI
        viewModel.magicItem.observe(viewLifecycleOwner) { item ->
            item?.let {
                binding.editTextMagicItemName.setText(it.name)
                binding.editTextMagicItemType.setText(it.type)
                binding.editTextMagicItemRarity.setText(it.rarity)
                binding.editTextMagicItemAttunement.setText(it.requiresAttunement)
                binding.editTextMagicItemDesc.setText(it.desc)
            }
        }

        // Set up the save button
        binding.buttonSaveMagicItem.setOnClickListener {
            saveMagicItem(magicItemSlug)
        }

        // Set up the delete button only if we are editing an existing item
        if (magicItemSlug != null) {
            binding.buttonDeleteMagicItem.visibility = View.VISIBLE
            binding.buttonDeleteMagicItem.setOnClickListener {
                showDeleteConfirmationDialog(magicItemSlug)
            }
        }
    }

    private fun saveMagicItem(slug: String?) {
        val name = binding.editTextMagicItemName.text.toString()
        val type = binding.editTextMagicItemType.text.toString()
        val rarity = binding.editTextMagicItemRarity.text.toString()
        val attunement = binding.editTextMagicItemAttunement.text.toString()
        val desc = binding.editTextMagicItemDesc.text.toString()

        if (name.isBlank()) {
            Toast.makeText(context, "Name is required.", Toast.LENGTH_SHORT).show()
            return
        }

        viewModel.saveMagicItem(slug, name, type, rarity, desc, attunement)
        findNavController().navigateUp() // Go back to the previous screen
    }

    private fun showDeleteConfirmationDialog(slug: String) {
        AlertDialog.Builder(requireContext())
            .setTitle("Delete Magic Item")
            .setMessage("Are you sure you want to delete this item permanently?")
            .setPositiveButton("Delete") { _, _ ->
                viewModel.deleteMagicItem(slug)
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