package com.example.features.driver

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.core.data.Za2zo2aRepository
import com.example.core.l10n.AppLocale
import com.example.core.l10n.strings
import com.example.core.model.DriverProfile
import com.example.core.model.MotorcycleClass
import com.example.core.model.VerificationDocumentType
import com.example.core.model.VerificationStatus
import com.example.features.auth.localizedDocLabel
import com.example.ui.components.Za2zo2aPrimaryButton
import com.example.ui.components.Za2zo2aTopBar
import com.example.ui.theme.Za2zo2aColors
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
fun DriverProfileScreen(
    repo: Za2zo2aRepository,
    onNavigateTab: (Int) -> Unit,
    onOpenPaymentSettings: () -> Unit,
    onSwitchToRider: () -> Unit,
    onSignedOut: () -> Unit
) {
    val s = strings
    val scope = rememberCoroutineScope()
    var profile by remember { mutableStateOf<DriverProfile?>(null) }
    var showVehicleDialog by remember { mutableStateOf(false) }
    var pendingDocType by remember { mutableStateOf<VerificationDocumentType?>(null) }
    val darkMode by repo.sessionManager.darkModeFlow.collectAsStateWithLifecycle(initialValue = false)
    val locale by repo.sessionManager.localeFlow.collectAsStateWithLifecycle(initialValue = AppLocale.EN)

    val docPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        val docType = pendingDocType
        if (uri != null && docType != null) {
            scope.launch {
                profile = repo.uploadDriverDocument(docType, uri.toString())
            }
        }
    }

    LaunchedEffect(Unit) {
        profile = repo.getDriverProfile()
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = { Za2zo2aTopBar(title = s.driverProfileTitle) },
        bottomBar = { DriverBottomNav(selectedTab = 3, onSelectTab = onNavigateTab) }
    ) { padding ->
        val p = profile
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            if (p != null) {
                // Header
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(18.dp)) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.size(66.dp)
                        ) {
                            if (!p.profilePhotoUrl.isNullOrBlank()) {
                                AsyncImage(
                                    model = p.profilePhotoUrl,
                                    contentDescription = p.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize().clip(CircleShape)
                                )
                            } else {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(p.name.firstOrNull()?.uppercase() ?: "D", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(p.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text(p.phone, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Star, contentDescription = null, tint = Za2zo2aColors.Warning, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("${String.format(Locale.US, "%.2f", p.rating)} · ${p.totalTrips} trips", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.width(8.dp))
                                Surface(shape = RoundedCornerShape(50), color = Za2zo2aColors.Warning.copy(alpha = 0.2f)) {
                                    Text(p.tier.uppercase(), color = Za2zo2aColors.Warning, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                                }
                            }
                        }
                    }
                }

                // Current Motorcycle
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 1.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { showVehicleDialog = true }
                        .testTag("driver_vehicle_card")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(16.dp)) {
                        Icon(Icons.Filled.TwoWheeler, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(s.driverCurrentVehicle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Text(
                                        text = if (p.motorcycleClass == MotorcycleClass.SMALL) s.motoClassSmall else s.motoClassLarge,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                text = p.vehicleDisplay.ifBlank { s.driverTapToAddVehicle },
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            if (p.licensePlate.isNotBlank()) {
                                Text("${p.carYear} · ${p.licensePlate}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
                    }
                }

                // Weekly Goal Card
                val isRtlProfile = LocalLayoutDirection.current == LayoutDirection.Rtl
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text(if (isRtlProfile) "هدف المسافة الأسبوعي" else "Weekly Distance Goal", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("${p.weeklyGoalProgressKm.toInt()} / ${p.weeklyGoalKm.toInt()} km", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { (p.weeklyGoalProgressKm / p.weeklyGoalKm.coerceAtLeast(1.0)).toFloat().coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp))
                        )
                    }
                }

                // Payment Settings
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 1.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .clickable(onClick = onOpenPaymentSettings)
                        .testTag("driver_payment_settings_row")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(16.dp)) {
                        Icon(Icons.Filled.AccountBalanceWallet, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(s.driverPaymentSettings, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
                    }
                }

                // Verification Documents (Small <=50cc & Large >50cc Motorcycles)
                var selectedDocClass by remember(p.motorcycleClass) { mutableStateOf(p.motorcycleClass) }
                val visibleDocTypes = remember(selectedDocClass) {
                    VerificationDocumentType.entries.filter { it.appliesTo(selectedDocClass) }
                }
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(s.motoVerificationDocsTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            FilterChip(
                                selected = selectedDocClass == MotorcycleClass.SMALL,
                                onClick = { selectedDocClass = MotorcycleClass.SMALL },
                                label = { Text(s.motoClassSmall, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold) },
                                modifier = Modifier.testTag("docs_filter_small_moto")
                            )
                            FilterChip(
                                selected = selectedDocClass == MotorcycleClass.LARGE,
                                onClick = { selectedDocClass = MotorcycleClass.LARGE },
                                label = { Text(s.motoClassLarge, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold) },
                                modifier = Modifier.testTag("docs_filter_large_moto")
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        visibleDocTypes.forEachIndexed { idx, docType ->
                            val item = p.verificationItems.firstOrNull { it.type == docType }
                            val status = item?.status ?: VerificationStatus.NOT_UPLOADED
                            val statusColor = when (status) {
                                VerificationStatus.APPROVED -> Za2zo2aColors.Success
                                VerificationStatus.PENDING -> Za2zo2aColors.Warning
                                VerificationStatus.REJECTED -> Za2zo2aColors.Error
                                VerificationStatus.NOT_UPLOADED -> MaterialTheme.colorScheme.onSurfaceVariant
                            }
                            val statusLabel = when (status) {
                                VerificationStatus.APPROVED -> s.motoDocStatusApproved
                                VerificationStatus.PENDING -> s.motoDocStatusPending
                                VerificationStatus.REJECTED -> s.motoDocStatusRejected
                                VerificationStatus.NOT_UPLOADED -> s.motoDocStatusNotUploaded
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        pendingDocType = docType
                                        docPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                    }
                                    .padding(vertical = 10.dp)
                                    .testTag("driver_doc_row_${docType.apiKey}")
                            ) {
                                Icon(Icons.Filled.UploadFile, contentDescription = null, tint = statusColor, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(localizedDocLabel(docType, s), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                                Text(statusLabel, style = MaterialTheme.typography.labelSmall, color = statusColor, fontWeight = FontWeight.Bold)
                            }
                            if (idx < visibleDocTypes.lastIndex) HorizontalDivider()
                        }
                    }
                }

                // Preferences
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Filled.DarkMode, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(s.settingsDarkMode, modifier = Modifier.weight(1f))
                            Switch(checked = darkMode, onCheckedChange = { scope.launch { repo.sessionManager.setDarkMode(it) } })
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Filled.Language, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            FilterChip(selected = locale == AppLocale.EN, onClick = { scope.launch { repo.sessionManager.setLocale(AppLocale.EN) } }, label = { Text(s.languageEnglish) })
                            FilterChip(selected = locale == AppLocale.AR, onClick = { scope.launch { repo.sessionManager.setLocale(AppLocale.AR) } }, label = { Text(s.languageArabic) })
                        }
                    }
                }

                OutlinedButton(
                    onClick = onSwitchToRider,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("driver_switch_to_rider")
                ) {
                    Icon(Icons.Filled.SwapHoriz, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(s.driverSwitchToRider, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = {
                        scope.launch {
                            repo.logout()
                            onSignedOut()
                        }
                    },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = Za2zo2aColors.Error),
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("driver_sign_out")
                ) {
                    Text(s.driverSignOut, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }

    if (showVehicleDialog && profile != null) {
        val p = profile!!
        var motoClass by remember { mutableStateOf(p.motorcycleClass) }
        var make by remember { mutableStateOf(p.carMake) }
        var model by remember { mutableStateOf(p.carModel) }
        var color by remember { mutableStateOf(p.carColor) }
        var year by remember { mutableStateOf(p.carYear) }
        var plate by remember { mutableStateOf(p.licensePlate) }

        AlertDialog(
            onDismissRequest = { showVehicleDialog = false },
            title = { Text(s.driverCurrentVehicle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = motoClass == MotorcycleClass.SMALL,
                            onClick = { motoClass = MotorcycleClass.SMALL },
                            label = { Text(s.motoClassSmall, style = MaterialTheme.typography.labelSmall) }
                        )
                        FilterChip(
                            selected = motoClass == MotorcycleClass.LARGE,
                            onClick = { motoClass = MotorcycleClass.LARGE },
                            label = { Text(s.motoClassLarge, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                    OutlinedTextField(value = make, onValueChange = { make = it }, label = { Text(s.dsuMake) }, singleLine = true)
                    OutlinedTextField(value = model, onValueChange = { model = it }, label = { Text(s.dsuModel) }, singleLine = true)
                    OutlinedTextField(value = color, onValueChange = { color = it }, label = { Text(s.dsuColor) }, singleLine = true)
                    OutlinedTextField(value = year, onValueChange = { year = it }, label = { Text(s.dsuYear) }, singleLine = true)
                    OutlinedTextField(value = plate, onValueChange = { plate = it }, label = { Text(s.dsuPlate) }, singleLine = true)
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        scope.launch {
                            profile = repo.updateDriverVehicle(make, model, color, plate, year, motoClass)
                            showVehicleDialog = false
                        }
                    }
                ) { Text(s.actionSave) }
            },
            dismissButton = {
                TextButton(onClick = { showVehicleDialog = false }) { Text(s.actionCancel) }
            }
        )
    }
}

@Composable
fun DriverPaymentScreen(
    repo: Za2zo2aRepository,
    onBack: () -> Unit,
    onOpenPaymobCheckout: (String) -> Unit
) {
    val s = strings
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val bal by repo.driverBalanceFlow.collectAsStateWithLifecycle()
    var profile by remember { mutableStateOf<DriverProfile?>(null) }
    var rechargeAmount by remember { mutableStateOf("100") }
    var rechargeMethod by remember { mutableStateOf("card") }
    var isRecharging by remember { mutableStateOf(false) }
    var walletNumber by remember { mutableStateOf("") }
    var bankHolder by remember { mutableStateOf("") }
    var bankName by remember { mutableStateOf("") }
    var swift by remember { mutableStateOf("") }
    var iban by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        repo.getDriverBalance()
        val p = repo.getDriverProfile()
        profile = p
        walletNumber = p.walletNumber
        bankHolder = p.bankHolderName
        bankName = p.bankName
        swift = p.swiftCode
        iban = p.iban
    }

    Scaffold(
        topBar = { Za2zo2aTopBar(title = s.driverPaymentSettings, onBack = onBack) },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            val isBlocked = bal.isBlocked || bal.platformBalance <= bal.blockThreshold
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = s.driverAccountCredit,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${String.format(Locale.US, "%.2f", bal.platformBalance)} ${bal.currency}",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isBlocked) Za2zo2aColors.Error else Za2zo2aColors.Success
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = "12%",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = s.driverCommissionRateBadge,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "${s.driverCashCollectedToday}: ${String.format(Locale.US, "%.2f", bal.pendingBalance)} ${bal.currency}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    if (isBlocked) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Za2zo2aColors.Error.copy(alpha = 0.12f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(10.dp)) {
                                Icon(Icons.Filled.Warning, contentDescription = null, tint = Za2zo2aColors.Error, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(s.driverBalanceBlockedMsg, color = Za2zo2aColors.Error, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("50", "100", "200", "500").forEach { preset ->
                            FilterChip(
                                selected = rechargeAmount == preset,
                                onClick = { rechargeAmount = preset },
                                label = { Text("$preset MAD") }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = rechargeAmount,
                        onValueChange = { rechargeAmount = it },
                        label = { Text(s.driverRechargeAmountLabel) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().testTag("driver_recharge_amount_input")
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FilterChip(
                            selected = rechargeMethod == "card",
                            onClick = { rechargeMethod = "card" },
                            leadingIcon = { Icon(Icons.Filled.CreditCard, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            label = { Text(s.walletCardMethod) }
                        )
                        FilterChip(
                            selected = rechargeMethod == "wallet",
                            onClick = { rechargeMethod = "wallet" },
                            leadingIcon = { Icon(Icons.Filled.PhoneAndroid, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            label = { Text(s.walletMobileWallet) }
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Za2zo2aPrimaryButton(
                        text = s.driverRechargeAccount,
                        isLoading = isRecharging,
                        testTag = "driver_recharge_submit_button",
                        onClick = {
                            val amt = rechargeAmount.toDoubleOrNull()
                            if (amt == null || amt <= 0) {
                                scope.launch { snackbarHostState.showSnackbar(s.walletInvalidAmount) }
                                return@Za2zo2aPrimaryButton
                            }
                            scope.launch {
                                isRecharging = true
                                runCatching { repo.rechargeDriverBalance(amt, rechargeMethod) }
                                    .onSuccess { (url, _) ->
                                        isRecharging = false
                                        if (!url.isNullOrBlank()) onOpenPaymobCheckout(url)
                                        else snackbarHostState.showSnackbar(
                                            if (isRtl) "تم شحن حساب السائق بمبلغ ${amt.toInt()} MAD"
                                            else "Driver account recharged by ${amt.toInt()} MAD"
                                        )
                                    }
                                    .onFailure { err ->
                                        isRecharging = false
                                        snackbarHostState.showSnackbar(err.message ?: "Unable to recharge balance")
                                    }
                            }
                        }
                    )
                }
            }

            // 12% Commission & Recharge Ledger
            if (bal.transactions.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = s.driverCommissionLedger,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        bal.transactions.forEachIndexed { idx, tx ->
                            val isTopup = tx.type == "topup"
                            val color = if (isTopup) Za2zo2aColors.Success else Za2zo2aColors.Error
                            val sign = if (isTopup) "+" else "-"
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = color.copy(alpha = 0.14f),
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = if (isTopup) Icons.Filled.ArrowDownward else Icons.Filled.ArrowUpward,
                                            contentDescription = null,
                                            tint = color,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(tx.description, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                    val subLine = if (!isTopup && tx.tripFare > 0) {
                                        "${tx.createdAt} · ${String.format(Locale.US, "%.0f", tx.tripFare)} MAD (${s.driverNetCashKeep}: ${String.format(Locale.US, "%.1f", tx.netDriverCash)})"
                                    } else {
                                        tx.createdAt
                                    }
                                    Text(subLine, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text(
                                    text = "$sign${String.format(Locale.US, "%.2f", tx.commissionAmount)} MAD",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = color
                                )
                            }
                            if (idx < bal.transactions.lastIndex) HorizontalDivider()
                        }
                    }
                }
            }

            // Mobile E-Wallet
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.PhoneAndroid, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(s.walletMobileWallet, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        }
                        val active = profile?.preferredPayout == "wallet"
                        TextButton(onClick = {
                            scope.launch { profile = repo.setPreferredPayout("wallet") }
                        }) {
                            if (active) Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = Za2zo2aColors.Success, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (active) (if (isRtl) "نشط" else "ACTIVE") else (if (isRtl) "تفعيل" else "USE THIS"), fontWeight = FontWeight.Bold)
                        }
                    }
                    OutlinedTextField(
                        value = walletNumber,
                        onValueChange = { walletNumber = it },
                        label = { Text(if (isRtl) "رقم المحفظة" else "Wallet Number") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = {
                            scope.launch {
                                profile = repo.saveDriverWallet(walletNumber)
                                snackbarHostState.showSnackbar(if (isRtl) "تم حفظ المحفظة" else "Wallet saved")
                            }
                        },
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(s.actionSave)
                    }
                }
            }

            // Bank Transfer
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.AccountBalance, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(if (isRtl) "التحويل البنكي" else "Bank Transfer", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        }
                        val active = profile?.preferredPayout == "bank"
                        TextButton(onClick = {
                            scope.launch { profile = repo.setPreferredPayout("bank") }
                        }) {
                            if (active) Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = Za2zo2aColors.Success, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (active) (if (isRtl) "نشط" else "ACTIVE") else (if (isRtl) "تفعيل" else "USE THIS"), fontWeight = FontWeight.Bold)
                        }
                    }
                    OutlinedTextField(value = bankHolder, onValueChange = { bankHolder = it }, label = { Text(if (isRtl) "اسم صاحب الحساب" else "Account Holder Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = bankName, onValueChange = { bankName = it }, label = { Text(if (isRtl) "اسم البنك" else "Bank Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = swift, onValueChange = { swift = it }, label = { Text("SWIFT / BIC") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = iban, onValueChange = { iban = it }, label = { Text("IBAN / RIB") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedButton(
                        onClick = {
                            scope.launch {
                                profile = repo.saveDriverBank(bankHolder, bankName, swift, iban)
                                snackbarHostState.showSnackbar(if (isRtl) "تم حفظ الحساب البنكي" else "Bank details saved")
                            }
                        },
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(s.actionSave)
                    }
                }
            }
        }
    }
}
