package com.example.ui.screens

import android.provider.ContactsContract
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Contacts
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ui.DataGuardUiState
import com.example.ui.components.CrispCard
import com.example.ui.components.StatusPill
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
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningAmberSoft

@Composable
fun SettingsScreen(
    state: DataGuardUiState,
    onSaveContact: (name: String, phone: String, relation: String) -> Unit,
    onUpdateSmsTemplate: (String) -> Unit,
    onUpdateCountdownSeconds: (Int) -> Unit,
    onToggleSafeTestMode: (Boolean) -> Unit,
    onToggleVibrate: (Boolean) -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onToggleBlockScreenshots: (Boolean) -> Unit,
    onToggleRedactLockScreen: (Boolean) -> Unit,
    onToggleSilentDiscreetMode: (Boolean) -> Unit,
    onToggleMaskPhone: (Boolean) -> Unit,
    onToggleIncludeDetailsSms: (Boolean) -> Unit,
    onToggleStrictAppWatch: (Boolean) -> Unit,
    onOpenUpdateSheet: () -> Unit,
    onRequestPermissions: () -> Unit,
    onOpenNotificationAccess: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var name by rememberSaveable(state.settings.contactName) { mutableStateOf(state.settings.contactName) }
    var phone by rememberSaveable(state.settings.contactPhone) { mutableStateOf(state.settings.contactPhone) }
    var relation by rememberSaveable(state.settings.contactRelation) { mutableStateOf(state.settings.contactRelation) }
    var smsTemplate by rememberSaveable(state.settings.customSmsMessage) {
        mutableStateOf(state.settings.customSmsMessage)
    }

    // Zero-permission Android system contact picker (no READ_CONTACTS needed!)
    val pickContactLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickContact(),
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        runCatching {
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val nameIdx = cursor.getColumnIndex(ContactsContract.Contacts.DISPLAY_NAME)
                    val idIdx = cursor.getColumnIndex(ContactsContract.Contacts._ID)
                    val hasPhoneIdx = cursor.getColumnIndex(ContactsContract.Contacts.HAS_PHONE_NUMBER)
                    if (nameIdx >= 0) name = cursor.getString(nameIdx).orEmpty()
                    val contactId = if (idIdx >= 0) cursor.getString(idIdx) else null
                    val hasPhone = if (hasPhoneIdx >= 0) cursor.getInt(hasPhoneIdx) > 0 else false
                    if (contactId != null && hasPhone) {
                        context.contentResolver.query(
                            ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                            arrayOf(ContactsContract.CommonDataKinds.Phone.NUMBER),
                            "${ContactsContract.CommonDataKinds.Phone.CONTACT_ID} = ?",
                            arrayOf(contactId),
                            null,
                        )?.use { phoneCursor ->
                            if (phoneCursor.moveToFirst()) {
                                phone = phoneCursor.getString(0).orEmpty()
                            }
                        }
                    }
                }
            }
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(PureWhite),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        item(key = "settings_title") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp),
            ) {
                Text(
                    text = "Emergency Protocol",
                    style = MaterialTheme.typography.headlineMedium,
                    color = InkPrimary,
                )
                Text(
                    text = "Configure who receives your 2 warning SMS messages and automatic 3rd-strike call.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSecondary,
                )
            }
        }

        // Upgrade ₹120 Banner Card (Privacy in Every Online App)
        item(key = "update_info_card") {
            val upgraded = state.settings.isUpgradeUnlocked
            CrispCard(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .testTag("settings_upgrade_card"),
                containerColor = if (upgraded) SafeEmeraldSoft.copy(alpha = 0.6f) else GuardBlueSoft.copy(alpha = 0.45f),
                borderColor = if (upgraded) SafeEmerald.copy(alpha = 0.35f) else GuardBlue.copy(alpha = 0.3f),
                onClick = onOpenUpdateSheet,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(
                            imageVector = if (upgraded) Icons.Rounded.CheckCircle else Icons.Rounded.Add,
                            contentDescription = "Upgrade icon",
                            tint = if (upgraded) SafeEmerald else GuardBlue,
                            modifier = Modifier.size(24.dp),
                        )
                        Column {
                            Text(
                                text = if (upgraded) "Upgrade Active" else "Upgrade · All-App Privacy",
                                style = MaterialTheme.typography.titleMedium,
                                color = InkPrimary,
                            )
                            Text(
                                text = if (upgraded) "Privacy protection enabled in every online app"
                                else "Get privacy in every online app for ₹120",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSecondary,
                            )
                        }
                    }
                    StatusPill(
                        text = if (upgraded) "Active" else "₹120",
                        textColor = if (upgraded) SafeEmerald else PureWhite,
                        backgroundColor = if (upgraded) SafeEmeraldSoft else GuardBlue,
                        icon = if (upgraded) Icons.Rounded.CheckCircle else Icons.Rounded.Add,
                    )
                }
            }
        }

        // Emergency Contact Card
        item(key = "contact_form") {
            CrispCard(modifier = Modifier.widthIn(max = 680.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Emergency Contact",
                        style = MaterialTheme.typography.titleMedium,
                        color = InkPrimary,
                    )
                    OutlinedButton(
                        onClick = { pickContactLauncher.launch(null) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("pick_contact_button"),
                        shape = CircleShape,
                        border = BorderStroke(1.dp, GuardBlue.copy(alpha = 0.4f)),
                        contentPadding = PaddingValues(horizontal = 14.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Contacts,
                            contentDescription = null,
                            tint = GuardBlue,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Pick Contact", color = GuardBlue, style = MaterialTheme.typography.labelMedium)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Full Name") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("contact_name_input"),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GuardBlue,
                        unfocusedBorderColor = HairlineBorder,
                        unfocusedContainerColor = SoftSurface,
                    ),
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Phone Number (with country code)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("contact_phone_input"),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GuardBlue,
                        unfocusedBorderColor = HairlineBorder,
                        unfocusedContainerColor = SoftSurface,
                    ),
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = relation,
                    onValueChange = { relation = it },
                    label = { Text("Relationship (e.g. Mom, Spouse, Friend)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GuardBlue,
                        unfocusedBorderColor = HairlineBorder,
                        unfocusedContainerColor = SoftSurface,
                    ),
                )

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = { onSaveContact(name, phone, relation) },
                    enabled = phone.isNotBlank(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("save_emergency_contact_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GuardBlue),
                ) {
                    Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Save Emergency Contact")
                }
            }
        }

        // Warning SMS Template Card
        item(key = "sms_template") {
            CrispCard(modifier = Modifier.widthIn(max = 680.dp)) {
                Text(
                    text = "Warning SMS Message",
                    style = MaterialTheme.typography.titleMedium,
                    color = InkPrimary,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Sent on Strike 1 & Strike 2. Use {platform} to auto-insert the affected app or website.",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary,
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = smsTemplate,
                    onValueChange = { smsTemplate = it },
                    minLines = 3,
                    maxLines = 4,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("sms_template_input"),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GuardBlue,
                        unfocusedBorderColor = HairlineBorder,
                        unfocusedContainerColor = SoftSurface,
                    ),
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = { onUpdateSmsTemplate(smsTemplate) },
                    enabled = smsTemplate.isNotBlank(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, HairlineBorder),
                ) {
                    Text("Save SMS Template", color = InkPrimary)
                }
            }
        }

        // Auto-Call Countdown & Behavior
        item(key = "behavior") {
            CrispCard(modifier = Modifier.widthIn(max = 680.dp)) {
                Text(
                    text = "Auto-Call Delay (3rd Detection)",
                    style = MaterialTheme.typography.titleMedium,
                    color = InkPrimary,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Grace window before placing the automatic call so you can cancel false alarms.",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary,
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOf(0 to "Instant", 5 to "5s", 10 to "10s", 15 to "15s").forEach { (secs, label) ->
                        val selected = state.settings.callCountdownSeconds == secs
                        FilterChip(
                            selected = selected,
                            onClick = { onUpdateCountdownSeconds(secs) },
                            label = { Text(label) },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = GuardBlueSoft,
                                selectedLabelColor = GuardBlue,
                                containerColor = SoftSurface,
                                labelColor = InkSecondary,
                            ),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                ToggleSettingRow(
                    title = "Safe Test Mode",
                    subtitle = "Simulate SMS & auto-call logs without sending real carrier alerts",
                    checked = state.settings.safeTestMode,
                    onCheckedChange = onToggleSafeTestMode,
                    testTag = "safe_test_mode_switch",
                )
                Spacer(modifier = Modifier.height(10.dp))
                ToggleSettingRow(
                    title = "Alert Vibration",
                    subtitle = "Strong haptic pulse on every intrusion warning",
                    checked = state.settings.vibrateOnAlert,
                    onCheckedChange = onToggleVibrate,
                    testTag = "vibrate_switch",
                )
                Spacer(modifier = Modifier.height(10.dp))
                ToggleSettingRow(
                    title = "Alert Sound",
                    subtitle = "Play an audible chime when a warning triggers",
                    checked = state.settings.soundOnAlert,
                    onCheckedChange = onToggleSound,
                    testTag = "sound_switch",
                )
            }
        }

        // Core Privacy Settings Card
        item(key = "privacy_settings_card") {
            CrispCard(modifier = Modifier.widthIn(max = 680.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PrivacyTip,
                        contentDescription = null,
                        tint = GuardBlue,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = "Privacy Settings",
                        style = MaterialTheme.typography.titleMedium,
                        color = InkPrimary,
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Extra protections to keep your alerts and personal info hidden from others.",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary,
                )
                Spacer(modifier = Modifier.height(12.dp))

                ToggleSettingRow(
                    title = "Hide Details on Lock Screen",
                    subtitle = "Mask platform names and messages until you unlock the phone",
                    checked = state.settings.redactLockScreenContent,
                    onCheckedChange = onToggleRedactLockScreen,
                    testTag = "redact_lockscreen_switch",
                )
                Spacer(modifier = Modifier.height(10.dp))
                ToggleSettingRow(
                    title = "Block Screenshots & Previews",
                    subtitle = "Prevent screen captures and hide DataShield in recent apps",
                    checked = state.settings.blockScreenshots,
                    onCheckedChange = onToggleBlockScreenshots,
                    testTag = "block_screenshots_switch",
                )
                Spacer(modifier = Modifier.height(10.dp))
                ToggleSettingRow(
                    title = "Silent Discreet Alerts",
                    subtitle = "Suppress notification sound and vibration while logging & sending SMS",
                    checked = state.settings.silentDiscreetMode,
                    onCheckedChange = onToggleSilentDiscreetMode,
                    testTag = "silent_discreet_switch",
                )
            }
        }

        // Advanced Privacy Controls (All Free & Ready)
        item(key = "advanced_privacy_card") {
            CrispCard(
                modifier = Modifier.widthIn(max = 680.dp),
                containerColor = PureWhite,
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
                        Icon(
                            imageVector = Icons.Rounded.Security,
                            contentDescription = null,
                            tint = SafeEmerald,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = "Advanced Privacy",
                            style = MaterialTheme.typography.titleMedium,
                            color = InkPrimary,
                        )
                    }
                    StatusPill(
                        text = "Active",
                        textColor = SafeEmerald,
                        backgroundColor = SafeEmeraldSoft,
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))

                ToggleSettingRow(
                    title = "Mask Phone Number in Logs",
                    subtitle = "Display emergency number as •••• 1234 in alert history and dashboard",
                    checked = state.settings.maskPhoneInLogs,
                    onCheckedChange = onToggleMaskPhone,
                    testTag = "mask_phone_switch",
                )
                Spacer(modifier = Modifier.height(10.dp))
                ToggleSettingRow(
                    title = "Include Breach Details in SMS",
                    subtitle = "Turn off to send shorter, private warning texts without incident specifics",
                    checked = state.settings.includeDetailsInSms,
                    onCheckedChange = onToggleIncludeDetailsSms,
                    testTag = "include_sms_details_switch",
                )
                Spacer(modifier = Modifier.height(10.dp))
                val upgraded = state.settings.isUpgradeUnlocked
                ToggleSettingRow(
                    title = if (upgraded) "Strict All-App Intrusion Watch" else "Strict All-App Watch (₹120 Upgrade)",
                    subtitle = if (upgraded) "Protecting every installed online app against unknown access"
                    else "Upgrade for ₹120 to enable privacy in every online app",
                    checked = upgraded && state.settings.strictUnknownAppWatch,
                    onCheckedChange = { enabled ->
                        if (upgraded) onToggleStrictAppWatch(enabled) else onOpenUpdateSheet()
                    },
                    testTag = "strict_app_watch_switch",
                )
            }
        }

        // Permission Health Checklist
        item(key = "permissions_checklist") {
            CrispCard(
                modifier = Modifier.widthIn(max = 680.dp),
                containerColor = SoftSurface,
            ) {
                Text(
                    text = "System Permissions",
                    style = MaterialTheme.typography.titleMedium,
                    color = InkPrimary,
                )
                Spacer(modifier = Modifier.height(10.dp))

                PermissionRow(
                    icon = Icons.Rounded.Sms,
                    title = "Send Warning SMS",
                    granted = state.permissions.smsGranted,
                )
                PermissionRow(
                    icon = Icons.Rounded.Call,
                    title = "Auto-Call Emergency Contact",
                    granted = state.permissions.callGranted,
                )
                PermissionRow(
                    icon = Icons.Rounded.Security,
                    title = "Breach Push Alerts",
                    granted = state.permissions.notificationsGranted,
                )
                PermissionRow(
                    icon = Icons.Rounded.NotificationsActive,
                    title = "Live Platform Alert Listener",
                    granted = state.permissions.listenerEnabled,
                )

                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Button(
                        onClick = onRequestPermissions,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GuardBlue),
                    ) {
                        Text("Grant App Access", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onOpenNotificationAccess,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, HairlineBorder),
                    ) {
                        Text("Alert Listener", color = InkPrimary, maxLines = 1)
                    }
                }
            }
        }

        item(key = "settings_bottom_space") {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun ToggleSettingRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleSmall, color = InkPrimary)
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = InkSecondary)
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag),
            colors = SwitchDefaults.colors(
                checkedThumbColor = PureWhite,
                checkedTrackColor = GuardBlue,
                uncheckedThumbColor = PureWhite,
                uncheckedTrackColor = HairlineBorder,
            ),
        )
    }
}

@Composable
private fun PermissionRow(
    icon: ImageVector,
    title: String,
    granted: Boolean,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (granted) SafeEmerald else InkTertiary,
            modifier = Modifier.size(20.dp),
        )
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            color = InkPrimary,
            modifier = Modifier.weight(1f),
        )
        StatusPill(
            text = if (granted) "Ready" else "Needed",
            textColor = if (granted) SafeEmerald else WarningAmber,
            backgroundColor = if (granted) SafeEmeraldSoft else WarningAmberSoft,
            icon = if (granted) Icons.Rounded.CheckCircle else Icons.Rounded.Warning,
        )
    }
}
