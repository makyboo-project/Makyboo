package com.projekt.makyboo.tools

import org.w3c.dom.Element
import org.w3c.dom.NodeList
import java.io.InputStream
import javax.xml.parsers.DocumentBuilderFactory

internal const val NS_RDF = "http://www.w3.org/1999/02/22-rdf-syntax-ns#"
internal const val NS_PGTERMS = "http://www.gutenberg.org/2009/pgterms/"
internal const val NS_DCTERMS = "http://purl.org/dc/terms/"
internal const val NS_MARCREL = "http://id.loc.gov/vocabulary/relators/"

internal fun xmlDocumentFactory() : DocumentBuilderFactory =
    DocumentBuilderFactory.newInstance().apply {
        isNamespaceAware = true
        runCatching {
            setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false)
        }
    }

private fun NodeList.toElements() : List<Element> =
    (0 until length).mapNotNull { item(it) as? Element }

private fun Element.descendants(namespace : String, name : String) : List<Element> =
    getElementsByTagNameNS(namespace, name).toElements()

private fun Element.text() : String = textContent.replace(Regex("\\s+"), " ").trim()

private fun Element.rdfAbout() : String =
    getAttributeNS(NS_RDF, "about").ifEmpty { getAttribute("rdf:about") }

internal fun parseBook(stream : InputStream, factory: DocumentBuilderFactory) : BookRecord? {
    val document = factory.newDocumentBuilder().parse(stream)

    val ebook = document.getElementsByTagNameNS(NS_PGTERMS, "ebook").toElements().firstOrNull()
        ?: return null
    val bookId = ebook.rdfAbout().substringAfterLast('/').toIntOrNull() ?: return null

    val agents = document.getElementsByTagNameNS(NS_PGTERMS, "agent").toElements()
        .mapNotNull { agent ->
            val about = agent.rdfAbout()
            val name = agent.descendants(NS_PGTERMS, "name").firstOrNull()?.text().orEmpty()
            if (about.isEmpty() || name.isEmpty()) {
                null
            } else {
                about to PersonRecord(
                    name = name,
                    birthYear = agent.descendants(NS_PGTERMS, "birthdate").firstOrNull()?.text()?.toIntOrNull(),
                    deathYear = agent.descendants(NS_PGTERMS, "deathdate").firstOrNull()?.text()?.toIntOrNull(),
                )
            }
        }
        .toMap()

    fun personsFor(tags : List<Pair<String, String>>) : List<PersonRecord> =
        tags.flatMap { (namespace, name) ->
            document.getElementsByTagNameNS(namespace, name).toElements().mapNotNull { element ->
                val about = element.descendants(NS_PGTERMS, "agent").firstOrNull()?.rdfAbout()
                    ?: element.getAttributeNS(NS_RDF, "resource")
                agents[about]
            }
        }.distinctBy { it.name }

    fun valuesOf(namespace : String, name : String) : List<String> =
        document.getElementsByTagNameNS(namespace, name).toElements()
            .mapNotNull { element ->
                val value = element.descendants(NS_RDF, "value").firstOrNull() ?: element
                value.text().takeIf { it.isNotEmpty() }
            }
            .distinct()

    val rights = document.getElementsByTagNameNS(NS_DCTERMS, "rights").toElements()
        .firstOrNull()?.text().orEmpty()

    val formats = LinkedHashMap<String, String>()
    for (file in document.getElementsByTagNameNS(NS_PGTERMS, "file").toElements()) {
        val url = file.rdfAbout()
        val mime = file.descendants(NS_RDF, "value").firstOrNull()?.text().orEmpty()
        if (url.isNotEmpty() && mime.isNotEmpty() && mime !in formats) {
            formats[mime] = url
        }
    }

    return BookRecord(
        id = bookId,
        title = document.getElementsByTagNameNS(NS_DCTERMS, "title").toElements()
            .firstOrNull()?.text().orEmpty(),
        authors = personsFor(listOf(NS_DCTERMS to "creator")),
        editors = personsFor(listOf(NS_MARCREL to "edt")),
        translators = personsFor(listOf(NS_MARCREL to "trl")),
        subjects = valuesOf(NS_DCTERMS, "subject"),
        bookshelves = valuesOf(NS_PGTERMS, "bookshelf"),
        languages = valuesOf(NS_DCTERMS, "language"),
        copyright = if (rights.isEmpty()) null else !rights.contains("public domain", ignoreCase = true),
        mediaType = valuesOf(NS_DCTERMS, "type").firstOrNull(),
        downloadCount = document.getElementsByTagNameNS(NS_PGTERMS, "downloads").toElements()
            .firstOrNull()?.text()?.toIntOrNull(),
        formats = formats,
        summaries = document.getElementsByTagNameNS(NS_PGTERMS, "marc520").toElements()
            .map { it.text() }
            .filter { it.isNotEmpty() }
            .distinct(),
    )
}