package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.InitialData
import com.example.data.local.dao.ExerciseDao
import com.example.data.local.dao.NotesDao
import com.example.data.local.dao.SocialDao
import com.example.data.local.dao.WorkoutDao
import com.example.data.local.entity.ExerciseEntity
import com.example.data.local.entity.FriendEntity
import com.example.data.local.entity.GymNoteEntity
import com.example.data.local.entity.WorkoutRoutineEntity
import com.example.data.local.entity.WorkoutSessionEntity
import com.example.data.local.entity.WorkoutSetEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        ExerciseEntity::class,
        WorkoutRoutineEntity::class,
        WorkoutSessionEntity::class,
        WorkoutSetEntity::class,
        GymNoteEntity::class,
        FriendEntity::class
    ],
    version = 5,
    exportSchema = false
)
abstract class GymDatabase : RoomDatabase() {
    abstract fun exerciseDao(): ExerciseDao
    abstract fun workoutDao(): WorkoutDao
    abstract fun notesDao(): NotesDao
    abstract fun socialDao(): SocialDao

    companion object {
        @Volatile
        private var INSTANCE: GymDatabase? = null

        fun getInstance(context: Context): GymDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    GymDatabase::class.java,
                    "gymfactor_database"
                )
                    .fallbackToDestructiveMigrationOnDowngrade()
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            // Populate default exercises and routines
                            CoroutineScope(Dispatchers.IO).launch {
                                val database = getInstance(context)
                                database.exerciseDao().insertExercises(InitialData.defaultExercises)
                                database.workoutDao().insertRoutines(InitialData.defaultRoutines)
                                database.notesDao().insertNotes(InitialData.defaultNotes)
                                database.socialDao().insertFriends(InitialData.defaultFriends)
                            }
                        }
                    })
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
