package com.example.features.trip

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.l10n.strings
import com.example.core.location.LocationHelper
import com.example.core.model.RideCategory
import com.example.core.model.RidePaymentMethod
import com.example.core.model.TripStatus
import com.example.ui.components.TripBottomSheetCard
import com.example.ui.components.Za2zo2aMap
import com.example.ui.components.Za2zo2aPrimaryButton
import com.example.ui.theme.Za2zo2aColors
import java.util.Locale

@Composable
fun TripTrackingScreen(
    viewModel: TripTrackingViewModel,
    onBackHome: () -> Unit,
    onOpenChat: (String, String) -> Unit,
    onOpenSafety: () -> Unit
) {
    val s = strings
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val trip = state.trip
    var showCancelDialog by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        Za2zo2aMap(
            center = state.driverPosition ?: trip?.origin ?: LocationHelper.defaultCasablanca,
            initialZoom = 14,
            pickupLocation = trip?.origin,
            destinationLocation = trip?.destination,
            driverLocation = state.driverPosition,
            routePoints = trip?.routePoints ?: emptyList(),
            modifier = Modifier.fillMaxSize()
        )

        // Floating top bar
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surface, shadowElevation = 4.dp) {
                IconButton(onClick = onBackHome, modifier = Modifier.testTag("tracking_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
            }
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 4.dp,
                onClick = onOpenSafety,
                modifier = Modifier.testTag("tracking_safety_button")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Shield,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = s.safetyTitle.substringBefore(" "),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Bottom Sheet
        Box(modifier = Modifier.align(Alignment.BottomCenter)) {
            TripBottomSheetCard {
                when {
                    trip == null -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxWidth().padding(24.dp)
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                    trip.status == TripStatus.REQUESTED -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                strokeWidth = 2.5.dp,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = s.tripLookingForDriver,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "${s.tripPickup}: ${trip.origin?.address ?: "-"}",
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${s.tripDestination}: ${trip.destination?.address ?: "-"}",
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        OutlinedButton(
                            onClick = { showCancelDialog = true },
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("tracking_cancel_request")
                        ) {
                            Text(s.tripCancelRequest, fontWeight = FontWeight.Bold)
                        }
                    }
                    trip.status == TripStatus.ACCEPTED || trip.status == TripStatus.IN_PROGRESS -> {
                        val isArrived = trip.rawStatus.equals("arrived", ignoreCase = true)
                        val heading = when {
                            trip.status == TripStatus.IN_PROGRESS -> s.tripOnTheWay
                            isArrived -> s.tripDriverArrived
                            else -> s.tripDriverOnWay
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = heading,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                val tierLabel = when (trip.rideCategory) {
                                    RideCategory.TENO_GO -> s.rideTierGo
                                    RideCategory.TENO_COMFORT -> s.rideTierComfort
                                    RideCategory.TENO_XL -> s.rideTierXl
                                }
                                val payLabel = when (trip.paymentMethod) {
                                    RidePaymentMethod.CASH -> s.paymentCashToDriver
                                    RidePaymentMethod.WALLET -> s.paymentCashToDriver
                                    RidePaymentMethod.CARD -> s.paymentCashToDriver
                                }
                                val promoSuffix = if (trip.discountPercent > 0) " · -${trip.discountPercent}%" else ""
                                Text(
                                    text = "$tierLabel · $payLabel$promoSuffix",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            trip.fare?.let { fare ->
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Text(
                                        text = "${String.format(Locale.US, "%.2f", fare)} MAD",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Driver info card
                        val driver = trip.driverInfo
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(14.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(46.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Filled.TwoWheeler, contentDescription = null, tint = Color.White)
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = driver?.name?.ifBlank { s.tripDriver } ?: s.tripDriver,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        if ((driver?.rating ?: 0.0) > 0.0) {
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Icon(
                                                Icons.Filled.Star,
                                                contentDescription = null,
                                                tint = Za2zo2aColors.Warning,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = String.format(Locale.US, "%.1f", driver?.rating ?: 0.0),
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                    val vehicleLine = listOfNotNull(
                                        driver?.vehicleDisplay?.takeIf { it.isNotBlank() },
                                        driver?.plateNumber?.takeIf { it.isNotBlank() }
                                    ).joinToString(" · ")
                                    if (vehicleLine.isNotBlank()) {
                                        Text(
                                            text = vehicleLine,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        // PIN box before trip starts
                        if (trip.status == TripStatus.ACCEPTED && !trip.pin.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                                ) {
                                    Text(
                                        text = s.tripSharePin,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        text = trip.pin,
                                        style = MaterialTheme.typography.titleLarge,
                                        letterSpacing = 4.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedButton(
                                onClick = {
                                    onOpenChat(trip.id, driver?.name?.ifBlank { s.tripDriver } ?: s.tripDriver)
                                },
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("tracking_chat_button")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(s.chatTitle)
                            }
                            val driverPhone = driver?.phone?.takeIf { it.isNotBlank() }
                            OutlinedButton(
                                onClick = {
                                    driverPhone?.let { phone ->
                                        context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone")))
                                    }
                                },
                                enabled = driverPhone != null,
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("tracking_call_button")
                            ) {
                                Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Call")
                            }
                        }
                        if (trip.status == TripStatus.ACCEPTED) {
                            Spacer(modifier = Modifier.height(8.dp))
                            TextButton(
                                onClick = { showCancelDialog = true },
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            ) {
                                Text(s.tripCancelTrip, color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                    trip.status == TripStatus.COMPLETED -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = Za2zo2aColors.Success,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = s.tripCompleted,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                trip.fare?.let { fare ->
                                    Text(
                                        text = "${String.format(Locale.US, "%.2f", fare)} MAD",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        if (!state.ratingSubmitted) {
                            Text(
                                text = s.tripRateYourDriver,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier.fillMaxWidth()
                            ) {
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
                                onClick = { viewModel.submitRating() },
                                isLoading = state.isSubmittingRating,
                                testTag = "tracking_submit_rating"
                            )
                        } else {
                            Text(
                                text = s.tripThanksFeedback,
                                style = MaterialTheme.typography.bodyLarge,
                                color = Za2zo2aColors.Success,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Za2zo2aPrimaryButton(
                                text = s.tripBackToHome,
                                onClick = onBackHome,
                                testTag = "tracking_back_home"
                            )
                        }
                    }
                    trip.status == TripStatus.CANCELLED -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Filled.Cancel,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = s.tripCancelled,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Za2zo2aPrimaryButton(
                            text = s.tripBackToHome,
                            onClick = onBackHome,
                            testTag = "tracking_cancelled_home"
                        )
                    }
                }
            }
        }
    }

    if (showCancelDialog) {
        AlertDialog(
            onDismissRequest = { showCancelDialog = false },
            title = { Text(s.tripCancelTripQ) },
            text = { Text(s.tripCancelConfirmBody) },
            confirmButton = {
                Button(
                    onClick = {
                        showCancelDialog = false
                        viewModel.cancelTrip()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(s.tripYesCancel)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCancelDialog = false }) {
                    Text(s.tripNoKeepIt)
                }
            }
        )
    }
}
