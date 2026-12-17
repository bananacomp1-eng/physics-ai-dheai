package com.hash3.physicsai.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImageGenScreen(
    onOpenDrawer: () -> Unit
) {
    var prompt by remember { mutableStateOf("") }
    var selectedDiagram by remember { mutableStateOf<String?>(null) }
    var isGenerating by remember { mutableStateOf(false) }

    val sampleDiagrams = listOf(
        "Quantum Wavefunction Superposition" to "https://picsum.photos/seed/physics1/600/400",
        "Black Hole Event Horizon" to "https://picsum.photos/seed/physics2/600/400",
        "Double Slit Interference Pattern" to "https://picsum.photos/seed/physics3/600/400",
        "Magnetic Field Lines Toroid" to "https://picsum.photos/seed/physics4/600/400"
    )

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Physics Diagram Generator") },
                navigationIcon = {
                    IconButton(onClick = onOpenDrawer) {
                        Icon(imageVector = Icons.Rounded.Menu, contentDescription = "Menu")
                    }
                }
            )
        }
    ) { paddingVals ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingVals)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = prompt,
                onValueChange = { prompt = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Describe physics diagram (e.g., cyclotron accelerator)...") },
                shape = MaterialTheme.shapes.medium
            )

            Button(
                onClick = {
                    if (prompt.isNotBlank()) {
                        isGenerating = true
                        selectedDiagram = "https://picsum.photos/seed/${prompt.hashCode()}/600/400"
                        isGenerating = false
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium
            ) {
                Icon(imageVector = Icons.Rounded.AutoAwesome, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Generate Diagram")
            }

            if (isGenerating) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            if (selectedDiagram != null) {
                ElevatedCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(240.dp),
                    shape = MaterialTheme.shapes.large
                ) {
                    AsyncImage(
                        model = selectedDiagram,
                        contentDescription = "Generated Diagram",
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Preset Physics Visualizations",
                style = MaterialTheme.typography.titleLarge
            )

            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                sampleDiagrams.forEach { (title, url) ->
                    Surface(
                        onClick = { selectedDiagram = url },
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Image,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(text = title, style = MaterialTheme.typography.bodyLarge)
                            }
                            Icon(imageVector = Icons.Rounded.ChevronRight, contentDescription = null)
                        }
                    }
                }
            }
        }
    }
}
