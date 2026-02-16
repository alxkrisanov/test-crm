package com.crm.shared.repository

import com.crm.shared.api.CrmApiClient
import com.crm.shared.db.CrmDatabase
import com.crm.shared.model.Company
import com.crm.shared.model.Contact
import com.crm.shared.model.Deal
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.datetime.Clock
import kotlinx.serialization.json.Json

private val json = Json { ignoreUnknownKeys = true }

class DealRepository(
    private val api: CrmApiClient,
    private val db: CrmDatabase,
) {
    fun getDeals(): Flow<List<Deal>> = flow {
        val cached = db.dealQueries.selectAll().executeAsList().map { it.toDeal() }
        if (cached.isNotEmpty()) emit(cached)

        try {
            val remote = api.getDeals()
            val now = Clock.System.now().toEpochMilliseconds()
            db.dealQueries.deleteAll()
            remote.forEach { d -> cacheDeal(d, now) }
            emit(remote)
        } catch (e: Exception) {
            if (cached.isEmpty()) throw e
        }
    }

    suspend fun getDeal(id: Long): Deal = api.getDeal(id)

    suspend fun create(deal: Deal): Deal {
        val created = api.createDeal(deal)
        cacheDeal(created)
        return created
    }

    suspend fun update(id: Long, deal: Deal): Deal {
        val updated = api.updateDeal(id, deal)
        cacheDeal(updated)
        return updated
    }

    suspend fun delete(id: Long) {
        api.deleteDeal(id)
        db.dealQueries.deleteById(id)
    }

    private fun cacheDeal(d: Deal, now: Long = Clock.System.now().toEpochMilliseconds()) {
        db.dealQueries.insertOrReplace(
            d.id, d.title, d.value, d.currency, d.stage,
            d.contactId,
            d.contact?.let { json.encodeToString(Contact.serializer(), it) },
            d.companyId,
            d.company?.let { json.encodeToString(Company.serializer(), it) },
            d.expectedCloseDate, d.createdAt, d.updatedAt, now
        )
    }
}

private fun com.crm.shared.db.DealEntity.toDeal() = Deal(
    id = id, title = title, value = value_, currency = currency, stage = stage,
    contactId = contact_id,
    contact = contact_json?.let {
        try { json.decodeFromString(Contact.serializer(), it) } catch (_: Exception) { null }
    },
    companyId = company_id,
    company = company_json?.let {
        try { json.decodeFromString(Company.serializer(), it) } catch (_: Exception) { null }
    },
    expectedCloseDate = expected_close_date,
    createdAt = created_at, updatedAt = updated_at,
)
