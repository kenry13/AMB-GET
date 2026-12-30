package com.ambget.app

import android.app.Application
import com.ambget.app.data.local.DatabaseSeeder
import com.ambget.app.di.AppContainer
import com.ambget.app.di.DefaultAppContainer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class AmbGetApplication : Application() {

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
        applicationScope.launch {
            DatabaseSeeder.seedIfEmpty(container.database)
        }
    }
}
