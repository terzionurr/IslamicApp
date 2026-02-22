package com.example.islamicapp.ui.onboarding

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.islamicapp.R
import com.example.islamicapp.ui.components.IslamicPatternBackground
import com.example.islamicapp.ui.components.RamadanBottomNavigationBar
import com.example.islamicapp.ui.theme.DarkGreen
import com.example.islamicapp.ui.theme.DeepGreen
import com.example.islamicapp.ui.theme.GoldAccent
import com.example.islamicapp.ui.theme.GoldLight
import com.example.islamicapp.ui.theme.GoldPrimary
import kotlinx.coroutines.launch
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.Manifest
import android.os.Build
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import android.content.pm.PackageManager

// ── Sabitler ────────────────────────────────────────────────────────
private const val TOTAL_PAGE_COUNT = 3
private const val LAST_PAGE_INDEX = TOTAL_PAGE_COUNT - 1
private const val SHIMMER_DURATION_MILLIS = 2000



@Composable
fun OnboardingScreen(
    onCompleted: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pagerState = rememberPagerState(pageCount = { TOTAL_PAGE_COUNT })
    val coroutineScope = rememberCoroutineScope()
    val onboardingViewModel: OnboardingViewModel = hiltViewModel()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(DarkGreen, DeepGreen, DarkGreen)
                )
            )
    ) {
        IslamicPatternBackground()
        
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Top Bar Area
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 48.dp, start = 16.dp, end = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (pagerState.currentPage > 0) {
                    IconButton(
                        onClick = {
                            coroutineScope.launch {
                                pagerState.animateScrollToPage(pagerState.currentPage - 1)
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Geri",
                            tint = GoldPrimary
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.size(48.dp)) // Placeholder to keep alignment
                }
                
                if (pagerState.currentPage == 1) {
                    Text(
                        text = "Konum Ayarları",
                        color = GoldPrimary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.size(48.dp)) // Balance the back button
                } else if (pagerState.currentPage == 2) {
                     Text(
                        text = "Bildirimler",
                        color = GoldPrimary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.size(48.dp))
                }
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                userScrollEnabled = false // Disable swipe to enforce buttons? Or keep enabled? Let's keep enabled for now.
            ) { page: Int ->
                when (page) {
                    0 -> OnboardingPageOne(
                        onNext = {
                            coroutineScope.launch {
                                try {
                                    pagerState.animateScrollToPage(1)
                                } catch (e: Exception) {
                                    e.printStackTrace()
                                }
                            }
                        },
                        onSkip = onCompleted
                    )
                    1 -> OnboardingPageTwo(
                        viewModel = onboardingViewModel,
                        onNext = {
                            coroutineScope.launch {
                                pagerState.animateScrollToPage(2)
                            }
                        },
                        onSkip = onCompleted
                    )
                    2 -> OnboardingPageThree(
                        onCompleted = onCompleted
                    )
                }
            }
            
            // Page Indicator (Only show on page 0 if we want to mimic the first design, 
            // but for consistency let's show it or hide it based on layout. 
            // The new design for page 2/3 doesn't explicitly show it, but it's good UX.
            // However, the user said "remove nav bar". 
            // I'll keep the indicator for Page 1, but maybe hide for 2 & 3 if they have different layouts?
            // Page 2 design doesn't show dots. Let's hide it for 2 & 3 as requested "bunun altındaki navigation bar olmasına gerek yok"

        }
    }
}

// ── Sayfa 1: Ramazan Hoş Geldiniz ──────────────────────────────────────
@Composable
private fun OnboardingPageOne(
    onNext: () -> Unit,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(24.dp))
        RamadanHeroCard(
            modifier = Modifier
                .fillMaxWidth()
                .height(320.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        RamadanBadge()
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "MÜBAREK",
            color = GoldAccent,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = 4.sp
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Ramazan Ayına\nHoş Geldiniz",
            color = GoldPrimary,
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            lineHeight = 40.sp
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Namaz vakitleri, kıble yönü ve konuma özel iftar\nsaatleri ile maneviyatınızı canlı tutun.",
            color = Color.White.copy(alpha = 0.7f),
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
            lineHeight = 22.sp
        )
        Spacer(modifier = Modifier.weight(1f)) // Push buttons to bottom
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(
                onClick = onSkip
            ) {
                Text(
                    text = "Atla",
                    color = Color.White.copy(alpha = 0.6f),
                    fontSize = 16.sp
                )
            }
            
            Button(
                onClick = onNext,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = GoldPrimary,
                    contentColor = DarkGreen
                )
            ) {
                Text(
                    text = "Sonraki",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        
        PageIndicator(
            totalPages = 4,
            currentPage = 0,
            modifier = Modifier.padding(bottom = 32.dp)
        )
    }
}

