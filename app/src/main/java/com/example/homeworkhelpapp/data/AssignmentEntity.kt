package com.example.homeworkhelpapp.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "assignments")
data class AssignmentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val type: String,
    val dueDateEpochDay: Long,
    val actions: List<ActionStepEntity>,   // stored as JSON via converter
    val color: String,
    val urgency: Int,
    val isCompleted: Boolean = false
)
