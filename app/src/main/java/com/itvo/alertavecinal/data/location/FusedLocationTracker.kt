package com.itvo.alertavecinal.data.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import com.itvo.alertavecinal.domain.location.LocationTracker
import com.itvo.alertavecinal.domain.model.GeoLocation
import com.itvo.alertavecinal.domain.util.DomainError
import com.itvo.alertavecinal.domain.util.DomainResult
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

/** Implementación real de LocationTracker con Fused Location Provider (Google Play Services). */
class FusedLocationTracker @Inject constructor(
    @ApplicationContext private val context: Context,
    private val client: FusedLocationProviderClient
) : LocationTracker {

    @SuppressLint("MissingPermission") // El permiso se revisa en hasLocationPermission()
    override suspend fun getCurrentLocation(): DomainResult<GeoLocation> {
        if (!hasLocationPermission()) return DomainResult.Error(DomainError.PermissionDenied)
        if (!isLocationEnabled()) return DomainResult.Error(DomainError.LocationUnavailable)

        return try {
            val location = client
                .getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, CancellationTokenSource().token)
                .await()
                ?: client.lastLocation.await()

            if (location == null) {
                DomainResult.Error(DomainError.LocationUnavailable)
            } else {
                DomainResult.Success(GeoLocation(location.latitude, location.longitude))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            DomainResult.Error(DomainError.LocationUnavailable)
        }
    }

    private fun hasLocationPermission(): Boolean {
        val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
        val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION)
        return fine == PackageManager.PERMISSION_GRANTED || coarse == PackageManager.PERMISSION_GRANTED
    }

    private fun isLocationEnabled(): Boolean {
        val manager = context.getSystemService(LocationManager::class.java) ?: return false
        return LocationManagerCompat.isLocationEnabled(manager)
    }
}