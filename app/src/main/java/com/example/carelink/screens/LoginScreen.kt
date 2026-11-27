package com.example.carelink.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.carelink.data.CareLinkDatabaseHelper
import com.example.carelink.data.SessionManager

@Composable
fun LoginScreen(database: CareLinkDatabaseHelper, session: SessionManager, onLoggedIn: (String) -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.Center) {
        Text("CareLink Login", style = MaterialTheme.typography.headlineMedium)
        Text("Please sign in with the email and password to continue :P")
        Spacer(Modifier.height(16.dp))
        OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email))
        OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Password") }, modifier = Modifier.fillMaxWidth(), visualTransformation = PasswordVisualTransformation())
        if (error.isNotBlank()) Text(error, color = MaterialTheme.colorScheme.error)
        Spacer(Modifier.height(12.dp))
        Button(onClick = {
            if (email.isBlank() || password.isBlank()) {
                error = "Email and password are required."
            } else {
                val user = database.login(email, password)
                if (user == null) error = "Invalid login details."
                else { session.saveSession(user); onLoggedIn(user.role) }
            }
        }, modifier = Modifier.fillMaxWidth()) { Text("Sign in") }
    }
}
