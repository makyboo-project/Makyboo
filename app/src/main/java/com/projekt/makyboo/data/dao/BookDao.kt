package com.projekt.makyboo.data.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import com.projekt.makyboo.data.entity.SavedBookEntity
import com.projekt.makyboo.data.model.BookListItem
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

    @Query("""
        SELECT b.gutenberg_id AS id,
           b.title AS title,
           (
               SELECT GROUP_CONCAT(p.name, ', ')
               FROM book_author_table ba
               JOIN person_table p ON p.id = ba.person_id
               WHERE ba.book_id = b.gutenberg_id
           ) AS authors,
           (
               SELECT f.url
               FROM book_format_entity f
               WHERE f.book_id = b.gutenberg_id AND f.mime_type = 'image/jpeg'
               LIMIT 1
           ) AS coverUrl,
           b.download_count AS downloadCount
        FROM book_table b
        ORDER BY COALESCE(b.download_count, 0) DESC
    """)
    fun getBooks() : Flow<List<BookListItem>>
}