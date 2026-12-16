package com.projekt.makyboo.data.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Transaction
import com.projekt.makyboo.data.entity.SavedBookEntity
import com.projekt.makyboo.data.model.BookListItem
import com.projekt.makyboo.data.model.BookWithDetails
import kotlinx.coroutines.flow.Flow

@Dao
interface BookDao {

    @Query("SELECT COUNT(*) FROM book_table")
    suspend fun count() : Long

    @Query("SELECT * FROM saved_books_table ORDER BY title ASC")
    fun getAllSavedBooks(): Flow<List<SavedBookEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM saved_books_table WHERE id = :bookId)")
    fun isBookSaved(bookId: Int): Flow<Boolean>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBook(book: SavedBookEntity)

    @Query("DELETE FROM saved_books_table WHERE id = :bookId")
    suspend fun deleteBookById(bookId: Int)

    @Transaction
    @Query("SELECT * FROM book_table ORDER BY COALESCE(download_count, 0) DESC")
    fun getBooks() : Flow<List<BookWithDetails>>
}