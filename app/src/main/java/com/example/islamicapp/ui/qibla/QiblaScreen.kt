package com.example.islamicapp.ui.qibla

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.location.Location
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.islamicapp.R
import com.example.islamicapp.ui.theme.GoldPrimary
import com.example.islamicapp.ui.theme.IslamicGreen
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun QiblaScreen() {
    val context = LocalContext.current
    var azimuth by remember { mutableFloatStateOf(0f) }

    // State for Qibla Angle and User Location Name
    var qiblaAngle by remember { mutableDoubleStateOf(160.0) } // Default to Trabzon approx
    var locationName by remember { mutableStateOf("Konum Alınıyor...") }
    var locationPermissionGranted by remember { mutableStateOf(false) }

    // FusedLocationProviderClient
    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }

    // Permission Launcher
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        locationPermissionGranted = isGranted
        if (isGranted) {
            // Permission granted, fetch location
            try {
                fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
                    .addOnSuccessListener { location: Location? ->
                        location?.let {
                            qiblaAngle = calculateQiblaAngle(it.latitude, it.longitude)
                            locationName = "Konumunuz" // Or reverse geocode if needed
                        } ?: run {
                            locationName = "Konum Bulunamadı"
                        }
                    }
            } catch (e: SecurityException) {
                // Should not happen if permission is checked
            }
        } else {
            locationName = "Konum İzni Yok"
        }
    }

    LaunchedEffect(Unit) {
        if (ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            locationPermissionGranted = true
            fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
                .addOnSuccessListener { location: Location? ->
                    location?.let {
                        qiblaAngle = calculateQiblaAngle(it.latitude, it.longitude)
                        locationName = "Mevcut Konum"
                    }
                }
        } else {
            permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    // Sensor Logic
    DisposableEffect(Unit) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val rotationSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)

        val sensorEventListener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                event?.let {
                    if (it.sensor.type == Sensor.TYPE_ROTATION_VECTOR) {
                        val rotationMatrix = FloatArray(9)
                        SensorManager.getRotationMatrixFromVector(rotationMatrix, it.values)

                        val orientationAngles = FloatArray(3)
                        SensorManager.getOrientation(rotationMatrix, orientationAngles)

                        val degree = Math.toDegrees(orientationAngles[0].toDouble()).toFloat()
                        azimuth = (degree + 360) % 360
                    }
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }

        rotationSensor?.let {
            sensorManager.registerListener(sensorEventListener, it, SensorManager.SENSOR_DELAY_UI)
        }

        onDispose {
            sensorManager.unregisterListener(sensorEventListener)
        }
    }

    val animatedAzimuth by animateFloatAsState(
        targetValue = -azimuth,
        animationSpec = tween(durationMillis = 300),
        label = "compassRotation"
    )

    QiblaContent(
        azimuth = animatedAzimuth,
        qiblaAngle = qiblaAngle,
        locationName = locationName,
        isFacingQibla = run {
            val diff = Math.abs(azimuth - qiblaAngle) % 360
            diff < 5 || diff > 355
        }
    )
}

@Composable
private fun QiblaContent(
    azimuth: Float,
    qiblaAngle: Double,
    locationName: String,
    isFacingQibla: Boolean
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(IslamicGreen),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(top = 48.dp)
        ) {
            Text(
                text = "Kıble Yönü",
                color = GoldPrimary,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.headlineMedium
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = locationName,
                    color = GoldPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = "Location",
                    tint = GoldPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(300.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.icon_kible),
                contentDescription = "Canlı Kıble Pusulası",
                modifier = Modifier
                    .size(250.dp)
                    .rotate(azimuth)
            )
            Box(
                modifier = Modifier
                    .size(250.dp)
                    .rotate(azimuth + qiblaAngle.toFloat()),
                contentAlignment = Alignment.TopCenter
            ) {
                Image(
                    painter = painterResource(id = R.drawable.icon_kabe),
                    contentDescription = "Gerçek Kabe Yönü",
                    modifier = Modifier
                        .size(40.dp)
                        .padding(top = 10.dp)
                )
            }
        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(bottom = 32.dp)
        ) {
            Text(
                text = "Mekke'ye Yön: ${qiblaAngle.roundToInt()}°",
                color = GoldPrimary,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            if (isFacingQibla) {
                Text(
                    text = "Kıble Yönündesiniz",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

// Qibla Calculation Helper
private fun calculateQiblaAngle(latitude: Double, longitude: Double): Double {
    val kaabaLat = 21.422487
    val kaabaLon = 39.826206

    val phiK = Math.toRadians(kaabaLat)
    val lambdaK = Math.toRadians(kaabaLon)
    val phi = Math.toRadians(latitude)
    val lambda = Math.toRadians(longitude)

    val y = sin(lambdaK - lambda)
    val x = cos(phi) * kotlin.math.tan(phiK) - sin(phi) * cos(lambdaK - lambda)
    
    var qibla = Math.toDegrees(atan2(y, x))
    qibla = (qibla + 360) % 360
    return qibla
}

@Preview(
    showBackground = true,
    showSystemUi = true,
    device = "spec:width=393dp,height=851dp,dpi=420"
)
@Composable
fun QiblaScreenPreview() {
    QiblaContent(
        azimuth = 0f,
        qiblaAngle = 160.0,
        locationName = "Trabzon",
        isFacingQibla = false
    )
}
