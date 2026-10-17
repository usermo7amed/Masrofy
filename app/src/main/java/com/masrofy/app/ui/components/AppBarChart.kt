package com.masrofy.app.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.masrofy.app.ui.theme.LocalChartPalette
import com.masrofy.core.model.MonthlyTrendItem
import kotlin.math.max

/**
 * مكوّن رسم بياني تفاعلي باستخدام Compose Canvas الصافي.
 * يعرض اتجاه المصروفات بأسلوب عصري وأداء عالٍ، بديلاً عن MPAndroidChart.
 */
@Composable
fun AppBarChart(
    trend: List<MonthlyTrendItem>,
    modifier: Modifier = Modifier,
    height: Dp = 180.dp,
) {
    val chartPalette = LocalChartPalette.current
    val primaryColor = chartPalette.primaryBar
    val secondaryColor = chartPalette.secondaryBar
    val axisTextColor = chartPalette.axisText
    val valueTextColor = chartPalette.valueText
    val gridColor = chartPalette.gridLine

    val textMeasurer = rememberTextMeasurer()

    var animationTriggered by remember { mutableStateOf(false) }
    LaunchedEffect(trend) {
        animationTriggered = true
    }

    val animatedProgress by animateFloatAsState(
        targetValue = if (animationTriggered) 1f else 0f,
        animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing),
        label = "bar_animation"
    )

    if (trend.isEmpty()) return

    val maxAmount = trend.maxOfOrNull { it.amount } ?: 0.0
    val yMax = max(maxAmount * 1.3, 10.0) // 30% padding at top

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .padding(top = 16.dp, bottom = 24.dp)
    ) {
        val canvasWidth = size.width
        val canvasHeight = size.height

        // Draw Grid Lines
        val gridLinesCount = 4
        for (i in 0..gridLinesCount) {
            val yPos = canvasHeight - (canvasHeight * (i.toFloat() / gridLinesCount))
            drawLine(
                color = gridColor,
                start = Offset(0f, yPos),
                end = Offset(canvasWidth, yPos),
                strokeWidth = 1.dp.toPx()
            )
        }

        val barCount = trend.size
        val barWidth = (canvasWidth / barCount) * 0.55f
        val spacing = (canvasWidth - (barWidth * barCount)) / (barCount + 1)

        trend.forEachIndexed { index, item ->
            val isLast = index == trend.lastIndex
            val barColor = if (isLast) primaryColor else secondaryColor
            
            val normalizedHeight = (item.amount / yMax).toFloat()
            val targetBarHeight = canvasHeight * normalizedHeight
            val animatedBarHeight = targetBarHeight * animatedProgress

            val xPos = spacing + (index * (barWidth + spacing))
            val yPos = canvasHeight - animatedBarHeight

            // Draw Bar
            drawRoundRect(
                color = barColor,
                topLeft = Offset(xPos, yPos),
                size = Size(barWidth, animatedBarHeight),
                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
            )

            // Draw Value Text
            if (item.amount > 0) {
                val valueString = java.text.NumberFormat.getInstance(java.util.Locale.US).apply {
                    maximumFractionDigits = 2
                    minimumFractionDigits = 0
                }.format(item.amount)
                
                val textLayoutResult = textMeasurer.measure(
                    text = valueString,
                    style = TextStyle(
                        color = valueTextColor,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium
                    )
                )
                val textX = xPos + (barWidth / 2) - (textLayoutResult.size.width / 2)
                val textY = yPos - textLayoutResult.size.height - 8.dp.toPx()
                
                drawText(
                    textMeasurer = textMeasurer,
                    text = valueString,
                    style = TextStyle(
                        color = valueTextColor,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    topLeft = Offset(textX, textY)
                )
            }

            // Draw X-Axis Label
            val labelLayoutResult = textMeasurer.measure(
                text = item.label,
                style = TextStyle(
                    color = axisTextColor,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium
                )
            )
            
            val labelX = xPos + (barWidth / 2) - (labelLayoutResult.size.width / 2)
            val labelY = canvasHeight + 8.dp.toPx()
            
            drawText(
                textMeasurer = textMeasurer,
                text = item.label,
                style = TextStyle(
                    color = axisTextColor,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium
                ),
                topLeft = Offset(labelX, labelY)
            )
        }
    }
}
