package com.jayas.dm_assistant.ui.map

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager // IMPORTANT: Import this
import com.jayas.dm_assistant.data.local.AppDatabase
import com.jayas.dm_assistant.data.remote.Open5eApiClient
import com.jayas.dm_assistant.data.repository.EntityRepository
import com.jayas.dm_assistant.databinding.FragmentSavedMapsBinding

class SavedMapsFragment : Fragment() {
    private var _binding: FragmentSavedMapsBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: SavedMapsViewModel

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSavedMapsBinding.inflate(inflater, container, false)
        val database = AppDatabase.getDatabase(requireContext())
        val repository = EntityRepository(database.monsterDao(), database.spellDao(), database.npcDao(), database.magicItemDao(), database.armorDao(), database.weaponDao(), database.noteDao(), database.savedMapDao(), Open5eApiClient.service)
        val viewModelFactory = SavedMapsViewModelFactory(repository)
        viewModel = ViewModelProvider(this, viewModelFactory).get(SavedMapsViewModel::class.java)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val adapter = SavedMapsAdapter { savedMap ->
            val action = SavedMapsFragmentDirections.actionSavedMapsFragmentToMapGeneratorFragment(savedMap.id)
            findNavController().navigate(action)
        }

        // FIX: Add the LayoutManager to the RecyclerView
        binding.savedMapsRecyclerView.layoutManager = LinearLayoutManager(context)
        binding.savedMapsRecyclerView.adapter = adapter

        viewModel.savedMaps.observe(viewLifecycleOwner) { maps ->
            adapter.submitList(maps)
        }
        viewModel.loadSavedMaps()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}