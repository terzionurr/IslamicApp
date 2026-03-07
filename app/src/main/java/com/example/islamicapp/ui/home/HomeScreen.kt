package com.example.islamicapp.ui.home

import android.os.Build
import androidx.annotation.RequiresApi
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.draw.shadow
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.NightsStay
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.outlined.WbTwilight
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.outlined.Schedule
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
import androidx.compose.runtime.saveable.rememberSaveable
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
import com.example.islamicapp.data.remote.dto.AyahDto
import com.example.islamicapp.ui.dualar.DualarScreen
import com.example.islamicapp.ui.calendar.CalendarScreen
import com.example.islamicapp.ui.components.IslamicPatternBackground
import com.example.islamicapp.ui.components.RamadanBottomNavigationBar
import com.example.islamicapp.ui.qibla.QiblaScreen
import com.example.islamicapp.ui.quran.QuranScreen
import com.example.islamicapp.ui.settings.SettingsScreen
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.islamicapp.ui.components.CitySelectionDialog
import com.example.islamicapp.ui.theme.DarkGreen
import com.example.islamicapp.ui.theme.HtmlBackgroundDark
import com.example.islamicapp.ui.theme.HtmlPrimary
import com.example.islamicapp.ui.theme.HtmlSurfaceDark
import com.example.islamicapp.ui.theme.HtmlAccent
import com.example.islamicapp.ui.theme.GoldAccent
import com.example.islamicapp.ui.theme.GoldLight
import com.example.islamicapp.ui.theme.GoldPrimary

