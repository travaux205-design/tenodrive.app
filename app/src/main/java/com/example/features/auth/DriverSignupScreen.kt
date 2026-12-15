package com.example.features.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Moped
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.TwoWheeler
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.core.l10n.AppStrings
import com.example.core.l10n.strings
import com.example.core.model.MotorcycleClass
import com.example.core.model.VehicleInfo
import com.example.core.model.VerificationDocumentType
import com.example.core.utils.Validators
import com.example.ui.components.Za2zo2aPrimaryButton
import com.example.ui.components.Za2zo2aTextField
import com.example.ui.components.Za2zo2aTopBar

@Composable
fun DriverSignupScreen(
    authState: AuthUiState,
    onBack: () -> Unit,
    onRegisterDriver: (
        name: String,
        phone: String,
        email: String,
        password: String,
        licenseNumber: String,
        vehicleInfo: VehicleInfo
    ) -> Unit,
    onOtpRequired: (userId: String, email: String) -> Unit,
    onClearError: () -> Unit
) {
    val s = strings
    val snackbarHostState = remember { SnackbarHostState() }

    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var selectedClass by remember { mutableStateOf(MotorcycleClass.SMALL) }
    var license by remember { mutableStateOf("") }
    var make by remember { mutableStateOf("") }
    var model by remember { mutableStateOf("") }
    var color by remember { mutableStateOf("") }
    var year by remember { mutableStateOf("") }
    var plate by remember { mutableStateOf("") }

    var nameErr by remember { mutableStateOf<String?>(null) }
    var phoneErr by remember { mutableStateOf<String?>(null) }
    var emailErr by remember { mutableStateOf<String?>(null) }
    var passErr by remember { mutableStateOf<String?>(null) }
    var licenseErr by remember { mutableStateOf<String?>(null) }
    var makeErr by remember { mutableStateOf<String?>(null) }
    var modelErr by remember { mutableStateOf<String?>(null) }
    var plateErr by remember { mutableStateOf<String?>(null) }
    var yearErr by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(authState) {
        when (authState) {
            is AuthUiState.OtpRequired -> {
                onClearError()
                onOtpRequired(authState.userId, authState.email)
            }
            is AuthUiState.Error -> {
                snackbarHostState.showSnackbar(authState.message)
                onClearError()
            }
            else -> Unit
        }
    }

    Scaffold(
        topBar = { Za2zo2aTopBar(title = s.dsuTitle, onBack = onBack) },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp)
            ) {
                Text(
                    text = s.dsuYourDetails.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(10.dp))

                Za2zo2aTextField(
                    value = name,
                    onValueChange = { name = it; nameErr = null },
                    label = s.authFullName,
                    hint = s.authFullName,
                    leadingIcon = Icons.Outlined.Person,
                    errorText = nameErr
                )
                Spacer(modifier = Modifier.height(12.dp))
                Za2zo2aTextField(
                    value = phone,
                    onValueChange = { phone = it; phoneErr = null },
                    label = s.profilePhone,
                    hint = s.authPhoneHint,
                    leadingIcon = Icons.Outlined.Phone,
                    errorText = phoneErr,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Za2zo2aTextField(
                    value = email,
                    onValueChange = { email = it; emailErr = null },
                    label = s.authEmail,
                    hint = s.authEmailHint,
                    leadingIcon = Icons.Outlined.Email,
                    errorText = emailErr,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Za2zo2aTextField(
                    value = password,
                    onValueChange = { password = it; passErr = null },
                    label = s.authPassword,
                    hint = s.authPasswordHint,
                    leadingIcon = Icons.Outlined.Lock,
                    errorText = passErr,
                    visualTransformation = PasswordVisualTransformation()
                )

                Spacer(modifier = Modifier.height(22.dp))
                Text(
                    text = s.motoClassTitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(10.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    MotoClassOptionCard(
                        selected = selectedClass == MotorcycleClass.SMALL,
                        icon = Icons.Filled.Moped,
                        title = s.motoClassSmall,
                        subtitle = s.motoClassSmallSub,
                        onClick = {
                            selectedClass = MotorcycleClass.SMALL
                            plateErr = null
                        },
                        testTag = "moto_class_small_card",
                        modifier = Modifier.weight(1f)
                    )
                    MotoClassOptionCard(
                        selected = selectedClass == MotorcycleClass.LARGE,
                        icon = Icons.Filled.TwoWheeler,
                        title = s.motoClassLarge,
                        subtitle = s.motoClassLargeSub,
                        onClick = { selectedClass = MotorcycleClass.LARGE },
                        testTag = "moto_class_large_card",
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = s.dsuLicenseVehicle.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(10.dp))

                val docIdLabel = if (selectedClass == MotorcycleClass.SMALL) s.motoLicenseLabelSmall else s.motoLicenseLabelLarge
                Za2zo2aTextField(
                    value = license,
                    onValueChange = { license = it; licenseErr = null },
                    label = docIdLabel,
                    hint = if (selectedClass == MotorcycleClass.SMALL) "CERT-50CC-84729" else "MA-A1-123456",
                    leadingIcon = Icons.Outlined.Badge,
                    errorText = licenseErr
                )
                Spacer(modifier = Modifier.height(12.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Za2zo2aTextField(
                        value = make,
                        onValueChange = { make = it; makeErr = null },
                        label = s.dsuMake,
                        hint = if (selectedClass == MotorcycleClass.SMALL) "SYM" else "Yamaha",
                        errorText = makeErr,
                        modifier = Modifier.weight(1f)
                    )
                    Za2zo2aTextField(
                        value = model,
                        onValueChange = { model = it; modelErr = null },
                        label = s.dsuModel,
                        hint = if (selectedClass == MotorcycleClass.SMALL) "Symphony 50" else "MT-07 / NMAX",
                        errorText = modelErr,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Za2zo2aTextField(
                        value = color,
                        onValueChange = { color = it },
                        label = s.dsuColor,
                        hint = "Black",
                        modifier = Modifier.weight(1f)
                    )
                    Za2zo2aTextField(
                        value = year,
                        onValueChange = { year = it; yearErr = null },
                        label = s.dsuYear,
                        hint = "2024",
                        errorText = yearErr,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))

                Za2zo2aTextField(
                    value = plate,
                    onValueChange = { plate = it; plateErr = null },
                    label = if (selectedClass == MotorcycleClass.SMALL) s.motoPlateOptionalHint else s.dsuPlate,
                    hint = if (selectedClass == MotorcycleClass.SMALL) "24680 | ط | 6" else "45210 | أ | 6",
                    leadingIcon = Icons.Outlined.TwoWheeler,
                    errorText = plateErr
                )

                Spacer(modifier = Modifier.height(18.dp))

                // Required Documents Preview for Selected Motorcycle Class
                val requiredDocs = remember(selectedClass) {
                    VerificationDocumentType.entries.filter { it.appliesTo(selectedClass) }
                }
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(14.dp)
                    ) {
                        Text(
                            text = s.motoDocsSectionTitle,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        requiredDocs.forEach { doc ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Description,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = localizedDocLabel(doc, s),
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Za2zo2aPrimaryButton(
                    text = s.dsuCreateAccount,
                    isLoading = authState is AuthUiState.Loading,
                    onClick = {
                        nameErr = Validators.name(name)
                        phoneErr = Validators.phone(phone)
                        emailErr = Validators.email(email)
                        passErr = Validators.password(password)
                        licenseErr = Validators.required(license, docIdLabel)
                        makeErr = Validators.required(make, s.dsuMake)
                        modelErr = Validators.required(model, s.dsuModel)
                        yearErr = Validators.year(year)
                        plateErr = if (selectedClass == MotorcycleClass.LARGE) Validators.required(plate, s.dsuPlate) else null
                        if (listOf(nameErr, phoneErr, emailErr, passErr, licenseErr, makeErr, modelErr, yearErr, plateErr).all { it == null }) {
                            onRegisterDriver(
                                name.trim(),
                                phone.trim(),
                                email.trim(),
                                password,
                                license.trim(),
                                VehicleInfo(
                                    make = make.trim(),
                                    model = model.trim(),
                                    color = color.trim(),
                                    plate = plate.trim(),
                                    year = year.trim(),
                                    motorcycleClass = selectedClass
                                )
                            )
                        }
                    },
                    testTag = "driver_signup_submit"
                )
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun MotoClassOptionCard(
    selected: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (selected) 1.75.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
        ),
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

internal fun localizedDocLabel(type: VerificationDocumentType, s: AppStrings): String = when (type) {
    VerificationDocumentType.PROFILE_PHOTO -> s.motoDocProfilePhoto
    VerificationDocumentType.NATIONAL_ID -> s.motoDocNationalId
    VerificationDocumentType.OWNERSHIP_CERTIFICATE -> s.motoDocOwnershipCert
    VerificationDocumentType.DRIVER_LICENSE -> s.motoDocDriverLicense
    VerificationDocumentType.VEHICLE_LICENSE -> s.motoDocVehicleLicense
    VerificationDocumentType.INSURANCE -> s.motoDocInsurance
    VerificationDocumentType.MOTO_PHOTO -> s.motoDocMotoPhoto
    VerificationDocumentType.CRIMINAL_RECORD -> s.motoDocCriminalRecord
}
