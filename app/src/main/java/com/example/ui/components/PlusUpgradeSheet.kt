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
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.theme.GuardBlue
import com.example.ui.theme.GuardBlueSoft
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SafeEmerald
import com.example.ui.theme.SafeEmeraldSoft

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdateDetailsSheet(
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
                .testTag("update_details_sheet"),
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
                            .background(GuardBlue),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Update icon",
                            tint = PureWhite,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Text(
                        text = "Update v1.1",
                        style = MaterialTheme.typography.titleMedium,
                        color = GuardBlue,
                    )
                }
                StatusPill(
                    text = "INCLUDED",
                    textColor = SafeEmerald,
                    backgroundColor = SafeEmeraldSoft,
                    icon = Icons.Rounded.CheckCircle,
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "New Privacy Controls",
                    style = MaterialTheme.typography.headlineMedium,
                    color = InkPrimary,
                )
                Text(
                    text = "All privacy protections and smoother performance improvements are ready to use right away.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSecondary,
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                UpdateFeatureRow(
                    icon = Icons.Rounded.VisibilityOff,
                    title = "Mask Emergency Phone in Logs",
                    subtitle = "Hide saved numbers as •••• 1234 in alert history and status cards.",
                )
                UpdateFeatureRow(
                    icon = Icons.Rounded.Sms,
                    title = "Private SMS Warning Mode",
                    subtitle = "Send concise warning SMS alerts without exposing breach specifics.",
                )
                UpdateFeatureRow(
                    icon = Icons.Rounded.Radar,
                    title = "Strict All-App Intrusion Watch",
                    subtitle = "Monitor suspicious login alerts from every installed app automatically.",
                )
                UpdateFeatureRow(
                    icon = Icons.Rounded.PrivacyTip,
                    title = "Lock-Screen & Screenshot Protection",
                    subtitle = "Redact lock-screen alerts, block screenshots, and use silent discreet mode.",
                )
            }

            Button(
                onClick = onOpenSettings,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp)
                    .testTag("open_privacy_settings_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = GuardBlue),
            ) {
                Icon(
                    imageVector = Icons.Rounded.PrivacyTip,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Open Privacy Settings")
            }

            OutlinedButton(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("dismiss_update_sheet_button"),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, HairlineBorder),
            ) {
                Text("Got It", color = InkPrimary)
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
