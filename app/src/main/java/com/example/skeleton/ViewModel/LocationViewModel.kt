package com.example.skeleton.ViewModel

import androidx.lifecycle.ViewModel
import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * ViewModel for the Location Screen.
 * Contains hardcoded coordinates for the User and the Bike.
 */
class LocationViewModel : ViewModel() {

    // Hardcoded User Location: Kolkata (approx)
    private val _userLocation = MutableStateFlow(LatLng(22.5726, 88.3639))
    val userLocation: StateFlow<LatLng> = _userLocation.asStateFlow()

    // Hardcoded Bike Location: Salt Lake Area (approx)
    private val _bikeLocation = MutableStateFlow(LatLng(22.5843, 88.4011))
    val bikeLocation: StateFlow<LatLng> = _bikeLocation.asStateFlow()

    private val _routePoints = MutableStateFlow(
        listOf(
            LatLng(22.5726,88.3639),
            LatLng(22.5750,88.3660),
            LatLng(22.5775,88.3700),
            LatLng(22.5800,88.3820),
            LatLng(22.5843,88.4011)
        )
    )

    val routePoints = _routePoints.asStateFlow()
}
