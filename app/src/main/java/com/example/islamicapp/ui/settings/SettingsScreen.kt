package com.example.islamicapp.ui.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddLocationAlt
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.TextButton
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.islamicapp.R
import com.example.islamicapp.data.NotificationPreferences
import com.example.islamicapp.data.SavedCityEntry
import com.example.islamicapp.ui.theme.DarkGreen
import com.example.islamicapp.ui.theme.DeepGreen
import com.example.islamicapp.ui.theme.GoldAccent
import com.example.islamicapp.ui.theme.GoldPrimary
import com.example.islamicapp.ui.components.WheelTimePicker

// Colors mapping to HTML theme
private val PrimaryColor = Color(0xFF004C40)
private val AccentColor = Color(0xFFD4AF37)
private val CardDarkColor = Color(0xFF162E2A)
private val BackgroundDark = Color(0xFF0F2320)
private val BorderColor = PrimaryColor.copy(alpha = 0.2f)

@Composable
fun SettingsScreen(
    onNavigateBack: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val savedSettings by viewModel.settings.collectAsStateWithLifecycle()
    val savedCities by viewModel.savedCities.collectAsStateWithLifecycle()
    var showAddCityDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = BackgroundDark,
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.systemBars),
        topBar = {
            SettingsHeader(onNavigateBack = onNavigateBack)
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(bottom = 100.dp) // padding for bottom nav
        ) {
            Spacer(modifier = Modifier.height(24.dp))
            
            // Section: Bildirim ve Alarmlar
            SectionTitle(title = "Bildirim ve Alarmlar")
            SettingsNotificationsSection(
                settings = savedSettings,
                onSettingsChanged = { viewModel.saveSettings(it) }
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Section: Şehir Yönetimi
            SectionTitle(title = "Şehir Yönetimi")
            SettingsCitySection(
                savedCities = savedCities,
                onRemoveCity = { viewModel.removeCity(it) },
                onAddCityClick = { showAddCityDialog = true }
            )
        }
        
        if (showAddCityDialog) {
            SettingsAddCityDialog(
                viewModel = viewModel,
                onDismiss = { showAddCityDialog = false }
            )
        }
    }
}

@Composable
fun SettingsHeader(onNavigateBack: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(PrimaryColor)
            .border(width = 1.dp, color = PrimaryColor.copy(alpha = 0.2f))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .clickable(onClick = onNavigateBack),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Geri Dön",
                tint = Color.White
            )
        }
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = "Ayarlar",
            color = Color.White,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.5).sp
        )
    }
}

@Composable
fun SectionTitle(title: String) {
    Text(
        text = title.uppercase(),
        color = AccentColor,
        fontSize = 14.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.sp,
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
    )
}

@Composable
fun SettingsNotificationsSection(
    settings: NotificationPreferences.NotificationSettings,
    onSettingsChanged: (NotificationPreferences.NotificationSettings) -> Unit
) {
    Column(
        modifier = Modifier.padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        PrayerNotificationRow(
            title = "İmsak",
            icon = Icons.Default.WbTwilight, 
            alarm = settings.imsak,
            onAlarmChange = { onSettingsChanged(settings.copy(imsak = it)) }
        )

        PrayerNotificationRow(
            title = "Güneş",
            icon = Icons.Default.WbSunny,
            alarm = settings.gunes,
            onAlarmChange = { onSettingsChanged(settings.copy(gunes = it)) }
        )

        PrayerNotificationRow(
            title = "Öğle",
            icon = Icons.Default.WbSunny,
            alarm = settings.ogle,
            onAlarmChange = { onSettingsChanged(settings.copy(ogle = it)) }
        )

        PrayerNotificationRow(
            title = "İkindi",
            icon = Icons.Default.WbSunny,
            alarm = settings.ikindi,
            onAlarmChange = { onSettingsChanged(settings.copy(ikindi = it)) }
        )

        PrayerNotificationRow(
            title = "Akşam",
            icon = Icons.Default.NightsStay,
            alarm = settings.aksam,
            onAlarmChange = { onSettingsChanged(settings.copy(aksam = it)) }
        )

        PrayerNotificationRow(
            title = "Yatsı",
            icon = Icons.Default.NightsStay,
            alarm = settings.yatsi,
            onAlarmChange = { onSettingsChanged(settings.copy(yatsi = it)) }
        )
    }
}

