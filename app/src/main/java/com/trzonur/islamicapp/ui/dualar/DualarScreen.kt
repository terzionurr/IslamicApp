package com.trzonur.islamicapp.ui.dualar

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.trzonur.islamicapp.ui.theme.DarkGreen
import com.trzonur.islamicapp.ui.theme.DeepGreen
import com.trzonur.islamicapp.ui.theme.GoldAccent
import com.trzonur.islamicapp.ui.theme.GoldPrimary
import com.trzonur.islamicapp.ui.theme.HtmlBackgroundDark
import com.trzonur.islamicapp.ui.components.IslamicPatternBackground

// ============ Navigation State ============
private sealed class DualarNavState {
    object Kategoriler : DualarNavState()
    object Favoriler : DualarNavState()
    data class DuaListesi(val kategori: String) : DualarNavState()
    data class DuaDetay(val dua: DuaUIModel) : DualarNavState()
}

// ============ Top-Level Screen ============
@Composable
fun DualarScreen(
    viewModel: DualarViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    var navState by rememberSaveable(stateSaver = DualarNavStateSaver) { mutableStateOf(DualarNavState.Kategoriler) }

    val currentNavState = navState

    when (currentNavState) {
        is DualarNavState.Kategoriler -> KategorilerScreen(
            uiState = uiState,
            onKategoriClick = { kategori -> navState = DualarNavState.DuaListesi(kategori) },
            onDuaClick = { dua -> navState = DualarNavState.DuaDetay(dua) },
            onFavoriteListClick = { navState = DualarNavState.Favoriler },
            onFavoriteToggle = { viewModel.toggleFavorite(it) },
            onNavigateBack = onNavigateBack,
            onRetry = { viewModel.fetchDualar() }
        )
        is DualarNavState.Favoriler -> FavorilerScreen(
            uiState = uiState,
            onDuaClick = { dua -> navState = DualarNavState.DuaDetay(dua) },
            onFavoriteToggle = { viewModel.toggleFavorite(it) },
            onNavigateBack = { navState = DualarNavState.Kategoriler }
        )
        is DualarNavState.DuaListesi -> DuaListesiScreen(
            uiState = uiState,
            selectedKategori = currentNavState.kategori,
            onDuaClick = { dua -> navState = DualarNavState.DuaDetay(dua) },
            onFavoriteToggle = { viewModel.toggleFavorite(it) },
            onNavigateBack = { navState = DualarNavState.Kategoriler }
        )
        is DualarNavState.DuaDetay -> DuaDetayScreen(
            dua = currentNavState.dua,
            onFavoriteToggle = { viewModel.toggleFavorite(currentNavState.dua.baslik) },
            onNavigateBack = {
                val prevKategori = currentNavState.dua.kategori
                navState = DualarNavState.DuaListesi(prevKategori)
            }
        )
    }
}

