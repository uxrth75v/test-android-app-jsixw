package com.just6weeks.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.just6weeks.app.data.Session
import com.just6weeks.app.data.WorkoutProgram
import kotlinx.coroutines.delay

private enum class Phase { SET, RESTING, DONE }

@Composable
fun SessionScreen(
    session: Session,
    onFinished: (List<Int>) -> Unit,
    onCancel: () -> Unit
) {
    var setIndex by remember { mutableIntStateOf(0) } // 0..4
    var phase by remember { mutableStateOf(Phase.SET) }
    val loggedReps = remember { mutableStateOf(session.targetReps.toMutableList()) }
    var restRemaining by remember { mutableIntStateOf(0) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Week ${session.week} · Day ${session.dayInWeek}") },
                navigationIcon = {
                    IconButton(onClick = onCancel) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            when (phase) {
                Phase.SET -> {
                    Text(
                        "Set ${setIndex + 1} of 5",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Spacer(Modifier.height(16.dp))
                    Text(
                        "Target",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        "${session.targetReps[setIndex]}",
                        style = MaterialTheme.typography.displayLarge,
                        fontWeight = FontWeight.Black
                    )
                    if (setIndex == 4) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Last set — give it everything you've got",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary,
                            textAlign = TextAlign.Center
                        )
                    }
                    Spacer(Modifier.height(40.dp))
                    Text("How many did you actually do?", style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = {
                            val cur = loggedReps.value.toMutableList()
                            if (cur[setIndex] > 0) cur[setIndex] = cur[setIndex] - 1
                            loggedReps.value = cur
                        }) {
                            Icon(Icons.Filled.Remove, contentDescription = "Decrease")
                        }
                        Box(modifier = Modifier.size(72.dp), contentAlignment = Alignment.Center) {
                            Text("${loggedReps.value[setIndex]}", style = MaterialTheme.typography.headlineLarge)
                        }
                        IconButton(onClick = {
                            val cur = loggedReps.value.toMutableList()
                            cur[setIndex] = cur[setIndex] + 1
                            loggedReps.value = cur
                        }) {
                            Icon(Icons.Filled.Add, contentDescription = "Increase")
                        }
                    }
                    Spacer(Modifier.height(32.dp))
                    Button(
                        onClick = {
                            if (setIndex == 4) {
                                phase = Phase.DONE
                            } else {
                                restRemaining = WorkoutProgram.restSecondsAfterSet(setIndex)
                                phase = Phase.RESTING
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (setIndex == 4) "Finish workout" else "Set done — start rest")
                    }
                }

                Phase.RESTING -> {
                    Text("Rest", style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(16.dp))
                    Box(contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(modifier = Modifier.size(140.dp), strokeWidth = 6.dp)
                        Text("${restRemaining}s", style = MaterialTheme.typography.displayLarge)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Next: set ${setIndex + 2} of 5, target ${session.targetReps.getOrElse(setIndex + 1) { 0 }}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(32.dp))
                    OutlinedButton(onClick = {
                        setIndex++
                        phase = Phase.SET
                    }, modifier = Modifier.fillMaxWidth()) {
                        Text("Skip rest")
                    }

                    LaunchedEffect(setIndex, phase) {
                        while (restRemaining > 0) {
                            delay(1000)
                            restRemaining--
                        }
                        if (phase == Phase.RESTING) {
                            setIndex++
                            phase = Phase.SET
                        }
                    }
                }

                Phase.DONE -> {
                    Text("Workout complete", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Total: ${loggedReps.value.sum()} reps",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Spacer(Modifier.height(32.dp))
                    Button(onClick = { onFinished(loggedReps.value.toList()) }, modifier = Modifier.fillMaxWidth()) {
                        Text("Save and return")
                    }
                }
            }
        }
    }
}
