package com.crm.android

import android.app.Application
import com.crm.android.di.appModule
import com.crm.shared.db.DatabaseDriverFactory
import com.crm.shared.di.sharedModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import org.koin.dsl.module

class CrmApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@CrmApplication)
            modules(
                module {
                    single<String> { "http://10.0.2.2:8080" } // Base URL for emulator
                    single { DatabaseDriverFactory(get()) }
                },
                sharedModule,
                appModule,
            )
        }
    }
}
