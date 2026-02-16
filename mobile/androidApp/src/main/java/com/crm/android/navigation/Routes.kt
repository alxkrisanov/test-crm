package com.crm.android.navigation

object Routes {
    const val DASHBOARD = "dashboard"
    const val CONTACTS = "contacts"
    const val CONTACT_FORM = "contacts/form?id={id}"
    const val COMPANIES = "companies"
    const val COMPANY_FORM = "companies/form?id={id}"
    const val DEALS = "deals"
    const val DEAL_FORM = "deals/form?id={id}"
    const val TASKS = "tasks"
    const val TASK_FORM = "tasks/form?id={id}"

    fun contactForm(id: Long? = null) = "contacts/form?id=${id ?: ""}"
    fun companyForm(id: Long? = null) = "companies/form?id=${id ?: ""}"
    fun dealForm(id: Long? = null) = "deals/form?id=${id ?: ""}"
    fun taskForm(id: Long? = null) = "tasks/form?id=${id ?: ""}"
}
