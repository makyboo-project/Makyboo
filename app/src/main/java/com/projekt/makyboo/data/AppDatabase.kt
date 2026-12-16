package com.projekt.makyboo.data

import androidx.room3.Database
import androidx.room3.RoomDatabase
import com.projekt.makyboo.data.dao.BookDao
import com.projekt.makyboo.data.dao.CatalogDao
import com.projekt.makyboo.data.entity.BookAuthorEntity
import com.projekt.makyboo.data.entity.BookEditorEntity
import com.projekt.makyboo.data.entity.BookEntity
import com.projekt.makyboo.data.entity.BookFormatEntity
import com.projekt.makyboo.data.entity.BookLanguageEntity
import com.projekt.makyboo.data.entity.BookShelfEntity
import com.projekt.makyboo.data.entity.BookSubjectEntity
import com.projekt.makyboo.data.entity.BookSummaryEntity
import com.projekt.makyboo.data.entity.BookTranslatorEntity
import com.projekt.makyboo.data.entity.PersonEntity
import com.projekt.makyboo.data.entity.SavedBookEntity

@Database(
    version = 2,
    entities = [
        BookAuthorEntity::class,
        BookEntity::class,
        BookLanguageEntity::class,
        PersonEntity::class,
        BookFormatEntity::class,
        BookSummaryEntity::class,
        BookEditorEntity::class,
        BookTranslatorEntity::class,
        BookSubjectEntity::class,
        BookShelfEntity::class,
        SavedBookEntity::class
    ],
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun bookDao() : BookDao
    abstract fun catalogDao() : CatalogDao
}