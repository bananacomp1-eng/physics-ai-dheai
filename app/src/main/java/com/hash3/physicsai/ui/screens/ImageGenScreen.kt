package com.hash3.physicsai.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImageGenScreen(
    onBackClicked: () -> Unit
) {
    var frequency by remember { mutableStateOf(2f) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Simulations & Wave Functions") },
                navigationIcon = {
                    IconButton(onClick = onBackClicked) {
                        Icon(Icons.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Harmonic Oscillator Wavefunction",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Real-time interactive quantum wave simulation",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(32.dp))

            ElevatedCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.elevatedCardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val primaryColor = MaterialTheme.colorScheme.primary
                    val secondaryColor = MaterialTheme.colorScheme.secondary

                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val width = size.width
                        val height = size.height
                        val midY = height / 2

                        // Axis
                        drawLine(
                            color = Color.Gray,
                            start = Offset(0f, midY),
                            end = Offset(width, midY),
                            strokeWidth = 2f
                        )

                        val wavePath = Path()
                        val probabilityPath = Path()

                        val step = 4f
                        var x = 0f
                        while (x <= width) {
                            val angle = (x / width) * 4f * Math.PI.toFloat() * frequency
                            val y = midY - sin(angle) * 80f
                            val probY = midY - (sin(angle) * sin(angle)) * 60f

                            if (x == 0f) {
                                wavePath.moveTo(x, y)
                                probabilityPath.moveTo(x, probY)
                            } else {
                                wavePath.lineTo(x, y)
                                probabilityPath.lineTo(x, probY)
                            }
                            x += step
                        }

                        drawPath(
                            path = wavePath,
                            color = primaryColor,
                            style = Stroke(width = 4f)
                        )
                        drawPath(
                            path = probabilityPath,
                            color = secondaryColor.copy(alpha = 0.6f),
                            style = Stroke(width = 3f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = "Frequency Multiplier: ${frequency.toInt()}x",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(8.dp))
            Slider(
                value = frequency,
                onValueChange = { frequency = it },
                valueRange = 1f..10f,
                steps = 8
            )
        }
    }
}
