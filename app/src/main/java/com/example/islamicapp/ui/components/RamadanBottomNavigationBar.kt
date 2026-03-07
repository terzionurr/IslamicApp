package com.example.islamicapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.islamicapp.R
import com.example.islamicapp.ui.theme.HtmlSurfaceDark
import com.example.islamicapp.ui.theme.HtmlAccent
import com.example.islamicapp.ui.theme.HtmlPrimary
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset

private const val ICON_SIZE = 24
private const val LABEL_FONT_SIZE = 10

data class BottomNavItem(
    val label: String,
    val icon: ImageVector,
    val isSelected: Boolean = false
)

@Composable
fun RamadanBottomNavigationBar(
    selectedIndex: Int,
    onItemSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val navItems: List<BottomNavItem> = listOf(
        BottomNavItem(label = "Ana Sayfa", icon = Icons.Default.Home),
        BottomNavItem(label = "Dualar", icon = Icons.AutoMirrored.Filled.MenuBook), // Representing folded_hands
        BottomNavItem(label = "Kuran", icon = Icons.AutoMirrored.Filled.MenuBook), // Representing menu_book
        BottomNavItem(label = "Kıble", icon = Icons.Default.Explore), // Representing explore
        BottomNavItem(label = "Takvim", icon = Icons.Default.DateRange)
    )
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(HtmlSurfaceDark)
            .navigationBarsPadding()
            .drawBehind {
                val strokeWidth = 1.dp.toPx()
                drawLine(
                    color = HtmlPrimary.copy(alpha = 0.2f),
                    start = Offset(0f, 0f),
                    end = Offset(size.width, 0f),
                    strokeWidth = strokeWidth
                )
            }
            .padding(vertical = 8.dp, horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        navItems.forEachIndexed { index: Int, item: BottomNavItem ->
            val isSelected: Boolean = index == selectedIndex
            val tintColor: Color = if (isSelected) HtmlAccent else Color.White.copy(alpha = 0.4f)
            
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clickable { onItemSelected(index) }
                    .padding(8.dp) // Touch target padding
            ) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = item.label,
                    tint = tintColor,
                    modifier = Modifier.size(ICON_SIZE.dp)
                )
                Text(
                    text = item.label,
                    color = tintColor,
                    fontSize = LABEL_FONT_SIZE.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                )
            }
        }
    }
}
