package com.flashlearn.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.dp
import com.flashlearn.domain.model.DailyActivity

@Composable
fun ActivityBarChart(
    activities: List<DailyActivity>,
    modifier: Modifier = Modifier
) {
    val max = (activities.maxOfOrNull { it.cardsReviewed } ?: 1).coerceAtLeast(1)
    val barColor = MaterialTheme.colorScheme.primary
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(120.dp)
    ) {
        val barCount = activities.size.coerceAtLeast(1)
        val gap = size.width * 0.02f
        val barWidth = (size.width - gap * (barCount + 1)) / barCount
        val chartHeight = size.height * 0.85f

        activities.forEachIndexed { index, activity ->
            val barHeight = (activity.cardsReviewed.toFloat() / max) * chartHeight
            val left = gap + index * (barWidth + gap)
            val top = size.height - barHeight
            drawRoundRect(
                color = barColor,
                topLeft = Offset(left, top),
                size = Size(barWidth, barHeight.coerceAtLeast(4f)),
                cornerRadius = CornerRadius(4f, 4f)
            )
            if (activity.cardsReviewed == 0) {
                drawRoundRect(
                    color = labelColor.copy(alpha = 0.3f),
                    topLeft = Offset(left, size.height - 4f),
                    size = Size(barWidth, 4f),
                    cornerRadius = CornerRadius(2f, 2f)
                )
            }
        }
    }
}
