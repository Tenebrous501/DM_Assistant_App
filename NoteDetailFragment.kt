package com.jayas.dm_assistant.ui.notes

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.jayas.dm_assistant.data.local.AppDatabase
import com.jayas.dm_assistant.data.remote.Open5eApiClient
import com.jayas.dm_assistant.data.repository.EntityRepository
import com.jayas.dm_assistant.databinding.FragmentNoteDetailBinding

class NoteDetailFragment : Fragment() {

    private var _binding: FragmentNoteDetailBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: NoteDetailViewModel
    private val args: NoteDetailFragmentArgs by navArgs()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentNoteDetailBinding.inflate(inflater, container, false)

        val database = AppDatabase.getDatabase(requireContext())
        val repository = EntityRepository(
            database.monsterDao(), database.spellDao(), database.npcDao(),
            database.magicItemDao(), database.armorDao(), database.weaponDao(),
            database.noteDao(),  database.savedMapDao(), Open5eApiClient.service
        )
        val viewModelFactory = NoteDetailViewModelFactory(repository)
        viewModel = ViewModelProvider(this, viewModelFactory).get(NoteDetailViewModel::class.java)

        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val noteId = args.noteId
        if (noteId != -1) { // -1 means it's a new note
            viewModel.loadNote(noteId)
        }

        viewModel.note.observe(viewLifecycleOwner) { note ->
            note?.let {
                binding.editTextNoteTitle.setText(it.title)
                binding.editTextNoteContent.setText(it.content)
            }
        }

        binding.buttonSaveNote.setOnClickListener {
            val title = binding.editTextNoteTitle.text.toString()
            val content = binding.editTextNoteContent.text.toString()
            if (title.isNotBlank() && content.isNotBlank()) {
                viewModel.saveNote(if (noteId == -1) null else noteId, title, content)
                findNavController().navigateUp() // Go back to the list
            } else {
                Toast.makeText(context, "Title and content cannot be empty", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}