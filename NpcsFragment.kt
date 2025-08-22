package com.jayas.dm_assistant.ui.npcs

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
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
import android.widget.Toast
class NpcsFragment : Fragment() {

    private lateinit var viewModel: NpcsViewModel
    private var _binding: FragmentEntityListBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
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
        val viewModelFactory = NpcsViewModelFactory(repository)
        viewModel = ViewModelProvider(this, viewModelFactory).get(NpcsViewModel::class.java)

        val adapter = NpcAdapter { npc ->
            // FIX: Uncomment this navigation to edit an existing NPC
            val action = NpcsFragmentDirections.actionNpcsFragmentToNpcDetailFragment(npc.id)
            findNavController().navigate(action)
        }
        binding.recyclerView.layoutManager = LinearLayoutManager(context)
        binding.recyclerView.adapter = adapter

        viewModel.npcs.observe(viewLifecycleOwner) { npcs ->
            adapter.submitList(npcs)
        }
        // FIX: Uncomment this navigation to create a new NPC

        binding.addButton.setOnClickListener {
            // START: Add this line for testing
            Toast.makeText(requireContext(), "Add button clicked!", Toast.LENGTH_SHORT).show()
            // END: Add this line for testing

            val action = NpcsFragmentDirections.actionNpcsFragmentToNpcDetailFragment(-1)
            findNavController().navigate(action)
        }
        binding.searchEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                viewModel.filterNpcs(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    override fun onResume() {
        super.onResume()
        viewModel.loadNpcs()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}