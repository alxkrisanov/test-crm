package com.crm.shared.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Contact(
    val id: Long = 0,
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    @SerialName("company_id") val companyId: Long? = null,
    val company: Company? = null,
    val notes: String = "",
    @SerialName("created_at") val createdAt: String = "",
    @SerialName("updated_at") val updatedAt: String = "",
)
