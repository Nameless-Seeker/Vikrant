package com.example.skeleton.View

import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibility
import com.example.skeleton.Model.Data.Trip
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForwardIos
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation3.runtime.NavKey
import com.example.skeleton.Model.Navigation.recentTripsList
import com.example.skeleton.ViewModel.MyViewModel

/**
 * This is the main container composable that orchestrates the layout of the entire Trips screen including the header, stats, graph, and recent trips.
 */
@Composable
fun TripsScreen(viewModel: MyViewModel, rootBackStack: MutableList<NavKey>) {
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
            // 1. Total Distance Header
            TripsHeader(NeonGreen, TextGray, viewModel)

            // 2. Timeframe Selector
            TripsTimeframeSelector(NeonGreen, TextGray, viewModel)

            // 3. Stats Grid
            TripsStatsGrid(CardBackground, NeonGreen, TextGray, viewModel)

            // 4. Distance Graph
            DistanceGraph(CardBackground, NeonGreen, TextGray)

            // 5. Recent Trips
            RecentTripsSection(CardBackground, NeonGreen, TextGray, viewModel, rootBackStack)
        }
    }
}

/**
 * This function displays a prominent card containing the total distance covered and key summary statistics like trip count and total ride time.
 */
@Composable
fun TripsHeader(neonGreen: Color, textGray: Color, viewModel: MyViewModel) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF111111)),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(modifier = Modifier.padding(24.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Text(
                        text = "TOTAL DISTANCE",
                        style = MaterialTheme.typography.labelSmall,
                        color = textGray,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = viewModel.totalDistance,
                            style = MaterialTheme.typography.displayLarge,
                            color = neonGreen,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "km",
                            style = MaterialTheme.typography.headlineSmall,
                            color = textGray,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                    }
                }
                Icon(
                    imageVector = Icons.Default.Route,
                    contentDescription = null,
                    tint = textGray.copy(alpha = 0.3f),
                    modifier = Modifier.size(64.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                TripsHeaderStat("TRIPS", "${viewModel.tripsCount}", textGray)
                TripsHeaderStat("RIDE TIME", "${viewModel.totalRideTime} hrs", textGray)
                TripsHeaderStat("AVG SPEED", "${viewModel.avgTripsSpeed} km/h", textGray)
            }
        }
    }
}

/**
 * This helper composable displays a single labeled statistic with a specific styling for the Trips header section.
 */
@Composable
fun TripsHeaderStat(label: String, value: String, textGray: Color) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = textGray,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = Color.White,
            fontWeight = FontWeight.Bold
        )
    }
}

/**
 * This component provides a selection bar for users to toggle between daily, weekly, and monthly trip data views.
 */
@Composable
fun TripsTimeframeSelector(neonGreen: Color, textGray: Color, viewModel: MyViewModel) {
    val options = listOf("Daily", "Weekly", "Monthly")

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color.White.copy(alpha = 0.05f),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            options.forEachIndexed { index, label ->
                val isSelected = viewModel.selectedTripsTimeframe == index
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    onClick = { viewModel.updateTripsTimeframe(index) },
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) neonGreen else Color.Transparent
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            color = if (isSelected) Color.Black else textGray,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

/**
 * This function arranges specific timeframe-based metrics like distance, duration, battery use, and efficiency into a grid layout.
 */
@Composable
fun TripsStatsGrid(cardBg: Color, neonGreen: Color, textGray: Color, viewModel: MyViewModel) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            TripsStatCard(
                Modifier.weight(1f),
                "${viewModel.timeframeDistance} km",
                "DISTANCE",
                Icons.Outlined.LocationOn,
                cardBg, neonGreen, textGray
            )
            TripsStatCard(
                Modifier.weight(1f),
                "${viewModel.timeframeDuration} min",
                "DURATION",
                Icons.Outlined.Schedule,
                cardBg, neonGreen, textGray
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            TripsStatCard(
                Modifier.weight(1f),
                "${viewModel.timeframeBatteryUse} %",
                "BATTERY USE",
                Icons.Outlined.BatteryStd,
                cardBg, neonGreen, textGray
            )
            TripsStatCard(
                Modifier.weight(1f),
                "${viewModel.timeframeEfficiency} Wh/km",
                "EFFICIENCY",
                Icons.Outlined.FlashOn,
                cardBg, neonGreen, textGray
            )
        }
    }
}

/**
 * This individual card component displays a specific metric with its corresponding icon, value, and descriptive label.
 */
