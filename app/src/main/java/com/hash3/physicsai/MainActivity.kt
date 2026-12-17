package com.hash3.physicsai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.hash3.physicsai.navigation.AppNavigation
import com.hash3.physicsai.ui.theme.PhysicsAITheme
import com.hash3.physicsai.ui.viewmodel.PhysicsViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: PhysicsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PhysicsAITheme {
                AppNavigation(viewModel = viewModel)
            }
        }
    }
}
