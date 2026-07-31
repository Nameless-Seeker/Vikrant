package com.example.skeleton.Model.Data

import com.google.gson.annotations.SerializedName

data class RouteResponse(
    @SerializedName("code") val code: String,
    @SerializedName("routes") val routes: List<Route>,
    @SerializedName("waypoints") val waypoints: List<Waypoint>
)

data class Route(
    @SerializedName("geometry") val geometry: Geometry,
    @SerializedName("duration") val duration: Double,
    @SerializedName("distance") val distance: Double
)

data class Geometry(
    @SerializedName("coordinates") val coordinates: List<List<Double>>,
    @SerializedName("type") val type: String
)

data class Waypoint(
    @SerializedName("name") val name: String,
    @SerializedName("location") val location: List<Double>
)
