package com.example.data.repository

import com.example.data.InitialData
import com.example.data.local.GymDatabase
import com.example.data.local.entity.ExerciseEntity
import com.example.data.local.entity.FriendEntity
import com.example.data.local.entity.GymNoteEntity
import com.example.data.local.entity.WorkoutRoutineEntity
import com.example.data.local.entity.WorkoutSessionEntity
import com.example.data.local.entity.WorkoutSetEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class GymRepository(private val database: GymDatabase) {
    val allExercises: Flow<List<ExerciseEntity>> = database.exerciseDao().getAllExercises()
    val allRoutines: Flow<List<WorkoutRoutineEntity>> = database.workoutDao().getAllRoutines()
    val completedSessions: Flow<List<WorkoutSessionEntity>> = database.workoutDao().getCompletedSessions()
    val allNotes: Flow<List<GymNoteEntity>> = database.notesDao().getAllNotes()
    val allFriends: Flow<List<FriendEntity>> = database.socialDao().getAllFriends()
    val allCompletedSets: Flow<List<WorkoutSetEntity>> = database.workoutDao().getAllCompletedSets()

    suspend fun ensureInitialDataLoaded() {
        // Remove legacy fabricated sessions or sets
        database.workoutDao().deleteInitialDemoSessions()
        database.workoutDao().deleteInitialDemoSets()

        // Remove legacy fabricated friends
        database.socialDao().deleteInitialDemoFriends()

        // Check exercises: if built-in count is less than catalog, insert/update all catalog exercises
        val builtInCount = database.exerciseDao().getBuiltInExerciseCount()
        if (builtInCount < com.example.data.exercises.ExerciseCatalog.allBuiltInExercises.size) {
            database.exerciseDao().insertExercises(com.example.data.exercises.ExerciseCatalog.allBuiltInExercises)
        }

        // Seed default routines only if empty
        val currentRoutines = database.workoutDao().getRoutineById("routine_push_hypertrophy")
        if (currentRoutines == null) {
            database.workoutDao().insertRoutines(InitialData.defaultRoutines)
        }

        // Seed notes only if empty
        val currentNote = database.notesDao().getNoteById("note_bench_cues")
        if (currentNote == null) {
            database.notesDao().insertNotes(InitialData.defaultNotes)
        }
    }

    fun searchExercises(query: String, muscleFilter: String = "All", equipmentFilter: String = "All"): Flow<List<ExerciseEntity>> {
        val trimmed = query.trim().lowercase()
        return database.exerciseDao().getAllExercises().map { list ->
            list.filter { exercise ->
                val matchesQuery = trimmed.isEmpty() ||
                    exercise.name.lowercase().contains(trimmed) ||
                    exercise.aliases.lowercase().contains(trimmed) ||
                    exercise.muscleGroup.lowercase().contains(trimmed) ||
                    exercise.category.lowercase().contains(trimmed) ||
                    exercise.primaryMuscle.lowercase().contains(trimmed) ||
                    exercise.secondaryMuscles.lowercase().contains(trimmed) ||
                    exercise.equipment.lowercase().contains(trimmed)

                val matchesMuscle = muscleFilter == "All" ||
                    exercise.muscleGroup.equals(muscleFilter, ignoreCase = true) ||
                    exercise.category.equals(muscleFilter, ignoreCase = true)

                val matchesEquipment = equipmentFilter == "All" || equipmentFilter == "All Equipment" ||
                    exercise.equipment.equals(equipmentFilter, ignoreCase = true)

                matchesQuery && matchesMuscle && matchesEquipment
            }
        }
    }

    suspend fun toggleFavorite(id: String, isFavorite: Boolean) {
        database.exerciseDao().updateFavorite(id, isFavorite)
    }

    fun getFavoriteExercises(): Flow<List<ExerciseEntity>> = database.exerciseDao().getFavoriteExercises()

    fun getCustomExercises(): Flow<List<ExerciseEntity>> = database.exerciseDao().getCustomExercises()


    suspend fun getExerciseById(id: String): ExerciseEntity? = database.exerciseDao().getExerciseById(id)

    suspend fun insertCustomExercise(exercise: ExerciseEntity) {
        database.exerciseDao().insertExercise(exercise.copy(isCustom = true))
    }

    suspend fun deleteCustomExercise(id: String) {
        database.exerciseDao().deleteCustomExercise(id)
    }

    suspend fun getRoutineById(id: String): WorkoutRoutineEntity? = database.workoutDao().getRoutineById(id)

    suspend fun saveRoutine(routine: WorkoutRoutineEntity) {
        database.workoutDao().insertRoutine(routine)
    }

    suspend fun deleteRoutine(id: String) {
        database.workoutDao().deleteRoutine(id)
    }

    fun getSessionsInRange(startMillis: Long, endMillis: Long): Flow<List<WorkoutSessionEntity>> =
        database.workoutDao().getSessionsInRange(startMillis, endMillis)

    fun getSetsForSession(sessionId: String): Flow<List<WorkoutSetEntity>> =
        database.workoutDao().getSetsForSession(sessionId)

    fun getCompletedSetsForExercise(exerciseId: String): Flow<List<WorkoutSetEntity>> =
        database.workoutDao().getCompletedSetsForExercise(exerciseId)

    suspend fun getMaxWeightForExercise(exerciseId: String): Double? =
        database.workoutDao().getMaxWeightForExercise(exerciseId)

    suspend fun saveSession(session: WorkoutSessionEntity) {
        database.workoutDao().insertSession(session)
    }

    suspend fun saveSet(set: WorkoutSetEntity) {
        database.workoutDao().insertSet(set)
    }

    suspend fun deleteSet(id: String) {
        database.workoutDao().deleteSet(id)
    }

    suspend fun deleteSession(id: String) {
        database.workoutDao().deleteSetsForSession(id)
        database.workoutDao().deleteSession(id)
    }

    suspend fun clearAllWorkoutHistory() {
        database.workoutDao().deleteAllSets()
        database.workoutDao().deleteAllSessions()
    }

    fun searchNotes(query: String): Flow<List<GymNoteEntity>> = database.notesDao().searchNotes(query)

    suspend fun saveNote(note: GymNoteEntity) {
        database.notesDao().insertNote(note)
    }

    suspend fun deleteNote(id: String) {
        database.notesDao().deleteNote(id)
    }

    suspend fun addFriend(friend: FriendEntity) {
        database.socialDao().insertFriend(friend)
    }

    suspend fun removeFriend(id: String) {
        database.socialDao().deleteFriend(id)
    }

    suspend fun clearAllFriends() {
        database.socialDao().deleteAllFriends()
    }
}
