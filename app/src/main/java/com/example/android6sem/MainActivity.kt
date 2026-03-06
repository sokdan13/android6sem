package com.example.android6sem

import android.Manifest
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import com.google.android.gms.location.*
import com.google.android.gms.tasks.CancellationTokenSource
import java.util.*

class MainActivity : ComponentActivity() {

    private lateinit var fusedClient: FusedLocationProviderClient

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        fusedClient = LocationServices.getFusedLocationProviderClient(this)

        setContent {

            var address by remember { mutableStateOf("") }
            var coords by remember { mutableStateOf("") }
            var loading by remember { mutableStateOf(false) }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {

                if (loading) {
                    CircularProgressIndicator()
                    Spacer(Modifier.height(20.dp))
                }

                Text(
                    text = address,
                    style = MaterialTheme.typography.headlineSmall
                )

                Spacer(Modifier.height(10.dp))

                Text(coords)

                Spacer(Modifier.height(30.dp))

                Button(onClick = {

                    if (!hasPermission()) {
                        ActivityCompat.requestPermissions(
                            this@MainActivity,
                            arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            ),
                            100
                        )
                        return@Button
                    }

                    loading = true
                    address = "Получаем координаты..."

                    getLocation { lat, lng ->

                        coords = "lat: %.5f  lng: %.5f".format(lat, lng)

                        getAddress(lat, lng) { result ->
                            loading = false
                            address = result
                        }
                    }

                }) {
                    Text("Получить мой адрес")
                }
            }
        }
    }

    private fun hasPermission(): Boolean {

        return ActivityCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun getLocation(callback: (Double, Double) -> Unit) {

        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        val token = CancellationTokenSource()

        fusedClient.getCurrentLocation(
            Priority.PRIORITY_HIGH_ACCURACY,
            token.token
        ).addOnSuccessListener { location ->

            if (location != null) {
                callback(location.latitude, location.longitude)
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private fun getAddress(
        lat: Double,
        lng: Double,
        callback: (String) -> Unit
    ) {

        val geocoder = Geocoder(this, Locale.getDefault())

        geocoder.getFromLocation(
            lat,
            lng,
            1,
            object : Geocoder.GeocodeListener {

                override fun onGeocode(addresses: MutableList<Address>) {

                    if (addresses.isNotEmpty()) {

                        val a = addresses[0]

                        val text =
                            "${a.thoroughfare ?: ""} ${a.subThoroughfare ?: ""}\n" +
                                    "${a.locality ?: ""}\n" +
                                    "${a.countryName ?: ""}"

                        callback(text)

                    } else {
                        callback("Адрес не найден")
                    }
                }

                override fun onError(errorMessage: String?) {
                    callback("Ошибка геокодирования")
                }
            }
        )
    }
}