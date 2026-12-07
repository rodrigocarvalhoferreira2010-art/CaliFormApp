package com.example.caliform.ui.components

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.view.WindowManager
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.caliform.util.ProfileImageUtils
import com.example.ui.theme.CaliBrightRed
import com.example.ui.theme.CaliThemeOrange
import com.example.ui.theme.CaliThemeRed

@Composable
fun ProfilePhotoViewer(
    fotoBase64: String,
    fotoUrl: String = "",
    nome: String,
    closeText: String,
    changePhotoText: String? = null,
    onChangePhotoClick: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val activityWindow = remember(context) { context.findActivity()?.window }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        val dialogWindow = (LocalView.current.parent as? DialogWindowProvider)?.window
        DisposableEffect(activityWindow, dialogWindow) {
            val windows = listOfNotNull(dialogWindow, activityWindow).distinct()
            val prevSecureMap = windows.associateWith { win ->
                (win.attributes.flags and WindowManager.LayoutParams.FLAG_SECURE) != 0
            }
            windows.forEach { it.addFlags(WindowManager.LayoutParams.FLAG_SECURE) }
            onDispose {
                windows.forEach { win ->
                    if (prevSecureMap[win] == false) {
                        win.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
                    }
                }
            }
        }

        val bitmap = remember(fotoBase64) {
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
        var scale by remember { mutableFloatStateOf(1f) }
        var offset by remember { mutableStateOf(Offset.Zero) }

        val zoomModifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTransformGestures { _, pan, zoom, _ ->
                    val nextScale = (scale * zoom).coerceIn(1f, 4f)
                    scale = nextScale
                    if (nextScale <= 1.02f) {
                        offset = Offset.Zero
                    } else {
                        val maxX = size.width * (nextScale - 1f) / 2f
                        val maxY = size.height * (nextScale - 1f) / 2f
                        offset = Offset(
                            x = (offset.x + pan.x).coerceIn(-maxX, maxX),
                            y = (offset.y + pan.y).coerceIn(-maxY, maxY)
                        )
                    }
                }
            }
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                translationX = offset.x
                translationY = offset.y
            }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .testTag("fullscreen_avatar_dialog"),
            contentAlignment = Alignment.Center
        ) {
            when {
                bitmap != null -> {
                    Image(
                        bitmap = bitmap,
                        contentDescription = nome,
                        contentScale = ContentScale.Fit,
                        filterQuality = FilterQuality.High,
                        modifier = zoomModifier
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
                        contentScale = ContentScale.Fit,
                        filterQuality = FilterQuality.High,
                        modifier = zoomModifier,
                        error = {
                            InitialsAvatarFallback(initials = initials)
                        }
                    )
                }
                else -> {
                    InitialsAvatarFallback(initials = initials)
                }
            }

            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = CaliThemeRed),
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp)
                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    .testTag("fullscreen_avatar_close_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = closeText,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = closeText,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            if (onChangePhotoClick != null && !changePhotoText.isNullOrBlank()) {
                Button(
                    onClick = {
                        onDismiss()
                        onChangePhotoClick()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CaliThemeRed),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 24.dp)
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .testTag("fullscreen_avatar_change_photo_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CameraAlt,
                            contentDescription = changePhotoText,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = changePhotoText,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InitialsAvatarFallback(initials: String) {
    Box(
        modifier = Modifier
            .size(220.dp)
            .clip(CircleShape)
            .border(3.dp, CaliBrightRed, CircleShape)
            .background(Brush.linearGradient(listOf(CaliBrightRed, CaliThemeOrange))),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initials,
            fontSize = 68.sp,
            fontWeight = FontWeight.Black,
            color = Color.White
        )
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
