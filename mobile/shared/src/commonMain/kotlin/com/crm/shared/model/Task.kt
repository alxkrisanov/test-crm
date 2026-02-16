package com.crm.shared.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Task(
    val id: Long = 0,
    val title: String = "",
    val description: String = "",
    @SerialName("due_date") val dueDate: String? = null,
    val completed: Boolean = false,
    @SerialName("deal_id") val dealId: Long? = null,
    val deal: Deal? = null,
    @SerialName("contact_id") val contactId: Long? = null,
    val contact: Contact? = null,
    @SerialName("created_at") val createdAt: String = "",
    @SerialName("updated_at") val updatedAt: String = "",
)
