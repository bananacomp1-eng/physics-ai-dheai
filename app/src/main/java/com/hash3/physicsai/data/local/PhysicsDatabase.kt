package com.hash3.physicsai.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [ConversationEntity::class, MessageEntity::class, TaskEntity::class], version = 1, exportSchema = false)
abstract class PhysicsDatabase : RoomDatabase() {
    abstract fun conversationDao(): ConversationDao
    abstract fun messageDao(): MessageDao
    abstract fun taskDao(): TaskDao

    companion object {
        @Volatile
        private var INSTANCE: PhysicsDatabase? = null

        fun getDatabase(context: Context): PhysicsDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    PhysicsDatabase::class.java,
                    "physics_ai_database"
                )
                    .addCallback(DatabaseCallback())
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    CoroutineScope(Dispatchers.IO).launch {
                        populateInitialData(database.taskDao())
                    }
                }
            }

            private suspend fun populateInitialData(taskDao: TaskDao) {
                taskDao.insertTask(
                    TaskEntity(
                        title = "Quantum Mechanics Basics",
                        description = "Calculate the de Broglie wavelength of an electron accelerated through a potential difference of 100V.",
                        physicsFormula = "λ = h / p = h / √(2mE)"
                    )
                )
                taskDao.insertTask(
                    TaskEntity(
                        title = "Relativity & Energy",
                        description = "Determine the relativistic kinetic energy of a proton moving at 0.8c.",
                        physicsFormula = "K = (γ - 1)mc²"
                    )
                )
                taskDao.insertTask(
                    TaskEntity(
                        title = "Electrodynamics Wave Equation",
                        description = "Derive the wave equation for electric field in vacuum using Maxwell's equations.",
                        physicsFormula = "∇²E = μ₀ε₀ (∂²E / ∂t²)"
                    )
                )
            }
        }
    }
}
