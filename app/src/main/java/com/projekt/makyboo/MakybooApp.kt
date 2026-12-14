package com.projekt.makyboo

import android.app.Application
import android.util.Log
import kotlinx.coroutines.launch

class MakybooApp : Application() {

    lateinit var container : AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        container.applicationScope.launch {
            try {
                val count = container.database.bookDao().count()
                Log.i(TAG, "books=$count")
            } catch (e : Exception) {
                Log.e(TAG, "Failed to open database", e)
            }
        }
    }

    private companion object {
        const val TAG = "MakybooDB"
    }
}