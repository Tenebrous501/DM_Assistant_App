package com.jayas.dm_assistant.ui.monsters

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
import com.jayas.dm_assistant.databinding.FragmentMonsterListBinding

class MonstersFragment : Fragment() {

    private lateinit var viewModel: MonstersViewModel
    private var _binding: FragmentMonsterListBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentMonsterListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val database = AppDatabase.getDatabase(requireContext())
        val repository = EntityRepository(database.monsterDao(), database.spellDao(), database.npcDao(), database.magicItemDao(), database.armorDao(), database.weaponDao(), database.noteDao(), database.savedMapDao(), Open5eApiClient.service)
        val viewModelFactory = MonstersViewModelFactory(repository)
        viewModel = ViewModelProvider(this, viewModelFactory).get(MonstersViewModel::class.java)

        val adapter = MonsterAdapter { monster ->
            val action = MonstersFragmentDirections.actionMonstersFragmentToMonsterDetailFragment(monster.slug)
            findNavController().navigate(action)
        }
        binding.recyclerView.layoutManager = LinearLayoutManager(context)
        binding.recyclerView.adapter = adapter

        // UPDATED: This now observes the NetworkState
        viewModel.monsterState.observe(viewLifecycleOwner) { state ->
            // Use a when block to handle each state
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

        setupFilterSpinners()
        setupFilterListeners()

        binding.addMonsterButton.setOnClickListener {
            val action = MonstersFragmentDirections.actionMonstersFragmentToMonsterDetailFragment(null)
            findNavController().navigate(action)
        }
    }

    private fun setupFilterSpinners() {
        val crAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, mutableListOf<String>())
        binding.spinnerCr.adapter = crAdapter

        val typeAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, mutableListOf<String>())
        binding.spinnerType.adapter = typeAdapter

        val sizeAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, mutableListOf<String>())
        binding.spinnerSize.adapter = sizeAdapter

        viewModel.challengeRatings.observe(viewLifecycleOwner) { crs ->
            crAdapter.clear()
            crAdapter.add("All CR")
            crAdapter.addAll(crs)
        }
        viewModel.types.observe(viewLifecycleOwner) { types ->
            typeAdapter.clear()
            typeAdapter.add("All Types")
            typeAdapter.addAll(types)
        }
        viewModel.sizes.observe(viewLifecycleOwner) { sizes ->
            sizeAdapter.clear()
            sizeAdapter.add("All Sizes")
            sizeAdapter.addAll(sizes)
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

        binding.spinnerCr.onItemSelectedListener = listener
        binding.spinnerType.onItemSelectedListener = listener
        binding.spinnerSize.onItemSelectedListener = listener
        binding.searchEditText.addTextChangedListener(listener)
    }

    private fun applyFilters() {
        if (binding.spinnerCr.selectedItem == null || binding.spinnerType.selectedItem == null || binding.spinnerSize.selectedItem == null) {
            return
        }
        val query = binding.searchEditText.text.toString()
        val cr = binding.spinnerCr.selectedItem.toString()
        val type = binding.spinnerType.selectedItem.toString()
        val size = binding.spinnerSize.selectedItem.toString()
        viewModel.filterMonsters(query, cr, type, size)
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