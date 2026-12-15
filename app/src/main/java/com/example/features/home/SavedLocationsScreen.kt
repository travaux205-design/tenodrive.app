package com.example.features.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.l10n.strings
import com.example.core.model.SavedPlace
import com.example.ui.components.EmptyStateView
import com.example.ui.components.Za2zo2aTopBar

@Composable
fun SavedLocationsScreen(
    homeViewModel: HomeViewModel,
    onBack: () -> Unit,
    onAddSavedPlace: () -> Unit,
    onChangeLocation: (String) -> Unit
) {
    val s = strings
    val state by homeViewModel.uiState.collectAsStateWithLifecycle()
    var renamingPlace by remember { mutableStateOf<SavedPlace?>(null) }
    var renameText by remember { mutableStateOf("") }
    var deletingPlace by remember { mutableStateOf<SavedPlace?>(null) }

    LaunchedEffect(Unit) {
        homeViewModel.refreshSavedPlaces()
    }

    Scaffold(
        topBar = {
            Za2zo2aTopBar(title = s.searchSavedPlaces, onBack = onBack)
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddSavedPlace,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
                modifier = Modifier.testTag("saved_places_add_fab")
            ) {
                Icon(Icons.Filled.Add, contentDescription = s.savedAdd)
            }
        }
    ) { padding ->
        if (state.savedPlaces.isEmpty()) {
            EmptyStateView(
                icon = Icons.Filled.LocationOn,
                title = s.savedEmptyTitle,
                subtitle = s.savedEmptyMessage,
                modifier = Modifier.padding(padding).fillMaxSize()
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                items(state.savedPlaces, key = { it.label }) { place ->
                    val icon = when (place.label.lowercase()) {
                        "home" -> Icons.Filled.Home
                        "work" -> Icons.Filled.Work
                        else -> Icons.Filled.LocationOn
                    }
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 1.dp,
                        shadowElevation = 2.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    modifier = Modifier.size(42.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = place.label,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = place.address,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        renamingPlace = place
                                        renameText = place.label
                                    }
                                ) {
                                    Icon(Icons.Filled.Edit, contentDescription = s.savedRename)
                                }
                                IconButton(onClick = { deletingPlace = place }) {
                                    Icon(
                                        Icons.Filled.DeleteOutline,
                                        contentDescription = s.savedDelete,
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            TextButton(
                                onClick = {
                                    val target = when (place.label.lowercase()) {
                                        "home" -> "home"
                                        "work" -> "work"
                                        else -> "add_saved"
                                    }
                                    onChangeLocation(target)
                                }
                            ) {
                                Text(s.savedChangeLocation)
                            }
                        }
                    }
                }
            }
        }
    }

    renamingPlace?.let { place ->
        AlertDialog(
            onDismissRequest = { renamingPlace = null },
            title = { Text(s.savedRenameTitle) },
            text = {
                OutlinedTextField(
                    value = renameText,
                    onValueChange = { renameText = it },
                    label = { Text(s.savedLabel) },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        homeViewModel.renamePlace(place.label, renameText)
                        renamingPlace = null
                    }
                ) { Text(s.actionSave) }
            },
            dismissButton = {
                TextButton(onClick = { renamingPlace = null }) { Text(s.actionCancel) }
            }
        )
    }

    deletingPlace?.let { place ->
        AlertDialog(
            onDismissRequest = { deletingPlace = null },
            title = { Text(s.savedDeleteTitle) },
            text = { Text("${place.label}: ${place.address}") },
            confirmButton = {
                TextButton(
                    onClick = {
                        homeViewModel.deletePlace(place.label)
                        deletingPlace = null
                    }
                ) {
                    Text(s.savedDelete, color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingPlace = null }) { Text(s.actionCancel) }
            }
        )
    }
}
