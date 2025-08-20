//package com.example.industriesmap
//
//import android.view.ViewGroup
//import androidx.compose.foundation.layout.*
//import androidx.compose.material3.Button
//import androidx.compose.material3.OutlinedTextField
//import androidx.compose.material3.Text
//import androidx.compose.runtime.*
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.platform.LocalContext
//import androidx.compose.ui.tooling.preview.Preview
//import androidx.compose.ui.unit.dp
//import androidx.compose.ui.viewinterop.AndroidView
//import org.maplibre.android.geometry.LatLng as MLLatLng
//
//
//import org.maplibre.android.geometry.LatLng
//
//
//import org.maplibre.android.maps.MapView
//import org.maplibre.android.maps.Style
//import org.maplibre.android.camera.CameraUpdateFactory
//
//import org.maplibre.android.annotations.MarkerOptions
//
//
//
//@Preview(showBackground = true, widthDp = 360, heightDp = 640)
//@Composable
//fun PreviewLoca() {
//    Loca(
//        userLocation = LatLng(28.6139, 77.2090),
//        industries = listOf(
//            LatLng(28.7, 77.2),
//            LatLng(28.6, 77.3)
//        )
//    )
//}
//
//@Composable
//fun Loca(
//    modifier: Modifier = Modifier,
//    userLocation: LatLng,
//    industries: List<LatLng>
//) {
//    val context = LocalContext.current
//
//    // Manual input state
//    var lat by remember { mutableStateOf("") }
//    var lng by remember { mutableStateOf("") }
//
//    // Remember MapView across recompositions
//    val mapView = remember {
//        MapView(context).apply {
//            layoutParams = ViewGroup.LayoutParams(
//                ViewGroup.LayoutParams.MATCH_PARENT,
//                ViewGroup.LayoutParams.MATCH_PARENT
//            )
//            onCreate(null)
//        }
//    }
//
//    // Initialize map style & initial camera once
//    LaunchedEffect(Unit) {
//        mapView.getMapAsync { map ->
//            map.setStyle("https://demotiles.maplibre.org/style.json") {
//                // move camera to user
//                val target = MLLatLng(userLocation.latitude, userLocation.longitude)
//                map.animateCamera(CameraUpdateFactory.newLatLngZoom(target, 11.0))
//
//                // add user marker
//                map.addMarker(
//                    MarkerOptions()
//                        .position(target)
//                        .title("You are here")
//                )
//            }
//        }
//    }
//
//    // Update markers & camera when userLocation changes
//    LaunchedEffect(userLocation) {
//        mapView.getMapAsync { map ->
//            val target = MLLatLng(userLocation.latitude, userLocation.longitude)
//            map.animateCamera(CameraUpdateFactory.newLatLngZoom(target, 11.0))
//
//            // Re-add (simple approach) a user marker
//            map.addMarker(
//                MarkerOptions()
//                    .position(target)
//                    .title("You are here")
//            )
//        }
//    }
//
//    // Add industry markers (once)
//    LaunchedEffect(industries) {
//        mapView.getMapAsync { map ->
//            industries.forEachIndexed { idx, it ->
//                map.addMarker(
//                    MarkerOptions()
//                        .position(MLLatLng(it.latitude, it.longitude))
//                        .title("Industry ${idx + 1}")
//                        .snippet("Accepts agro-waste")
//                )
//            }
//        }
//    }
//
//    // Compute nearest industry and zoom (optional, looks pro)
//    LaunchedEffect(userLocation, industries) {
//        if (industries.isNotEmpty()) {
//            val nearest = industries.minByOrNull { haversineKm(userLocation, it) }
//            if (nearest != null) {
//                mapView.getMapAsync { map ->
//                    map.animateCamera(
//                        CameraUpdateFactory.newLatLngZoom(
//                            MLLatLng(nearest.latitude, nearest.longitude),
//                            12.0
//                        )
//                    )
//                }
//            }
//        }
//    }
//
//    Column(modifier = modifier.fillMaxSize()) {
//        // Map
//        AndroidView(
//            factory = { mapView },
//            modifier = Modifier
//                .weight(1f)
//                .fillMaxWidth(),
//            update = { /* no-op; we drive via side-effects above */ }
//        )
//
//        // Manual jump to lat/lng
//        Row(modifier = Modifier.padding(8.dp)) {
//            OutlinedTextField(
//                value = lat,
//                onValueChange = { lat = it },
//                label = { Text("Latitude") },
//                modifier = Modifier.weight(1f).padding(4.dp)
//            )
//            OutlinedTextField(
//                value = lng,
//                onValueChange = { lng = it },
//                label = { Text("Longitude") },
//                modifier = Modifier.weight(1f).padding(4.dp)
//            )
//            Button(
//                onClick = {
//                    val dLat = lat.toDoubleOrNull()
//                    val dLng = lng.toDoubleOrNull()
//                    if (dLat != null && dLng != null) {
//                        mapView.getMapAsync { map ->
//                            val target = MLLatLng(dLat, dLng)
//                            map.animateCamera(CameraUpdateFactory.newLatLngZoom(target, 12.0))
//                            map.addMarker(MarkerOptions().position(target).title("Pinned"))
//                        }
//                    }
//                },
//                modifier = Modifier.padding(4.dp)
//            ) { Text("Go") }
//        }
//    }
//
//    // Forward MapView lifecycle to avoid leaks
//    DisposableEffect(Unit) {
//        mapView.onStart()
//        mapView.onResume()
//        onDispose {
//            mapView.onPause()
//            mapView.onStop()
//            mapView.onDestroy()
//            mapView.onLowMemory()
//        }
//    }
//}
//
///** Simple Haversine distance in KM between two LatLngs */
//private fun haversineKm(a: LatLng, b: LatLng): Double {
//    val R = 6371.0
//    val dLat = Math.toRadians(b.latitude - a.latitude)
//    val dLon = Math.toRadians(b.longitude - a.longitude)
//    val lat1 = Math.toRadians(a.latitude)
//    val lat2 = Math.toRadians(b.latitude)
//    val sinDlat = kotlin.math.sin(dLat / 2)
//    val sinDlon = kotlin.math.sin(dLon / 2)
//    val h = sinDlat * sinDlat + kotlin.math.cos(lat1) * kotlin.math.cos(lat2) * sinDlon * sinDlon
//    return 2 * R * kotlin.math.asin(kotlin.math.sqrt(h))
//}
