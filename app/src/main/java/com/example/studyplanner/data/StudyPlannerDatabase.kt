package com.example.studyplanner.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [Module::class, Assignment::class, StudySession::class],
    version = 1,
    exportSchema = false
)
abstract class StudyPlannerDatabase : RoomDatabase() {

    abstract fun moduleDao(): ModuleDao
    abstract fun assignmentDao(): AssignmentDao
    abstract fun studySessionDao(): StudySessionDao

    companion object {
        @Volatile
        private var Instance: StudyPlannerDatabase? = null

        fun getDatabase(context: Context): StudyPlannerDatabase {
            return Instance ?: synchronized(this) {
                Room.databaseBuilder(
                    context,
                    StudyPlannerDatabase::class.java,
                    "study_planner_database"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { Instance = it }
            }
        }
    }
}