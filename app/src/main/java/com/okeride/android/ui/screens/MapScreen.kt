package com.okeride.android.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import com.okeride.android.viewmodel.ConnectionState
import com.okeride.android.viewmodel.Scooter
import com.okeride.android.viewmodel.ScooterViewModel
import com.okeride.android.viewmodel.ScooterViewModelFactory
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapType
import org.json.JSONArray
import org.json.JSONObject

@Composable
fun MapScreen(onScanClick: () -> Unit, mapType: MapType = MapType.NORMAL, geoJson: String? = null, restrictionsGeoJson: String? = null) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val scooterViewModel: ScooterViewModel = viewModel(factory = ScooterViewModelFactory(context.applicationContext))
    val state by scooterViewModel.state.collectAsStateWithLifecycle()

    var selected by remember { mutableStateOf<Scooter?>(null) }
    var showUnlock by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { scooterViewModel.initialize() }

    val cameraPositionState = rememberCameraPositionState()

    LaunchedEffect(state.scooters.firstOrNull()) {
        state.scooters.firstOrNull()?.let { s ->
            cameraPositionState.animate(CameraUpdateFactory.newLatLngZoom(LatLng(s.latitude, s.longitude), 14f))
        }
    }

    Surface(color = MaterialTheme.colorScheme.background) {
        Box(modifier = Modifier.fillMaxSize()) {
            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cameraPositionState,
                properties = MapProperties(mapType = mapType)
            ) {
                state.scooters.forEach { s ->
                    Marker(
                        state = MarkerState(position = LatLng(s.latitude, s.longitude)),
                        title = s.id,
                        snippet = s.status,
                        onClick = {
                            selected = s
                            showUnlock = true
                            true
                        }
                    )
                }
                // Draw border polylines
                if (!geoJson.isNullOrBlank()) {
                    runCatching {
                        val json = JSONObject(geoJson)
                        val features = json.getJSONArray("features")
                        for (i in 0 until features.length()) {
                            val f = features.getJSONObject(i)
                            val geom = f.getJSONObject("geometry")
                            val type = geom.getString("type")
                            if (type == "LineString") {
                                val coords = geom.getJSONArray("coordinates")
                                val points = mutableListOf<LatLng>()
                                for (j in 0 until coords.length()) {
                                    val pair = coords.getJSONArray(j)
                                    val lng = pair.getDouble(0)
                                    val lat = pair.getDouble(1)
                                    points.add(LatLng(lat, lng))
                                }
                                Polyline(points = points)
                            }
                        }
                    }
                }
                // Draw restriction zones as filled polygons (semi-transparent red)
                if (!restrictionsGeoJson.isNullOrBlank()) {
                    runCatching {
                        val json = JSONObject(restrictionsGeoJson)
                        val features = json.getJSONArray("features")
                        for (i in 0 until features.length()) {
                            val f = features.getJSONObject(i)
                            val geom = f.getJSONObject("geometry")
                            when (geom.getString("type")) {
                                "Polygon" -> {
                                    val rings = geom.getJSONArray("coordinates")
                                    val outer = rings.getJSONArray(0)
                                    val points = latLngList(outer)
                                    Polygon(points = points, fillColor = Color(0x55FF0000), strokeColor = Color.Red)
                                }
                                "MultiPolygon" -> {
                                    val polys = geom.getJSONArray("coordinates")
                                    for (p in 0 until polys.length()) {
                                        val rings = polys.getJSONArray(p)
                                        val outer = rings.getJSONArray(0)
                                        val points = latLngList(outer)
                                        Polygon(points = points, fillColor = Color(0x55FF0000), strokeColor = Color.Red)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .padding(12.dp)
                    .align(Alignment.TopStart)
                    .shadow(2.dp, RoundedCornerShape(8.dp))
                    .background(Color.White, RoundedCornerShape(8.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                val (label, color) = when (state.connectionState) {
                    ConnectionState.CONNECTED -> "Connected" to Color(0xFF2E7D32)
                    ConnectionState.CONNECTING -> "Connecting…" to Color(0xFFF9A825)
                    ConnectionState.RECONNECTING -> "Reconnecting…" to Color(0xFFF9A825)
                    ConnectionState.DISCONNECTED -> "Disconnected" to Color(0xFFC62828)
                }
                Text(label, color = color, style = MaterialTheme.typography.labelMedium)
            }

            FloatingActionButton(onClick = onScanClick, modifier = androidx.compose.ui.Modifier.align(Alignment.BottomEnd).padding(16.dp)) {
                Icon(Icons.Filled.QrCodeScanner, contentDescription = "Scan")
            }

            if (showUnlock && selected != null) {
                AlertDialog(
                    onDismissRequest = { showUnlock = false },
                    title = { Text("Pay & Unlock Scooter") },
                    text = { Text("Do you want to pay & unlock ${selected?.id}?" ) },
                    confirmButton = {
                        androidx.compose.material3.TextButton(onClick = {
                            selected?.let { scooterViewModel.unlockScooter(it) }
                            showUnlock = false
                        }) { Text("Pay & Unlock") }
                    },
                    dismissButton = {
                        androidx.compose.material3.TextButton(onClick = { showUnlock = false }) { Text("Cancel") }
                    }
                )
            }
        }
    }
}

private fun latLngList(arr: JSONArray): List<LatLng> {
    val list = mutableListOf<LatLng>()
    for (i in 0 until arr.length()) {
        val pair = arr.getJSONArray(i)
        list.add(LatLng(pair.getDouble(1), pair.getDouble(0)))
    }
    return list
}
