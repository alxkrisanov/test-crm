package com.crm.shared.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DashboardStats(
    @SerialName("total_contacts") val totalContacts: Int = 0,
    @SerialName("total_companies") val totalCompanies: Int = 0,
    @SerialName("total_deals") val totalDeals: Int = 0,
    @SerialName("total_tasks") val totalTasks: Int = 0,
    @SerialName("open_tasks") val openTasks: Int = 0,
    @SerialName("total_deal_value") val totalDealValue: Double = 0.0,
    @SerialName("deals_by_stage") val dealsByStage: List<DealsByStage> = emptyList(),
)

@Serializable
data class DealsByStage(
    val stage: String,
    val count: Int,
    val value: Double,
)
