package com.example.homeworkhelpapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import java.time.LocalDate

class AddAssignmentsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        AssignmentRepository.init(applicationContext)

        setContent {
            AddAssignmentsScreen(
                onClose = { finish() }
            )
        }
    }
}

@Composable
fun AddAssignmentsScreen(onClose: () -> Unit) {
    var assignmentName by rememberSaveable { mutableStateOf("") }

    val typeOptions = listOf("Paper", "Coding", "Math", "One-off", "Other")
    var type by rememberSaveable { mutableStateOf(typeOptions[0]) }
    var typeExpanded by remember { mutableStateOf(false) }

    // Overall assignment due date
    var assignmentDueDateText by rememberSaveable { mutableStateOf("") }

    val actionOptions = listOf(
        "Research",
        "Outline",
        "Read textbook",
        "Draft",
        "Edit / Revise",
        "Debug code",
        "Practice problems",
        "Create slides",
        "Meet with group",
        "Record presentation",
        "Submit online"
    )

    // Selected action names
    var selectedActionNames by rememberSaveable {
        mutableStateOf(defaultActionsForType("Paper"))
    }
    var actionsExpanded by remember { mutableStateOf(false) }

    val colorOptions = listOf(
        "Red", "Orange", "Yellow", "Green",
        "Blue", "Purple", "Pink", "Gray"
    )
    var color by rememberSaveable { mutableStateOf(colorOptions[0]) }
    var colorExpanded by remember { mutableStateOf(false) }

    var urgency by rememberSaveable { mutableStateOf(5) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // -------- TOP: TITLE + FORM --------
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                contentAlignment = Alignment.TopCenter
            ) {
                Text(
                    text = "Add Assignment",
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.headlineMedium
                )
            }

            // Assignment Name
            OutlinedTextField(
                value = assignmentName,
                onValueChange = { assignmentName = it },
                label = { Text("Assignment Name") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            )

            // Type dropdown
            DropdownField(
                label = "Type",
                selectedValue = type,
                expanded = typeExpanded,
                options = typeOptions,
                onExpandedChange = { typeExpanded = it },
                onOptionSelected = { selectedType ->
                    type = selectedType
                    typeExpanded = false
                    // Reset defaults for actions when type changes
                    selectedActionNames = defaultActionsForType(selectedType)
                }
            )

            // Overall Due Date
            OutlinedTextField(
                value = assignmentDueDateText,
                onValueChange = { assignmentDueDateText = it },
                label = { Text("Due Date (M/D/Y)") },
                placeholder = { Text("3/15/2025") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            )

            // Actions - multi select (no date fields here anymore)
            MultiSelectDropdownField(
                label = "Actions",
                selectedValues = selectedActionNames,
                expanded = actionsExpanded,
                options = actionOptions,
                onExpandedChange = { actionsExpanded = it },
                onOptionToggled = { action ->
                    selectedActionNames =
                        if (selectedActionNames.contains(action)) {
                            selectedActionNames - action
                        } else {
                            selectedActionNames + action
                        }
                }
            )

            // Color dropdown
            DropdownField(
                label = "Color",
                selectedValue = color,
                expanded = colorExpanded,
                options = colorOptions,
                onExpandedChange = { colorExpanded = it },
                onOptionSelected = {
                    color = it
                    colorExpanded = false
                }
            )

            // Urgency
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Urgency (1–10)",
                style = MaterialTheme.typography.bodyMedium
            )
            Row(
                modifier = Modifier
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = { if (urgency > 1) urgency -= 1 },
                    enabled = urgency > 1,
                    modifier = Modifier.size(40.dp),
                    shape = CircleShape,
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text("-")
                }

                Text(
                    text = urgency.toString(),
                    modifier = Modifier
                        .padding(horizontal = 16.dp),
                    style = MaterialTheme.typography.titleMedium
                )

                Button(
                    onClick = { if (urgency < 10) urgency += 1 },
                    enabled = urgency < 10,
                    modifier = Modifier.size(40.dp),
                    shape = CircleShape,
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Add",
                        modifier = Modifier.size(50.dp)
                    )
                }
            }
        }

        // -------- BOTTOM: X AND + BUTTONS --------
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp, bottom = 8.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // X button
            Button(
                onClick = { onClose() },
                modifier = Modifier.size(70.dp),
                shape = CircleShape
            ) {
                Icon(
                    imageVector = Icons.Outlined.Delete,
                    contentDescription = "Close",
                    modifier = Modifier.size(64.dp)
                )
            }

            Spacer(modifier = Modifier.width(24.dp))

            // + button: auto-create action dates and save assignment
            Button(
                onClick = {
                    val overallDate = parseDateInput(assignmentDueDateText)
                    if (assignmentName.isBlank() || overallDate == null) {
                        // could show error UI here later
                        return@Button
                    }

                    val today = LocalDate.now()

                    // Auto-generate due dates:
                    // action 0 -> today
                    // action 1 -> today + 1 day, etc.
                    // but never after the overall assignment due date.
                    val actionSteps = selectedActionNames.mapIndexed { index, name ->
                        var date = today.plusDays(index.toLong())
                        if (date.isAfter(overallDate)) {
                            date = overallDate
                        }
                        ActionStep(name = name, dueDate = date)
                    }

                    val assignment = Assignment(
                        name = assignmentName,
                        type = type,
                        dueDate = overallDate,
                        actions = actionSteps,
                        color = color,
                        urgency = urgency
                    )

                    AssignmentRepository.add(assignment)
                    onClose()
                },
                modifier = Modifier.size(70.dp),
                shape = CircleShape
            ) {
                Icon(
                    imageVector = Icons.Outlined.Add,
                    contentDescription = "Add",
                    modifier = Modifier.size(64.dp)
                )
            }
        }
    }
}

