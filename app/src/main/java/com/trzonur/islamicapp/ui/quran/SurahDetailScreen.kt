package com.trzonur.islamicapp.ui.quran

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import com.trzonur.islamicapp.ui.theme.HtmlAccent
import com.trzonur.islamicapp.ui.theme.HtmlPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SurahDetailScreen(
    surahNumber: Int,
    surahName: String?,
    onNavigateBack: () -> Unit,
    viewModel: QuranViewModel = hiltViewModel()
) {
    val surahDetail by viewModel.surahDetail.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(surahNumber) {
        viewModel.fetchSurahDetails(surahNumber)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F8F8))
    ) {
        TopAppBar(
            title = {
                Text(
                    surahName ?: "Sure Detayı",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = Color.White
                )
            },
            navigationIcon = {
                IconButton(onClick = onNavigateBack) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Geri", tint = Color.White)
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = HtmlPrimary
            ),
            modifier = Modifier
                .statusBarsPadding()
                .clip(RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp))
        )

        Box(modifier = Modifier.fillMaxSize()) {
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center), color = HtmlAccent)
            } else if (!errorMessage.isNullOrEmpty()) {
                Text(
                    text = errorMessage ?: "Hata",
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.align(Alignment.Center).padding(16.dp)
                )
            } else {
                surahDetail?.data?.let { editions ->
                    // Expected: editions[0] is Arabic (quran-uthmani), editions[1] is Turkish (tr.diyanet)
                    val arabicEdition = editions.firstOrNull { it.englishName.contains("Uthmani", ignoreCase = true) } ?: editions.firstOrNull()
                    val translationEdition = editions.firstOrNull { it.englishName.contains("Diyanet", ignoreCase = true) } ?: editions.getOrNull(1)

                    if (arabicEdition != null && translationEdition != null) {
                        LazyColumn(
                            contentPadding = PaddingValues(top = 16.dp, bottom = 16.dp),
                            modifier = Modifier
                                .fillMaxSize()
                                .safeDrawingPadding(),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            // Surah Header Card
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(3f / 1f)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(HtmlPrimary)
                                        .border(1.dp, HtmlAccent.copy(alpha = 0.2f), RoundedCornerShape(16.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    // Simulated Radial Gradient
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(
                                                Brush.radialGradient(
                                                    colors = listOf(HtmlAccent.copy(alpha = 0.15f), Color.Transparent),
                                                    radius = 400f
                                                )
                                            )
                                    )
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = surahName ?: "",
                                            fontSize = 24.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            letterSpacing = 1.sp
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "${arabicEdition.ayahs.size} Ayet",
                                            fontSize = 14.sp,
                                            color = Color.White.copy(alpha = 0.8f)
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Icon(
                                            imageVector = Icons.Default.AutoAwesome,
                                            contentDescription = null,
                                            tint = HtmlAccent,
                                            modifier = Modifier.size(28.dp)
                                        )
                                    }
                                }
                            }

                            items(arabicEdition.ayahs.size) { index ->
                                val arabicAyah = arabicEdition.ayahs[index]
                                val turkishAyah = translationEdition.ayahs.getOrNull(index)

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Color.White, RoundedCornerShape(16.dp))
                                        .border(1.dp, HtmlPrimary.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
                                        .padding(20.dp)
                                ) {
                                    Column {
                                        // Header Row: Ayah Number Badge & Share Icon
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.Top
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(32.dp)
                                                    .background(HtmlPrimary.copy(alpha = 0.1f), CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = "${arabicAyah.numberInSurah}",
                                                    fontWeight = FontWeight.Bold,
                                                    color = HtmlPrimary,
                                                    fontSize = 12.sp
                                                )
                                            }
                                            
                                            IconButton(
                                                onClick = {
                                                    shareAyah(
                                                        context = context,
                                                        surahName = surahName ?: "",
                                                        ayahNumber = arabicAyah.numberInSurah,
                                                        arabicText = arabicAyah.text,
                                                        turkishText = turkishAyah?.text ?: "Çeviri bulunamadı."
                                                    )
                                                },
                                                modifier = Modifier.size(32.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Share,
                                                    contentDescription = "Paylaş",
                                                    tint = Color.Gray,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(16.dp))

                                        // Arabic Text
                                        Text(
                                            text = arabicAyah.text,
                                            fontSize = 28.sp,
                                            lineHeight = 44.sp,
                                            fontWeight = FontWeight.Normal,
                                            color = Color.Black,
                                            textAlign = TextAlign.End,
                                            modifier = Modifier.fillMaxWidth()
                                        )

                                        Spacer(modifier = Modifier.height(16.dp))
                                        HorizontalDivider(color = Color.LightGray.copy(alpha = 0.3f))
                                        Spacer(modifier = Modifier.height(16.dp))

                                        // Translation Text
                                        Text(
                                            text = turkishAyah?.text ?: "Çeviri bulunamadı.",
                                            fontSize = 15.sp,
                                            lineHeight = 24.sp,
                                            color = Color.DarkGray,
                                            fontStyle = FontStyle.Italic,
                                            textAlign = TextAlign.Start,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        Text(
                            text = "Ayet verileri uyumsuz.",
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                }
            }
        }
    }
}
