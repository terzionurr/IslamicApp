package com.trzonur.islamicapp.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.tooling.preview.Preview
import com.trzonur.islamicapp.ui.theme.PatternGold
import kotlin.math.cos
import kotlin.math.sin

private const val FULL_CIRCLE_DEGREES = 360f
private const val OCTAGON_SIDES = 8
private const val DIAMOND_HALF_FACTOR = 0.5f
private const val DEGREE_TO_RADIAN_FACTOR = Math.PI / 180.0

@Composable
fun IslamicPatternBackground(
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        if (size.minDimension <= 0f) return@Canvas
        val cellSize = size.minDimension / 6f
        val columns: Int = (size.width / cellSize).toInt() + 2
        val rows: Int = (size.height / cellSize).toInt() + 2
        for (row in 0..rows) {
            for (col in 0..columns) {
                val centerX: Float = col * cellSize
                val centerY: Float = row * cellSize
                drawOctagonPattern(
                    center = Offset(centerX, centerY),
                    radius = cellSize * 0.35f
                )
                drawDiamondConnector(
                    center = Offset(centerX + cellSize * DIAMOND_HALF_FACTOR, centerY + cellSize * DIAMOND_HALF_FACTOR),
                    size = cellSize * 0.2f
                )
            }
        }
    }
}

private fun DrawScope.drawOctagonPattern(
    center: Offset,
    radius: Float
) {
    val path = Path()
    for (i in 0 until OCTAGON_SIDES) {
        val angle: Double = (FULL_CIRCLE_DEGREES / OCTAGON_SIDES * i - 22.5) * DEGREE_TO_RADIAN_FACTOR
        val x: Float = center.x + radius * cos(angle).toFloat()
        val y: Float = center.y + radius * sin(angle).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(
        path = path,
        color = PatternGold,
        style = Stroke(width = 1.2f)
    )
}

private fun DrawScope.drawDiamondConnector(
    center: Offset,
    size: Float
) {
    val path = Path().apply {
        moveTo(center.x, center.y - size)
        lineTo(center.x + size, center.y)
        lineTo(center.x, center.y + size)
        lineTo(center.x - size, center.y)
        close()
    }
    drawPath(
        path = path,
        color = PatternGold,
        style = Stroke(width = 0.8f)
    )
}
@Preview (showBackground = true)
@Composable
fun IslamicPatternBackgroundPreview() {
    IslamicPatternBackground()
}

