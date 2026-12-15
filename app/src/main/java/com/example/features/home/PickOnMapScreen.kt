package com.example.features.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.l10n.strings
import com.example.core.model.GeoPoint
import com.example.ui.components.TripBottomSheetCard
import com.example.ui.components.Za2zo2aMap
import com.example.ui.components.Za2zo2aPrimaryButton
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun PickOnMapScreen(
    target: String,
    homeViewModel: HomeViewModel,
    onBack: () -> Unit,
    onConfirmed: () -> Unit
) {
    val s = strings
    val state by homeViewModel.uiState.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()

    var pinnedPoint by remember {
        mutableStateOf(
            when (target) {
                "pickup" -> state.pickup ?: state.currentLocation
                else -> state.destination ?: state.currentLocation
            }
        )
    }
    var resolvedAddress by remember { mutableStateOf(pinnedPoint.address ?: s.pinnedLocation) }
    var showSavePrompt by remember { mutableStateOf(false) }
    var selectedSaveCategory by remember { mutableStateOf("Home") }
    var customLabel by remember { mutableStateOf("") }

    LaunchedEffect(pinnedPoint.lat, pinnedPoint.lng) {
        delay(350)
        resolvedAddress = homeViewModel.reverseGeocode(pinnedPoint)
    }

    fun finalizeLocation(saveAs: String? = null) {
        val finalPoint = pinnedPoint.copy(address = resolvedAddress)
        if (!saveAs.isNullOrBlank()) {
            homeViewModel.savePlace(saveAs, resolvedAddress, finalPoint.lat, finalPoint.lng)
        }
        when (target) {
            "pickup" -> homeViewModel.setPickup(finalPoint)
            "home" -> {
                homeViewModel.savePlace("Home", resolvedAddress, finalPoint.lat, finalPoint.lng)
                homeViewModel.setDestination(finalPoint)
            }
            "work" -> {
                homeViewModel.savePlace("Work", resolvedAddress, finalPoint.lat, finalPoint.lng)
                homeViewModel.setDestination(finalPoint)
            }
            "add_saved" -> {
                homeViewModel.savePlace(
                    saveAs ?: resolvedAddress.substringBefore(",").take(20),
                    resolvedAddress,
                    finalPoint.lat,
                    finalPoint.lng
                )
            }
            else -> homeViewModel.setDestination(finalPoint)
        }
        onConfirmed()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Za2zo2aMap(
            center = pinnedPoint,
            initialZoom = 15,
            userLocation = state.currentLocation,
            showZoomControls = true,
            onCenterChanged = { newCenter ->
                pinnedPoint = GeoPoint(newCenter.lat, newCenter.lng)
            },
            onMapTapped = { tapped ->
                pinnedPoint = GeoPoint(tapped.lat, tapped.lng)
                scope.launch {
                    resolvedAddress = homeViewModel.reverseGeocode(pinnedPoint)
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        // Center Crosshair Pin
        Icon(
            imageVector = Icons.Filled.LocationOn,
            contentDescription = s.pinnedLocation,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .align(Alignment.Center)
                .offset(y = (-20).dp)
                .size(44.dp)
        )

        // Top Floating Back Bar
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 4.dp
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("pick_map_back")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Spacer(modifier = Modifier.size(12.dp))
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 4.dp
            ) {
                Text(
                    text = s.pickDestinationTitle,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                )
            }
        }

        // Bottom Confirmation / Optional Save Card
        Box(modifier = Modifier.align(Alignment.BottomCenter)) {
            TripBottomSheetCard {
                if (!showSavePrompt) {
                    Text(
                        text = s.pickTapToPick,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = resolvedAddress,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Za2zo2aPrimaryButton(
                        text = s.pickConfirmLocation,
                        onClick = {
                            if (target == "destination" || target == "add_saved") {
                                showSavePrompt = true
                            } else {
                                finalizeLocation()
                            }
                        },
                        testTag = "pick_map_confirm"
                    )
                } else {
                    Text(
                        text = s.saveLocationTitle,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Home" to s.homeSavedHome, "Work" to s.homeSavedWork, "Other" to s.saveLocationOther)
                            .forEach { (key, label) ->
                                FilterChip(
                                    selected = selectedSaveCategory == key,
                                    onClick = { selectedSaveCategory = key },
                                    label = { Text(label) }
                                )
                            }
                    }
                    if (selectedSaveCategory == "Other") {
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = customLabel,
                            onValueChange = { customLabel = it },
                            placeholder = { Text(s.saveLocationLabelHint) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (target != "add_saved") {
                            TextButton(
                                onClick = { finalizeLocation(null) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(s.saveLocationSkip)
                            }
                        }
                        Za2zo2aPrimaryButton(
                            text = s.actionSave,
                            onClick = {
                                val label = if (selectedSaveCategory == "Other") {
                                    customLabel.trim().ifBlank { s.saveLocationOther }
                                } else selectedSaveCategory
                                finalizeLocation(label)
                            },
                            modifier = Modifier.weight(1.6f),
                            testTag = "pick_map_save_place"
                        )
                    }
                }
            }
        }
    }
}
