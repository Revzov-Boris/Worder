package com.example.worder.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [CategoryEntity::class, CategoryPageEntity::class], version = 1, exportSchema = false)
abstract class WorderDatabase : RoomDatabase() {
    abstract fun categoryDao(): CategoryDao

    companion object {
        @Volatile private var instance: WorderDatabase? = null
        fun get(context: Context): WorderDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext,
                WorderDatabase::class.java,
                "worder_categories.db"
            ).build().also { instance = it }
        }
    }
}
