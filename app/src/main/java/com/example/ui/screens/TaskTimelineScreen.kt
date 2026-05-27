package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Task
import com.example.ui.theme.DarkText
import com.example.ui.theme.SoftGreyText
import com.example.ui.theme.SoftPinkBorder
import com.example.ui.viewmodel.MainViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TaskTimelineScreen(
    viewModel: MainViewModel,
    onAddTaskClick: () -> Unit,
    onEditTaskClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val tasks by viewModel.allTasks.collectAsState()
    val currentSettings by viewModel.settings.collectAsState()

    // Sorted chronological order
    val sortedTasks = remember(tasks) {
        tasks.sortedWith(compareBy({ it.startHour }, { it.startMinute }))
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddTaskClick,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .padding(bottom = 8.dp, end = 8.dp)
                    .shadow(8.dp, RoundedCornerShape(18.dp))
                    .testTag("timeline_add_fab")
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add Task",
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            // Screen Header
            Text(
                text = "Chronology Timeline 🕒",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = DarkText
            )
            Text(
                text = "Track your anime flow day, ${currentSettings.username}!",
                style = MaterialTheme.typography.bodyMedium,
                color = SoftGreyText,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            if (sortedTasks.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("🧸", fontSize = 48.sp)
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Timeline canvas is empty!",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = DarkText
                        )
                        Text(
                            text = "Add tasks to see them connected chronological!",
                            style = MaterialTheme.typography.bodySmall,
                            color = SoftGreyText
                        )
                        Button(
                            onClick = onAddTaskClick,
                            modifier = Modifier.padding(top = 16.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Spawn Timeline Event 🚀")
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(0.dp), // Controlled via custom drawing
                    contentPadding = PaddingValues(vertical = 8.dp)
                ) {
                    itemsIndexed(sortedTasks, key = { _, task -> task.id }) { index, task ->
                        val isFirst = index == 0
                        val isLast = index == sortedTasks.size - 1
                        
                        TimelineItemRow(
                            task = task,
                            isFirst = isFirst,
                            isLast = isLast,
                            onCompleteToggle = { viewModel.toggleTaskCompletion(task) },
                            onItemClick = { onEditTaskClick(task.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TimelineItemRow(
    task: Task,
    isFirst: Boolean,
    isLast: Boolean,
    onCompleteToggle: () -> Unit,
    onItemClick: () -> Unit
) {
    val indicatorColor = when (task.category.lowercase()) {
        "study" -> Color(0xFFFEB3C4)
        "workout" -> Color(0xFFFFD3B6)
        "break" -> Color(0xFFA8E6CF)
        "meal" -> Color(0xFFB3E5FC)
        "sleep" -> Color(0xFFD1C4E9)
        else -> MaterialTheme.colorScheme.tertiary
    }

    val emoji = when (task.category.lowercase()) {
        "study" -> "📚"
        "workout" -> "🏃‍♂️"
        "break" -> "☕"
        "meal" -> "🍱"
        "sleep" -> "🌙"
        else -> "🎯"
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min) // Critical for connecting vertical line matching card heights!
    ) {
        // LEFTSIDE TIMELINE GRAPHICS
        Column(
            modifier = Modifier
                .width(55.dp)
                .fillMaxHeight(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Digital Time display
            Text(
                text = String.format("%02d:%02d", task.startHour, task.startMinute),
                fontSize = 11.sp,
                fontWeight = FontWeight.Black,
                color = DarkText,
                modifier = Modifier.padding(top = 12.dp)
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Node Dot & connecting vertical visual lines drawn via canvas behind
            Box(
                modifier = Modifier
                    .weight(1f)
                    .width(36.dp)
                    .drawBehind {
                        val centerX = size.width / 2f
                        // Connecting line parameters
                        val lineThickness = 6f
                        val lineColor = Color(0xFFFBE4E7)
                        
                        val startY = if (isFirst) size.height * 0.25f else 0f
                        val endY = if (isLast) size.height * 0.25f else size.height
                        
                        drawLine(
                            color = lineColor,
                            start = Offset(centerX, startY),
                            end = Offset(centerX, endY),
                            strokeWidth = lineThickness
                        )
                    },
                contentAlignment = Alignment.TopCenter
            ) {
                // Circle Node Dot
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(indicatorColor)
                        .border(3.dp, Color.White, CircleShape)
                        .shadow(1.dp, CircleShape)
                )
            }
        }

        // RIGHTSIDE TASK CONTENT CARD
        Box(
            modifier = Modifier
                .weight(1f)
                .padding(vertical = 10.dp)
                .padding(end = 6.dp)
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(1.dp, RoundedCornerShape(16.dp))
                    .clickable { onItemClick() },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (task.isCompleted) {
                        MaterialTheme.colorScheme.surface.copy(alpha = 0.6f)
                    } else {
                        MaterialTheme.colorScheme.surface
                    }
                ),
                border = BorderStroke(1.2.dp, SoftPinkBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "$emoji ", fontSize = 14.sp)
                            Text(
                                text = task.title,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (task.isCompleted) SoftGreyText else DarkText
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(4.dp))
                        
                        Text(
                            text = "🕒 ${task.getFormattedTime()} (Duration)",
                            fontSize = 11.sp,
                            color = SoftGreyText,
                            fontWeight = FontWeight.Medium
                        )

                        if (task.note.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = task.note,
                                fontSize = 10.sp,
                                color = SoftGreyText,
                                maxLines = 1
                            )
                        }
                    }

                    // Complete Tag Button
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(if (task.isCompleted) MaterialTheme.colorScheme.primary else Color.Transparent)
                            .border(2.dp, if (task.isCompleted) Color.Transparent else SoftGreyText, CircleShape)
                            .clickable { onCompleteToggle() },
                        contentAlignment = Alignment.Center
                    ) {
                        if (task.isCompleted) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Completed",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
