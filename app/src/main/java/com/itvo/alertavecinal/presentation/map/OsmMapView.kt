package com.itvo.alertavecinal.presentation.map

import android.content.Context
import android.graphics.drawable.Drawable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.itvo.alertavecinal.domain.model.GeoLocation
import com.itvo.alertavecinal.domain.model.IncidentReport
import com.itvo.alertavecinal.domain.model.IncidentStatus
import com.itvo.alertavecinal.domain.model.SyncStatus
import com.itvo.alertavecinal.presentation.util.UserLocationColor
import com.itvo.alertavecinal.presentation.util.color
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker

/**
 * Mapa de OpenStreetMap (osmdroid) integrado en Compose.
 * - Color del marcador = categoría.
 * - Semitransparente = sin sincronizar o resuelto.
 * - La ubicación del usuario se dibuja debajo para no tapar los reportes.
 */
@Composable
fun OsmMapView(
    cameraTarget: GeoLocation,
    cameraRequest: Int,
    userLocation: GeoLocation?,
    incidents: List<IncidentReport>,
    onMarkerClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    val mapView = remember {
        MapView(context).apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            zoomController.setVisibility(CustomZoomButtonsController.Visibility.NEVER)
            minZoomLevel = 4.0
            maxZoomLevel = 19.0
            controller.setZoom(15.0)
            controller.setCenter(cameraTarget.toGeoPoint())
        }
    }

    val lifecycle = LocalLifecycleOwner.current.lifecycle
    DisposableEffect(lifecycle) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                else -> Unit
            }
        }
        lifecycle.addObserver(observer)
        onDispose {
            lifecycle.removeObserver(observer)
            mapView.onDetach()
        }
    }

    LaunchedEffect(cameraRequest) {
        mapView.controller.animateTo(cameraTarget.toGeoPoint(), 16.0, 800L)
    }

    AndroidView(
        factory = { mapView },
        modifier = modifier,
        update = { map ->
            map.overlays.clear()

            // 1) Ubicación del usuario primero (queda debajo y no recibe toques)
            userLocation?.let { location ->
                val userMarker = Marker(map).apply {
                    position = location.toGeoPoint()
                    title = "Tu ubicación"
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                    icon = tintedMarker(context, UserLocationColor.toArgb())
                    setOnMarkerClickListener { _, _ -> false }
                }
                map.overlays.add(userMarker)
            }

            // 2) Reportes encima
            incidents.forEach { incident ->
                val marker = Marker(map).apply {
                    position = incident.location.toGeoPoint()
                    title = incident.title
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                    icon = tintedMarker(context, incident.category.color.toArgb())
                    alpha = when {
                        incident.syncStatus != SyncStatus.SYNCED -> 0.55f
                        incident.status == IncidentStatus.RESUELTO -> 0.4f
                        else -> 1f
                    }
                    setOnMarkerClickListener { _, _ ->
                        onMarkerClick(incident.id)
                        true
                    }
                }
                map.overlays.add(marker)
            }

            map.invalidate()
        }
    )
}

private fun tintedMarker(context: Context, color: Int): Drawable? =
    ContextCompat.getDrawable(context, org.osmdroid.library.R.drawable.marker_default)
        ?.mutate()
        ?.apply { setTint(color) }

private fun GeoLocation.toGeoPoint(): GeoPoint = GeoPoint(latitude, longitude)