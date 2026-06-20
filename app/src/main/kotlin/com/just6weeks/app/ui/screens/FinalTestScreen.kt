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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.just6weeks.app.data.WorkoutProgram

@Composable
fun FinalTestScreen(
    existingResult: Int?,
    onSubmit: (Int) -> Unit,
    onBack: () -> Unit
) {
    var reps by remember { mutableIntStateOf(existingResult ?: WorkoutProgram.FINAL_TEST_GOAL) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Final test") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                "Do as many full pushups as you can in one unbroken set.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(32.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { if (reps > 0) reps-- }) {
                    Icon(Icons.Filled.Remove, contentDescription = "Decrease")
                }
                Box(modifier = Modifier.size(120.dp), contentAlignment = Alignment.Center) {
                    Text("$reps", style = MaterialTheme.typography.displayLarge, fontWeight = FontWeight.Black)
                }
                IconButton(onClick = { reps++ }) {
                    Icon(Icons.Filled.Add, contentDescription = "Increase")
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                "reps · goal is ${WorkoutProgram.FINAL_TEST_GOAL}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(40.dp))
            Button(onClick = { onSubmit(reps) }, modifier = Modifier.fillMaxWidth()) {
                Text("Save result")
            }
        }
    }
}
