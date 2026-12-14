package com.projekt.makyboo.data.import

internal object PersonIds {
    fun of(name : String) : Long {
        var hash = -3750763034362895579L
        for (byte in name.lowercase().toByteArray(Charsets.UTF_8)) {
            hash = hash xor byte.toLong()
            hash *= 1099511628211L
        }
        val positive = hash and Long.MAX_VALUE
        return if (positive == 0L) 1L else positive
    }
}