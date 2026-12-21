package com.example.features.security

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.core.designsystem.components.OneHubBrandMark
import com.example.core.designsystem.theme.OneHubCorners
import com.example.core.designsystem.theme.OneHubSpacing
import com.example.core.designsystem.theme.OneHubTheme
import com.example.core.security.PinSecurity

enum class PinMode { SETUP, UNLOCK }

@Composable
fun PinLockScreen(
    mode: PinMode,
    expectedHash: String = "",
    salt: String = "",
    biometricEnabled: Boolean = false,
    promptTitle: String = "Unlock ONEHUB",
    promptSubtitle: String = "Enter your 4-digit PIN to continue.",
    onPinConfirmed: (String) -> Unit,
    onUnlocked: () -> Unit,
    onResetPinLock: () -> Unit = {},
    onCancel: (() -> Unit)? = null
) {
    val context = LocalContext.current
    var entered by remember { mutableStateOf("") }
    var firstEntry by remember { mutableStateOf<String?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showResetDialog by remember { mutableStateOf(false) }

    val canUseBiometric = remember(context, biometricEnabled, mode) {
        mode == PinMode.UNLOCK && biometricEnabled && BiometricHelper.canAuthenticate(context)
    }

    fun launchBiometric() {
        BiometricHelper.authenticate(
            context = context,
            title = promptTitle,
            subtitle = "Use fingerprint or face to unlock",
            onSuccess = onUnlocked,
            onError = { msg -> errorMessage = msg }
        )
    }

    LaunchedEffect(canUseBiometric) {
        if (canUseBiometric) {
            launchBiometric()
        }
    }

    val title = when {
        mode == PinMode.UNLOCK -> promptTitle
        firstEntry == null -> "Create a 4-digit PIN"
        else -> "Confirm your PIN"
    }
    val subtitle = when {
        mode == PinMode.UNLOCK -> promptSubtitle
        firstEntry == null -> "Stored securely as a salted SHA-256 hash on this device."
        else -> "Re-enter the same 4 digits to enable App Lock."
    }

    fun handleDigit(digit: String) {
        if (entered.length >= 4) return
        errorMessage = null
        val updated = entered + digit
        entered = updated
        if (updated.length == 4) {
            if (mode == PinMode.SETUP) {
                if (firstEntry == null) {
                    firstEntry = updated
                    entered = ""
                } else if (firstEntry == updated) {
                    onPinConfirmed(updated)
                } else {
                    errorMessage = "PINs did not match. Please try again."
                    firstEntry = null
                    entered = ""
                }
            } else {
                if (PinSecurity.verifyPin(updated, expectedHash, salt)) {
                    onUnlocked()
                } else {
                    errorMessage = "Incorrect PIN. Try again."
                    entered = ""
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(OneHubTheme.colors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = OneHubSpacing.screenHorizontal, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(top = 24.dp)
            ) {
                OneHubBrandMark(size = 44.dp)
                Spacer(modifier = Modifier.height(20.dp))
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = OneHubTheme.colors.textMain
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = OneHubTheme.colors.textSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(modifier = Modifier.height(28.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                    repeat(4) { index ->
                        val filled = index < entered.length
                        Box(
                            modifier = Modifier
                                .size(16.dp)
                                .clip(CircleShape)
                                .background(
                                    if (filled) MaterialTheme.colorScheme.primary
                                    else OneHubTheme.colors.divider
                                )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = errorMessage ?: "",
                    style = MaterialTheme.typography.bodySmall,
                    color = OneHubTheme.colors.error,
                    textAlign = TextAlign.Center
                )
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(bottom = 12.dp)
            ) {
                val rows = listOf(
                    listOf("1", "2", "3"),
                    listOf("4", "5", "6"),
                    listOf("7", "8", "9")
                )
                rows.forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(22.dp)) {
                        row.forEach { digit ->
                            PinKeyButton(label = digit, onClick = { handleDigit(digit) })
                        }
                    }
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(22.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = {
                            if (canUseBiometric) {
                                launchBiometric()
                            } else {
                                errorMessage = if (mode == PinMode.SETUP) {
                                    "Finish creating your PIN first."
                                } else {
                                    "Enable Biometric unlock in Settings."
                                }
                            }
                        },
                        modifier = Modifier
                            .size(68.dp)
                            .testTag("pin_biometric_button"),
                        shape = CircleShape,
                        color = if (canUseBiometric) MaterialTheme.colorScheme.primaryContainer else OneHubTheme.colors.surface,
                        border = BorderStroke(
                            1.dp,
                            if (canUseBiometric) MaterialTheme.colorScheme.primary else OneHubTheme.colors.divider
                        )
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Fingerprint,
                                contentDescription = if (canUseBiometric) "Unlock with biometric" else "Biometric unavailable",
                                tint = if (canUseBiometric) MaterialTheme.colorScheme.primary else OneHubTheme.colors.textSecondary,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                    PinKeyButton(label = "0", onClick = { handleDigit("0") })
                    Surface(
                        onClick = {
                            if (entered.isNotEmpty()) {
                                entered = entered.dropLast(1)
                                errorMessage = null
                            }
                        },
                        modifier = Modifier.size(68.dp),
                        shape = CircleShape,
                        color = OneHubTheme.colors.surface,
                        border = BorderStroke(1.dp, OneHubTheme.colors.divider)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Backspace,
                                contentDescription = "Delete digit",
                                tint = OneHubTheme.colors.textMain,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                if (onCancel != null) {
                    TextButton(onClick = onCancel) {
                        Text(
                            text = "Cancel",
                            style = MaterialTheme.typography.labelLarge,
                            color = OneHubTheme.colors.textSecondary
                        )
                    }
                } else if (mode == PinMode.UNLOCK) {
                    TextButton(
                        onClick = { showResetDialog = true },
                        modifier = Modifier.testTag("forgot_pin_button")
                    ) {
                        Text(
                            text = "Forgot PIN?",
                            style = MaterialTheme.typography.labelLarge,
                            color = OneHubTheme.colors.textSecondary
                        )
                    }
                }
            }
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            shape = OneHubCorners.sheetDialog,
            containerColor = OneHubTheme.colors.elevatedSurface,
            title = { Text("Reset App Lock PIN?") },
            text = {
                Text(
                    "ONEHUB does not transmit or store a recoverable copy of your PIN. Resetting removes the local lock so you can create a new one.",
                    color = OneHubTheme.colors.textSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetDialog = false
                        onResetPinLock()
                    }
                ) {
                    Text("Reset PIN", color = OneHubTheme.colors.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun PinKeyButton(label: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = Modifier
            .size(68.dp)
            .testTag("pin_key_$label"),
        shape = CircleShape,
        color = OneHubTheme.colors.surface,
        border = BorderStroke(1.dp, OneHubTheme.colors.divider)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Medium),
                color = OneHubTheme.colors.textMain
            )
        }
    }
}
