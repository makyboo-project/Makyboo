package com.projekt.makyboo

import android.content.Context
import androidx.room3.Room
import com.projekt.makyboo.data.AppDatabase
import com.projekt.makyboo.data.import.CatalogImportManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

class AppContainer(context : Context) {

    private val appContext = context.applicationContext

    val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val importManager : CatalogImportManager by lazy {
        CatalogImportManager(appContext, applicationScope)
    }

    val database: AppDatabase by lazy {
        Room.databaseBuilder(
            appContext,
            AppDatabase::class.java,
            "makyboo.db"
        ).build()
    }

}