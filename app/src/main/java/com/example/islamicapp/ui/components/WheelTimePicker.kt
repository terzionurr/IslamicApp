package com.example.islamicapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.islamicapp.ui.theme.GoldAccent
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

@Composable
fun WheelTimePicker(
    currentMinutes: Int,
    onMinutesChanged: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val items = remember { 
        listOf(0) + (5..60 step 5).toList() 
    }
    val itemHeight = 44.dp
    val visibleItemsCount = 3
    
    val initialIndex = remember { items.indexOf(currentMinutes).coerceAtLeast(0) }
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = initialIndex)
    val snapFlingBehavior = rememberSnapFlingBehavior(lazyListState = listState)

    // Sync from external changes - only when not scrolling
    LaunchedEffect(currentMinutes) {
        if (!listState.isScrollInProgress) {
            val targetIndex = items.indexOf(currentMinutes).coerceAtLeast(0)
            if (targetIndex >= 0 && listState.firstVisibleItemIndex != targetIndex) {
                listState.scrollToItem(targetIndex)
            }
        }
    }

    // Emit changes back to caller only when scroll settles definitely
    LaunchedEffect(listState.isScrollInProgress) {
        if (!listState.isScrollInProgress) {
            val currentIndex = listState.firstVisibleItemIndex.coerceIn(0, items.size - 1)
            val newValue = items[currentIndex]
            if (newValue != currentMinutes) {
                onMinutesChanged(newValue)
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(itemHeight * visibleItemsCount)
            .background(Color.Transparent),
        contentAlignment = Alignment.Center
    ) {
        // Selection highlight overlay
        Box(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .height(itemHeight)
                .background(Color.White.copy(alpha = 0.05f), RoundedCornerShape(8.dp))
        )
        
        LazyColumn(
            state = listState,
            flingBehavior = snapFlingBehavior,
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Padding items at the top and bottom to center the content
            item { androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(itemHeight)) }
            
            items(items.size) { index ->
                val minute = items[index]
                val isSelected by remember {
                    derivedStateOf { listState.firstVisibleItemIndex == index }
                }
                
                val label = if (minute == 0) "Ezan Vakti" else "$minute dk kala"
                
                Box(
                    modifier = Modifier
                        .height(itemHeight)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        color = if (isSelected) GoldAccent else Color.White.copy(alpha = 0.4f),
                        fontSize = if (isSelected) 18.sp else 15.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        modifier = Modifier.alpha(if (isSelected) 1f else 0.6f)
                    )
                }
            }
            
            item { androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(itemHeight)) }
        }
    }
}
