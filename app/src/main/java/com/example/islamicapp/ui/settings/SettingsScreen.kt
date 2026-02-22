package com.example.islamicapp.ui.settings

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.islamicapp.data.NotificationPreferences
import com.example.islamicapp.ui.theme.DarkGreen
import com.example.islamicapp.ui.theme.DeepGreen
import com.example.islamicapp.ui.theme.GoldPrimary
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.text.style.TextOverflow
import com.example.islamicapp.data.SavedCityEntry

private val CardBackground = Color(0xFF0D2B1A)
private val CardBorder = Color(0xFF2A5A35)
private val SectionTitle = Color(0xFFB8A040)
private val LabelColor = Color(0xFFDDDDDD)

private val reminderTimeOptions: List<Pair<Int, String>> = listOf(
    15 to "15 dk",
    30 to "30 dk",
    45 to "45 dk",
    60 to "1 sa",
    90 to "1 sa 30",
    120 to "2 sa",
    180 to "3 sa"
)



@Composable
fun SettingsScreen(
    onNavigateBack: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val savedSettings by viewModel.settings.collectAsStateWithLifecycle()
    val savedCities by viewModel.savedCities.collectAsStateWithLifecycle()
    var showAddCityDialog by remember { mutableStateOf(false) }

    SettingsContent(
        savedSettings = savedSettings,
        savedCities = savedCities,
        onNavigateBack = onNavigateBack,
        onSave = { viewModel.saveSettings(it) },
        onRemoveCity = { viewModel.removeCity(it) },
        onAddCityClick = { showAddCityDialog = true },
        modifier = modifier
    )

    if (showAddCityDialog) {
        SettingsAddCityDialog(
            viewModel = viewModel,
            onDismiss = { showAddCityDialog = false }
        )
    }
}

@Composable
fun SettingsContent(
    savedSettings: NotificationPreferences.NotificationSettings,
    savedCities: List<SavedCityEntry>,
    onNavigateBack: () -> Unit,
    onSave: (NotificationPreferences.NotificationSettings) -> Unit,
    onRemoveCity: (String) -> Unit,
    onAddCityClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isIftarEnabled by remember(savedSettings.isIftarEnabled) { mutableStateOf(savedSettings.isIftarEnabled) }
    var isSahurEnabled by remember(savedSettings.isSahurEnabled) { mutableStateOf(savedSettings.isSahurEnabled) }
    var selectedMinutes by remember(savedSettings.reminderMinutes) { mutableStateOf(savedSettings.reminderMinutes) }
    var isSilent by remember(savedSettings.isSilent) { mutableStateOf(savedSettings.isSilent) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(DarkGreen, DeepGreen, DarkGreen)))
            .statusBarsPadding()
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        TopBar(
            onNavigateBack = onNavigateBack,
            onSave = {
                onSave(
                    NotificationPreferences.NotificationSettings(
                        isIftarEnabled = isIftarEnabled,
                        isSahurEnabled = isSahurEnabled,
                        reminderMinutes = selectedMinutes,
                        isSilent = isSilent,
                        iftarTime = savedSettings.iftarTime,
                        sahurTime = savedSettings.sahurTime
                    )
                )
            }
        )
        Spacer(modifier = Modifier.height(24.dp))
        
        SectionHeader(title = "ŞEHİRLERİM")
        Spacer(modifier = Modifier.height(12.dp))
        ManageCitiesCard(
            cities = savedCities,
            onRemove = onRemoveCity,
            onAddClick = onAddCityClick
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        SectionHeader(title = "BİLDİRİM SESİ")
        Spacer(modifier = Modifier.height(12.dp))
        SoundSelectionCard(
            isSilent = isSilent,
            onSilentChanged = { isSilent = it }
        )
        Spacer(modifier = Modifier.height(24.dp))
        SectionHeader(title = "AKTİF HATIRLATICLAR")
        Spacer(modifier = Modifier.height(12.dp))
        MealToggleRow(
            isIftarEnabled = isIftarEnabled,
            isSahurEnabled = isSahurEnabled,
            onIftarToggle = { isIftarEnabled = it },
            onSahurToggle = { isSahurEnabled = it }
        )
        Spacer(modifier = Modifier.height(12.dp))
        SectionHeader(title = "NE KADAR ÖNCE")
        Spacer(modifier = Modifier.height(12.dp))
        ReminderTimeRow(
            options = reminderTimeOptions,
            selectedMinutes = selectedMinutes,
            onTimeSelected = { selectedMinutes = it }
        )
        Spacer(modifier = Modifier.height(32.dp))
        ReminderInfoCard(
            isIftarEnabled = isIftarEnabled,
            isSahurEnabled = isSahurEnabled,
            selectedMinutes = selectedMinutes,
            isSilent = isSilent,
            iftarTime = savedSettings.iftarTime,
            sahurTime = savedSettings.sahurTime
        )
        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
private fun TopBar(onNavigateBack: () -> Unit, onSave: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onNavigateBack) {
            Icon(
                imageVector = Icons.Default.ArrowBack,
                contentDescription = "Geri",
                tint = GoldPrimary
            )
        }
        Text(
            text = "Bildirim Ayarları",
            color = GoldPrimary,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp
        )
        Button(
            onClick = onSave,
            colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary),
            shape = RoundedCornerShape(50)
        ) {
            Text(
                text = "KAYDET",
                color = DarkGreen,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 14.sp,
                letterSpacing = 1.sp
            )
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        color = SectionTitle,
        fontSize = 13.sp,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = 2.sp,
        modifier = Modifier.padding(horizontal = 20.dp)
    )
}

