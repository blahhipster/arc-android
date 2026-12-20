package com.bhairava.arc

import android.os.Bundle
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bhairava.arc.data.ArcStorage
import com.bhairava.arc.data.ArcDefaults
import com.bhairava.arc.data.ArcTask
import com.bhairava.arc.data.ArcTier
import com.bhairava.arc.ui.*
import kotlinx.coroutines.delay
import java.util.Locale

class MainActivity : ComponentActivity(), TextToSpeech.OnInitListener {
    private var tts: TextToSpeech? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)

        val mode = intent.getStringExtra("MODE") ?: "HOME"
        val taskTitle = intent.getStringExtra("TASK_TITLE") ?: "Task"
        val durationMins = intent.getIntExtra("DURATION_MINS", 10)
        val taskXp = intent.getIntExtra("XP", 5)
        val storage = ArcStorage(this)
        storage.checkDailyReset()

        setContent {
            var totalXp by remember { mutableStateOf(storage.totalXp) }
            var todayXp by remember { mutableStateOf(storage.todayXp) }
            var streak by remember { mutableStateOf(storage.streak) }
            var tasks by remember {
                            val savedDone = storage.completedTaskIds
                            mutableStateOf(
                    ArcDefaults.initialTasks().map { task ->
                        task.copy(isCompleted = savedDone.contains(task.id))
                    }
                )
            }
            var activeMode by remember { mutableStateOf(mode) }
            var showCancelDialog by remember { mutableStateOf(false) }

            val tier = ArcTier.forXp(totalXp)
            val pickBossImage = rememberLauncherForActivityResult(
                ActivityResultContracts.GetContent()
            ) { uri -> uri?.let { storage.saveBossImageUri(tier, it.toString()) } }

            Surface(modifier = Modifier.fillMaxSize(), color = ArcBg) {
                when (activeMode) {
                    "INTERCEPT" -> InterceptGateScreen(
                        tier = tier,
                        onProceed = { activeMode = "HOME" }
                    )
                    "TASK_COUNTDOWN" -> TaskCountdownScreen(
                        title = taskTitle,
                        durationMins = durationMins,
                        xp = taskXp,
                        tier = tier,
                        onSpeak = { text -> tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, null) },
                        onComplete = {
                            totalXp += taskXp
                            todayXp += taskXp
                            storage.totalXp = totalXp
                            storage.todayXp = todayXp
                            activeMode = "HOME"
                        },
                        onSnooze = {
                            totalXp -= 5
                            todayXp -= 5
                            storage.totalXp = totalXp
                            storage.todayXp = todayXp
                            activeMode = "HOME"
                        },
                        onCancelRequest = { showCancelDialog = true }
                    )
                    else -> ArcHomeScreen(
                        totalXp = totalXp,
                        todayXp = todayXp,
                        streak = streak,
                        tier = tier,
                        tasks = tasks,
                        onPickBossImage = { pickBossImage.launch("image/*") },
                        onToggleTask = { task ->
                            tasks = tasks.map {
                                if (it.id == task.id && !it.isCompleted) {
                                    totalXp += it.xp
                                    todayXp += it.xp
                                    it.copy(isCompleted = true)
                                } else it
                            }
                            storage.totalXp = totalXp
                            storage.todayXp = todayXp
                            storage.completedTaskIds = tasks.filter { it.isCompleted }.map { it.id }.toSet()
                        }
                    )
                }

                if (showCancelDialog) {
                    AlertDialog(
                        onDismissRequest = { showCancelDialog = false },
                        containerColor = ArcCardBg,
                        title = { Text("Cancel Task?", color = Color.White) },
                        text = {
                            Text(
                                "Are you sure you want to cancel this task? ${taskXp * 2} XP will be deducted.",
                                color = Color(0xFFCBD5E1)
                            )
                        },
                        confirmButton = {
                            TextButton(onClick = {
                                totalXp -= taskXp * 2
                                todayXp -= taskXp * 2
                                storage.totalXp = totalXp
                                storage.todayXp = todayXp
                                showCancelDialog = false
                                activeMode = "HOME"
                            }) { Text("CANCEL TASK", color = Color(0xFFEF4444)) }
                        },
                        dismissButton = {
                            TextButton(onClick = { showCancelDialog = false }) {
                                Text("KEEP GOING", color = tier.accentColor)
                            }
                        }
                    )
                }
            }
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts?.language = Locale.US
        }
    }

    override fun onDestroy() {
        tts?.shutdown()
        super.onDestroy()
    }
}

