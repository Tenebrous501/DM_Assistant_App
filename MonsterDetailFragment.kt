package com.jayas.dm_assistant.ui.monsters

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
import com.jayas.dm_assistant.databinding.FragmentMonsterDetailBinding

class MonsterDetailFragment : Fragment() {

    private var _binding: FragmentMonsterDetailBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: MonsterDetailViewModel

    private val args: MonsterDetailFragmentArgs by navArgs()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentMonsterDetailBinding.inflate(inflater, container, false)

        val database = AppDatabase.getDatabase(requireContext())
        val repository = EntityRepository(
            database.monsterDao(), database.spellDao(), database.npcDao(),
            database.magicItemDao(), database.armorDao(), database.weaponDao(),
            database.noteDao(),  database.savedMapDao(), Open5eApiClient.service
        )
        val viewModelFactory = MonsterDetailViewModelFactory(repository)
        viewModel = ViewModelProvider(this, viewModelFactory).get(MonsterDetailViewModel::class.java)

        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val monsterSlug = args.monsterSlug
        if (monsterSlug != null) {
            viewModel.loadMonster(monsterSlug)
        }

        viewModel.monster.observe(viewLifecycleOwner) { monster ->
            monster?.let {
                binding.editTextMonsterName.setText(it.name)
                binding.editTextMonsterAc.setText(it.armorClass.toString())
                binding.editTextMonsterHp.setText(it.hitPoints.toString())
                binding.editTextMonsterStr.setText(it.strength.toString())
                binding.editTextMonsterDex.setText(it.dexterity.toString())
                binding.editTextMonsterCon.setText(it.constitution.toString())
                binding.editTextMonsterInt.setText(it.intelligence.toString())
                binding.editTextMonsterWis.setText(it.wisdom.toString())
                binding.editTextMonsterCha.setText(it.charisma.toString())
            }
        }

        binding.buttonSaveMonster.setOnClickListener {
            saveMonster(monsterSlug)
        }

        if (monsterSlug != null) {
            binding.buttonDeleteMonster.visibility = View.VISIBLE
            binding.buttonDeleteMonster.setOnClickListener {
                AlertDialog.Builder(requireContext())
                    .setTitle("Delete Monster")
                    .setMessage("Are you sure you want to delete this monster permanently?")
                    .setPositiveButton("Delete") { _, _ ->
                        viewModel.deleteMonster(monsterSlug)
                        findNavController().navigateUp()
                    }
                    .setNegativeButton("Cancel", null)
                    .show()
            }
        }
    }

    private fun saveMonster(monsterId: String?) {
        val name = binding.editTextMonsterName.text.toString()
        val ac = binding.editTextMonsterAc.text.toString().toIntOrNull()
        val hp = binding.editTextMonsterHp.text.toString().toIntOrNull()
        val str = binding.editTextMonsterStr.text.toString().toIntOrNull() ?: 10
        val dex = binding.editTextMonsterDex.text.toString().toIntOrNull() ?: 10
        val con = binding.editTextMonsterCon.text.toString().toIntOrNull() ?: 10
        val int = binding.editTextMonsterInt.text.toString().toIntOrNull() ?: 10
        val wis = binding.editTextMonsterWis.text.toString().toIntOrNull() ?: 10
        val cha = binding.editTextMonsterCha.text.toString().toIntOrNull() ?: 10

        if (name.isBlank() || ac == null || hp == null) {
            Toast.makeText(context, "Name, AC, and HP are required.", Toast.LENGTH_SHORT).show()
            return
        }

        viewModel.saveMonster(monsterId, name, ac, hp, str, dex, con, int, wis, cha)
        findNavController().navigateUp()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}