@Composable
private fun SoundSelectionCard(
    isSilent: Boolean,
    onSilentChanged: (Boolean) -> Unit
) {
    SettingsCard {
        listOf(
            false to "🔔  Ezan Sesi",
            true to "🔕  Sessiz"
        ).forEach { (silent, label) ->
            val isSelected = isSilent == silent
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
                    .clickable { onSilentChanged(silent) },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioCircle(isSelected = isSelected, onClick = { onSilentChanged(silent) })
                    Spacer(modifier = Modifier.size(12.dp))
                    Text(text = label, color = LabelColor, fontSize = 15.sp)
                }
                if (isSelected) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = GoldPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun MealToggleRow(
    isIftarEnabled: Boolean,
    isSahurEnabled: Boolean,
    onIftarToggle: (Boolean) -> Unit,
    onSahurToggle: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        listOf(
            Triple(isIftarEnabled, "İftar", onIftarToggle),
            Triple(isSahurEnabled, "Sahur", onSahurToggle)
        ).forEach { (isEnabled, label, onToggle) ->
            Button(
                onClick = { onToggle(!isEnabled) },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isEnabled) GoldPrimary else Color(0xFF1B3A25)
                )
            ) {
                Text(
                    text = if (isEnabled) "✓  $label" else label,
                    color = if (isEnabled) DarkGreen else LabelColor,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp
                )
            }
        }
    }
}

@Composable
private fun ReminderTimeRow(
    options: List<Pair<Int, String>>,
    selectedMinutes: Int,
    onTimeSelected: (Int) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        options.forEach { (minutes, label) ->
            val isSelected = selectedMinutes == minutes
            Button(
                onClick = { onTimeSelected(minutes) },
                modifier = Modifier.height(50.dp),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isSelected) GoldPrimary else Color(0xFF1B3A25)
                )
            ) {
                Text(
                    text = label,
                    color = if (isSelected) DarkGreen else LabelColor,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp
                )
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
    }
}

