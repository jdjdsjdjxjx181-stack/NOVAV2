package com.nova.browser.ui

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.unit.Dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Parse a user-configurable #RRGGBB or #AARRGGBB value safely. */
internal fun colorFromHex(value: String): Color {
    val normalized = value.trim().let { if (it.startsWith("#")) it else "#$it" }
    return runCatching { Color(android.graphics.Color.parseColor(normalized)) }
        .getOrElse { Color(0xFFF5F1FF) }
}

/** Loads a custom assistant avatar from its persisted content URI. */
@Composable
internal fun UriAvatar(
    uri: String,
    size: Dp,
    fallbackColor: String
) {
    val context = LocalContext.current
    val bitmap by produceState<ImageBitmap?>(initialValue = null, key1 = uri) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                decodeSampledImage(context, uri, 512)
            }.getOrNull()
        }
    }

    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(colorFromHex(fallbackColor)),
        contentAlignment = Alignment.Center
    ) {
        bitmap?.let {
            Image(
                bitmap = it,
                contentDescription = "Аватар помощника",
                modifier = Modifier.size(size).clip(CircleShape),
                contentScale = ContentScale.Crop
            )
        }
    }
}

internal fun decodeSampledImage(context: android.content.Context, uri: String, limit: Int): ImageBitmap? {
    val source = Uri.parse(uri)
    if (source.scheme != "content") return null
    val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    fun decode() = context.contentResolver.openInputStream(source)?.use {
        BitmapFactory.decodeStream(it, null, options)
    }
    decode()
    if (options.outWidth <= 0 || options.outHeight <= 0) return null
    val edge = maxOf(options.outWidth, options.outHeight)
    while (edge / options.inSampleSize.coerceAtLeast(1) > limit) {
        options.inSampleSize = options.inSampleSize.coerceAtLeast(1) * 2
    }
    options.inJustDecodeBounds = false
    return decode()?.asImageBitmap()
}
