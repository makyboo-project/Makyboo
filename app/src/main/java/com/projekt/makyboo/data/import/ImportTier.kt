package com.projekt.makyboo.data.import

enum class ImportTier(val limit : Int, val expected : Int) {
    SMALL(limit = 1_000, expected = 1_000),
    MEDIUM(limit = 10_000, expected = 10_000),
    FULL(limit = 0, expected = 79_828)
}