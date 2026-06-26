package com.example.skeleton.View

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.DeviceThermostat
import androidx.compose.material.icons.outlined.EvStation
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.foundation.clickable
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.skeleton.ViewModel.MyViewModel

@Composable
fun BatteryScreen(viewModel: MyViewModel) {
    val DarkBackground = Color(0xFF0A0A0A)
    val CardBackground = Color(0xFF161616)
    val NeonGreen = Color(0xFF00FF88)
    val TextGray = Color(0xFF888888)

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = DarkBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // 1. Top Battery Progress
            BatteryLoader(NeonGreen, TextGray, viewModel)

            // 2. Stats Grid
            StatsGrid(CardBackground, NeonGreen, TextGray, viewModel)

            // 3. Charging Status Card
            ChargingStatusCard(CardBackground, NeonGreen, TextGray, viewModel)

            // 4. Energy Usage Graph
            EnergyUsageSection(CardBackground, NeonGreen, TextGray, viewModel)
        }
    }
}

@Composable
fun BatteryLoader(neonGreen: Color, textGray: Color, viewModel: MyViewModel) {
    Box(
        modifier = Modifier.size(220.dp),
        contentAlignment = Alignment.Center
    ) {
        // Progress
        CircularProgressIndicator(
            progress = { viewModel.charge },
            modifier = Modifier.fillMaxSize(),
            color = neonGreen,
            strokeWidth = 12.dp,
            strokeCap = StrokeCap.Round,
        )

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "${(viewModel.charge * 100).toInt()}%",
                style = MaterialTheme.typography.displayLarge,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                fontFamily = FontFamily.Monospace
            )
            Text(
                text = "${viewModel.remainingRange} km remaining",
                style = MaterialTheme.typography.bodyLarge,
                color = textGray,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.Bolt,
                    contentDescription = null,
                    tint = neonGreen,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "CHARGING",
                    style = MaterialTheme.typography.labelLarge,
                    color = neonGreen,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }
        }
    }
}

@Composable
fun StatsGrid(cardBg: Color, neonGreen: Color, textGray: Color, viewModel: MyViewModel) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard(
                Modifier.weight(1f),
                "${viewModel.voltage}V",
                "VOLTAGE",
                Icons.Outlined.Bolt,
                cardBg,
                neonGreen,
                textGray
            )
            StatCard(
                Modifier.weight(1f),
                "${viewModel.batteryTemp}°C",
                "TEMPERATURE",
                Icons.Outlined.DeviceThermostat,
                cardBg,
                neonGreen,
                textGray
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard(
                Modifier.weight(1f),
                "${(viewModel.charge * 100).toInt()}%",
                "HEALTH",
                Icons.Outlined.FavoriteBorder,
                cardBg,
                neonGreen,
                textGray
            )
            StatCard(
                Modifier.weight(1f),
                "${viewModel.chargeCycles}",
                "CYCLES",
                Icons.Outlined.Sync,
                cardBg,
                neonGreen,
                textGray
            )
        }
    }
}

//Helper
@Composable
fun StatCard(
    modifier: Modifier,
    value: String,
    label: String,
    icon: ImageVector,
    cardBg: Color,
    neonGreen: Color,
    textGray: Color
) {
    Card(
        modifier = modifier.height(110.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = neonGreen,
                modifier = Modifier.size(24.dp)
            )
            Column {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = textGray,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }
        }
    }
}

@Composable
fun ChargingStatusCard(cardBg: Color, neonGreen: Color, textGray: Color, viewModel: MyViewModel) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, neonGreen.copy(alpha = 0.5f), RoundedCornerShape(20.dp)),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = "CHARGING STATUS: ${if (viewModel.chargingPower > 0) "YES" else "NO"}",
                    color = neonGreen,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Surface(
                    modifier = Modifier.size(40.dp),
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.1f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.EvStation,
                            contentDescription = null,
                            tint = neonGreen,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }

            Text(
                text = "Time Remaining: ${viewModel.timeRemaining}",
                color = Color.White,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(vertical = 12.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = "Charging Power",
                    color = textGray,
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "${viewModel.chargingPower} kW",
                    color = neonGreen,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun EnergyUsageSection(cardBg: Color, neonGreen: Color, textGray: Color, viewModel: MyViewModel) {
    val tabs = listOf("Daily", "Weekly")
    var selectedTab by remember { mutableStateOf(0) }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Energy Usage",
                color = Color.White,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Surface(
                modifier = Modifier.width(160.dp),
                color = Color.White.copy(alpha = 0.1f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(modifier = Modifier.padding(4.dp)) {
                    tabs.forEachIndexed { index, title ->
                        val isSelected = selectedTab == index
                        Card(
                            modifier = Modifier.weight(1f),
                            onClick = { selectedTab = index },
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) neonGreen else Color.Transparent
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = title,
                                modifier = Modifier.padding(6.dp).fillMaxSize(),
                                textAlign = TextAlign.Center,
                                color = if (isSelected) Color.Black else textGray,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp),
            colors = CardDefaults.cardColors(containerColor = cardBg.copy(alpha = 0.5f)),
            shape = RoundedCornerShape(24.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val path = Path()
                    val width = size.width
                    val height = size.height

                    path.moveTo(0f, height * 0.8f)
                    path.quadraticTo(width * 0.25f, height * 0.9f, width * 0.5f, height * 0.6f)
                    path.quadraticTo(width * 0.75f, height * 0.3f, width, height * 0.5f)

                    drawPath(
                        path = path,
                        color = neonGreen,
                        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                    )
                }

                // Time Labels
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    listOf("06:00", "10:00", "14:00", "18:00", "22:00").forEach { time ->
                        Text(
                            text = time,
                            color = textGray,
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }
        }
    }
}
