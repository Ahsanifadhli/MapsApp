package com.example.mapsapp


import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import org.maplibre.android.geometry.LatLng

class MapViewModel : ViewModel() {

    // Menyimpan lokasi pengguna terakhir (null jika belum ada)
    var userLocation: LatLng? by mutableStateOf(null)
        private set

    fun updateUserLocation(location: LatLng) {
        userLocation = location
    }
}