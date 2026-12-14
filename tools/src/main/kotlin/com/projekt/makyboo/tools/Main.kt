package com.projekt.makyboo.tools

import kotlinx.serialization.json.Json
import java.io.File
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import javax.xml.parsers.DocumentBuilderFactory

fun main(args: Array<String>) {
    val options = CatalogOptions.parse(args)
    val layout = ProjectLayout.of(options)
    val factory = xmlDocumentFactory()

    if (options.singleId > 0) {
        printSingleBook(options.singleId, factory)
        return
    }

    downloadDump(layout.dumpFile, options.noDownload)
    extractDump(layout.dumpFile, layout.extractedDir)

    val bookDirs = File(layout.extractedDir, "cache/epub")
        .listFiles()
        ?.filter { it.isDirectory }
        .orEmpty()

    log("found ${bookDirs.size} book directories")

    val parsed = parseAllBooks(bookDirs, factory)
    log("parsed ${parsed.books.size} books, failed ${parsed.failed}")

    val selected = selectBooks(parsed.books, options.limit)
    val rawBytes = writeCatalog(selected, layout.catalogFile)

    printReport(selected, parsed, rawBytes, layout.catalogFile)
}

private fun printSingleBook(bookId: Int, factory: DocumentBuilderFactory) {
    val url = "https://www.gutenberg.org/cache/epub/$bookId/pg$bookId.rdf"
    log("fetching $url")

    val response = HttpClient.newHttpClient().send(
        HttpRequest.newBuilder(URI.create(url)).build(),
        HttpResponse.BodyHandlers.ofByteArray(),
    )
    check(response.statusCode() == 200) { "HTTP ${response.statusCode()}" }

    val book = checkNotNull(
        response.body().inputStream().use { parseBook(it, factory) }
    ) { "could not parse book $bookId" }

    val json = Json { prettyPrint = true; encodeDefaults = true }
    log(json.encodeToString(book))
}