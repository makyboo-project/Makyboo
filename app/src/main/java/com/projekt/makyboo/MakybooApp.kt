package com.projekt.makyboo

import android.app.Application
import android.util.Log
import com.projekt.makyboo.data.import.CatalogImporter
import kotlinx.coroutines.launch

class MakybooApp : Application() {

    lateinit var container : AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        container.applicationScope.launch {
            val start = System.currentTimeMillis()
            try {
                val before = container.database.bookDao().count()
                Log.i(TAG, "books before=$before")

                CatalogImporter(this@MakybooApp, container.database)
                    .import(limit = 100) { done, total ->
                        if (done % 500 == 0) Log.i(TAG, "import $done/$total")
                    }

                val after = container.database.bookDao().count()
                Log.i(TAG, "books after=$after in ${System.currentTimeMillis() - start}")
            } catch (e : Exception) {
                Log.e(TAG, "import failed", e)
            }
        }
    }

    private companion object {
        const val TAG = "MakybooDB"
    }
}