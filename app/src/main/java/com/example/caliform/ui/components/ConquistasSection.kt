package com.example.caliform.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.caliform.i18n.LocalAppStrings
import com.example.caliform.model.Conquista
import com.example.caliform.model.ConquistaCategoria
import com.example.caliform.model.UserProfile
import com.example.caliform.model.calcularConquistas
import com.example.ui.theme.CaliBorder
import com.example.ui.theme.CaliSurfaceCard
import com.example.ui.theme.CaliSurfaceDark
import com.example.ui.theme.CaliSurfaceElevated
import com.example.ui.theme.CaliTextAccentRed
import com.example.ui.theme.CaliTextMuted
import com.example.ui.theme.CaliTextPrimary
import com.example.ui.theme.CaliThemeOrange
import com.example.ui.theme.CaliThemeRed

@Composable
fun ConquistasSection(
    currentUser: UserProfile,
    posicaoRanking: Int?,
    modifier: Modifier = Modifier,
    onViewMore: (() -> Unit)? = null
) {
    val conquistas = remember(currentUser, posicaoRanking) {
        calcularConquistas(user = currentUser, posicaoRanking = posicaoRanking)
    }
    val unlockedCount = remember(conquistas) { conquistas.count { it.desbloqueada } }
    var selectedCategory by remember { mutableStateOf(ConquistaCategoria.TODAS) }
    var selectedConquista by remember { mutableStateOf<Conquista?>(null) }
    val strings = LocalAppStrings.current

    val displayedConquistas = remember(conquistas, selectedCategory, onViewMore) {
        if (onViewMore != null) {
            prioritizeCompactConquistas(conquistas, limit = 4)
        } else if (selectedCategory == ConquistaCategoria.TODAS) {
            conquistas
        } else {
            conquistas.filter { it.categoria == selectedCategory }
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("conquistas_section")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = strings.achievementsTitle,
                fontSize = 18.sp,
                fontWeight = FontWeight.Black,
                color = CaliThemeOrange
            )

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(CaliSurfaceCard)
                    .border(1.dp, CaliBorder, RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "$unlockedCount / ${conquistas.size}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = CaliTextPrimary
                )
            }
        }

        if (onViewMore == null) {
            Spacer(modifier = Modifier.height(10.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("conquistas_category_tabs")
            ) {
                items(ConquistaCategoria.entries) { category ->
                    val isSelected = selectedCategory == category
                    Box(
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) CaliThemeRed else CaliSurfaceCard)
                            .border(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) CaliThemeRed else CaliBorder,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable { selectedCategory = category }
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                            .testTag("conquista_tab_${category.name}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = strings.conquistaCategoryLabel(category),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color.White else CaliTextPrimary,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        val rows = remember(displayedConquistas) { displayedConquistas.chunked(2) }
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            rows.forEach { rowItems ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowItems.forEach { conquista ->
                        ConquistaGridCard(
                            conquista = conquista,
                            onClick = { selectedConquista = conquista },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .heightIn(min = 178.dp)
                        )
                    }
                    if (rowItems.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        if (onViewMore != null) {
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = onViewMore,
                colors = ButtonDefaults.buttonColors(
                    containerColor = CaliSurfaceCard,
                    contentColor = CaliTextPrimary
                ),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .border(1.dp, CaliThemeOrange, RoundedCornerShape(12.dp))
                    .testTag("conquistas_ver_mais_button")
            ) {
                Text(
                    text = "${strings.achievementsViewMore} (${conquistas.size})",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = CaliThemeOrange
                )
            }
        }
    }

    selectedConquista?.let { conquista ->
        ConquistaDetailDialog(
            conquista = conquista,
            onDismiss = { selectedConquista = null }
        )
    }
}

internal fun prioritizeCompactConquistas(
    conquistas: List<Conquista>,
    limit: Int = 4
): List<Conquista> {
    return conquistas.sortedWith(
        compareByDescending<Conquista> { it.desbloqueada }
            .thenByDescending { it.progressRatio() }
    ).take(limit)
}

@Composable
internal fun ConquistaGridCard(
    conquista: Conquista,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val unlocked = conquista.desbloqueada
    val title = strings.conquistaTitle(conquista)
    val progressText = strings.conquistaProgress(conquista)
    val highlightBorder = if (conquista.id.startsWith("soc_top_") || conquista.id == "div_mestre") {
        CaliThemeOrange
    } else {
        CaliThemeRed
    }
    val cardBorderColor = if (unlocked) highlightBorder else CaliBorder.copy(alpha = 0.7f)
    val lockedIconGray = CaliTextMuted

    Card(
        colors = CardDefaults.cardColors(containerColor = CaliSurfaceCard),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
            .alpha(if (unlocked) 1f else 0.78f)
            .clip(RoundedCornerShape(16.dp))
            .border(
                width = if (unlocked) 1.5.dp else 1.dp,
                color = cardBorderColor,
                shape = RoundedCornerShape(16.dp)
            )
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
            .testTag("conquista_card_${conquista.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(
                                if (unlocked) highlightBorder.copy(alpha = 0.22f)
                                else CaliSurfaceElevated
                            )
                            .border(
                                width = 1.dp,
                                color = if (unlocked) highlightBorder else CaliBorder,
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = conquista.icone,
                            contentDescription = title,
                            tint = if (unlocked) highlightBorder else lockedIconGray,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    if (unlocked) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(CaliThemeRed)
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = strings.achievementUnlockedBadge,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White,
                                maxLines = 1
                            )
                        }
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = strings.achievementLockedDesc,
                            tint = lockedIconGray,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = CaliTextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 19.sp
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Column {
                val ratio = conquista.progressRatio()
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(CaliSurfaceDark)
                        .border(1.dp, CaliBorder.copy(alpha = 0.6f), RoundedCornerShape(4.dp))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(ratio)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(4.dp))
                            .background(
                                if (unlocked) {
                                    Brush.horizontalGradient(listOf(CaliThemeRed, CaliThemeOrange))
                                } else {
                                    Brush.horizontalGradient(listOf(CaliThemeOrange, CaliThemeOrange))
                                }
                            )
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = if (unlocked) strings.achievementCompletedPct else progressText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = CaliTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
internal fun ConquistaDetailDialog(
    conquista: Conquista,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    val unlocked = conquista.desbloqueada
    val accent = if (unlocked) CaliThemeRed else CaliThemeOrange

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CaliSurfaceCard,
        shape = RoundedCornerShape(20.dp),
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.22f))
                        .border(1.5.dp, accent, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = conquista.icone,
                        contentDescription = null,
                        tint = if (unlocked) CaliThemeOrange else CaliTextPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.conquistaTitle(conquista),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        color = CaliTextPrimary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (unlocked) Icons.Rounded.CheckCircle else Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (unlocked) strings.achievementUnlockedBadge else strings.achievementToUnlock,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (unlocked) CaliTextAccentRed else CaliThemeOrange
                        )
                    }
                }
            }
        },
        text = {
            Column {
                Text(
                    text = strings.conquistaDescription(conquista),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = CaliTextPrimary,
                    lineHeight = 20.sp
                )

                Spacer(modifier = Modifier.height(14.dp))

                val ratio = conquista.progressRatio()
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(CaliSurfaceDark)
                        .border(1.dp, CaliBorder, RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = strings.achievementCurrentProgress,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = CaliThemeOrange
                            )
                            Text(
                                text = strings.conquistaProgress(conquista),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = CaliTextPrimary
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(5.dp))
                                .background(CaliSurfaceElevated)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(ratio)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(CaliThemeRed, CaliThemeOrange)
                                        )
                                    )
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = CaliThemeRed),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
                modifier = Modifier
                    .defaultMinSize(minWidth = 96.dp, minHeight = 48.dp)
                    .testTag("conquista_dialog_close_button")
            ) {
                Text(
                    text = strings.closeText,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White
                )
            }
        }
    )
}
