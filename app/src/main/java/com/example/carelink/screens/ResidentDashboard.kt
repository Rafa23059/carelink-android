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

@Composable //resident screen
fun ResidentDashboard(database: CareLinkDatabaseHelper, session: SessionManager, navController: NavHostController) {
    var refresh by remember { mutableStateOf(0) }
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("routine check") }
    var address by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    val requests = remember(refresh) { database.residentRequests(session.userId()) }

    Column(modifier = Modifier.fillMaxSize()) {
        DashboardHeader("Resident / Carer Dashboard", session, navController)
        LazyColumn(modifier = Modifier.fillMaxSize().padding(8.dp)) {
            item {
                Card(modifier = Modifier.fillMaxWidth().padding(8.dp)) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Create Welfare Request Draft", style = MaterialTheme.typography.titleMedium)
                        OutlinedTextField(title, { title = it }, label = { Text("Title") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(description, { description = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(category, { category = it }, label = { Text("Category") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(address, { address = it }, label = { Text("Resident address") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(notes, { notes = it }, label = { Text("Optional notes") }, modifier = Modifier.fillMaxWidth())
                        if (message.isNotBlank()) {
                            Text(
                                text = message,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                        Button(onClick = {
                            if (title.isBlank() || description.isBlank() || address.isBlank()) {
                                message = "Title, description and address are required."
                            } else {
                                database.createDraft(session.userId(), title, description, category, address, notes)
                                title = ""; description = ""; address = ""; notes = ""
                                message = "Draft saved. Submit it below when ready."
                                refresh++
                            }
                        }, modifier = Modifier.padding(top = 8.dp).fillMaxWidth()) { Text("Save Draft") }
                    }
                }
                Text("My Requests", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(8.dp))
            }
            items(requests) { req ->
                RequestCard(req, database) {
                    if (req.status == CareLinkDatabaseHelper.STATUS_DRAFT) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = { database.submitRequest(req.id, session.userId()); refresh++ }) { Text("Submit") }
                            OutlinedButton(onClick = { database.deleteDraft(req.id, session.userId()); refresh++ }) { Text("Delete Draft") }
                        }
                    }
                    val history = database.statusHistory(req.id)
                    if (history.isNotEmpty()) {
                        Text("Status timeline:", style = MaterialTheme.typography.titleSmall)
                        history.forEach { Text("- ${it.status} (${it.timestamp})") }
                    }
                }
            }
        }
    }
}
