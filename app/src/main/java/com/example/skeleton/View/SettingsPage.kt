package com.example.skeleton.View

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.outlined.ArrowForwardIos
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.skeleton.ViewModel.MyViewModel
import androidx.core.net.toUri

@Composable
fun SettingsPage(viewModel: MyViewModel) {
    val DarkBackground = Color(0xFF0A0A0A)
    val CardBackground = Color(0xFF161616)
    val NeonGreen = Color(0xFF00FF88)
    val TextGray = Color(0xFF888888)
    val context = LocalContext.current

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = DarkBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // 1. Profile Card
            ProfileCard(CardBackground, NeonGreen, TextGray)

            // 2. Security & Access
            SettingsSection("SECURITY & ACCESS", TextGray) {
                SettingsItem(Icons.Outlined.Key, "Digital Key", CardBackground, NeonGreen)
                SettingsDivider()
                SettingsItem(
                    Icons.Outlined.Group,
                    "Manage Shared Access",
                    CardBackground,
                    NeonGreen
                )
                SettingsDivider()
                SettingsItem(
                    Icons.Outlined.Timer,
                    "Temporary Access Keys",
                    CardBackground,
                    NeonGreen
                )
            }

            // 3. Vehicle Performance
            SettingsSection("VEHICLE PERFORMANCE", TextGray) {
                // Ride Mode Selector
                ExpandableRideModeSelector(viewModel, CardBackground, NeonGreen)
                SettingsDivider()

                // Regen Braking Selector
                ExpandableRegenBrakingSelector(viewModel, CardBackground, NeonGreen)
                SettingsDivider()

                // Speed Limiter
                ExpandableSpeedLimiter(viewModel, CardBackground, NeonGreen)
                SettingsDivider()

                SettingsItem(Icons.Outlined.Lock, "Auto Lock Settings", CardBackground, NeonGreen)
            }

            // 4. Notifications
            SettingsSection("NOTIFICATIONS", TextGray) {
                SettingsItem(
                    Icons.Outlined.BatteryAlert,
                    "Battery Alerts",
                    CardBackground,
                    NeonGreen,
                    hasSwitch = true,
                    switchState = viewModel.batteryAlertsEnabled,
                    switchStateChange = { viewModel.updateBatteryAlerts() })
                SettingsDivider()
                SettingsItem(
                    Icons.Outlined.Power,
                    "Charging Notifications",
                    CardBackground,
                    NeonGreen,
                    hasSwitch = true,
                    switchState = viewModel.chargingNotificationsEnabled,
                    switchStateChange = { viewModel.updateChargingNotifications() }
                )
                SettingsDivider()
                SettingsItem(
                    Icons.Outlined.Security,
                    "Theft Alerts",
                    CardBackground,
                    NeonGreen,
                    hasSwitch = true,
                    switchState = viewModel.theftAlertsEnabled,
                    switchStateChange = { viewModel.updateTheftAlerts() }
                )
                SettingsDivider()
                SettingsItem(
                    Icons.Outlined.Build,
                    "Maintenance Reminders",
                    CardBackground,
                    NeonGreen,
                    hasSwitch = true,
                    switchState = viewModel.maintenanceRemindersEnabled,
                    switchStateChange = { viewModel.updateMaintenanceReminders() }
                )
            }

            // 5. Privacy & Safety
            SettingsSection("PRIVACY & SAFETY", TextGray) {
                SettingsItem(Icons.Outlined.Pin, "Change PIN", CardBackground, NeonGreen)
                SettingsDivider()
                SettingsItem(
                    Icons.Outlined.Fingerprint,
                    "Biometric Authentication",
                    CardBackground,
                    NeonGreen,
                    hasSwitch = true,
                    switchState = viewModel.biometricAuthEnabled,
                    switchStateChange = { viewModel.updateBiometricAuth() }
                )
                SettingsDivider()

                // Smart Charging
                ExpandableSmartCharging(viewModel, CardBackground, NeonGreen)
            }

            // 6. System
            SettingsSection("SYSTEM", TextGray) {
                FirmwareVersionItem(CardBackground, NeonGreen, TextGray)
                SettingsDivider()
                SettingsItem(
                    Icons.Outlined.Refresh,
                    "Check for Updates",
                    CardBackground,
                    NeonGreen,
                    valueIcon = Icons.Default.Refresh
                )
                SettingsDivider()
                SettingsItem(
                    Icons.Outlined.Analytics,
                    "Vehicle Diagnostics",
                    CardBackground,
                    NeonGreen
                )
                SettingsDivider()
                SettingsItem(Icons.Outlined.ErrorOutline, "Error Logs", CardBackground, NeonGreen)
            }

            // 7. Support
            SettingsSection("SUPPORT", TextGray) {
                ExpandableInfoItem(
                    Icons.Outlined.HelpOutline,
                    "Help Center",
                    "Access our comprehensive knowledge base for vehicle troubleshooting, battery maintenance tips, and app feature guides."
                )
                SettingsDivider()

                ExpandableContactSupport(context)

                SettingsDivider()
                ExpandableInfoItem(
                    Icons.Outlined.ReportProblem,
                    "Report Issue",
                    "Report technical bugs or vehicle issues directly to our engineering team. System logs will be attached to help us diagnose.",
                    iconColor = Color(0xFFEF9A9A)
                )
                SettingsDivider()
                ExpandableInfoItem(
                    Icons.Outlined.Policy,
                    "Privacy Policy",
                    "Your data security is our priority. Read our policy to understand how we protect your location and vehicle usage data."
                )
            }

            // 8. Logout Button
            LogoutButton()

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun ProfileCard(cardBg: Color, neonGreen: Color, textGray: Color) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        shape = RoundedCornerShape(24.dp)
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .border(2.dp, neonGreen, CircleShape)
                    .padding(4.dp)
                    .clip(CircleShape)
                    .background(Color.Black)
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column {
                Text(
                    text = "Srijan",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = neonGreen.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = "OWNER",
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            color = neonGreen,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        color = Color.White.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = "BIKE : EV-X1",
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            color = textGray,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "ID: EV2836-001",
                    style = MaterialTheme.typography.labelMedium,
                    color = textGray
                )
            }
        }
    }
}

