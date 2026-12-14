package com.projekt.makyboo.data.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Transaction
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

@Dao
abstract class CatalogDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    abstract suspend fun insertBooks(books : List<BookEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    abstract suspend fun insertPersons(persons : List<PersonEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    abstract suspend fun insertAuthors(authors : List<BookAuthorEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    abstract suspend fun insertEditors(editors : List<BookEditorEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    abstract suspend fun insertFormats(formats : List<BookFormatEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    abstract suspend fun insertLanguages(languages : List<BookLanguageEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    abstract suspend fun insertShelfs(shelfs : List<BookShelfEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    abstract suspend fun insertSubjects(subjects : List<BookSubjectEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    abstract suspend fun insertSummaries(summaries : List<BookSummaryEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    abstract suspend fun insertTranslators(translators : List<BookTranslatorEntity>)

    @Transaction
    open suspend fun insertBatch(
        books : List<BookEntity>,
        persons : List<PersonEntity>,
        authors : List<BookAuthorEntity>,
        editors : List<BookEditorEntity>,
        formats : List<BookFormatEntity>,
        languages : List<BookLanguageEntity>,
        shelfs : List<BookShelfEntity>,
        subjects : List<BookSubjectEntity>,
        summaries : List<BookSummaryEntity>,
        translators : List<BookTranslatorEntity>
    ) {
        insertBooks(books)
        insertPersons(persons)
        insertAuthors(authors)
        insertEditors(editors)
        insertFormats(formats)
        insertLanguages(languages)
        insertShelfs(shelfs)
        insertSubjects(subjects)
        insertSummaries(summaries)
        insertTranslators(translators)
    }

}