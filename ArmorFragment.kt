package com.jayas.dm_assistant.ui.armor

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.jayas.dm_assistant.data.local.AppDatabase
import com.jayas.dm_assistant.data.remote.Open5eApiClient
import com.jayas.dm_assistant.data.repository.EntityRepository
import com.jayas.dm_assistant.databinding.FragmentEntityListBinding

class ArmorFragment : Fragment() {

    private lateinit var viewModel: ArmorViewModel
    private var _binding: FragmentEntityListBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEntityListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val database = AppDatabase.getDatabase(requireContext())
        val repository = EntityRepository(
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
        val viewModelFactory = ArmorViewModelFactory(repository)
        viewModel = ViewModelProvider(this, viewModelFactory).get(ArmorViewModel::class.java)

        val adapter = ArmorAdapter { armor ->
            // Use the modern, safe navigation action
            val action = ArmorFragmentDirections.actionArmorFragmentToArmorDetailFragment(armor.slug)
            findNavController().navigate(action)
        }
        binding.recyclerView.layoutManager = LinearLayoutManager(context)
        binding.recyclerView.adapter = adapter

        viewModel.armors.observe(viewLifecycleOwner) { armors ->
            (binding.recyclerView.adapter as ArmorAdapter).submitList(armors)
        }

        // FIX: Use the new ID 'add_button' and navigate to the detail screen for a new item
        binding.addButton.setOnClickListener {
            val action = ArmorFragmentDirections.actionArmorFragmentToArmorDetailFragment(null)
            findNavController().navigate(action)
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.loadArmor()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}