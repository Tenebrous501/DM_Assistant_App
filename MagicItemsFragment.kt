package com.jayas.dm_assistant.ui.magicItems

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.children
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.jayas.dm_assistant.data.local.AppDatabase
import com.jayas.dm_assistant.data.remote.Open5eApiClient
import com.jayas.dm_assistant.data.repository.EntityRepository
import com.jayas.dm_assistant.data.util.NetworkState
import com.jayas.dm_assistant.databinding.FragmentEntityListBinding
import com.google.android.material.chip.Chip

class MagicItemsFragment : Fragment() {

    private lateinit var viewModel: MagicItemsViewModel
    private var _binding: FragmentEntityListBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentEntityListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val database = AppDatabase.getDatabase(requireContext())
        val repository = EntityRepository(database.monsterDao(), database.spellDao(), database.npcDao(), database.magicItemDao(), database.armorDao(), database.weaponDao(), database.noteDao(), database.savedMapDao(), Open5eApiClient.service)
        val viewModelFactory = MagicItemsViewModelFactory(repository)
        viewModel = ViewModelProvider(this, viewModelFactory).get(MagicItemsViewModel::class.java)

        val adapter = MagicItemAdapter { magicItem ->
            val action = MagicItemsFragmentDirections.actionMagicItemsFragmentToMagicItemDetailFragment(magicItem.slug)
            findNavController().navigate(action)
        }
        binding.recyclerView.layoutManager = LinearLayoutManager(context)
        binding.recyclerView.adapter = adapter

        // Observe the NetworkState
        viewModel.magicItemState.observe(viewLifecycleOwner) { state ->
            when (state) {
                is NetworkState.Loading -> {
                    binding.progressBar.isVisible = true
                    binding.recyclerView.isVisible = false
                    binding.errorTextView.isVisible = false
                }
                is NetworkState.Success -> {
                    binding.progressBar.isVisible = false
                    binding.recyclerView.isVisible = true
                    binding.errorTextView.isVisible = false
                    adapter.submitList(state.data)
                }
                is NetworkState.Error -> {
                    binding.progressBar.isVisible = false
                    binding.recyclerView.isVisible = false
                    binding.errorTextView.isVisible = true
                    binding.errorTextView.text = state.message
                }
            }
        }

        // Observe the list of rarities and create chips
        viewModel.rarities.observe(viewLifecycleOwner) { rarities ->
            setupFilterChips(rarities)
        }

        binding.addButton.setOnClickListener {
            val action = MagicItemsFragmentDirections.actionMagicItemsFragmentToMagicItemDetailFragment(null)
            findNavController().navigate(action)
        }

        // Set up the text search listener
        binding.searchEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                applyFilters()
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun applyFilters() {
        val selectedChip = binding.filterChipGroup.children
            .filter { (it as Chip).isChecked }
            .map { (it as Chip).text.toString() }
            .firstOrNull()
        val query = binding.searchEditText.text.toString()
        viewModel.filterMagicItems(query, selectedChip)
    }

    private fun setupFilterChips(rarities: List<String>) {
        binding.filterChipGroup.removeAllViews()
        val allChip = Chip(context).apply {
            text = "All"
            isCheckable = true
            isChecked = true
        }
        binding.filterChipGroup.addView(allChip)

        rarities.forEach { rarity ->
            val chip = Chip(context).apply {
                text = rarity
                isCheckable = true
            }
            binding.filterChipGroup.addView(chip)
        }

        binding.filterChipGroup.setOnCheckedChangeListener { _, _ ->
            applyFilters()
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.loadMagicItems()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}