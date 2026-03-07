package com.example.islamicapp.ui.calendar

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Church
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.StarHalf
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.islamicapp.ui.theme.HtmlAccent
import com.example.islamicapp.ui.theme.HtmlBackgroundDark
import com.example.islamicapp.ui.theme.HtmlPrimary
import com.example.islamicapp.ui.theme.HtmlSurfaceDark
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    modifier: Modifier = Modifier,
    onNavigateBack: () -> Unit = {},
    viewModel: CalendarViewModel = hiltViewModel()
) {
    val currentMonth by viewModel.currentMonth.collectAsStateWithLifecycle()
    val upcomingDays by viewModel.upcomingDays.collectAsStateWithLifecycle()
    val currentMonthReligiousDays by viewModel.currentMonthReligiousDays.collectAsStateWithLifecycle()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(HtmlBackgroundDark)
    ) {
        // Header
        TopAppBar(
            title = {
                Text(
                    "Dini Günler ve Bayramlar",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = Color.White
                )
            },
            navigationIcon = {
                IconButton(onClick = onNavigateBack) {
                    Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri", tint = Color.White)
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = HtmlBackgroundDark
            ),
            modifier = Modifier.statusBarsPadding()
        )
        HorizontalDivider(color = HtmlPrimary.copy(alpha = 0.2f))

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item {
                CustomCalendarView(
                    currentMonth = currentMonth,
                    currentMonthReligiousDays = currentMonthReligiousDays,
                    onMonthChange = { viewModel.setMonth(it) }
                )
            }

            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 8.dp, bottom = 8.dp)
                ) {
                    Box(modifier = Modifier.width(32.dp).height(1.dp).background(HtmlAccent.copy(alpha = 0.3f)))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "YAKLAŞAN ÖNEMLİ GÜNLER",
                        color = HtmlAccent,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }
            }

            items(upcomingDays) { day ->
                ReligiousDayCard(day)
            }
            
            // Padding for Bottom Nav
            item {
                Spacer(modifier = Modifier.height(80.dp))
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun CustomCalendarView(
    currentMonth: YearMonth,
    currentMonthReligiousDays: List<ReligiousDay>,
    onMonthChange: (YearMonth) -> Unit
) {
    val today = LocalDate.now()
    val daysInMonth = currentMonth.lengthOfMonth()
    val firstDayOfMonth = currentMonth.atDay(1).dayOfWeek.value // 1 = Monday, 7 = Sunday
    
    val formatter = DateTimeFormatter.ofPattern("MMMM yyyy", Locale("tr", "TR"))
    val monthTitle = currentMonth.format(formatter).replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(8.dp, RoundedCornerShape(16.dp))
            .background(HtmlSurfaceDark, RoundedCornerShape(16.dp))
            .border(1.dp, HtmlPrimary.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        // Month Header
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { onMonthChange(currentMonth.minusMonths(1)) },
                modifier = Modifier.clip(RoundedCornerShape(8.dp))
            ) {
                Icon(imageVector = Icons.Default.ChevronLeft, contentDescription = "Önceki Ay", tint = HtmlAccent)
            }
            Text(
                text = monthTitle,
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            IconButton(
                onClick = { onMonthChange(currentMonth.plusMonths(1)) },
                modifier = Modifier.clip(RoundedCornerShape(8.dp))
            ) {
                Icon(imageVector = Icons.Default.ChevronRight, contentDescription = "Sonraki Ay", tint = HtmlAccent)
            }
        }

        // Days of Week
        val daysOfWeek = listOf("PZT", "SAL", "ÇAR", "PER", "CUM", "CMT", "PAZ")
        Row(modifier = Modifier.fillMaxWidth()) {
            daysOfWeek.forEach { day ->
                Text(
                    text = day,
                    color = HtmlAccent.copy(alpha = 0.6f),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))

        // Grid
        // Calculate total cells needed (empty start days + actual days)
        val totalCells = firstDayOfMonth - 1 + daysInMonth
        val rows = Math.ceil(totalCells / 7.0).toInt()

        var currentDay = 1
        for (i in 0 until rows) {
            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
                for (j in 0..6) {
                    val isBeforeStartDay = i == 0 && j < firstDayOfMonth - 1
                    val isAfterEndDay = currentDay > daysInMonth

                    if (isBeforeStartDay || isAfterEndDay) {
                        Spacer(modifier = Modifier.weight(1f).height(40.dp))
                    } else {
                        val currentLoopDate = LocalDate.of(currentMonth.year, currentMonth.monthValue, currentDay)
                        val isToday = currentLoopDate.isEqual(today)
                        val isReligiousDay = currentMonthReligiousDays.any { 
                            (currentLoopDate.isEqual(it.startDate) || currentLoopDate.isAfter(it.startDate)) &&
                            (currentLoopDate.isEqual(it.endDate) || currentLoopDate.isBefore(it.endDate))
                        }
                        
                        CalendarDayCell(
                            day = currentDay,
                            isToday = isToday,
                            isReligiousDay = isReligiousDay,
                            modifier = Modifier.weight(1f)
                        )
                        currentDay++
                    }
                }
            }
        }
    }
}

