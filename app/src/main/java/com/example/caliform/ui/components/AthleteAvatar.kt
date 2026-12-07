package com.example.caliform.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.caliform.util.ProfileImageUtils
import com.example.ui.theme.CaliBrightRed
import com.example.ui.theme.CaliSurfaceCard
import com.example.ui.theme.CaliThemeOrange

@Composable
fun AthleteAvatar(
    fotoBase64: String?,
    nome: String,
    size: Dp,
    modifier: Modifier = Modifier,
    fotoUrl: String? = null,
    borderColor: Color = CaliBrightRed,
    showEditBadge: Boolean = false,
    editBadgeContentDescription: String? = null,
    onClick: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val imageBitmap = remember(fotoBase64) {
        ProfileImageUtils.decodeBase64ToBitmap(fotoBase64)?.asImageBitmap()
    }
    val highResUrl = remember(fotoUrl) {
        ProfileImageUtils.resolveHighResPhotoUrl(fotoUrl)
    }
    val initials = remember(nome) {
        val parts = nome.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
        when {
            parts.size >= 2 -> "${parts[0].first().uppercaseChar()}${parts[1].first().uppercaseChar()}"
            parts.size == 1 -> parts[0].first().uppercaseChar().toString()
            else -> "A"
        }
    }
    val textSp = when {
        size >= 80.dp -> 28.sp
        size >= 60.dp -> 22.sp
        size >= 44.dp -> 16.sp
        else -> 13.sp
    }

    val containerModifier = if (onClick != null) {
        modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick)
    } else {
        modifier
    }

    Box(
        modifier = containerModifier,
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .border(width = 2.dp, color = borderColor, shape = CircleShape)
                .background(
                    Brush.linearGradient(
                        listOf(CaliBrightRed, CaliThemeOrange)
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            when {
                imageBitmap != null -> {
                    Image(
                        bitmap = imageBitmap,
                        contentDescription = nome,
                        contentScale = ContentScale.Crop,
                        filterQuality = FilterQuality.High,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                highResUrl.isNotBlank() -> {
                    SubcomposeAsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(highResUrl)
                            .crossfade(false)
                            .allowHardware(false)
                            .build(),
                        contentDescription = nome,
                        contentScale = ContentScale.Crop,
                        filterQuality = FilterQuality.High,
                        modifier = Modifier.fillMaxSize(),
                        error = {
                            Text(
                                text = initials,
                                fontSize = textSp,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                        }
                    )
                }
                else -> {
                    Text(
                        text = initials,
                        fontSize = textSp,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                }
            }
        }

        if (showEditBadge) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(CaliSurfaceCard)
                    .border(1.5.dp, CaliThemeOrange, CircleShape)
                    .padding(4.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.CameraAlt,
                    contentDescription = editBadgeContentDescription,
                    tint = CaliThemeOrange,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}
