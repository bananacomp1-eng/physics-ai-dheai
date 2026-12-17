package com.hash3.physicsai.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [ConversationEntity::class, MessageEntity::class, TaskEntity::class, GeneratedImageEntity::class],
    version = 1,
    exportSchema = false
)
abstract class PhysicsDatabase : RoomDatabase() {
    abstract fun conversationDao(): ConversationDao
    abstract fun messageDao(): MessageDao
    abstract fun taskDao(): TaskDao
    abstract fun imageDao(): ImageDao

    companion object {
        @Volatile
        private var INSTANCE: PhysicsDatabase? = null

        fun getDatabase(context: Context): PhysicsDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    PhysicsDatabase::class.java,
                    "physics_ai_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