@Composable
fun CalendarDayCell(
    day: Int,
    isToday: Boolean,
    isReligiousDay: Boolean,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(40.dp)
            .padding(2.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(
                when {
                    isToday -> HtmlPrimary
                    isReligiousDay -> HtmlAccent.copy(alpha = 0.2f)
                    else -> Color.Transparent
                }
            )
            .border(
                width = if (isToday) 2.dp else 0.dp,
                color = if (isToday) HtmlAccent.copy(alpha = 0.5f) else Color.Transparent,
                shape = RoundedCornerShape(8.dp)
            )
            .clickable(enabled = !isToday && !isReligiousDay) { /* Handle day click if needed */ },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = day.toString(),
            color = when {
                isToday -> Color.White
                isReligiousDay -> HtmlAccent
                else -> Color.White
            },
            fontWeight = if (isToday || isReligiousDay) FontWeight.Bold else FontWeight.Normal,
            fontSize = 16.sp
        )
    }
}

data class ReligiousDayUiModel(
    val title: String,
    val subtitle: String,
    val date: String,
    val dayName: String,
    val icon: ImageVector,
    val isActive: Boolean
)

@Composable
fun ReligiousDayCard(day: ReligiousDayUiModel) {
    if (day.isActive) {
        // Active Style (e.g., Ramazan Bayramı - 1. Gün)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(8.dp, RoundedCornerShape(12.dp))
                .background(HtmlPrimary, RoundedCornerShape(12.dp))
                .border(1.dp, HtmlAccent.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                .clip(RoundedCornerShape(12.dp))
        ) {
            // Background Icon
            Icon(
                imageVector = Icons.Default.Mosque,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.1f),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(80.dp)
                    .offset(x = 10.dp, y = (-10).dp)
                    .rotate(12f)
            )
            
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(HtmlAccent, RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = day.icon, contentDescription = null, tint = HtmlPrimary, modifier = Modifier.size(28.dp))
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = day.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(text = day.subtitle, color = Color.White.copy(alpha = 0.8f), fontSize = 14.sp)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(text = day.date, color = HtmlAccent, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(text = day.dayName, color = Color.White.copy(alpha = 0.6f), fontSize = 10.sp, letterSpacing = 1.sp)
                }
            }
        }
    } else {
        // Normal Style
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(HtmlSurfaceDark, RoundedCornerShape(12.dp))
                .border(1.dp, HtmlPrimary.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(HtmlPrimary.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                    .border(1.dp, HtmlAccent.copy(alpha = 0.3f), RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = day.icon, contentDescription = null, tint = HtmlAccent, modifier = Modifier.size(28.dp))
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = day.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(text = day.subtitle, color = Color.White.copy(alpha = 0.6f), fontSize = 14.sp)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(text = day.date, color = HtmlAccent, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(text = day.dayName, color = Color.White.copy(alpha = 0.5f), fontSize = 10.sp, letterSpacing = 1.sp)
            }
        }
    }
}
