package com.osakaresearch.rig.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.osakaresearch.rig.robot.MockRobotClient
import com.osakaresearch.rig.robot.PlanningSession

@Composable
fun DebuggerScreen() {
    var sessions by remember { mutableStateOf<List<PlanningSession>>(emptyList()) }
    LaunchedEffect(Unit) { sessions = MockRobotClient.listSessions() }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text(
            "Planner Sessions",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
        )
        Text(
            "Replay. Inspect. Argue with the planner.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
        )
        Spacer(Modifier.height(16.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(sessions) { session -> SessionCard(session) }
        }
    }
}

@Composable
private fun SessionCard(session: PlanningSession) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp),
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                StatusDot(session.success)
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(session.id, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.SemiBold)
                    Text(
                        "${session.robot} · ${session.durationMs} ms · ${session.startedAt}",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            session.events.forEach { evt ->
                Text(
                    "${evt.timestampMs.toString().padStart(5)} ms  [${evt.kind}]  ${evt.detail}",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp,
                )
            }
        }
    }
}

@Composable
private fun StatusDot(ok: Boolean) {
    val color = if (ok) Color(0xFF06D6A0) else Color(0xFFEF476F)
    Surface(
        modifier = Modifier.width(10.dp).height(10.dp),
        color = color,
        shape = RoundedCornerShape(5.dp),
    ) {}
}