data class PrayerRowItem(
    val name: String,
    val time: String,
    val icon: ImageVector
)

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    onNavigateToSurah: (Int, String) -> Unit = { _, _ -> },
    onNavigateToJuz: (Int) -> Unit = {}
) {
    var selectedNavIndex by rememberSaveable { mutableIntStateOf(0) }
    var previousNavIndex by rememberSaveable { mutableIntStateOf(0) }
    var showSettings by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(color = HtmlBackgroundDark)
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
                selectedNavIndex == 1 -> DualarScreen(
                    onNavigateBack = { selectedNavIndex = previousNavIndex }
                )
                selectedNavIndex == 2 -> QuranScreen(
                    onNavigateBack = { selectedNavIndex = previousNavIndex },
                    onNavigateToSurah = onNavigateToSurah,
                    onNavigateToJuz = onNavigateToJuz
                )
                selectedNavIndex == 3 -> QiblaScreen()
                selectedNavIndex == 4 -> CalendarScreen(
                    modifier = Modifier.fillMaxSize(),
                    onNavigateBack = { selectedNavIndex = previousNavIndex }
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
                onItemSelected = { index -> 
                    if (selectedNavIndex != index) {
                        previousNavIndex = selectedNavIndex
                        selectedNavIndex = index 
                    }
                }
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
    val ayah by viewModel.ayahState.collectAsStateWithLifecycle()
    
    var showAddDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier.verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header Area
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .background(Color.White.copy(alpha = 0.1f), RoundedCornerShape(20.dp))
                    .clickable { showAddDialog = true }
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = GoldAccent,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                // User requirement: Get city directly not "Istanbul"
                Text(
                    text = activeCity?.cityName ?: "Konum Seç",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.5).sp
                )
                Spacer(modifier = Modifier.width(2.dp))
                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.5f),
                    modifier = Modifier.size(20.dp)
                )
            }
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                weatherTemperature?.let { temp ->
                    if (temp.isNotEmpty()) {
                        Text(
                            text = temp,
                            color = GoldAccent,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(end = 12.dp)
                        )
                    }
                }
                if (isLoading) {
                    CircularProgressIndicator(
                        color = GoldAccent,
                        modifier = Modifier.size(24.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    IconButton(
                        onClick = onSettingsClick,
                        modifier = Modifier
                            .background(Color.White.copy(alpha = 0.1f), RoundedCornerShape(50))
                            .size(40.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Ayarlar",
                            tint = Color.White
                        )
                    }
                }
            }
        }

        if (showAddDialog) {
            val cities by viewModel.cities.collectAsState()
            val districts by viewModel.districts.collectAsState()
            val selectedCity by viewModel.selectedCity.collectAsState()
            val selectedDistrict by viewModel.selectedDistrict.collectAsState()

            CitySelectionDialog(
                cities = cities,
                districts = districts,
                selectedCity = selectedCity,
                selectedDistrict = selectedDistrict,
                onCitySelected = { viewModel.selectCity(it) },
                onDistrictSelected = { viewModel.selectDistrict(it) },
                onAddClicked = { viewModel.addSelectedCity() },
                onDismiss = { showAddDialog = false }
            )
        }
        
        // Horizontal Saved Cities Selector (if more than 1)
        if (savedCities.size > 1) {
            CityChipsRow(
                cities = savedCities,
                activeCity = activeCity,
                onCityClick = { viewModel.switchCity(it) },
                onAddClick = { showAddDialog = true }
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        // Hero Card (Sıradaki Vakit)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .background(HtmlPrimary, RoundedCornerShape(20.dp))
                .shadow(16.dp, RoundedCornerShape(20.dp)) // Added shadow
        ) {
            // Blurred Accent Circle Background
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .offset(x = 32.dp, y = (-32).dp),
                contentAlignment = Alignment.TopEnd
            ) {
                Canvas(modifier = Modifier.size(150.dp)) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                HtmlAccent.copy(alpha = 0.1f),
                                Color.Transparent
                            )
                        )
                    )
                }
            }
            
            Column(
                modifier = Modifier.padding(24.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.Schedule,
                        contentDescription = null,
                        tint = HtmlAccent,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        // Extracting actual value from countdown using Sublabel hack or logic
                        // Depending on state structure. State sublabel has "Sahur: 05:12". We can just show Next Prayer.
                        text = "Sıradaki Vakit: " + countdown.label.substringBefore(" KALAN").replaceFirstChar { if (it.isLowerCase()) it.titlecase(java.util.Locale.getDefault()) else it.toString() },
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    text = countdown.remainingTime,
                    color = Color.White,
                    fontSize = 44.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-1).sp
                )
                
                Text(
                    text = "Bir sonraki vakte kalan süre",
                    color = Color.White.copy(alpha = 0.5f),
                    fontSize = 14.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Bugünkü Vakitler",
                color = GoldPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = todayPrayer?.miladiTarihKisa ?: "",
                color = Color.White.copy(alpha = 0.5f),
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        PrayerTimesList(prayer = todayPrayer, countdownLabel = countdown.label)

        Spacer(modifier = Modifier.height(24.dp))
        
        // Günün Ayeti
        AyahCard(ayah = ayah)

        Spacer(modifier = Modifier.height(32.dp))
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
private fun AyahCard(ayah: AyahDto?) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .background(HtmlSurfaceDark, RoundedCornerShape(16.dp))
            .border(1.dp, HtmlPrimary.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Text(
            text = "Günün Ayeti",
            color = HtmlPrimary,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        if(ayah != null) {
             Text(
                 text = "\"${ayah.text}\"",
                 color = Color.White.copy(alpha = 0.8f),
                 fontSize = 14.sp,
                 fontWeight = FontWeight.Medium,
                 lineHeight = 20.sp
             )
             Spacer(modifier = Modifier.height(8.dp))
             Text(
                 text = "— ${ayah.surah.name} (${ayah.surah.number}:${ayah.numberInSurah})",
                 color = Color.White.copy(alpha = 0.5f),
                 fontSize = 12.sp,
                 modifier = Modifier.align(Alignment.End)
             )
        } else {
             CircularProgressIndicator(
                 color = GoldAccent,
                 modifier = Modifier.size(20.dp).align(Alignment.CenterHorizontally),
                 strokeWidth = 2.dp
             )
        }
    }
}

@Composable
private fun PrayerTimesList(prayer: VakitDto?, countdownLabel: String) {
    val times = if (prayer != null) {
        listOf(
            PrayerRowItem("İmsak", prayer.imsak, Icons.Outlined.NightsStay),
            PrayerRowItem("Güneş", prayer.gunes, Icons.Outlined.WbTwilight),
            PrayerRowItem("Öğle", prayer.ogle, Icons.Outlined.WbSunny),
            PrayerRowItem("İkindi", prayer.ikindi, Icons.Default.WbSunny),
            PrayerRowItem("Akşam", prayer.aksam, Icons.Outlined.Bedtime),
            PrayerRowItem("Yatsı", prayer.yatsi, Icons.Outlined.DarkMode)
        )
    } else {
        listOf(
            PrayerRowItem("İmsak", "--:--", Icons.Outlined.NightsStay),
            PrayerRowItem("Güneş", "--:--", Icons.Outlined.WbTwilight),
            PrayerRowItem("Öğle", "--:--", Icons.Outlined.WbSunny),
            PrayerRowItem("İkindi", "--:--", Icons.Default.WbSunny),
            PrayerRowItem("Akşam", "--:--", Icons.Outlined.Bedtime),
            PrayerRowItem("Yatsı", "--:--", Icons.Outlined.DarkMode)
        )
    }
    
    val currentNextLabel = countdownLabel.substringBefore(" KALAN").replaceFirstChar { if (it.isLowerCase()) it.titlecase(java.util.Locale.getDefault()) else it.toString() }
    
    Column(
        modifier = Modifier.padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        for (item in times) {
            val name = item.name
            val time = item.time
            val icon = item.icon
            
            // In the HTML: prayer-active class highlights the NEXT/ACTIVE prayer. 
            // The HTML logic focuses on matching "İkindi". Since our logic computes "currentNextLabel": 
            // E.g if target is Imsak, subLabel shows SAHURA KALAN -> "Sahura" != "İmsak". So let's map it roughly.
            
            // Map label back to prayer name roughly for highlight
            val mappedLabel = when(currentNextLabel) {
                 "Sahura" -> "İmsak"
                 "İftara" -> "Akşam"
                 else -> currentNextLabel
            }
            // For now, if exact match or if currentNextLabel isn't just generic
            val isActive = name == mappedLabel

            val bgActive = HtmlPrimary.copy(alpha = 0.2f)
            val bgInactive = HtmlSurfaceDark
            
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = if (isActive) bgActive else bgInactive,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .border(
                        width = 1.dp,
                        color = if (isActive) HtmlAccent.copy(alpha = 0.3f) else HtmlPrimary.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(12.dp)
                    )
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Small icon rounded bg
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(
                                color = if (isActive) HtmlAccent.copy(alpha = 0.2f) else HtmlPrimary.copy(alpha = 0.1f),
                                shape = RoundedCornerShape(50)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = if (isActive) HtmlAccent else Color.White.copy(alpha = 0.7f),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(
                        text = name,
                        color = if (isActive) HtmlAccent else Color.White,
                        fontSize = 16.sp,
                        fontWeight = if (isActive) FontWeight.Bold else FontWeight.SemiBold
                    )
                }
                Text(
                    text = time,
                    color = if (isActive) HtmlAccent else Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                )
            }
        }
    }
}
