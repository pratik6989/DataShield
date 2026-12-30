package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.MonitoredAccountEntity
import com.example.ui.DataGuardUiState
import com.example.ui.components.CrispCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.formatTimestamp
import com.example.ui.theme.CriticalCrimson
import com.example.ui.theme.CriticalCrimsonBorder
import com.example.ui.theme.CriticalCrimsonSoft
import com.example.ui.theme.GuardBlue
import com.example.ui.theme.GuardBlueSoft
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.InkTertiary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SafeEmerald
import com.example.ui.theme.SafeEmeraldBorder
import com.example.ui.theme.SafeEmeraldSoft
import com.example.ui.theme.SoftSurface
import com.example.ui.theme.SurfaceMuted

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MonitorScreen(
    state: DataGuardUiState,
    onScanEmail: (String) -> Unit,
    onTogglePlatform: (Long, Boolean) -> Unit,
    onAddPlatform: (name: String, packageName: String, category: String, identifier: String) -> Unit,
    onDeletePlatform: (MonitoredAccountEntity) -> Unit,
    onOpenNotificationAccess: () -> Unit,
    onOpenUpgradeSheet: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var emailInput by rememberSaveable(state.settings.lastScanEmail) {
        mutableStateOf(state.settings.lastScanEmail)
    }
    var showAddSheet by rememberSaveable { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(PureWhite),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        item(key = "title") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp),
            ) {
                Text(
                    text = "Platform Monitor",
                    style = MaterialTheme.typography.headlineMedium,
                    color = InkPrimary,
                )
                Text(
                    text = "Scan email data breaches and watch incoming platform security alerts in real time.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSecondary,
                )
            }
        }

        // Live Notification Listener Status Card
        item(key = "listener_status") {
            val enabled = state.permissions.listenerEnabled
            CrispCard(
                modifier = Modifier.widthIn(max = 680.dp),
                containerColor = if (enabled) SafeEmeraldSoft.copy(alpha = 0.6f) else SoftSurface,
                borderColor = if (enabled) SafeEmeraldBorder else HairlineBorder,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(if (enabled) SafeEmeraldSoft else GuardBlueSoft),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (enabled) Icons.Rounded.Radar else Icons.Rounded.NotificationsActive,
                            contentDescription = "Live alert monitor",
                            tint = if (enabled) SafeEmerald else GuardBlue,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (enabled) "Live Alert Listener Active" else "Enable Live Alert Listener",
                            style = MaterialTheme.typography.titleSmall,
                            color = InkPrimary,
                        )
                        Text(
                            text = if (enabled) "Scanning notifications for unknown sign-ins & breach warnings"
                            else "Allows DataShield to catch suspicious login alerts automatically",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary,
                        )
                    }
                }
                if (!enabled) {
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedButton(
                        onClick = onOpenNotificationAccess,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("monitor_enable_listener_button"),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, GuardBlue.copy(alpha = 0.45f)),
                    ) {
                        Text("Open Notification Access Settings", color = GuardBlue)
                    }
                }
            }
        }

        // Every Online App Privacy Banner (₹120 Upgrade)
        item(key = "all_app_upgrade_banner") {
            val upgraded = state.settings.isUpgradeUnlocked && state.settings.strictUnknownAppWatch
            CrispCard(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .testTag("monitor_all_app_upgrade_card"),
                containerColor = if (upgraded) SafeEmeraldSoft.copy(alpha = 0.55f) else GuardBlueSoft.copy(alpha = 0.45f),
                borderColor = if (upgraded) SafeEmeraldBorder else GuardBlue.copy(alpha = 0.3f),
                onClick = onOpenUpgradeSheet,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (upgraded) "Every Online App Protected" else "Privacy in Every Online App",
                            style = MaterialTheme.typography.titleSmall,
                            color = InkPrimary,
                        )
                        Text(
                            text = if (upgraded) "All-app intrusion watch is active across every installed app"
                            else "Upgrade for ₹120 to watch every online app automatically",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary,
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    StatusPill(
                        text = if (upgraded) "Active" else "₹120",
                        textColor = if (upgraded) SafeEmerald else PureWhite,
                        backgroundColor = if (upgraded) SafeEmeraldSoft else GuardBlue,
                    )
                }
            }
        }

        // Real Email Data Breach Exposure Scanner
        item(key = "email_scan") {
            CrispCard(
                modifier = Modifier.widthIn(max = 680.dp),
                containerColor = PureWhite,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Email,
                        contentDescription = null,
                        tint = GuardBlue,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = "Email Data Breach Check",
                        style = MaterialTheme.typography.titleMedium,
                        color = InkPrimary,
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Live check against the public XposedOrNot breach index to see if your email was exposed online.",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary,
                )
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = emailInput,
                    onValueChange = { emailInput = it },
                    placeholder = { Text("you@example.com", color = InkTertiary) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("breach_email_input"),
                    shape = RoundedCornerShape(14.dp),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Search,
                    ),
                    keyboardActions = KeyboardActions(
                        onSearch = { if (emailInput.isNotBlank()) onScanEmail(emailInput) },
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GuardBlue,
                        unfocusedBorderColor = HairlineBorder,
                        focusedContainerColor = PureWhite,
                        unfocusedContainerColor = SoftSurface,
                    ),
                )

                Spacer(modifier = Modifier.height(10.dp))

                Button(
                    onClick = { onScanEmail(emailInput) },
                    enabled = !state.isScanningEmail && emailInput.isNotBlank(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("scan_email_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GuardBlue),
                ) {
                    if (state.isScanningEmail) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = PureWhite,
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Scanning...")
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Check Exposure Now")
                    }
                }

                // Result card inline
                val result = state.lastBreachResult
                if (result != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    val bg = when {
                        result.errorMessage != null -> SurfaceMuted
                        result.isExposed -> CriticalCrimsonSoft
                        else -> SafeEmeraldSoft
                    }
                    val border = when {
                        result.errorMessage != null -> HairlineBorder
                        result.isExposed -> CriticalCrimsonBorder
                        else -> SafeEmeraldBorder
                    }
                    val fg = when {
                        result.errorMessage != null -> InkSecondary
                        result.isExposed -> CriticalCrimson
                        else -> SafeEmerald
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(bg)
                            .padding(12.dp),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = if (result.isExposed) Icons.Rounded.Warning else Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = fg,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = when {
                                        result.errorMessage != null -> "Check Unavailable"
                                        result.isExposed -> "${result.breaches.size} Breach(es) Detected"
                                        else -> "No Public Breaches Found"
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    color = fg,
                                )
                            }
                            Text(
                                text = when {
                                    result.errorMessage != null -> result.errorMessage
                                    result.isExposed -> "Exposed in: ${result.breaches.take(6).joinToString(", ")}"
                                    else -> "${result.email} did not match known breach records."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = InkPrimary,
                            )
                            Text(
                                text = "Checked ${formatTimestamp(result.checkedAtMillis)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = InkTertiary,
                            )
                        }
                    }
                }
            }
        }

        // Monitored Platforms Header
        item(key = "platforms_header") {
            SectionHeader(
                title = "Watched Online Platforms (${state.enabledPlatformCount})",
                actionLabel = "Add",
                onAction = { showAddSheet = true },
                modifier = Modifier.widthIn(max = 680.dp),
            )
        }

        items(items = state.accounts, key = { it.id }) { account ->
            CrispCard(
                modifier = Modifier.widthIn(max = 680.dp),
                containerColor = if (account.isEnabled) PureWhite else SoftSurface,
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (account.isEnabled) GuardBlueSoft else SurfaceMuted),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Language,
                            contentDescription = account.platformName,
                            tint = if (account.isEnabled) GuardBlue else InkTertiary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = account.platformName,
                            style = MaterialTheme.typography.titleSmall,
                            color = if (account.isEnabled) InkPrimary else InkSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = account.category,
                                style = MaterialTheme.typography.bodySmall,
                                color = InkTertiary,
                            )
                            if (account.lastAlertAtMillis > 0L) {
                                StatusPill(
                                    text = "Alerted",
                                    textColor = CriticalCrimson,
                                    backgroundColor = CriticalCrimsonSoft,
                                )
                            }
                        }
                    }
                    IconButton(onClick = { onDeletePlatform(account) }) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Remove ${account.platformName}",
                            tint = InkTertiary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Switch(
                        checked = account.isEnabled,
                        onCheckedChange = { onTogglePlatform(account.id, it) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = PureWhite,
                            checkedTrackColor = GuardBlue,
                            uncheckedThumbColor = PureWhite,
                            uncheckedTrackColor = HairlineBorder,
                        ),
                    )
                }
            }
        }

        item(key = "monitor_bottom_space") {
            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    if (showAddSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var platformName by rememberSaveable { mutableStateOf("") }
        var category by rememberSaveable { mutableStateOf("Social") }
        var identifier by rememberSaveable { mutableStateOf("") }

        ModalBottomSheet(
            onDismissRequest = { showAddSheet = false },
            sheetState = sheetState,
            containerColor = PureWhite,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "Add Online Platform",
                    style = MaterialTheme.typography.headlineSmall,
                    color = InkPrimary,
                )
                OutlinedTextField(
                    value = platformName,
                    onValueChange = { platformName = it },
                    label = { Text("Platform Name (e.g. LinkedIn)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_platform_name_input"),
                    shape = RoundedCornerShape(14.dp),
                )
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("Category (Social, Finance, Work)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                )
                OutlinedTextField(
                    value = identifier,
                    onValueChange = { identifier = it },
                    label = { Text("Account Email or Handle (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                )
                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    onClick = {
                        onAddPlatform(platformName, "", category, identifier)
                        showAddSheet = false
                    },
                    enabled = platformName.isNotBlank(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                        .testTag("confirm_add_platform_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GuardBlue),
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Add Platform")
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}