// ── Sayfa 2: Konum Seçimi ──────────────────────────────────────────────
@Composable
private fun OnboardingPageTwo(
    viewModel: OnboardingViewModel,
    onNext: () -> Unit,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cities by viewModel.cities.collectAsState()
    val districts by viewModel.districts.collectAsState()
    val selectedCity by viewModel.selectedCity.collectAsState()
    val selectedDistrict by viewModel.selectedDistrict.collectAsState()
    
    var isManualSelection by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Hero Image / Map Area
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .clip(RoundedCornerShape(20.dp))
                .border(
                    width = 1.dp,
                    color = GoldPrimary.copy(alpha = 0.3f),
                    shape = RoundedCornerShape(20.dp)
                )
                .background(
                    color = DarkGreen.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(20.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
             Image(
                 painter = painterResource(id = R.drawable.konummm),
                 contentDescription = "Dünya Haritası",
                 modifier = Modifier.fillMaxSize(),
                 contentScale = ContentScale.Fit,
                 alignment = Alignment.Center 
             )
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Text(
            text = "Namaz Vakitleri İçin\nKonum Seçimi",
            color = GoldPrimary,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            lineHeight = 32.sp
        )
        
        Spacer(modifier = Modifier.height(12.dp))
        
        Text(
            text = "Vakitleri doğru hesaplayabilmek için\nlütfen bir şehir seçin.",
            color = Color.White.copy(alpha = 0.7f),
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
            lineHeight = 22.sp
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        if (!isManualSelection) {
            Button(
                onClick = { 
                    // Konum izni mantığı burada tetiklenebilir.
                    // Şimdilik kullanıcıyı manuel seçime yönlendiriyoruz eğer izin vermezse.
                    isManualSelection = true 
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(28.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                contentPadding = PaddingValues()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = listOf(GoldPrimary, GoldLight, GoldPrimary)
                            ),
                            shape = RoundedCornerShape(28.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.LocationOn, contentDescription = null, tint = DarkGreen)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "Mevcut Konumu Kullan", color = DarkGreen, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            OutlinedButton(
                onClick = { isManualSelection = true },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(28.dp),
                border = BorderStroke(1.dp, GoldPrimary),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = GoldPrimary)
            ) {
                Icon(imageVector = Icons.Default.Search, contentDescription = null, tint = GoldPrimary)
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "Manuel Şehir Seç", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        } else {
            // Manuel Seçim Alanı
            Column(modifier = Modifier.fillMaxWidth()) {
                var showCityMenu by remember { mutableStateOf(false) }
                Box(modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = { showCityMenu = true },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1B3A25)),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.3f))
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(selectedCity?.sehirAdi ?: "Şehir Seçin", color = Color.White)
                            Icon(Icons.Default.KeyboardArrowDown, null, tint = GoldPrimary)
                        }
                    }
                    DropdownMenu(
                        expanded = showCityMenu,
                        onDismissRequest = { showCityMenu = false },
                        modifier = Modifier.fillMaxWidth(0.8f).heightIn(max = 250.dp).background(DarkGreen)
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
                        border = BorderStroke(1.dp, if (districts.isNotEmpty()) GoldPrimary.copy(alpha = 0.3f) else Color.White.copy(alpha = 0.1f)),
                        enabled = districts.isNotEmpty()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(selectedDistrict?.ilceAdi ?: "İlçe Seçin", color = if (districts.isNotEmpty()) Color.White else Color.White.copy(alpha = 0.3f))
                            Icon(Icons.Default.KeyboardArrowDown, null, tint = if (districts.isNotEmpty()) GoldPrimary else Color.White.copy(alpha = 0.3f))
                        }
                    }
                    DropdownMenu(
                        expanded = showDistrictMenu,
                        onDismissRequest = { showDistrictMenu = false },
                        modifier = Modifier.fillMaxWidth(0.8f).heightIn(max = 250.dp).background(DarkGreen)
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
                
                if (isManualSelection) {
                    TextButton(
                        onClick = { isManualSelection = false },
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Text("Vazgeç", color = Color.White.copy(alpha = 0.5f))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // Navigation Row (Sadece şehir seçilmişse aktif)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val isNextEnabled = selectedCity != null && selectedDistrict != null
            
            Button(
                onClick = { 
                    viewModel.saveLocationAndComplete { onNext() }
                },
                enabled = isNextEnabled,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = GoldPrimary,
                    contentColor = DarkGreen,
                    disabledContainerColor = Color.White.copy(alpha = 0.1f),
                    disabledContentColor = Color.White.copy(alpha = 0.3f)
                )
            ) {
                Text(
                    text = "Sonraki",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        
        PageIndicator(
            totalPages = TOTAL_PAGE_COUNT,
            currentPage = 1,
            modifier = Modifier.padding(bottom = 32.dp)
        )
    }
}

// ── Sayfa 3: Bildirimleri Etkinleştir ──────────────────────────────────
@Composable
private fun OnboardingPageThree(
    onCompleted: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ ->
        onCompleted()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
         // Hero Image / Notifications
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp)
                .border(
                    width = 1.dp,
                    color = GoldPrimary.copy(alpha = 0.3f),
                    shape = RoundedCornerShape(20.dp)
                )
                .background(
                    color = DarkGreen.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(20.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
             Icon(
                 imageVector = Icons.Default.Notifications,
                 contentDescription = "Bildirimler",
                 tint = GoldPrimary,
                 modifier = Modifier.size(100.dp)
             )
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        
        Text(
            text = "Vakitleri Kaçırmayın",
            color = GoldPrimary,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = "Ezan vakitlerinde, iftarda ve sahurda\nbildirim almak için izin verin.",
            color = Color.White.copy(alpha = 0.7f),
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
            lineHeight = 22.sp
        )
        
        Spacer(modifier = Modifier.weight(1f))
        
        Button(
            onClick = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    val isGranted = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.POST_NOTIFICATIONS
                    ) == PackageManager.PERMISSION_GRANTED
                    
                    if (isGranted) {
                        onCompleted()
                    } else {
                        permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                } else {
                    onCompleted()
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(28.dp),
             colors = ButtonDefaults.buttonColors(
                containerColor = Color.Transparent
            ),
             contentPadding = PaddingValues()
        ) {
             Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(GoldPrimary, GoldLight, GoldPrimary)
                        ),
                        shape = RoundedCornerShape(28.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                 Text(
                    text = "Bildirimleri Aç",
                    color = DarkGreen,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        TextButton(onClick = onCompleted) {
             Text(
                text = "Şimdi Değil",
                color = Color.White.copy(alpha = 0.5f),
                fontSize = 16.sp
            )
        }
        
        PageIndicator(
            totalPages = TOTAL_PAGE_COUNT,
            currentPage = 2,
            modifier = Modifier.padding(bottom = 32.dp)
        )
        
         Spacer(modifier = Modifier.height(32.dp))
    }
}

// ── Sayfa 4: Dashboard Önizleme ─────────────────────────────────────────
@Composable
private fun OnboardingPageFour(
    onCompleted: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        // Reuse DashboardContent from HomeScreen
        // We import it from com.example.islamicapp.ui.home.DashboardContent
        com.example.islamicapp.ui.home.DashboardContent(
            modifier = Modifier.fillMaxSize()
        )

        // Bottom Navigation Bar (Visual Only)
        RamadanBottomNavigationBar(
            selectedIndex = 0,
            onItemSelected = { onCompleted() }, // Click any item to finish
            modifier = Modifier.align(Alignment.BottomCenter)
        )

        PageIndicator(
            totalPages = 4,
            currentPage = 3,
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 80.dp)
        )
    }
}

// ── Hero Card (Sayfa 1 Kullanıyor) ──────────────────────────────────────
@Composable
private fun RamadanHeroCard(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .border(
                width = 1.5.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        GoldPrimary.copy(alpha = 0.6f),
                        GoldLight.copy(alpha = 0.3f),
                        GoldPrimary.copy(alpha = 0.6f)
                    )
                ),
                shape = RoundedCornerShape(20.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.ramadan_hero),
            contentDescription = "Ramazan hilal ve fenerler",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
    }
}

// ── Badge (Sayfa 1 Kullanıyor) ──────────────────────────────────────────
@Composable
private fun RamadanBadge(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .border(
                width = 1.dp,
                color = GoldPrimary,
                shape = RoundedCornerShape(20.dp)
            )
            .background(
                color = GoldPrimary.copy(alpha = 0.10f),
                shape = RoundedCornerShape(20.dp)
            )
            .padding(horizontal = 20.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "★  RAMAZAN 1447  ★",
            color = GoldPrimary,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp
        )
    }
}

@Composable
private fun PageIndicator(
    totalPages: Int,
    currentPage: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(totalPages) { index: Int ->
            val isSelected: Boolean = index == currentPage
            Box(
                modifier = Modifier
                    .padding(horizontal = 4.dp)
                    .then(
                        if (isSelected) {
                            Modifier
                                .width(24.dp)
                                .height(8.dp)
                                .clip(CircleShape)
                                .background(GoldPrimary)
                        } else {
                            Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.3f))
                        }
                    )
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun PreviewOnboardingScreen() {
    OnboardingScreen(onCompleted = {})
}



// @Preview(showBackground = true, showSystemUi = true)
// @Composable
// private fun PreviewOnboardingPageTwo() {
//     Box(
//         modifier = Modifier
//             .fillMaxSize()
//             .background(
//                 brush = Brush.verticalGradient(
//                     colors = listOf(DarkGreen, DeepGreen, DarkGreen)
//                 )
//             )
//     ) {
//         IslamicPatternBackground()
//         // OnboardingPageTwo fails in Preview because of Hilt dependency
//         // OnboardingPageTwo(viewModel = viewModel(), onNext = {}, onSkip = {})
//     }
// }

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun PreviewOnboardingPageThree() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(DarkGreen, DeepGreen, DarkGreen)
                )
            )
    ) {
        IslamicPatternBackground()
        OnboardingPageThree(
            onCompleted = {}
        )
    }
}
@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun PreviewOnboardingPageFour() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(DarkGreen, DeepGreen, DarkGreen)
                )
            )
    ) {
        IslamicPatternBackground()
        OnboardingPageFour(onCompleted = {})
    }
}
