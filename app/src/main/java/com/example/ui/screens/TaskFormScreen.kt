package com.example.ui.screens

import android.app.TimePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Task
import com.example.ui.theme.DarkText
import com.example.ui.theme.SoftGreyText
import com.example.ui.theme.SoftPinkBorder
import java.util.Calendar

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun TaskFormScreen(
    taskId: Int?, // null if adding new task
    onBackClick: () -> Unit,
    onSaveClick: (Task) -> Unit,
    onDeleteClick: (Task) -> Unit,
    existingTasks: List<Task>,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isEditMode = taskId != null

    // Search existing task if in Edit Mode
    val existingTask = remember(taskId, existingTasks) {
        if (isEditMode) {
            existingTasks.find { it.id == taskId }
        } else null
    }

    // Form inputs state
    var title by remember { mutableStateOf(existingTask?.title ?: "") }
    var category by remember { mutableStateOf(existingTask?.category ?: "study") }
    var startHour by remember { mutableIntStateOf(existingTask?.startHour ?: 9) }
    var startMinute by remember { mutableIntStateOf(existingTask?.startMinute ?: 0) }
    var endHour by remember { mutableIntStateOf(existingTask?.endHour ?: 10) }
    var endMinute by remember { mutableIntStateOf(existingTask?.endMinute ?: 0) }
    var hasEndTime by remember { mutableStateOf(existingTask?.hasEndTime ?: false) }
    var repeatType by remember { mutableStateOf(existingTask?.repeatType ?: "ONCE") }
    var repeatDays by remember { mutableStateOf(existingTask?.repeatDays ?: "") } // "1,2,3,4,5"
    var priority by remember { mutableStateOf(existingTask?.priority ?: "MEDIUM") }
    var note by remember { mutableStateOf(existingTask?.note ?: "") }

    // Dropdown open states
    var repeatDropdownExpanded by remember { mutableStateOf(false) }

    val categories = listOf(
        Pair("study", "📚 Study"),
        Pair("workout", "🏃‍♂️ Workout"),
        Pair("break", "☕ Break"),
        Pair("meal", "🍱 Meal"),
        Pair("sleep", "🌙 Sleep"),
        Pair("custom", "🎯 Custom")
    )

    val priorities = listOf("LOW", "MEDIUM", "HIGH")
    val repeatTypes = listOf("ONCE", "DAILY", "WEEKDAYS", "CUSTOM")

    // Helper functions to show Time Pickers
    fun showStartTimePicker() {
        TimePickerDialog(
            context,
            { _, hour, minute ->
                startHour = hour
                startMinute = minute
            },
            startHour,
            startMinute,
            true
        ).show()
    }

    fun showEndTimePicker() {
        TimePickerDialog(
            context,
            { _, hour, minute ->
                endHour = hour
                endMinute = minute
            },
            endHour,
            endMinute,
            true
        ).show()
    }

    val daysOfWeek = listOf(
        Pair(1, "M"),
        Pair(2, "T"),
        Pair(3, "W"),
        Pair(4, "T"),
        Pair(5, "F"),
        Pair(6, "S"),
        Pair(7, "S")
    )

    val selectedCustomDays = remember(repeatDays) {
        repeatDays.split(",")
            .mapNotNull { it.trim().toIntOrNull() }
            .toSet()
    }

    fun toggleCustomDay(day: Int) {
        val nextSet = if (selectedCustomDays.contains(day)) {
            selectedCustomDays - day
        } else {
            selectedCustomDays + day
        }
        repeatDays = nextSet.sorted().joinToString(",")
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (isEditMode) "Edit Task 📝" else "Summon Task 💖",
                        fontWeight = FontWeight.Bold,
                        color = DarkText
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = DarkText
                        )
                    }
                },
                actions = {
                    if (isEditMode && existingTask != null) {
                        IconButton(onClick = { onDeleteClick(existingTask) }) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Delete Task",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. TASK TITLE
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Task Title *") },
                placeholder = { Text("e.g. Study Chemistry") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("task_title_input"),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = SoftPinkBorder,
                    focusedLabelColor = MaterialTheme.colorScheme.primary,
                    unfocusedLabelColor = SoftGreyText
                ),
                shape = RoundedCornerShape(12.dp)
            )

            // 2. CATEGORY PICKER
            Text(
                text = "Category Emoji",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = DarkText
            )
            
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { (catId, displayName) ->
                    val isSelected = category == catId
                    Box(
                        modifier = Modifier
                            .shadow(if (isSelected) 2.dp else 0.dp, RoundedCornerShape(12.dp))
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
                            )
                            .border(1.dp, if (isSelected) Color.Transparent else SoftPinkBorder, RoundedCornerShape(12.dp))
                            .clickable { category = catId }
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = displayName,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else DarkText
                        )
                    }
                }
            }

            // 3. EVENT TIMING (START AND END TIME)
            Text(
                text = "Timing & Alarms",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = DarkText
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Start Time Card Button
                Button(
                    onClick = { showStartTimePicker() },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = DarkText
                    ),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.2.dp, SoftPinkBorder)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Start Time 🕒", fontSize = 11.sp, color = SoftGreyText)
                        Text(
                            text = String.format("%02d:%02d", startHour, startMinute),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }

                // Optional End Time Toggle or value
                Button(
                    onClick = {
                        if (!hasEndTime) {
                            hasEndTime = true
                        }
                        showEndTimePicker()
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (hasEndTime) MaterialTheme.colorScheme.surface else Color(0x10000000),
                        contentColor = if (hasEndTime) DarkText else SoftGreyText
                    ),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.2.dp, if (hasEndTime) SoftPinkBorder else Color.Transparent)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = if (hasEndTime) "End Time 🕒" else "All-Day Slot?",
                            fontSize = 11.sp,
                            color = SoftGreyText
                        )
                        Text(
                            text = if (hasEndTime) {
                                String.format("%02d:%02d", endHour, endMinute)
                            } else {
                                "-- : --"
                            },
                            fontSize = 18.sp,
                            fontWeight = if (hasEndTime) FontWeight.Black else FontWeight.Normal
                        )
                    }
                }
            }

            // End Time Disabler Toggle
            if (hasEndTime) {
                TextButton(
                    onClick = { hasEndTime = false },
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text("🗑️ Disable End Time duration", fontSize = 12.sp, color = MaterialTheme.colorScheme.error)
                }
            }

            // 4. REPEAT SCHEDULER
            Text(
                text = "Repeat Custom Options",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = DarkText
            )

            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = { repeatDropdownExpanded = true },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = DarkText),
                    border = BorderStroke(1.2.dp, SoftPinkBorder)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("🔄 Repeat: $repeatType", fontWeight = FontWeight.Bold)
                        Text("▼")
                    }
                }

                DropdownMenu(
                    expanded = repeatDropdownExpanded,
                    onDismissRequest = { repeatDropdownExpanded = false }
                ) {
                    repeatTypes.forEach { type ->
                        DropdownMenuItem(
                            text = { Text(type) },
                            onClick = {
                                repeatType = type
                                repeatDropdownExpanded = false
                            }
                        )
                    }
                }
            }

            // Render custom days layout if repeatType is CUSTOM
            if (repeatType == "CUSTOM") {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Select Days:",
                        style = MaterialTheme.typography.bodySmall,
                        color = SoftGreyText,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        daysOfWeek.forEach { (dayId, dayName) ->
                            val isSelected = selectedCustomDays.contains(dayId)
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
                                    )
                                    .border(1.dp, if (isSelected) Color.Transparent else SoftPinkBorder, CircleShape)
                                    .clickable { toggleCustomDay(dayId) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = dayName,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Black,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary else DarkText
                                )
                            }
                        }
                    }
                }
            }

            // 5. PRIORITY SELECTOR
            Text(
                text = "Task Priority level",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = DarkText
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                priorities.forEach { pr ->
                    val isSelected = priority == pr
                    val prColor = when (pr) {
                        "HIGH" -> Color(0xFFFF8A80)
                        "MEDIUM" -> Color(0xFFFFD54F)
                        else -> Color(0xFFA8E6CF)
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .shadow(if (isSelected) 2.dp else 0.dp, RoundedCornerShape(12.dp))
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (isSelected) prColor else MaterialTheme.colorScheme.surface
                            )
                            .border(1.dp, if (isSelected) Color.Transparent else SoftPinkBorder, RoundedCornerShape(12.dp))
                            .clickable { priority = pr }
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = pr,
                            fontWeight = FontWeight.Black,
                            fontSize = 12.sp,
                            color = if (isSelected) Color(0xFF2C1900) else SoftGreyText
                        )
                    }
                }
            }

            // 6. ADORABLE NOTES
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Cheering notes / goals") },
                placeholder = { Text("e.g. Focus on block structures") },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 3,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = SoftPinkBorder,
                    focusedLabelColor = MaterialTheme.colorScheme.primary,
                    unfocusedLabelColor = SoftGreyText
                ),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            // 7. SUMMON / SAVE BUTTON
            Button(
                onClick = {
                    if (title.isBlank()) {
                        title = "New Planner Task"
                    }
                    val currentTask = Task(
                        id = existingTask?.id ?: 0,
                        title = title,
                        category = category,
                        startHour = startHour,
                        startMinute = startMinute,
                        endHour = endHour,
                        endMinute = endMinute,
                        hasEndTime = hasEndTime,
                        repeatType = repeatType,
                        repeatDays = repeatDays,
                        priority = priority,
                        note = note,
                        isCompleted = existingTask?.isCompleted ?: false,
                        completedDateString = existingTask?.completedDateString ?: ""
                    )
                    onSaveClick(currentTask)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .shadow(4.dp, RoundedCornerShape(14.dp))
                    .testTag("save_task_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text(
                    text = if (isEditMode) "Apply Daily Focus ✨" else "Summon into Schedule 🌟",
                    fontWeight = FontWeight.Black,
                    fontSize = 15.sp
                )
            }
        }
    }
}
