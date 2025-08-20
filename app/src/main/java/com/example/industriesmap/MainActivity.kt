package com.example.industriesmap

import android.Manifest
import android.content.Context
import android.location.Location
import android.location.LocationManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import kotlin.math.*
import org.osmdroid.config.Configuration
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker


data class Industry(
    val name: String,
    val location: GeoPoint,
    val wasteType: String,
    val pricePerKg: Double,
    val additionalInfo: String = "Contact industry for more details"
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Configuration.getInstance()
            .load(applicationContext, androidx.preference.PreferenceManager.getDefaultSharedPreferences(applicationContext))

        setContent {
            MainScreen()
        }
    }
}

// Distance in km
fun calculateDistance(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
    val radius = 6371.0
    val dLat = Math.toRadians(lat2 - lat1)
    val dLon = Math.toRadians(lon2 - lon1)
    val a = sin(dLat / 2).pow(2.0) +
            cos(Math.toRadians(lat1)) *
            cos(Math.toRadians(lat2)) *
            sin(dLon / 2).pow(2.0)
    val c = 2 * atan2(sqrt(a), sqrt(1 - a))
    return radius * c
}

@Composable
fun MainScreen() {
    val context = LocalContext.current
    var hasLocationPermission by remember { mutableStateOf(false) }

    val locationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> hasLocationPermission = granted }

    LaunchedEffect(Unit) { locationLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION) }

    val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    var userLocation by remember { mutableStateOf<Location?>(null) }

    // Get location continuously
    LaunchedEffect(hasLocationPermission) {
        if (hasLocationPermission) {
            try {
                val gpsLocation = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                val networkLocation = locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
                userLocation = gpsLocation ?: networkLocation

                locationManager.requestLocationUpdates(
                    LocationManager.GPS_PROVIDER,
                    5000L,
                    5f
                ) { location -> userLocation = location }

            } catch (_: SecurityException) {}
        }
    }

    val industries = remember {
        listOf(
            Industry("Haryana BioFuel", GeoPoint(28.7041, 77.1025), "Crop Residue", 5.0),
            Industry("Green Fertilizers", GeoPoint(29.0588, 76.0856), "Organic Waste", 8.5),
            Industry("EcoBio Energy", GeoPoint(28.9330, 76.8489), "Crop Residue", 6.0),
            Industry("AgriCompost Pvt Ltd", GeoPoint(29.3913, 76.9780), "Organic Waste", 7.0),
            Industry("Biodigest Solutions", GeoPoint(28.6692, 77.4538), "Animal & Crop Waste", 5.5),
            Industry("Green AgriFuel", GeoPoint(29.3269, 76.2833), "Crop Residue", 6.5),
            Industry("Organic Energy Co.", GeoPoint(28.8950, 76.6061), "Bagasse & Crop Waste", 7.5),
            Industry("Farm2Energy", GeoPoint(28.7041, 76.8789), "Agricultural Residue", 5.0),
            Industry("Compost & Bio Fertilizers Ltd", GeoPoint(29.9696, 76.8210), "Organic Waste", 8.0),
            Industry("AgriWaste Solutions", GeoPoint(28.9045, 77.0476), "Crop Residue & Husk", 6.0)
        )
    }

    var selectedIndustry by remember { mutableStateOf<Industry?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        if (!hasLocationPermission) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Location permission is required to show nearby industries.", color = MaterialTheme.colorScheme.error)
            }
        } else {
            // Map container
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.6f)
                    .background(Color.LightGray)
            ) {
                MapViewComposable(userLocation, industries) { clickedIndustry ->
                    selectedIndustry = clickedIndustry
                }
            }

            // Bottom list + selected card
            Column(
                modifier = Modifier
                    .weight(0.4f)
                    .fillMaxWidth()
                    .background(Color(0xFFF5F5F5))
                    .padding(8.dp)
            ) {
                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(industries) { industry ->
                        val isSelected = selectedIndustry == industry
                        Text(
                            industry.name,
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(if (isSelected) Color(0xFFE0F7FA) else Color.Transparent)
                                .clickable { selectedIndustry = industry }
                                .padding(12.dp),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
                selectedIndustry?.let { industry ->
                    IndustryDetailCard(industry, userLocation)
                }
            }
        }
    }
}

@Composable
fun IndustryDetailCard(industry: Industry, userLocation: Location?, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        elevation = CardDefaults.cardElevation(8.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(industry.name, style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(4.dp))
            Text("Waste Type: ${industry.wasteType}", style = MaterialTheme.typography.bodyMedium)
            Text("Price per kg: ₹${industry.pricePerKg}", style = MaterialTheme.typography.bodyMedium)

            val distance = userLocation?.let {
                calculateDistance(it.latitude, it.longitude, industry.location.latitude, industry.location.longitude)
                    .roundToInt()
            }
            Text(
                text = distance?.let { "Distance: $it km" } ?: "Distance: Calculating...",
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text("Additional Info: ${industry.additionalInfo}", style = MaterialTheme.typography.bodySmall)

            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = {
                    android.widget.Toast.makeText(context, "Request sent to ${industry.name}", android.widget.Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Send Request")
            }
        }
    }
}

@Composable
fun MapViewComposable(userLocation: Location?, industries: List<Industry>, onMarkerClick: (Industry) -> Unit) {
    val context = LocalContext.current
    AndroidView(
        factory = {
            MapView(context).apply {
                setTileSource(org.osmdroid.tileprovider.tilesource.TileSourceFactory.MAPNIK)
                setMultiTouchControls(true)
                controller.setZoom(8.0)

                val mapView = this

                // Center map based on average of markers + user
                val avgLat = ((userLocation?.latitude ?: 0.0) + industries.map { it.location.latitude }.average()) / 2
                val avgLon = ((userLocation?.longitude ?: 0.0) + industries.map { it.location.longitude }.average()) / 2
                controller.setCenter(GeoPoint(avgLat, avgLon))

                // Get default marker and tint it red
                val defaultMarker = ContextCompat.getDrawable(context, org.osmdroid.library.R.drawable.marker_default)
                defaultMarker?.setTint(Color.Red.hashCode())

                // User marker
                userLocation?.let { loc ->
                    Marker(mapView).apply {
                        position = GeoPoint(loc.latitude, loc.longitude)
                        title = "You are here"
                        icon = defaultMarker
                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                        mapView.overlays.add(this)
                    }
                }

                // Industry markers
                industries.forEach { industry ->
                    Marker(mapView).apply {
                        position = industry.location
                        title = industry.name
                        icon = defaultMarker
                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                        setOnMarkerClickListener { marker, _ ->
                            onMarkerClick(industries.first { it.name == marker.title })
                            mapView.controller.animateTo(industry.location)
                            mapView.controller.setZoom(12.0)
                            true
                        }
                        mapView.overlays.add(this)
                    }
                }
            }
        },
        modifier = Modifier.fillMaxSize()
    )
}
