package com.example.homeworkhelpapp

import android.content.Context
import androidx.compose.runtime.mutableStateListOf
import com.example.homeworkhelpapp.data.AppDatabase
import com.example.homeworkhelpapp.data.AssignmentDao
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

object AssignmentRepository {

    private val _assignments = mutableStateListOf<Assignment>()
    val assignments: List<Assignment> get() = _assignments

    private lateinit var dao: AssignmentDao
    private var initialized = false

    fun init(context: Context) {
        if (initialized) return
        initialized = true

        val db = AppDatabase.getDatabase(context)
        dao = db.assignmentDao()

        // Listen for changes in DB and keep Compose list in sync
        CoroutineScope(Dispatchers.IO).launch {
            dao.getAllAssignments().collectLatest { entities ->
                val domainList = entities.map { it.toDomain() }
                CoroutineScope(Dispatchers.Main).launch {
                    _assignments.clear()
                    _assignments.addAll(domainList)
                }
            }
        }
    }

    fun add(assignment: Assignment) {
        CoroutineScope(Dispatchers.IO).launch {
            dao.insert(assignment.toEntity())
        }
    }

    fun clear() {
        CoroutineScope(Dispatchers.IO).launch {
            dao.deleteAll()
        }
    }

    fun update(assignment: Assignment) {
        CoroutineScope(Dispatchers.IO).launch {
            dao.update(assignment.toEntity())
        }
    }

    fun getById(id: Long): Assignment? {
        return _assignments.firstOrNull { it.id == id }
    }

    fun delete(assignment: Assignment) {
        CoroutineScope(Dispatchers.IO).launch {
            dao.delete(assignment.toEntity())
        }
    }
}