@Composable
fun TripsStatCard(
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

/**
 * This composable uses a custom Canvas to render a visual representation of distance traveled over a seven-day period.
 */
@Composable
fun DistanceGraph(cardBg: Color, neonGreen: Color, textGray: Color) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(
            text = "Distance Travelled",
            color = Color.White,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp),
            colors = CardDefaults.cardColors(containerColor = cardBg.copy(alpha = 0.5f)),
            shape = RoundedCornerShape(24.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
            ) {
                // Simplified Grid Lines
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val width = size.width
                    val height = size.height

                    // Horizontal lines
                    for (i in 0..4) {
                        val y = height * (i / 4f)
                        drawLine(
                            color = textGray.copy(alpha = 0.1f),
                            start = androidx.compose.ui.geometry.Offset(0f, y),
                            end = androidx.compose.ui.geometry.Offset(width, y),
                            strokeWidth = 1.dp.toPx()
                        )
                    }
                }

                Canvas(modifier = Modifier.fillMaxSize()) {
                    val path = Path()
                    val width = size.width
                    val height = size.height

                    // Example wave path
                    path.moveTo(0f, height * 0.7f)
                    path.cubicTo(
                        width * 0.2f, height * 0.8f,
                        width * 0.3f, height * 0.4f,
                        width * 0.4f, height * 0.5f
                    )
                    path.cubicTo(
                        width * 0.6f, height * 0.7f,
                        width * 0.8f, height * 0.8f,
                        width, height * 0.4f
                    )

                    drawPath(
                        path = path,
                        color = neonGreen,
                        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                    )

                    // Fill under path
                    val fillPath = Path().apply {
                        addPath(path)
                        lineTo(width, height)
                        lineTo(0f, height)
                        close()
                    }
                    drawPath(
                        path = fillPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(neonGreen.copy(alpha = 0.3f), Color.Transparent)
                        )
                    )

                    // Dots at key points
                    drawCircle(
                        neonGreen,
                        radius = 4.dp.toPx(),
                        center = androidx.compose.ui.geometry.Offset(width * 0.38f, height * 0.5f)
                    )
                    drawCircle(
                        neonGreen,
                        radius = 4.dp.toPx(),
                        center = androidx.compose.ui.geometry.Offset(width, height * 0.4f)
                    )
                }

                // Day Labels
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    listOf("MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN").forEach { day ->
                        Text(
                            text = day,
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

/**
 * This section displays a list of the three most recent trips and provides a navigation link to view the complete trip history.
 */
@Composable
fun RecentTripsSection(
    cardBg: Color,
    neonGreen: Color,
    textGray: Color,
    viewModel: MyViewModel,
    rootBackStack: MutableList<NavKey>
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Recent Trips",
                color = Color.White,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "VIEW ALL",
                color = neonGreen,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { rootBackStack.add(recentTripsList) }
            )
        }

        viewModel.recentTrips.forEachIndexed { index, trip ->
            if (index < 3)
                TripItem(trip, cardBg, neonGreen, textGray)
        }
    }
}

/**
 * This component manages the state and layout of a single trip entry, supporting both collapsed and expanded visibility modes.
 */
@Composable
fun TripItem(trip: Trip, cardBg: Color, neonGreen: Color, textGray: Color) {
    var boolean by rememberSaveable { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        shape = RoundedCornerShape(20.dp),
        onClick = { boolean = !boolean }
    ) {

        if (!boolean) ContractableTrips(trip, cardBg, neonGreen, textGray)

        AnimatedVisibility(visible = boolean) {
            ExpandableTrips(trip, cardBg, neonGreen, textGray)

        }
    }
}

/**
 * This helper function displays a small icon and text pair used to show secondary information within a trip item.
 */
@Composable
fun TripSubStat(icon: ImageVector, text: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(14.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.Medium
        )
    }
}

/**
 * This function defines the layout for the collapsed state of a trip item, showing essential details like title and distance.
 */
@Composable
fun ContractableTrips(trip: Trip, cardBg: Color, neonGreen: Color, textGray: Color) {
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    Row(
        modifier = Modifier.padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Icon
        Surface(
            modifier = Modifier.size(48.dp),
            shape = RoundedCornerShape(12.dp),
            color = Color.White.copy(alpha = 0.05f)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Outlined.Work,
                    contentDescription = null,
                    tint = textGray,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = trip.title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                if (isLandscape) {
                    Text(
                        text = trip.time,
                        style = MaterialTheme.typography.labelSmall,
                        color = textGray,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TripSubStat(Icons.Outlined.PinDrop, trip.distance, textGray)
                TripSubStat(Icons.Outlined.Schedule, trip.duration, textGray)
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        Icon(
            imageVector = Icons.AutoMirrored.Outlined.ArrowForwardIos,
            contentDescription = null,
            tint = textGray,
            modifier = Modifier.size(14.dp)
        )
    }

}

/**
 * This function defines the layout for the expanded state of a trip item, revealing detailed metrics like battery usage and ride time.
 */
@Composable
fun ExpandableTrips(trip: Trip, cardBg: Color, neonGreen: Color, textGray: Color) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ExpandableTripsInfoShower("Ride name: ", trip.title, Color.White, textGray)
        ExpandableTripsInfoShower("Ride time: ", trip.time, Color.White, textGray)
        ExpandableTripsInfoShower("Ride distance: ", trip.distance, Color.White, textGray)
        ExpandableTripsInfoShower("Ride duration: ", trip.duration, Color.White, textGray)
        ExpandableTripsInfoShower("Total Battery Used: ", trip.batteryUse, neonGreen, textGray)
    }
}

/**
 * This helper composable displays a labeled row of information specifically styled for the expanded trip view.
 */
@Composable
fun ExpandableTripsInfoShower(nameTag: String, info: String, infoColor: Color, textGray: Color) {
    Row {
        Text(
            text = nameTag,
            style = MaterialTheme.typography.bodyMedium,
            color = textGray
        )
        Text(
            text = info,
            style = MaterialTheme.typography.bodyMedium,
            color = infoColor,
            fontWeight = FontWeight.Bold
        )
    }
}