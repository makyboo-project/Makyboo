package com.projekt.makyboo.data.import

sealed interface ImportStatus {

    data object Idle : ImportStatus

    data class Completed(val count : Int): ImportStatus

    data class Failed(val error : String?) : ImportStatus

    data class Running(val done : Int, val total : Int) : ImportStatus {
        val fraction: Float
            get() = if (total > 0) (done.toFloat() / total).coerceIn(0f, 1f) else 0f
    }
}