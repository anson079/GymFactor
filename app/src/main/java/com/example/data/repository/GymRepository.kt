package com.example.data.repository

import com.example.data.InitialData
import com.example.data.local.GymDatabase
import com.example.data.local.entity.ExerciseEntity
import com.example.data.local.entity.FriendEntity
import com.example.data.local.entity.GymNoteEntity
import com.example.data.local.entity.WorkoutRoutineEntity
import com.example.data.local.entity.WorkoutSessionEntity
import com.example.data.local.entity.WorkoutSetEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.withContext

class GymRepository(private val database: GymDatabase) {
    val allExercises: Flow<List<ExerciseEntity>> = database.exerciseDao().getAllExercises()
    val allRoutines: Flow<List<WorkoutRoutineEntity>> = database.workoutDao().getAllRoutines()
    val completedSessions: Flow<List<WorkoutSessionEntity>> = database.workoutDao().getCompletedSessions()
    val allNotes: Flow<List<GymNoteEntity>> = database.notesDao().getAllNotes()
    val allFriends: Flow<List<FriendEntity>> = database.socialDao().getAllFriends()

    suspend fun ensureInitialDataLoaded() = withContext(Dispatchers.IO) {
        val existing = database.exerciseDao().getAllExercises().firstOrNull()
        if (existing.isNullOrEmpty()) {
            database.exerciseDao().insertExercises(InitialData.defaultExercises)
            database.workoutDao().insertRoutines(InitialData.defaultRoutines)
            database.notesDao().insertNotes(InitialData.defaultNotes)
            database.socialDao().insertFriends(InitialData.defaultFriends)
            database.workoutDao().insertSession(InitialData.createDefaultSessions()[0])
            InitialData.createDefaultSessions().forEach { sess ->
                database.workoutDao().insertSession(sess)
            }
            database.workoutDao().insertSets(InitialData.createDefaultSets())
        }
    }

    // Exercises
    fun searchExercises(query: String): Flow<List<ExerciseEntity>> =
        database.exerciseDao().searchExercises(query)

    suspend fun getExerciseById(id: String): ExerciseEntity? = withContext(Dispatchers.IO) {
        database.exerciseDao().getExerciseById(id)
    }

    suspend fun insertCustomExercise(exercise: ExerciseEntity) = withContext(Dispatchers.IO) {
        database.exerciseDao().insertExercise(exercise)
    }

    suspend fun deleteCustomExercise(id: String) = withContext(Dispatchers.IO) {
        database.exerciseDao().deleteCustomExercise(id)
    }

    // Routines
    suspend fun getRoutineById(id: String): WorkoutRoutineEntity? = withContext(Dispatchers.IO) {
        database.workoutDao().getRoutineById(id)
    }

    suspend fun saveRoutine(routine: WorkoutRoutineEntity) = withContext(Dispatchers.IO) {
        database.workoutDao().insertRoutine(routine)
    }

    suspend fun deleteRoutine(id: String) = withContext(Dispatchers.IO) {
        database.workoutDao().deleteRoutine(id)
    }

    // Sessions & Sets
    fun getSessionsInRange(startMillis: Long, endMillis: Long): Flow<List<WorkoutSessionEntity>> =
        database.workoutDao().getSessionsInRange(startMillis, endMillis)

    fun getSetsForSession(sessionId: String): Flow<List<WorkoutSetEntity>> =
        database.workoutDao().getSetsForSession(sessionId)

    fun getCompletedSetsForExercise(exerciseId: String): Flow<List<WorkoutSetEntity>> =
        database.workoutDao().getCompletedSetsForExercise(exerciseId)

    suspend fun getMaxWeightForExercise(exerciseId: String): Double? = withContext(Dispatchers.IO) {
        database.workoutDao().getMaxWeightForExercise(exerciseId)
    }

    suspend fun saveSession(session: WorkoutSessionEntity) = withContext(Dispatchers.IO) {
        database.workoutDao().insertSession(session)
    }

    suspend fun saveSet(set: WorkoutSetEntity) = withContext(Dispatchers.IO) {
        database.workoutDao().insertSet(set)
    }

    suspend fun deleteSet(id: String) = withContext(Dispatchers.IO) {
        database.workoutDao().deleteSet(id)
    }

    suspend fun deleteSession(id: String) = withContext(Dispatchers.IO) {
        database.workoutDao().deleteSession(id)
        database.workoutDao().deleteSetsForSession(sessionId = id)
    }

    // Notes
    fun searchNotes(query: String): Flow<List<GymNoteEntity>> =
        database.notesDao().searchNotes(query)

    suspend fun saveNote(note: GymNoteEntity) = withContext(Dispatchers.IO) {
        database.notesDao().insertNote(note)
    }

    suspend fun deleteNote(id: String) = withContext(Dispatchers.IO) {
        database.notesDao().deleteNote(id)
    }

    // Friends
    suspend fun addFriend(friend: FriendEntity) = withContext(Dispatchers.IO) {
        database.socialDao().insertFriend(friend)
    }

    suspend fun removeFriend(id: String) = withContext(Dispatchers.IO) {
        database.socialDao().deleteFriend(id)
    }
}
