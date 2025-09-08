package com.example.noteapp.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.noteapp.data.local.Note
import com.example.noteapp.databinding.FragmentAddNoteBinding
import com.example.noteapp.ui.viewmodel.NoteViewModel
import kotlinx.coroutines.launch

class AddNoteFragment : Fragment() {

    private var _binding: FragmentAddNoteBinding? = null
    private val binding get() = _binding!!

    private val viewModel: NoteViewModel by viewModels()
    private var currentNote: Note? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddNoteBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Get noteId from arguments
        val noteId = arguments?.getLong("noteId", -1L) ?: -1L

        setupViews()
        loadNoteIfEditing(noteId)
    }

    private fun setupViews() {
        binding.btnSave.setOnClickListener { saveNote() }
    }

    private fun loadNoteIfEditing(noteId: Long) {
        if (noteId != -1L) {
            // Edit note
            lifecycleScope.launch {
                currentNote = viewModel.getNoteById(noteId)
                currentNote?.let { note ->
                    binding.etTitle.setText(note.title)
                    binding.etContent.setText(note.content)
                }
            }
        }
    }

    private fun saveNote() {
        val title = binding.etTitle.text.toString().trim()
        val content = binding.etContent.text.toString().trim()

        // Không lưu khi rỗng
        if (title.isEmpty() && content.isEmpty()) {
            findNavController().navigateUp()
            return
        }

        val note = currentNote?.copy(
            title = title,
            content = content,
            timestamp = System.currentTimeMillis()
        ) ?: Note(
            title = title,
            content = content,
            timestamp = System.currentTimeMillis()
        )

        viewModel.insert(note)
        findNavController().navigateUp()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