// ---------- dropdown helpers + default actions ----------

@Composable
fun DropdownField(
    label: String,
    selectedValue: String,
    expanded: Boolean,
    options: List<String>,
    onExpandedChange: (Boolean) -> Unit,
    onOptionSelected: (String) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Column {
            OutlinedTextField(
                value = selectedValue,
                onValueChange = { },
                label = { Text(label) },
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onExpandedChange(true) },
                readOnly = true,
                trailingIcon = { Text("▼") }
            )

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { onExpandedChange(false) },
                modifier = Modifier.fillMaxWidth()
            ) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option) },
                        onClick = { onOptionSelected(option) }
                    )
                }
            }
        }
    }
}

@Composable
fun MultiSelectDropdownField(
    label: String,
    selectedValues: List<String>,
    expanded: Boolean,
    options: List<String>,
    onExpandedChange: (Boolean) -> Unit,
    onOptionToggled: (String) -> Unit
) {
    val displayText =
        if (selectedValues.isEmpty()) "None selected"
        else selectedValues.joinToString(", ")

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Column {
            OutlinedTextField(
                value = displayText,
                onValueChange = { },
                label = { Text(label) },
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onExpandedChange(true) },
                readOnly = true,
                trailingIcon = { Text("▼") }
            )

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { onExpandedChange(false) },
                modifier = Modifier.fillMaxWidth()
            ) {
                options.forEach { option ->
                    val checked = selectedValues.contains(option)
                    DropdownMenuItem(
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(
                                    checked = checked,
                                    onCheckedChange = { onOptionToggled(option) }
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(option)
                            }
                        },
                        onClick = { onOptionToggled(option) }
                    )
                }
            }
        }
    }
}

// Default actions for each type
fun defaultActionsForType(type: String): List<String> =
    when (type) {
        "Paper" -> listOf(
            "Research",
            "Outline",
            "Read textbook",
            "Draft",
            "Edit / Revise",
            "Create slides",
            "Submit online"
        )
        "Coding" -> listOf(
            "Read textbook",
            "Debug code",
            "Practice problems",
            "Submit online"
        )
        "Math" -> listOf(
            "Read textbook",
            "Practice problems",
            "Submit online"
        )
        "One-off" -> listOf(
            "Research",
            "Create slides",
            "Meet with group",
            "Record presentation",
            "Submit online"
        )
        else -> emptyList()
    }
