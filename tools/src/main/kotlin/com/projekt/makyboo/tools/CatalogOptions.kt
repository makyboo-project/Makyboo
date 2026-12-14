package com.projekt.makyboo.tools

internal data class CatalogOptions(
    val limit : Int,
    val singleId : Int,
    val noDownload : Boolean,
    val dumpPath : String?,
    val outputPath : String?
) {
    companion object {
        fun parse(args : Array<String>) : CatalogOptions {
            fun value(name : String) : String? {
                val index = args.indexOf("--$name")
                return if (index >= 0 && index + 1 < args.size) args[index + 1] else null
            }

            return CatalogOptions(
                limit = value("limit")?.toIntOrNull() ?: 0,
                singleId = value("singleId")?.toIntOrNull() ?: 0,
                noDownload = args.contains("--no-download"),
                dumpPath = value("dump"),
                outputPath = value("out"),
            )
        }
    }
}
