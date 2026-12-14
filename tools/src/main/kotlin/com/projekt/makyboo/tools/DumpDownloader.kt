package com.projekt.makyboo.tools

import java.io.File
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.time.Duration

private const val BUFFER_SIZE = 1 shl 16
private const val MARK_STEP = 10L * 1024 * 1024

internal const val DUMP_SIZE = 126_928_584L
internal const val DUMP_URL = "https://www.gutenberg.org/cache/epub/feeds/rdf-files.tar.bz2"

internal fun downloadDump(tarFile : File, noDownload : Boolean) {
    val have = if (tarFile.exists()) tarFile.length() else 0L
    if (have >= DUMP_SIZE) {
        log("dump already present: ${tarFile.absolutePath} (${megabytes(have)})")
        return
    }

    if (noDownload) {
        error("missing dump at ${tarFile.absolutePath}; download it from $DUMP_URL")
    }

    tarFile.parentFile?.mkdirs()
    log(
        if (have > 0) "resuming download at ${megabytes(have)} of ${megabytes(DUMP_SIZE)}"
        else "downloading ${megabytes(DUMP_SIZE)} from $DUMP_URL"
    )

    val client = HttpClient.newBuilder()
        .connectTimeout(Duration.ofMinutes(2))
        .followRedirects(HttpClient.Redirect.NORMAL)
        .build()

    val builder = HttpRequest.newBuilder(URI.create(DUMP_URL)).timeout(Duration.ofMinutes(30))
    if (have > 0) builder.header("Range", "bytes=$have-")

    val response = client.send(builder.build(), HttpResponse.BodyHandlers.ofInputStream())
    check(response.statusCode() == 200 || response.statusCode() == 206) {
        "download failed: HTTP ${response.statusCode()}"
    }

    val resuming = response.statusCode() == 206 && have > 0
    var written = if (resuming) have else 0L
    var nextMark = (written / MARK_STEP + 1) * MARK_STEP

    response.body().use { input ->
        tarFile.outputStream().buffered().use { output ->
            val buffer = ByteArray(BUFFER_SIZE)
            while (true) {
                val read = input.read(buffer)
                if (read < 0) break
                output.write(buffer, 0, read)
                written += read
                if (written >= nextMark) {
                    log(" ${megabytes(written)} / ${megabytes(DUMP_SIZE)}")
                    nextMark += MARK_STEP
                }
            }
        }
    }

    check(tarFile.length() >= DUMP_SIZE) {
        "download incomplete: ${tarFile.length()} of $DUMP_SIZE bytes, run again to resume"
    }
    log("downloaded ${megabytes(tarFile.length())}")
}