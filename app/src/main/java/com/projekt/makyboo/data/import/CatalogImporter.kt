package com.projekt.makyboo.data.import

import android.content.Context
import com.projekt.makyboo.data.AppDatabase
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
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.serialization.json.Json
import java.io.BufferedReader
import java.util.zip.GZIPInputStream

class CatalogImporter(
    private val context : Context,
    private val db : AppDatabase
) {
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun import(
        limit : Int = 0,
        onProgress : suspend (done : Int, total : Int) -> Unit = { _, _ -> }
    ) {
        var done = 0
        val total = if (limit > 0) limit else countLines()
        val batch = ArrayList<CatalogBookDto>(BATCH_SIZE)

        openCatalog().use { reader ->
            while (true) {
                currentCoroutineContext().ensureActive()
                val line = reader.readLine() ?: break
                if (line.isBlank()) continue

                val book = runCatching { json.decodeFromString<CatalogBookDto>(line) }.getOrNull()
                    ?: continue

                batch.add(book)
                done++

                if (batch.size >= BATCH_SIZE) {
                    flush(batch)
                    batch.clear()
                    onProgress(done, total)
                }

                if (limit in 1..done) break
            }
        }

        if (batch.isNotEmpty()) {
            flush(batch)
            onProgress(done, total)
        }
    }

    private suspend fun flush(batch : List<CatalogBookDto>) {
        val books = ArrayList<BookEntity>(batch.size)
        val persons = LinkedHashMap<Long, PersonEntity>()
        val authors = ArrayList<BookAuthorEntity>()
        val editors = ArrayList<BookEditorEntity>()
        val translators = ArrayList<BookTranslatorEntity>()
        val languages = ArrayList<BookLanguageEntity>()
        val subjects = ArrayList<BookSubjectEntity>()
        val shelves = ArrayList<BookShelfEntity>()
        val formats = ArrayList<BookFormatEntity>()
        val summaries = ArrayList<BookSummaryEntity>()

        for (book in batch) {
            books.add(
                BookEntity(
                    gutenbergId = book.id,
                    title = book.title,
                    downloadCount = book.downloadCount,
                    copyright = book.copyright,
                    mediaType = book.mediaType
                )
            )

            for ((name, birthYear, deathYear) in book.authors.distinctBy { it.name }) {
                val personId = PersonIds.of(name)
                persons.getOrPut(personId) {
                    PersonEntity(
                        id = personId,
                        name = name,
                        birthYear = birthYear,
                        deathYear = deathYear
                    )
                }
                authors.add(BookAuthorEntity(bookId = book.id, personId = personId))
            }

            for ((name, birthYear, deathYear) in book.editors.distinctBy { it.name }) {
                val personId = PersonIds.of(name)
                persons.getOrPut(personId) {
                    PersonEntity(
                        id = personId,
                        name = name,
                        birthYear = birthYear,
                        deathYear = deathYear
                    )
                }
                editors.add(BookEditorEntity(bookId = book.id, personId = personId))
            }

            for ((name, birthYear, deathYear) in book.translators.distinctBy { it.name }) {
                val personId = PersonIds.of(name)
                persons.getOrPut(personId) {
                    PersonEntity(
                        id = personId,
                        name = name,
                        birthYear = birthYear,
                        deathYear = deathYear
                    )
                }
                translators.add(BookTranslatorEntity(bookId = book.id, personId = personId))
            }

            book.languages.distinct().forEach {
                languages.add(BookLanguageEntity(bookId = book.id, code = it))
            }

            book.subjects.distinct().forEach {
                subjects.add(BookSubjectEntity(bookId = book.id, name = it))
            }

            book.bookshelves.distinct().forEach {
                shelves.add(BookShelfEntity(bookId = book.id, name = it))
            }

            book.formats.forEach { (mimeType, url) ->
                formats.add(BookFormatEntity(bookId = book.id, mimeType = mimeType, url = url))
            }

            book.summaries.distinct().forEach {
                summaries.add(BookSummaryEntity(bookId = book.id, text = it))
            }
        }

        db.catalogDao().insertBatch(
            books = books,
            authors = authors,
            persons = persons.values.toList(),
            shelfs = shelves,
            formats = formats,
            translators = translators,
            subjects = subjects,
            editors = editors,
            languages = languages,
            summaries = summaries
        )
    }

    private fun openCatalog() : BufferedReader =
        GZIPInputStream(context.assets.open(ASSET_NAME)).bufferedReader(Charsets.UTF_8)

    private fun countLines() : Int {
        var count = 0
        openCatalog().use { reader ->
            val buffer = CharArray(BUFFER_SIZE)
            while (true) {
                val read = reader.read(buffer)
                if (read < 0) break
                for (index in 0 until read) {
                    if (buffer[index] == '\n') count++
                }
            }
        }

        return count
    }

    private companion object {
        const val ASSET_NAME = "catalog.jsonl.gzip"
        const val BATCH_SIZE = 500
        const val BUFFER_SIZE = 1 shl 16
    }
}