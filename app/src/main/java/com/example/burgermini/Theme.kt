package com.example.burgermini

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object Pal {
    val Bg = Color(0xFFEFE5D2)
    val TrackBg = Color(0xFFE9DDC4)
    val Card = Color(0xFFF7EEE1)
    val Chip = Color(0xFFEBE0CB)
    val Brown = Color(0xFF5B2A17)
    val Soft = Color(0xFF9B7365)
    val Orange = Color(0xFFF58220)
    val Red = Color(0xFFD62300)
    val Line = Color(0xFFE2D6C2)
}

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Pal.Orange,
            onPrimary = Color.White,
            background = Pal.Bg,
            surface = Pal.Card,
            onSurface = Pal.Brown,
            onBackground = Pal.Brown,
        ),
        content = content,
    )
}

/** Показывает картинку из хранилища; пока она грузится (или её нет) — placeholder. */
@Composable
fun StoredImage(
    store: Store,
    name: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Fit,
    placeholder: @Composable androidx.compose.foundation.layout.BoxScope.() -> Unit = {},
) {
    val bmp: ImageBitmap? by produceState<ImageBitmap?>(null, name) {
        value = if (name == null) null else withContext(Dispatchers.IO) {
            store.loadBitmap(name)?.asImageBitmap()
        }
    }
    Box(modifier) {
        val b = bmp
        if (b != null) {
            Image(
                bitmap = b,
                contentDescription = null,
                contentScale = contentScale,
                modifier = Modifier.matchParentSize().testTag("img-loaded"),
            )
        } else {
            placeholder()
        }
    }
}
