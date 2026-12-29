package com.ambget.app

import android.app.Application
import androidx.room.Room
import com.ambget.app.data.local.AmbGetDatabase
import com.ambget.app.data.local.DatabaseSeeder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class AmbGetApplication : Application() {

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val database: AmbGetDatabase by lazy {
        Room.databaseBuilder(
            applicationContext,
            AmbGetDatabase::class.java,
            "ambget.db",
        ).build()
    }

    override fun onCreate() {
        super.onCreate()
        applicationScope.launch {
            DatabaseSeeder.seedIfEmpty(database)
        }
    }
}