@Composable
fun PrayerNotificationRow(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    alarm: NotificationPreferences.PrayerAlarm,
    onAlarmChange: (NotificationPreferences.PrayerAlarm) -> Unit
) {
    var isExpanded by remember { mutableStateOf(false) }

    // Auto-expand if enabled
    LaunchedEffect(alarm.isEnabled) {
        if (alarm.isEnabled) isExpanded = true
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(CardDarkColor)
            .border(
                1.dp, 
                if (isExpanded) GoldAccent.copy(alpha = 0.3f) else BorderColor, 
                RoundedCornerShape(16.dp)
            )
            .clickable { isExpanded = !isExpanded }
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(PrimaryColor.copy(alpha = 0.2f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = icon, contentDescription = title, tint = GoldAccent, modifier = Modifier.size(20.dp))
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(text = title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    if (!isExpanded) {
                        Text(
                            text = if (alarm.isEnabled) (if (alarm.reminderMinutes == 0) "Ezan Vakti" else "${alarm.reminderMinutes} dk kala") else "Kapalı",
                            color = if (alarm.isEnabled) GoldAccent.copy(alpha = 0.8f) else Color.White.copy(alpha = 0.4f),
                            fontSize = 12.sp
                        )
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                androidx.compose.material3.Switch(
                    checked = alarm.isEnabled,
                    onCheckedChange = { onAlarmChange(alarm.copy(isEnabled = it)) },
                    colors = androidx.compose.material3.SwitchDefaults.colors(
                        checkedThumbColor = GoldAccent,
                        checkedTrackColor = PrimaryColor,
                        uncheckedThumbColor = Color.White.copy(alpha = 0.4f),
                        uncheckedTrackColor = BackgroundDark
                    )
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.3f)
                )
            }
        }

        AnimatedVisibility(
            visible = isExpanded,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Column {
                Spacer(modifier = Modifier.height(20.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(BorderColor)
                )
                Spacer(modifier = Modifier.height(20.dp))

                // Wheel Picker Section
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "Hatırlatma Süresi", fontSize = 14.sp, color = Color.White.copy(alpha = 0.7f))
                        Text(
                            text = if (alarm.reminderMinutes == 0) "Ezan Vakti" else "${alarm.reminderMinutes} dk kala",
                            fontSize = 14.sp,
                            color = GoldAccent,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    WheelTimePicker(
                        currentMinutes = alarm.reminderMinutes,
                        onMinutesChanged = { onAlarmChange(alarm.copy(reminderMinutes = it)) },
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Sound Toggle Section
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White.copy(alpha = 0.05f))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (alarm.isSilent) Icons.Default.NotificationsOff else Icons.Default.NotificationsActive,
                            contentDescription = null,
                            tint = if (alarm.isSilent) Color.White.copy(alpha = 0.4f) else GoldAccent,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = if (alarm.isSilent) "Sessiz" else "Sesli Bildirim",
                            color = Color.White,
                            fontSize = 14.sp
                        )
                    }
                    androidx.compose.material3.Switch(
                        checked = !alarm.isSilent,
                        onCheckedChange = { onAlarmChange(alarm.copy(isSilent = !it)) },
                        colors = androidx.compose.material3.SwitchDefaults.colors(
                            checkedThumbColor = GoldAccent,
                            checkedTrackColor = PrimaryColor.copy(alpha = 0.5f)
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun SettingsCitySection(
    savedCities: List<SavedCityEntry>,
    onRemoveCity: (String) -> Unit,
    onAddCityClick: () -> Unit
) {
    Column(
        modifier = Modifier.padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        savedCities.forEach { city ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(CardDarkColor)
                    .border(1.dp, BorderColor, RoundedCornerShape(16.dp))
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(GoldAccent.copy(alpha = 0.1f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = GoldAccent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            text = city.cityName,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Text(
                            text = city.districtName,
                            color = Color.White.copy(alpha = 0.5f),
                            fontSize = 13.sp
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color.Red.copy(alpha = 0.1f))
                        .clickable { onRemoveCity(city.districtId) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = "Sil",
                        tint = Color(0xFFF87171),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // Add City Button with Premium Design
        Button(
            onClick = onAddCityClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .shadow(12.dp, RoundedCornerShape(12.dp), spotColor = GoldPrimary.copy(alpha = 0.2f)),
            colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(
                imageVector = Icons.Default.AddLocationAlt,
                contentDescription = null,
                tint = PrimaryColor,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "YENİ ŞEHİR EKLE",
                color = PrimaryColor,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 15.sp,
                letterSpacing = 1.sp
            )
        }
    }
}


@Composable
private fun SettingsAddCityDialog(
    viewModel: SettingsViewModel,
    onDismiss: () -> Unit
) {
    val cities by viewModel.cities.collectAsState()
    val districts by viewModel.districts.collectAsState()
    val selectedCity by viewModel.selectedCity.collectAsState()
    val selectedDistrict by viewModel.selectedDistrict.collectAsState()

    androidx.compose.ui.window.Dialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .clip(RoundedCornerShape(28.dp))
                .background(BackgroundDark)
                .border(1.dp, GoldAccent.copy(alpha = 0.2f), RoundedCornerShape(28.dp))
                .padding(24.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                // Header
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(GoldAccent.copy(alpha = 0.1f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = Icons.Default.AddLocationAlt, contentDescription = null, tint = GoldAccent)
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Yeni Şehir Ekle",
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "Namaz vakitlerini takip etmek istediğiniz şehri seçin.",
                    color = Color.White.copy(alpha = 0.5f),
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 8.dp, bottom = 24.dp)
                )

                // Selectors
                CityDropdownField(
                    label = "Şehir",
                    selectedText = selectedCity?.sehirAdi ?: "Şehir Seçin",
                    items = cities.map { it.sehirAdi },
                    onItemSelected = { name -> 
                        cities.find { it.sehirAdi == name }?.let { viewModel.selectCity(it) }
                    }
                )

                Spacer(modifier = Modifier.height(16.dp))

                CityDropdownField(
                    label = "İlçe",
                    selectedText = selectedDistrict?.ilceAdi ?: "İlçe Seçin",
                    items = districts.map { it.ilceAdi },
                    enabled = districts.isNotEmpty(),
                    onItemSelected = { name ->
                        districts.find { it.ilceAdi == name }?.let { viewModel.selectDistrict(it) }
                    }
                )

                Spacer(modifier = Modifier.height(32.dp))

                // Actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("İPTAL", color = Color.White.copy(alpha = 0.5f), fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = {
                            viewModel.addCity()
                            onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary),
                        modifier = Modifier.weight(1.5f).height(54.dp),
                        shape = RoundedCornerShape(12.dp),
                        enabled = selectedCity != null && selectedDistrict != null
                    ) {
                        Text("ŞEHRİ EKLE", color = PrimaryColor, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}

@Composable
private fun CityDropdownField(
    label: String,
    selectedText: String,
    items: List<String>,
    onItemSelected: (String) -> Unit,
    enabled: Boolean = true
) {
    var expanded by remember { mutableStateOf(false) }

    Column {
        Text(
            text = label,
            color = GoldAccent.copy(alpha = 0.7f),
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 4.dp, bottom = 6.dp)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color.White.copy(alpha = 0.05f))
                .border(1.dp, if (expanded) GoldAccent.copy(alpha = 0.4f) else Color.Transparent, RoundedCornerShape(12.dp))
                .clickable(enabled = enabled) { expanded = true }
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = selectedText,
                    color = if (selectedText.contains("Seç")) Color.White.copy(alpha = 0.3f) else Color.White,
                    fontSize = 15.sp
                )
                Icon(
                    imageVector = Icons.Default.ExpandMore,
                    contentDescription = null,
                    tint = if (enabled) GoldAccent else Color.White.copy(alpha = 0.1f)
                )
            }

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier
                    .fillMaxWidth(0.8f)
                    .heightIn(max = 300.dp)
                    .background(CardDarkColor)
                    .border(1.dp, BorderColor, RoundedCornerShape(8.dp))
            ) {
                items.forEach { item ->
                    DropdownMenuItem(
                        text = { Text(item, color = Color.White, fontSize = 14.sp) },
                        onClick = {
                            onItemSelected(item)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}
