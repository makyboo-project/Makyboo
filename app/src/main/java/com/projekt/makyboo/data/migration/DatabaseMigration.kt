package com.projekt.makyboo.data.migration

import androidx.room3.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL

val MIGRATION_1_2 = object : Migration(1, 2) {
    override suspend fun migrate(connection: SQLiteConnection) {
        connection.execSQL("""
            CREATE TABLE IF NOT EXISTS saved_books_table (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                title TEXT NOT NULL,
                authors TEXT NOT NULL,
                coverUrl TEXT NOT NULL,
                summary TEXT NOT NULL,
                languages TEXT NOT NULL,
                downloadCount INTEGER NOT NULL
            )
        """.trimIndent())
    }

}