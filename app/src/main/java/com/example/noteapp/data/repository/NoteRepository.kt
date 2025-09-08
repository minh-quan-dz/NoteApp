package com.example.noteapp.data.repository

import androidx.lifecycle.LiveData
import com.example.noteapp.data.local.Note
import com.example.noteapp.data.local.NoteDao

class NoteRepository(private val noteDao: NoteDao) {

    fun getAllNotes(): LiveData<List<Note>> = noteDao.getAllNotes()

    suspend fun insert(note: Note) = noteDao.insert(note)

    suspend fun delete(note: Note) = noteDao.delete(note)

    suspend fun getNoteById(id: Long): Note? = noteDao.getNoteById(id)
}
