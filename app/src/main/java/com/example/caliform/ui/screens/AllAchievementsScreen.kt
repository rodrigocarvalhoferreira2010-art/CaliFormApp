package com.example.caliform.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.caliform.i18n.LocalAppStrings
import com.example.caliform.model.Conquista
import com.example.caliform.model.ConquistaCategoria
import com.example.caliform.model.UserProfile
import com.example.caliform.model.calcularConquistas
import com.example.caliform.ui.components.ConquistaDetailDialog
import com.example.caliform.ui.components.ConquistaGridCard
import com.example.ui.theme.CaliBorder
import com.example.ui.theme.CaliSurfaceCard
import com.example.ui.theme.CaliSurfaceDark
import com.example.ui.theme.CaliTextPrimary
import com.example.ui.theme.CaliTextSecondary
import com.example.ui.theme.CaliThemeOrange
import com.example.ui.theme.CaliThemeRed

enum class AchievementStatusFilter {
    ALL,
    UNLOCKED,
    LOCKED
}

internal fun filterAchievements(
    conquistas: List<Conquista>,
    statusFilter: AchievementStatusFilter,
    categoryFilter: ConquistaCategoria
): List<Conquista> {
    return conquistas.filter { item ->
        val matchesStatus = when (statusFilter) {
            AchievementStatusFilter.ALL -> true
            AchievementStatusFilter.UNLOCKED -> item.desbloqueada
            AchievementStatusFilter.LOCKED -> !item.desbloqueada
        }
        val matchesCategory = categoryFilter == ConquistaCategoria.TODAS || item.categoria == categoryFilter
        matchesStatus && matchesCategory
    }
}

@Composable
fun AllAchievementsScreen(
    targetUser: UserProfile,
    posicaoRanking: Int?,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    var statusFilter by remember { mutableStateOf(AchievementStatusFilter.ALL) }
    var categoryFilter by remember { mutableStateOf(ConquistaCategoria.TODAS) }
    var selectedConquista by remember { mutableStateOf<Conquista?>(null) }

    BackHandler(onBack = onBack)

    val allConquistas = remember(targetUser, posicaoRanking) {
        calcularConquistas(user = targetUser, posicaoRanking = posicaoRanking)
    }
    val unlockedCount = remember(allConquistas) { allConquistas.count { it.desbloqueada } }
    val filteredConquistas = remember(allConquistas, statusFilter, categoryFilter) {
        filterAchievements(
            conquistas = allConquistas,
            statusFilter = statusFilter,
            categoryFilter = categoryFilter
        )
    }
    val rows = remember(filteredConquistas) { filteredConquistas.chunked(2) }

    Scaffold(
        containerColor = CaliSurfaceDark,
        contentWindowInsets = WindowInsets.safeDrawing,
        modifier = modifier
            .fillMaxSize()
            .testTag("all_achievements_screen")
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Surface(
                color = CaliSurfaceCard,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, CaliBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                .testTag("all_achievements_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = strings.backDesc,
                                tint = CaliTextPrimary
                            )
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = strings.achievementsScreenTitle,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            color = CaliThemeOrange,
                            maxLines = 1
                        )
                    }

                    Box(
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(CaliSurfaceDark)
                            .border(1.dp, CaliBorder, RoundedCornerShape(10.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "$unlockedCount / ${allConquistas.size}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = CaliTextPrimary
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Filtros de Estado: Todas / Conquistadas / Bloqueadas
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("achievements_status_filters")
                ) {
                    val statusItems = listOf(
                        AchievementStatusFilter.ALL to strings.achievementsFilterAll,
                        AchievementStatusFilter.UNLOCKED to strings.achievementsFilterUnlocked,
                        AchievementStatusFilter.LOCKED to strings.achievementsFilterLocked
                    )
                    items(statusItems) { (filter, label) ->
                        val isSelected = statusFilter == filter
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
                                .clickable { statusFilter = filter }
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                                .testTag("achievements_status_${filter.name}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else CaliTextPrimary,
                                maxLines = 1
                            )
                        }
                    }
                }

                // Filtros por Categoria
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("achievements_category_filters")
                ) {
                    items(ConquistaCategoria.entries) { category ->
                        val isSelected = categoryFilter == category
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
                                .clickable { categoryFilter = category }
                                .padding(horizontal = 14.dp, vertical = 12.dp)
                                .testTag("achievements_category_${category.name}"),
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

            if (rows.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CaliSurfaceCard),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, CaliBorder, RoundedCornerShape(16.dp))
                    ) {
                        Text(
                            text = "${strings.achievementsScreenTitle}: 0",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = CaliTextSecondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp)
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(rows) { rowItems ->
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
