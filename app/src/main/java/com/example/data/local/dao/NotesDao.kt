package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.local.entity.GymNoteEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface NotesDao {
    @Query("SELECT * FROM gym_notes ORDER BY isPinned DESC, updatedAt DESC")
    fun getAllNotes(): Flow<List<GymNoteEntity>>

    @Query("SELECT * FROM gym_notes WHERE id = :id LIMIT 1")
    suspend fun getNoteById(id: String): GymNoteEntity?

    @Query("SELECT * FROM gym_notes WHERE title LIKE '%' || :query || '%' OR content LIKE '%' || :query || '%' ORDER BY isPinned DESC, updatedAt DESC")
    fun searchNotes(query: String): Flow<List<GymNoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotes(notes: List<GymNoteEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: GymNoteEntity)

    @Update
    suspend fun updateNote(note: GymNoteEntity)

    @Query("DELETE FROM gym_notes WHERE id = :id")
    suspend fun deleteNote(id: String)
}
