package com.crm.shared.repository

import com.crm.shared.api.CrmApiClient
import com.crm.shared.db.CrmDatabase
import com.crm.shared.model.Contact
import com.crm.shared.model.Deal
import com.crm.shared.model.Task
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.datetime.Clock
import kotlinx.serialization.json.Json

private val json = Json { ignoreUnknownKeys = true }

class TaskRepository(
    private val api: CrmApiClient,
    private val db: CrmDatabase,
) {
    fun getTasks(): Flow<List<Task>> = flow {
        val cached = db.taskQueries.selectAll().executeAsList().map { it.toTask() }
        if (cached.isNotEmpty()) emit(cached)

        try {
            val remote = api.getTasks()
            val now = Clock.System.now().toEpochMilliseconds()
            db.taskQueries.deleteAll()
            remote.forEach { t -> cacheTask(t, now) }
            emit(remote)
        } catch (e: Exception) {
            if (cached.isEmpty()) throw e
        }
    }

    suspend fun getTask(id: Long): Task = api.getTask(id)

    suspend fun create(task: Task): Task {
        val created = api.createTask(task)
        cacheTask(created)
        return created
    }

    suspend fun update(id: Long, task: Task): Task {
        val updated = api.updateTask(id, task)
        cacheTask(updated)
        return updated
    }

    suspend fun delete(id: Long) {
        api.deleteTask(id)
        db.taskQueries.deleteById(id)
    }

    private fun cacheTask(t: Task, now: Long = Clock.System.now().toEpochMilliseconds()) {
        db.taskQueries.insertOrReplace(
            t.id, t.title, t.description, t.dueDate,
            if (t.completed) 1L else 0L,
            t.dealId,
            t.deal?.let { json.encodeToString(Deal.serializer(), it) },
            t.contactId,
            t.contact?.let { json.encodeToString(Contact.serializer(), it) },
            t.createdAt, t.updatedAt, now
        )
    }
}

private fun com.crm.shared.db.TaskEntity.toTask() = Task(
    id = id, title = title, description = description,
    dueDate = due_date, completed = completed != 0L,
    dealId = deal_id,
    deal = deal_json?.let {
        try { json.decodeFromString(Deal.serializer(), it) } catch (_: Exception) { null }
    },
    contactId = contact_id,
    contact = contact_json?.let {
        try { json.decodeFromString(Contact.serializer(), it) } catch (_: Exception) { null }
    },
    createdAt = created_at, updatedAt = updated_at,
)
