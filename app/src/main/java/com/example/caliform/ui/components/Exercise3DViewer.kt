package com.example.caliform.ui.components

import android.opengl.GLSurfaceView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.caliform.i18n.LocalAppStrings
import com.example.ui.theme.CaliBorder
import com.example.ui.theme.CaliSurfaceCard
import com.example.ui.theme.CaliSurfaceElevated
import com.example.ui.theme.CaliTextMuted
import com.example.ui.theme.CaliTextPrimary
import com.example.ui.theme.CaliThemeOrange
import com.example.ui.theme.CaliThemeRed
import com.example.ui.theme.LocalCaliColors

@Composable
fun Exercise3DViewer(
    exerciseId: String,
    visualType: String,
    modifier: Modifier = Modifier
        .fillMaxWidth()
        .height(290.dp),
    isPlayingExternal: Boolean? = null,
    compactMode: Boolean = false
) {
    val strings = LocalAppStrings.current
    val caliColors = LocalCaliColors.current
    val isDarkTheme = caliColors.isDark
    val context = LocalContext.current
    val isInspection = LocalInspectionMode.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var internalPlaying by remember(exerciseId) { mutableStateOf(true) }
    val effectivePlaying = isPlayingExternal ?: internalPlaying
    var speedMultiplier by remember { mutableFloatStateOf(1.0f) }
    var yawDegrees by remember(exerciseId) { mutableFloatStateOf(38f) }
    var pitchDegrees by remember(exerciseId) { mutableFloatStateOf(16f) }
    var zoomFactor by remember(exerciseId) { mutableFloatStateOf(1.0f) }
    var isReady by remember { mutableStateOf(isInspection) }

    val renderer = remember {
        Exercise3DGlRenderer(
            initialExerciseId = exerciseId,
            initialVisualType = visualType,
            initialIsDarkTheme = isDarkTheme,
            onFirstFrameRendered = { isReady = true }
        )
    }

    LaunchedEffect(exerciseId, visualType, isDarkTheme, effectivePlaying, speedMultiplier, yawDegrees, pitchDegrees, zoomFactor) {
        renderer.exerciseId = exerciseId
        renderer.visualType = visualType
        renderer.isDarkTheme = isDarkTheme
        renderer.isPlaying = effectivePlaying
        renderer.speedMultiplier = speedMultiplier
        renderer.yawDegrees = yawDegrees
        renderer.pitchDegrees = pitchDegrees
        renderer.zoomFactor = zoomFactor
    }

    val glSurfaceView = remember(context, isInspection) {
        if (isInspection) {
            null
        } else {
            GLSurfaceView(context).apply {
                setEGLContextClientVersion(2)
                preserveEGLContextOnPause = true
                setRenderer(renderer)
                renderMode = GLSurfaceView.RENDERMODE_CONTINUOUSLY
            }
        }
    }

    DisposableEffect(lifecycleOwner, glSurfaceView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> glSurfaceView?.onResume()
                Lifecycle.Event.ON_PAUSE -> glSurfaceView?.onPause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            glSurfaceView?.onPause()
            renderer.release()
        }
    }

    val overlayChipBg = if (isDarkTheme) Color(0xCC22252A) else Color(0xE6FFFFFF)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(CaliSurfaceCard)
            .border(1.dp, CaliBorder, RoundedCornerShape(16.dp))
            .testTag("exercise_3d_viewer")
    ) {
        if (glSurfaceView != null) {
            AndroidView(
                factory = { glSurfaceView },
                modifier = Modifier.fillMaxSize()
            )
        }

        // Camada transparente para capturar gestos 360 e zoom sem conflito com scroll vertical
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(exerciseId) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        yawDegrees = (yawDegrees + pan.x * 0.45f) % 360f
                        pitchDegrees = (pitchDegrees + pan.y * 0.35f).coerceIn(-25f, 70f)
                        zoomFactor = (zoomFactor * zoom).coerceIn(0.65f, 2.1f)
                    }
                }
        )

        if (!isReady) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(CaliSurfaceCard),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(
                        color = CaliThemeOrange,
                        strokeWidth = 3.dp,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = strings.viewer3dLoading,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = CaliTextMuted
                    )
                }
            }
        }

        // Etiqueta superior esquerda: Modelo 3D
        Surface(
            color = overlayChipBg,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(10.dp)
                .border(1.dp, CaliBorder, RoundedCornerShape(10.dp))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.ViewInAr,
                    contentDescription = null,
                    tint = CaliThemeOrange,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = strings.viewer3dBadge,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black,
                    color = CaliTextPrimary
                )
            }
        }

        if (!compactMode) {
            Text(
                text = strings.viewer3dHint,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = CaliTextMuted,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(horizontal = 12.dp, vertical = 12.dp)
            )
        }

        // Barra de controlos inferiores (Play/Pause, 0.5x/1x, Zoom +/-, Repor)
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isPlayingExternal == null) {
                    Surface(
                        color = CaliThemeRed,
                        shape = CircleShape,
                        modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    ) {
                        IconButton(
                            onClick = { internalPlaying = !internalPlaying },
                            modifier = Modifier
                                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                .testTag("viewer3d_play_pause")
                        ) {
                            Icon(
                                imageVector = if (effectivePlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = if (effectivePlaying) strings.viewer3dPauseDesc else strings.viewer3dPlayDesc,
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }

                Surface(
                    onClick = { speedMultiplier = if (speedMultiplier >= 0.9f) 0.5f else 1.0f },
                    color = overlayChipBg,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .defaultMinSize(minWidth = 54.dp, minHeight = 48.dp)
                        .border(1.dp, CaliThemeOrange, RoundedCornerShape(12.dp))
                        .testTag("viewer3d_speed_toggle")
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    ) {
                        Text(
                            text = if (speedMultiplier < 0.9f) "0.5x" else "1x",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            color = CaliThemeOrange
                        )
                    }
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = overlayChipBg,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.border(1.dp, CaliBorder, RoundedCornerShape(12.dp))
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { zoomFactor = (zoomFactor - 0.2f).coerceIn(0.65f, 2.1f) },
                            modifier = Modifier
                                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                .testTag("viewer3d_zoom_out")
                        ) {
                            Icon(
                                imageVector = Icons.Default.ZoomOut,
                                contentDescription = strings.viewer3dZoomOutDesc,
                                tint = CaliTextPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(
                            onClick = { zoomFactor = (zoomFactor + 0.2f).coerceIn(0.65f, 2.1f) },
                            modifier = Modifier
                                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                .testTag("viewer3d_zoom_in")
                        ) {
                            Icon(
                                imageVector = Icons.Default.ZoomIn,
                                contentDescription = strings.viewer3dZoomInDesc,
                                tint = CaliTextPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(
                            onClick = {
                                yawDegrees = 38f
                                pitchDegrees = 16f
                                zoomFactor = 1.0f
                                renderer.resetCamera()
                            },
                            modifier = Modifier
                                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                .testTag("viewer3d_reset_camera")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = strings.viewer3dResetCamDesc,
                                tint = CaliThemeOrange,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
