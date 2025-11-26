// MapScreen.kt
package com.example.mapsapp

import androidx.compose.foundation.layout.*
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import org.maplibre.android.annotations.Marker
import org.maplibre.android.annotations.MarkerOptions
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView

private const val STYLE_URL = "https://tiles.openfreemap.org/styles/liberty"

@Composable
fun MapScreen(viewModel: MapViewModel) {
    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            val mapView = rememberMapViewWithLifecycle()
            var mapLibreMap by remember { mutableStateOf<MapLibreMap?>(null) }
            var userMarker by remember { mutableStateOf<Marker?>(null) }

            // Ambil lokasi pengguna dari ViewModel
            val userLocation = viewModel.userLocation

            Box(modifier = Modifier.fillMaxSize()) {
                AndroidView(
                    factory = {
                        mapView.apply {
                            getMapAsync { map ->
                                if (mapLibreMap == null) {
                                    mapLibreMap = map

                                    map.setStyle(STYLE_URL) {
                                        val jakarta = LatLng(-6.175392, 106.827153)
                                        val cameraPosition = CameraPosition.Builder()
                                            .target(jakarta)
                                            .zoom(10.0)
                                            .build()
                                        map.cameraPosition = cameraPosition

                                        // Listener long click (tetap ada dari Tahap 2)
                                        map.addOnMapLongClickListener { latLng ->
                                            val options = MarkerOptions()
                                                .position(latLng)
                                                .title("Marker baru")
                                                .snippet("Dibuat dengan long click")

                                            map.addMarker(options)

                                            true
                                        }
                                    }
                                }
                            }
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )

                // Jika userLocation berubah, update marker lokasi pengguna
                LaunchedEffect(userLocation) {
                    val map = mapLibreMap ?: return@LaunchedEffect
                    val location = userLocation ?: return@LaunchedEffect

                    // Hapus marker lama jika ada
                    userMarker?.let { old ->
                        map.removeMarker(old)
                    }

                    val options = MarkerOptions()
                        .position(location)
                        .title("Lokasi Saya")
                        .snippet("Last known location dari FusedLocationProvider")

                    userMarker = map.addMarker(options)

                    map.animateCamera(
                        CameraUpdateFactory.newLatLngZoom(location, 14.0)
                    )
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FloatingActionButton(onClick = {
                        mapLibreMap?.animateCamera(CameraUpdateFactory.zoomIn())
                    }) {
                        Text("+")
                    }
                    FloatingActionButton(onClick = {
                        mapLibreMap?.animateCamera(CameraUpdateFactory.zoomOut())
                    }) {
                        Text("-")
                    }
                }
            }
        }
    }
}

@Composable
fun rememberMapViewWithLifecycle(): MapView {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle

    // MapView akan diingat selama Composable hidup
    val mapView = remember {
        MapView(context).apply {
            onCreate(null)
        }
    }

    // Sinkronkan lifecycle MapView dengan lifecycle Activity
    DisposableEffect(lifecycle, mapView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> mapView.onStart()
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                Lifecycle.Event.ON_STOP -> mapView.onStop()
                Lifecycle.Event.ON_DESTROY -> mapView.onDestroy()
                else -> Unit
            }
        }

        lifecycle.addObserver(observer)

        onDispose {
            lifecycle.removeObserver(observer)
            mapView.onDestroy()
        }
    }

    return mapView
}