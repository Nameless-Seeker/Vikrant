package com.example.skeleton.ViewModel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.skeleton.Model.Data.Trip
import com.example.skeleton.Model.Repository.DataStoreRepository
import com.example.skeleton.Model.Repository.NetworkRepository
import com.example.skeleton.Model.Repository.RoomRepository
import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import androidx.lifecycle.viewModelScope
import com.example.skeleton.Model.Repository.RouteState
import kotlinx.coroutines.launch
import timber.log.Timber

class MyViewModel(
    val roomRepo: RoomRepository,
    val networkRepo: NetworkRepository,
    val dataStoreRepo: DataStoreRepository
) : ViewModel() {
    //------------------Home Screen-----------------------

    // Index of the selected drive mode (0: Eco, 1: Normal, 2: Sport)
    var modeSelector by mutableIntStateOf(0)
        private set

    fun updateModeSelector(index: Int) {
        modeSelector = index
    }

    var flash by mutableStateOf(false)
        private set

    fun updateFlash() {
        flash = !flash
    }

    var horn by mutableStateOf(false)
        private set

    fun updateHorn() {
        horn = !horn
    }

    // Connectivity status of the GPS module
    var gpsStatus by mutableStateOf("Connected")
        private set

    fun updateGpsStatus(status: String) {
        gpsStatus = status
    }

    // Operational readiness of the electric motor
    var motorStatus by mutableStateOf("Ready")
        private set

    fun updateMotorStatus(status: String) {
        motorStatus = status
    }

    // Current network connectivity state (e.g., Online, Offline)
    var networkStatus by mutableStateOf("Online")
        private set

    fun updateNetworkStatus(status: String) {
        networkStatus = status
    }

    // Current temperature of the battery pack in degrees Celsius
    var batteryTemp by mutableIntStateOf(34)
        private set

    fun updateBatteryTemp(temp: Int) {
        batteryTemp = temp
    }

    //---------------------Battery Screen----------------------

    // Current battery charge level as a percentage (0.0 to 1.0)
    var charge by mutableFloatStateOf(0.79f)
        private set

    fun updateCharge(value: Float) {
        charge = value
    }

    // Nominal voltage of the battery system
    var voltage by mutableIntStateOf(72)
        private set

    fun updateVoltage(range: Int) {
        voltage = range
    }

    // Number of full charge and discharge cycles the battery has completed
    var chargeCycles by mutableIntStateOf(126)
        private set

    fun updateChargeCycle(range: Int) {
        chargeCycles = range
    }

    // Estimated remaining distance in kilometers based on current charge
    var remainingRange by mutableIntStateOf(126)
        private set

    fun updateRemainingRange(range: Int) {
        remainingRange = range
    }

    // Real-time power draw or input during charging in kilowatts (kW)
    var chargingPower by mutableFloatStateOf(1.8f)
        private set

    fun updateChargingPower(text: Float) {
        chargingPower = text
    }

    // Estimated time until the battery reaches full charge
    var timeRemaining by mutableStateOf("01h 42m")
        private set

    fun updateTimeRemaining(time: String) {
        timeRemaining = time
    }

    //--------------Settings----------------

    // Toggle state for battery-related critical alerts
    var batteryAlertsEnabled by mutableStateOf(true)
        private set

    fun updateBatteryAlerts() {
        batteryAlertsEnabled = !batteryAlertsEnabled
    }

    // Toggle state for push notifications during charging sessions
    var chargingNotificationsEnabled by mutableStateOf(true)
        private set

    fun updateChargingNotifications() {
        chargingNotificationsEnabled = !chargingNotificationsEnabled
    }

    // Toggle state for security and anti-theft system alerts
    var theftAlertsEnabled by mutableStateOf(true)
        private set

    fun updateTheftAlerts() {
        theftAlertsEnabled = !theftAlertsEnabled
    }

    // Toggle state for scheduled vehicle maintenance reminders
    var maintenanceRemindersEnabled by mutableStateOf(false)
        private set

    fun updateMaintenanceReminders() {
        maintenanceRemindersEnabled = !maintenanceRemindersEnabled
    }

    // Toggle state for using fingerprint or face unlock for vehicle access
    var biometricAuthEnabled by mutableStateOf(true)
        private set

    fun updateBiometricAuth() {
        biometricAuthEnabled = !biometricAuthEnabled
    }

    // Current intensity level of the regenerative braking system (1-3)
    var regenBrakingLevel by mutableIntStateOf(3)
        private set

    fun updateRegenBrakingLevel(level: Int) {
        regenBrakingLevel = level
    }

    // The preferred drive mode applied automatically on startup
    var defaultRideMode by mutableStateOf("SPORT+")
        private set

    fun updateRideMode(mode: String) {
        defaultRideMode = mode
    }

    // Maximum speed cap in kilometers per hour (KM/H)
    var speedLimit by mutableIntStateOf(80)
        private set

    fun updateSpeedLimit(limit: Int) {
        speedLimit = limit
    }

    // Target percentage for smart charging to stop (e.g., 80%, 90%, 100%)
    var chargeLimit by mutableIntStateOf(100)
        private set

    fun decChargeLimit() {
        if (chargeLimit > 0)
            chargeLimit -= 5
    }

    fun incChargeLimit() {
        if (chargeLimit < 100)
            chargeLimit += 5
    }

    // Scheduled time to begin a charging session
    var chargingStartTime by mutableStateOf("22:00")
        private set

    fun updateStartTime(time: String) {
        chargingStartTime = time
    }

    // Scheduled time to conclude a charging session
    var chargingEndTime by mutableStateOf("06:00")
        private set

    fun updateEndTime(time: String) {
        chargingEndTime = time
    }

    //---------------------Trips Screen----------------------

    // Lifetime distance traveled by the vehicle in kilometers
    var totalDistance by mutableStateOf("0")
        private set

    fun updateTotalDistance() {
        var total = 0.0
        recentTrips.forEach { trip ->
            // Extract numeric value from distance string (e.g., "24km" -> 24.0)
            val numericDistance = trip.distance.filter { it.isDigit() || it == '.' }.toDoubleOrNull() ?: 0.0
            total += numericDistance
        }
        // Format with comma for thousands and 0 decimal places if it's an integer
        totalDistance = "%,.0f".format(total)
    }

    // Total count of completed trips recorded in history
    var tripsCount by mutableIntStateOf(0)
        private set

    fun updateTripsCount() {
        tripsCount = recentTrips.size
    }

    // Cumulative time spent riding across all trips in hours
    var totalRideTime by mutableIntStateOf(0)
        private set

    fun updateTotalRideTime() {
        var totalMinutes = 0
        recentTrips.forEach { trip ->
            // Extract numeric value from duration string (e.g., "42min" -> 42)
            val numericDuration = trip.duration.filter { it.isDigit() }.toIntOrNull() ?: 0
            totalMinutes += numericDuration
        }
        totalRideTime = totalMinutes / 60
    }

    // Historical average speed calculated across all trips
    var avgTripsSpeed by mutableIntStateOf(36)
        private set

    fun updateAvgTripsSpeed(value: Int) {
        avgTripsSpeed = value
    }

    // Index of the active timeframe filter (0: Daily, 1: Weekly, 2: Monthly)
    var selectedTripsTimeframe by mutableIntStateOf(1)
        private set

    fun updateTripsTimeframe(index: Int) {
        selectedTripsTimeframe = index
        // Mock data update based on selected timeframe
        when (index) {
            0 -> { // Daily
                timeframeDistance = 24
                timeframeDuration = 42
                timeframeBatteryUse = 8
                timeframeEfficiency = 31
            }
            1 -> { // Weekly
                timeframeDistance = 156
                timeframeDuration = 284
                timeframeBatteryUse = 42
                timeframeEfficiency = 28
            }
            2 -> { // Monthly
                timeframeDistance = 642
                timeframeDuration = 1140
                timeframeBatteryUse = 182
                timeframeEfficiency = 29
            }
        }
    }

    // Distance covered within the currently selected timeframe
    var timeframeDistance by mutableIntStateOf(24)
        private set

    fun updateTimeframeDistance(value: Int) {
        timeframeDistance = value
    }

    // Total duration of rides within the currently selected timeframe
    var timeframeDuration by mutableIntStateOf(42)
        private set

    fun updateTimeframeDuration(value: Int) {
        timeframeDuration = value
    }

    // Battery percentage consumed within the currently selected timeframe
    var timeframeBatteryUse by mutableIntStateOf(8)
        private set

    fun updateTimeframeBatteryUse(value: Int) {
        timeframeBatteryUse = value
    }

    // Energy consumption rate in Wh/km for the selected timeframe
    var timeframeEfficiency by mutableIntStateOf(31)
        private set

    fun updateTimeframeEfficiency(value: Int) {
        timeframeEfficiency = value
    }

    // Observable list of the most recent trip entries for the UI list
    var recentTrips by mutableStateOf(
        listOf(
            Trip("College Ride", "TODAY • 9:30 AM", "24km", "42min", "8%"),
            Trip("Office Ride", "YESTERDAY • 6:15 PM", "18km", "31min", "5%"),
            Trip("City Ride", "JUN 18 • 4:20 PM", "32km", "55min", "10%"),
            Trip("College Ride", "TODAY • 9:30 AM", "24km", "42min", "8%"),
            Trip("Office Ride", "YESTERDAY • 6:15 PM", "18km", "31min", "5%"),
            Trip("City Ride", "JUN 18 • 4:20 PM", "32km", "55min", "10%"),
            Trip("College Ride", "TODAY • 9:30 AM", "24km", "42min", "8%"),
            Trip("Office Ride", "YESTERDAY • 6:15 PM", "18km", "31min", "5%"),
            Trip("City Ride", "JUN 18 • 4:20 PM", "32km", "55min", "10%"),
            Trip("College Ride", "TODAY • 9:30 AM", "24km", "42min", "8%"),
            Trip("Office Ride", "YESTERDAY • 6:15 PM", "18km", "31min", "5%"),
            Trip("City Ride", "JUN 18 • 4:20 PM", "32km", "55min", "10%"),
            Trip("College Ride", "TODAY • 9:30 AM", "24km", "42min", "8%"),
            Trip("Office Ride", "YESTERDAY • 6:15 PM", "18km", "31min", "5%"),
            Trip("City Ride", "JUN 18 • 4:20 PM", "32km", "55min", "10%"),
            Trip("College Ride", "TODAY • 9:30 AM", "24km", "42min", "8%"),
            Trip("Office Ride", "YESTERDAY • 6:15 PM", "18km", "31min", "5%"),
            Trip("City Ride", "JUN 18 • 4:20 PM", "32km", "55min", "10%"),
            Trip("College Ride", "TODAY • 9:30 AM", "24km", "42min", "8%"),
            Trip("Office Ride", "YESTERDAY • 6:15 PM", "18km", "31min", "5%"),
            Trip("City Ride", "JUN 18 • 4:20 PM", "32km", "55min", "10%"),
            Trip("College Ride", "TODAY • 9:30 AM", "24km", "42min", "8%"),
            Trip("Office Ride", "YESTERDAY • 6:15 PM", "18km", "31min", "5%"),
            Trip("City Ride", "JUN 18 • 4:20 PM", "32km", "55min", "10%"),
            Trip("College Ride", "TODAY • 9:30 AM", "24km", "42min", "8%"),
            Trip("Office Ride", "YESTERDAY • 6:15 PM", "18km", "31min", "5%"),
            Trip("City Ride", "JUN 18 • 4:20 PM", "32km", "55min", "10%"),
            Trip("College Ride", "TODAY • 9:30 AM", "24km", "42min", "8%"),
            Trip("Office Ride", "YESTERDAY • 6:15 PM", "18km", "31min", "5%"),
            Trip("City Ride", "JUN 18 • 4:20 PM", "32km", "55min", "10%"),
            Trip("College Ride", "TODAY • 9:30 AM", "24km", "42min", "8%"),
            Trip("Office Ride", "YESTERDAY • 6:15 PM", "18km", "31min", "5%"),
            Trip("City Ride", "JUN 18 • 4:20 PM", "32km", "55min", "10%"),
            Trip("College Ride", "TODAY • 9:30 AM", "24km", "42min", "8%"),
            Trip("Office Ride", "YESTERDAY • 6:15 PM", "18km", "31min", "5%"),
        )
    )
        private set

    fun updateRecentTrips(trips: List<Trip>) {
        recentTrips = trips
        updateTripsCount()
        updateTotalRideTime()
        updateTotalDistance()
    }

    init {
        // Initialize stats from default list
        updateTripsCount()
        updateTotalRideTime()
        updateTotalDistance()
        updateTripsTimeframe(1) // Initialize with Weekly stats
    }

    //Location Screen
    // Hardcoded User Location: Kolkata (approx)
    private val _userLocation = MutableStateFlow(LatLng(22.5726, 88.3639))
    val userLocation: StateFlow<LatLng> = _userLocation.asStateFlow()

    fun updateUserLocation(latLng: LatLng) {
        _userLocation.value = latLng
    }

    // Hardcoded Bike Location: Salt Lake Area (approx)
    private val _bikeLocation = MutableStateFlow(LatLng(22.5843, 88.4011))
    val bikeLocation: StateFlow<LatLng> = _bikeLocation.asStateFlow()

    private val _routePoints = MutableStateFlow<List<LatLng>>(emptyList())
    val routePoints: StateFlow<List<LatLng>> = _routePoints.asStateFlow()

    private val _routeState = MutableStateFlow<RouteState?>(null)
    val routeState: StateFlow<RouteState?> = _routeState.asStateFlow()

    fun fetchRoute() {
        viewModelScope.launch {
            _routeState.value = RouteState.Loading
            val result = networkRepo.getRoute(_userLocation.value, _bikeLocation.value)

            // Fetch bike address from bikeLocation
            val addressResponse =
                networkRepo.getAddress(_bikeLocation.value.latitude, _bikeLocation.value.longitude)

            if (addressResponse != null) {
                val shortAddress = addressResponse.split(",").firstOrNull()?.trim() ?: "Unknown"

                Timber.d(shortAddress)

                updateBikeLocationAddress(shortAddress)
            }
            if (result != null) {
                _routeState.value = RouteState.Success
                _routePoints.value = result.points

                // Update distance in km (formatted to 1 decimal place)
                val distanceKm = result.distance / 1000.0
                updateBikeDistance("%.1f".format(distanceKm))

                // Update reach time (duration is in seconds)
                val totalMins = (result.duration / 60.0).toInt()
                val displayTime = if (totalMins >= 60) {
                    "${totalMins / 60}hr ${totalMins % 60} mins"
                } else {
                    "$totalMins mins"
                }
                updateReachTime(displayTime)
            } else {
                _routeState.value = RouteState.Error
            }

        }
    }

    //Clear State
    fun clearState(){
        _routeState.value = null
    }

    // Distance to bike in km
    var bikeDistance by mutableStateOf("0.0")
        private set

    fun updateBikeDistance(distance: String) {
        bikeDistance = distance
    }

    // Bike's current location address
    var bikeLocationAddress by mutableStateOf("N/A")
        private set

    fun updateBikeLocationAddress(address: String) {
        bikeLocationAddress = address
    }

    // Estimated time to reach the bike
    var reachTime by mutableStateOf("0 hr 0 mins")
        private set

    fun updateReachTime(time: String) {
        reachTime = time
    }


}