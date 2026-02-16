package com.crm.shared.api

object ApiRoutes {
    const val COMPANIES = "/api/companies"
    const val CONTACTS = "/api/contacts"
    const val DEALS = "/api/deals"
    const val TASKS = "/api/tasks"
    const val DASHBOARD_STATS = "/api/dashboard/stats"

    fun company(id: Long) = "$COMPANIES/$id"
    fun contact(id: Long) = "$CONTACTS/$id"
    fun deal(id: Long) = "$DEALS/$id"
    fun task(id: Long) = "$TASKS/$id"
}
