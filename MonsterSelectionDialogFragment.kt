package com.jayas.dm_assistant.ui.combat

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.jayas.dm_assistant.data.local.AppDatabase
import com.jayas.dm_assistant.data.remote.Open5eApiClient
import com.jayas.dm_assistant.data.repository.EntityRepository
import com.jayas.dm_assistant.databinding.DialogMonsterSelectionBinding
import com.jayas.dm_assistant.ui.SharedViewModel
import com.jayas.dm_assistant.ui.monsters.MonsterAdapter

class MonsterSelectionDialogFragment : DialogFragment() {

    private var _binding: DialogMonsterSelectionBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: MonsterSelectionViewModel
    private val sharedViewModel: SharedViewModel by activityViewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = DialogMonsterSelectionBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Standard repository and ViewModel setup
        val database = AppDatabase.getDatabase(requireContext())
        val repository = EntityRepository(database.monsterDao(), database.spellDao(), database.npcDao(), database.magicItemDao(), database.armorDao(), database.weaponDao(), database.noteDao(),  database.savedMapDao(), Open5eApiClient.service)
        val viewModelFactory = MonsterSelectionViewModelFactory(repository)
        viewModel = ViewModelProvider(this, viewModelFactory).get(MonsterSelectionViewModel::class.java)

        // We can reuse the MonsterAdapter we already have
        val adapter = MonsterAdapter { monster ->
            // Send the monster slug to the SharedViewModel
            sharedViewModel.onAddMonstersToCombatClicked(listOf(monster))
            dismiss() // Close the dialog
        }

        binding.monstersRecyclerView.layoutManager = LinearLayoutManager(context)
        binding.monstersRecyclerView.adapter = adapter

        viewModel.filteredMonsters.observe(viewLifecycleOwner) { monsters ->
            adapter.submitList(monsters)
        }

        binding.searchMonsterEditText.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {}
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                viewModel.filterMonsters(s.toString())
            }
        })
    }

    override fun onStart() {
        super.onStart()
        // Make the dialog fill most of the screen
        dialog?.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}