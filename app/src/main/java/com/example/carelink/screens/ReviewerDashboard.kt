package com.example.carelink.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.carelink.data.CareLinkDatabaseHelper
import com.example.carelink.data.SessionManager

@Composable //reviewer screen
fun ReviewerDashboard(database: CareLinkDatabaseHelper, session: SessionManager, navController: NavHostController) {
    var refresh by remember { mutableStateOf(0) }
    val completed = remember(refresh) { database.completedForReview() }

    Column(modifier = Modifier.fillMaxSize()) {
        DashboardHeader("Safeguarding Reviewer Dashboard", session, navController)
        LazyColumn(modifier = Modifier.fillMaxSize().padding(8.dp)) {
            item { Text("Completed Visits Awaiting Review", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(8.dp)) }
            items(completed) { req ->
                var reason by remember(req.id) { mutableStateOf("Safeguarding concern") }
                RequestCard(req, database) {
                    if (req.outcomeNotes.isNotBlank()) Text("Outcome notes: ${req.outcomeNotes}")
                    OutlinedTextField(reason, { reason = it }, label = { Text("Escalation reason") }, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 8.dp)) {
                        Button(onClick = { database.verifyRequest(req.id, session.userId()); refresh++ }) { Text("Verify") }
                        OutlinedButton(onClick = { database.escalateRequest(req.id, session.userId(), reason); refresh++ }) { Text("Escalate") }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("Audit log", style = MaterialTheme.typography.titleSmall)
                    database.auditLog(req.id).forEach { Text("- ${it.action}: ${it.details} (${it.timestamp})") }
                }
            }
        }
    }
}
