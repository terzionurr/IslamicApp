package com.trzonur.islamicapp.ui.onboarding

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.trzonur.islamicapp.ui.theme.HtmlAccent
import com.trzonur.islamicapp.ui.theme.HtmlBackgroundDark
import com.trzonur.islamicapp.ui.theme.HtmlPrimary
import androidx.compose.material.icons.outlined.Mosque
import com.trzonur.islamicapp.ui.components.CitySelectionDialog
import kotlinx.coroutines.launch

private const val TOTAL_PAGE_COUNT = 3

@Composable
fun OnboardingScreen(
    onNavigateToHome: () -> Unit,
    viewModel: OnboardingViewModel = hiltViewModel()
) {
    val pagerState = rememberPagerState(pageCount = { 3 })
    val coroutineScope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(HtmlBackgroundDark)
            .statusBarsPadding()
            .safeDrawingPadding()
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                userScrollEnabled = false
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
                        }
                    )
                    1 -> OnboardingPageTwo(
                        onNext = {
                            coroutineScope.launch {
                                try {
                                    pagerState.animateScrollToPage(2)
                                } catch (e: Exception) {
                                    e.printStackTrace()
                                }
                            }
                        },
                        onBack = {
                            coroutineScope.launch {
                                try {
                                    pagerState.animateScrollToPage(0)
                                } catch (e: Exception) {
                                    e.printStackTrace()
                                }
                            }
                        },
                        viewModel = viewModel
                    )
                    2 -> OnboardingPageThree(
                        onBack = {
                            coroutineScope.launch {
                                try {
                                    pagerState.animateScrollToPage(1)
                                } catch (e: Exception) {
                                    e.printStackTrace()
                                }
                            }
                        },
                        onCompleted = {
                            viewModel.saveOnboardingState(completed = true)
                            onNavigateToHome()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun OnboardingPageOne(
    onNext: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(top = 16.dp), // Some top padding instead of header
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // App Title (header equivalent minus icons)
        Text(
            text = "Namaz Rehberi",
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.5).sp,
            modifier = Modifier.padding(top = 8.dp, bottom = 24.dp)
        )

        // Main Content Container
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            
            // Illustration Container
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .aspectRatio(1f)
                    .clip(CircleShape)
                    .background(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                HtmlPrimary.copy(alpha = 0.2f),
                                HtmlBackgroundDark
                            ),
                            center = Offset.Unspecified,
                            radius = Float.POSITIVE_INFINITY
                        )
                    )
                    .border(1.dp, HtmlAccent.copy(alpha = 0.2f), CircleShape)
                    .shadow(elevation = 24.dp, shape = CircleShape)
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                // Decorative dots pattern simulation
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val dotRadius = 1.dp.toPx()
                    val spacing = 24.dp.toPx()
                    val goldColor = HtmlAccent.copy(alpha = 0.3f)
                    for (x in 0..size.width.toInt() step spacing.toInt()) {
                        for (y in 0..size.height.toInt() step spacing.toInt()) {
                            drawCircle(
                                color = goldColor, 
                                radius = dotRadius, 
                                center = Offset(x.toFloat(), y.toFloat())
                            )
                        }
                    }
                }
                
                // Glow effect blur
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .blur(32.dp)
                        .background(HtmlAccent.copy(alpha = 0.05f), CircleShape)
                )

                // Enlarged Mosque Icon without background box
                Icon(
                    imageVector = Icons.Outlined.Mosque,
                    contentDescription = "Mosque",
                    tint = HtmlAccent,
                    modifier = Modifier
                        .size(180.dp) // Enlarged size
                        .shadow(elevation = 12.dp, shape = CircleShape, spotColor = HtmlAccent.copy(alpha = 0.2f))
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Text Content
            Text(
                text = "Hoşgeldiniz",
                color = Color.White,
                fontSize = 32.sp, // @480px: 40px but 32 is standard mobile max
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-1).sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Accent Line
            Box(
                modifier = Modifier
                    .width(64.dp)
                    .height(4.dp)
                    .background(HtmlAccent, RoundedCornerShape(50))
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Uygulamamız ile namaz vakitlerini ve dini içerikleri\nkolayca takip edebilirsiniz.",
                color = Color.White.copy(alpha = 0.8f),
                fontSize = 18.sp,
                textAlign = TextAlign.Center,
                lineHeight = 28.sp
            )
        }

        // CTA Button
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 24.dp)
        ) {
            Button(
                onClick = onNext,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .shadow(8.dp, RoundedCornerShape(12.dp), spotColor = HtmlPrimary.copy(alpha = 0.2f)),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = HtmlPrimary
                )
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "BAŞLAYALIM",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = null,
                        tint = HtmlAccent,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }

        // Footer / Progress Indicators
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 32.dp)
        ) {
            Box(modifier = Modifier.width(32.dp).height(6.dp).background(HtmlAccent, RoundedCornerShape(50)))
            Spacer(modifier = Modifier.width(8.dp))
            Box(modifier = Modifier.width(8.dp).height(6.dp).background(Color.White.copy(0.3f), RoundedCornerShape(50)))
            Spacer(modifier = Modifier.width(8.dp))
            Box(modifier = Modifier.width(8.dp).height(6.dp).background(Color.White.copy(0.3f), RoundedCornerShape(50)))
        }
    }
}