// ============ Kategoriler (Category Grid) ============
@Composable
private fun KategorilerScreen(
    uiState: DualarState,
    onKategoriClick: (String) -> Unit,
    onDuaClick: (DuaUIModel) -> Unit,
    onFavoriteListClick: () -> Unit,
    onFavoriteToggle: (String) -> Unit,
    onNavigateBack: () -> Unit,
    onRetry: () -> Unit
) {
    var searchQuery by rememberSaveable { mutableStateOf("") }
    Scaffold(
        containerColor = HtmlBackgroundDark,
        modifier = Modifier.fillMaxSize(),
        topBar = { DualarHeader(title = "Dualar", onNavigateBack = onNavigateBack, onFavoriteListClick = onFavoriteListClick) }
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize().padding(top = paddingValues.calculateTopPadding())) {
            IslamicPatternBackground()
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                DualarSearchBar(query = searchQuery, onQueryChange = { searchQuery = it })
                when (uiState) {
                    is DualarState.Loading -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = GoldPrimary)
                    }
                    is DualarState.Error -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = uiState.message,
                                color = Color.White,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(16.dp)
                            )
                            Button(
                                onClick = onRetry,
                                colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary)
                            ) {
                                Text("Tekrar Dene", color = DeepGreen, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    is DualarState.Success -> {
                        val isSearching = searchQuery.trim().length >= 3
                        if (!isSearching) {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                                contentPadding = PaddingValues(top = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                item {
                                    Text(
                                        text = "Kategoriler",
                                        color = Color.White,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(bottom = 4.dp)
                                    )
                                }
                                itemsIndexed(uiState.kategoriler, ) {index, kategori ->
                                    KategoriCard(
                                        kategori = kategori,
                                        onClick = { onKategoriClick(kategori.kategoriAdi)
                                        })
                                    if(index == uiState.kategoriler.lastIndex){
                                        Spacer(modifier = Modifier.height(16.dp))
                                    }
                                }
                            }
                        } else {
                            val query = searchQuery.trim()
                            val results = uiState.tumDualar.filter {
                                it.baslik.contains(query, ignoreCase = true) ||
                                it.meal.contains(query, ignoreCase = true) ||
                                it.okunus.contains(query, ignoreCase = true)
                            }
                            if (results.isEmpty()) {
                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Text("\"$query\" için sonuç bulunamadı.", color = Color.White.copy(alpha = 0.7f))
                                }
                            } else {
                                LazyColumn(
                                    modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                                    contentPadding = PaddingValues(top = 8.dp, bottom = 16.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    item {
                                        Text(
                                            text = "${results.size} Sonuç",
                                            color = GoldAccent,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.padding(bottom = 4.dp)
                                        )
                                    }
                                    items(results, key = { it.id }) { dua ->
                                        DuaListCard(
                                            dua = dua,
                                            onClick = { onDuaClick(dua) },
                                            onFavoriteToggle = { onFavoriteToggle(dua.baslik) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KategoriCard(
    kategori: DuaKategoriModel,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val imageResId = context.resources.getIdentifier(kategori.gorsel, "drawable", context.packageName)
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF133823)), // Background'a daha yakın, çok hafif daha koyu
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
                .clip(RoundedCornerShape(16.dp))
        ) {
            if (imageResId != 0) {
                Image(
                    painter = painterResource(id = imageResId),
                    contentDescription = kategori.kategoriAdi,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize()
                )
            } else {
                Box(modifier = Modifier.matchParentSize().background(HtmlBackgroundDark))
            }
            // Gradient overlay
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.7f))
                        )
                    )
            )
            // Text overlaid at bottom
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp)
            ) {
                Text(
                    text = kategori.kategoriAdi,
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${kategori.duaSayisi} Dua",
                    color = GoldAccent,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

// ============ Dua Listesi for a Selected Kategori ============
@Composable
private fun DuaListesiScreen(
    uiState: DualarState,
    selectedKategori: String,
    onDuaClick: (DuaUIModel) -> Unit,
    onFavoriteToggle: (String) -> Unit,
    onNavigateBack: () -> Unit
) {
    val dualar = if (uiState is DualarState.Success) {
        uiState.tumDualar.filter { it.kategori == selectedKategori }
    } else emptyList()

    var searchQuery by rememberSaveable { mutableStateOf("") }
    val filtered = if (searchQuery.isBlank()) dualar
    else dualar.filter {
        it.baslik.contains(searchQuery, ignoreCase = true) ||
        it.meal.contains(searchQuery, ignoreCase = true)
    }

    Scaffold(
        containerColor = HtmlBackgroundDark,
        modifier = Modifier.fillMaxSize().navigationBarsPadding(),
        topBar = { DualarHeader(title = selectedKategori, onNavigateBack = onNavigateBack) }
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize().padding(top = paddingValues.calculateTopPadding())) {
            IslamicPatternBackground()
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                DualarSearchBar(query = searchQuery, onQueryChange = { searchQuery = it })
                if (uiState is DualarState.Loading) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = GoldPrimary)
                    }
                } else if (filtered.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Bu kategoride dua bulunamadı.", color = Color.White.copy(alpha = 0.7f))
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                        contentPadding = PaddingValues(top = 12.dp, bottom = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(filtered, key = { it.id }) { dua ->
                            DuaListCard(
                                dua = dua,
                                onClick = { onDuaClick(dua) },
                                onFavoriteToggle = { onFavoriteToggle(dua.baslik) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DuaListCard(
    dua: DuaUIModel,
    onClick: () -> Unit,
    onFavoriteToggle: () -> Unit
) {
    val tintColor by animateColorAsState(
        targetValue = if (dua.isFavorite) GoldAccent else Color.White,
        label = "favColor"
    )
    val bgColor by animateColorAsState(
        targetValue = if (dua.isFavorite) GoldAccent.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.1f),
        label = "favBgColor"
    )
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF133823)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(16.dp))
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                Text(
                    text = dua.baslik,
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = dua.meal,
                    color = Color.White.copy(alpha = 0.6f),
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(bgColor)
                    .clickable(onClick = onFavoriteToggle),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (dua.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    contentDescription = "Favori",
                    tint = tintColor,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

// ============ Dua Detay ============
@Composable
fun DuaDetayScreen(
    dua: DuaUIModel,
    onFavoriteToggle: () -> Unit,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val imageResId = context.resources.getIdentifier(dua.gorsel, "drawable", context.packageName)
    val tintColor by animateColorAsState(
        targetValue = if (dua.isFavorite) GoldAccent else Color.White,
        label = "favColor"
    )

    Scaffold(
        containerColor = HtmlBackgroundDark,
        modifier = Modifier.fillMaxSize(),
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(40.dp).clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.1f))
                        .clickable(onClick = onNavigateBack),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Geri",
                        tint = Color.White
                    )
                }
                Text(
                    text = dua.baslik,
                    color = Color.White,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f).padding(horizontal = 12.dp),
                    textAlign = TextAlign.Center
                )
                Box(
                    modifier = Modifier.size(40.dp).clip(CircleShape)
                        .background(if (dua.isFavorite) GoldAccent.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.1f))
                        .clickable(onClick = onFavoriteToggle),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (dua.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = "Favori",
                        tint = tintColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
            IslamicPatternBackground()
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
            // Hero Image
            Box(
                modifier = Modifier.fillMaxWidth().height(200.dp)
                    .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
            ) {
                if (imageResId != 0) {
                    Image(
                        painter = painterResource(id = imageResId),
                        contentDescription = dua.baslik,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize()
                    )
                } else {
                    Box(modifier = Modifier.matchParentSize().background(DarkGreen))
                }
                Box(
                    modifier = Modifier.matchParentSize().background(
                        Brush.verticalGradient(listOf(Color.Transparent, HtmlBackgroundDark))
                    )
                )
                Text(
                    text = dua.kategori,
                    color = GoldAccent,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.align(Alignment.BottomStart).padding(16.dp)
                )
            }

            Column(modifier = Modifier.padding(20.dp)) {
                // Arabic Text
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkGreen),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = "Arapça",
                            color = GoldAccent,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = dua.arapca,
                            color = Color.White,
                            fontSize = 26.sp,
                            lineHeight = 44.sp,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.End,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Okunuş
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkGreen),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = "Okunuş",
                            color = GoldAccent,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = dua.okunus,
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 16.sp,
                            lineHeight = 26.sp,
                            fontStyle = FontStyle.Italic
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Meal
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkGreen),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = "Meal",
                            color = GoldAccent,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        HorizontalDivider(color = Color.White.copy(alpha = 0.1f))
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = dua.meal,
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 16.sp,
                            lineHeight = 28.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}
}

// ============ Favoriler Ekranı ============
@Composable
private fun FavorilerScreen(
    uiState: DualarState,
    onDuaClick: (DuaUIModel) -> Unit,
    onFavoriteToggle: (String) -> Unit,
    onNavigateBack: () -> Unit
) {
    val favoriler = if (uiState is DualarState.Success) {
        uiState.tumDualar.filter { it.isFavorite }
    } else emptyList()

    Scaffold(
        containerColor = HtmlBackgroundDark,
        modifier = Modifier.fillMaxSize().navigationBarsPadding(),
        topBar = { DualarHeader(title = "Favorilerim", onNavigateBack = onNavigateBack) }
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize().padding(top = paddingValues.calculateTopPadding())) {
            IslamicPatternBackground()
            if (favoriler.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Filled.FavoriteBorder,
                            contentDescription = null,
                            tint = GoldAccent.copy(alpha = 0.5f),
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Henüz favori dua eklemediniz.",
                            color = Color.White.copy(alpha = 0.6f),
                            fontSize = 15.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                    contentPadding = PaddingValues(top = 12.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(favoriler, key = { it.id }) { dua ->
                        DuaListCard(
                            dua = dua,
                            onClick = { onDuaClick(dua) },
                            onFavoriteToggle = { onFavoriteToggle(dua.baslik) }
                        )
                    }
                }
            }
        }
    }
}

