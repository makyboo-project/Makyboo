package com.projekt.makyboo.data.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Transaction
import com.projekt.makyboo.data.entity.SavedBookEntity
import com.projekt.makyboo.data.model.BookDetails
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
    @Query("""
        SELECT b.* FROM book_table b
        WHERE :query=''
        OR b.title LIKE '%'||:query||'%'
        OR EXISTS (
            SELECT 1 FROM book_author_table ba JOIN person_table p ON p.id=ba.person_id
            WHERE ba.book_id=b.gutenberg_id AND p.name LIKE '%'||:query||'%'
        )
        ORDER BY COALESCE(
        b.download_count,0
        )
    """)
    fun getBooks(query: String) : Flow<List<BookWithDetails>>

    @Transaction
    @Query("""
        SELECT * FROM book_table
        WHERE gutenberg_id=:bookID
    """)
    fun getBooksDetails(bookID: Int) : Flow<List<BookDetails>>
}