@Composable
fun OnboardingPageTwo(
    onNext: () -> Unit,
    onBack: () -> Unit,
    viewModel: OnboardingViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showCityDialog by remember { mutableStateOf(false) }

    val cities by viewModel.cities.collectAsState()
    val districts by viewModel.districts.collectAsState()
    val selectedCity by viewModel.selectedCity.collectAsState()
    val selectedDistrict by viewModel.selectedDistrict.collectAsState()
    val isLocationLoading by viewModel.isLocationLoading.collectAsState()
    val onLocationSaved by viewModel.onLocationSaved.collectAsState()

    LaunchedEffect(onLocationSaved) {
        if (onLocationSaved) {
            onNext() // Move to Step 3 automatically once saved
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            viewModel.detectCurrentLocation()
        } else {
            // Permission denied, handle via manual selection fallback (user will tap Manuel Şehir Seç)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(vertical = 16.dp, horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top Navigation Fake
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 32.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.05f))
                    .clickable { onBack() },
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Text(
                text = "ADIM 2 / 3",
                color = Color.White.copy(alpha = 0.6f),
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 2.sp
            )
            Spacer(modifier = Modifier.size(40.dp)) // For balance
        }

        // Illustration Container
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .padding(bottom = 32.dp),
            contentAlignment = Alignment.Center
        ) {
            // Concentric circles
            Box(modifier = Modifier.fillMaxSize(0.75f).border(1.dp, HtmlPrimary.copy(alpha = 0.2f), CircleShape))
            Box(modifier = Modifier.fillMaxSize().border(1.dp, HtmlAccent.copy(alpha = 0.2f), CircleShape))

            Box(
                modifier = Modifier
                    .size(240.dp)
                    .background(HtmlPrimary.copy(alpha = 0.2f), CircleShape)
                    .border(2.dp, HtmlAccent.copy(alpha = 0.3f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Explore,
                        contentDescription = "Explore",
                        tint = HtmlAccent,
                        modifier = Modifier
                            .size(100.dp)
                            .shadow(8.dp, CircleShape, spotColor = HtmlAccent.copy(alpha = 0.3f))
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(modifier = Modifier.size(8.dp).background(HtmlAccent, CircleShape))
                        Box(modifier = Modifier.size(8.dp).background(HtmlAccent.copy(alpha = 0.4f), CircleShape))
                        Box(modifier = Modifier.size(8.dp).background(HtmlAccent.copy(alpha = 0.4f), CircleShape))
                    }
                }
            }
        }

        // Text Content
        Column(
            modifier = Modifier.fillMaxWidth().padding(bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Konum İzni Gerekli",
                color = Color.White,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.5).sp,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Tam namaz vakitleri için konumunuza ihtiyacımız var.",
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 18.sp,
                textAlign = TextAlign.Center,
                lineHeight = 26.sp
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        // Action Buttons
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Button(
                onClick = {
                    if (ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.ACCESS_FINE_LOCATION
                        ) == PackageManager.PERMISSION_GRANTED
                    ) {
                        viewModel.detectCurrentLocation()
                    } else {
                        permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .shadow(12.dp, RoundedCornerShape(12.dp), spotColor = HtmlPrimary.copy(alpha = 0.2f)),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = HtmlPrimary),
                enabled = !isLocationLoading
            ) {
                if (isLocationLoading) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.LocationOn, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("KONUM İZNİ VER", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    }
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .border(2.dp, HtmlPrimary.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.Transparent),
                contentAlignment = Alignment.Center
            ) {
               TextButton(
                   onClick = { showCityDialog = true },
                   modifier = Modifier.fillMaxSize(),
                   enabled = !isLocationLoading
               ) {
                   Text("Manuel Şehir Seç", color = Color.White.copy(alpha = 0.9f), fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
               }
            }
        }

        if (showCityDialog) {
            CitySelectionDialog(
                cities = cities,
                districts = districts,
                selectedCity = selectedCity,
                selectedDistrict = selectedDistrict,
                onCitySelected = { viewModel.selectCity(it) },
                onDistrictSelected = { viewModel.selectDistrict(it) },
                onAddClicked = { viewModel.addSelectedCity() }, // will trigger onLocationSaved -> onNext()
                onDismiss = { showCityDialog = false }
            )
        }

        // Footnote
        Text(
            text = "Konum verileriniz sadece namaz vakitlerini hesaplamak için kullanılır ve asla üçüncü taraflarla paylaşılmaz.",
            color = Color.White.copy(alpha = 0.5f),
            fontSize = 12.sp,
            textAlign = TextAlign.Center,
            lineHeight = 16.sp,
            modifier = Modifier.padding(top = 32.dp, bottom = 16.dp).fillMaxWidth(0.9f)
        )
    }
}

