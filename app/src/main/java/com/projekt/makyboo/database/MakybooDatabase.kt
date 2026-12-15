package com.projekt.makyboo.database

import android.content.Context
import androidx.room3.Database
import androidx.room3.Room
import androidx.room3.RoomDatabase

@Database(
    entities = [SavedBookEntity::class],
    version = 1,
    exportSchema = false
)
abstract class MakybooDatabase : RoomDatabase() {

    abstract fun savedBookDao(): SavedBookDao

    companion object {
        @Volatile
        private var INSTANCE: MakybooDatabase? = null

        fun getInstance(context: Context): MakybooDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder<MakybooDatabase>(
                    context = context.applicationContext,
                    name = "makyboo_database.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}