// ============ Shared Components ============
@Composable
fun DualarHeader(
    title: String,
    onNavigateBack: () -> Unit,
    onFavoriteListClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(40.dp).clip(CircleShape)
                .background(Color.White.copy(alpha = 0.1f))
                .clickable(onClick = onNavigateBack),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Geri Dön",
                tint = Color.White
            )
        }
        Text(text = title, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        if (onFavoriteListClick != null) {
            Box(
                modifier = Modifier.size(40.dp).clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.1f))
                    .clickable(onClick = onFavoriteListClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.FavoriteBorder,
                    contentDescription = "Favorilerim",
                    tint = GoldAccent
                )
            }
        } else {
            Box(modifier = Modifier.size(40.dp))
        }
    }
}

@Composable
fun DualarSearchBar(
    query: String,
    onQueryChange: (String) -> Unit
) {
    Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            placeholder = { 
                Text(
                    text = "Dua Ara...", 
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 15.sp
                ) 
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Filled.Search, 
                    contentDescription = "Ara", 
                    tint = GoldAccent,
                    modifier = Modifier.size(20.dp)
                )
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White.copy(alpha = 0.12f),
                unfocusedContainerColor = Color.White.copy(alpha = 0.08f),
                focusedBorderColor = GoldAccent.copy(alpha = 0.6f),
                unfocusedBorderColor = Color.Transparent,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                cursorColor = GoldAccent
            ),
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
        )
    }
}

// ============ Navigation State Saver ============
private val DualarNavStateSaver = androidx.compose.runtime.saveable.Saver<DualarNavState, String>(
    save = { state ->
        when (state) {
            is DualarNavState.Kategoriler -> "KATEGORILER"
            is DualarNavState.Favoriler -> "FAVORILER"
            is DualarNavState.DuaListesi -> "LISTESI:${state.kategori}"
            is DualarNavState.DuaDetay -> "DETAY:${state.dua.id}"
        }
    },
    restore = { _ -> DualarNavState.Kategoriler }
)
