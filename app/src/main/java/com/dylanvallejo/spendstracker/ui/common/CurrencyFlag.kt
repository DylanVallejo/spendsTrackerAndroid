package com.dylanvallejo.spendstracker.ui.common

import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.dylanvallejo.spendstracker.domain.model.CurrencyFlags

@Composable
fun CurrencyFlag(
    currencyCode: String,
    modifier: Modifier = Modifier,
    size: Dp = 20.dp,
    shape: Shape = CircleShape
) {
    val flagUrl = CurrencyFlags.flagUrl(currencyCode)
    if (flagUrl != null) {
        AsyncImage(
            model = flagUrl,
            contentDescription = "Bandera de $currencyCode",
            modifier = modifier
                .size(size)
                .clip(shape)
        )
    } else {
        Icon(
            imageVector = Icons.Filled.Public,
            contentDescription = "Moneda $currencyCode",
            modifier = modifier.size(size),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
