package com.projekt.makyboo.tools

import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

internal data class ParseResult(
    val books: List<BookRecord>,
    val failed: Int,
    val people: Set<String>,
    val subjects: Set<String>,
    val bookshelves: Set<String>,
)

internal fun parseAllBooks(bookDirs: List<File>, factory: DocumentBuilderFactory): ParseResult {
    val books = ArrayList<BookRecord>(bookDirs.size)
    val people = HashSet<String>()
    val subjects = HashSet<String>()
    val bookshelves = HashSet<String>()
    var failed = 0

    for (dir in bookDirs) {
        val rdfFiles = dir.listFiles { file -> file.extension == "rdf" }.orEmpty()
        for (rdfFile in rdfFiles) {
            val record = runCatching { rdfFile.inputStream().use { parseBook(it, factory) } }.getOrNull()
            if (record == null) {
                failed++
                continue
            }

            record.authors.forEach { people.add(it.name) }
            record.editors.forEach { people.add(it.name) }
            record.translators.forEach { people.add(it.name) }
            subjects.addAll(record.subjects)
            bookshelves.addAll(record.bookshelves)
            books.add(record)

            if (books.size % 5000 == 0) log("  parsed ${books.size}")
        }
    }

    return ParseResult(books, failed, people, subjects, bookshelves)
}

internal fun selectBooks(books: List<BookRecord>, limit: Int): List<BookRecord> {
    val sorted = books.sortedWith(
        compareByDescending<BookRecord> { it.downloadCount ?: -1 }.thenBy { it.id }
    )
    return if (limit > 0) sorted.take(limit) else sorted
}