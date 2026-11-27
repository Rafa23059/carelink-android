package com.example.carelink.data

data class User(
    val id: Int,
    val name: String,
    val email: String,
    val password: String,
    val role: String
)

data class CareRequest(
    val id: Int,
    val title: String,
    val description: String,
    val category: String,
    val address: String,
    val optionalNotes: String,
    val status: String,
    val priority: String,
    val deadline: String,
    val assignedWorkerId: Int?,
    val createdByUserId: Int,
    val groupName: String,
    val internalNotes: String,
    val outcomeNotes: String,
    val escalationReason: String
)

data class StatusEntry(
    val status: String,
    val changedByUserId: Int,
    val timestamp: String
)

data class AuditEntry(
    val action: String,
    val userId: Int,
    val timestamp: String,
    val details: String
)
