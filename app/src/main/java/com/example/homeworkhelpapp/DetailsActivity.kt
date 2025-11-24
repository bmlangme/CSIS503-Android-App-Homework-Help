package com.example.homeworkhelpapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

class DetailsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        AssignmentRepository.init(applicationContext)

        val assignmentId = intent.getLongExtra("assignmentId", -1L)
        val assignment = AssignmentRepository.getById(assignmentId)

        setContent {
            DetailsScreen(
                assignment = assignment,
                onBack = { finish() }
            )
        }
    }
}

@Composable
fun DetailsScreen(
    assignment: Assignment?,
    onBack: () -> Unit
) {
    if (assignment == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text("Assignment not found.")
        }
        return
    }

    // Editable action due-date text fields, keyed by action name
    var actionDueTexts by remember {
        mutableStateOf(
            assignment.actions.associate { step ->
                step.name to formatDateDisplay(step.dueDate)
            }
        )
    }

    // Completed checkbox state
    var isCompletedChecked by remember {
        mutableStateOf(assignment.isCompleted)
    }

    // Shared save logic
    val applyChanges: () -> Unit = {
        // Build updated actions list with parsed dates
        val updatedActions = assignment.actions.map { step ->
            val text = actionDueTexts[step.name] ?: formatDateDisplay(step.dueDate)
            val parsed = parseDateInput(text) ?: step.dueDate
            step.copy(dueDate = parsed)
        }

        val updatedAssignment = assignment.copy(
            actions = updatedActions,
            isCompleted = isCompletedChecked
        )

        AssignmentRepository.update(updatedAssignment)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // --------- SCROLLABLE CONTENT ----------
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = "Assignment Details",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(bottom = 16.dp),
                textAlign = TextAlign.Center
            )

            // Name
            Text("Name:", style = MaterialTheme.typography.titleMedium)
            Text(
                text = assignment.name,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            // Type
            Text("Type:", style = MaterialTheme.typography.titleMedium)
            Text(
                text = assignment.type,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            // Overall Due Date
            Text("Overall Due Date:", style = MaterialTheme.typography.titleMedium)
            Text(
                text = formatDateDisplay(assignment.dueDate),
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            // Color
            Text("Color:", style = MaterialTheme.typography.titleMedium)
            Text(
                text = assignment.color,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            // Urgency
            Text("Urgency (1–10):", style = MaterialTheme.typography.titleMedium)
            Text(
                text = assignment.urgency.toString(),
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Completed checkbox
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 16.dp)
            ) {
                Checkbox(
                    checked = isCompletedChecked,
                    onCheckedChange = { isCompletedChecked = it }
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Completed", style = MaterialTheme.typography.bodyLarge)
            }

            // Editable Actions
            Text("Actions:", style = MaterialTheme.typography.titleMedium)
            if (assignment.actions.isEmpty()) {
                Text(
                    text = "None selected",
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
            } else {
                Spacer(modifier = Modifier.height(4.dp))
                assignment.actions.forEach { step ->
                    val text = actionDueTexts[step.name] ?: formatDateDisplay(step.dueDate)
                    OutlinedTextField(
                        value = text,
                        onValueChange = { newText ->
                            actionDueTexts = actionDueTexts + (step.name to newText)
                        },
                        label = { Text("Due for ${step.name} (M/D/Y)") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                    )
                }
            }
        }

        // --------- BOTTOM: BACK + APPLY BUTTONS ----------
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Back button (no save)
            Button(
                onClick = { onBack() },
                modifier = Modifier.size(70.dp),
                shape = CircleShape
            ) {
                Text("<-")
            }

            // Apply button (save changes, then go back)
            Button(
                onClick = {
                    applyChanges()
                    onBack()
                },
                modifier = Modifier
                    .width(100.dp)
                    .height(60.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Apply")
            }
        }
    }
}
