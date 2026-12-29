package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.PendingCallEscalation
import com.example.ui.theme.CriticalCrimson
import com.example.ui.theme.CriticalCrimsonBorder
import com.example.ui.theme.CriticalCrimsonSoft
import com.example.ui.theme.GuardBlue
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.InkTertiary
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SafeEmerald
import com.example.ui.theme.SafeEmeraldSoft
import com.example.ui.theme.SoftSurface
import com.example.ui.theme.SurfaceMuted
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningAmberBorder
import com.example.ui.theme.WarningAmberSoft
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun CrispCard(
    modifier: Modifier = Modifier,
    containerColor: Color = PureWhite,
    borderColor: Color = HairlineBorder,
    contentPadding: PaddingValues = PaddingValues(18.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    if (onClick != null) {
        Surface(
            onClick = onClick,
            modifier = modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = containerColor,
            border = BorderStroke(1.dp, borderColor),
        ) {
            Column(modifier = Modifier.padding(contentPadding), content = content)
        }
    } else {
        Surface(
            modifier = modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = containerColor,
            border = BorderStroke(1.dp, borderColor),
        ) {
            Column(modifier = Modifier.padding(contentPadding), content = content)
        }
    }
}

@Composable
fun StatusPill(
    text: String,
    textColor: Color,
    backgroundColor: Color,
    icon: ImageVector? = null,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(backgroundColor)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = textColor,
                modifier = Modifier.size(14.dp),
            )
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = textColor,
        )
    }
}

@Composable
fun EscalationStepperCard(
    strikeCount: Int,
    hasContact: Boolean,
    safeTestMode: Boolean,
    modifier: Modifier = Modifier,
) {
    CrispCard(
        modifier = modifier,
        containerColor = SoftSurface,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text(
                    text = "3-Step Escalation Protocol",
                    style = MaterialTheme.typography.titleMedium,
                    color = InkPrimary,
                )
                Text(
                    text = if (safeTestMode) "Safe Test Mode (simulated)"
                    else "Real SMS #1, SMS #2, then Auto-Call",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary,
                )
            }
            val badgeBg by animateColorAsState(
                targetValue = when {
                    strikeCount >= 3 -> CriticalCrimsonSoft
                    strikeCount >= 1 -> WarningAmberSoft
                    else -> SafeEmeraldSoft
                },
                animationSpec = tween(220),
                label = "strikeBadgeBg",
            )
            val badgeFg by animateColorAsState(
                targetValue = when {
                    strikeCount >= 3 -> CriticalCrimson
                    strikeCount >= 1 -> WarningAmber
                    else -> SafeEmerald
                },
                animationSpec = tween(220),
                label = "strikeBadgeFg",
            )
            StatusPill(
                text = "$strikeCount / 3",
                textColor = badgeFg,
                backgroundColor = badgeBg,
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Smooth animated progress track
        val progress by animateFloatAsState(
            targetValue = (strikeCount / 3f).coerceIn(0f, 1f),
            animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
            label = "escalationProgress",
        )
        val trackColor by animateColorAsState(
            targetValue = when {
                strikeCount >= 3 -> CriticalCrimson
                strikeCount >= 1 -> WarningAmber
                else -> GuardBlue
            },
            animationSpec = tween(220),
            label = "trackColor",
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(CircleShape)
                .background(HairlineBorder),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress)
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(trackColor),
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            EscalationStepTile(
                stepLabel = "1ST",
                title = "SMS #1",
                subtitle = "Warning",
                icon = Icons.Rounded.Sms,
                active = strikeCount >= 1,
                accentColor = WarningAmber,
                softBg = WarningAmberSoft,
                border = WarningAmberBorder,
                modifier = Modifier.weight(1f),
            )
            EscalationStepTile(
                stepLabel = "2ND",
                title = "SMS #2",
                subtitle = "Urgent",
                icon = Icons.Rounded.Sms,
                active = strikeCount >= 2,
                accentColor = WarningAmber,
                softBg = WarningAmberSoft,
                border = WarningAmberBorder,
                modifier = Modifier.weight(1f),
            )
            EscalationStepTile(
                stepLabel = "3RD",
                title = "Auto-Call",
                subtitle = "Emergency",
                icon = Icons.Rounded.Call,
                active = strikeCount >= 3,
                accentColor = CriticalCrimson,
                softBg = CriticalCrimsonSoft,
                border = CriticalCrimsonBorder,
                modifier = Modifier.weight(1f),
            )
        }

        if (!hasContact) {
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Warning,
                    contentDescription = null,
                    tint = WarningAmber,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = "Add an emergency contact in Settings to enable real SMS & auto-call.",
                    style = MaterialTheme.typography.bodySmall,
                    color = WarningAmber,
                )
            }
        }
    }
}

