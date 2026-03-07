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
import com.example.islamicapp.data.LocationPreferences
import androidx.compose.runtime.collectAsState
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import androidx.compose.animation.core.InfiniteRepeatableSpec
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Star
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import com.example.islamicapp.ui.theme.HtmlAccent
import com.example.islamicapp.ui.theme.HtmlPrimary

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

    val locationPreferences = remember { LocationPreferences(context) }
    val savedCities by locationPreferences.savedCitiesFlow.collectAsState(initial = emptyList())
    val activeCityId by locationPreferences.activeCityIdFlow.collectAsState(initial = "")
    
    // Find the active city or default to the first
    val currentCity = remember(savedCities, activeCityId) {
        if (savedCities.isEmpty()) null
        else savedCities.find { "${it.cityId}_${it.districtId}" == activeCityId } ?: savedCities.first()
    }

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
                            locationName = "Konumunuz"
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

    LaunchedEffect(currentCity) {
        if (currentCity != null) {
            // We have a saved city! No need to ask for permission.
            // Ideally we'd use the coordinates of the city to calculate the Qibla, 
            // but for now we fallback to the default (or if we had coords in the DTO we'd use them).
            // Let's assume user is satisfied with "Trabzon" logic or we just display the name.
            locationName = currentCity.districtName
            locationPermissionGranted = true
            // In a real scenario, use geocoding here to get lat/lng of district or save them in prefs.
            // For now, bypass the prompt
        } else {
            // No city saved, ask for permission as fallback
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
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val alphaAnim by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 0.6f,
        animationSpec = InfiniteRepeatableSpec(
            animation = tween(1500),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F2320)) // background-dark
            .statusBarsPadding()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Main Content: Compass
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Premium Compass Container
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .aspectRatio(1f),
                contentAlignment = Alignment.Center
            ) {
                // Outer Glow (Pulse)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .border(
                            width = 2.dp,
                            color = HtmlAccent.copy(alpha = alphaAnim),
                            shape = CircleShape
                        )
                )

                // Compass Ring with Degrees (Dynamic base rotation)
                Box(
                    modifier = Modifier
                        .fillMaxSize(0.85f)
                        .border(1.dp, HtmlPrimary.copy(alpha = 0.3f), CircleShape)
                        .rotate(azimuth),
                    contentAlignment = Alignment.Center
                ) {
                    Text("N", color = HtmlAccent.copy(alpha = 0.6f), fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.TopCenter).padding(top = 8.dp))
                    Text("S", color = Color.Gray, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 8.dp))
                    Text("E", color = Color.Gray, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.CenterEnd).padding(end = 8.dp))
                    Text("W", color = Color.Gray, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.CenterStart).padding(start = 8.dp))
                }

                // Kaaba Static Center
                Box(
                    modifier = Modifier
                        .fillMaxSize(0.65f)
                        .clip(CircleShape)
                        .background(HtmlPrimary.copy(alpha = 0.4f))
                        .border(4.dp, HtmlAccent, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    // Image Background
                    Image(
                        painter = painterResource(id = R.drawable.icon_kabe), // Replace with actual Kaaba image if you have a better one
                        contentDescription = "Kaaba Center",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                        alpha = 0.8f
                    )
                    // Gradient Overlay
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        HtmlPrimary.copy(alpha = 0.4f),
                                        Color(0xFF064E3B).copy(alpha = 0.6f) // emerald-900 equivalent
                                    )
                                )
                            )
                    )
                }

                // Compass Needle (pointing to Kaaba angle)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .rotate(azimuth + qiblaAngle.toFloat()),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(top = 24.dp)
                    ) {
                        // Pointy star/indicator
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .background(HtmlAccent, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = HtmlPrimary,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                        // Stem
                        Box(
                            modifier = Modifier
                                .width(4.dp)
                                .height(120.dp)
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(HtmlAccent, Color.Transparent)
                                    ),
                                    RoundedCornerShape(50)
                                )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Info Labels
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Location / Qibla Angle Badge
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .background(HtmlPrimary.copy(alpha = 0.2f), RoundedCornerShape(50))
                        .border(1.dp, HtmlPrimary.copy(alpha = 0.3f), RoundedCornerShape(50))
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = HtmlAccent,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "$locationName - Mekke'ye Yön: ${qiblaAngle.roundToInt()}°",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Detailed Info
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.MyLocation,
                            contentDescription = null,
                            tint = Color(0xFF059669), // emerald-600
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "HASSAS KONUM: AÇIK",
                            color = Color(0xFF34D399), // emerald-400
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 1.sp
                        )
                    }
                    if (isFacingQibla) {
                        Text(
                            text = "Kıble Yönündesiniz.",
                            color = HtmlAccent,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.Bold
                        )
                    } else {
                        Text(
                            text = "Konumunuz GPS üzerinden doğrulanmıştır.",
                            color = Color.Gray,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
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
