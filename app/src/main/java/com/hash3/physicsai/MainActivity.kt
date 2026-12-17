package com.hash3.physicsai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.hash3.physicsai.navigation.AppNavigation
import com.hash3.physicsai.ui.theme.PhysicsAITheme
import com.hash3.physicsai.ui.viewmodel.PhysicsViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PhysicsAITheme {
                val viewModel: PhysicsViewModel = viewModel()
                AppNavigation(viewModel = viewModel)
            }
        }
    }
}
