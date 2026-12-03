package edu.virginia.cs4720.finalproject.Screens

import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import org.osmdroid.config.Configuration
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker

@Composable
fun LocationPickerMap(
    modifier: Modifier = Modifier,
    initialLatitude: Double = 38.0293, // Default to Charlottesville center
    initialLongitude: Double = -78.4767,
    onLocationSelected: (Double, Double) -> Unit
) {
    val context = LocalContext.current

    // Initialize osmdroid configuration (required before inflating MapView)
    remember {
        Configuration.getInstance().load(
            context,
            context.getSharedPreferences("osmdroid", android.content.Context.MODE_PRIVATE)
        )
        Configuration.getInstance().userAgentValue = context.packageName
    }

    var selectedLat by remember { mutableStateOf(initialLatitude) }
    var selectedLon by remember { mutableStateOf(initialLongitude) }

    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            MapView(ctx).apply {
                setMultiTouchControls(true)
                controller.setZoom(14.5)
                controller.setCenter(GeoPoint(initialLatitude, initialLongitude))

                // Add tap listener to let users pick a location
                val receiver = object : MapEventsReceiver {
                    override fun singleTapConfirmedHelper(p: GeoPoint?): Boolean {
                        p?.let {
                            selectedLat = it.latitude
                            selectedLon = it.longitude
                            onLocationSelected(it.latitude, it.longitude)
                        }
                        return true
                    }
                    override fun longPressHelper(p: GeoPoint?): Boolean = false
                }
                overlays.add(MapEventsOverlay(receiver))
            }
        },
        update = { mapView ->
            // Update marker position dynamically when coordinates change
            mapView.overlays.removeAll { it is Marker }
            val marker = Marker(mapView).apply {
                position = GeoPoint(selectedLat, selectedLon)
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                title = "Selected Location"
            }
            mapView.overlays.add(marker)
            mapView.invalidate()
        }
    )
}