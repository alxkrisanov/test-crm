package com.crm.shared.repository

import com.crm.shared.api.CrmApiClient
import com.crm.shared.db.CrmDatabase
import com.crm.shared.model.Company
import com.crm.shared.model.Contact
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.datetime.Clock
import kotlinx.serialization.json.Json

private val json = Json { ignoreUnknownKeys = true }

class ContactRepository(
    private val api: CrmApiClient,
    private val db: CrmDatabase,
) {
    fun getContacts(): Flow<List<Contact>> = flow {
        val cached = db.contactQueries.selectAll().executeAsList().map { it.toContact() }
        if (cached.isNotEmpty()) emit(cached)

        try {
            val remote = api.getContacts()
            val now = Clock.System.now().toEpochMilliseconds()
            db.contactQueries.deleteAll()
            remote.forEach { c -> cacheContact(c, now) }
            emit(remote)
        } catch (e: Exception) {
            if (cached.isEmpty()) throw e
        }
    }

    suspend fun getContact(id: Long): Contact = api.getContact(id)

    suspend fun create(contact: Contact): Contact {
        val created = api.createContact(contact)
        cacheContact(created)
        return created
    }

    suspend fun update(id: Long, contact: Contact): Contact {
        val updated = api.updateContact(id, contact)
        cacheContact(updated)
        return updated
    }

    suspend fun delete(id: Long) {
        api.deleteContact(id)
        db.contactQueries.deleteById(id)
    }

    private fun cacheContact(c: Contact, now: Long = Clock.System.now().toEpochMilliseconds()) {
        db.contactQueries.insertOrReplace(
            c.id, c.name, c.email, c.phone, c.companyId,
            c.company?.let { json.encodeToString(Company.serializer(), it) },
            c.notes, c.createdAt, c.updatedAt, now
        )
    }
}

private fun com.crm.shared.db.ContactEntity.toContact() = Contact(
    id = id, name = name, email = email, phone = phone,
    companyId = company_id, notes = notes,
    company = company_json?.let {
        try { json.decodeFromString(Company.serializer(), it) } catch (_: Exception) { null }
    },
    createdAt = created_at, updatedAt = updated_at,
)
