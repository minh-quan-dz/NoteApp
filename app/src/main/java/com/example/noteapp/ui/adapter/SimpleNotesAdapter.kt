package com.example.noteapp.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.noteapp.data.local.Note
import com.example.noteapp.databinding.ItemNoteBinding
import java.text.SimpleDateFormat
import java.util.*

class SimpleNotesAdapter(
    private val onNoteClick: (Note) -> Unit = {},
    private val onDeleteClick: (Note) -> Unit = {}
) : ListAdapter<Note, SimpleNotesAdapter.NoteViewHolder>(DiffCallback) {

    private var originalList = listOf<Note>()
    private var filteredList = listOf<Note>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoteViewHolder {
        val binding = ItemNoteBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return NoteViewHolder(binding)
    }

    override fun onBindViewHolder(holder: NoteViewHolder, position: Int) {
        val note = getItem(position)
        holder.bind(note)
    }

    fun submitOriginalList(list: List<Note>) {
        originalList = list
        filteredList = list
        submitList(list)
    }

    fun filter(query: String) {
        filteredList = if (query.isEmpty()) {
            originalList
        } else {
            originalList.filter { note ->
                note.title.contains(query, ignoreCase = true) ||
                note.content.contains(query, ignoreCase = true)
            }
        }
        submitList(filteredList)
    }

    inner class NoteViewHolder(private val binding: ItemNoteBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(note: Note) {
            binding.apply {
                tvTitle.text = note.title.ifEmpty { "Untitled" }
                tvContent.text = note.content
                tvTimestamp.text = formatTimestamp(note.timestamp)

                root.setOnClickListener { onNoteClick(note) }
                root.setOnLongClickListener {
                    onDeleteClick(note)
                    true
                }
            }
        }

        private fun formatTimestamp(timestamp: Long): String {
            val sdf = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())
            return sdf.format(Date(timestamp))
        }
    }

    companion object {
        private val DiffCallback = object : DiffUtil.ItemCallback<Note>() {
            override fun areItemsTheSame(oldItem: Note, newItem: Note): Boolean {
                return oldItem.id == newItem.id
            }

            override fun areContentsTheSame(oldItem: Note, newItem: Note): Boolean {
                return oldItem == newItem
            }
        }
    }
}
