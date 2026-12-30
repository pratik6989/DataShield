package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdateDetailsSheet(
    isUpgradeUnlocked: Boolean,
    onActivateUpgrade: () -> Unit,
    onRevertToFree: () -> Unit,
    onOpenSettings: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = PureWhite,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 10.dp)
                .testTag("upgrade_120_sheet"),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(if (isUpgradeUnlocked) SafeEmerald else GuardBlue),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (isUpgradeUnlocked) Icons.Rounded.CheckCircle else Icons.Rounded.Add,
                            contentDescription = "Upgrade icon",
                            tint = PureWhite,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Text(
                        text = "DataShield Upgrade",
                        style = MaterialTheme.typography.titleMedium,
                        color = if (isUpgradeUnlocked) SafeEmerald else GuardBlue,
                    )
                }
                StatusPill(
                    text = if (isUpgradeUnlocked) "ACTIVE" else "ALL APPS",
                    textColor = if (isUpgradeUnlocked) SafeEmerald else GuardBlue,
                    backgroundColor = if (isUpgradeUnlocked) SafeEmeraldSoft else GuardBlueSoft,
                    icon = if (isUpgradeUnlocked) Icons.Rounded.CheckCircle else Icons.Rounded.Radar,
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Privacy in Every Online App",
                    style = MaterialTheme.typography.headlineMedium,
                    color = InkPrimary,
                )
                Text(
                    text = "Protect every installed online app against unknown access attempts with automatic 2-SMS warning, alarm sound, and 3rd-strike calling.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSecondary,
                )
            }

            // ₹120 Upgrade Price Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = if (isUpgradeUnlocked) SafeEmeraldSoft else SoftSurface,
                border = BorderStroke(1.dp, if (isUpgradeUnlocked) SafeEmeraldBorder else HairlineBorder),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = if (isUpgradeUnlocked) "Current Plan" else "One-Time Upgrade",
                            style = MaterialTheme.typography.labelMedium,
                            color = InkSecondary,
                        )
                        Text(
                            text = if (isUpgradeUnlocked) "Every Online App Protected" else "All-App Privacy Shield",
                            style = MaterialTheme.typography.titleMedium,
                            color = InkPrimary,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    Text(
                        text = "₹120",
                        style = MaterialTheme.typography.displaySmall,
                        color = if (isUpgradeUnlocked) SafeEmerald else GuardBlue,
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                UpdateFeatureRow(
                    icon = Icons.Rounded.Radar,
                    title = "Every Online App Monitored",
                    subtitle = "Automatically watches Gmail, WhatsApp, Instagram, Facebook, banking, shopping, and any other installed online app.",
                )
                UpdateFeatureRow(
                    icon = Icons.Rounded.Shield,
                    title = "Full 3-Strike Escalation Everywhere",
                    subtitle = "Triggers Warning SMS #1, Warning SMS #2, alarm sound, and auto-call on the 3rd intrusion from any app.",
                )
                UpdateFeatureRow(
                    icon = Icons.Rounded.NotificationsActive,
                    title = "Real-Time Unknown Access Alerts",
                    subtitle = "Flags unrecognized sign-ins, verification probes, and suspicious login activity across the whole phone.",
                )
                UpdateFeatureRow(
                    icon = Icons.Rounded.PrivacyTip,
                    title = "Complete Privacy Controls",
                    subtitle = "Lock-screen redaction, screenshot blocking, masked phone logs, and private SMS warnings.",
                )
            }

            if (!isUpgradeUnlocked) {
                Button(
                    onClick = onActivateUpgrade,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .testTag("activate_upgrade_120_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GuardBlue),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Upgrade Now · ₹120")
                }
                Text(
                    text = "Preview mode: tapping activates all-app privacy in this build. Live ₹120 billing requires Google Play Billing before store release.",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkTertiary,
                )
            } else {
                Button(
                    onClick = onOpenSettings,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                        .testTag("open_privacy_settings_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SafeEmerald),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PrivacyTip,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Manage Privacy Settings")
                }
                OutlinedButton(
                    onClick = onRevertToFree,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("revert_free_plan_button"),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, HairlineBorder),
                ) {
                    Text("Switch Back to Free Plan", color = InkPrimary)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}

@Composable
private fun UpdateFeatureRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(GuardBlueSoft),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = GuardBlue,
                modifier = Modifier.size(18.dp),
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = InkPrimary,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = InkSecondary,
            )
        }
    }
}
