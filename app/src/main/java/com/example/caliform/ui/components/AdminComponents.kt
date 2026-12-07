package com.example.caliform.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.caliform.i18n.LocalAppLanguage
import com.example.caliform.i18n.LocalAppStrings
import com.example.caliform.model.SystemControlState
import com.example.caliform.model.UserProfile
import com.example.caliform.model.calcularConquistas
import com.example.ui.theme.CaliBorder
import com.example.ui.theme.CaliBrightRed
import com.example.ui.theme.CaliSurfaceCard
import com.example.ui.theme.CaliSurfaceDark
import com.example.ui.theme.CaliSurfaceElevated
import com.example.ui.theme.CaliTextAccentRed
import com.example.ui.theme.CaliTextPrimary
import com.example.ui.theme.CaliTextSecondary
import com.example.ui.theme.CaliThemeOrange
import com.example.ui.theme.CaliThemeRed
import java.text.SimpleDateFormat
import java.util.Date

@Composable
fun BannedAccountScreen(
    user: UserProfile,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val locale = LocalAppLanguage.current.javaLocale()
    val dateStr = remember(user.banAtMillis, locale) {
        if (user.banAtMillis > 0L) {
            SimpleDateFormat("dd/MM/yyyy HH:mm", locale).format(Date(user.banAtMillis))
        } else ""
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(CaliSurfaceDark)
            .padding(24.dp)
            .testTag("banned_account_screen"),
        contentAlignment = Alignment.Center
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = CaliSurfaceCard),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.5.dp, CaliBrightRed, RoundedCornerShape(20.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Block,
                    contentDescription = strings.bannedScreenTitle,
                    tint = CaliBrightRed,
                    modifier = Modifier.size(48.dp)
                )
                Text(
                    text = strings.bannedScreenTitle,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    color = CaliTextAccentRed,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = strings.bannedScreenSubtitle,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = CaliTextSecondary,
                    textAlign = TextAlign.Center,
                    lineHeight = 20.sp
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(CaliSurfaceElevated)
                        .border(1.dp, CaliBorder, RoundedCornerShape(12.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = strings.bannedReasonHeader,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        color = CaliThemeOrange
                    )
                    Text(
                        text = user.banMotivo.ifBlank { strings.adminBanReasonPlaceholder },
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = CaliTextPrimary
                    )
                    if (dateStr.isNotBlank()) {
                        Text(
                            text = dateStr,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = CaliTextSecondary
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Button(
                    onClick = onLogout,
                    colors = ButtonDefaults.buttonColors(containerColor = CaliThemeRed),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("banned_logout_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                        contentDescription = strings.logoutDesc,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = strings.logoutButton,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
fun MaintenanceBanner(
    systemState: SystemControlState,
    modifier: Modifier = Modifier
) {
    if (!systemState.modoManutencao) return
    val strings = LocalAppStrings.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(CaliThemeOrange.copy(alpha = 0.16f))
            .border(1.dp, CaliThemeOrange)
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .testTag("maintenance_mode_banner"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = Icons.Default.Build,
            contentDescription = strings.maintenanceBannerTitle,
            tint = CaliThemeOrange,
            modifier = Modifier.size(20.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = strings.maintenanceBannerTitle,
                fontSize = 12.sp,
                fontWeight = FontWeight.Black,
                color = CaliThemeOrange
            )
            if (systemState.manutencaoMensagem.isNotBlank()) {
                Text(
                    text = systemState.manutencaoMensagem,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = CaliTextPrimary
                )
            }
        }
    }
}

@Composable
fun PinnedNoticeCard(
    systemState: SystemControlState,
    modifier: Modifier = Modifier
) {
    if (!systemState.avisoDestaqueAtivo ||
        (systemState.avisoDestaqueTitulo.isBlank() && systemState.avisoDestaqueTexto.isBlank())
    ) return

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(CaliBrightRed.copy(alpha = 0.14f))
            .border(1.dp, CaliBrightRed, RoundedCornerShape(12.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .testTag("pinned_admin_notice_card"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = Icons.Default.Campaign,
            contentDescription = systemState.avisoDestaqueTitulo,
            tint = CaliBrightRed,
            modifier = Modifier.size(22.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            if (systemState.avisoDestaqueTitulo.isNotBlank()) {
                Text(
                    text = systemState.avisoDestaqueTitulo,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Black,
                    color = CaliTextAccentRed
                )
            }
            if (systemState.avisoDestaqueTexto.isNotBlank()) {
                Text(
                    text = systemState.avisoDestaqueTexto,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = CaliTextPrimary,
                    lineHeight = 17.sp
                )
            }
        }
    }
}

@Composable
fun AdminAccessDeniedView(
    onBackHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(CaliSurfaceDark)
            .padding(24.dp)
            .testTag("admin_access_denied_screen"),
        contentAlignment = Alignment.Center
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = CaliSurfaceCard),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, CaliBrightRed, RoundedCornerShape(18.dp))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Security,
                    contentDescription = strings.adminAccessDeniedTitle,
                    tint = CaliBrightRed,
                    modifier = Modifier.size(40.dp)
                )
                Text(
                    text = strings.adminAccessDeniedTitle,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    color = CaliTextAccentRed,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = strings.adminAccessDeniedBody,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = CaliTextSecondary,
                    textAlign = TextAlign.Center
                )
                Button(
                    onClick = onBackHome,
                    colors = ButtonDefaults.buttonColors(containerColor = CaliThemeRed),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("admin_access_denied_back_button")
                ) {
                    Text(
                        text = strings.adminBackHomeButton,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
fun AdminBanReasonDialog(
    targetCount: Int,
    onConfirmBan: (reason: String) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    var reason by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CaliSurfaceCard,
        title = {
            Text(
                text = strings.adminConfirmBanTitle,
                fontSize = 17.sp,
                fontWeight = FontWeight.Black,
                color = CaliTextAccentRed
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = strings.adminConfirmBanBodyFmt.replace("{count}", targetCount.toString()),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = CaliTextPrimary
                )
                OutlinedTextField(
                    value = reason,
                    onValueChange = { if (it.length <= 300) reason = it },
                    label = {
                        Text(
                            text = strings.adminBanReasonLabel,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    placeholder = {
                        Text(
                            text = strings.adminBanReasonPlaceholder,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = CaliTextSecondary
                        )
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CaliThemeOrange,
                        unfocusedBorderColor = CaliBorder,
                        focusedTextColor = CaliTextPrimary,
                        unfocusedTextColor = CaliTextPrimary,
                        focusedContainerColor = CaliSurfaceDark,
                        unfocusedContainerColor = CaliSurfaceDark
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("admin_ban_reason_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirmBan(reason) },
                colors = ButtonDefaults.buttonColors(containerColor = CaliThemeRed),
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("admin_confirm_ban_button")
            ) {
                Text(
                    text = strings.adminActionBan,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
            ) {
                Text(
                    text = strings.cancelAction,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = CaliTextSecondary
                )
            }
        }
    )
}

@Composable
fun AdminDoubleConfirmDeleteDialog(
    targetCount: Int,
    step: Int,
    onAdvanceToStep2: () -> Unit,
    onConfirmDelete: () -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    val isStep2 = step >= 2
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CaliSurfaceCard,
        icon = {
            Icon(
                imageVector = if (isStep2) Icons.Default.DeleteForever else Icons.Default.Warning,
                contentDescription = null,
                tint = CaliBrightRed,
                modifier = Modifier.size(28.dp)
            )
        },
        title = {
            Text(
                text = if (isStep2) strings.adminConfirmDeleteStep2Title else strings.adminConfirmDeleteStep1Title,
                fontSize = 17.sp,
                fontWeight = FontWeight.Black,
                color = CaliTextAccentRed
            )
        },
        text = {
            Text(
                text = if (isStep2) {
                    strings.adminConfirmDeleteStep2Body
                } else {
                    strings.adminConfirmDeleteStep1BodyFmt.replace("{count}", targetCount.toString())
                },
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = CaliTextPrimary,
                lineHeight = 19.sp
            )
        },
        confirmButton = {
            Button(
                onClick = { if (isStep2) onConfirmDelete() else onAdvanceToStep2() },
                colors = ButtonDefaults.buttonColors(containerColor = CaliThemeRed),
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag(if (isStep2) "admin_delete_step2_confirm" else "admin_delete_step1_confirm")
            ) {
                Text(
                    text = strings.adminActionDeleteAccount,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
            ) {
                Text(
                    text = strings.cancelAction,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = CaliTextSecondary
                )
            }
        }
    )
}

@Composable
fun AdminResetRankingDialog(
    onConfirmReset: () -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    var typedWord by remember { mutableStateOf("") }
    val requiredWord = strings.adminResetConfirmWord
    val matches = typedWord.trim().equals(requiredWord, ignoreCase = true)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CaliSurfaceCard,
        title = {
            Text(
                text = strings.adminResetRankingTitle,
                fontSize = 17.sp,
                fontWeight = FontWeight.Black,
                color = CaliTextAccentRed
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = strings.adminResetRankingSub,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = CaliTextPrimary
                )
                Text(
                    text = strings.adminResetConfirmWordHint,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = CaliThemeOrange
                )
                OutlinedTextField(
                    value = typedWord,
                    onValueChange = { typedWord = it },
                    singleLine = true,
                    placeholder = {
                        Text(
                            text = requiredWord,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = CaliTextSecondary
                        )
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CaliThemeRed,
                        unfocusedBorderColor = CaliBorder,
                        focusedTextColor = CaliTextPrimary,
                        unfocusedTextColor = CaliTextPrimary,
                        focusedContainerColor = CaliSurfaceDark,
                        unfocusedContainerColor = CaliSurfaceDark
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("admin_reset_ranking_confirm_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirmReset,
                enabled = matches,
                colors = ButtonDefaults.buttonColors(containerColor = CaliThemeRed),
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("admin_reset_ranking_confirm_button")
            ) {
                Text(
                    text = strings.adminResetRankingButton,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
            ) {
                Text(
                    text = strings.cancelAction,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = CaliTextSecondary
                )
            }
        }
    )
}

@Composable
fun AdminAdjustUserDialog(
    targetUser: UserProfile,
    onSave: (totalPoints: Int, weeklyPoints: Int, manualAchievementIds: List<String>) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    var weeklyInput by remember(targetUser.id) { mutableStateOf(targetUser.weeklyPoints.toString()) }
    var totalInput by remember(targetUser.id) { mutableStateOf(targetUser.rankingPoints.toString()) }
    val allAchievements = remember(targetUser.id) { calcularConquistas(targetUser, null) }
    val selectedManualIds = remember(targetUser.id) {
        mutableStateListOf<String>().apply { addAll(targetUser.conquistasManuais) }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CaliSurfaceCard,
        title = {
            Text(
                text = "${strings.adminAdjustTitle}: ${targetUser.name}",
                fontSize = 16.sp,
                fontWeight = FontWeight.Black,
                color = CaliThemeOrange,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 380.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = weeklyInput,
                    onValueChange = { if (it.all { c -> c.isDigit() } && it.length <= 7) weeklyInput = it },
                    label = {
                        Text(
                            text = strings.adminAdjustWeeklyPointsLabel,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CaliThemeOrange,
                        unfocusedBorderColor = CaliBorder,
                        focusedTextColor = CaliTextPrimary,
                        unfocusedTextColor = CaliTextPrimary,
                        focusedContainerColor = CaliSurfaceDark,
                        unfocusedContainerColor = CaliSurfaceDark
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("admin_adjust_weekly_input")
                )
                OutlinedTextField(
                    value = totalInput,
                    onValueChange = { if (it.all { c -> c.isDigit() } && it.length <= 8) totalInput = it },
                    label = {
                        Text(
                            text = strings.adminAdjustTotalPointsLabel,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CaliThemeOrange,
                        unfocusedBorderColor = CaliBorder,
                        focusedTextColor = CaliTextPrimary,
                        unfocusedTextColor = CaliTextPrimary,
                        focusedContainerColor = CaliSurfaceDark,
                        unfocusedContainerColor = CaliSurfaceDark
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("admin_adjust_total_input")
                )
                Text(
                    text = strings.adminAdjustManualAchievements,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black,
                    color = CaliThemeOrange
                )
                allAchievements.forEach { conquista ->
                    val checked = conquista.id in selectedManualIds
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(CaliSurfaceElevated)
                            .border(1.dp, CaliBorder, RoundedCornerShape(10.dp))
                            .clickable {
                                if (checked) selectedManualIds.remove(conquista.id)
                                else selectedManualIds.add(conquista.id)
                            }
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = checked,
                            onCheckedChange = { next ->
                                if (next) {
                                    if (!checked) selectedManualIds.add(conquista.id)
                                } else {
                                    selectedManualIds.remove(conquista.id)
                                }
                            },
                            colors = CheckboxDefaults.colors(
                                checkedColor = CaliThemeOrange,
                                checkmarkColor = Color.White,
                                uncheckedColor = CaliTextSecondary
                            )
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = conquista.titulo,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = CaliTextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val weekly = weeklyInput.toIntOrNull() ?: targetUser.weeklyPoints
                    val total = totalInput.toIntOrNull() ?: targetUser.rankingPoints
                    onSave(total, weekly, selectedManualIds.toList())
                },
                colors = ButtonDefaults.buttonColors(containerColor = CaliThemeRed),
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("admin_adjust_save_button")
            ) {
                Text(
                    text = strings.adminSaveChanges,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
            ) {
                Text(
                    text = strings.cancelAction,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = CaliTextSecondary
                )
            }
        }
    )
}
