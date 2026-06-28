package com.zeroxapp.weatherapp.utils

import android.annotation.SuppressLint
import android.content.Context
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.coroutines.tasks.await

class LocationProvider @Inject constructor(
    @ApplicationContext context: Context
) {
    private val fusedClient = LocationServices.getFusedLocationProviderClient(context)

    @SuppressLint("MissingPermission")
    suspend fun currentCoordinates(): Result<Pair<Double, Double>> = runCatching {
        val location = fusedClient.lastLocation.await()
            ?: fusedClient.getCurrentLocation(
                Priority.PRIORITY_BALANCED_POWER_ACCURACY,
                CancellationTokenSource().token
            ).await()
            ?: error("Turn on device location and try again.")
        location.latitude to location.longitude
    }
}
