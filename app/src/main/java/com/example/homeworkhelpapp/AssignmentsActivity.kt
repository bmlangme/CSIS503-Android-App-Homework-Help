package com.example.homeworkhelpapp

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Assignment
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.AssignmentLate
import androidx.compose.material.icons.rounded.AssignmentTurnedIn
import androidx.compose.material.icons.rounded.Home
import androidx.compose.ui.graphics.Color
import java.time.LocalDate



class AssignmentsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        AssignmentRepository.init(applicationContext)

        setContent {
            AssignmentsScreen(
                onHome = {
                    val intent = Intent(this, MainActivity::class.java)
                    startActivity(intent)
                },
                onAssignmentClick = { assignmentId ->
                    val intent = Intent(this, DetailsActivity::class.java)
                    intent.putExtra("assignmentId", assignmentId)
                    startActivity(intent)
                }
            )
        }
    }
}

@Composable
fun AssignmentsScreen(
    onHome: () -> Unit,
    onAssignmentClick: (Long) -> Unit
) {
    val assignments = AssignmentRepository.assignments

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            Text(
                text = "Assignments",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(bottom = 16.dp)
            )

            if (assignments.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No assignments yet.\nTap + on Add Assignment to create one.",
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    items(assignments) { assignment ->
                        AssignmentCard(
                            assignment = assignment,
                            onClick = { onAssignmentClick(assignment.id) }
                        )
                    }
                }
            }
        }

        Button(
            onClick = { onHome() },
            modifier = Modifier.size(70.dp),
            shape = CircleShape
        ) {
            Icon(
                imageVector = Icons.Rounded.Home,
                contentDescription = "Home",
                modifier = Modifier.size(64.dp)
            )
        }

    }
}

@Composable
fun AssignmentCard(
    assignment: Assignment,
    onClick: () -> Unit
) {
    val today = LocalDate.now()

    val isLate = !assignment.isCompleted && assignment.dueDate.isBefore(today)

    val statusIcon = when {
        assignment.isCompleted -> Icons.Rounded.AssignmentTurnedIn
        isLate -> Icons.Rounded.AssignmentLate
        else -> Icons.AutoMirrored.Rounded.Assignment
    }

    val statusTint: Color =
        when {
            assignment.isCompleted -> Color(0xFF4CAF50)
            isLate -> MaterialTheme.colorScheme.error
            else -> MaterialTheme.colorScheme.onSurface
        }

    Card(
        modifier = Modifier
            .fillMaxWidth(0.9f),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = colorFromName(assignment.color)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = assignment.name,
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Due: ${formatDateDisplay(assignment.dueDate)}",
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(12.dp))


            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = statusIcon,
                    contentDescription = "Assignment status",
                    tint = statusTint,
                    modifier = Modifier.size(32.dp)
                )
            }
        }
    }
}