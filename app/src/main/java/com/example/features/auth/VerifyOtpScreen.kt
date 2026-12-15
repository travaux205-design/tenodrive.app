package com.example.features.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.MarkEmailRead
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.l10n.strings
import com.example.core.model.UserModel
import com.example.ui.components.Za2zo2aPrimaryButton
import com.example.ui.components.Za2zo2aTopBar
import kotlinx.coroutines.delay

@Composable
fun VerifyOtpScreen(
    userId: String,
    email: String,
    authState: AuthUiState,
    onBack: () -> Unit,
    onVerify: (userId: String, otp: String) -> Unit,
    onResend: (userId: String, onDone: () -> Unit) -> Unit,
    onAuthenticated: (UserModel) -> Unit,
    onClearError: () -> Unit
) {
    val s = strings
    val snackbarHostState = remember { SnackbarHostState() }
    var otp by remember { mutableStateOf("") }
    var secondsLeft by remember { mutableIntStateOf(60) }

    LaunchedEffect(secondsLeft) {
        if (secondsLeft > 0) {
            delay(1000)
            secondsLeft--
        }
    }

    LaunchedEffect(authState) {
        when (authState) {
            is AuthUiState.Authenticated -> onAuthenticated(authState.user)
            is AuthUiState.Error -> {
                snackbarHostState.showSnackbar(authState.message)
                onClearError()
            }
            else -> Unit
        }
    }

    Scaffold(
        topBar = { Za2zo2aTopBar(title = s.otpVerifyTitle, onBack = onBack) },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Column(
                modifier = Modifier.widthIn(max = 420.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(72.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.MarkEmailRead,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(18.dp)
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = s.otpSentTo,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = email,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )

                Spacer(modifier = Modifier.height(24.dp))

                OutlinedTextField(
                    value = otp,
                    onValueChange = { if (it.length <= 6 && it.all(Char::isDigit)) otp = it },
                    placeholder = {
                        Text(
                            "• • • • • •",
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    },
                    textStyle = MaterialTheme.typography.headlineMedium.copy(
                        textAlign = TextAlign.Center,
                        letterSpacing = 10.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("otp_code_input")
                )

                Spacer(modifier = Modifier.height(24.dp))

                Za2zo2aPrimaryButton(
                    text = s.otpVerify,
                    enabled = otp.length == 6,
                    isLoading = authState is AuthUiState.Loading,
                    onClick = { onVerify(userId, otp) },
                    testTag = "otp_verify_button"
                )

                Spacer(modifier = Modifier.height(14.dp))

                TextButton(
                    enabled = secondsLeft == 0,
                    onClick = {
                        onResend(userId) {
                            secondsLeft = 60
                        }
                    }
                ) {
                    Text(
                        text = if (secondsLeft > 0) "${s.otpResendCode} (${secondsLeft}s)" else s.otpResendCode,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}
