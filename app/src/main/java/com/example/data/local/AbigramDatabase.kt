package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
  entities = [
    PostEntity::class,
    ShortEntity::class,
    StoryEntity::class,
    CommentEntity::class,
    ThreadEntity::class,
    MessageEntity::class,
  ],
  version = 2,
  exportSchema = false,
)
abstract class AbigramDatabase : RoomDatabase() {
  abstract fun dao(): AbigramDao

  companion object {
    const val DB_NAME = "abigram_local.db"

    @Volatile private var instance: AbigramDatabase? = null

    fun getInstance(context: Context): AbigramDatabase =
      instance
        ?: synchronized(this) {
          instance
            ?: Room.databaseBuilder(
                context.applicationContext,
                AbigramDatabase::class.java,
                DB_NAME,
              )
              .fallbackToDestructiveMigration(dropAllTables = true)
              .build()
              .also { instance = it }
        }
  }
}