@Composable
private fun EscalationStepTile(
    stepLabel: String,
    title: String,
    subtitle: String,
    icon: ImageVector,
    active: Boolean,
    accentColor: Color,
    softBg: Color,
    border: Color,
    modifier: Modifier = Modifier,
) {
    val bg by animateColorAsState(
        targetValue = if (active) softBg else PureWhite,
        animationSpec = tween(220),
        label = "stepBg",
    )
    val brd by animateColorAsState(
        targetValue = if (active) border else HairlineBorder,
        animationSpec = tween(220),
        label = "stepBorder",
    )
    val fg by animateColorAsState(
        targetValue = if (active) accentColor else InkTertiary,
        animationSpec = tween(220),
        label = "stepFg",
    )

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = bg,
        border = BorderStroke(1.dp, brd),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stepLabel,
                style = MaterialTheme.typography.labelSmall,
                color = fg,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Icon(
                imageVector = if (active && stepLabel != "3RD") Icons.Rounded.CheckCircle else icon,
                contentDescription = "$title status",
                tint = fg,
                modifier = Modifier.size(22.dp),
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = if (active) InkPrimary else InkSecondary,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = InkTertiary,
            )
        }
    }
}

@Composable
fun AutoCallCountdownDialog(
    pending: PendingCallEscalation,
    isAlertSoundActive: Boolean,
    onCallNow: () -> Unit,
    onCancel: () -> Unit,
) {
    Dialog(
        onDismissRequest = onCancel,
        properties = DialogProperties(dismissOnBackPress = true, dismissOnClickOutside = false),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("auto_call_countdown_dialog"),
            shape = RoundedCornerShape(28.dp),
            color = PureWhite,
            border = BorderStroke(1.5.dp, CriticalCrimsonBorder),
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                StatusPill(
                    text = "STRIKE 3/3 — CRITICAL",
                    textColor = CriticalCrimson,
                    backgroundColor = CriticalCrimsonSoft,
                    icon = Icons.Rounded.Warning,
                )

                Spacer(modifier = Modifier.height(18.dp))

                // Smooth Canvas countdown ring
                val fraction by animateFloatAsState(
                    targetValue = if (pending.totalSeconds > 0) {
                        pending.remainingSeconds.toFloat() / pending.totalSeconds.toFloat()
                    } else 0f,
                    animationSpec = tween(durationMillis = 800),
                    label = "countdownArc",
                )
                Box(
                    modifier = Modifier.size(132.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawArc(
                            color = CriticalCrimsonSoft,
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round),
                        )
                        drawArc(
                            color = CriticalCrimson,
                            startAngle = -90f,
                            sweepAngle = 360f * fraction,
                            useCenter = false,
                            style = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Round),
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${pending.remainingSeconds}",
                            style = MaterialTheme.typography.displaySmall.copy(fontSize = 40.sp),
                            color = CriticalCrimson,
                        )
                        Text(
                            text = "seconds",
                            style = MaterialTheme.typography.labelSmall,
                            color = InkTertiary,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Auto-Calling Emergency Contact",
                    style = MaterialTheme.typography.titleLarge,
                    color = InkPrimary,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "${pending.contactName}${if (pending.contactPhone.isNotBlank()) " · ${pending.contactPhone}" else ""}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSecondary,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Triggered by ${pending.platform}: ${pending.reason}",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkTertiary,
                    textAlign = TextAlign.Center,
                )

                if (isAlertSoundActive) {
                    Spacer(modifier = Modifier.height(10.dp))
                    StatusPill(
                        text = "Alert Sound Playing",
                        textColor = CriticalCrimson,
                        backgroundColor = CriticalCrimsonSoft,
                        icon = Icons.Rounded.VolumeUp,
                    )
                }

                Spacer(modifier = Modifier.height(22.dp))

                Button(
                    onClick = onCallNow,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                        .testTag("countdown_call_now_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CriticalCrimson),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Call,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Call Now")
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedButton(
                    onClick = onCancel,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                        .testTag("countdown_cancel_button"),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, HairlineBorder),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = null,
                        tint = InkPrimary,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("I'm Safe — Cancel Call", color = InkPrimary)
                }
            }
        }
    }
}

fun formatTimestamp(millis: Long): String {
    if (millis <= 0L) return "Never"
    val formatter = SimpleDateFormat("MMM d, h:mm a", Locale.getDefault())
    return formatter.format(Date(millis))
}

@Composable
fun SectionHeader(
    title: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = InkPrimary,
        )
        if (actionLabel != null && onAction != null) {
            Surface(
                onClick = onAction,
                shape = CircleShape,
                color = SurfaceMuted,
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(horizontal = 14.dp),
                ) {
                    Text(
                        text = actionLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = GuardBlue,
                    )
                }
            }
        }
    }
}
