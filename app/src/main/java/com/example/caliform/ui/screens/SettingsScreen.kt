package com.example.caliform.ui.screens

import android.Manifest
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.caliform.data.CaliformPreferences
import com.example.caliform.data.NotificationDiagnosticsSnapshot
import com.example.caliform.i18n.AppLanguage
import com.example.caliform.i18n.LocalAppStrings
import com.example.caliform.location.LocationTimezoneSyncManager
import com.example.caliform.location.TimezoneGeoResolver
import com.example.caliform.model.DifficultyLevel
import com.example.caliform.model.UserProfile
import com.example.caliform.notifications.CaliFormNotificationManager
import com.example.caliform.notifications.NotificationSchedulePlanner
import com.example.caliform.ui.components.AthleteAvatar
import com.example.caliform.ui.components.LanguageSelectorDialog
import com.example.ui.theme.CaliBorder
import com.example.ui.theme.CaliBrightRed
import com.example.ui.theme.CaliSurfaceCard
import com.example.ui.theme.CaliSurfaceDark
import com.example.ui.theme.CaliSurfaceElevated
import com.example.ui.theme.CaliTextAccentRed
import com.example.ui.theme.CaliTextMuted
import com.example.ui.theme.CaliTextPrimary
import com.example.ui.theme.CaliTextSecondary
import com.example.ui.theme.CaliThemeOrange
import com.example.ui.theme.CaliThemeRed
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    currentUser: UserProfile,
    currentLanguage: AppLanguage,
    isDarkTheme: Boolean,
    onSelectTheme: (String) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSelectRestSeconds: (Int) -> Unit,
    onToggleTimerSound: (Boolean) -> Unit,
    onToggleTimerVibration: (Boolean) -> Unit,
    onToggleKeepScreenOn: (Boolean) -> Unit,
    onToggleHabitualEquipment: (String) -> Unit,
    onSelectBaseLevel: (String) -> Unit,
    onSavePhysicalLimitation: (String) -> Unit,
    onToggleAnonymousRanking: (Boolean) -> Unit,
    onUpdateProfilePhotoUri: suspend (Uri) -> Result<Unit> = { Result.success(Unit) },
    onRemoveProfilePhoto: suspend () -> Result<Unit> = { Result.success(Unit) },
    onToggleNotifMessages: (Boolean) -> Unit = {},
    onToggleNotifMotivation: (Boolean) -> Unit = {},
    onToggleNotifUpdates: (Boolean) -> Unit = {},
    notificationDiagnostics: NotificationDiagnosticsSnapshot = NotificationDiagnosticsSnapshot(),
    onSyncLocationTimezone: suspend () -> String = { TimezoneGeoResolver.resolveDeviceFallback().timeZoneId },
    onSelectReminderTime: (Int, Int) -> Unit = { _, _ -> },
    onSendTestNotification: () -> Boolean = { false },
    isAdmin: Boolean = false,
    onOpenAdminPanel: () -> Unit = {},
    onReportBug: suspend (String, String) -> Result<Unit> = { _, _ -> Result.success(Unit) },
    onChangePassword: suspend (String, String, String) -> Result<Unit> = { _, _, _ -> Result.success(Unit) },
    onSendPasswordResetEmail: suspend (String) -> Result<String> = { Result.success(it) },
    onLogout: () -> Unit,
    onDeleteAccount: suspend () -> Result<Unit>,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    var limitationDraft by remember(currentUser.id, currentUser.limitacaoFisica) {
        mutableStateOf(currentUser.limitacaoFisica)
    }

    // 0 = fechado, 1 = primeira confirmação, 2 = segunda confirmação
    var deleteConfirmationStep by remember { mutableIntStateOf(0) }
    var isDeletingAccount by remember { mutableStateOf(false) }
    var isUpdatingPhoto by remember { mutableStateOf(false) }
    var isSyncingLocation by remember { mutableStateOf(false) }
    var showBugReportDialog by remember { mutableStateOf(false) }
    var showChangePasswordDialog by remember { mutableStateOf(false) }
    var showForgotPasswordDialog by remember { mutableStateOf(false) }
    var hasNotifPermission by remember {
        mutableStateOf(CaliFormNotificationManager.hasNotificationPermission(context))
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            isUpdatingPhoto = true
            coroutineScope.launch {
                val res = onUpdateProfilePhotoUri(uri)
                snackbarHostState.showSnackbar(
                    if (res.isSuccess) strings.avatarPhotoUpdatedSnack else strings.avatarPhotoErrorSnack
                )
                isUpdatingPhoto = false
            }
        }
    }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotifPermission = granted
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ ->
        isSyncingLocation = true
        coroutineScope.launch {
            val syncedZone = onSyncLocationTimezone()
            snackbarHostState.showSnackbar(
                strings.settingsNotifSyncSuccessFmt.replace("{zone}", syncedZone)
            )
            isSyncingLocation = false
        }
    }

    Scaffold(
        containerColor = CaliSurfaceDark,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        modifier = modifier.testTag("settings_screen")
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Cabeçalho Principal
            Column {
                Text(
                    text = strings.settingsTitle,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Black,
                    color = CaliThemeOrange
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = strings.settingsSubtitle,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = CaliTextSecondary
                )
            }

            // ================= SECÇÃO 0: FOTO DE PERFIL =================
            SettingsSectionCard(
                icon = Icons.Default.CameraAlt,
                title = strings.settingsProfilePhotoTitle,
                accentColor = CaliBrightRed
            ) {
                Text(
                    text = strings.settingsProfilePhotoSub,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = CaliTextSecondary
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        AthleteAvatar(
                            fotoBase64 = currentUser.fotoBase64,
                            fotoUrl = currentUser.fotoUrl,
                            nome = currentUser.name,
                            size = 64.dp,
                            borderColor = CaliBrightRed,
                            showEditBadge = true,
                            editBadgeContentDescription = strings.avatarChangePhotoDesc,
                            modifier = Modifier.testTag("settings_avatar_picker"),
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                        )
                        if (isUpdatingPhoto) {
                            CircularProgressIndicator(
                                color = CaliThemeOrange,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            enabled = !isUpdatingPhoto,
                            colors = ButtonDefaults.buttonColors(containerColor = CaliBrightRed),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("settings_choose_photo_button")
                        ) {
                            Text(
                                text = strings.settingsChangePhotoButton,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }

                        if (currentUser.fotoBase64.isNotBlank() || currentUser.fotoUrl.isNotBlank()) {
                            OutlinedButton(
                                onClick = {
                                    isUpdatingPhoto = true
                                    coroutineScope.launch {
                                        val res = onRemoveProfilePhoto()
                                        snackbarHostState.showSnackbar(
                                            if (res.isSuccess) strings.avatarPhotoUpdatedSnack else strings.avatarPhotoErrorSnack
                                        )
                                        isUpdatingPhoto = false
                                    }
                                },
                                enabled = !isUpdatingPhoto,
                                shape = RoundedCornerShape(10.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, CaliBorder),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("settings_remove_photo_button")
                            ) {
                                Text(
                                    text = strings.settingsRemovePhotoButton,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CaliTextSecondary
                                )
                            }
                        }
                    }
                }
            }

            // ================= SECÇÃO 1: APARÊNCIA E IDIOMA =================
            SettingsSectionCard(
                icon = if (isDarkTheme) Icons.Default.DarkMode else Icons.Default.LightMode,
                title = strings.settingsSecAppearanceTitle,
                accentColor = CaliThemeOrange
            ) {
                Text(
                    text = strings.settingsThemeLabel,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = CaliTextPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ThemeOptionCard(
                        icon = Icons.Default.DarkMode,
                        label = strings.settingsThemeDark,
                        isSelected = isDarkTheme,
                        onClick = { onSelectTheme("dark") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("theme_dark_button")
                    )
                    ThemeOptionCard(
                        icon = Icons.Default.LightMode,
                        label = strings.settingsThemeLight,
                        isSelected = !isDarkTheme,
                        onClick = { onSelectTheme("light") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("theme_light_button")
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = strings.settingsThemeSyncedNote,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = CaliTextSecondary
                )
            }

            // Seletor de Idiomas Migrado do Perfil
            AccountLanguageSelectorCard(
                currentLanguage = currentLanguage,
                onSelectLanguage = onSelectLanguage
            )

            // ================= SECÇÃO 2: PREFERÊNCIAS DE TREINO E CRONÓMETRO =================
            SettingsSectionCard(
                icon = Icons.Default.Timer,
                title = strings.settingsSecWorkoutTitle,
                accentColor = CaliThemeRed
            ) {
                Text(
                    text = strings.settingsRestTimerLabel,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = CaliTextPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = strings.settingsRestTimerSub,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = CaliTextSecondary
                )
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CaliformPreferences.REST_DURATION_OPTIONS.forEach { sec ->
                        val isSelected = currentUser.descansoPadraoSegundos == sec
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSelected) CaliThemeRed else CaliSurfaceElevated)
                                .border(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) CaliThemeRed else CaliBorder,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable { onSelectRestSeconds(sec) }
                                .testTag("rest_option_${sec}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${sec}s",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Black,
                                color = if (isSelected) Color.White else CaliTextPrimary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                SettingsSwitchRow(
                    icon = Icons.AutoMirrored.Filled.VolumeUp,
                    title = strings.settingsSoundLabel,
                    subtitle = strings.settingsSoundSub,
                    checked = currentUser.somCronometro,
                    onCheckedChange = onToggleTimerSound,
                    testTag = "switch_timer_sound"
                )

                Spacer(modifier = Modifier.height(8.dp))

                SettingsSwitchRow(
                    icon = Icons.Default.Vibration,
                    title = strings.settingsVibrationLabel,
                    subtitle = strings.settingsVibrationSub,
                    checked = currentUser.vibracaoCronometro,
                    onCheckedChange = onToggleTimerVibration,
                    testTag = "switch_timer_vibration"
                )

                Spacer(modifier = Modifier.height(8.dp))

                SettingsSwitchRow(
                    icon = Icons.Default.Visibility,
                    title = strings.settingsKeepScreenLabel,
                    subtitle = strings.settingsKeepScreenSub,
                    checked = currentUser.manterEcraLigado,
                    onCheckedChange = onToggleKeepScreenOn,
                    testTag = "switch_keep_screen_on"
                )
            }

            // ================= SECÇÃO 3: PERFIL DE PARQUE E TREINADOR IA =================
            SettingsSectionCard(
                icon = Icons.Default.FitnessCenter,
                title = strings.settingsSecParkAiTitle,
                accentColor = CaliThemeOrange
            ) {
                Text(
                    text = strings.settingsHabitualEquipmentLabel,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = CaliTextPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = strings.settingsHabitualEquipmentSub,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = CaliTextSecondary
                )
                Spacer(modifier = Modifier.height(10.dp))

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    CaliformPreferences.DEFAULT_EQUIPMENT_LABELS.forEachIndexed { idx, equipLabel ->
                        val isSelected = currentUser.aparelhosHabituais.contains(equipLabel)
                        val displayLabel = CaliformPreferences.labelToEquipment(equipLabel)
                            ?.let { strings.equipmentDisplayLabel(it) }
                            ?: equipLabel
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) CaliThemeRed.copy(alpha = 0.14f) else CaliSurfaceElevated)
                                .border(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) CaliThemeRed else CaliBorder,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable { onToggleHabitualEquipment(equipLabel) }
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                                .testTag("equipment_chip_$idx"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = displayLabel,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = CaliTextPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (isSelected) CaliThemeRed else CaliSurfaceCard)
                                    .border(1.dp, if (isSelected) CaliThemeRed else CaliBorder, RoundedCornerShape(6.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = displayLabel,
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = strings.settingsBaseLevelLabel,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = CaliTextPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CaliformPreferences.BASE_LEVEL_OPTIONS.forEachIndexed { idx, levelRaw ->
                        val isSelected = currentUser.nivelBase == levelRaw
                        val diffEnum = when (levelRaw) {
                            "Avançado" -> DifficultyLevel.ADVANCED
                            "Intermédio" -> DifficultyLevel.INTERMEDIATE
                            else -> DifficultyLevel.BEGINNER
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSelected) CaliThemeOrange else CaliSurfaceElevated)
                                .border(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) CaliThemeOrange else CaliBorder,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable { onSelectBaseLevel(levelRaw) }
                                .padding(horizontal = 6.dp, vertical = 8.dp)
                                .testTag("base_level_$idx"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = strings.difficultyLabel(diffEnum),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black,
                                color = if (isSelected) Color.White else CaliTextPrimary,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.settingsInjuryLabel,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = CaliTextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "${limitationDraft.length}/200",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = CaliTextSecondary
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = strings.settingsInjuryHelper,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = CaliTextSecondary
                )
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = limitationDraft,
                    onValueChange = { if (it.length <= 200) limitationDraft = it },
                    placeholder = {
                        Text(
                            text = strings.settingsInjuryPlaceholder,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = CaliTextMuted
                        )
                    },
                    maxLines = 3,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CaliThemeOrange,
                        unfocusedBorderColor = CaliBorder,
                        focusedTextColor = CaliTextPrimary,
                        unfocusedTextColor = CaliTextPrimary,
                        focusedContainerColor = CaliSurfaceElevated,
                        unfocusedContainerColor = CaliSurfaceElevated
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("injury_limitation_input")
                )

                Spacer(modifier = Modifier.height(10.dp))

                Button(
                    onClick = {
                        onSavePhysicalLimitation(limitationDraft.trim())
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar(strings.settingsInjurySavedSnack)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CaliThemeOrange),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("save_injury_button")
                ) {
                    Text(
                        text = strings.settingsInjurySaveButton,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                }
            }

            // ================= SECÇÃO 3B: NOTIFICAÇÕES E ALERTAS (#FF3B3B) =================
            SettingsSectionCard(
                icon = Icons.Default.Notifications,
                title = strings.settingsSecNotificationsTitle,
                accentColor = CaliBrightRed
            ) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotifPermission) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(CaliBrightRed.copy(alpha = 0.14f))
                            .border(1.dp, CaliBrightRed, RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = strings.settingsNotifPermissionNeeded,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = CaliTextPrimary
                            )
                            Button(
                                onClick = {
                                    notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = CaliBrightRed),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("grant_notifications_permission_button")
                            ) {
                                Text(
                                    text = strings.settingsNotifGrantPermission,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color.White
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                }

                SettingsSwitchRow(
                    icon = Icons.Default.Chat,
                    title = strings.settingsNotifMessagesLabel,
                    subtitle = strings.settingsNotifMessagesSub,
                    checked = currentUser.notifMensagens,
                    onCheckedChange = { enabled ->
                        if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotifPermission) {
                            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                        onToggleNotifMessages(enabled)
                    },
                    activeTrackColor = CaliBrightRed,
                    activeIconTint = CaliBrightRed,
                    testTag = "switch_notif_messages"
                )

                Spacer(modifier = Modifier.height(8.dp))

                SettingsSwitchRow(
                    icon = Icons.Default.NotificationsActive,
                    title = strings.settingsNotifMotivationLabel,
                    subtitle = strings.settingsNotifMotivationSub,
                    checked = currentUser.notifMotivacao,
                    onCheckedChange = { enabled ->
                        if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotifPermission) {
                            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                        onToggleNotifMotivation(enabled)
                    },
                    activeTrackColor = CaliBrightRed,
                    activeIconTint = CaliBrightRed,
                    testTag = "switch_notif_motivation"
                )

                Spacer(modifier = Modifier.height(8.dp))

                SettingsSwitchRow(
                    icon = Icons.Default.SystemUpdate,
                    title = strings.settingsNotifUpdatesLabel,
                    subtitle = strings.settingsNotifUpdatesSub,
                    checked = currentUser.notifAtualizacoes,
                    onCheckedChange = { enabled ->
                        if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotifPermission) {
                            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                        onToggleNotifUpdates(enabled)
                    },
                    activeTrackColor = CaliBrightRed,
                    activeIconTint = CaliBrightRed,
                    testTag = "switch_notif_updates"
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Hora diurna permitida para lembrete diario (08:00 - 21:00; bloqueio noturno 00:00 - 08:00)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Schedule,
                        contentDescription = null,
                        tint = CaliBrightRed,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = strings.settingsNotifReminderTimeLabel,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = CaliTextPrimary
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CaliformPreferences.REMINDER_TIME_OPTIONS.forEach { (hour, minute) ->
                        val selected = currentUser.notifHora == hour && currentUser.notifMinuto == minute
                        val label = NotificationSchedulePlanner.formatHourMinute(hour, minute)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (selected) CaliBrightRed.copy(alpha = 0.22f) else CaliSurfaceElevated
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (selected) CaliBrightRed else CaliBorder,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable { onSelectReminderTime(hour, minute) }
                                .testTag("reminder_time_${hour}_${minute}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (selected) CaliBrightRed else CaliTextPrimary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Cartao de Diagnostico de Fuso Horario, Localizacao e Proximo Disparo
                val activeTz = TimezoneGeoResolver.safeTimeZone(
                    currentUser.zonaHoraria.ifBlank { notificationDiagnostics.timeZoneId }
                )
                val locationDisplay = currentUser.localizacaoTexto.ifBlank {
                    notificationDiagnostics.locationLabel.ifBlank { strings.settingsNotifLocationFallback }
                }
                val nextFormatted = NotificationSchedulePlanner.formatLocalDateTime(
                    millis = notificationDiagnostics.nextScheduledMillis,
                    timeZone = activeTz
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(CaliSurfaceElevated)
                        .border(1.dp, CaliBorder, RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = CaliThemeOrange,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = strings.settingsNotifLocationHeader,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            color = CaliThemeOrange
                        )
                    }
                    Text(
                        text = "${strings.settingsNotifLocationLabel}: $locationDisplay",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = CaliTextPrimary
                    )
                    Text(
                        text = "${strings.settingsNotifTimezoneLabel}: ${activeTz.id} (${TimezoneGeoResolver.formatUtcOffset(activeTz)})",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = CaliTextSecondary
                    )
                    Text(
                        text = "${strings.settingsNotifNextScheduledLabel}: $nextFormatted",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = CaliTextSecondary
                    )
                    Text(
                        text = "${strings.settingsNotifLastDeliveryLabel}: ${notificationDiagnostics.lastDeliveryStatus}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = CaliTextMuted
                    )
                    Text(
                        text = strings.settingsNotifDaytimeRuleNote,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = CaliThemeOrange
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            if (LocationTimezoneSyncManager.hasLocationPermission(context)) {
                                isSyncingLocation = true
                                coroutineScope.launch {
                                    val zone = onSyncLocationTimezone()
                                    snackbarHostState.showSnackbar(
                                        strings.settingsNotifSyncSuccessFmt.replace("{zone}", zone)
                                    )
                                    isSyncingLocation = false
                                }
                            } else {
                                locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                            }
                        },
                        enabled = !isSyncingLocation,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("sync_location_timezone_button")
                    ) {
                        Text(
                            text = if (isSyncingLocation) {
                                strings.settingsNotifSyncingText
                            } else {
                                strings.settingsNotifSyncLocationBtn
                            },
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = CaliTextPrimary,
                            textAlign = TextAlign.Center
                        )
                    }

                    Button(
                        onClick = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotifPermission) {
                                notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                coroutineScope.launch {
                                    snackbarHostState.showSnackbar(strings.settingsNotifTestPermSnack)
                                }
                            } else {
                                val sent = onSendTestNotification()
                                coroutineScope.launch {
                                    snackbarHostState.showSnackbar(
                                        if (sent) strings.settingsNotifTestSentSnack else strings.settingsNotifTestPermSnack
                                    )
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CaliBrightRed),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("test_notification_now_button")
                    ) {
                        Text(
                            text = strings.settingsNotifTestButton,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            // ================= SECCAO ADMIN (APENAS ADMINISTRADORES) =================
            if (isAdmin) {
                SettingsSectionCard(
                    icon = Icons.Default.AdminPanelSettings,
                    title = strings.settingsAdminSecTitle,
                    accentColor = CaliThemeOrange
                ) {
                    Text(
                        text = strings.settingsAdminSecSub,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = CaliTextSecondary,
                        lineHeight = 17.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = onOpenAdminPanel,
                        colors = ButtonDefaults.buttonColors(containerColor = CaliThemeOrange),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("settings_open_admin_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.AdminPanelSettings,
                            contentDescription = strings.settingsAdminOpenButton,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.settingsAdminOpenButton,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                    }
                }
            }

            // ================= SECÇÃO REPORTAR BUG (ENVIAR PARA ADMINS) =================
            SettingsSectionCard(
                icon = Icons.Default.BugReport,
                title = strings.settingsReportBugTitle,
                accentColor = CaliThemeOrange
            ) {
                Text(
                    text = strings.settingsReportBugSub,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = CaliTextSecondary,
                    lineHeight = 17.sp
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = { showBugReportDialog = true },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("settings_report_bug_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.BugReport,
                        contentDescription = strings.settingsReportBugBtn,
                        tint = CaliThemeOrange,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = strings.settingsReportBugBtn,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        color = CaliTextPrimary
                    )
                }
            }

            // ================= SECÇÃO 4: CONTA, PRIVACIDADE E DADOS =================
            SettingsSectionCard(
                icon = Icons.Default.Security,
                title = strings.settingsSecAccountTitle,
                accentColor = CaliThemeRed
            ) {
                SettingsSwitchRow(
                    icon = Icons.Default.VisibilityOff,
                    title = strings.settingsAnonymousLabel,
                    subtitle = strings.settingsAnonymousSub,
                    checked = currentUser.rankingAnonimo,
                    onCheckedChange = onToggleAnonymousRanking,
                    testTag = "switch_anonymous_ranking"
                )

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = onLogout,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CaliSurfaceElevated,
                        contentColor = CaliTextPrimary
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .border(1.dp, CaliBorder, RoundedCornerShape(12.dp))
                        .testTag("settings_logout_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                        contentDescription = strings.logoutDesc,
                        tint = CaliThemeOrange,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = strings.logoutUpper,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        color = CaliTextPrimary
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Button(
                    onClick = { deleteConfirmationStep = 1 },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CaliThemeRed,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("delete_account_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteForever,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = strings.settingsDeleteAccountButton,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                }
            }

            // ================= SECÇÃO FINAL: PALAVRA-PASSE E RECUPERAÇÃO =================
            SettingsSectionCard(
                icon = Icons.Default.Lock,
                title = strings.settingsPasswordSecTitle,
                accentColor = CaliThemeOrange
            ) {
                Text(
                    text = strings.settingsPasswordSecSub,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = CaliTextSecondary,
                    lineHeight = 17.sp,
                    modifier = Modifier.testTag("settings_password_section")
                )

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = { showChangePasswordDialog = true },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CaliThemeOrange,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("settings_change_password_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = strings.settingsChangePasswordButton,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = strings.settingsChangePasswordButton,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedButton(
                    onClick = { showForgotPasswordDialog = true },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("settings_forgot_password_button")
                ) {
                    Text(
                        text = strings.settingsForgotPasswordButton,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = CaliThemeOrange,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    // ================= DIÁLOGO DE DUPLA CONFIRMAÇÃO PARA ELIMINAR CONTA =================
    if (deleteConfirmationStep > 0) {
        val isStepTwo = deleteConfirmationStep == 2
        AlertDialog(
            onDismissRequest = { if (!isDeletingAccount) deleteConfirmationStep = 0 },
            containerColor = CaliSurfaceCard,
            shape = RoundedCornerShape(18.dp),
            icon = {
                Icon(
                    imageVector = if (isStepTwo) Icons.Default.DeleteForever else Icons.Default.Warning,
                    contentDescription = null,
                    tint = CaliThemeRed,
                    modifier = Modifier.size(32.dp)
                )
            },
            title = {
                Text(
                    text = if (isStepTwo) strings.settingsDeleteStep2Title else strings.settingsDeleteStep1Title,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Black,
                    color = CaliTextAccentRed
                )
            },
            text = {
                Column {
                    Text(
                        text = if (isStepTwo) strings.settingsDeleteStep2Body else strings.settingsDeleteStep1Body,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = CaliTextPrimary,
                        lineHeight = 19.sp
                    )
                    if (isDeletingAccount) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = CaliThemeRed
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = strings.settingsDeletingAccount,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = CaliTextSecondary
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = !isDeletingAccount,
                    onClick = {
                        if (!isStepTwo) {
                            deleteConfirmationStep = 2
                        } else {
                            isDeletingAccount = true
                            coroutineScope.launch {
                                val res = onDeleteAccount()
                                isDeletingAccount = false
                                deleteConfirmationStep = 0
                                res.onFailure { err ->
                                    val msg = when {
                                        err is FirebaseAuthRecentLoginRequiredException -> strings.settingsDeleteReauthError
                                        err.message == "CANNOT_DELETE_BOOTSTRAP_ADMIN" -> strings.adminAuthErrBootstrapProtected
                                        else -> strings.settingsDeleteGenericError
                                    }
                                    snackbarHostState.showSnackbar(msg)
                                }
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CaliThemeRed,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag(
                            if (isStepTwo) "delete_account_confirm_final_button"
                            else "delete_account_confirm_step1_button"
                        )
                ) {
                    Text(
                        text = if (isStepTwo) strings.settingsDeleteStep2Confirm else strings.settingsDeleteStep1Confirm,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !isDeletingAccount,
                    onClick = { deleteConfirmationStep = 0 },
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

    if (showBugReportDialog) {
        var bugTitle by remember { mutableStateOf("") }
        var bugDesc by remember { mutableStateOf("") }
        var isSubmittingBug by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { if (!isSubmittingBug) showBugReportDialog = false },
            containerColor = CaliSurfaceCard,
            shape = RoundedCornerShape(18.dp),
            title = {
                Text(
                    text = strings.settingsReportBugTitle,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Black,
                    color = CaliThemeOrange
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = bugTitle,
                        onValueChange = { if (it.length <= 120) bugTitle = it },
                        singleLine = true,
                        placeholder = {
                            Text(
                                text = strings.reportTitleHint,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = CaliTextMuted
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
                            .testTag("bug_report_title_input")
                    )
                    OutlinedTextField(
                        value = bugDesc,
                        onValueChange = { if (it.length <= 1000) bugDesc = it },
                        minLines = 3,
                        maxLines = 5,
                        placeholder = {
                            Text(
                                text = strings.reportDescriptionHint,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = CaliTextMuted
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
                            .testTag("bug_report_desc_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    enabled = !isSubmittingBug && bugTitle.isNotBlank() && bugDesc.isNotBlank(),
                    onClick = {
                        isSubmittingBug = true
                        coroutineScope.launch {
                            val res = onReportBug(bugTitle.trim(), bugDesc.trim())
                            isSubmittingBug = false
                            if (res.isSuccess) {
                                showBugReportDialog = false
                                snackbarHostState.showSnackbar(strings.reportSubmittedSnack)
                            } else {
                                snackbarHostState.showSnackbar(res.exceptionOrNull()?.message ?: strings.saveErrorFallback)
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CaliThemeOrange),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("bug_report_submit_button")
                ) {
                    Text(
                        text = strings.reportSubmitBtn,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !isSubmittingBug,
                    onClick = { showBugReportDialog = false },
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

    if (showChangePasswordDialog) {
        var oldPass by remember { mutableStateOf("") }
        var newPass by remember { mutableStateOf("") }
        var confirmPass by remember { mutableStateOf("") }
        var showOldPass by remember { mutableStateOf(false) }
        var showNewPass by remember { mutableStateOf(false) }
        var showConfirmPass by remember { mutableStateOf(false) }
        var isSubmittingPass by remember { mutableStateOf(false) }
        var passError by remember { mutableStateOf<String?>(null) }

        val fieldColors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = CaliThemeOrange,
            unfocusedBorderColor = CaliBorder,
            focusedLabelColor = CaliThemeOrange,
            unfocusedLabelColor = CaliTextSecondary,
            focusedTextColor = CaliTextPrimary,
            unfocusedTextColor = CaliTextPrimary,
            focusedContainerColor = CaliSurfaceDark,
            unfocusedContainerColor = CaliSurfaceDark
        )

        AlertDialog(
            onDismissRequest = { if (!isSubmittingPass) showChangePasswordDialog = false },
            containerColor = CaliSurfaceCard,
            shape = RoundedCornerShape(18.dp),
            title = {
                Text(
                    text = strings.settingsChangePasswordDialogTitle,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Black,
                    color = CaliThemeOrange
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = oldPass,
                        onValueChange = {
                            oldPass = it
                            passError = null
                        },
                        singleLine = true,
                        label = {
                            Text(
                                text = strings.settingsOldPasswordLabel,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        visualTransformation = if (showOldPass) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        trailingIcon = {
                            IconButton(
                                onClick = { showOldPass = !showOldPass },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = if (showOldPass) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = if (showOldPass) strings.authHidePasswordDesc else strings.authShowPasswordDesc,
                                    tint = CaliTextSecondary
                                )
                            }
                        },
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("change_password_old_input")
                    )

                    OutlinedTextField(
                        value = newPass,
                        onValueChange = {
                            newPass = it
                            passError = null
                        },
                        singleLine = true,
                        label = {
                            Text(
                                text = strings.settingsNewPasswordLabel,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        visualTransformation = if (showNewPass) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        trailingIcon = {
                            IconButton(
                                onClick = { showNewPass = !showNewPass },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = if (showNewPass) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = if (showNewPass) strings.authHidePasswordDesc else strings.authShowPasswordDesc,
                                    tint = CaliTextSecondary
                                )
                            }
                        },
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("change_password_new_input")
                    )

                    OutlinedTextField(
                        value = confirmPass,
                        onValueChange = {
                            confirmPass = it
                            passError = null
                        },
                        singleLine = true,
                        label = {
                            Text(
                                text = strings.settingsConfirmNewPasswordLabel,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        visualTransformation = if (showConfirmPass) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        trailingIcon = {
                            IconButton(
                                onClick = { showConfirmPass = !showConfirmPass },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = if (showConfirmPass) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = if (showConfirmPass) strings.authHidePasswordDesc else strings.authShowPasswordDesc,
                                    tint = CaliTextSecondary
                                )
                            }
                        },
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("change_password_confirm_input")
                    )

                    if (passError != null) {
                        Text(
                            text = passError.orEmpty(),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = CaliThemeRed,
                            modifier = Modifier.testTag("change_password_error_text")
                        )
                    }

                    TextButton(
                        enabled = !isSubmittingPass,
                        onClick = {
                            showChangePasswordDialog = false
                            showForgotPasswordDialog = true
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("change_password_forgot_link")
                    ) {
                        Text(
                            text = strings.settingsDialogForgotPasswordLink,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = CaliThemeOrange,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = !isSubmittingPass,
                    onClick = {
                        passError = when {
                            oldPass.isBlank() -> strings.settingsErrEmptyOldPassword
                            newPass.length < 6 -> strings.authErrWeakPassword
                            newPass != confirmPass -> strings.settingsErrPasswordsMismatch
                            newPass == oldPass -> strings.settingsErrPasswordSameAsOld
                            else -> null
                        }
                        if (passError != null) return@Button
                        isSubmittingPass = true
                        coroutineScope.launch {
                            val res = onChangePassword(oldPass, newPass, confirmPass)
                            isSubmittingPass = false
                            if (res.isSuccess) {
                                showChangePasswordDialog = false
                                snackbarHostState.showSnackbar(strings.settingsPasswordChangedSnack)
                            } else {
                                val code = res.exceptionOrNull()?.message
                                passError = when (code) {
                                    "EMPTY_OLD_PASSWORD" -> strings.settingsErrEmptyOldPassword
                                    "WEAK_PASSWORD" -> strings.authErrWeakPassword
                                    "PASSWORDS_DO_NOT_MATCH" -> strings.settingsErrPasswordsMismatch
                                    "NEW_PASSWORD_SAME_AS_OLD" -> strings.settingsErrPasswordSameAsOld
                                    "INVALID_OLD_PASSWORD" -> strings.settingsErrInvalidOldPassword
                                    "TOO_MANY_ATTEMPTS" -> strings.authErrTooManyAttempts
                                    "NETWORK_ERROR" -> strings.authErrNetwork
                                    "EMAIL_PASSWORD_PROVIDER_DISABLED" -> strings.authErrEmailProviderDisabled
                                    else -> res.exceptionOrNull()?.localizedMessage ?: strings.authErrFirebase
                                }
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CaliThemeOrange),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("change_password_submit_button")
                ) {
                    if (isSubmittingPass) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Text(
                        text = strings.settingsChangePasswordSubmitButton,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !isSubmittingPass,
                    onClick = { showChangePasswordDialog = false },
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

    if (showForgotPasswordDialog) {
        var resetEmailDraft by remember(currentUser.email) {
            mutableStateOf(currentUser.email.trim())
        }
        var isSendingReset by remember { mutableStateOf(false) }
        var resetError by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { if (!isSendingReset) showForgotPasswordDialog = false },
            containerColor = CaliSurfaceCard,
            shape = RoundedCornerShape(18.dp),
            title = {
                Text(
                    text = strings.authResetConfirmTitle,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Black,
                    color = CaliThemeOrange
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = strings.authResetConfirmBody,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = CaliTextPrimary,
                        lineHeight = 19.sp
                    )
                    OutlinedTextField(
                        value = resetEmailDraft,
                        onValueChange = {
                            resetEmailDraft = it
                            resetError = null
                        },
                        singleLine = true,
                        label = {
                            Text(
                                text = strings.authResetEmailLabel,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CaliThemeOrange,
                            unfocusedBorderColor = CaliBorder,
                            focusedLabelColor = CaliThemeOrange,
                            unfocusedLabelColor = CaliTextSecondary,
                            focusedTextColor = CaliTextPrimary,
                            unfocusedTextColor = CaliTextPrimary,
                            focusedContainerColor = CaliSurfaceDark,
                            unfocusedContainerColor = CaliSurfaceDark
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("settings_reset_email_input")
                    )
                    if (resetError != null) {
                        Text(
                            text = resetError.orEmpty(),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = CaliThemeRed,
                            modifier = Modifier.testTag("settings_reset_error_text")
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = !isSendingReset,
                    onClick = {
                        isSendingReset = true
                        resetError = null
                        coroutineScope.launch {
                            val res = onSendPasswordResetEmail(resetEmailDraft.trim())
                            isSendingReset = false
                            if (res.isSuccess) {
                                val targetEmail = res.getOrDefault(resetEmailDraft.trim())
                                showForgotPasswordDialog = false
                                snackbarHostState.showSnackbar(
                                    strings.authResetSentNoticeFmt.replace("{email}", targetEmail)
                                )
                            } else {
                                val code = res.exceptionOrNull()?.message
                                resetError = when (code) {
                                    "INVALID_EMAIL" -> strings.contactsInvalidEmail
                                    "EMAIL_NOT_AUTHORIZED" -> strings.authErrNotAuthorized
                                    "TOO_MANY_ATTEMPTS" -> strings.authErrTooManyAttempts
                                    "NETWORK_ERROR" -> strings.authErrNetwork
                                    else -> res.exceptionOrNull()?.localizedMessage ?: strings.authErrFirebase
                                }
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CaliThemeRed),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("settings_reset_confirm_button")
                ) {
                    if (isSendingReset) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Text(
                        text = strings.authResetConfirmSendButton,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !isSendingReset,
                    onClick = { showForgotPasswordDialog = false },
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
}

@Composable
private fun SettingsSectionCard(
    icon: ImageVector,
    title: String,
    accentColor: Color,
    content: @Composable () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CaliSurfaceCard),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, CaliBorder, RoundedCornerShape(18.dp))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accentColor,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Black,
                    color = accentColor
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
private fun ThemeOptionCard(
    icon: ImageVector,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .defaultMinSize(minHeight = 56.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (isSelected) CaliThemeRed else CaliSurfaceElevated)
            .border(
                width = if (isSelected) 1.5.dp else 1.dp,
                color = if (isSelected) CaliThemeRed else CaliBorder,
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isSelected) Color.White else CaliThemeOrange,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                fontSize = 13.sp,
                fontWeight = FontWeight.Black,
                color = if (isSelected) Color.White else CaliTextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
    activeTrackColor: Color = CaliThemeRed,
    activeIconTint: Color = CaliThemeOrange
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 56.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(CaliSurfaceElevated)
            .border(1.dp, CaliBorder, RoundedCornerShape(12.dp))
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (checked) activeIconTint else CaliTextSecondary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = CaliTextPrimary
                )
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = CaliTextSecondary,
                    lineHeight = 16.sp
                )
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = activeTrackColor,
                uncheckedThumbColor = CaliTextSecondary,
                uncheckedTrackColor = CaliSurfaceCard,
                uncheckedBorderColor = CaliBorder
            )
        )
    }
}

@Composable
fun AccountLanguageSelectorCard(
    currentLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    var showLanguageDialog by remember { mutableStateOf(false) }

    Card(
        colors = CardDefaults.cardColors(containerColor = CaliSurfaceCard),
        shape = RoundedCornerShape(18.dp),
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, CaliBorder, RoundedCornerShape(18.dp))
            .testTag("profile_language_card")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Language,
                    contentDescription = strings.profileLanguageTitle,
                    tint = CaliThemeOrange,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = strings.profileLanguageTitle,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Black,
                    color = CaliThemeOrange
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = strings.profileLanguageSubtitle,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = CaliTextPrimary
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(CaliSurfaceElevated)
                    .border(1.dp, CaliBorder, RoundedCornerShape(10.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = strings.profileActiveLanguageLabel,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = CaliTextSecondary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = currentLanguage.selectorLabel,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Black,
                    color = CaliThemeOrange
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            val rows = AppLanguage.supportedLanguages.chunked(2)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                rows.forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowItems.forEach { lang ->
                            val isSelected = lang.code == currentLanguage.code
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isSelected) CaliThemeRed else CaliSurfaceElevated)
                                    .border(
                                        width = if (isSelected) 1.5.dp else 1.dp,
                                        color = if (isSelected) CaliThemeRed else CaliBorder,
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .clickable { onSelectLanguage(lang) }
                                    .padding(horizontal = 10.dp, vertical = 12.dp)
                                    .testTag("language_option_${lang.code}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = lang.selectorLabel,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.White else CaliTextPrimary,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = { showLanguageDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = CaliSurfaceElevated),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .border(1.dp, CaliThemeOrange, RoundedCornerShape(12.dp))
                    .testTag("open_all_languages_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Language,
                    contentDescription = null,
                    tint = CaliThemeOrange,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${strings.profileSelectLanguageButton} (${AppLanguage.supportedLanguages.size})",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = CaliTextPrimary
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = strings.profileLanguageSyncedNote,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = CaliTextSecondary
            )
        }
    }

    if (showLanguageDialog) {
        LanguageSelectorDialog(
            currentLanguage = currentLanguage,
            onSelectLanguage = onSelectLanguage,
            onDismiss = { showLanguageDialog = false }
        )
    }
}