@Composable
private fun ReminderInfoCard(
    isIftarEnabled: Boolean,
    isSahurEnabled: Boolean,
    selectedMinutes: Int,
    isSilent: Boolean,
    iftarTime: String,
    sahurTime: String
) {
    val timeLabel = reminderTimeOptions.firstOrNull { it.first == selectedMinutes }?.second ?: "$selectedMinutes dk"
    val soundLabel = if (isSilent) "Sessiz bildirim" else "Ezan sesli bildirim"
    SettingsCard {
        Text(
            text = "Özet",
            color = GoldPrimary,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            letterSpacing = 1.sp
        )
        Spacer(modifier = Modifier.height(8.dp))
        if (isIftarEnabled) {
            InfoRow(label = "İftar", value = "Saat $iftarTime'den $timeLabel önce • $soundLabel")
        }
        if (isSahurEnabled) {
            InfoRow(label = "Sahur", value = "Saat $sahurTime'den $timeLabel önce • $soundLabel")
        }
        if (!isIftarEnabled && !isSahurEnabled) {
            Text(text = "Hiçbir hatırlatıcı aktif değil.", color = LabelColor.copy(alpha = 0.6f), fontSize = 13.sp)
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(text = "$label:", color = GoldPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        Text(text = value, color = LabelColor.copy(alpha = 0.85f), fontSize = 13.sp)
    }
}

@Composable
private fun RadioCircle(isSelected: Boolean, onClick: () -> Unit) {
    val borderColor = if (isSelected) GoldPrimary else LabelColor.copy(alpha = 0.4f)
    val fillColor = if (isSelected) GoldPrimary else Color.Transparent
    Box(
        modifier = Modifier
            .size(22.dp)
            .border(2.dp, borderColor, RoundedCornerShape(50))
            .background(Color.Transparent, RoundedCornerShape(50))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        if (isSelected) {
            Box(
                modifier = Modifier
                    .size(11.dp)
                    .background(fillColor, RoundedCornerShape(50))
            )
        }
    }
}

@Composable
private fun SettingsCard(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .border(1.dp, CardBorder, RoundedCornerShape(16.dp))
            .background(CardBackground, RoundedCornerShape(16.dp))
            .padding(20.dp)
    ) {
        Column { content() }
    }
}

@Composable
private fun ManageCitiesCard(
    cities: List<SavedCityEntry>,
    onRemove: (String) -> Unit,
    onAddClick: () -> Unit
) {
    SettingsCard {
        if (cities.isEmpty()) {
            Text(
                text = "Henüz şehir eklenmemiş.",
                color = LabelColor.copy(alpha = 0.5f),
                fontSize = 14.sp,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        } else {
            cities.forEach { city ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = city.cityName,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Text(
                            text = city.districtName,
                            color = LabelColor.copy(alpha = 0.7f),
                            fontSize = 12.sp
                        )
                    }
                    IconButton(onClick = { onRemove(city.districtId) }) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Sil",
                            tint = Color.Red.copy(alpha = 0.7f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                if (city != cities.last()) {
                    Spacer(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(CardBorder.copy(alpha = 0.3f))
                    )
                }
            }
        }
        
        Spacer(modifier = Modifier.height(12.dp))
        
        Button(
            onClick = onAddClick,
            colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary.copy(alpha = 0.1f)),
            modifier = Modifier.fillMaxWidth(),
            border = androidx.compose.foundation.BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.4f)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(imageVector = Icons.Default.Add, contentDescription = null, tint = GoldPrimary, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = "Yeni Şehir Ekle", color = GoldPrimary, fontWeight = FontWeight.Bold)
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
                    color = GoldPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(20.dp))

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

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                        modifier = Modifier.weight(1f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.2f))
                    ) {
                        Text("İptal", color = Color.White)
                    }
                    Button(
                        onClick = {
                            viewModel.addCity()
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

@Preview(
    showBackground = true,
    showSystemUi = true,
    device = "spec:width=393dp,height=851dp,dpi=420"
)
@Composable
fun SettingsScreenPreview() {
    com.example.islamicapp.ui.theme.IslamicAppTheme {
        SettingsContent(
            savedSettings = NotificationPreferences.NotificationSettings(
                iftarTime = "18:45",
                sahurTime = "05:12"
            ),
            savedCities = listOf(
                SavedCityEntry("1", "İstanbul", "1", "Üsküdar"),
                SavedCityEntry("2", "Ankara", "2", "Çankaya")
            ),
            onNavigateBack = {},
            onSave = {},
            onRemoveCity = {},
            onAddCityClick = {}
        )
    }
}
