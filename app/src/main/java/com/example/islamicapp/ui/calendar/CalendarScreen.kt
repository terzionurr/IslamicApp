package com.example.islamicapp.ui.calendar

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.islamicapp.R
import com.example.islamicapp.ui.components.IslamicPatternBackground
import com.example.islamicapp.ui.theme.DarkGreen
import com.example.islamicapp.ui.theme.DeepGreen
import com.example.islamicapp.ui.theme.GoldLight
import com.example.islamicapp.ui.theme.GoldPrimary

// Local Data Class
data class LocalReligiousEvent(
    val title: String,
    val date: String,
    val iconRes: Int
)

@Composable
fun CalendarScreen(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp)
) {
    val events = listOf(
        LocalReligiousEvent("Kadir Gecesi", "16 Mart 2026", R.drawable.icon_dinibayramlar),
        LocalReligiousEvent("Arefe", "19 Mart 2026", R.drawable.icon_dinibayramlar),
        LocalReligiousEvent("Ramazan Bayramı", "20-22 Mart 2026", R.drawable.icon_dinibayramlar),
        LocalReligiousEvent("Arefe", "26 Mayıs 2026", R.drawable.icon_dinibayramlar),
        LocalReligiousEvent("Kurban Bayramı", "27-30 Mayıs 2026", R.drawable.icon_dinibayramlar),
        LocalReligiousEvent("Hicri Yılbaşı", "16 Haziran 2026", R.drawable.icon_dinibayramlar),
        LocalReligiousEvent("Aşure Günü", "25 Haziran 2026", R.drawable.icon_dinibayramlar),
        LocalReligiousEvent("Mevlid Kandili", "24 Ağustos 2026", R.drawable.ic_hands_praying),
        LocalReligiousEvent("Regaib Kandili", "10 Aralık 2026", R.drawable.icon_anasayfa)
    )
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DarkGreen)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "2026 Yılı",
                color = GoldPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Text(
            text = "Önemli Dini Günler ve Geceler",
            color = GoldLight,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
        )
        LazyColumn(
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 8.dp,
                bottom = contentPadding.calculateBottomPadding() + 8.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(events) { event ->
                ReligiousEventItem(event = event)
            }
        }
    }
}

@Composable
fun ReligiousEventItem(event: LocalReligiousEvent) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = GoldPrimary,
                shape = RoundedCornerShape(16.dp)
            )
            .clip(RoundedCornerShape(16.dp))
            .background(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color(0xFF0F3018), 
                        DarkGreen
                    )
                )
            )
            .padding(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            // Icon
            Icon(
                imageVector = ImageVector.vectorResource(id = event.iconRes),
                contentDescription = null,
                tint = GoldPrimary,
                modifier = Modifier.size(32.dp)
            )

            Spacer(modifier = Modifier.width(16.dp))

            // Title
            Text(
                text = event.title,
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )

            // Date
            Text(
                text = event.date,
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.End
            )
        }
    }
}

@Preview(
    showBackground = true,
    showSystemUi = true,
    device = "spec:width=393dp,height=851dp,dpi=420"
)
@Composable
fun CalendarScreenPreview() {
    CalendarScreen()
}
