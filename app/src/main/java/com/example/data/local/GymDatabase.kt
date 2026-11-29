package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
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

@Database(
    entities = [
        ExerciseEntity::class,
        WorkoutRoutineEntity::class,
        WorkoutSessionEntity::class,
        WorkoutSetEntity::class,
        GymNoteEntity::class,
        FriendEntity::class
    ],
    version = 4,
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

        private fun ensureTableColumns(
            db: SupportSQLiteDatabase,
            table: String,
            columns: List<Pair<String, String>>
        ) {
            val existingColumns = mutableSetOf<String>()
            db.query("PRAGMA table_info(`$table`)").use { cursor ->
                val nameIndex = cursor.getColumnIndex("name")
                while (cursor.moveToNext()) {
                    if (nameIndex >= 0) {
                        existingColumns.add(cursor.getString(nameIndex))
                    }
                }
            }
            for ((columnName, definition) in columns) {
                if (!existingColumns.contains(columnName)) {
                    db.execSQL("ALTER TABLE `$table` ADD COLUMN `$columnName` $definition")
                }
            }
        }

        private fun ensureCoreTablesExist(db: SupportSQLiteDatabase) {
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `exercises` (`id` TEXT NOT NULL, `name` TEXT NOT NULL, `muscleGroup` TEXT NOT NULL, `equipment` TEXT NOT NULL, `secondaryMuscles` TEXT NOT NULL, `instructions` TEXT NOT NULL, `isCustom` INTEGER NOT NULL, `visualAssetId` TEXT NOT NULL, `aliases` TEXT NOT NULL, `category` TEXT NOT NULL, `movementType` TEXT NOT NULL, `primaryMuscle` TEXT NOT NULL, `mechanics` TEXT NOT NULL, `forceType` TEXT NOT NULL, `trackingType` TEXT NOT NULL, `startingPosition` TEXT NOT NULL, `executionCues` TEXT NOT NULL, `commonMistakes` TEXT NOT NULL, `variations` TEXT NOT NULL, `alternatives` TEXT NOT NULL, `isFavorite` INTEGER NOT NULL, PRIMARY KEY(`id`))"
            )
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `workout_routines` (`id` TEXT NOT NULL, `name` TEXT NOT NULL, `description` TEXT NOT NULL, `targetMuscles` TEXT NOT NULL, `exerciseIdsJson` TEXT NOT NULL, `estimatedMinutes` INTEGER NOT NULL, `isFavorite` INTEGER NOT NULL, `isCustom` INTEGER NOT NULL, PRIMARY KEY(`id`))"
            )
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `workout_sessions` (`id` TEXT NOT NULL, `routineId` TEXT, `routineName` TEXT NOT NULL, `startTimeMillis` INTEGER NOT NULL, `endTimeMillis` INTEGER NOT NULL, `dateEpochMillis` INTEGER NOT NULL, `durationSeconds` INTEGER NOT NULL, `totalVolumeKg` REAL NOT NULL, `totalVolumeLbs` REAL NOT NULL, `totalSetsCompleted` INTEGER NOT NULL, `completedSetsCount` INTEGER NOT NULL, `totalPrCount` INTEGER NOT NULL, `notes` TEXT NOT NULL, `isCompleted` INTEGER NOT NULL, PRIMARY KEY(`id`))"
            )
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `workout_sets` (`id` TEXT NOT NULL, `sessionId` TEXT NOT NULL, `exerciseId` TEXT NOT NULL, `exerciseName` TEXT NOT NULL, `setNumber` INTEGER NOT NULL, `setOrder` INTEGER NOT NULL, `weightKg` REAL NOT NULL, `weightLbs` REAL NOT NULL, `reps` INTEGER NOT NULL, `rpe` REAL, `isCompleted` INTEGER NOT NULL, `isPr` INTEGER NOT NULL, `isPersonalRecord` INTEGER NOT NULL, `timestamp` INTEGER NOT NULL, PRIMARY KEY(`id`))"
            )
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `gym_notes` (`id` TEXT NOT NULL, `title` TEXT NOT NULL, `content` TEXT NOT NULL, `isPinned` INTEGER NOT NULL, `checklistItemsJson` TEXT NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`id`))"
            )
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `friends` (`id` TEXT NOT NULL, `username` TEXT NOT NULL, `userId` TEXT NOT NULL, `displayName` TEXT NOT NULL, `avatarInitials` TEXT NOT NULL, `level` TEXT NOT NULL, `statusText` TEXT NOT NULL, `isOnline` INTEGER NOT NULL, `streakDays` INTEGER NOT NULL, PRIMARY KEY(`id`))"
            )
        }

        private fun syncPreExercise20Columns(db: SupportSQLiteDatabase) {
            ensureCoreTablesExist(db)
            ensureTableColumns(
                db,
                "exercises",
                listOf(
                    "secondaryMuscles" to "TEXT NOT NULL DEFAULT ''",
                    "instructions" to "TEXT NOT NULL DEFAULT ''",
                    "isCustom" to "INTEGER NOT NULL DEFAULT 0",
                    "visualAssetId" to "TEXT NOT NULL DEFAULT ''",
                    "aliases" to "TEXT NOT NULL DEFAULT ''"
                )
            )
            ensureTableColumns(
                db,
                "workout_routines",
                listOf(
                    "description" to "TEXT NOT NULL DEFAULT ''",
                    "targetMuscles" to "TEXT NOT NULL DEFAULT ''",
                    "exerciseIdsJson" to "TEXT NOT NULL DEFAULT '[]'",
                    "estimatedMinutes" to "INTEGER NOT NULL DEFAULT 0",
                    "isFavorite" to "INTEGER NOT NULL DEFAULT 0",
                    "isCustom" to "INTEGER NOT NULL DEFAULT 0"
                )
            )
            ensureTableColumns(
                db,
                "workout_sessions",
                listOf(
                    "routineId" to "TEXT",
                    "routineName" to "TEXT NOT NULL DEFAULT ''",
                    "startTimeMillis" to "INTEGER NOT NULL DEFAULT 0",
                    "endTimeMillis" to "INTEGER NOT NULL DEFAULT 0",
                    "dateEpochMillis" to "INTEGER NOT NULL DEFAULT 0",
                    "durationSeconds" to "INTEGER NOT NULL DEFAULT 0",
                    "totalVolumeKg" to "REAL NOT NULL DEFAULT 0.0",
                    "totalVolumeLbs" to "REAL NOT NULL DEFAULT 0.0",
                    "totalSetsCompleted" to "INTEGER NOT NULL DEFAULT 0",
                    "completedSetsCount" to "INTEGER NOT NULL DEFAULT 0",
                    "totalPrCount" to "INTEGER NOT NULL DEFAULT 0",
                    "notes" to "TEXT NOT NULL DEFAULT ''",
                    "isCompleted" to "INTEGER NOT NULL DEFAULT 1"
                )
            )
            db.execSQL("UPDATE `workout_sessions` SET `dateEpochMillis` = `startTimeMillis` WHERE `dateEpochMillis` = 0 AND `startTimeMillis` > 0")
            ensureTableColumns(
                db,
                "workout_sets",
                listOf(
                    "exerciseName" to "TEXT NOT NULL DEFAULT ''",
                    "setNumber" to "INTEGER NOT NULL DEFAULT 1",
                    "setOrder" to "INTEGER NOT NULL DEFAULT 1",
                    "weightKg" to "REAL NOT NULL DEFAULT 0.0",
                    "weightLbs" to "REAL NOT NULL DEFAULT 0.0",
                    "reps" to "INTEGER NOT NULL DEFAULT 0",
                    "rpe" to "REAL",
                    "isCompleted" to "INTEGER NOT NULL DEFAULT 1",
                    "isPr" to "INTEGER NOT NULL DEFAULT 0",
                    "isPersonalRecord" to "INTEGER NOT NULL DEFAULT 0",
                    "timestamp" to "INTEGER NOT NULL DEFAULT 0"
                )
            )
            ensureTableColumns(
                db,
                "gym_notes",
                listOf(
                    "isPinned" to "INTEGER NOT NULL DEFAULT 0",
                    "checklistItemsJson" to "TEXT NOT NULL DEFAULT '[]'",
                    "updatedAt" to "INTEGER NOT NULL DEFAULT 0"
                )
            )
            ensureTableColumns(
                db,
                "friends",
                listOf(
                    "username" to "TEXT NOT NULL DEFAULT ''",
                    "userId" to "TEXT NOT NULL DEFAULT ''",
                    "displayName" to "TEXT NOT NULL DEFAULT ''",
                    "avatarInitials" to "TEXT NOT NULL DEFAULT ''",
                    "level" to "TEXT NOT NULL DEFAULT 'Athlete'",
                    "statusText" to "TEXT NOT NULL DEFAULT ''",
                    "isOnline" to "INTEGER NOT NULL DEFAULT 0",
                    "streakDays" to "INTEGER NOT NULL DEFAULT 0"
                )
            )
        }

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                ensureTableColumns(
                    db,
                    "exercises",
                    listOf("aliases" to "TEXT NOT NULL DEFAULT ''")
                )
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                syncPreExercise20Columns(db)
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                syncPreExercise20Columns(db)
                ensureTableColumns(
                    db,
                    "exercises",
                    listOf(
                        "category" to "TEXT NOT NULL DEFAULT ''",
                        "movementType" to "TEXT NOT NULL DEFAULT 'Compound'",
                        "primaryMuscle" to "TEXT NOT NULL DEFAULT ''",
                        "mechanics" to "TEXT NOT NULL DEFAULT 'Compound'",
                        "forceType" to "TEXT NOT NULL DEFAULT 'Push'",
                        "trackingType" to "TEXT NOT NULL DEFAULT 'WEIGHT_AND_REPS'",
                        "startingPosition" to "TEXT NOT NULL DEFAULT ''",
                        "executionCues" to "TEXT NOT NULL DEFAULT ''",
                        "commonMistakes" to "TEXT NOT NULL DEFAULT ''",
                        "variations" to "TEXT NOT NULL DEFAULT ''",
                        "alternatives" to "TEXT NOT NULL DEFAULT ''",
                        "isFavorite" to "INTEGER NOT NULL DEFAULT 0"
                    )
                )
            }
        }

        fun getInstance(context: Context): GymDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    GymDatabase::class.java,
                    "gymfactor_database"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
