package com.example.carelink.data

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class CareLinkDatabaseHelper(context: Context) : SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {

    override fun onCreate(db: SQLiteDatabase) { // Creates the local SQLite database tables when the app is first installed.
        db.execSQL("""
            CREATE TABLE users (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                email TEXT NOT NULL UNIQUE,
                password TEXT NOT NULL,
                role TEXT NOT NULL
            )
        """.trimIndent())

        db.execSQL("""
            CREATE TABLE requests (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                title TEXT NOT NULL,
                description TEXT NOT NULL,
                category TEXT NOT NULL,
                address TEXT NOT NULL,
                optionalNotes TEXT,
                status TEXT NOT NULL,
                priority TEXT,
                deadline TEXT,
                assignedWorkerId INTEGER,
                createdByUserId INTEGER NOT NULL,
                groupName TEXT,
                internalNotes TEXT,
                outcomeNotes TEXT,
                escalationReason TEXT
            )
        """.trimIndent())

        db.execSQL("""
            CREATE TABLE status_history (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                requestId INTEGER NOT NULL,
                status TEXT NOT NULL,
                changedByUserId INTEGER NOT NULL,
                timestamp TEXT NOT NULL
            )
        """.trimIndent())

        db.execSQL("""
            CREATE TABLE audit_log (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                requestId INTEGER,
                action TEXT NOT NULL,
                userId INTEGER NOT NULL,
                timestamp TEXT NOT NULL,
                details TEXT
            )
        """.trimIndent())

        db.execSQL("CREATE INDEX idx_requests_status ON requests(status)")
        db.execSQL("CREATE INDEX idx_requests_deadline ON requests(deadline)")
        db.execSQL("CREATE INDEX idx_users_role ON users(role)")
        seedUsers(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS audit_log")
        db.execSQL("DROP TABLE IF EXISTS status_history")
        db.execSQL("DROP TABLE IF EXISTS requests")
        db.execSQL("DROP TABLE IF EXISTS users")
        onCreate(db)
    }

    private fun seedUsers(db: SQLiteDatabase) { // Adds default users for each role
        listOf(
            User(0, "Resident User", "resident@test.com", "1234", ROLE_RESIDENT),
            User(0, "Care Coordinator", "coordinator@test.com", "1234", ROLE_COORDINATOR),
            User(0, "Support Worker", "worker@test.com", "1234", ROLE_WORKER),
            User(0, "Safeguarding Reviewer", "reviewer@test.com", "1234", ROLE_REVIEWER)
        ).forEach { user ->
            val cv = ContentValues().apply {
                put("name", user.name)
                put("email", user.email)
                put("password", user.password)
                put("role", user.role)
            }
            db.insert("users", null, cv)
        }
    }

    fun login(email: String, password: String): User? {// Checks the entered email and password against the databse
        val cursor = readableDatabase.rawQuery(
            "SELECT * FROM users WHERE email = ? AND password = ?",
            arrayOf(email.trim(), password.trim())
        )
        cursor.use { return if (it.moveToFirst()) userFromCursor(it) else null }
    }

    fun getWorkers(): List<User> = getUsersByRole(ROLE_WORKER)

    private fun getUsersByRole(role: String): List<User> {
        val users = mutableListOf<User>()
        val cursor = readableDatabase.rawQuery("SELECT * FROM users WHERE role = ?", arrayOf(role))
        cursor.use { while (it.moveToNext()) users.add(userFromCursor(it)) }
        return users
    }

    fun createDraft(userId: Int, title: String, description: String, category: String, address: String, notes: String): Long {  // Saves a welfare request as a draft so the resident can review it before submitting
        val db = writableDatabase
        val requestId = db.insert("requests", null, ContentValues().apply {
            put("title", title)
            put("description", description)
            put("category", category)
            put("address", address)
            put("optionalNotes", notes)
            put("status", STATUS_DRAFT)
            put("priority", "")
            put("deadline", "")
            put("createdByUserId", userId)
            put("groupName", "")
            put("internalNotes", "")
            put("outcomeNotes", "")
            put("escalationReason", "")
        })
        addStatus(db, requestId.toInt(), STATUS_DRAFT, userId)
        addAudit(db, requestId.toInt(), "Draft created", userId, "Resident created a draft welfare request.")
        return requestId
    }

    fun submitRequest(requestId: Int, userId: Int) { // Changes a draft request to submitted and locks it from resident editing
        val db = writableDatabase
        db.update("requests", ContentValues().apply { put("status", STATUS_SUBMITTED) }, "id=?", arrayOf(requestId.toString()))
        addStatus(db, requestId, STATUS_SUBMITTED, userId)
        addAudit(db, requestId, "Request submitted", userId, "Draft was submitted and locked for the resident.")
    }

    fun deleteDraft(requestId: Int, userId: Int) {// Allows a resident to delete a request only while it is still in draft status
        writableDatabase.delete("requests", "id=? AND status=?", arrayOf(requestId.toString(), STATUS_DRAFT))
        addAudit(writableDatabase, requestId, "Draft deleted", userId, "Resident deleted an unsubmitted draft.")
    }

    fun residentRequests(userId: Int): List<CareRequest> = queryRequests(
        "SELECT * FROM requests WHERE createdByUserId = ? ORDER BY id DESC", arrayOf(userId.toString())
    )

    fun coordinatorRequests(statusFilter: String, priorityFilter: String): List<CareRequest> { // requests for the coordinator and applies basic status and priority filters
        val conditions = mutableListOf("status != ?")
        val args = mutableListOf(STATUS_DRAFT)
        if (statusFilter.isNotBlank() && statusFilter != "All") { conditions.add("status = ?"); args.add(statusFilter) }
        if (priorityFilter.isNotBlank() && priorityFilter != "All") { conditions.add("priority = ?"); args.add(priorityFilter) }
        return queryRequests("SELECT * FROM requests WHERE ${conditions.joinToString(" AND ")} ORDER BY deadline ASC, id DESC", args.toTypedArray())
    }

    fun assignRequest(requestId: Int, coordinatorId: Int, priority: String, deadline: String, workerId: Int, internalNotes: String, groupName: String) {//  a submitted request to a worker with a priority and deadline
        val db = writableDatabase
        val cv = ContentValues().apply {
            put("status", STATUS_ASSIGNED)
            put("priority", priority)
            put("deadline", deadline)
            put("assignedWorkerId", workerId)
            put("internalNotes", internalNotes)
            put("groupName", groupName)
        }
        db.update("requests", cv, "id=?", arrayOf(requestId.toString()))
        addStatus(db, requestId, STATUS_ASSIGNED, coordinatorId)
        addAudit(db, requestId, "Request assigned", coordinatorId, "Priority $priority, deadline $deadline, worker ID $workerId.")
    }

    fun workerVisits(workerId: Int): List<CareRequest> = queryRequests( // Loads only the visits assigned to the worker
        "SELECT * FROM requests WHERE assignedWorkerId = ? AND status = ? ORDER BY priority DESC, deadline ASC",
        arrayOf(workerId.toString(), STATUS_ASSIGNED)
    )

    fun completeVisit(requestId: Int, workerId: Int, notes: String): Boolean { // Marks a visit as completed only if the worker has entered outcome notes
        if (notes.trim().isEmpty()) return false
        val db = writableDatabase
        db.update("requests", ContentValues().apply {
            put("status", STATUS_COMPLETED)
            put("outcomeNotes", notes.trim())
        }, "id=?", arrayOf(requestId.toString()))
        addStatus(db, requestId, STATUS_COMPLETED, workerId)
        addAudit(db, requestId, "Visit completed", workerId, "Support worker recorded outcome notes.")
        return true
    }

    fun completedForReview(): List<CareRequest> = queryRequests( // Loads completed visits that are waiting for safeguarding review
        "SELECT * FROM requests WHERE status = ? ORDER BY deadline ASC", arrayOf(STATUS_COMPLETED)
    )

    fun verifyRequest(requestId: Int, reviewerId: Int) {// Allows the reviewer to approve the completed visit outcome
        val db = writableDatabase
        db.update("requests", ContentValues().apply { put("status", STATUS_VERIFIED) }, "id=?", arrayOf(requestId.toString()))
        addStatus(db, requestId, STATUS_VERIFIED, reviewerId)
        addAudit(db, requestId, "Outcome verified", reviewerId, "Reviewer verified the completed visit.")
    }

    fun escalateRequest(requestId: Int, reviewerId: Int, reason: String) { // Allows reviewer to escalate a case with a recorded reason.
        val db = writableDatabase
        db.update("requests", ContentValues().apply {
            put("status", STATUS_ESCALATED)
            put("escalationReason", reason)
        }, "id=?", arrayOf(requestId.toString()))
        addStatus(db, requestId, STATUS_ESCALATED, reviewerId)
        addAudit(db, requestId, "Case escalated", reviewerId, "Escalation reason: $reason")
    }

    fun auditLog(requestId: Int): List<AuditEntry> {
        val logs = mutableListOf<AuditEntry>()
        val cursor = readableDatabase.rawQuery(
            "SELECT * FROM audit_log WHERE requestId = ? ORDER BY id ASC", arrayOf(requestId.toString())
        )
        cursor.use {
            while (it.moveToNext()) logs.add(AuditEntry(
                it.getString(it.getColumnIndexOrThrow("action")),
                it.getInt(it.getColumnIndexOrThrow("userId")),
                it.getString(it.getColumnIndexOrThrow("timestamp")),
                it.getString(it.getColumnIndexOrThrow("details")) ?: ""
            ))
        }
        return logs
    }

    fun statusHistory(requestId: Int): List<StatusEntry> {
        val history = mutableListOf<StatusEntry>()
        val cursor = readableDatabase.rawQuery(
            "SELECT * FROM status_history WHERE requestId = ? ORDER BY id ASC", arrayOf(requestId.toString())
        )
        cursor.use {
            while (it.moveToNext()) history.add(StatusEntry(
                it.getString(it.getColumnIndexOrThrow("status")),
                it.getInt(it.getColumnIndexOrThrow("changedByUserId")),
                it.getString(it.getColumnIndexOrThrow("timestamp"))
            ))
        }
        return history
    }

    private fun addStatus(db: SQLiteDatabase, requestId: Int, status: String, userId: Int) { // Records every status change with the user ID and timestamp for the timeline
        db.insert("status_history", null, ContentValues().apply {
            put("requestId", requestId)
            put("status", status)
            put("changedByUserId", userId)
            put("timestamp", now())
        })
    }

    private fun addAudit(db: SQLiteDatabase, requestId: Int, action: String, userId: Int, details: String) {// shows entry showing who performed an action and when
        db.insert("audit_log", null, ContentValues().apply {
            put("requestId", requestId)
            put("action", action)
            put("userId", userId)
            put("timestamp", now())
            put("details", details)
        })
    }

    private fun queryRequests(sql: String, args: Array<String>): List<CareRequest> {
        val requests = mutableListOf<CareRequest>()
        val cursor = readableDatabase.rawQuery(sql, args)
        cursor.use { while (it.moveToNext()) requests.add(requestFromCursor(it)) }
        return requests
    }

    fun deadlineText(deadline: String): String {// Converts the saved deadline date into text such as "Due in 2 days" or "Overdue"
        if (deadline.isBlank()) return "No deadline set"
        return try {
            val days = java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(), LocalDate.parse(deadline))
            when {
                days < 0 -> "Overdue by ${-days} day(s)"
                days == 0L -> "Due today"
                days == 1L -> "Due in 1 day"
                else -> "Due in $days days"
            }
        } catch (e: Exception) { "Invalid deadline" }
    }

    private fun userFromCursor(c: Cursor): User = User(
        c.getInt(c.getColumnIndexOrThrow("id")),
        c.getString(c.getColumnIndexOrThrow("name")),
        c.getString(c.getColumnIndexOrThrow("email")),
        c.getString(c.getColumnIndexOrThrow("password")),
        c.getString(c.getColumnIndexOrThrow("role"))
    )

    private fun requestFromCursor(c: Cursor): CareRequest = CareRequest(
        c.getInt(c.getColumnIndexOrThrow("id")),
        c.getString(c.getColumnIndexOrThrow("title")),
        c.getString(c.getColumnIndexOrThrow("description")),
        c.getString(c.getColumnIndexOrThrow("category")),
        c.getString(c.getColumnIndexOrThrow("address")),
        c.getString(c.getColumnIndexOrThrow("optionalNotes")) ?: "",
        c.getString(c.getColumnIndexOrThrow("status")),
        c.getString(c.getColumnIndexOrThrow("priority")) ?: "",
        c.getString(c.getColumnIndexOrThrow("deadline")) ?: "",
        if (c.isNull(c.getColumnIndexOrThrow("assignedWorkerId"))) null else c.getInt(c.getColumnIndexOrThrow("assignedWorkerId")),
        c.getInt(c.getColumnIndexOrThrow("createdByUserId")),
        c.getString(c.getColumnIndexOrThrow("groupName")) ?: "",
        c.getString(c.getColumnIndexOrThrow("internalNotes")) ?: "",
        c.getString(c.getColumnIndexOrThrow("outcomeNotes")) ?: "",
        c.getString(c.getColumnIndexOrThrow("escalationReason")) ?: ""
    )

    private fun now(): String = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))

    companion object {
        private const val DB_NAME = "carelink.db"
        private const val DB_VERSION = 1
        const val ROLE_RESIDENT = "Resident"
        const val ROLE_COORDINATOR = "Coordinator"
        const val ROLE_WORKER = "Worker"
        const val ROLE_REVIEWER = "Reviewer"
        const val STATUS_DRAFT = "Draft"
        const val STATUS_SUBMITTED = "Submitted"
        const val STATUS_ASSIGNED = "Assigned"
        const val STATUS_COMPLETED = "Visit Completed"
        const val STATUS_VERIFIED = "Verified"
        const val STATUS_ESCALATED = "Escalated"
    }
}
