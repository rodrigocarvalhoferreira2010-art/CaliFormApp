package com.example.caliform.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.caliform.i18n.LocalAppStrings
import com.example.caliform.model.AthleteClass
import com.example.caliform.model.UserProfile
import com.example.ui.theme.CaliBorder
import com.example.ui.theme.CaliSurfaceCard
import com.example.ui.theme.CaliSurfaceDark
import com.example.ui.theme.CaliSurfaceElevated
import com.example.ui.theme.CaliTextMuted
import com.example.ui.theme.CaliTextPrimary
import com.example.ui.theme.CaliTextSecondary
import com.example.ui.theme.LocalCaliColors

@Composable
fun AthleteClassAndMedalsCard(
    currentUser: UserProfile,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val athleteClass = currentUser.athleteClass
    val classDisplayName = strings.athleteClassLabel(athleteClass)
    val isDarkTheme = LocalCaliColors.current.isDark
    val classColor = Color(athleteClass.colorHex)
    val accentColor = if (isDarkTheme) Color(athleteClass.accentHex) else Color(athleteClass.colorHex)
    val nextClass = athleteClass.nextClass()
    val requiredPc = athleteClass.requiredPcForNext

    val targetProgress = if (requiredPc == null || requiredPc <= 0) {
        1f
    } else {
        (currentUser.classPoints.toFloat() / requiredPc.toFloat()).coerceIn(0f, 1f)
    }
    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = tween(durationMillis = 450),
        label = "class_progress_anim"
    )

    Card(
        colors = CardDefaults.cardColors(containerColor = CaliSurfaceCard),
        shape = RoundedCornerShape(18.dp),
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, classColor.copy(alpha = 0.55f), RoundedCornerShape(18.dp))
            .testTag("athlete_class_card")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // 1. Insígnia e Nome da Classe Atual
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    ClassEmblemCrest(
                        athleteClass = athleteClass,
                        modifier = Modifier.size(54.dp)
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = strings.currentClassHeader,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            color = classColor,
                            letterSpacing = 0.8.sp
                        )
                        Text(
                            text = classDisplayName,
                            fontSize = 21.sp,
                            fontWeight = FontWeight.Black,
                            color = CaliTextPrimary
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(classColor.copy(alpha = 0.16f))
                        .border(1.dp, classColor.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = if (nextClass != null) {
                            "${strings.nextClassPrefix} ${strings.athleteClassLabel(nextClass)}"
                        } else {
                            strings.maxClassLabel
                        },
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = accentColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 2. Barra de Progresso de PC da Classe
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.formatClassProgressText(
                        classPoints = currentUser.classPoints,
                        requiredPc = requiredPc,
                        nextClass = nextClass
                    ),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = CaliTextPrimary
                )
                Text(
                    text = "${(targetProgress * 100).toInt()}%",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black,
                    color = accentColor
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(CaliSurfaceDark)
                    .border(1.dp, CaliBorder, RoundedCornerShape(6.dp))
                    .testTag("class_progress_bar")
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedProgress)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(6.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(classColor, accentColor)
                            )
                        )
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 3. Sala de Medalhas
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(CaliSurfaceElevated)
                    .border(1.dp, CaliBorder, RoundedCornerShape(14.dp))
                    .padding(12.dp)
                    .testTag("medal_room_card")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.medalRoomHeader,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        color = CaliTextSecondary,
                        letterSpacing = 0.8.sp
                    )
                    val totalMedals = currentUser.goldMedals + currentUser.silverMedals + currentUser.bronzeMedals
                    Text(
                        text = "$totalMedals ${strings.totalSuffix}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = CaliTextMuted
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MedalTile(
                        placeLabel = strings.podiumPlace1,
                        medalName = strings.medalGoldName,
                        count = currentUser.goldMedals,
                        medalColor = if (isDarkTheme) Color(0xFFFBBF24) else Color(0xFFB45309),
                        modifier = Modifier.weight(1f)
                    )
                    MedalTile(
                        placeLabel = strings.podiumPlace2,
                        medalName = strings.medalSilverName,
                        count = currentUser.silverMedals,
                        medalColor = if (isDarkTheme) Color(0xFFCBD5E1) else Color(0xFF475569),
                        modifier = Modifier.weight(1f)
                    )
                    MedalTile(
                        placeLabel = strings.podiumPlace3,
                        medalName = strings.medalBronzeName,
                        count = currentUser.bronzeMedals,
                        medalColor = if (isDarkTheme) Color(0xFFCD7F32) else Color(0xFF9A3412),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun ClassEmblemCrest(
    athleteClass: AthleteClass,
    modifier: Modifier = Modifier
) {
    val primary = Color(athleteClass.colorHex)
    val accent = Color(athleteClass.accentHex)
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val shieldPath = Path().apply {
                moveTo(w * 0.5f, h * 0.04f)
                lineTo(w * 0.92f, h * 0.24f)
                lineTo(w * 0.85f, h * 0.72f)
                lineTo(w * 0.5f, h * 0.96f)
                lineTo(w * 0.15f, h * 0.72f)
                lineTo(w * 0.08f, h * 0.24f)
                close()
            }
            drawPath(
                path = shieldPath,
                brush = Brush.linearGradient(
                    colors = listOf(primary.copy(alpha = 0.35f), accent.copy(alpha = 0.16f)),
                    start = Offset(0f, 0f),
                    end = Offset(w, h)
                )
            )
            drawPath(
                path = shieldPath,
                color = primary,
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = w * 0.055f)
            )
        }

        val strings = LocalAppStrings.current
        Icon(
            imageVector = when (athleteClass) {
                AthleteClass.DIAMANTE -> Icons.Default.Diamond
                AthleteClass.ESMERALDA, AthleteClass.PLATINA -> Icons.Default.WorkspacePremium
                else -> Icons.Default.MilitaryTech
            },
            contentDescription = strings.athleteClassLabel(athleteClass),
            tint = accent,
            modifier = Modifier.size(26.dp)
        )
    }
}

@Composable
private fun MedalTile(
    placeLabel: String,
    medalName: String,
    count: Int,
    medalColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(CaliSurfaceDark)
            .border(1.dp, medalColor.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
            .padding(vertical = 10.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(medalColor.copy(alpha = 0.18f))
                .border(1.dp, medalColor, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.EmojiEvents,
                contentDescription = medalName,
                tint = medalColor,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "${count}x",
            fontSize = 17.sp,
            fontWeight = FontWeight.Black,
            color = CaliTextPrimary
        )
        Text(
            text = "$placeLabel • $medalName",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = medalColor,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun ClassMiniBadge(
    athleteClass: AthleteClass,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val isDarkTheme = LocalCaliColors.current.isDark
    val classColor = Color(athleteClass.colorHex)
    val accentColor = if (isDarkTheme) Color(athleteClass.accentHex) else Color(athleteClass.colorHex)
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(classColor.copy(alpha = 0.16f))
            .border(1.dp, classColor.copy(alpha = 0.6f), RoundedCornerShape(6.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(accentColor)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = strings.athleteClassLabel(athleteClass),
            fontSize = 12.sp,
            fontWeight = FontWeight.ExtraBold,
            color = accentColor,
            maxLines = 1
        )
    }
}
