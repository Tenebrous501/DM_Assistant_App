package com.jayas.dm_assistant.ui.armor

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
import com.jayas.dm_assistant.databinding.FragmentArmorDetailBinding

class ArmorDetailFragment : Fragment() {
    private var _binding: FragmentArmorDetailBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: ArmorDetailViewModel

    private val args: ArmorDetailFragmentArgs by navArgs()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentArmorDetailBinding.inflate(inflater, container, false)
        val database = AppDatabase.getDatabase(requireContext())
        val repository = EntityRepository(database.monsterDao(), database.spellDao(), database.npcDao(), database.magicItemDao(), database.armorDao(), database.weaponDao(), database.noteDao(),  database.savedMapDao(), Open5eApiClient.service)
        val viewModelFactory = ArmorDetailViewModelFactory(repository)
        viewModel = ViewModelProvider(this, viewModelFactory).get(ArmorDetailViewModel::class.java)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val armorSlug = args.armorSlug
        if (armorSlug != null) {
            viewModel.loadArmor(armorSlug)
        }

        viewModel.armor.observe(viewLifecycleOwner) { armor ->
            armor?.let {
                binding.editTextArmorName.setText(it.name)
                binding.editTextArmorType.setText(it.type)
                binding.editTextArmorAc.setText(it.acString)
                binding.editTextArmorStrength.setText(it.strengthRequirement)
                binding.editTextArmorDesc.setText(it.desc)
            }
        }

        binding.buttonSaveArmor.setOnClickListener {
            saveArmor(armorSlug)
        }

        if (armorSlug != null) {
            binding.buttonDeleteArmor.visibility = View.VISIBLE
            binding.buttonDeleteArmor.setOnClickListener {
                showDeleteConfirmationDialog(armorSlug)
            }
        }
    }

    private fun saveArmor(slug: String?) {
        val name = binding.editTextArmorName.text.toString()
        val type = binding.editTextArmorType.text.toString()
        val ac = binding.editTextArmorAc.text.toString()
        val strength = binding.editTextArmorStrength.text.toString()
        val desc = binding.editTextArmorDesc.text.toString()

        if (name.isBlank()) {
            Toast.makeText(context, "Name is required.", Toast.LENGTH_SHORT).show()
            return
        }

        viewModel.saveArmor(slug, name, type, ac, strength, desc)
        findNavController().navigateUp()
    }

    private fun showDeleteConfirmationDialog(slug: String) {
        AlertDialog.Builder(requireContext())
            .setTitle("Delete Armor")
            .setMessage("Are you sure you want to delete this armor permanently?")
            .setPositiveButton("Delete") { _, _ ->
                viewModel.deleteArmor(slug)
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