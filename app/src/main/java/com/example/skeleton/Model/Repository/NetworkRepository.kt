package com.example.skeleton.Model.Repository

import com.example.skeleton.Model.Retrofit.RetrofitClient
import com.google.android.gms.maps.model.LatLng
import timber.log.Timber

data class RouteResult(
    val points: List<LatLng>,
    val distance: Double, // in meters
    val duration: Double  // in seconds
)

class NetworkRepository(val retrofit: RetrofitClient) {
    
    suspend fun getRoute(userLoc: LatLng, bikeLoc: LatLng): RouteResult? {
        return try {
            val coordsString = "${userLoc.longitude},${userLoc.latitude};${bikeLoc.longitude},${bikeLoc.latitude}"
            val response = retrofit.api.getRoute(coordsString)
            
            if (response.code == "Ok" && response.routes.isNotEmpty()) {
                val route = response.routes[0]
                val points = route.geometry.coordinates.map { 
                    // OSRM returns [longitude, latitude]
                    LatLng(it[1], it[0]) 
                }
                RouteResult(points, route.distance, route.duration)
            } else {
                null
            }
        } catch (e: Exception) {
            Timber.e(e, "Error fetching route")
            null
        }
    }

    suspend fun getAddress(lat: Double, lon: Double): String? {
        return try {
            val response = retrofit.api.getAddress(lat, lon)
            response.displayName
        } catch (e: Exception) {
            Timber.e(e, "Error fetching address")
            null
        }
    }
}

sealed interface RouteState{
    object Loading: RouteState
    object Success: RouteState
    object Error: RouteState
}