package com.example.tradernetstocks.stocks.presentation.views

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImagePainter
import coil3.compose.LocalPlatformContext
import coil3.compose.rememberAsyncImagePainter
import coil3.request.ImageRequest

private const val LOGO_REQUEST_SIZE_PX = 64

@Composable
internal fun StockLogo(url: String) {
    val context = LocalPlatformContext.current
    val request = remember(url) {
        ImageRequest.Builder(context)
            .data(url)
            .size(LOGO_REQUEST_SIZE_PX)
            .build()
    }
    val painter = rememberAsyncImagePainter(request)
    val painterState by painter.state.collectAsState()

    if (painterState is AsyncImagePainter.State.Success) {
        Image(
            modifier = Modifier
                .padding(end = 4.dp)
                .size(16.dp),
            painter = painter,
            contentDescription = null,
        )
    }
}
