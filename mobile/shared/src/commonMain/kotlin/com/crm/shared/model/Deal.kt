package com.crm.shared.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Deal(
    val id: Long = 0,
    val title: String = "",
    val value: Double = 0.0,
    val currency: String = "USD",
    val stage: String = "lead",
    @SerialName("contact_id") val contactId: Long? = null,
    val contact: Contact? = null,
    @SerialName("company_id") val companyId: Long? = null,
    val company: Company? = null,
    @SerialName("expected_close_date") val expectedCloseDate: String? = null,
    @SerialName("created_at") val createdAt: String = "",
    @SerialName("updated_at") val updatedAt: String = "",
)

object DealStages {
    const val LEAD = "lead"
    const val QUALIFIED = "qualified"
    const val PROPOSAL = "proposal"
    const val NEGOTIATION = "negotiation"
    const val WON = "won"
    const val LOST = "lost"

    val all = listOf(LEAD, QUALIFIED, PROPOSAL, NEGOTIATION, WON, LOST)
    val active = listOf(LEAD, QUALIFIED, PROPOSAL, NEGOTIATION)

    fun label(stage: String): String = stage.replaceFirstChar { it.uppercase() }
}
