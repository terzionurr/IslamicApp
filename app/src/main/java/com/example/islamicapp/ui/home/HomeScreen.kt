package com.example.islamicapp.ui.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.islamicapp.data.SavedCityEntry
import com.example.islamicapp.data.remote.dto.IlceDto
import com.example.islamicapp.data.remote.dto.SehirDto
import com.example.islamicapp.data.remote.dto.VakitDto
import com.example.islamicapp.ui.calendar.CalendarScreen
import com.example.islamicapp.ui.components.IslamicPatternBackground
import com.example.islamicapp.ui.components.RamadanBottomNavigationBar
import com.example.islamicapp.ui.qibla.QiblaScreen
import com.example.islamicapp.ui.settings.SettingsScreen
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.islamicapp.ui.theme.DarkGreen
import com.example.islamicapp.ui.theme.DeepGreen
import com.example.islamicapp.ui.theme.GoldLight
import com.example.islamicapp.ui.theme.GoldPrimary

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier
) {
    var selectedNavIndex by remember { mutableIntStateOf(0) }
    var showSettings by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(DarkGreen, DeepGreen, DarkGreen)
                )
            )
    ) {
        Box(modifier = Modifier.weight(1f)) {
            IslamicPatternBackground()
            when {
                showSettings -> SettingsScreen(
                    modifier = Modifier.fillMaxSize(),
                    onNavigateBack = { showSettings = false }
                )
                selectedNavIndex == 0 -> DashboardContent(
                    modifier = Modifier.fillMaxSize(),
                    onSettingsClick = { showSettings = true },
                    viewModel = hiltViewModel()
                )
                selectedNavIndex == 1 -> QiblaScreen()
                selectedNavIndex == 2 -> CalendarScreen(
                    modifier = Modifier.fillMaxSize()
                )
                else -> Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "Yapım Aşamasında", color = Color.White)
                }
            }
        }
        if (!showSettings) {
            RamadanBottomNavigationBar(
                selectedIndex = selectedNavIndex,
                onItemSelected = { index -> selectedNavIndex = index }
            )
        }
    }
}

// @Preview
// @Composable
// fun HomeScreenPreview() {
//     HomeScreen()
// }



@Composable
fun DashboardContent(
    modifier: Modifier = Modifier,
    onSettingsClick: () -> Unit = {},
    viewModel: HomeViewModel = hiltViewModel()
) {
    val todayPrayer by viewModel.todayPrayer.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val countdown by viewModel.countdownState.collectAsState()
    val savedCities by viewModel.savedCities.collectAsState()
    val activeCity by viewModel.activeCity.collectAsState()
    val currentDateText by viewModel.currentDateText.collectAsStateWithLifecycle()
    val weatherTemperature by viewModel.weatherTemperature.collectAsStateWithLifecycle()
    
    var showAddDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier.verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = todayPrayer?.hicriTarihUzun ?: "Diyanet Vakitleri",
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 12.sp,
                    letterSpacing = 1.sp
                )
                Text(
                    text = currentDateText.ifEmpty { "Bugünün Vakitleri" },
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                weatherTemperature?.let { temp ->
                    Text(
                        text = temp,
                        color = GoldPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                }
                if (isLoading) {
                    CircularProgressIndicator(
                        color = GoldPrimary,
                        modifier = Modifier.size(24.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    IconButton(onClick = onSettingsClick) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Ayarlar",
                            tint = GoldPrimary
                        )
                    }
                }
            }
        }

        CityChipsRow(
            cities = savedCities,
            activeCity = activeCity,
            onCityClick = { viewModel.switchCity(it) },
            onAddClick = { showAddDialog = true }
        )

        if (showAddDialog) {
            AddCityDialog(
                viewModel = viewModel,
                onDismiss = { showAddDialog = false }
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(200.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    color = GoldPrimary.copy(alpha = 0.1f),
                    style = Stroke(width = 6.dp.toPx())
                )
                drawArc(
                    color = GoldPrimary,
                    startAngle = -90f,
                    sweepAngle = 360f * countdown.progressFraction,
                    useCenter = false,
                    style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
                )
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(16.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Notifications,
                    contentDescription = null,
                    tint = GoldPrimary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = countdown.label,
                    color = GoldPrimary,
                    fontSize = 9.sp,
                    letterSpacing = 1.sp
                )
                Text(
                    text = countdown.remainingTime,
                    color = GoldLight,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = countdown.subLabel,
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 10.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Ezan Vakitleri",
                color = GoldLight,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = todayPrayer?.miladiTarihUzun ?: "",
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 12.sp
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        PrayerTimesList(prayer = todayPrayer)

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun CityChipsRow(
    cities: List<SavedCityEntry>,
    activeCity: SavedCityEntry?,
    onCityClick: (SavedCityEntry) -> Unit,
    onAddClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        cities.forEach { city ->
            val isActive = activeCity?.districtId == city.districtId
            val label = if (city.isCurrentLocation) "${city.cityName} (konumunuz)" else city.cityName
            
            Button(
                onClick = { onCityClick(city) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isActive) GoldPrimary else DarkGreen.copy(alpha = 0.5f)
                ),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(50)
            ) {
                if (city.isCurrentLocation) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = if (isActive) DarkGreen else GoldPrimary,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                }
                Text(
                    text = label,
                    color = if (isActive) DarkGreen else Color.White,
                    fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
                    fontSize = 13.sp
                )
            }
        }

        // Add Button
        IconButton(
            onClick = onAddClick,
            modifier = Modifier
                .size(40.dp)
                .background(GoldPrimary.copy(alpha = 0.2f), RoundedCornerShape(50))
                .border(1.dp, GoldPrimary.copy(alpha = 0.5f), RoundedCornerShape(50))
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Şehir Ekle",
                tint = GoldPrimary,
                modifier = Modifier.size(20.dp)
            )
        }
        
        Spacer(modifier = Modifier.width(16.dp))
    }
}

