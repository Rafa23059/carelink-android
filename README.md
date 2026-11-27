# CareLink

An Android app for managing non-emergency welfare check requests for vulnerable residents. Built in Kotlin with Jetpack Compose for the Mobile Application Development module (CSY2091) at the University of Northampton.

## How it works

Each user role gets its own dashboard, and a request moves through a set workflow.

1. A **resident or carer** creates a welfare request, saves it as a draft and submits it. Once submitted it is locked.
2. A **care coordinator** reviews it, sets the priority and deadline, and assigns a support worker.
3. A **community support worker** visits, records outcome notes and marks the visit as completed.
4. A **safeguarding reviewer** verifies the outcome or escalates the case with a reason.

## Features

- Email and password login, with the session remembered when the app is reopened
- Role-based dashboards and actions for four user roles
- Local SQLite database for users, requests, status history and audit logs
- Parameterised SQL queries throughout
- Timestamped audit log recording who did what on every request
- Status timeline and deadline text such as "Due in 2 days"
- Filters by status and priority for coordinators

## Demo accounts

| Role | Email | Password |
| --- | --- | --- |
| Resident / Carer | resident@test.com | 1234 |
| Care Coordinator | coordinator@test.com | 1234 |
| Community Support Worker | worker@test.com | 1234 |
| Safeguarding Reviewer | reviewer@test.com | 1234 |

These are seeded test accounts for the demo only.

## Running it

Open the project in Android Studio and run it on an emulator or device with Android 8.0 (API 26) or later.

## Tech

Kotlin, Jetpack Compose, Material 3, Navigation Compose, SQLite (SQLiteOpenHelper), SharedPreferences
