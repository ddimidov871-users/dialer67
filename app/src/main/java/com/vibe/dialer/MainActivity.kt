package com.vibe.dialer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import android.app.role.RoleManager
import android.content.Context
import android.os.Build
import com.vibe.dialer.ui.AppTheme
import com.vibe.dialer.ui.DialerApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Ask the user to make Expressive Phone the default dialer.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roleManager = getSystemService(Context.ROLE_SERVICE) as RoleManager
            if (roleManager.isRoleAvailable(RoleManager.ROLE_DIALER) &&
                !roleManager.isRoleHeld(RoleManager.ROLE_DIALER)) {
                startActivity(roleManager.createRequestRoleIntent(RoleManager.ROLE_DIALER))
            }
        }
        val initial = intent?.data
            ?.takeIf { it.scheme == "tel" }
            ?.schemeSpecificPart
            .orEmpty()
        setContent {
            AppTheme {
                DialerApp(initialNumber = initial)
            }
        }
    }
} 
