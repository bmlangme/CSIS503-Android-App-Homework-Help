package com.example.homeworkhelpapp

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        AssignmentRepository.init(applicationContext)

        setContent {
            MainScreen(
                onAddAssignment = {
                    startActivity(Intent(this, AddAssignmentsActivity::class.java))
                },
                onAssignments = {
                    startActivity(Intent(this, AssignmentsActivity::class.java))
                },
                onToday = {
                    startActivity(Intent(this, TodayActivity::class.java))
                }
            )
        }
    }
}

@Composable
fun MainScreen(
    onAddAssignment: () -> Unit,
    onAssignments: () -> Unit,
    onToday: () -> Unit
) {
    val assignments = AssignmentRepository.assignments
    val context = LocalContext.current


    val dueDateColors: Map<LocalDate, List<Color>> = remember(assignments) {
        val map = mutableMapOf<LocalDate, MutableList<Color>>()

        assignments.forEach { assignment ->
            val c = darkColorFromName(assignment.color)

            // Assignment due date
            map.getOrPut(assignment.dueDate) { mutableListOf() }.add(c)

            // Actions
            assignment.actions.forEach { action ->
                map.getOrPut(action.dueDate) { mutableListOf() }.add(c)
            }
        }

        map
    }

    var currentMonth by remember { mutableStateOf(YearMonth.now()) }
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(
                top = 156.dp,
                start = 16.dp,
                end = 16.dp,
                bottom = 16.dp
            ),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        // ------- CALENDAR -------
        CalendarMonthView(
            month = currentMonth,
            selectedDate = selectedDate,
            dueDateColors = dueDateColors,   // Pass map instead
            onPrevMonth = { currentMonth = currentMonth.minusMonths(1) },
            onNextMonth = { currentMonth = currentMonth.plusMonths(1) },
            onDaySelected = { date ->
                // keep the existing selection behavior
                selectedDate = date

                // NEW: jump to TodayActivity for this date
                val intent = Intent(context, TodayActivity::class.java).apply {
                    putExtra("selectedDateEpochDay", date.toEpochDay())
                }
                context.startActivity(intent)
            }
        )

        // ------- BUTTONS -------
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Button(
                onClick = onAddAssignment,
                modifier = Modifier.size(70.dp),
                shape = CircleShape
            ) {
                Text("+", style = MaterialTheme.typography.headlineMedium)
            }

            Button(
                onClick = onAssignments,
                modifier = Modifier.fillMaxWidth(0.7f),
                shape = RoundedCornerShape(24.dp)
            ) {
                Text("Assignments", style = MaterialTheme.typography.titleMedium)
            }

            Button(
                onClick = onToday,
                modifier = Modifier.fillMaxWidth(0.7f),
                shape = RoundedCornerShape(24.dp)
            ) {
                Text("Today", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

@Composable
fun CalendarMonthView(
    month: YearMonth,
    selectedDate: LocalDate,
    dueDateColors: Map<LocalDate, List<androidx.compose.ui.graphics.Color>>,  // now list of colors
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onDaySelected: (LocalDate) -> Unit
) {
    val firstOfMonth = month.atDay(1)
    val daysInMonth = month.lengthOfMonth()
    val firstDayOfWeekIndex = (firstOfMonth.dayOfWeek.value % 7)
    val today = LocalDate.now()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp)
    ) {

        Spacer(modifier = Modifier.height(8.dp))

        // ---- Weekday headers ----
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            val dayNames = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
            dayNames.forEach { name ->
                Text(
                    text = name,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // ---- Calendar grid ----
        val totalCells = firstDayOfWeekIndex + daysInMonth
        val rows = (totalCells + 6) / 7

        Column {
            var dayCounter = 1

            repeat(rows) { rowIndex ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    for (col in 0 until 7) {
                        val cellIndex = rowIndex * 7 + col

                        if (cellIndex < firstDayOfWeekIndex || dayCounter > daysInMonth) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                            )
                        } else {
                            val date = month.atDay(dayCounter)
                            val isToday = date == today
                            val isSelected = date == selectedDate

                            val dotColors = dueDateColors[date] ?: emptyList()

                            CalendarDayCell(
                                date = date,
                                isToday = isToday,
                                isSelected = isSelected,
                                dotColors = dotColors,
                                onClick = { onDaySelected(date) },
                                modifier = Modifier.weight(1f)
                            )

                            dayCounter++
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // ---- Month navigation under calendar ----
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = onPrevMonth,
                modifier = Modifier
                    .width(75.dp)
                    .height(30.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = "Back",
                    modifier = Modifier.size(50.dp)
                )
            }

            Text(
                text = "${month.month.getDisplayName(TextStyle.FULL, Locale.getDefault())} ${month.year}",
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f)
            )

            Button(
                onClick = onNextMonth,
                modifier = Modifier
                    .width(75.dp)
                    .height(30.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                    contentDescription = "Forward",
                    modifier = Modifier.size(50.dp)
                )
            }
        }
    }
}

@Composable
fun CalendarDayCell(
    date: LocalDate,
    isToday: Boolean,
    isSelected: Boolean,
    dotColors: List<androidx.compose.ui.graphics.Color>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {

    val bgColor =
        when {
            isSelected -> MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
            isToday -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.20f)
            else -> MaterialTheme.colorScheme.surfaceVariant
        }

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .padding(2.dp)
            .clickable { onClick() }
            .background(bgColor, shape = RoundedCornerShape(8.dp)),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Day number
            Text(
                text = date.dayOfMonth.toString(),
                style = MaterialTheme.typography.bodyMedium
            )

            // Multiple dots row
            if (dotColors.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val maxDots = 3
                    val colorsToShow = dotColors.take(maxDots)

                    colorsToShow.forEach { c ->
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 2.dp)
                                .size(8.dp)
                                .background(c, CircleShape)
                        )
                    }

                    if (dotColors.size > maxDots) {
                        Text(
                            text = "+",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
    }
}
