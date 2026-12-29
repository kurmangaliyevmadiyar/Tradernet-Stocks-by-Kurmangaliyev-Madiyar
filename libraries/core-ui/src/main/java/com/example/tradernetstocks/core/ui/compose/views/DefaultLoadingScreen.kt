package com.example.tradernetstocks.core.ui.compose.views

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.tradernetstocks.core.ui.compose.theme.TradernetTheme

@Composable
fun DefaultLoadingScreen(
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator(color = TradernetTheme.colors.accent)
    }
}
