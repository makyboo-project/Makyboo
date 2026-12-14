package com.projekt.makyboo.tools

import java.io.File

internal fun extractDump(tarFile : File, extractedDir : File) {
    if (File(extractedDir, "cache/epub").isDirectory) {
        log("dump already extracted: ${extractedDir.absolutePath}")
        return
    }

    extractedDir.mkdirs()
    log("extracting to ${extractedDir.absolutePath} (this takes a few minutes)")

    val code = ProcessBuilder("tar", "-xjf", tarFile.absolutePath, "-C", extractedDir.absolutePath)
        .inheritIO()
        .start()
        .waitFor()

    check(code == 0) {
        "tar exited with code $code"
    }
}