package com.jayas.dm_assistant.ui.character

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.jayas.dm_assistant.databinding.FragmentCharacterSheetBinding
import com.jayas.dm_assistant.data.model.Character
import com.jayas.dm_assistant.data.model.ArmorClass

class CharacterSheetFragment : Fragment() {

    private var _binding: FragmentCharacterSheetBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCharacterSheetBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // For now, let's use a dummy character to test our UI
        val dummyCharacter = Character(
            id = "1",
            name = "Test Character",
            className = "Fighter",
            armorClass = ArmorClass(
                base = 10,
                dexModifier = 2,
                armorBonus = 3
            )
        )

        // Display the character data on the UI
        displayCharacter(dummyCharacter)
    }

    private fun displayCharacter(character: Character) {
        binding.characterNameTextView.text = character.name
        binding.acValueTextView.text = character.armorClass.total.toString()
        binding.acBreakdownTextView.text = character.armorClass.getBreakdownString()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}