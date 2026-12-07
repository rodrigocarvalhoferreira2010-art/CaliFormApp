package com.example.caliform.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsGymnastics
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.caliform.i18n.LocalAppStrings
import com.example.caliform.model.UserProfile
import com.example.ui.theme.CaliBorder
import com.example.ui.theme.CaliBrightRed
import com.example.ui.theme.CaliElectricCyan
import com.example.ui.theme.CaliNeonLime
import com.example.ui.theme.CaliSurfaceCard
import com.example.ui.theme.CaliSurfaceDark
import com.example.ui.theme.CaliSurfaceElevated
import com.example.ui.theme.CaliTextAccentRed
import com.example.ui.theme.CaliTextPrimary
import com.example.ui.theme.CaliTextSecondary
import com.example.ui.theme.CaliThemeOrange

@Composable
fun HamburgerTopBar(
    currentUser: UserProfile,
    isExpanded: Boolean,
    onToggleMenu: () -> Unit,
    currentScreen: String,
    onNavigate: (String) -> Unit,
    onLogout: () -> Unit,
    unreadSocialCount: Int = 0,
    isAdmin: Boolean = false,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val rotation by animateFloatAsState(
        targetValue = if (isExpanded) 90f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "hamburger_rotation"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(CaliSurfaceDark)
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top))
    ) {
        // ================= BARRA SUPERIOR PRINCIPAL =================
        // Margem superior segura + Box centrado para garantir o título exatamente no centro do ecrã
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 12.dp)
        ) {
            // Menu "Hambúrguer" fixo à esquerda
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isExpanded) CaliSurfaceElevated else CaliSurfaceCard)
                    .border(
                        width = 1.5.dp,
                        color = if (isExpanded) CaliNeonLime else CaliBorder,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .clickable(onClick = onToggleMenu)
                    .testTag("hamburger_menu_button"),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier.rotate(rotation),
                    verticalArrangement = Arrangement.spacedBy(4.5.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .width(22.dp)
                            .height(2.5.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(if (isExpanded) CaliNeonLime else CaliTextPrimary)
                    )
                    Box(
                        modifier = Modifier
                            .width(if (isExpanded) 15.dp else 22.dp)
                            .height(2.5.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(if (isExpanded) CaliElectricCyan else CaliTextPrimary)
                    )
                    Box(
                        modifier = Modifier
                            .width(22.dp)
                            .height(2.5.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(if (isExpanded) CaliNeonLime else CaliTextPrimary)
                    )
                }
            }

            // Bloco do Título rigorosamente centrado no ecrã, independente dos elementos laterais
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .align(Alignment.Center)
                    .clickable { onNavigate("workouts") }
            ) {
                CaliformBrandWordmark(
                    fontSize = 22.sp,
                    letterSpacing = 0.5.sp,
                    formColor = CaliTextAccentRed
                )
                Text(
                    text = strings.parkSubtitle,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = CaliTextSecondary,
                    letterSpacing = 0.5.sp
                )
            }

            // Avatar do Aluno e Sequência de Treinos fixos à direita
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(CaliSurfaceCard)
                    .border(1.dp, CaliBorder, RoundedCornerShape(20.dp))
                    .clickable { onNavigate("profile") }
                    .padding(horizontal = 10.dp, vertical = 6.dp)
                    .testTag("topbar_user_profile_button")
            ) {
                AthleteAvatar(
                    fotoBase64 = currentUser.fotoBase64,
                    fotoUrl = currentUser.fotoUrl,
                    nome = currentUser.name,
                    size = 28.dp,
                    borderColor = CaliBrightRed
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "${currentUser.currentStreakDays} ${strings.daysUnit}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = CaliTextPrimary
                )
            }
        }

        // ================= PAINEL EXPANSÍVEL PARA BAIXO COM ANIMAÇÃO DESLIZANTE =================
        AnimatedVisibility(
            visible = isExpanded,
            enter = expandVertically(
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioLowBouncy)
            ) + slideInVertically(
                initialOffsetY = { -it / 3 },
                animationSpec = tween(280)
            ) + fadeIn(animationSpec = tween(220)),
            exit = shrinkVertically(animationSpec = tween(220)) +
                slideOutVertically(targetOffsetY = { -it / 3 }, animationSpec = tween(200)) +
                fadeOut(animationSpec = tween(180))
        ) {
            Surface(
                color = CaliSurfaceDark,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("downward_expanded_menu")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    // Cartão do Perfil Ativo com Pontos de Ranking
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CaliSurfaceCard),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, CaliBorder, RoundedCornerShape(16.dp))
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    AthleteAvatar(
                                        fotoBase64 = currentUser.fotoBase64,
                                        fotoUrl = currentUser.fotoUrl,
                                        nome = currentUser.name,
                                        size = 42.dp,
                                        borderColor = CaliBrightRed
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = currentUser.name,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp,
                                            color = CaliTextPrimary
                                        )
                                        Text(
                                            text = currentUser.studentLevel,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = CaliThemeOrange
                                        )
                                        Text(
                                            text = currentUser.email,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = CaliTextSecondary
                                        )
                                    }
                                }

                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(CaliSurfaceElevated)
                                        .border(1.dp, CaliBorder, RoundedCornerShape(8.dp))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "${currentUser.rankingPoints} ${strings.pointsSuffix}",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Black,
                                        color = CaliThemeOrange
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // Linha de Estatísticas Rápidas
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                StatMiniItem(
                                    label = strings.statWorkouts,
                                    value = "${currentUser.totalWorkoutsCompleted}"
                                )
                                StatMiniItem(
                                    label = strings.statMinutes,
                                    value = "${currentUser.totalMinutesTrained}m"
                                )
                                StatMiniItem(
                                    label = strings.statStreak,
                                    value = "${currentUser.currentStreakDays} ${strings.daysUnit}"
                                )
                                StatMiniItem(
                                    label = strings.statMastered,
                                    value = "${currentUser.masteredExerciseIds.size}"
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = strings.navSectionHeader,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        color = CaliTextSecondary,
                        letterSpacing = 1.2.sp
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ExpandedMenuItem(
                            icon = Icons.Default.FitnessCenter,
                            title = strings.navWorkouts,
                            subtitle = strings.navWorkoutsSub,
                            isSelected = currentScreen == "workouts",
                            modifier = Modifier.weight(1f),
                            onClick = {
                                onToggleMenu()
                                onNavigate("workouts")
                            }
                        )
                        ExpandedMenuItem(
                            icon = Icons.Default.SportsGymnastics,
                            title = strings.navExercises,
                            subtitle = strings.navExercisesSub,
                            isSelected = currentScreen == "exercises",
                            modifier = Modifier.weight(1f),
                            onClick = {
                                onToggleMenu()
                                onNavigate("exercises")
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ExpandedMenuItem(
                            icon = Icons.Default.Chat,
                            title = strings.navCoach,
                            subtitle = strings.navCoachSub,
                            isSelected = currentScreen == "ai_coach",
                            modifier = Modifier.weight(1f),
                            onClick = {
                                onToggleMenu()
                                onNavigate("ai_coach")
                            }
                        )
                        ExpandedMenuItem(
                            icon = Icons.Default.Person,
                            title = strings.navProfile,
                            subtitle = strings.navProfileSub,
                            isSelected = currentScreen == "profile",
                            modifier = Modifier.weight(1f),
                            onClick = {
                                onToggleMenu()
                                onNavigate("profile")
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ExpandedMenuItem(
                            icon = Icons.Default.Groups,
                            title = strings.navContacts,
                            subtitle = strings.navContactsSub,
                            isSelected = currentScreen == "contacts" || currentScreen == "chat",
                            badgeCount = unreadSocialCount,
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("menu_contacts_item"),
                            onClick = {
                                onToggleMenu()
                                onNavigate("contacts")
                            }
                        )
                        ExpandedMenuItem(
                            icon = Icons.Default.Settings,
                            title = strings.navSettings,
                            subtitle = strings.navSettingsSub,
                            isSelected = currentScreen == "settings",
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("menu_settings_item"),
                            onClick = {
                                onToggleMenu()
                                onNavigate("settings")
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    if (isAdmin) {
                        ExpandedMenuItem(
                            icon = Icons.Default.AdminPanelSettings,
                            title = strings.navAdmin,
                            subtitle = strings.navAdminSub,
                            isSelected = currentScreen == "admin",
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("menu_admin_item"),
                            onClick = {
                                onToggleMenu()
                                onNavigate("admin")
                            }
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // ================= BOTÃO DEDICADO DE LOGOUT =================
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFEF4444).copy(alpha = 0.14f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .border(1.dp, Color(0xFFEF4444).copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                            .clickable {
                                onToggleMenu()
                                onLogout()
                            }
                            .testTag("logout_button")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                                contentDescription = strings.logoutDesc,
                                tint = CaliTextAccentRed,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = strings.logoutButton,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black,
                                color = CaliTextAccentRed
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Botão de fechar / recolher o menu
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onToggleMenu)
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowUp,
                            contentDescription = strings.closeText,
                            tint = CaliTextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = strings.closeText,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = CaliTextSecondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatMiniItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            fontWeight = FontWeight.Black,
            fontSize = 14.sp,
            color = CaliTextPrimary
        )
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = CaliTextSecondary
        )
    }
}

@Composable
private fun ExpandedMenuItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    isSelected: Boolean,
    badgeCount: Int = 0,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) CaliSurfaceElevated else CaliSurfaceCard
        ),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .border(
                width = 1.dp,
                color = if (isSelected) CaliNeonLime else CaliBorder,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp)
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (isSelected) CaliNeonLime.copy(alpha = 0.2f) else CaliSurfaceDark),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = if (isSelected) CaliNeonLime else CaliTextPrimary,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = if (isSelected) CaliNeonLime else CaliTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = CaliTextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (badgeCount > 0) {
                Spacer(modifier = Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .defaultMinSize(minWidth = 22.dp, minHeight = 22.dp)
                        .clip(CircleShape)
                        .background(CaliBrightRed)
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (badgeCount > 99) "99+" else badgeCount.toString(),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                }
            }
        }
    }
}