@Composable
private fun AddCityDialog(
    viewModel: HomeViewModel,
    onDismiss: () -> Unit
) {
    val cities by viewModel.cities.collectAsState()
    val districts by viewModel.districts.collectAsState()
    val selectedCity by viewModel.selectedCity.collectAsState()
    val selectedDistrict by viewModel.selectedDistrict.collectAsState()

    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(DarkGreen, RoundedCornerShape(24.dp))
                .border(1.dp, GoldPrimary.copy(alpha = 0.3f), RoundedCornerShape(24.dp))
                .padding(24.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Şehir Ekle",
                    color = GoldLight,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(24.dp))

                // City Select
                var showCityMenu by remember { mutableStateOf(false) }
                Box(modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = { showCityMenu = true },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1B3A25)),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(selectedCity?.sehirAdi ?: "Şehir Seç", color = Color.White)
                    }
                    DropdownMenu(
                        expanded = showCityMenu,
                        onDismissRequest = { showCityMenu = false },
                        modifier = Modifier.heightIn(max = 250.dp).background(Color(0xFF0D2B1A))
                    ) {
                        cities.forEach { city ->
                            DropdownMenuItem(
                                text = { Text(city.sehirAdi, color = Color.White) },
                                onClick = {
                                    viewModel.selectCity(city)
                                    showCityMenu = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // District Select
                var showDistrictMenu by remember { mutableStateOf(false) }
                Box(modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = { if (districts.isNotEmpty()) showDistrictMenu = true },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1B3A25)),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        enabled = districts.isNotEmpty()
                    ) {
                        Text(selectedDistrict?.ilceAdi ?: "İlçe Seç", color = Color.White)
                    }
                    DropdownMenu(
                        expanded = showDistrictMenu,
                        onDismissRequest = { showDistrictMenu = false },
                        modifier = Modifier.heightIn(max = 250.dp).background(Color(0xFF0D2B1A))
                    ) {
                        districts.forEach { district ->
                            DropdownMenuItem(
                                text = { Text(district.ilceAdi, color = Color.White) },
                                onClick = {
                                    viewModel.selectDistrict(district)
                                    showDistrictMenu = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                        modifier = Modifier.weight(1f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.3f))
                    ) {
                        Text("İptal", color = Color.White)
                    }
                    Button(
                        onClick = {
                            viewModel.addSelectedCity()
                            onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary),
                        modifier = Modifier.weight(1f),
                        enabled = selectedCity != null && selectedDistrict != null
                    ) {
                        Text("Ekle", color = DarkGreen, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun PrayerTimesList(prayer: VakitDto?) {
    val times = if (prayer != null) {
        listOf(
            "İmsak" to prayer.imsak,
            "Güneş" to prayer.gunes,
            "Öğle" to prayer.ogle,
            "İkindi" to prayer.ikindi,
            "Akşam" to prayer.aksam,
            "Yatsı" to prayer.yatsi
        )
    } else {
        listOf(
            "İmsak" to "--:--",
            "Güneş" to "--:--",
            "Öğle" to "--:--",
            "İkindi" to "--:--",
            "Akşam" to "--:--",
            "Yatsı" to "--:--"
        )
    }
    times.forEach { (name, time) ->
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 3.dp)
                .border(
                    width = 1.dp,
                    color = GoldPrimary.copy(alpha = 0.3f),
                    shape = RoundedCornerShape(12.dp)
                )
                .background(
                    color = DarkGreen.copy(alpha = 0.3f),
                    shape = RoundedCornerShape(12.dp)
                )
                .padding(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.DateRange,
                        contentDescription = null,
                        tint = GoldPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            text = name,
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (name == "İmsak") "Sahur Sonu" else if (name == "Akşam") "İftar Vakti" else "Namaz Vakti",
                            color = Color.White.copy(alpha = 0.5f),
                            fontSize = 12.sp
                        )
                    }
                }
                Text(
                    text = time,
                    color = GoldLight,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