@Composable
fun ArcHomeScreen(
    totalXp: Int,
    todayXp: Int,
    streak: Int,
    tier: ArcTier,
    tasks: List<ArcTask>,
    onPickBossImage: () -> Unit,
    onToggleTask: (ArcTask) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                "ARC SYSTEM",
                color = tier.accentColor,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )
            Spacer(Modifier.height(8.dp))
            TierProgressBar(totalXp = totalXp, tier = tier)
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                HudStatCard("TODAY XP", "+$todayXp", tier.accentColor, Modifier.weight(1f))
                HudStatCard("TOTAL XP", "$totalXp", tier.accentColor, Modifier.weight(1f))
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                HudStatCard("STREAK", "$streak d", Color(0xFFF59E0B), Modifier.weight(1f))
                HudStatCard("RANK", tier.getSubRank(totalXp), tier.accentColor, Modifier.weight(1f))
            }
        }
        item { BossCard(tier = tier, onPickImage = onPickBossImage) }
        item {
            Text(
                "DAILY QUESTS",
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp
            )
        }
        items(tasks) { task ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ArcCardBg, RoundedCornerShape(10.dp))
                    .clickable { onToggleTask(task) }
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = task.isCompleted,
                        onCheckedChange = { onToggleTask(task) },
                        colors = CheckboxDefaults.colors(checkedColor = tier.accentColor)
                    )
                    Column {
                        Text(
                            task.title + if (task.isOptional) " (OPT)" else "",
                            color = if (task.isCompleted) Color(0xFF64748B) else Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        val schedule = if (task.hasAnnouncement)
                            String.format("%02d:%02d • %dm", task.scheduledHour, task.scheduledMinute, task.durationMinutes)
                        else "Manual check • ${task.durationMinutes}m"
                        Text(schedule, color = Color(0xFF94A3B8), fontSize = 11.sp)
                    }
                }
                Text(
                    "+${task.xp} XP",
                    color = tier.accentColor,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun InterceptGateScreen(tier: ArcTier, onProceed: () -> Unit) {
    var reason by remember { mutableStateOf("") }
    var minutes by remember { mutableStateOf(4) }
    val quickReasons = listOf("Work", "Reply", "Break", "Check")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("ARC GATE", color = tier.accentColor, fontSize = 13.sp, letterSpacing = 3.sp)
        Spacer(Modifier.height(10.dp))
        Text("State your reason.", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            quickReasons.forEach { label ->
                FilterChip(
                    selected = reason == label,
                    onClick = { reason = label },
                    label = { Text(label) }
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = reason,
            onValueChange = { reason = it },
            label = { Text("Custom reason") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(16.dp))
        Text("Timer: $minutes min", color = Color.White, fontFamily = FontFamily.Monospace)
        Slider(
            value = minutes.toFloat(),
            onValueChange = { minutes = it.toInt() },
            valueRange = 1f..30f
        )
        Spacer(Modifier.height(20.dp))
        Button(
            onClick = onProceed,
            enabled = reason.isNotBlank(),
            colors = ButtonDefaults.buttonColors(containerColor = tier.accentColor),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("BEGIN TIMER", color = Color.Black, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun TaskCountdownScreen(
    title: String,
    durationMins: Int,
    xp: Int,
    tier: ArcTier,
    onSpeak: (String) -> Unit,
    onComplete: () -> Unit,
    onSnooze: () -> Unit,
    onCancelRequest: () -> Unit
) {
    var secondsLeft by remember { mutableStateOf(durationMins * 60) }

    LaunchedEffect(Unit) {
        onSpeak("$title takes $durationMins minutes. Beginning in 5, 4, 3, 2, 1")
        while (secondsLeft > 0) {
            delay(1000L)
            secondsLeft--
        }
        onComplete()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("ACTIVE QUEST", color = tier.accentColor, fontSize = 12.sp, letterSpacing = 2.sp)
        Spacer(Modifier.height(8.dp))
        Text(title, color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(24.dp))
        Text(
            String.format("%02d:%02d", secondsLeft / 60, secondsLeft % 60),
            color = tier.accentColor,
            fontSize = 64.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(32.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = onSnooze) { Text("SNOOZE (-5 XP)", color = Color.White) }
            Button(
                onClick = onComplete,
                colors = ButtonDefaults.buttonColors(containerColor = tier.accentColor)
            ) { Text("COMPLETE", color = Color.Black) }
        }
        Spacer(Modifier.height(12.dp))
        TextButton(onClick = onCancelRequest) {
            Text("CANCEL TASK (-${xp * 2} XP)", color = Color(0xFFEF4444))
        }
    }
}
