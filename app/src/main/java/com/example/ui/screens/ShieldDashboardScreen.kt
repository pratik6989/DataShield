package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AppTab
import com.example.ui.DataGuardUiState
import com.example.ui.components.CrispCard
import com.example.ui.components.EscalationStepperCard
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
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningAmberBorder
import com.example.ui.theme.WarningAmberSoft

@Composable
fun ShieldDashboardScreen(
    state: DataGuardUiState,
    onToggleProtection: (Boolean) -> Unit,
    onTestNextStrike: () -> Unit,
    onMarkSafeReset: () -> Unit,
    onRequestPermissions: () -> Unit,
    onOpenNotificationAccess: () -> Unit,
    onNavigateTab: (AppTab) -> Unit,
    onOpenUpdateSheet: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strike = state.settings.strikeCount
    val protectionOn = state.settings.protectionEnabled

    val statusColor by animateColorAsState(
        targetValue = when {
            !protectionOn -> InkTertiary
            strike >= 3 -> CriticalCrimson
            strike >= 1 -> WarningAmber
            else -> SafeEmerald
        },
        animationSpec = tween(220),
        label = "heroStatusColor",
    )
    val statusSoftBg by animateColorAsState(
        targetValue = when {
            !protectionOn -> SurfaceMuted
            strike >= 3 -> CriticalCrimsonSoft
            strike >= 1 -> WarningAmberSoft
            else -> SafeEmeraldSoft
        },
        animationSpec = tween(220),
        label = "heroStatusBg",
    )
    val statusBorder by animateColorAsState(
        targetValue = when {
            !protectionOn -> HairlineBorder
            strike >= 3 -> CriticalCrimsonBorder
            strike >= 1 -> WarningAmberBorder
            else -> SafeEmeraldBorder
        },
        animationSpec = tween(220),
        label = "heroStatusBorder",
    )

    val previewHero = if (LocalInspectionMode.current) painterResource(R.drawable.img_shield_hero) else null

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(PureWhite),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Top Utility Bar: Clean "Update" chip with circular "+" icon at Top-Left Corner
        item(key = "header") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val upgraded = state.settings.isUpgradeUnlocked
                    Surface(
                        onClick = onOpenUpdateSheet,
                        shape = CircleShape,
                        color = if (upgraded) SafeEmeraldSoft else GuardBlueSoft,
                        border = BorderStroke(
                            1.dp,
                            if (upgraded) SafeEmeraldBorder else GuardBlue.copy(alpha = 0.35f),
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("top_left_upgrade_button"),
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 6.dp, end = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(if (upgraded) SafeEmerald else GuardBlue),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = if (upgraded) Icons.Rounded.CheckCircle else Icons.Rounded.Add,
                                    contentDescription = "Upgrade icon",
                                    tint = PureWhite,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                            Text(
                                text = "Upgrade",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (upgraded) SafeEmerald else GuardBlue,
                            )
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(PureWhite)
                                    .padding(horizontal = 8.dp, vertical = 3.dp),
                            ) {
                                Text(
                                    text = if (upgraded) "ACTIVE" else "₹120",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (upgraded) SafeEmerald else GuardBlue,
                                )
                            }
                        }
                    }

                    StatusPill(
                        text = "${state.permissions.grantedCount}/4 Ready",
                        textColor = if (state.permissions.allReady) SafeEmerald else GuardBlue,
                        backgroundColor = if (state.permissions.allReady) SafeEmeraldSoft else GuardBlueSoft,
                        icon = if (state.permissions.allReady) Icons.Rounded.CheckCircle else Icons.Rounded.Security,
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(GuardBlueSoft),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = "DataShield logo",
                            tint = GuardBlue,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    Column {
                        Text(
                            text = "DataShield",
                            style = MaterialTheme.typography.headlineSmall,
                            color = InkPrimary,
                        )
                        Text(
                            text = "${state.enabledPlatformCount} platforms watched",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkTertiary,
                        )
                    }
                }
            }
        }

        // Hero Shield Card on Crisp Pure White
        item(key = "hero") {
            CrispCard(
                modifier = Modifier.widthIn(max = 680.dp),
                containerColor = PureWhite,
                borderColor = statusBorder,
                contentPadding = PaddingValues(0.dp),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 7.2f)
                        .background(PureWhite),
                    contentAlignment = Alignment.Center,
                ) {
                    AsyncImage(
                        model = R.drawable.img_shield_hero,
                        contentDescription = "Security shield protecting online accounts",
                        placeholder = previewHero,
                        error = previewHero,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    StatusPill(
                        text = when {
                            !protectionOn -> "PAUSED"
                            strike >= 3 -> "AUTO-CALL TRIGGERED"
                            strike == 2 -> "WARNING SMS #2 SENT"
                            strike == 1 -> "WARNING SMS #1 SENT"
                            else -> "SHIELD ACTIVE"
                        },
                        textColor = statusColor,
                        backgroundColor = statusSoftBg,
                        icon = when {
                            !protectionOn -> Icons.Rounded.Security
                            strike >= 1 -> Icons.Rounded.Warning
                            else -> Icons.Rounded.VerifiedUser
                        },
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(14.dp),
                    )
                }

                Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = when {
                                    !protectionOn -> "Monitoring Paused"
                                    strike >= 3 -> "Critical Intrusion Alert"
                                    strike >= 1 -> "Unknown Access Detected"
                                    else -> "Your Data Is Protected"
                                },
                                style = MaterialTheme.typography.titleLarge,
                                color = InkPrimary,
                            )
                            Text(
                                text = when {
                                    !protectionOn -> "Turn on to watch platform security alerts"
                                    strike >= 3 -> "Emergency contact call escalated"
                                    strike == 2 -> "Next detection will auto-call your contact"
                                    strike == 1 -> "Warning SMS #1 dispatched to emergency contact"
                                    else -> "Instant SMS & call ready for unauthorized access"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSecondary,
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Switch(
                            checked = protectionOn,
                            onCheckedChange = onToggleProtection,
                            modifier = Modifier.testTag("protection_master_switch"),
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = PureWhite,
                                checkedTrackColor = SafeEmerald,
                                uncheckedThumbColor = PureWhite,
                                uncheckedTrackColor = HairlineBorder,
                            ),
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Button(
                            onClick = onTestNextStrike,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("test_next_strike_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (strike >= 2) CriticalCrimson else GuardBlue,
                            ),
                        ) {
                            Icon(
                                imageVector = if (strike >= 2) Icons.Rounded.Call else Icons.Rounded.Bolt,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = when (strike) {
                                    0 -> "Test SMS #1"
                                    1 -> "Test SMS #2"
                                    else -> "Test Auto-Call"
                                },
                                maxLines = 1,
                            )
                        }
                        OutlinedButton(
                            onClick = onMarkSafeReset,
                            enabled = strike > 0 || state.activeIncidentCount > 0,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("mark_safe_reset_button"),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, HairlineBorder),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = if (strike > 0 || state.activeIncidentCount > 0) SafeEmerald else InkTertiary,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Mark Safe",
                                color = if (strike > 0 || state.activeIncidentCount > 0) InkPrimary else InkTertiary,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }

        // 3-Strike Escalation Stepper
        item(key = "stepper") {
            EscalationStepperCard(
                strikeCount = strike,
                hasContact = state.settings.hasEmergencyContact,
                safeTestMode = state.settings.safeTestMode,
                modifier = Modifier.widthIn(max = 680.dp),
            )
        }

        // Emergency Contact Quick Card
        item(key = "contact") {
            val hasContact = state.settings.hasEmergencyContact
            CrispCard(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .testTag("emergency_contact_quick_card"),
                onClick = { onNavigateTab(AppTab.SETTINGS) },
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(if (hasContact) SafeEmeraldSoft else WarningAmberSoft),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (hasContact) Icons.Rounded.Call else Icons.Rounded.PersonAdd,
                            contentDescription = "Emergency contact",
                            tint = if (hasContact) SafeEmerald else WarningAmber,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (hasContact) state.settings.contactName.ifBlank { "Emergency Contact" }
                            else "Add Emergency Contact",
                            style = MaterialTheme.typography.titleMedium,
                            color = InkPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = if (hasContact) "${state.settings.displayPhone()} · ${state.settings.contactRelation}"
                            else "Tap to pick a number for 2 SMS warnings & auto-call",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = "Open settings",
                        tint = InkTertiary,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }

        // Permission Readiness Banner (shown whenever any permission needs attention)
        if (!state.permissions.allReady) {
            item(key = "permissions") {
                CrispCard(
                    modifier = Modifier.widthIn(max = 680.dp),
                    containerColor = GuardBlueSoft.copy(alpha = 0.45f),
                    borderColor = GuardBlue.copy(alpha = 0.25f),
                ) {
                    Text(
                        text = "Finish Safety Setup",
                        style = MaterialTheme.typography.titleMedium,
                        color = InkPrimary,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Grant SMS, Call, and Alert Listener access so DataShield can watch platforms and escalate automatically.",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary,
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Button(
                            onClick = onRequestPermissions,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("grant_sms_call_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = GuardBlue),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Sms,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("SMS & Call", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = onOpenNotificationAccess,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("open_listener_settings_button"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, GuardBlue.copy(alpha = 0.4f)),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsActive,
                                contentDescription = null,
                                tint = GuardBlue,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Alert Access", color = GuardBlue, maxLines = 1)
                        }
                    }
                }
            }
        }

        // Latest Alert Snapshot
        item(key = "latest_header") {
            SectionHeader(
                title = "Recent Activity",
                actionLabel = if (state.incidents.isNotEmpty()) "View All" else "Scan Email",
                onAction = {
                    onNavigateTab(if (state.incidents.isNotEmpty()) AppTab.ALERTS else AppTab.MONITOR)
                },
                modifier = Modifier.widthIn(max = 680.dp),
            )
        }

        item(key = "latest_card") {
            val latest = state.incidents.firstOrNull()
            if (latest == null) {
                CrispCard(
                    modifier = Modifier.widthIn(max = 680.dp),
                    containerColor = SoftSurface,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(SafeEmeraldSoft),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VerifiedUser,
                                contentDescription = null,
                                tint = SafeEmerald,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        Column {
                            Text(
                                text = "No intrusions detected",
                                style = MaterialTheme.typography.titleSmall,
                                color = InkPrimary,
                            )
                            Text(
                                text = "Tap Test SMS #1 above to verify your escalation flow.",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSecondary,
                            )
                        }
                    }
                }
            } else {
                val color: Color = when {
                    latest.resolved -> SafeEmerald
                    latest.strikeNumber >= 3 -> CriticalCrimson
                    else -> WarningAmber
                }
                CrispCard(
                    modifier = Modifier.widthIn(max = 680.dp),
                    onClick = { onNavigateTab(AppTab.ALERTS) },
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = latest.platform,
                            style = MaterialTheme.typography.titleSmall,
                            color = InkPrimary,
                            fontWeight = FontWeight.SemiBold,
                        )
                        StatusPill(
                            text = if (latest.resolved) "Resolved" else "Strike ${latest.strikeNumber}/3",
                            textColor = color,
                            backgroundColor = color.copy(alpha = 0.1f),
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = latest.title,
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${latest.deliveryStatus} · ${formatTimestamp(latest.timestampMillis)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = InkTertiary,
                    )
                }
            }
        }

        item(key = "bottom_space") {
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
