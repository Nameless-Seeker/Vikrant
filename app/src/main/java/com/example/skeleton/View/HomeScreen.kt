package com.example.skeleton.View

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import com.example.skeleton.Model.Data.ModesTypes
import com.example.skeleton.ViewModel.MyViewModel
import java.net.BindException

val NeonGreen = Color(0xFF00FF88)
val DarkBackground = Color(0xFF0A0A0A)
val CardBackground = Color(0xFF161616)
val TextGray = Color(0xFF888888)

@Composable
fun HomeScreen(viewModel: MyViewModel) {

    val listOfModes = listOf(
        ModesTypes("Eco", "LIMIT 20KM/H"),
        ModesTypes("Normal", "LIMIT 45KM/H"),
        ModesTypes("Sport", "MAX THRUST")
    )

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
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            BatteryStatusCard(viewModel)
            DriveModeSelector(listOfModes, viewModel)
            QuickControlsSection(viewModel)
            StatusInfoSection(viewModel)
        }
    }
}

@Composable
fun BatteryStatusCard(viewModel: MyViewModel) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(300.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Circular Battery Indicator
            Box(
                modifier = Modifier.size(180.dp),
                contentAlignment = Alignment.Center
            ) {
                // Progress
                CircularProgressIndicator(
                    progress = { viewModel.charge },
                    modifier = Modifier.fillMaxSize(),
                    color = NeonGreen,
                    strokeWidth = 12.dp,
                    strokeCap = StrokeCap.Round,
                )

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${(viewModel.charge * 100).toInt()}%",
                        fontSize = 56.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = NeonGreen,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = "ESTIMATED",
                        fontSize = 12.sp,
                        color = TextGray,
                        letterSpacing = 4.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "${viewModel.remainingRange}",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(TextGray)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Not Charging",
                    fontSize = 14.sp,
                    color = TextGray,
                    fontFamily = FontFamily.Monospace
                )
            }
        }
    }
}

@Composable
fun DriveModeSelector(listOfModes: List<ModesTypes>, viewModel: MyViewModel) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(8.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOfModes.forEachIndexed { index, types ->
                ModeItem(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { viewModel.updateModeSelector(index) },
                    label = types.name,
                    limit = types.text,
                    isSelected = index == viewModel.modeSelector
                )
            }
        }
    }
}

//Helper
@Composable
fun ModeItem(modifier: Modifier, label: String, limit: String, isSelected: Boolean) {
    Surface(
        modifier = modifier.height(70.dp),
        color = if (isSelected) NeonGreen else Color.Transparent,
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = limit,
                fontSize = 8.sp,
                color = if (isSelected) Color.Black.copy(alpha = 0.6f) else TextGray,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = label,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = if (isSelected) Color.Black else Color.White
            )
        }
    }
}

@Composable
fun QuickControlsSection(viewModel: MyViewModel) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "QUICK CONTROLS",
            fontSize = 14.sp,
            color = TextGray,
            letterSpacing = 1.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ControlCard(
                Modifier.weight(1f), "Flash", Icons.Default.FlashlightOn, viewModel.flash,
                { viewModel.updateFlash() })
            ControlCard(
                Modifier.weight(1f), "Horn", Icons.Outlined.Notifications, viewModel.horn,
                { viewModel.updateHorn() })
        }
    }
}

//Helper
@Composable
fun ControlCard(
    modifier: Modifier,
    label: String,
    icon: ImageVector,
    checkOn: Boolean,
    updateCheckOn: () -> Unit
) {
    Card(
        modifier = modifier
            .height(140.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (checkOn) NeonGreen else CardBackground
        ),
        shape = RoundedCornerShape(16.dp),
        onClick = { updateCheckOn() }
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (checkOn) Color.Black else NeonGreen,
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = label,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = if (checkOn) Color.Black else Color.White
            )
        }
    }
}

//Helper
@Composable
fun StatusInfoSection(viewModel: MyViewModel) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth()) {
                StatusItem(Modifier.weight(1f), "GPS", viewModel.gpsStatus)
                StatusItem(Modifier.weight(1f), "Motor", viewModel.motorStatus)
            }
            Row(modifier = Modifier.fillMaxWidth()) {
                StatusItem(Modifier.weight(1f), "Network", viewModel.networkStatus)
                StatusItem(Modifier.weight(1f), "Battery Temp", "${viewModel.batteryTemp}°C")
            }
        }
    }
}

@Composable
fun StatusItem(modifier: Modifier, label: String, value: String) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(
                text = label,
                fontSize = 10.sp,
                color = TextGray,
                fontFamily = FontFamily.Monospace
            )
            Text(text = value, fontSize = 16.sp, color = Color.White, fontWeight = FontWeight.Bold)
        }
        Box(
            modifier = Modifier
                .padding(end = 8.dp)
                .size(6.dp)
                .clip(CircleShape)
                .background(NeonGreen)
        )
    }
}
