package com.projekt.makyboo

import android.app.Application
import android.util.Log
import com.projekt.makyboo.data.import.CatalogImporter
import com.projekt.makyboo.data.import.ImportNotifications
import com.projekt.makyboo.data.import.ImportTier
import kotlinx.coroutines.launch

class MakybooApp : Application() {

    lateinit var container : AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        ImportNotifications.createChannel(this)

        if (!container.importManager.isImported) {
            container.importManager.start(ImportTier.SMALL)
        }
    }

    private companion object {
        const val TAG = "MakybooDB"
    }
}