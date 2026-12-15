package com.example.features.auth

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.core.l10n.strings
import com.example.core.utils.Validators
import com.example.ui.components.Za2zo2aPrimaryButton
import com.example.ui.components.Za2zo2aTextField
import com.example.ui.components.Za2zo2aTopBar

@Composable
fun SignupScreen(
    authState: AuthUiState,
    onBack: () -> Unit,
    onSignup: (name: String, phone: String, email: String, password: String) -> Unit,
    onOtpRequired: (userId: String, email: String) -> Unit,
    onNavigateLogin: () -> Unit,
    onClearError: () -> Unit
) {
    val s = strings
    val snackbarHostState = remember { SnackbarHostState() }
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var obscure by remember { mutableStateOf(true) }

    var nameErr by remember { mutableStateOf<String?>(null) }
    var phoneErr by remember { mutableStateOf<String?>(null) }
    var emailErr by remember { mutableStateOf<String?>(null) }
    var passErr by remember { mutableStateOf<String?>(null) }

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
        topBar = { Za2zo2aTopBar(title = s.authCreateAccount, onBack = onBack) },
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
                    .widthIn(max = 480.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp)
            ) {
                Text(
                    text = s.authSignupSubtitle,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(22.dp))

                Za2zo2aTextField(
                    value = name,
                    onValueChange = { name = it; nameErr = null },
                    label = s.authFullName,
                    hint = s.authFullName,
                    leadingIcon = Icons.Outlined.Person,
                    errorText = nameErr,
                    testTag = "signup_name_input"
                )
                Spacer(modifier = Modifier.height(14.dp))

                Za2zo2aTextField(
                    value = phone,
                    onValueChange = { phone = it; phoneErr = null },
                    label = s.profilePhone,
                    hint = s.authPhoneHint,
                    leadingIcon = Icons.Outlined.Phone,
                    errorText = phoneErr,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    testTag = "signup_phone_input"
                )
                Spacer(modifier = Modifier.height(14.dp))

                Za2zo2aTextField(
                    value = email,
                    onValueChange = { email = it; emailErr = null },
                    label = s.authEmail,
                    hint = s.authEmailHint,
                    leadingIcon = Icons.Outlined.Email,
                    errorText = emailErr,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    testTag = "signup_email_input"
                )
                Spacer(modifier = Modifier.height(14.dp))

                Za2zo2aTextField(
                    value = password,
                    onValueChange = { password = it; passErr = null },
                    label = s.authPassword,
                    hint = s.authPasswordHint,
                    leadingIcon = Icons.Outlined.Lock,
                    trailingIcon = {
                        IconButton(onClick = { obscure = !obscure }) {
                            Icon(
                                imageVector = if (obscure) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                contentDescription = "Toggle password"
                            )
                        }
                    },
                    errorText = passErr,
                    visualTransformation = if (obscure) PasswordVisualTransformation() else VisualTransformation.None,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    testTag = "signup_password_input"
                )

                Spacer(modifier = Modifier.height(26.dp))

                Za2zo2aPrimaryButton(
                    text = s.authSignUpButton,
                    isLoading = authState is AuthUiState.Loading,
                    onClick = {
                        nameErr = Validators.name(name)
                        phoneErr = Validators.phone(phone)
                        emailErr = Validators.email(email)
                        passErr = Validators.password(password)
                        if (nameErr == null && phoneErr == null && emailErr == null && passErr == null) {
                            onSignup(name.trim(), phone.trim(), email.trim(), password)
                        }
                    },
                    testTag = "signup_submit_button"
                )

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = s.authHaveAccountPrompt,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = s.authLogin,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        ),
                        modifier = Modifier.clickable(onClick = onNavigateLogin)
                    )
                }
            }
        }
    }
}
