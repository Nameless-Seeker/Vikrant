package com.example.skeleton.Model.Retrofit

import com.example.skeleton.Model.Data.AddressResponse
import com.example.skeleton.Model.Data.RouteResponse
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface APIs {
    @GET("https://router.project-osrm.org/route/v1/walking/{coordinates}")
    suspend fun getRoute(
        @Path("coordinates") coordinates: String,
        @Query("overview") overview: String = "full",
        @Query("geometries") geometries: String = "geojson"
    ): RouteResponse

    @GET("https://nominatim.openstreetmap.org/reverse")
    suspend fun getAddress(
        @Query("lat") lat: Double,
        @Query("lon") lon: Double,
        @Query("format") format: String = "jsonv2"
    ): AddressResponse
}

interface AuthAPIs {

}