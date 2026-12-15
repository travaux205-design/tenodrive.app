package com.example.features.home

import android.Manifest
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.LocalPhone
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Moped
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SportsMotorsports
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material.icons.filled.Work
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.core.l10n.strings
import com.example.core.location.LocationHelper
import com.example.core.model.GeoPoint
import com.example.core.model.RideCategory
import com.example.core.model.RidePaymentMethod
import com.example.core.model.SavedPlace
import com.example.core.model.UserModel
import com.example.ui.components.TripBottomSheetCard
import com.example.ui.components.Za2zo2aMap
import com.example.ui.components.Za2zo2aPrimaryButton
import com.example.ui.theme.TenoDriveColors
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
fun RiderHomeScreen(
    homeViewModel: HomeViewModel,
    onNavigateTab: (Int) -> Unit,
    onOpenSearch: (String) -> Unit,
    onOpenPickOnMap: (String) -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenSafety: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenHelpSupport: () -> Unit,
    onOpenDriverSignup: () -> Unit,
    onTripRequested: (String) -> Unit,
    onSignOut: () -> Unit
) {
    val s = strings
    val context = LocalContext.current
    val state by homeViewModel.uiState.collectAsStateWithLifecycle()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        homeViewModel.refreshLocation(context)
    }

    LaunchedEffect(Unit) {
        if (LocationHelper.hasLocationPermission(context)) {
            homeViewModel.refreshLocation(context)
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
        homeViewModel.refreshSavedPlaces()
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = MaterialTheme.colorScheme.surface,
                modifier = Modifier.width(304.dp)
            ) {
                RiderDrawerContent(
                    user = state.user,
                    onClose = { scope.launch { drawerState.close() } },
                    onPayments = { scope.launch { drawerState.close() }; onNavigateTab(2) },
                    onNotifications = { scope.launch { drawerState.close() }; onOpenNotifications() },
                    onAccount = { scope.launch { drawerState.close() }; onNavigateTab(3) },
                    onHistory = { scope.launch { drawerState.close() }; onNavigateTab(1) },
                    onSettings = { scope.launch { drawerState.close() }; onOpenSettings() },
                    onBecomeDriver = { scope.launch { drawerState.close() }; onOpenDriverSignup() },
                    onHelpSupport = { scope.launch { drawerState.close() }; onOpenHelpSupport() },
                    onSafety = { scope.launch { drawerState.close() }; onOpenSafety() },
                    onCall122 = {
                        scope.launch { drawerState.close() }
                        context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:19")))
                    },
                    onSignOut = {
                        scope.launch { drawerState.close() }
                        onSignOut()
                    }
                )
            }
        }
    ) {
        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                RiderBottomBar(selectedTab = 0, onSelectTab = onNavigateTab)
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                val mapCenter = state.destination ?: state.pickup ?: state.currentLocation
                Za2zo2aMap(
                    center = mapCenter,
                    initialZoom = if (state.destination != null) 13 else 15,
                    userLocation = state.currentLocation,
                    pickupLocation = state.pickup,
                    destinationLocation = state.destination,
                    routePoints = state.routeEstimate?.points ?: emptyList(),
                    showZoomControls = false,
                    modifier = Modifier.fillMaxSize()
                )

                // Top floating bar
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        FloatingCircleIconButton(
                            icon = Icons.Filled.Menu,
                            contentDescription = "Open menu",
                            onClick = { scope.launch { drawerState.open() } },
                            testTag = "home_menu_button"
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.surface,
                            shadowElevation = 4.dp,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable(onClick = onOpenSafety)
                                .testTag("home_safety_badge")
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
                                    text = s.safetyCenterTitle.substringBefore(" "),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        FloatingCircleIconButton(
                            icon = Icons.Filled.MyLocation,
                            contentDescription = "Center map on my location",
                            onClick = { homeViewModel.refreshLocation(context) },
                            testTag = "home_gps_button"
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surface,
                            shadowElevation = 4.dp,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable(onClick = onOpenNotifications)
                                .testTag("home_notifications_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                BadgedBox(
                                    badge = {
                                        if (state.unreadCount > 0) {
                                            Badge(containerColor = MaterialTheme.colorScheme.primary) {
                                                Text(
                                                    text = state.unreadCount.coerceAtMost(9).toString(),
                                                    color = Color.White,
                                                    fontSize = 10.sp
                                                )
                                            }
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Notifications,
                                        contentDescription = s.drawerNotifications,
                                        tint = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }

                // Bottom Sheet: WhereTo vs Destination Booking
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                ) {
                    val dest = state.destination
                    if (dest == null) {
                        WhereToBottomSheet(
                            userName = state.user?.name?.split(" ")?.firstOrNull() ?: s.homeGuestName,
                            savedPlaces = state.savedPlaces,
                            onEnterDestination = { onOpenSearch("destination") },
                            onTapSaved = { label, existing ->
                                if (existing != null) {
                                    homeViewModel.setDestination(
                                        GeoPoint(existing.lat, existing.lng, existing.address)
                                    )
                                } else {
                                    onOpenSearch(label.lowercase())
                                }
                            }
                        )
                    } else {
                        DestinationBookingSheet(
                            pickupAddress = state.pickup?.address ?: s.bookingCurrentPickup,
                            destinationAddress = dest.address ?: s.pinnedLocation,
                            state = state,
                            onSelectCategory = homeViewModel::selectRideCategory,
                            onSelectPayment = homeViewModel::selectPaymentMethod,
                            onApplyPromo = homeViewModel::applyPromoCode,
                            onClearPromo = homeViewModel::clearPromoCode,
                            onTapPickup = { onOpenPickOnMap("pickup") },
                            onClearPickup = { homeViewModel.clearPickup() },
                            onTapDestination = { onOpenSearch("destination") },
                            onClearDestination = { homeViewModel.clearDestination() },
                            onConfirmRequest = { homeViewModel.requestTrip(onTripRequested) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FloatingCircleIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 4.dp,
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun WhereToBottomSheet(
    userName: String,
    savedPlaces: List<SavedPlace>,
    onEnterDestination: () -> Unit,
    onTapSaved: (String, SavedPlace?) -> Unit
) {
    val s = strings
    val homePlace = savedPlaces.firstOrNull { it.label.equals("Home", ignoreCase = true) }
    val workPlace = savedPlaces.firstOrNull { it.label.equals("Work", ignoreCase = true) }

    TripBottomSheetCard(applyNavPadding = false) {
        Text(
            text = s.homeGreeting(userName),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = s.homeWhereToGo,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(14.dp))
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .clickable(onClick = onEnterDestination)
                .testTag("home_where_to_button")
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 15.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = s.homeEnterDestination,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Spacer(modifier = Modifier.height(14.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            SavedShortcutCard(
                icon = Icons.Filled.Home,
                title = s.homeSavedHome,
                subtitle = homePlace?.address ?: s.homeSetHomeAddress,
                onClick = { onTapSaved("Home", homePlace) },
                testTag = "home_shortcut_home",
                modifier = Modifier.weight(1f)
            )
            SavedShortcutCard(
                icon = Icons.Filled.Work,
                title = s.homeSavedWork,
                subtitle = workPlace?.address ?: s.homeSetWorkAddress,
                onClick = { onTapSaved("Work", workPlace) },
                testTag = "home_shortcut_work",
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
    }
}

@Composable
private fun SavedShortcutCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(12.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(36.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun DestinationBookingSheet(
    pickupAddress: String,
    destinationAddress: String,
    state: HomeUiState,
    onSelectCategory: (RideCategory) -> Unit,
    onSelectPayment: (RidePaymentMethod) -> Unit,
    onApplyPromo: (String) -> Boolean,
    onClearPromo: () -> Unit,
    onTapPickup: () -> Unit,
    onClearPickup: () -> Unit,
    onTapDestination: () -> Unit,
    onClearDestination: () -> Unit,
    onConfirmRequest: () -> Unit
) {
    val s = strings
    var showPromoDialog by remember { mutableStateOf(false) }
    var promoInput by remember(state.promoCode) { mutableStateOf(state.promoCode ?: "") }

    TripBottomSheetCard(applyNavPadding = false) {
        LocationSelectorRow(
            dotColor = TenoDriveColors.Primary,
            label = s.tripPickup,
            address = pickupAddress,
            onClick = onTapPickup,
            onClear = onClearPickup,
            testTag = "booking_pickup_row"
        )
        Spacer(modifier = Modifier.height(6.dp))
        LocationSelectorRow(
            dotColor = TenoDriveColors.DestinationCoral,
            label = s.tripDestination,
            address = destinationAddress,
            onClick = onTapDestination,
            onClear = onClearDestination,
            testTag = "booking_destination_row"
        )
        Spacer(modifier = Modifier.height(10.dp))

        // Multi-tier ride options (TenoGo / TenoComfort / TenoXL)
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
        ) {
            RideCategory.entries.forEach { category ->
                val selected = state.selectedRideCategory == category
                val tierTitle = when (category) {
                    RideCategory.TENO_GO -> s.rideTierGo
                    RideCategory.TENO_COMFORT -> s.rideTierComfort
                    RideCategory.TENO_XL -> s.rideTierXl
                }
                val tierSub = when (category) {
                    RideCategory.TENO_GO -> s.rideTierGoSub
                    RideCategory.TENO_COMFORT -> s.rideTierComfortSub
                    RideCategory.TENO_XL -> s.rideTierXlSub
                }
                val tierIcon = when (category) {
                    RideCategory.TENO_GO -> Icons.Filled.Moped
                    RideCategory.TENO_COMFORT -> Icons.Filled.TwoWheeler
                    RideCategory.TENO_XL -> Icons.Filled.SportsMotorsports
                }
                val fare = state.fareFor(category)
                val etaMins = (state.routeEstimate?.durationMinutes ?: 4) + category.etaOffsetMin

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    border = BorderStroke(
                        width = if (selected) 1.75.dp else 1.dp,
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                    ),
                    modifier = Modifier
                        .width(136.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onSelectCategory(category) }
                        .testTag("ride_tier_${category.id}")
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                                modifier = Modifier.size(30.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = tierIcon,
                                        contentDescription = tierTitle,
                                        tint = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            Text(
                                text = "$etaMins min",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = tierTitle,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                        Text(
                            text = tierSub,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (state.isEstimatingRoute || fare == null) "…"
                            else "${String.format(Locale.US, "%.2f", fare)} MAD",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Cash-to-Driver indicator + Promo Code bar
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
        ) {
            FilterChip(
                selected = true,
                onClick = { onSelectPayment(RidePaymentMethod.CASH) },
                leadingIcon = {
                    Icon(Icons.Filled.Payments, contentDescription = null, modifier = Modifier.size(16.dp))
                },
                label = { Text(s.paymentCashToDriver, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold) },
                modifier = Modifier.testTag("payment_chip_cash")
            )
            FilterChip(
                selected = state.promoDiscountPercent > 0,
                onClick = { showPromoDialog = true },
                leadingIcon = {
                    Icon(Icons.Filled.LocalOffer, contentDescription = null, modifier = Modifier.size(15.dp))
                },
                label = {
                    Text(
                        text = if (state.promoDiscountPercent > 0) s.promoApplied(state.promoDiscountPercent) else s.promoCodeLabel,
                        style = MaterialTheme.typography.labelMedium
                    )
                },
                modifier = Modifier.testTag("booking_promo_chip")
            )
        }

        if (!state.errorMessage.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = state.errorMessage,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }

        Spacer(modifier = Modifier.height(10.dp))
        Za2zo2aPrimaryButton(
            text = s.bookingConfirmRequest,
            onClick = onConfirmRequest,
            isLoading = state.isRequestingTrip,
            enabled = !state.isEstimatingRoute,
            testTag = "booking_confirm_button"
        )
    }

    if (showPromoDialog) {
        AlertDialog(
            onDismissRequest = { showPromoDialog = false },
            title = { Text(s.promoCodeLabel) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = promoInput,
                        onValueChange = { promoInput = it },
                        placeholder = { Text(s.promoCodeHint) },
                        singleLine = true,
                        isError = state.promoInvalid,
                        modifier = Modifier.fillMaxWidth().testTag("promo_code_input")
                    )
                    if (state.promoInvalid) {
                        Text(
                            text = s.promoInvalid,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("TENO20", "WELCOME10").forEach { quickCode ->
                            FilterChip(
                                selected = promoInput.equals(quickCode, ignoreCase = true),
                                onClick = { promoInput = quickCode },
                                label = { Text(quickCode) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (onApplyPromo(promoInput)) {
                            showPromoDialog = false
                        }
                    }
                ) { Text(s.promoApply) }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        onClearPromo()
                        showPromoDialog = false
                    }
                ) { Text(s.actionCancel) }
            }
        )
    }
}

@Composable
private fun LocationSelectorRow(
    dotColor: Color,
    label: String,
    address: String,
    onClick: () -> Unit,
    onClear: () -> Unit,
    testTag: String
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(start = 14.dp, end = 4.dp, top = 8.dp, bottom = 8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = address,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = onClear) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = "Clear $label",
                    modifier = Modifier.size(18.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun RiderBottomBar(
    selectedTab: Int,
    onSelectTab: (Int) -> Unit
) {
    val s = strings
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 6.dp
    ) {
        val items = listOf(
            Triple(s.navHome, Icons.Filled.Home, Icons.Outlined.Home),
            Triple(s.navActivity, Icons.Filled.History, Icons.Outlined.History),
            Triple(s.navWallet, Icons.Filled.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet),
            Triple(s.navAccount, Icons.Filled.Person, Icons.Outlined.Person)
        )
        items.forEachIndexed { index, (label, filled, outlined) ->
            val selected = selectedTab == index
            NavigationBarItem(
                selected = selected,
                onClick = { onSelectTab(index) },
                icon = {
                    Icon(
                        imageVector = if (selected) filled else outlined,
                        contentDescription = label
                    )
                },
                label = {
                    Text(
                        text = label,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                ),
                modifier = Modifier.testTag("rider_nav_$index")
            )
        }
    }
}

@Composable
private fun RiderDrawerContent(
    user: UserModel?,
    onClose: () -> Unit,
    onPayments: () -> Unit,
    onNotifications: () -> Unit,
    onAccount: () -> Unit,
    onHistory: () -> Unit,
    onSettings: () -> Unit,
    onBecomeDriver: () -> Unit,
    onHelpSupport: () -> Unit,
    onSafety: () -> Unit,
    onCall122: () -> Unit,
    onSignOut: () -> Unit
) {
    val s = strings
    Column(
        modifier = Modifier
            .fillMaxHeight()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
    ) {
        // Brand Midnight-Emerald header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(TenoDriveColors.Midnight, TenoDriveColors.PrimaryDark)
                    )
                )
                .statusBarsPadding()
                .padding(20.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = CircleShape,
                    color = Color.White,
                    modifier = Modifier.size(56.dp)
                ) {
                    if (!user?.photoUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = user?.photoUrl,
                            contentDescription = user?.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize().clip(CircleShape)
                        )
                    } else {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = (user?.name?.firstOrNull() ?: 'T').uppercase(),
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = TenoDriveColors.Primary
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = user?.name ?: s.profileFallbackTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = null,
                            tint = Color(0xFFFFD54F),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = s.homeRating(String.format(Locale.US, "%.1f", user?.rating ?: 4.9)),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.92f)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        DrawerRow(Icons.Filled.AccountBalanceWallet, s.drawerPayments, onClick = onPayments)
        DrawerRow(Icons.Filled.Notifications, s.drawerNotifications, onClick = onNotifications)
        DrawerRow(Icons.Filled.Person, s.drawerAccount, onClick = onAccount)
        DrawerRow(Icons.Filled.History, s.drawerTripHistory, onClick = onHistory)
        DrawerRow(Icons.Filled.Settings, s.drawerSettings, onClick = onSettings)

        // Become a driver highlight row
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp)
                .clip(RoundedCornerShape(14.dp))
                .clickable(onClick = onBecomeDriver)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.TwoWheeler,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = s.drawerBecomeDriver,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = s.drawerEarnWithUs,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primary
                ) {
                    Text(
                        text = s.drawerNew,
                        color = Color.White,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        }

        DrawerRow(Icons.AutoMirrored.Filled.HelpOutline, s.drawerHelpSupport, onClick = onHelpSupport)

        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp, horizontal = 16.dp))
        Text(
            text = s.drawerSafetyCenter,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
        )
        DrawerRow(Icons.Filled.Security, s.drawerSafetyServices, tint = MaterialTheme.colorScheme.primary, onClick = onSafety)
        DrawerRow(Icons.Filled.LocalPhone, s.drawerCallEmergencyContacts, onClick = onSafety)
        DrawerRow(Icons.Filled.LocalPhone, s.drawerCall122, tint = TenoDriveColors.Error, onClick = onCall122)
        DrawerRow(Icons.Filled.SupportAgent, s.drawerSafetySupport, onClick = onHelpSupport)

        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp, horizontal = 16.dp))
        DrawerRow(
            icon = Icons.AutoMirrored.Filled.Logout,
            title = s.settingsSignOut,
            tint = TenoDriveColors.Error,
            onClick = onSignOut
        )
        Text(
            text = "TenoDrive v2.0.0",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
        )
    }
}

@Composable
private fun DrawerRow(
    icon: ImageVector,
    title: String,
    tint: Color = MaterialTheme.colorScheme.onSurface,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 13.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            color = tint,
            modifier = Modifier.weight(1f)
        )
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
            modifier = Modifier.size(18.dp)
        )
    }
}
