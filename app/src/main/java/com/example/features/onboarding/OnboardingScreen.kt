package com.example.features.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.core.designsystem.components.OneHubBrandMark
import com.example.core.designsystem.components.PermissionExplanationCard
import com.example.core.designsystem.components.PrimaryButton
import com.example.core.designsystem.components.SecondaryButton
import com.example.core.designsystem.theme.OneHubCorners
import com.example.core.designsystem.theme.OneHubSpacing
import com.example.core.designsystem.theme.OneHubTheme

@Composable
fun OnboardingScreen(
    onComplete: (enableDemoMode: Boolean) -> Unit,
    onSetupPinLock: () -> Unit,
    modifier: Modifier = Modifier
) {
    var step by remember { mutableIntStateOf(0) }
    var enableDemoMode by remember { mutableStateOf(true) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(OneHubTheme.colors.background)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primary.copy(alpha = if (OneHubTheme.colors.isDark) 0.14f else 0.08f),
                        Color.Transparent,
                        Color.Transparent
                    )
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = OneHubSpacing.screenHorizontal)
        ) {
            // Header row with brand mark + Skip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OneHubBrandMark(size = 28.dp)
                    Text(
                        text = "ONEHUB",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = MaterialTheme.typography.titleMedium.letterSpacing
                        ),
                        color = OneHubTheme.colors.textMain
                    )
                }
                if (step < 2) {
                    TextButton(
                        onClick = { step = 2 },
                        modifier = Modifier.testTag("onboarding_skip_button")
                    ) {
                        Text(
                            text = "Skip",
                            style = MaterialTheme.typography.labelLarge,
                            color = OneHubTheme.colors.textSecondary
                        )
                    }
                }
            }

            // Progress dots
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                repeat(3) { index ->
                    val active = index == step
                    Box(
                        modifier = Modifier
                            .height(4.dp)
                            .weight(if (active) 2f else 1f)
                            .clip(OneHubCorners.pill)
                            .background(
                                if (index <= step) MaterialTheme.colorScheme.primary
                                else OneHubTheme.colors.divider
                            )
                    )
                }
            }

            // Step content
            AnimatedContent(
                targetState = step,
                transitionSpec = {
                    (fadeIn() + slideInHorizontally { it / 4 }) togetherWith
                        (fadeOut() + slideOutHorizontally { -it / 4 })
                },
                label = "onboarding_step",
                modifier = Modifier.weight(1f)
            ) { currentStep ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    when (currentStep) {
                        0 -> WelcomeStepContent()
                        1 -> PrivacyStepContent()
                        else -> SetupStepContent(
                            enableDemoMode = enableDemoMode,
                            onDemoModeToggle = { enableDemoMode = it },
                            onSetupPinLock = onSetupPinLock
                        )
                    }
                }
            }

            // Bottom action controls
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp, top = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                when (step) {
                    0 -> PrimaryButton(
                        text = "Continue",
                        onClick = { step = 1 },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("onboarding_continue_button")
                    )
                    1 -> {
                        PrimaryButton(
                            text = "I understand, continue",
                            onClick = { step = 2 },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("onboarding_privacy_continue_button")
                        )
                        SecondaryButton(
                            text = "Back",
                            onClick = { step = 0 },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    else -> {
                        PrimaryButton(
                            text = if (enableDemoMode) "Launch with Demo Mode" else "Enter Empty Workspace",
                            onClick = { onComplete(enableDemoMode) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("onboarding_finish_button")
                        )
                        SecondaryButton(
                            text = "Back",
                            onClick = { step = 1 },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WelcomeStepContent() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier.size(124.dp),
            shape = OneHubCorners.sheetDialog,
            color = OneHubTheme.colors.surface,
            border = BorderStroke(1.dp, OneHubTheme.colors.divider)
        ) {
            Box(contentAlignment = Alignment.Center) {
                OneHubBrandMark(size = 76.dp)
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "All Your Accounts.\nOne Place.",
            style = MaterialTheme.typography.displayMedium,
            color = OneHubTheme.colors.textMain,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "A calm, privacy-first workspace to organize multiple accounts across Google, email, and supported social services.",
            style = MaterialTheme.typography.bodyLarge,
            color = OneHubTheme.colors.textSecondary,
            textAlign = TextAlign.Center
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        FeatureHighlightRow(
            icon = Icons.Rounded.Layers,
            title = "Strict account separation",
            subtitle = "Every message, notification, and activity stays clearly tied to its source account."
        )
        FeatureHighlightRow(
            icon = Icons.Rounded.VerifiedUser,
            title = "Official APIs only",
            subtitle = "Honest capability boundaries with zero scraping, password collection, or hidden WebViews."
        )
        FeatureHighlightRow(
            icon = Icons.Rounded.AccountCircle,
            title = "Multi-account clarity",
            subtitle = "Label, categorize, color-code, and favorite accounts across providers without clutter."
        )
    }
}

@Composable
private fun PrivacyStepContent() {
    Column {
        Text(
            text = "Built for trust and transparency",
            style = MaterialTheme.typography.headlineMedium,
            color = OneHubTheme.colors.textMain
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Before you connect anything, here is how ONEHUB protects your data and handles provider permissions.",
            style = MaterialTheme.typography.bodyLarge,
            color = OneHubTheme.colors.textSecondary
        )
    }

    PermissionExplanationCard(
        title = "Privacy-first, local-first storage",
        description = "Account labels, categories, preferences, and optional demo records are stored locally on this device and excluded from cloud backups.",
        scopes = listOf(
            "No passwords or raw OAuth tokens stored in the database",
            "Sensitive account identifiers masked by default",
            "One-tap disconnect removes all local account records"
        ),
        icon = Icons.Rounded.PrivacyTip
    )

    PermissionExplanationCard(
        title = "Incremental official consent",
        description = "Provider integrations are currently unconfigured in Phase 1. When live APIs are added, ONEHUB requests only the narrowest scopes needed for the feature you use.",
        scopes = listOf(
            "Google sign-in never implies Gmail, Drive, or Calendar access",
            "Facebook & Instagram expose eligible approved API features only",
            "Unavailable capabilities always explain why honestly"
        ),
        icon = Icons.Rounded.Shield
    )
}

@Composable
private fun SetupStepContent(
    enableDemoMode: Boolean,
    onDemoModeToggle: (Boolean) -> Unit,
    onSetupPinLock: () -> Unit
) {
    Column {
        Text(
            text = "Choose how to start",
            style = MaterialTheme.typography.headlineMedium,
            color = OneHubTheme.colors.textMain
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Explore the full Phase 1 experience with clearly labeled sample data, or begin with a clean empty workspace.",
            style = MaterialTheme.typography.bodyLarge,
            color = OneHubTheme.colors.textSecondary
        )
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = OneHubCorners.featureCard,
        color = OneHubTheme.colors.surface,
        border = BorderStroke(
            1.dp,
            if (enableDemoMode) MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
            else OneHubTheme.colors.divider
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(OneHubSpacing.cardPadding),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(OneHubCorners.smallControl)
                    .background(OneHubTheme.colors.warningContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = OneHubTheme.colors.warning,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Local Demo Mode",
                    style = MaterialTheme.typography.titleMedium,
                    color = OneHubTheme.colors.textMain
                )
                Text(
                    text = "Preload 5 clearly labeled sample accounts, inbox threads, and alerts. Remove anytime in Settings.",
                    style = MaterialTheme.typography.bodySmall,
                    color = OneHubTheme.colors.textSecondary
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Switch(
                checked = enableDemoMode,
                onCheckedChange = onDemoModeToggle,
                modifier = Modifier.testTag("onboarding_demo_switch")
            )
        }
    }

    Surface(
        onClick = onSetupPinLock,
        modifier = Modifier.fillMaxWidth(),
        shape = OneHubCorners.featureCard,
        color = OneHubTheme.colors.surface,
        border = BorderStroke(1.dp, OneHubTheme.colors.divider)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(OneHubSpacing.cardPadding),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(OneHubCorners.smallControl)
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
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Set up App Lock PIN (Optional)",
                    style = MaterialTheme.typography.titleMedium,
                    color = OneHubTheme.colors.textMain
                )
                Text(
                    text = "Protect ONEHUB with a locally hashed 4-digit PIN. You can configure this later in Settings.",
                    style = MaterialTheme.typography.bodySmall,
                    color = OneHubTheme.colors.textSecondary
                )
            }
        }
    }
}

@Composable
private fun FeatureHighlightRow(
    icon: ImageVector,
    title: String,
    subtitle: String
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = OneHubCorners.standardCard,
        color = OneHubTheme.colors.surface,
        border = BorderStroke(1.dp, OneHubTheme.colors.divider)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(OneHubCorners.smallControl)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = OneHubTheme.colors.textMain
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = OneHubTheme.colors.textSecondary
                )
            }
        }
    }
}
