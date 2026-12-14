package com.projekt.makyboo.tools

import java.io.File

internal data class ProjectLayout(
    val root : File,
    val cacheDir : File,
    val dumpFile : File,
    val extractedDir : File,
    val catalogFile : File
) {
    companion object {
        fun of(options: CatalogOptions) : ProjectLayout {
            val root = repoRoot()
            val cacheDir = File(root, ".cache/gutenberg")
            val extractedDir = File(cacheDir, "rdf")

            val dumpFile = options.dumpPath?.let(::File)
                ?: listOf(File(root, "assets/rdf-files.tar.bz2"), File(cacheDir, "rdf-files.tar.bz2"))
                    .firstOrNull { it.exists() }
                ?: File(cacheDir, "rdf-files.tar.bz2")

            val catalogFile = options.outputPath?.let(::File)
                ?: File(root, "app/src/main/assets/catalog.jsonl.gz")

            return ProjectLayout(root, cacheDir, dumpFile, extractedDir, catalogFile)
        }

        private fun repoRoot() : File {
            var dir = File(System.getProperty("user.dir")).absoluteFile
            while (dir.parentFile != null && !File(dir, "settings.gradle.kts").exists()) {
                dir = dir.parentFile
            }
            return dir
        }
    }
}

internal fun log(message : String) {
    println(message)
    System.out.flush()
}

internal fun megabytes(bytes : Long) : String = "%.1f MB".format(bytes / 1024.0 / 1024.0)