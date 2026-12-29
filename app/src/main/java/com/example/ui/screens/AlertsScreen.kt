package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.EscalationAction
import com.example.data.IncidentEntity
import com.example.ui.DataGuardUiState
import com.example.ui.components.CrispCard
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
import com.example.ui.theme.SafeEmeraldSoft
import com.example.ui.theme.SoftSurface
import com.example.ui.theme.SurfaceMuted
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningAmberSoft

private enum class AlertFilter(val label: String) {
    ALL("All"),
    ACTIVE("Active"),
    SMS("SMS Sent"),
    CALL("Auto-Call"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlertsScreen(
    state: DataGuardUiState,
    onResolveIncident: (Long) -> Unit,
    onDeleteIncident: (Long) -> Unit,
    onClearAll: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedFilter by rememberSaveable { mutableStateOf(AlertFilter.ALL) }
    var inspectedIncident by remember { mutableStateOf<IncidentEntity?>(null) }

    val filteredIncidents by remember(state.incidents, selectedFilter) {
        derivedStateOf {
            when (selectedFilter) {
                AlertFilter.ALL -> state.incidents
                AlertFilter.ACTIVE -> state.incidents.filter { !it.resolved }
                AlertFilter.SMS -> state.incidents.filter {
                    it.actionTaken == EscalationAction.SMS_1.name ||
                        it.actionTaken == EscalationAction.SMS_2.name
                }
                AlertFilter.CALL -> state.incidents.filter {
                    it.actionTaken == EscalationAction.AUTO_CALL.name ||
                        it.actionTaken == EscalationAction.DIALER_OPENED.name
                }
            }
        }
    }

    val emptyPreview = if (LocalInspectionMode.current) painterResource(R.drawable.img_empty_alerts) else null

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(PureWhite),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        item(key = "alerts_header") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "Alert Timeline",
                        style = MaterialTheme.typography.headlineMedium,
                        color = InkPrimary,
                    )
                    Text(
                        text = "${state.activeIncidentCount} active · ${state.incidents.size} total recorded",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary,
                    )
                }
                if (state.incidents.isNotEmpty()) {
                    Surface(
                        onClick = onClearAll,
                        shape = CircleShape,
                        color = SurfaceMuted,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("clear_alerts_button"),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 14.dp),
                        ) {
                            Text(
                                text = "Clear",
                                style = MaterialTheme.typography.labelMedium,
                                color = InkSecondary,
                            )
                        }
                    }
                }
            }
        }

        item(key = "filter_chips") {
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(AlertFilter.entries, key = { it.name }) { filter ->
                    val selected = filter == selectedFilter
                    FilterChip(
                        selected = selected,
                        onClick = { selectedFilter = filter },
                        label = { Text(filter.label) },
                        modifier = Modifier.heightIn(min = 48.dp),
                        shape = CircleShape,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GuardBlueSoft,
                            selectedLabelColor = GuardBlue,
                            containerColor = SoftSurface,
                            labelColor = InkSecondary,
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = HairlineBorder,
                            selectedBorderColor = GuardBlue.copy(alpha = 0.4f),
                        ),
                    )
                }
            }
        }

        if (filteredIncidents.isEmpty()) {
            item(key = "empty_state") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 420.dp)
                        .padding(vertical = 36.dp, horizontal = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    AsyncImage(
                        model = R.drawable.img_empty_alerts,
                        contentDescription = "All clear shield illustration",
                        placeholder = emptyPreview,
                        error = emptyPreview,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth(0.75f)
                            .aspectRatio(4f / 3f),
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = if (state.incidents.isEmpty()) "All Clear" else "No Matching Alerts",
                        style = MaterialTheme.typography.headlineSmall,
                        color = InkPrimary,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (state.incidents.isEmpty()) {
                            "No unauthorized access or breach alerts have been recorded. Your monitored platforms are calm."
                        } else {
                            "Try another filter to view your recorded intrusion alerts."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkSecondary,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        } else {
            items(items = filteredIncidents, key = { it.id }) { incident ->
                val isCall = incident.actionTaken == EscalationAction.AUTO_CALL.name ||
                    incident.actionTaken == EscalationAction.DIALER_OPENED.name
                val accent = when {
                    incident.resolved -> SafeEmerald
                    isCall -> CriticalCrimson
                    else -> WarningAmber
                }
                val softBg = when {
                    incident.resolved -> SafeEmeraldSoft
                    isCall -> CriticalCrimsonSoft
                    else -> WarningAmberSoft
                }
                val icon = when {
                    incident.resolved -> Icons.Rounded.CheckCircle
                    isCall -> Icons.Rounded.Call
                    incident.actionTaken.startsWith("SMS") -> Icons.Rounded.Sms
                    else -> Icons.Rounded.Warning
                }
                val actionLabel = runCatching {
                    EscalationAction.valueOf(incident.actionTaken).label
                }.getOrDefault(incident.actionTaken)

                CrispCard(
                    modifier = Modifier.widthIn(max = 680.dp),
                    containerColor = PureWhite,
                    borderColor = if (!incident.resolved && isCall) CriticalCrimsonBorder else HairlineBorder,
                    onClick = { inspectedIncident = incident },
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(softBg),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = actionLabel,
                                tint = accent,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = incident.platform,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = InkPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                StatusPill(
                                    text = if (incident.resolved) "Safe" else "Strike ${incident.strikeNumber}/3",
                                    textColor = accent,
                                    backgroundColor = softBg,
                                )
                            }
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = incident.title,
                                style = MaterialTheme.typography.bodyMedium,
                                color = InkPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "$actionLabel · ${incident.deliveryStatus}",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = formatTimestamp(incident.timestampMillis),
                                style = MaterialTheme.typography.labelSmall,
                                color = InkTertiary,
                            )
                        }
                    }
                }
            }
        }

        item(key = "alerts_bottom_space") {
            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    inspectedIncident?.let { item ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { inspectedIncident = null },
            sheetState = sheetState,
            containerColor = PureWhite,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(Icons.Rounded.Info, contentDescription = null, tint = GuardBlue)
                    Text(
                        text = item.platform,
                        style = MaterialTheme.typography.headlineSmall,
                        color = InkPrimary,
                    )
                }
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = InkPrimary,
                )
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SoftSurface,
                    border = BorderStroke(1.dp, HairlineBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(item.detail, style = MaterialTheme.typography.bodyMedium, color = InkSecondary)
                        Text(
                            "Dispatch: ${item.deliveryStatus}",
                            style = MaterialTheme.typography.labelMedium,
                            color = GuardBlue,
                        )
                        Text(
                            "Recorded: ${formatTimestamp(item.timestampMillis)} · Strike ${item.strikeNumber}/3",
                            style = MaterialTheme.typography.labelSmall,
                            color = InkTertiary,
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (!item.resolved) {
                        Button(
                            onClick = {
                                onResolveIncident(item.id)
                                inspectedIncident = null
                            },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SafeEmerald),
                        ) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Mark Safe")
                        }
                    }
                    OutlinedButton(
                        onClick = {
                            onDeleteIncident(item.id)
                            inspectedIncident = null
                        },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, HairlineBorder),
                    ) {
                        Icon(
                            Icons.Rounded.DeleteOutline,
                            contentDescription = null,
                            tint = CriticalCrimson,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Delete", color = CriticalCrimson)
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}
