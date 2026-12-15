package com.projekt.makyboo.database

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SavedBookDao {

    @Query("SELECT * FROM saved_books ORDER BY title ASC")
    fun getAllSavedBooks(): Flow<List<SavedBookEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM saved_books WHERE id = :bookId)")
    fun isBookSaved(bookId: Int): Flow<Boolean>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBook(book: SavedBookEntity)

    @Query("DELETE FROM saved_books WHERE id = :bookId")
    suspend fun deleteBookById(bookId: Int)
}