package com.crm.android.di

import com.crm.android.ui.companies.CompanyFormViewModel
import com.crm.android.ui.companies.CompanyListViewModel
import com.crm.android.ui.contacts.ContactFormViewModel
import com.crm.android.ui.contacts.ContactListViewModel
import com.crm.android.ui.dashboard.DashboardViewModel
import com.crm.android.ui.deals.DealFormViewModel
import com.crm.android.ui.deals.DealListViewModel
import com.crm.android.ui.tasks.TaskFormViewModel
import com.crm.android.ui.tasks.TaskListViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    viewModel { DashboardViewModel(get()) }
    viewModel { CompanyListViewModel(get()) }
    viewModel { params -> CompanyFormViewModel(get(), params.getOrNull()) }
    viewModel { ContactListViewModel(get()) }
    viewModel { params -> ContactFormViewModel(get(), get(), params.getOrNull()) }
    viewModel { DealListViewModel(get()) }
    viewModel { params -> DealFormViewModel(get(), get(), get(), params.getOrNull()) }
    viewModel { TaskListViewModel(get()) }
    viewModel { params -> TaskFormViewModel(get(), get(), get(), params.getOrNull()) }
}
