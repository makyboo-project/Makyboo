package com.projekt.makyboo.tools

import kotlinx.serialization.json.Json
import java.io.File
import java.util.zip.GZIPOutputStream

internal fun writeCatalog(records: List<BookRecord>, outFile: File): Long {
    outFile.parentFile?.mkdirs()
    val json = Json { encodeDefaults = true }
    var raw = 0L

    outFile.outputStream().buffered().use { fileOut ->
        val gzip = object : GZIPOutputStream(fileOut, 1 shl 16) {
            init { def.setLevel(9) }
        }
        gzip.bufferedWriter(Charsets.UTF_8).use { writer ->
            for (record in records) {
                val line = json.encodeToString(record)
                raw += line.toByteArray(Charsets.UTF_8).size + 1
                writer.write(line)
                writer.write("\n")
            }
        }
    }

    return raw
}

internal fun printReport(
    selected: List<BookRecord>,
    parsed: ParseResult,
    rawBytes: Long,
    outFile: File,
) {
    log("")
    log("=== report ===")
    log(
        "books written : ${selected.size}" +
                if (parsed.books.size > selected.size) " (limit of ${parsed.books.size})" else ""
    )
    log("books failed  : ${parsed.failed}")
    log("people        : ${parsed.people.size}")
    log("subjects      : ${parsed.subjects.size}")
    log("bookshelves   : ${parsed.bookshelves.size}")
    log("raw jsonl     : ${megabytes(rawBytes)}")
    log("compressed    : ${megabytes(outFile.length())} -> ${outFile.absolutePath}")

    val sample = selected.firstOrNull { it.id == 1342 } ?: return
    log("")
    log("=== spot check: 1342 ===")
    log("title    : ${sample.title}")
    log("authors  : ${sample.authors.joinToString(" | ") { it.name }}")
    log("subjects : ${sample.subjects.size}")
    log("shelves  : ${sample.bookshelves.size}")
    log("formats  : ${sample.formats.size}")
    log("summary  : ${sample.summaries.size}")
    log("downloads: ${sample.downloadCount}")
    log("copyright: ${sample.copyright}")
}