package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.data.local.dao.SigmoidDao
import com.example.data.local.entity.CommentEntity
import com.example.data.local.entity.MarketEntity
import com.example.data.local.entity.SubmissionEntity
import com.example.data.local.entity.VoteEntity
import com.example.data.local.entity.UserEntity

@Database(
    entities = [
        MarketEntity::class,
        VoteEntity::class,
        CommentEntity::class,
        SubmissionEntity::class,
        UserEntity::class
    ],
    version = 3,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun sigmoidDao(): SigmoidDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "sigmoid_database"
                )
                .fallbackToDestructiveMigration(dropAllTables = true)
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
