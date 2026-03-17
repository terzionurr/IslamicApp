package com.trzonur.islamicapp.ui.quran

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.SecondaryIndicator
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.foundation.border
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.trzonur.islamicapp.data.remote.dto.QuranSurahDto
import com.trzonur.islamicapp.ui.theme.HtmlAccent
import com.trzonur.islamicapp.ui.theme.HtmlPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuranScreen(
    onNavigateBack: () -> Unit,
    onNavigateToSurah: (Int, String) -> Unit,
    onNavigateToJuz: (Int) -> Unit,
    viewModel: QuranViewModel = hiltViewModel()
) {
    var selectedTabIndex by rememberSaveable { mutableStateOf(0) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    val tabs = listOf("SURELER", "CÜZLER")

    val surahs by viewModel.surahs.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()

    // Filtering logic
    val filteredSurahs = remember(surahs, searchQuery) {
        if (searchQuery.isBlank()) surahs
        else surahs.filter { 
            it.englishName.contains(searchQuery, ignoreCase = true) ||
            it.name.contains(searchQuery, ignoreCase = true) ||
            it.englishNameTranslation.contains(searchQuery, ignoreCase = true)
        }
    }

    val filteredJuzNumbers = remember(searchQuery) {
        val allJuz = (1..30).toList()
        if (searchQuery.isBlank()) allJuz
        else {
            val query = searchQuery.trim()
            allJuz.filter { it.toString().contains(query) }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F8F8)) // background-light
    ) {
        // App Bar
        TopAppBar(
            title = {
                Text(
                    "KURAN-I KERİM",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    letterSpacing = 2.sp,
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

        // Search Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            placeholder = {
                Text(
                    text = if (selectedTabIndex == 0) "Sûre Ara..." else "Cüz Ara (1-30)...",
                    color = HtmlPrimary.copy(alpha = 0.5f),
                    fontSize = 16.sp
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Ara",
                    tint = HtmlPrimary.copy(alpha = 0.6f),
                    modifier = Modifier.size(20.dp)
                )
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Temizle",
                            tint = HtmlPrimary.copy(alpha = 0.6f)
                        )
                    }
                }
            },
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = HtmlPrimary.copy(alpha = 0.05f),
                unfocusedContainerColor = HtmlPrimary.copy(alpha = 0.05f),
                focusedBorderColor = HtmlAccent,
                unfocusedBorderColor = Color.Transparent,
                cursorColor = HtmlAccent
            ),
            singleLine = true
        )

        // Tab Row
        TabRow(
            selectedTabIndex = selectedTabIndex,
            containerColor = Color.Transparent,
            contentColor = HtmlPrimary,
            indicator = { tabPositions ->
                SecondaryIndicator(
                    Modifier.tabIndicatorOffset(tabPositions[selectedTabIndex]),
                    color = HtmlAccent,
                    height = 3.dp
                )
            }
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTabIndex == index,
                    onClick = { selectedTabIndex = index },
                    text = {
                        Text(
                            text = title,
                            fontWeight = if (selectedTabIndex == index) FontWeight.Bold else FontWeight.Medium,
                            color = if (selectedTabIndex == index) HtmlPrimary else Color.Gray
                        )
                    }
                )
            }
        }

        // Content
        Box(modifier = Modifier.fillMaxSize()) {
            if (isLoading && surahs.isEmpty()) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center), color = HtmlAccent)
            } else if (!errorMessage.isNullOrEmpty() && surahs.isEmpty()) {
                Text(
                    text = errorMessage ?: "Bilinmeyen bir hata oluştu.",
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.align(Alignment.Center).padding(16.dp)
                )
            } else {
                when (selectedTabIndex) {
                    0 -> SurahListContent(
                        surahs = filteredSurahs,
                        onSurahClick = { surah -> onNavigateToSurah(surah.number, surah.name) }
                    )
                    1 -> JuzListContent(
                        juzNumbers = filteredJuzNumbers,
                        onJuzClick = { juzNumber -> onNavigateToJuz(juzNumber) }
                    )
                }
            }
        }
    }
}

@Composable
fun SurahListContent(
    surahs: List<QuranSurahDto>,
    onSurahClick: (QuranSurahDto) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(top = 8.dp, bottom = 16.dp),
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
    ) {
        items(surahs) { surah ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSurahClick(surah) }
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Surah Number inside a circle
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(HtmlPrimary.copy(alpha = 0.1f), CircleShape)
                        .border(1.dp, HtmlAccent.copy(alpha = 0.5f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = surah.number.toString(),
                        color = HtmlPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                // Name & Details
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = surah.englishName,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = Color.Black
                    )
                    Text(
                        text = "${surah.revelationType} • ${surah.numberOfAyahs} Ayet",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }

                // Arabic Name
                Text(
                    text = surah.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = HtmlPrimary
                )
            }
            HorizontalDivider(color = Color.LightGray.copy(alpha = 0.5f), modifier = Modifier.padding(horizontal = 16.dp))
        }
    }
}

@Composable
fun JuzListContent(
    juzNumbers: List<Int>,
    onJuzClick: (Int) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(top = 8.dp, bottom = 16.dp),
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
    ) {
        items(juzNumbers) { juzNumber ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onJuzClick(juzNumber) }
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(HtmlAccent.copy(alpha = 0.1f), RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = Icons.Default.Book, contentDescription = null, tint = HtmlAccent)
                }
                
                Spacer(modifier = Modifier.width(16.dp))

                Text(
                    text = "$juzNumber. Cüz",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = Color.Black,
                    modifier = Modifier.weight(1f)
                )

                Text(
                    text = "Cüze Git",
                    fontSize = 12.sp,
                    color = HtmlPrimary,
                    fontWeight = FontWeight.Medium
                )
            }
            HorizontalDivider(color = Color.LightGray.copy(alpha = 0.5f), modifier = Modifier.padding(horizontal = 16.dp))
        }
    }
}
