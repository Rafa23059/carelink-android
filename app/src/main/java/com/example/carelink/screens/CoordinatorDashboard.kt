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

@Composable //coordination screen
fun CoordinatorDashboard(database: CareLinkDatabaseHelper, session: SessionManager, navController: NavHostController) {
    var refresh by remember { mutableStateOf(0) }
    var statusFilter by remember { mutableStateOf("All") }
    var priorityFilter by remember { mutableStateOf("All") }
    val requests = remember(refresh, statusFilter, priorityFilter) { database.coordinatorRequests(statusFilter, priorityFilter) }
    val workers = remember(refresh) { database.getWorkers() }

    Column(modifier = Modifier.fillMaxSize()) {
        DashboardHeader("Care Coordinator Dashboard", session, navController)
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(statusFilter, { statusFilter = it }, label = { Text("Status filter") }, modifier = Modifier.weight(1f))
            OutlinedTextField(priorityFilter, { priorityFilter = it }, label = { Text("Priority filter") }, modifier = Modifier.weight(1f))
        }
        LazyColumn(modifier = Modifier.fillMaxSize().padding(8.dp)) {
            items(requests) { req ->
                var priority by remember(req.id) { mutableStateOf(if (req.priority.isBlank()) "Medium" else req.priority) }
                var deadline by remember(req.id) { mutableStateOf(if (req.deadline.isBlank()) java.time.LocalDate.now().plusDays(2).toString() else req.deadline) }
                var workerId by remember(req.id) { mutableStateOf((workers.firstOrNull()?.id ?: 3).toString()) }
                var groupName by remember(req.id) { mutableStateOf(req.groupName) }
                var internalNotes by remember(req.id) { mutableStateOf(req.internalNotes) }
                var message by remember(req.id) { mutableStateOf("") }

                RequestCard(req, database) {
                    Text("Assign / Prioritise", style = MaterialTheme.typography.titleSmall)
                    OutlinedTextField(priority, { priority = it }, label = { Text("Priority: Low / Medium / High") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(deadline, { deadline = it }, label = { Text("Deadline yyyy-mm-dd") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(workerId, { workerId = it }, label = { Text("Worker ID") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(groupName, { groupName = it }, label = { Text("Group name / same address") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(internalNotes, { internalNotes = it }, label = { Text("Internal notes") }, modifier = Modifier.fillMaxWidth())
                    if (workers.isNotEmpty()) Text("Available worker: ${workers.first().name} ID ${workers.first().id}")
                    if (message.isNotBlank()) Text(message)
                    Button(onClick = {
                        val id = workerId.toIntOrNull()
                        if (id == null || priority.isBlank() || deadline.isBlank()) {
                            message = "Priority, deadline and valid worker ID are required."
                        } else {
                            database.assignRequest(req.id, session.userId(), priority, deadline, id, internalNotes, groupName)
                            message = "Request assigned."
                            refresh++
                        }
                    }, modifier = Modifier.padding(top = 8.dp).fillMaxWidth()) { Text("Assign Worker") }
                }
            }
        }
    }
}
