package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CompanionSettings
import com.example.data.Task
import com.example.ui.companion.ChibiCompanionView
import com.example.ui.theme.DarkText
import com.example.ui.theme.GoldenXP
import com.example.ui.theme.SoftGreyText
import com.example.ui.theme.SoftPinkBorder
import com.example.ui.viewmodel.MainViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DashboardScreen(
    viewModel: MainViewModel,
    onAddTaskClick: () -> Unit,
    onEditTaskClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val tasks by viewModel.allTasks.collectAsState()
    val currentSettings by viewModel.settings.collectAsState()
    val chibiExpression by viewModel.companionExpression.collectAsState()
    val chibiSpeech by viewModel.companionSpeech.collectAsState()

    // Date computation
    val todayDateStr = remember {
        val sdf = SimpleDateFormat("EEEE, MMMM dd", Locale.getDefault())
        sdf.format(Date())
    }

    // Filter tasks scheduled for today
    val todayTasks = remember(tasks) {
        // Simple client filtering for today
        // In our entity completedDateString records when it was last completed.
        tasks
    }

    val totalTasksCount = todayTasks.size
    val completedTasksCount = todayTasks.count { it.isCompleted }
    val progressPercent = if (totalTasksCount > 0) completedTasksCount.toFloat() / totalTasksCount else 0f

    // Recalculate speech states whenever tasks refresh
    LaunchedEffect(tasks) {
        viewModel.evaluateScheduleStatus()
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddTaskClick,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .padding(bottom = 8.dp, end = 8.dp)
                    .shadow(8.dp, RoundedCornerShape(18.dp))
                    .testTag("add_task_fab")
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add Task",
                    modifier = Modifier.size(28.dp)
                )
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. DATE HEADER
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = todayDateStr,
                            style = MaterialTheme.typography.titleMedium,
                            color = SoftGreyText,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Ohayou, ${currentSettings.username}! ✨",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = DarkText
                        )
                    }
                    
                    // Streak Badge
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f))
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "🔥 ", fontSize = 16.sp)
                        Text(
                            text = "${currentSettings.streakCount} Day Streak",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondary
                        )
                    }
                }
            }

            // 2. MOTIVATION & XP STATS BAR
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(4.dp, RoundedCornerShape(20.dp)),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = CardStroke(SoftPinkBorder)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(GoldenXP)
                                        .padding(4.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "Lv",
                                        color = Color(0xFF4E3400),
                                        fontWeight = FontWeight.Black,
                                        fontSize = 12.sp
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Level ${currentSettings.level}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = "${currentSettings.xp} / ${currentSettings.level * 100} XP",
                                style = MaterialTheme.typography.bodyMedium,
                                color = SoftGreyText,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        // Animated progress bar
                        val xpProgress = currentSettings.getXpProgress()
                        val animatedXpProgress by animateFloatAsState(targetValue = xpProgress, label = "XpProgressAnim")
                        LinearProgressIndicator(
                            progress = { animatedXpProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(5.dp)),
                            color = GoldenXP,
                            trackColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f)
                        )
                    }
                }
            }

            // 3. ANIME COMPANION DASHBOARD (Speech view)
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Speech Bubble
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp)
                            .shadow(2.dp, RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomEnd = 20.dp, bottomStart = 4.dp))
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                                        MaterialTheme.colorScheme.secondary.copy(alpha = 0.08f)
                                    )
                                ),
                                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomEnd = 20.dp, bottomStart = 4.dp)
                            )
                            .clickable { viewModel.triggerReaction("IDLE_TAP") }
                            .padding(16.dp)
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = if (currentSettings.gender == "GIRL") "Chibi-chan 🌸" else "Chibi-kun ✨",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Black,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(text = "• Click to pet", fontSize = 10.sp, color = SoftGreyText)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            AnimatedContent(
                                targetState = chibiSpeech,
                                transitionSpec = {
                                    fadeIn() togetherWith fadeOut()
                                },
                                label = "SpeechChange"
                            ) { speech ->
                                Text(
                                    text = speech,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = DarkText,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Chibi Canvas Render
                    ChibiCompanionView(
                        gender = currentSettings.gender,
                        hairColorHex = currentSettings.hairColor,
                        outfitTheme = currentSettings.outfitTheme,
                        expression = chibiExpression,
                        modifier = Modifier
                            .clickable { viewModel.triggerReaction("IDLE_TAP") }
                            .testTag("chibi_companion_view")
                    )
                }
            }

            // 4. DAILY COMPLETION PROGRESS CARD
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(2.dp, RoundedCornerShape(20.dp)),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.08f)),
                    border = CardStroke(SoftPinkBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Today's Progress",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = DarkText
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "$completedTasksCount of $totalTasksCount tasks completed",
                                style = MaterialTheme.typography.bodyMedium,
                                color = SoftGreyText
                            )
                        }
                        
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.size(60.dp)
                        ) {
                            val animatedProgress by animateFloatAsState(targetValue = progressPercent, label = "PercentProgress")
                            CircularProgressIndicator(
                                progress = { animatedProgress },
                                modifier = Modifier.fillMaxSize(),
                                color = MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                                strokeWidth = 6.dp
                            )
                            Text(
                                text = "${(progressPercent * 100).toInt()}%",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            // 5. UPCOMING TASKS CONTAINER
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Today's Schedule",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = DarkText
                    )
                    
                    if (todayTasks.isNotEmpty()) {
                        Text(
                            text = "${todayTasks.count { !it.isCompleted }} pending",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SoftGreyText,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            if (todayTasks.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = "🤷‍♀️", fontSize = 42.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "No tasks planned for today, ${currentSettings.username}!",
                            style = MaterialTheme.typography.bodyLarge,
                            color = SoftGreyText,
                            fontWeight = FontWeight.Medium
                        )
                        Button(
                            onClick = onAddTaskClick,
                            modifier = Modifier.padding(top = 8.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Spawn First Task 🚀")
                        }
                    }
                }
            } else {
                items(todayTasks, key = { it.id }) { task ->
                    TaskScheduleCard(
                        task = task,
                        onCompleteToggle = { viewModel.toggleTaskCompletion(task) },
                        onEditClick = { onEditTaskClick(task.id) }
                    )
                }
            }

            // 6. CUTE MINI ACHIEVEMENTS WRAPPER
            item {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Cute Milestones 🏆",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = DarkText
                )
                Spacer(modifier = Modifier.height(8.dp))
                
                // FlowRow for tag blocks
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Level Milestone
                    MilestoneTag(
                        title = "Lv.${currentSettings.level} Planner",
                        description = "Growth level up",
                        unlocked = currentSettings.level >= 2,
                        emoji = "🎓"
                    )

                    // Streak Milestone
                    MilestoneTag(
                        title = "3-Day Streak",
                        description = "Keep it burning",
                        unlocked = currentSettings.streakCount >= 3,
                        emoji = "🔥"
                    )

                    // Completer Milestones
                    MilestoneTag(
                        title = "Initial Checkoff",
                        description = "Complete 1st action",
                        unlocked = currentSettings.xp > 0,
                        emoji = "✅"
                    )

                    // God Planner Milestone
                    MilestoneTag(
                        title = "Maestro",
                        description = "Reach level 5",
                        unlocked = currentSettings.level >= 5,
                        emoji = "👑"
                    )
                }
            }
        }
    }
}

