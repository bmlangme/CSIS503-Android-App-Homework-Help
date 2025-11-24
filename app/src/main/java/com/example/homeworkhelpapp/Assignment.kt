package com.example.homeworkhelpapp

import com.example.homeworkhelpapp.data.ActionStepEntity
import com.example.homeworkhelpapp.data.AssignmentEntity
import java.time.LocalDate

// Per-action info with its own due date
data class ActionStep(
    val name: String,
    val dueDate: LocalDate
)

// Assignment used by UI and repository
data class Assignment(
    val id: Long = 0L, // Room auto-generates
    val name: String,
    val type: String,
    val dueDate: LocalDate,          // overall assignment due date
    val actions: List<ActionStep>,   // each with its own date
    val color: String,
    val urgency: Int,
    val isCompleted: Boolean = false
)

// ---------- Mapping between domain and DB (entity) ----------

fun ActionStep.toEntity(): ActionStepEntity =
    ActionStepEntity(
        name = this.name,
        dueDateEpochDay = this.dueDate.toEpochDay()
    )

fun ActionStepEntity.toDomain(): ActionStep =
    ActionStep(
        name = this.name,
        dueDate = LocalDate.ofEpochDay(this.dueDateEpochDay)
    )

fun Assignment.toEntity(): AssignmentEntity =
    AssignmentEntity(
        id = this.id,
        name = this.name,
        type = this.type,
        dueDateEpochDay = this.dueDate.toEpochDay(),
        actions = this.actions.map { it.toEntity() },
        color = this.color,
        urgency = this.urgency,
        isCompleted = this.isCompleted
    )

fun AssignmentEntity.toDomain(): Assignment =
    Assignment(
        id = this.id,
        name = this.name,
        type = this.type,
        dueDate = LocalDate.ofEpochDay(this.dueDateEpochDay),
        actions = this.actions.map { it.toDomain() },
        color = this.color,
        urgency = this.urgency,
        isCompleted = this.isCompleted
    )
