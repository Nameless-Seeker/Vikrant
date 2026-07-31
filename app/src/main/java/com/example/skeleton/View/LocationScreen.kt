package com.example.skeleton.View

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.material3.rememberStandardBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.vikrant.R
import androidx.core.content.ContextCompat
import com.example.skeleton.Model.Repository.RouteState
import com.example.skeleton.ViewModel.MyViewModel
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapType
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerComposable
import com.google.maps.android.compose.Polyline
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.rememberMarkerState
import timber.log.Timber

/**
 * LocationScreen displays a Google Map with the User and Bike locations.
 * Both points are connected by a green polyline.
 */
@OptIn(ExperimentalMaterial3Api::class)
@SuppressLint("MissingPermission")
@Composable
fun LocationScreen(viewModel: MyViewModel) {
    val context = LocalContext.current
    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }


    // Observe locations from ViewModel
    val userLoc by viewModel.userLocation.collectAsState()
    val bikeLoc by viewModel.bikeLocation.collectAsState()
    val route by viewModel.routePoints.collectAsState()

    // Permission state
    var locationPermissionGranted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    // Permission launcher
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        locationPermissionGranted = permissions.values.all { it }
    }

    //Check Route Status through Toast Message
    val routeState by viewModel.routeState.collectAsState()
    var routeStateText by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(routeState) {
        routeStateText = when (val state = routeState) {
            is RouteState.Loading -> {
                "Fetching direction"
            }

            is RouteState.Success -> {
                "Fetched Successfully"
            }

            is RouteState.Error -> {
                "Error fetching data"
            }

            else -> {
                ""
            }
        }
        if (routeState != null)
            Toast.makeText(context, routeStateText, Toast.LENGTH_SHORT).show()

        viewModel.clearState()
    }

    // Request permissions and fetch initial location
    LaunchedEffect(locationPermissionGranted) {
        if (!locationPermissionGranted) {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        } else {
            fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                location?.let {
                    Timber.d("Latitude: ${it.latitude}, Longitude: ${it.longitude}")
                    viewModel.updateUserLocation(LatLng(it.latitude, it.longitude))
                }
            }
        }
    }

    // Initialize Marker States
    val bikeMarkerState = rememberMarkerState(position = bikeLoc)

    // Sync marker positions if they change in ViewModel
    LaunchedEffect(bikeLoc) { bikeMarkerState.position = bikeLoc }

    // Initialize Camera State
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(userLoc, 15f)
    }

    // Effect to fit both markers in the viewport on first launch
    LaunchedEffect(bikeLoc) {
        val bounds = LatLngBounds.builder()
            .include(userLoc)
            .include(bikeLoc)
            .build()

        // Animate camera to fit bounds with padding
        cameraPositionState.animate(
            CameraUpdateFactory.newLatLngBounds(bounds, 150)
        )
    }

    // Google Map Composable and Overlay UI

    val scaffoldState = rememberBottomSheetScaffoldState(
        bottomSheetState = rememberStandardBottomSheetState(
            initialValue = SheetValue.Expanded,
            skipHiddenState = true
        )
    )

    BottomSheetScaffold(
        scaffoldState = scaffoldState,
        sheetPeekHeight = 120.dp,
        sheetSwipeEnabled = true,
        sheetContainerColor = Color(0xFF121212),
        sheetContentColor = Color.White,
        sheetShape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
        sheetDragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 12.dp)
                    .width(40.dp)
                    .height(4.dp)
                    .background(Color.Gray.copy(alpha = 0.5f), CircleShape)
            )
        },
        sheetContent = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 8.dp)
                    .padding(bottom = 24.dp)
            ) {
                // Header Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column {
                        Text(
                            "Marshall",
                            color = Color.White,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                viewModel.bikeDistance,
                                color = Color.White,
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                " km",
                                color = Color.Gray,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(bottom = 4.dp)
                            )
                        }
                        Text(
                            viewModel.bikeLocationAddress,
                            color = Color.Gray,
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = TextAlign.End
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            viewModel.reachTime,
                            color = NeonGreen,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.End
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Action Buttons Grid
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ActionButton(
                        modifier = Modifier.weight(1f),
                        text = "Find Bike",
                        icon = Icons.Default.Search,
                        checkOn = false,
                        onClick = {
                            if (locationPermissionGranted) {
                                fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                                    location?.let {
                                        Timber.d("Latitude: ${it.latitude}, Longitude: ${it.longitude}")
                                        viewModel.updateUserLocation(
                                            LatLng(
                                                it.latitude,
                                                it.longitude
                                            )
                                        )
                                    }
                                    viewModel.fetchRoute()
                                }
                            } else {
                                viewModel.fetchRoute()
                            }
                        }
                    )
                    ActionButton(
                        modifier = Modifier.weight(1f),
                        text = "Flash",
                        icon = Icons.Default.FlashlightOn,
                        checkOn = viewModel.flash,
                        onClick = { viewModel.updateFlash() }
                    )
                    ActionButton(
                        modifier = Modifier.weight(1f),
                        text = "Horn",
                        icon = Icons.Default.Campaign,
                        checkOn = viewModel.horn,
                        onClick = { viewModel.updateHorn() }
                    )
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
//            .padding(padding)
                .padding(horizontal = 10.dp)
        ) {
            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cameraPositionState,
                properties = MapProperties(
                    isMyLocationEnabled = locationPermissionGranted,
                    mapType = MapType.NORMAL,
                ),
                uiSettings = MapUiSettings(
                    zoomControlsEnabled = false,
                    myLocationButtonEnabled = locationPermissionGranted,
                    mapToolbarEnabled = false
                )
            ) {
                // Bike Marker
                MarkerComposable(
                    state = bikeMarkerState,
                    title = "Marshall",
                    tag = "Parked"
                ) {

                    Box(
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(R.drawable.ev),
                            contentDescription = null,
                            modifier = Modifier
                                .padding(8.dp)
                                .size(45.dp)
                        )
                    }
                }

                // Connection Polyline
                Polyline(
                    points = route,
                    color = NeonGreen,
                    width = 15f
                )
            }
        }
    }
}

@Composable
fun ActionButton(
    modifier: Modifier = Modifier,
    text: String,
    icon: ImageVector,
    checkOn: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.height(100.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (checkOn) NeonGreen else Color(0xFF2C2C2E)
        ),
        shape = RoundedCornerShape(20.dp),
        onClick = { onClick() }
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = text,
                tint = if (checkOn) Color.Black else NeonGreen,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = text,
                color = if (checkOn) Color.Black else Color.White,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
