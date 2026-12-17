package com.hash3.physicsai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.hash3.physicsai.navigation.AppNavigation
import com.hash3.physicsai.ui.theme.PhysicsAITheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PhysicsAITheme {
                AppNavigation()
            }
        }
    }
}
