package com.crm.shared.repository

import com.crm.shared.api.CrmApiClient
import com.crm.shared.model.DashboardStats

class DashboardRepository(private val api: CrmApiClient) {
    suspend fun getStats(): DashboardStats = api.getDashboardStats()
}