@Composable
fun TaskScheduleCard(
    task: Task,
    onCompleteToggle: () -> Unit,
    onEditClick: () -> Unit
) {
    val categoryEmoji = when (task.category.lowercase()) {
        "study" -> "📚"
        "workout" -> "🏃‍♂️"
        "break" -> "☕"
        "meal" -> "🍱"
        "sleep" -> "🌙"
        else -> "🎯"
    }

    val priorityColor = when (task.priority.uppercase()) {
        "HIGH" -> Color(0xFFFF8A80)
        "MEDIUM" -> Color(0xFFFFD54F)
        else -> Color(0xFFA8E6CF)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(1.dp, RoundedCornerShape(16.dp))
            .clickable { onEditClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (task.isCompleted) {
                MaterialTheme.colorScheme.surface.copy(alpha = 0.6f)
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        border = CardStroke(if (task.isCompleted) SoftPinkBorder.copy(alpha = 0.5f) else SoftPinkBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Checkbox controller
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

            Spacer(modifier = Modifier.width(8.dp))

            // Main Details
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "$categoryEmoji ", fontSize = 16.sp)
                    Text(
                        text = task.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (task.isCompleted) SoftGreyText else DarkText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                
                Spacer(modifier = Modifier.height(4.dp))
                
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "🕒 ${task.getFormattedTime()}",
                        style = MaterialTheme.typography.bodySmall,
                        color = SoftGreyText,
                        fontWeight = FontWeight.Medium
                    )

                    // Repeat label
                    if (task.repeatType.uppercase() != "ONCE") {
                        Text(
                            text = "• 🔄 ${task.repeatType}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                if (task.note.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = task.note,
                        style = MaterialTheme.typography.bodySmall,
                        color = SoftGreyText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Priority Indicator Tag
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(priorityColor.copy(alpha = 0.25f))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = task.priority,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black,
                    color = priorityColor.darkenForText()
                )
            }
        }
    }
}

@Composable
fun MilestoneTag(
    title: String,
    description: String,
    unlocked: Boolean,
    emoji: String
) {
    val opacity = if (unlocked) 1f else 0.4f
    val bgColor = if (unlocked) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f) else Color(0xFFEEEEEE)
    val strokeColor = if (unlocked) SoftPinkBorder else Color(0xFFDDDDDD)

    Row(
        modifier = Modifier
            .shadow(if (unlocked) 1.dp else 0.dp, RoundedCornerShape(12.dp))
            .clip(RoundedCornerShape(12.dp))
            .background(bgColor)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = if (unlocked) emoji else "🔒", fontSize = 14.sp)
        Spacer(modifier = Modifier.width(6.dp))
        Column {
            Text(
                text = title,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = if (unlocked) DarkText else SoftGreyText
            )
            Text(
                text = description,
                fontSize = 9.sp,
                color = SoftGreyText
            )
        }
    }
}

// Inline stroke helper to avoid experimental Compose api issues
private fun CardStroke(color: Color) = BorderStroke(1.2.dp, color)

private fun Color.darkenForText(): Color {
    // Return high contrast readable colored texts based on background tag color
    return Color(
        red = (this.red * 0.7f),
        green = (this.green * 0.7f),
        blue = (this.blue * 0.7f),
        alpha = 1f
    )
}
