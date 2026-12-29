package com.example.tradernetstocks.core.ui.compose.views

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.tradernetstocks.core.ui.compose.theme.TradernetTheme

@Composable
fun DefaultErrorScreen(
    modifier: Modifier = Modifier,
    title: String,
    message: String,
    buttonText: String,
    onButtonClick: () -> Unit,
) {
    Column(
        modifier = modifier.padding(horizontal = 32.dp),
        verticalArrangement = Arrangement.spacedBy(
            space = 8.dp,
            alignment = Alignment.CenterVertically
        ),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = TradernetTheme.colors.textPrimary,
            textAlign = TextAlign.Center,
        )

        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = TradernetTheme.colors.textSecondary,
            textAlign = TextAlign.Center,
        )

        Button(
            modifier = Modifier
                .wrapContentWidth()
                .padding(top = 8.dp),
            onClick = onButtonClick,
            colors = ButtonDefaults.buttonColors(
                containerColor = TradernetTheme.colors.accent,
                contentColor = TradernetTheme.colors.textOnAccent,
            ),
        ) {
            Text(text = buttonText)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DefaultErrorScreenPreview() {
    TradernetTheme {
        DefaultErrorScreen(
            title = "Не удалось загрузить данные",
            message = "Проверьте подключение к интернету",
            buttonText = "Повторить",
            onButtonClick = {},
        )
    }
}
