package com.example.homeworkhelpapp.data

// Stored inside AssignmentEntity as a list (via converter)
data class ActionStepEntity(
    val name: String,
    val dueDateEpochDay: Long // days since 1970-01-01
)
