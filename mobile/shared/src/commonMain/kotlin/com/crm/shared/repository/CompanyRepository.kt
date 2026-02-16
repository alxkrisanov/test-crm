package com.crm.shared.repository

import com.crm.shared.api.CrmApiClient
import com.crm.shared.db.CrmDatabase
import com.crm.shared.model.Company
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.datetime.Clock

class CompanyRepository(
    private val api: CrmApiClient,
    private val db: CrmDatabase,
) {
    fun getCompanies(): Flow<List<Company>> = flow {
        // Emit cached first
        val cached = db.companyQueries.selectAll().executeAsList().map { it.toCompany() }
        if (cached.isNotEmpty()) emit(cached)

        // Fetch from network
        try {
            val remote = api.getCompanies()
            val now = Clock.System.now().toEpochMilliseconds()
            db.companyQueries.deleteAll()
            remote.forEach { c ->
                db.companyQueries.insertOrReplace(
                    c.id, c.name, c.domain, c.industry, c.address,
                    c.createdAt, c.updatedAt, now
                )
            }
            emit(remote)
        } catch (e: Exception) {
            if (cached.isEmpty()) throw e
        }
    }

    suspend fun getCompany(id: Long): Company = api.getCompany(id)

    suspend fun create(company: Company): Company {
        val created = api.createCompany(company)
        cacheCompany(created)
        return created
    }

    suspend fun update(id: Long, company: Company): Company {
        val updated = api.updateCompany(id, company)
        cacheCompany(updated)
        return updated
    }

    suspend fun delete(id: Long) {
        api.deleteCompany(id)
        db.companyQueries.deleteById(id)
    }

    private fun cacheCompany(c: Company) {
        val now = Clock.System.now().toEpochMilliseconds()
        db.companyQueries.insertOrReplace(
            c.id, c.name, c.domain, c.industry, c.address,
            c.createdAt, c.updatedAt, now
        )
    }
}

private fun com.crm.shared.db.CompanyEntity.toCompany() = Company(
    id = id, name = name, domain = domain, industry = industry,
    address = address, createdAt = created_at, updatedAt = updated_at,
)
