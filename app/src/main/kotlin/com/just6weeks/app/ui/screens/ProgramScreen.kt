package com.just6weeks.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.just6weeks.app.data.ProgressState
import com.just6weeks.app.data.Session

@Composable
fun ProgramScreen(
    sessions: List<Session>,
    progress: ProgressState,
    onBack: () -> Unit,
    onSelectSession: (Int) -> Unit
) {
    val nextUnlockedIndex = sessions.firstOrNull { !progress.isSessionDone(it.index) }?.index ?: (sessions.size + 1)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("6-week plan") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp)
        ) {
            val grouped = sessions.groupBy { it.week }
            grouped.forEach { (week, weekSessions) ->
                item {
                    Text(
                        "Week $week",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                }
                items(weekSessions) { session ->
                    val done = progress.isSessionDone(session.index)
                    val locked = session.index > nextUnlockedIndex
                    SessionRow(
                        session = session,
                        done = done,
                        locked = locked,
                        actualTotal = progress.results[session.index]?.total,
                        onClick = { if (!locked) onSelectSession(session.index) }
                    )
                }
            }
        }
    }
}

@Composable
private fun SessionRow(
    session: Session,
    done: Boolean,
    locked: Boolean,
    actualTotal: Int?,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (done) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface
        ),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text("Day ${session.dayInWeek}", style = MaterialTheme.typography.titleMedium)
                Text(
                    if (done) "Done · $actualTotal reps" else "Target ${session.totalTarget} reps",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = when {
                    done -> Icons.Filled.CheckCircle
                    locked -> Icons.Filled.Lock
                    else -> Icons.Filled.PlayCircle
                },
                contentDescription = null,
                tint = if (done) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
