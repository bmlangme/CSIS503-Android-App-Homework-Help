package com.example.homeworkhelpapp

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.rounded.ArrowCircleLeft
import androidx.compose.material.icons.rounded.ArrowCircleRight
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import java.time.LocalDate



data class ActionDueItem(
    val assignmentName: String,
    val actionName: String,
    val dueDate: LocalDate,
    val color: String
)

class TodayActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        AssignmentRepository.init(applicationContext)


        val epoch = intent.getLongExtra("selectedDateEpochDay", -1L)
        val initialDate = if (epoch != -1L) {
            LocalDate.ofEpochDay(epoch)
        } else {
            LocalDate.now()
        }

        setContent {
            TodayScreen(
                initialDate = initialDate,
                onHome = {
                    startActivity(Intent(this, MainActivity::class.java))
                }
            )
        }
    }
}

@Composable
fun TodayScreen(
    initialDate: LocalDate,
    onHome: () -> Unit)
{

    var selectedDate by remember { mutableStateOf(LocalDate.now()) }

    val assignments = AssignmentRepository.assignments

    // Filter assignments + actions for the SELECTED date
    val assignmentsDue = assignments.filter { it.dueDate == selectedDate }

    val actionsDue = assignments.flatMap { assignment ->
        assignment.actions
            .filter { it.dueDate == selectedDate }
            .map { step ->
                ActionDueItem(
                    assignmentName = assignment.name,
                    actionName = step.name,
                    dueDate = step.dueDate,
                    color = assignment.color
                )
            }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // ---------- MIDDLE: LIST OF WHAT'S DUE ----------
        val nothingDue = assignmentsDue.isEmpty() && actionsDue.isEmpty()

        if (nothingDue) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Nothing due on this date.",
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (assignmentsDue.isNotEmpty()) {
                    item {
                        Text(
                            "Assignments due",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                    }
                    items(assignmentsDue) { assignment ->
                        AssignmentCardSmall(assignment)
                    }
                }

                if (actionsDue.isNotEmpty()) {
                    item {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "Actions due",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                    }
                    items(actionsDue) { item ->
                        ActionCardSmall(item)
                    }
                }
            }
        }

        // ---------- BOTTOM: DATE NAV + HOME BUTTON ----------
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Row: (<-)  date  (->)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // LEFT ARROW
                Button(
                    onClick = { selectedDate = selectedDate.minusDays(1) },
                    modifier = Modifier.size(70.dp),
                    shape = CircleShape
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = "Back",
                        modifier = Modifier.size(50.dp)
                    )
                }

                Text(
                    text = formatDateDisplay(selectedDate),
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center
                )

                // RIGHT ARROW
                Button(
                    onClick = { selectedDate = selectedDate.plusDays(1) },
                    modifier = Modifier.size(70.dp),
                    shape = CircleShape
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                        contentDescription = "Forward",
                        modifier = Modifier.size(50.dp)
                    )
                }
            }

            // Home button under the date nav
            Button(
                onClick = { onHome() },
                modifier = Modifier.size(70.dp),
                shape = CircleShape
            ) {
                Icon(
                    imageVector = Icons.Rounded.Home,
                    contentDescription = "Home",
                    modifier = Modifier.size(60.dp)
                )
            }
        }
    }
}

@Composable
fun AssignmentCardSmall(a: Assignment) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = colorFromName(a.color)
        ),
        elevation = CardDefaults.cardElevation(3.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(a.name, style = MaterialTheme.typography.titleMedium)
            Text(
                "Due: ${formatDateDisplay(a.dueDate)}",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
fun ActionCardSmall(item: ActionDueItem) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = colorFromName(item.color)
        ),
        elevation = CardDefaults.cardElevation(3.dp)
    )
 {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(item.actionName, style = MaterialTheme.typography.titleMedium)
            Text(
                "Assignment: ${item.assignmentName}",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
