package com.example.features.driver

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.l10n.strings
import com.example.core.location.LocationHelper
import com.example.core.model.GeoPoint
import com.example.core.model.TripStatus
import com.example.ui.components.TripBottomSheetCard
import com.example.ui.components.Za2zo2aMap
import com.example.ui.components.Za2zo2aPrimaryButton
import com.example.ui.components.Za2zo2aTopBar
import com.example.ui.theme.Za2zo2aColors
import java.util.Locale

@Composable
fun DriverTripScreen(
    viewModel: DriverTripViewModel,
    onBackHome: () -> Unit,
    onOpenChat: (String, String) -> Unit,
    onOpenCancelReason: (String) -> Unit
) {
    val s = strings
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val trip = state.trip

    fun openExternalNavigation(target: GeoPoint?) {
        target ?: return
        val gmmIntent = Intent(Intent.ACTION_VIEW, Uri.parse("google.navigation:q=${target.lat},${target.lng}"))
        val geoIntent = Intent(Intent.ACTION_VIEW, Uri.parse("geo:${target.lat},${target.lng}?q=${target.lat},${target.lng}"))
        val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/maps/dir/?api=1&destination=${target.lat},${target.lng}"))
        runCatching { context.startActivity(gmmIntent) }
            .recoverCatching { context.startActivity(geoIntent) }
            .recoverCatching { context.startActivity(webIntent) }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Za2zo2aMap(
            center = trip?.origin ?: state.driverLocation,
            initialZoom = 14,
            pickupLocation = trip?.origin,
            destinationLocation = trip?.destination,
            driverLocation = state.driverLocation,
            routePoints = trip?.routePoints ?: emptyList(),
            modifier = Modifier.fillMaxSize()
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surface, shadowElevation = 4.dp) {
                IconButton(onClick = onBackHome) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
            }
        }

        Box(modifier = Modifier.align(Alignment.BottomCenter)) {
            TripBottomSheetCard {
                when {
                    trip == null -> {
                        Text("Loading trip…", style = MaterialTheme.typography.titleMedium)
                    }
                    trip.status == TripStatus.ACCEPTED -> {
                        val isArrived = trip.rawStatus.equals("arrived", ignoreCase = true)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = if (isArrived) s.driverArrivedAtPickup else s.driverHeadToPickup,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${String.format(Locale.US, "%.0f", trip.fare ?: 0.0)} MAD",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "${trip.riderName ?: "Rider"} · ${trip.origin?.address ?: ""}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = { onOpenChat(trip.id, trip.riderName ?: "Rider") },
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.weight(1f).height(46.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(s.chatTitle)
                            }
                            val riderPhone = trip.riderPhone?.takeIf { it.isNotBlank() }
                            OutlinedButton(
                                onClick = {
                                    riderPhone?.let { phone ->
                                        context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone")))
                                    }
                                },
                                enabled = riderPhone != null,
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.weight(1f).height(46.dp)
                            ) {
                                Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Call")
                            }
                            OutlinedButton(
                                onClick = { openExternalNavigation(trip.origin) },
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.weight(1f).height(46.dp)
                            ) {
                                Icon(Icons.Filled.Navigation, contentDescription = s.driverNavigateToPickup, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Map")
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        if (!isArrived) {
                            Za2zo2aPrimaryButton(
                                text = s.driverArrivedAtPickup,
                                onClick = { viewModel.markArrived() },
                                isLoading = state.isBusy,
                                testTag = "driver_arrived_button"
                            )
                        } else {
                            val mm = state.waitRemainingSeconds / 60
                            val ss = state.waitRemainingSeconds % 60
                            Text(
                                text = "${s.driverEnterPin} · ${String.format(Locale.US, "%02d:%02d", mm, ss)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = state.pinInput,
                                onValueChange = { viewModel.onPinChanged(it) },
                                label = { Text("4-digit PIN") },
                                isError = state.pinError != null,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth().testTag("driver_pin_input")
                            )
                            if (state.pinError != null) {
                                Text(state.pinError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Za2zo2aPrimaryButton(
                                text = s.driverStartTrip,
                                onClick = { viewModel.startTrip() },
                                isLoading = state.isBusy,
                                testTag = "driver_start_trip_button"
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        TextButton(
                            onClick = { onOpenCancelReason(trip.id) },
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        ) {
                            Text(s.tripCancelTrip, color = MaterialTheme.colorScheme.error)
                        }
                    }
                    trip.status == TripStatus.IN_PROGRESS -> {
                        Text(
                            text = s.driverTripInProgress,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "${s.tripDestination}: ${trip.destination?.address ?: ""}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        trip.fare?.let { fare ->
                            Spacer(modifier = Modifier.height(10.dp))
                            DriverCashCommissionSummaryCard(fare = fare)
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        OutlinedButton(
                            onClick = { openExternalNavigation(trip.destination) },
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Icon(Icons.Filled.Navigation, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(s.driverNavigateToDest, fontWeight = FontWeight.SemiBold)
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Za2zo2aPrimaryButton(
                            text = s.driverCompleteTrip,
                            onClick = { viewModel.completeTrip() },
                            isLoading = state.isBusy,
                            containerColor = Za2zo2aColors.Success,
                            testTag = "driver_complete_trip_button"
                        )
                    }
                    trip.status == TripStatus.COMPLETED -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = Za2zo2aColors.Success, modifier = Modifier.size(28.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "${s.tripCompleted} · ${String.format(Locale.US, "%.2f", trip.fare ?: 0.0)} MAD",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        trip.fare?.let { fare ->
                            Spacer(modifier = Modifier.height(10.dp))
                            DriverCashCommissionSummaryCard(fare = fare)
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(s.driverRateRider, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Row(horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()) {
                            (1..5).forEach { star ->
                                IconButton(onClick = { viewModel.setRatingStars(star) }) {
                                    Icon(
                                        imageVector = if (star <= state.ratingStars) Icons.Filled.Star else Icons.Outlined.StarBorder,
                                        contentDescription = "$star stars",
                                        tint = Za2zo2aColors.Warning,
                                        modifier = Modifier.size(32.dp)
                                    )
                                }
                            }
                        }
                        OutlinedTextField(
                            value = state.ratingComment,
                            onValueChange = { viewModel.setRatingComment(it) },
                            placeholder = { Text(s.tripAddComment) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Za2zo2aPrimaryButton(
                            text = s.tripSubmitRating,
                            onClick = { viewModel.submitRiderRating(onBackHome) },
                            testTag = "driver_submit_rating"
                        )
                    }
                    else -> {
                        Za2zo2aPrimaryButton(text = s.tripBackToHome, onClick = onBackHome)
                    }
                }
            }
        }
    }
}

@Composable
private fun DriverCashCommissionSummaryCard(fare: Double) {
    val s = strings
    val fee = fare * 0.12
    val net = fare - fee
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.padding(12.dp)) {
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text(s.driverCollectCashLabel, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                Text("${String.format(Locale.US, "%.2f", fare)} MAD", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
            }
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text(s.driverPlatformCommission12, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("-${String.format(Locale.US, "%.2f", fee)} MAD", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = Za2zo2aColors.Error)
            }
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text(s.driverNetCashKeep, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                Text("${String.format(Locale.US, "%.2f", net)} MAD", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.ExtraBold, color = Za2zo2aColors.Success)
            }
        }
    }
}

private data class CancelReasonItem(val code: String, val label: String)

private val cancelReasons = listOf(
    CancelReasonItem("rider_no_show", "Rider did not show up"),
    CancelReasonItem("rider_too_many", "Too many passengers / luggage"),
    CancelReasonItem("unsafe_area", "Pickup location feels unsafe"),
    CancelReasonItem("vehicle_issue", "Vehicle issue"),
    CancelReasonItem("other", "Other reason")
)

@Composable
fun DriverCancelReasonScreen(
    viewModel: DriverTripViewModel,
    onBack: () -> Unit,
    onCancelled: () -> Unit
) {
    val s = strings
    var selectedCode by remember { mutableStateOf(cancelReasons.first().code) }
    var customNote by remember { mutableStateOf("") }

    Scaffold(topBar = { Za2zo2aTopBar(title = s.tripCancelTrip, onBack = onBack) }) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            cancelReasons.forEach { item ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (selectedCode == item.code) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                    } else {
                        MaterialTheme.colorScheme.surface
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { selectedCode = item.code }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        RadioButton(selected = selectedCode == item.code, onClick = { selectedCode = item.code })
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(item.label, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
            if (selectedCode == "other") {
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = customNote,
                    onValueChange = { customNote = it },
                    label = { Text("Details") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Spacer(modifier = Modifier.height(20.dp))
            Button(
                onClick = {
                    val label = if (selectedCode == "other" && customNote.isNotBlank()) {
                        customNote
                    } else {
                        cancelReasons.first { it.code == selectedCode }.label
                    }
                    viewModel.cancelWithReason(selectedCode, label) { onCancelled() }
                },
                shape = RoundedCornerShape(50),
                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("driver_confirm_cancel")
            ) {
                Text(s.tripYesCancel, fontWeight = FontWeight.Bold)
            }
        }
    }
}
