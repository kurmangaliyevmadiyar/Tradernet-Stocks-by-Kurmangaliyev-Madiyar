package com.example.tradernetstocks.stocks.presentation.views

import android.os.SystemClock
import androidx.compose.animation.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tradernetstocks.core.ui.compose.theme.TradernetTheme
import com.example.tradernetstocks.stocks.presentation.StockFormatter
import com.example.tradernetstocks.stocks.presentation.StockHighlight

private const val HIGHLIGHT_DURATION_MS = 1_000
private const val TEXT_COLOR_SWITCH_ALPHA = 0.5f

@Composable
internal fun ChangePercentBadge(
    text: String,
    sign: StockFormatter.Sign,
    highlight: StockHighlight?,
) {
    val colors = TradernetTheme.colors
    val textColor = when (sign) {
        StockFormatter.Sign.Positive -> colors.positive
        StockFormatter.Sign.Negative -> colors.negative
        StockFormatter.Sign.Zero -> colors.neutral
    }
    val background = remember { Animatable(Color.Transparent) }

    LaunchedEffect(highlight) {
        val remainingMs =
            if (highlight == null) 0L
            else HIGHLIGHT_DURATION_MS - (SystemClock.elapsedRealtime() - highlight.startedAtMs)

        if (highlight != null && remainingMs > 0) {
            val color = when (highlight.direction) {
                StockHighlight.Direction.Up -> colors.positive
                StockHighlight.Direction.Down -> colors.negative
            }
            background.snapTo(color.copy(alpha = remainingMs.toFloat() / HIGHLIGHT_DURATION_MS))
            background.animateTo(
                targetValue = color.copy(alpha = 0f),
                animationSpec = tween(durationMillis = remainingMs.toInt(), easing = LinearEasing),
            )
        } else {
            background.snapTo(Color.Transparent)
        }
    }

    Text(
        modifier = Modifier
            .background(background.value, RoundedCornerShape(4.dp))
            .padding(horizontal = 4.dp, vertical = 1.dp),
        text = text,
        fontSize = 17.sp,
        maxLines = 1,
        color =
            if (background.value.alpha > TEXT_COLOR_SWITCH_ALPHA) colors.textOnAccent
            else textColor,
    )
}
