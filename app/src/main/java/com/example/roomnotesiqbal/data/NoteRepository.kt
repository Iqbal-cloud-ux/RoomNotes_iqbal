package com.example.roomnotesiqbal.data

import kotlinx.coroutines.flow.Flow
import com.example.roomnotesiqbal.data.NoteDao

class NoteRepository(private val dao: NoteDao) {
    fun getAllNotes(): Flow<List<Note>> = dao.getAllNotes()
    suspend fun insert(note: Note) = dao.insert(note)
    suspend fun update(note: Note) = dao.update(note)
    suspend fun delete(note: Note) = dao.delete(note)
    suspend fun getById(id: Long): Note? = dao.getById(id)
}