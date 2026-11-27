package com.example.carelink

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.example.carelink.data.CareLinkDatabaseHelper
import com.example.carelink.data.SessionManager
import com.example.carelink.navigation.CareLinkNavigation

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val database = CareLinkDatabaseHelper(this)
        val session = SessionManager(this)

        setContent {
            MaterialTheme {
                Surface {
                    CareLinkNavigation(database = database, session = session)
                }
            }
        }
    }
}
