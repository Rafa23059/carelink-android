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

@Composable //worker screen
fun WorkerDashboard(database: CareLinkDatabaseHelper, session: SessionManager, navController: NavHostController) {
    var refresh by remember { mutableStateOf(0) }
    val visits = remember(refresh) { database.workerVisits(session.userId()) }

    Column(modifier = Modifier.fillMaxSize()) {
        DashboardHeader("Community Support Worker Dashboard", session, navController)
        LazyColumn(modifier = Modifier.fillMaxSize().padding(8.dp)) {
            item { Text("My Assigned Visits", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(8.dp)) }
            items(visits) { req ->
                var notes by remember(req.id) { mutableStateOf("") }
                var error by remember(req.id) { mutableStateOf("") }
                RequestCard(req, database) {
                    OutlinedTextField(notes, { notes = it }, label = { Text("Outcome notes required") }, modifier = Modifier.fillMaxWidth())
                    if (error.isNotBlank()) Text(error, color = MaterialTheme.colorScheme.error)
                    Button(onClick = {
                        val ok = database.completeVisit(req.id, session.userId(), notes)
                        if (!ok) error = "Outcome notes are required before completion."
                        else refresh++
                    }, modifier = Modifier.padding(top = 8.dp).fillMaxWidth()) { Text("Mark Visit Completed") }
                }
            }
        }
    }
}
