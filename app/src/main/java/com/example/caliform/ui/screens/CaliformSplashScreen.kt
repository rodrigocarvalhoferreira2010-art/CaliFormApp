package com.example.caliform.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.caliform.i18n.LocalAppStrings
import com.example.caliform.ui.components.CaliformBrandWordmark
import com.example.ui.theme.CaliBorder
import com.example.ui.theme.CaliNeonLime
import com.example.ui.theme.CaliSplashDeepBlack
import com.example.ui.theme.CaliSurfaceCard
import com.example.ui.theme.CaliTextMuted
import com.example.ui.theme.CaliTextSecondary
import com.example.ui.theme.CaliThemeOrange

@Composable
fun CaliformSplashScreen(
    message: String? = null,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val resolvedMessage = message ?: strings.splashSyncingAccount
    var progressTarget by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(Unit) {
        progressTarget = 1f
    }

    val animatedProgress by animateFloatAsState(
        targetValue = progressTarget,
        animationSpec = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
        label = "splash_progress"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "pulse_and_shimmer")
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.72f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(850, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_pulse"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(CaliSplashDeepBlack)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .testTag("caliform_splash_screen"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
        ) {
            // Banner oficial CaliForm sem bordas, fundido perfeitamente com o fundo escuro
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth(0.78f)
                    .widthIn(max = 290.dp)
                    .aspectRatio(1f)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.banner_caliform_planche),
                    contentDescription = "CaliForm - Mais Forte a Cada Dia",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Barra de progresso moderna arredondada com preenchimento coral/laranja (0% a 100%)
            Box(
                modifier = Modifier
                    .width(240.dp)
                    .height(10.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(CaliSurfaceCard)
                    .border(1.dp, CaliBorder.copy(alpha = 0.85f), RoundedCornerShape(999.dp))
                    .testTag("splash_progress_bar")
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedProgress.coerceIn(0f, 1f))
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(999.dp))
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    CaliNeonLime,
                                    CaliThemeOrange
                                )
                            )
                        )
                        .graphicsLayer { alpha = glowAlpha }
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Texto discreto por baixo da barra
            Text(
                text = resolvedMessage,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = CaliTextSecondary.copy(alpha = 0.85f),
                letterSpacing = 0.3.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.graphicsLayer { alpha = glowAlpha }
            )
        }

        // Rodapé da Aplicação
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 24.dp)
        ) {
            CaliformBrandWordmark(
                fontSize = 13.sp,
                letterSpacing = 0.6.sp,
                caliColor = CaliTextMuted,
                formColor = CaliThemeOrange,
                suffix = strings.splashFooterSuffix,
                suffixColor = CaliTextMuted
            )
        }
    }
}
