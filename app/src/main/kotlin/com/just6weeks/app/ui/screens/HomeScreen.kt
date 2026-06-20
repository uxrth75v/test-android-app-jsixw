package com.just6weeks.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.just6weeks.app.data.ProgressState
import com.just6weeks.app.data.Session
import com.just6weeks.app.data.WorkoutProgram

@Composable
fun HomeScreen(
    progress: ProgressState,
    sessions: List<Session>,
    onStartNext: (Session) -> Unit,
    onOpenProgram: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenFinalTest: () -> Unit
) {
    val nextSession = sessions.firstOrNull { !progress.isSessionDone(it.index) }
    val allDone = sessions.isNotEmpty() && nextSession == null

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Just 6 Weeks", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = onOpenProgram) {
                        Icon(Icons.Filled.List, contentDescription = "Program")
                    }
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Filled.Settings, contentDescription = "Settings")
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(20.dp)) {

            Text(
                "${progress.completedCount} of ${WorkoutProgram.TOTAL_SESSIONS} workouts done",
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { if (sessions.isEmpty()) 0f else progress.completedCount.toFloat() / sessions.size },
                modifier = Modifier.fillMaxWidth().height(8.dp)
            )

            Spacer(Modifier.height(24.dp))

            if (allDone) {
                FinalTestCard(
                    done = progress.finalTestReps != null,
                    reps = progress.finalTestReps,
                    onOpenFinalTest = onOpenFinalTest
                )
            } else if (nextSession != null) {
                NextSessionCard(session = nextSession, onStart = { onStartNext(nextSession) })
            }

            Spacer(Modifier.height(24.dp))
            Text("Starting max", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(4.dp))
            Text(
                "${progress.initialMax} reps in one set on day one",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun NextSessionCard(session: Session, onStart: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text("Week ${session.week} · Day ${session.dayInWeek}", style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(4.dp))
            Text("Next workout", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                session.targetReps.forEachIndexed { i, reps ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surface
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            Text("Set ${i + 1}", style = MaterialTheme.typography.labelLarge)
                            Text("$reps", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
            Button(onClick = onStart, modifier = Modifier.fillMaxWidth()) {
                Text("Start workout · ${session.totalTarget} total reps")
            }
        }
    }
}

@Composable
private fun FinalTestCard(done: Boolean, reps: Int?, onOpenFinalTest: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row {
                Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(8.dp))
                Text(
                    if (done) "Final test complete" else "All 18 workouts done!",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.height(8.dp))
            if (done) {
                Text(
                    "You hit $reps pushups in one go. ${if ((reps ?: 0) >= 100) "Goal reached." else "Keep building from here."}",
                    style = MaterialTheme.typography.bodyLarge
                )
            } else {
                Text(
                    "Time for the final test: as many unbroken pushups as you can do in one set. The goal is 100.",
                    style = MaterialTheme.typography.bodyLarge
                )
            }
            Spacer(Modifier.height(16.dp))
            Button(onClick = onOpenFinalTest, modifier = Modifier.fillMaxWidth()) {
                Text(if (done) "Log a new attempt" else "Take the final test")
            }
        }
    }
}
