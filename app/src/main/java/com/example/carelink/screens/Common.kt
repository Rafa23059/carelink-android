package com.example.carelink.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.carelink.data.CareLinkDatabaseHelper
import com.example.carelink.data.CareRequest
import com.example.carelink.data.SessionManager
import com.example.carelink.navigation.logout

@Composable
fun DashboardHeader(title: String, session: SessionManager, navController: NavHostController) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(35.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(title, style = MaterialTheme.typography.titleLarge)
            Text("Logged in: ${session.name()}")
        }

        Button(
            onClick = { logout(session, navController) }
        ) {
            Text("Logout")
        }
    }
}

@Composable
fun RequestCard(request: CareRequest, database: CareLinkDatabaseHelper, content: @Composable ColumnScope.() -> Unit = {}) {
    Card(modifier = Modifier.fillMaxWidth().padding(8.dp)) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text("#${request.id} - ${request.title}", style = MaterialTheme.typography.titleMedium)
            Text("Category: ${request.category}")
            Text("Status: ${request.status}")
            if (request.priority.isNotBlank()) Text("Priority: ${request.priority}")
            Text("Deadline: ${database.deadlineText(request.deadline)}")
            Text("Address: ${request.address}")
            if (request.description.isNotBlank()) Text("Description: ${request.description}")
            if (request.optionalNotes.isNotBlank()) Text("Resident notes: ${request.optionalNotes}")
            Spacer(modifier = Modifier.height(8.dp))
            content()
        }
    }
}
