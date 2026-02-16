package com.crm.shared.api

import com.crm.shared.model.*
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json

class CrmApiClient(private val baseUrl: String) {

    val httpClient = HttpClient {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                isLenient = true
            })
        }
    }

    // Companies
    suspend fun getCompanies(): List<Company> =
        httpClient.get("$baseUrl${ApiRoutes.COMPANIES}").body()

    suspend fun getCompany(id: Long): Company =
        httpClient.get("$baseUrl${ApiRoutes.company(id)}").body()

    suspend fun createCompany(company: Company): Company =
        httpClient.post("$baseUrl${ApiRoutes.COMPANIES}") {
            contentType(ContentType.Application.Json)
            setBody(company)
        }.body()

    suspend fun updateCompany(id: Long, company: Company): Company =
        httpClient.put("$baseUrl${ApiRoutes.company(id)}") {
            contentType(ContentType.Application.Json)
            setBody(company)
        }.body()

    suspend fun deleteCompany(id: Long) {
        httpClient.delete("$baseUrl${ApiRoutes.company(id)}")
    }

    // Contacts
    suspend fun getContacts(): List<Contact> =
        httpClient.get("$baseUrl${ApiRoutes.CONTACTS}").body()

    suspend fun getContact(id: Long): Contact =
        httpClient.get("$baseUrl${ApiRoutes.contact(id)}").body()

    suspend fun createContact(contact: Contact): Contact =
        httpClient.post("$baseUrl${ApiRoutes.CONTACTS}") {
            contentType(ContentType.Application.Json)
            setBody(contact)
        }.body()

    suspend fun updateContact(id: Long, contact: Contact): Contact =
        httpClient.put("$baseUrl${ApiRoutes.contact(id)}") {
            contentType(ContentType.Application.Json)
            setBody(contact)
        }.body()

    suspend fun deleteContact(id: Long) {
        httpClient.delete("$baseUrl${ApiRoutes.contact(id)}")
    }

    // Deals
    suspend fun getDeals(): List<Deal> =
        httpClient.get("$baseUrl${ApiRoutes.DEALS}").body()

    suspend fun getDeal(id: Long): Deal =
        httpClient.get("$baseUrl${ApiRoutes.deal(id)}").body()

    suspend fun createDeal(deal: Deal): Deal =
        httpClient.post("$baseUrl${ApiRoutes.DEALS}") {
            contentType(ContentType.Application.Json)
            setBody(deal)
        }.body()

    suspend fun updateDeal(id: Long, deal: Deal): Deal =
        httpClient.put("$baseUrl${ApiRoutes.deal(id)}") {
            contentType(ContentType.Application.Json)
            setBody(deal)
        }.body()

    suspend fun deleteDeal(id: Long) {
        httpClient.delete("$baseUrl${ApiRoutes.deal(id)}")
    }

    // Tasks
    suspend fun getTasks(): List<Task> =
        httpClient.get("$baseUrl${ApiRoutes.TASKS}").body()

    suspend fun getTask(id: Long): Task =
        httpClient.get("$baseUrl${ApiRoutes.task(id)}").body()

    suspend fun createTask(task: Task): Task =
        httpClient.post("$baseUrl${ApiRoutes.TASKS}") {
            contentType(ContentType.Application.Json)
            setBody(task)
        }.body()

    suspend fun updateTask(id: Long, task: Task): Task =
        httpClient.put("$baseUrl${ApiRoutes.task(id)}") {
            contentType(ContentType.Application.Json)
            setBody(task)
        }.body()

    suspend fun deleteTask(id: Long) {
        httpClient.delete("$baseUrl${ApiRoutes.task(id)}")
    }

    // Dashboard
    suspend fun getDashboardStats(): DashboardStats =
        httpClient.get("$baseUrl${ApiRoutes.DASHBOARD_STATS}").body()
}
