package com.projekt.makyboo.data.dao

import androidx.room3.Dao
import androidx.room3.Query

@Dao
interface BookDao {

    @Query("SELECT COUNT(*) FROM book_table")
    suspend fun count() : Long

}