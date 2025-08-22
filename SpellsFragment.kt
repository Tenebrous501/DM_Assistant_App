package com.jayas.dm_assistant.ui.spells

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.jayas.dm_assistant.data.local.AppDatabase
import com.jayas.dm_assistant.data.remote.Open5eApiClient
import com.jayas.dm_assistant.data.repository.EntityRepository
import com.jayas.dm_assistant.data.util.NetworkState
import com.jayas.dm_assistant.databinding.FragmentSpellListBinding

class SpellsFragment : Fragment() {

    private lateinit var viewModel: SpellsViewModel
    private var _binding: FragmentSpellListBinding? = null // IMPORTANT: Use the new Binding class
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSpellListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val database = AppDatabase.getDatabase(requireContext())
        val repository = EntityRepository(database.monsterDao(), database.spellDao(), database.npcDao(), database.magicItemDao(), database.armorDao(), database.weaponDao(), database.noteDao(), database.savedMapDao(), Open5eApiClient.service)
        val viewModelFactory = SpellsViewModelFactory(repository)
        viewModel = ViewModelProvider(this, viewModelFactory).get(SpellsViewModel::class.java)

        val adapter = SpellAdapter { spell ->
            val action = SpellsFragmentDirections.actionSpellsFragmentToSpellDetailFragment(spell.slug)
            findNavController().navigate(action)
        }
        binding.recyclerView.layoutManager = LinearLayoutManager(context)
        binding.recyclerView.adapter = adapter

        // UPDATED: This now observes the NetworkState
        viewModel.spellState.observe(viewLifecycleOwner) { state ->
            when (state) {
                is NetworkState.Loading -> {
                    binding.progressBar.isVisible = true // This ID assumes you create a fragment_spell_list.xml with a progress bar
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

        setupFilterSpinners()
        setupFilterListeners()

        binding.addSpellButton.setOnClickListener {
            val action = SpellsFragmentDirections.actionSpellsFragmentToSpellDetailFragment(null)
            findNavController().navigate(action)
        }
    }

    private fun setupFilterSpinners() {
        val levelAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, mutableListOf<String>())
        binding.spinnerLevel.adapter = levelAdapter

        val schoolAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, mutableListOf<String>())
        binding.spinnerSchool.adapter = schoolAdapter

        val classAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, mutableListOf<String>())
        binding.spinnerClass.adapter = classAdapter

        viewModel.levels.observe(viewLifecycleOwner) { levels ->
            levelAdapter.clear()
            levelAdapter.add("All Levels")
            levelAdapter.addAll(levels)
        }
        viewModel.schools.observe(viewLifecycleOwner) { schools ->
            schoolAdapter.clear()
            schoolAdapter.add("All Schools")
            schoolAdapter.addAll(schools)
        }
        viewModel.classes.observe(viewLifecycleOwner) { classes ->
            classAdapter.clear()
            classAdapter.add("All Classes")
            classAdapter.addAll(classes)
        }
    }

    private fun setupFilterListeners() {
        val listener = object : AdapterView.OnItemSelectedListener, TextWatcher {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) { applyFilters() }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) { applyFilters() }
            override fun afterTextChanged(s: Editable?) {}
        }
        binding.spinnerLevel.onItemSelectedListener = listener
        binding.spinnerSchool.onItemSelectedListener = listener
        binding.spinnerClass.onItemSelectedListener = listener
        binding.searchEditText.addTextChangedListener(listener)
    }

    private fun applyFilters() {
        if (binding.spinnerLevel.selectedItem == null || binding.spinnerSchool.selectedItem == null || binding.spinnerClass.selectedItem == null) {
            return
        }
        val query = binding.searchEditText.text.toString()
        val level = binding.spinnerLevel.selectedItem.toString()
        val school = binding.spinnerSchool.selectedItem.toString()
        val className = binding.spinnerClass.selectedItem.toString()
        viewModel.filterSpells(query, level, school, className)
    }

    override fun onResume() {
        super.onResume()
        viewModel.loadInitialData()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
