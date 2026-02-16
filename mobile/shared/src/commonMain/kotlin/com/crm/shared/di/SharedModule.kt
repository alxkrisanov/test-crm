package com.crm.shared.di

import com.crm.shared.api.CrmApiClient
import com.crm.shared.db.CrmDatabase
import com.crm.shared.db.DatabaseDriverFactory
import com.crm.shared.repository.*
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val sharedModule = module {
    single { CrmApiClient(get<String>()) } // baseUrl injected as String
    single { get<DatabaseDriverFactory>().createDriver() }
    single { CrmDatabase(get()) }
    singleOf(::CompanyRepository)
    singleOf(::ContactRepository)
    singleOf(::DealRepository)
    singleOf(::TaskRepository)
    singleOf(::DashboardRepository)
}
