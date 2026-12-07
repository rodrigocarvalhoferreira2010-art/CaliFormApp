package com.example.caliform.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.util.Base64
import java.io.ByteArrayOutputStream
import kotlin.math.min

object ProfileImageUtils {
    const val AVATAR_SIZE_PX = 480
    const val JPEG_QUALITY = 84
    const val MAX_BASE64_LENGTH = 80_000

    private val GOOGLE_SIZE_PARAM_REGEX = Regex("=s\\d+(-[a-zA-Z0-9-]+)?")
    private val GOOGLE_QUERY_SIZE_REGEX = Regex("([?&]sz=)\\d+")

    fun resolveHighResPhotoUrl(rawUrl: String?): String {
        val trimmed = rawUrl?.trim().orEmpty()
        if (trimmed.isBlank()) return ""

        var upgraded = trimmed
            .replace("avatar_thumb.jpg", "avatar_full.jpg")
            .replace("avatar_thumb.jpeg", "avatar_full.jpeg")
            .replace("avatar_thumb.png", "avatar_full.png")
            .replace("avatar_thumb.webp", "avatar_full.webp")
            .replace("_thumb.jpg", "_full.jpg")
            .replace("_thumb.png", "_full.png")

        if (GOOGLE_SIZE_PARAM_REGEX.containsMatchIn(upgraded)) {
            upgraded = GOOGLE_SIZE_PARAM_REGEX.replace(upgraded) { match ->
                val suffix = match.groupValues[1].ifBlank { "-c" }
                "=s1024$suffix"
            }
        } else if (GOOGLE_QUERY_SIZE_REGEX.containsMatchIn(upgraded)) {
            upgraded = GOOGLE_QUERY_SIZE_REGEX.replace(upgraded) { match ->
                "${match.groupValues[1]}1024"
            }
        }

        return upgraded
    }

    fun encodeUriToProfileBase64(context: Context, uri: Uri): String? {
        return runCatching {
            val rawBitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val source = ImageDecoder.createSource(context.contentResolver, uri)
                ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                    decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                    val minSide = min(info.size.width, info.size.height)
                    if (minSide > AVATAR_SIZE_PX * 2) {
                        val sample = (minSide / (AVATAR_SIZE_PX * 2)).coerceAtLeast(1)
                        decoder.setTargetSampleSize(sample)
                    }
                }
            } else {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream)
                }
            } ?: return null

            val encoded = encodeBitmapToProfileBase64(rawBitmap)
            if (!rawBitmap.isRecycled) {
                rawBitmap.recycle()
            }
            encoded.takeIf { it.length <= MAX_BASE64_LENGTH }
        }.getOrNull()
    }

    fun encodeBitmapToProfileBase64(source: Bitmap): String {
        val width = source.width.coerceAtLeast(1)
        val height = source.height.coerceAtLeast(1)
        val side = min(width, height)
        val xOffset = ((width - side) / 2).coerceAtLeast(0)
        val yOffset = ((height - side) / 2).coerceAtLeast(0)

        val squared = if (width != height) {
            Bitmap.createBitmap(source, xOffset, yOffset, side, side)
        } else {
            source
        }

        val scaled = if (squared.width != AVATAR_SIZE_PX || squared.height != AVATAR_SIZE_PX) {
            Bitmap.createScaledBitmap(squared, AVATAR_SIZE_PX, AVATAR_SIZE_PX, true)
        } else {
            squared
        }

        var encoded = ""
        for (quality in listOf(JPEG_QUALITY, 74, 62, 50)) {
            val output = ByteArrayOutputStream()
            scaled.compress(Bitmap.CompressFormat.JPEG, quality, output)
            encoded = Base64.encodeToString(output.toByteArray(), Base64.NO_WRAP)
            if (encoded.length <= MAX_BASE64_LENGTH) {
                break
            }
        }

        if (scaled !== squared && !scaled.isRecycled) {
            scaled.recycle()
        }
        if (squared !== source && !squared.isRecycled) {
            squared.recycle()
        }

        return encoded
    }

    fun decodeBase64ToBitmap(base64: String?): Bitmap? {
        if (base64.isNullOrBlank()) return null
        return runCatching {
            val bytes = Base64.decode(base64, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        }.getOrNull()
    }
}