@Composable
fun SettingsSection(title: String, titleColor: Color, content: @Composable ColumnScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = titleColor,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            shape = RoundedCornerShape(16.dp),
            border = null
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color(0xFF161616),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(modifier = Modifier.padding(vertical = 8.dp)) {
                    content()
                }
            }
        }
    }
}

@Composable
fun SettingsItem(
    icon: ImageVector,
    title: String,
    cardBg: Color,
    neonGreen: Color,
    value: String? = null,
    subTitle: String? = null,
    hasSwitch: Boolean = false,
    switchState: Boolean = false,
    switchStateChange: () -> Unit = {},
    valueIcon: ImageVector? = null,
    iconColor: Color? = null,
    onClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = onClick != null) { onClick?.invoke() }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconColor ?: neonGreen,
            modifier = Modifier.size(24.dp)
        )

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White,
                fontWeight = FontWeight.Medium
            )
            if (subTitle != null) {
                Text(
                    text = subTitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.Gray
                )
            }
        }

        if (value != null) {
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge,
                color = if (value.contains("SPORT") || (value.any { it.isDigit() } && !value.contains(
                        "LVL"
                    ))) neonGreen else Color.Gray,
                fontWeight = FontWeight.Bold
            )
        }

        if (valueIcon != null) {
            Icon(
                imageVector = valueIcon,
                contentDescription = null,
                tint = Color.Gray,
                modifier = Modifier.size(16.dp)
            )
        }

        if (hasSwitch) {
            Switch(
                checked = switchState,
                onCheckedChange = { switchStateChange() },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = neonGreen,
                    uncheckedThumbColor = Color.White,
                    uncheckedTrackColor = Color.DarkGray
                )
            )
        } else if (value == null && valueIcon == null) {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.ArrowForwardIos,
                contentDescription = null,
                tint = Color.DarkGray,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

// Reusable Helper Composables for Vehicle Performance

@Composable
fun ExpandableRideModeSelector(viewModel: MyViewModel, cardBg: Color, neonGreen: Color) {
    var isExpanded by remember { mutableStateOf(false) }
    val modes = listOf("ECO", "NORMAL", "SPORT")

    Column {
        SettingsItem(
            icon = Icons.Outlined.FlashOn,
            title = "Default Ride Mode",
            cardBg = cardBg,
            neonGreen = neonGreen,
            value = viewModel.defaultRideMode,
            subTitle = "Currently set to ${viewModel.defaultRideMode}",
            onClick = { isExpanded = !isExpanded }
        )
        AnimatedVisibility(visible = isExpanded) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                modes.forEach { mode ->
                    val isSelected = viewModel.defaultRideMode == mode
                    PerformanceSelectionChip(
                        label = mode,
                        isSelected = isSelected,
                        neonGreen = neonGreen,
                        onClick = {
                            viewModel.updateRideMode(mode)
                            isExpanded = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun ExpandableRegenBrakingSelector(viewModel: MyViewModel, cardBg: Color, neonGreen: Color) {
    var isExpanded by remember { mutableStateOf(false) }

    Column {
        SettingsItem(
            icon = Icons.Outlined.SettingsInputComponent,
            title = "Regenerative Braking",
            cardBg = cardBg,
            neonGreen = neonGreen,
            value = "LEVEL ${viewModel.regenBrakingLevel}",
            onClick = { isExpanded = !isExpanded }
        )
        AnimatedVisibility(visible = isExpanded) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(1, 2, 3).forEach { level ->
                    val isSelected = viewModel.regenBrakingLevel == level
                    PerformanceSelectionChip(
                        label = "LVL $level",
                        isSelected = isSelected,
                        neonGreen = neonGreen,
                        onClick = {
                            viewModel.updateRegenBrakingLevel(level)
                            isExpanded = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun ExpandableSpeedLimiter(viewModel: MyViewModel, cardBg: Color, neonGreen: Color) {
    var isExpanded by remember { mutableStateOf(false) }
    var tempLimit by remember { mutableIntStateOf(viewModel.speedLimit) }

    // Sync temp state when expanded
    LaunchedEffect(isExpanded) {
        if (isExpanded) tempLimit = viewModel.speedLimit
    }

    Column {
        SettingsItem(
            icon = Icons.Outlined.Speed,
            title = "Speed Limiter",
            cardBg = cardBg,
            neonGreen = neonGreen,
            value = "${viewModel.speedLimit} KM/H",
            onClick = { isExpanded = !isExpanded }
        )
        AnimatedVisibility(visible = isExpanded) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { if (tempLimit > 20) tempLimit -= 10 }) {
                    Icon(Icons.Default.Remove, "Decrease", tint = Color.White)
                }

                Text(
                    text = "$tempLimit KM/H",
                    color = neonGreen,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { if (tempLimit < 120) tempLimit += 10 }) {
                        Icon(Icons.Default.Add, "Increase", tint = Color.White)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(
                        onClick = {
                            viewModel.updateSpeedLimit(tempLimit)
                            isExpanded = false
                        },
                        colors = IconButtonDefaults.iconButtonColors(containerColor = neonGreen)
                    ) {
                        Icon(Icons.Default.Check, "Confirm", tint = Color.Black)
                    }
                }
            }
        }
    }
}

@Composable
fun ExpandableSmartCharging(viewModel: MyViewModel, cardBg: Color, neonGreen: Color) {
    var isExpanded by remember { mutableStateOf(false) }
    val limits = listOf(80, 90, 100)

    Column {
        SettingsItem(
            icon = Icons.Outlined.Devices,
            title = "Smart Charging",
            cardBg = cardBg,
            neonGreen = neonGreen,
            value = "${viewModel.chargeLimit}%",
            onClick = { isExpanded = !isExpanded }
        )
        AnimatedVisibility(visible = isExpanded) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Charge Limit Selector
                Text(
                    text = "CHARGE LIMIT",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.Gray,
                    fontWeight = FontWeight.Bold
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(onClick = { viewModel.decChargeLimit() }) {
                        Icon(Icons.Default.Remove, "Increase", tint = Color.White)
                    }

                    Text(
                        "${viewModel.chargeLimit}%",
                        color = neonGreen,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    IconButton(onClick = { viewModel.incChargeLimit() }) {
                        Icon(Icons.Default.Add, "Decrease", tint = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
fun ExpandableContactSupport(context: Context) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    val NeonGreen = Color(0xFF00FF88)

    Column {
        SettingsItem(
            icon = Icons.Outlined.ChatBubbleOutline,
            title = "Contact Support",
            cardBg = Color(0xFF161616),
            neonGreen = NeonGreen,
            onClick = { expanded = !expanded }
        )

        AnimatedVisibility(visible = expanded) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Customer Helpline",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White
                )

                Button(
                    onClick = {
                        val intent = Intent(Intent.ACTION_DIAL, "tel:7003240852".toUri())
                        context.startActivity(intent)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonGreen.copy(alpha = 0.1f)),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(4.dp),
                    modifier = Modifier.height(36.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.Call,
                            contentDescription = null,
                            tint = NeonGreen,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "7003240852",
                            color = NeonGreen,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ExpandableInfoItem(
    icon: ImageVector,
    title: String,
    content: String,
    iconColor: Color? = null
) {
    var isExpanded by rememberSaveable { mutableStateOf(false) }
    val NeonGreen = Color(0xFF00FF88)

    Column {
        SettingsItem(
            icon = icon,
            title = title,
            cardBg = Color(0xFF161616),
            neonGreen = NeonGreen,
            iconColor = iconColor,
            onClick = { isExpanded = !isExpanded }
        )

        AnimatedVisibility(visible = isExpanded) {
            Text(
                text = content,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Gray
            )
        }
    }
}

@Composable
fun PerformanceSelectionChip(
    label: String,
    isSelected: Boolean,
    neonGreen: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .height(48.dp)
            .width(100.dp)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) neonGreen else Color.DarkGray.copy(alpha = 0.2f)
        ),
        shape = RoundedCornerShape(8.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                color = if (isSelected) Color.Black else Color.White,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun FirmwareVersionItem(cardBg: Color, neonGreen: Color, textGray: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "FIRMWARE VERSION",
                style = MaterialTheme.typography.labelSmall,
                color = textGray,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "v2.3.1",
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }

        Surface(
            color = neonGreen.copy(alpha = 0.2f),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                text = "● UP TO DATE",
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                color = neonGreen,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun SettingsDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 16.dp),
        thickness = 0.5.dp,
        color = Color.White.copy(alpha = 0.05f)
    )
}

@Composable
fun LogoutButton() {
    Button(
        onClick = { },
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color(0xFF2C1616)
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.Logout,
                contentDescription = null,
                tint = Color(0xFFEF5350)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "LOGOUT",
                color = Color(0xFFEF5350),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