@Composable
private fun OnboardingPageThree(
    onBack: () -> Unit,
    onCompleted: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(vertical = 16.dp, horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top Navigation Fake
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 32.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.05f))
                    .clickable { onBack() },
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Text(
                text = "ADIM 3 / 3",
                color = Color.White.copy(alpha = 0.6f),
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 2.sp
            )
            Spacer(modifier = Modifier.size(40.dp)) // For balance
        }

        // Illustration Container
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .padding(bottom = 32.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(240.dp)
                    .background(HtmlPrimary.copy(alpha = 0.2f), CircleShape)
                    .border(1.dp, HtmlAccent.copy(alpha = 0.3f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Box(modifier = Modifier.fillMaxSize().blur(32.dp).background(HtmlAccent.copy(alpha = 0.1f), CircleShape))
                
                Icon(
                    imageVector = Icons.Default.Notifications,
                    contentDescription = "Notifications",
                    tint = HtmlAccent,
                    modifier = Modifier
                        .size(100.dp)
                        .shadow(8.dp, CircleShape, spotColor = HtmlAccent.copy(alpha = 0.3f))
                )

                // Notification Badge (Red Dot)
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 32.dp, end = 32.dp)
                        .size(36.dp)
                        .background(
                            brush = Brush.linearGradient(colors = listOf(Color(0xFF991B1B), Color(0xFFCD7F32))),
                            shape = CircleShape
                        )
                        .border(2.dp, HtmlBackgroundDark, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("1", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Text Content
        Column(
            modifier = Modifier.fillMaxWidth().padding(bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Vakitleri Kaçırmayın",
                color = Color.White,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.5).sp,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Ezan vakitlerinde hatırlatıcılar ve günlük dualar için bildirimlerinizi açın.",
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 18.sp,
                textAlign = TextAlign.Center,
                lineHeight = 26.sp
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        // Action Buttons
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Button(
                onClick = onCompleted, // Usually triggers permission request then finishes onboarding
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .shadow(12.dp, RoundedCornerShape(12.dp), spotColor = HtmlAccent.copy(alpha = 0.3f)),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = HtmlPrimary)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Notifications, contentDescription = null, tint = HtmlAccent)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("BİLDİRİMLERİ ETKİNLEŞTİR", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                }
            }
            TextButton(onClick = onCompleted) {
                Text(
                    text = "Daha Sonra",
                    color = Color.White.copy(alpha = 0.5f),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 2.sp,
                )
            }
        }
    }
}
