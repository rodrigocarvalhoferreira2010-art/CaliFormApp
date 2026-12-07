package com.example.caliform.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PersonRemove
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import com.example.caliform.model.FriendContact
import com.example.caliform.model.FriendshipStatus
import com.example.caliform.model.StudentRank
import com.example.caliform.model.UserProfile
import com.example.caliform.ui.components.AdminBanReasonDialog
import com.example.caliform.ui.components.AdminDoubleConfirmDeleteDialog
import com.example.caliform.ui.components.AthleteAvatar
import com.example.caliform.ui.components.AthleteClassAndMedalsCard
import com.example.caliform.ui.components.ConquistasSection
import com.example.caliform.ui.components.ProfilePhotoViewer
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
import kotlinx.coroutines.launch

@Composable
fun PublicProfileScreen(
    targetUid: String,
    currentUser: UserProfile,
    allUsers: List<UserProfile>,
    leaderboard: List<StudentRank>,
    friends: List<FriendContact>,
    onBack: () -> Unit,
    onSendFriendRequest: suspend (targetUid: String, targetName: String, targetFotoBase64: String) -> Result<Unit>,
    onAcceptFriendRequest: suspend (friendUid: String) -> Result<Unit>,
    onOpenChat: (friendUid: String) -> Unit,
    onRemoveFriend: suspend (friendUid: String) -> Result<Unit>,
    onOpenAllAchievements: (String) -> Unit = {},
    onReportUser: suspend (String, String, String, String) -> Result<Unit> = { _, _, _, _ -> Result.success(Unit) },
    isViewerAdmin: Boolean = false,
    onBanStudent: suspend (uid: String, reason: String) -> Result<Int> = { _, _ ->
        Result.failure(IllegalStateException("ADMIN_ONLY"))
    },
    onUnbanStudent: suspend (uid: String) -> Result<Int> = {
        Result.failure(IllegalStateException("ADMIN_ONLY"))
    },
    onClearStudentData: suspend (uid: String) -> Result<Int> = {
        Result.failure(IllegalStateException("ADMIN_ONLY"))
    },
    onDeleteStudentAccount: suspend (uid: String) -> Result<Int> = {
        Result.failure(IllegalStateException("ADMIN_ONLY"))
    },
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val scrollState = rememberScrollState()

    var showRemoveConfirm by remember { mutableStateOf(false) }
    var showFullscreenAvatar by remember { mutableStateOf(false) }
    var showReportUserDialog by remember { mutableStateOf(false) }
    var showBanDialog by remember { mutableStateOf(false) }
    var showUnbanConfirm by remember { mutableStateOf(false) }
    var showClearDataConfirm by remember { mutableStateOf(false) }
    var deleteDialogStep by remember { mutableStateOf(0) }
    var isActionBusy by remember { mutableStateOf(false) }

    val targetUser = remember(targetUid, currentUser, allUsers) {
        if (targetUid == currentUser.id) currentUser else allUsers.find { it.id == targetUid }
    }
    val canShowAdminShortcut = isViewerAdmin &&
        targetUser != null &&
        targetUser.id != currentUser.id &&
        targetUser.isStudentAccount
    val friendship = remember(friends, targetUid) {
        friends.find { it.friendUid == targetUid }
    }
    val targetRank = remember(leaderboard, targetUid) {
        leaderboard.find { it.uid == targetUid }?.rank
    }

    Scaffold(
        containerColor = CaliSurfaceDark,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        modifier = modifier
            .fillMaxSize()
            .testTag("public_profile_screen")
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // TopBar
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
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .testTag("public_profile_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = strings.backDesc,
                            tint = CaliTextPrimary
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = strings.publicProfileTitle,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        color = CaliThemeOrange
                    )
                }
            }

            if (targetUser == null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CaliSurfaceCard),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, CaliBorder, RoundedCornerShape(18.dp))
                    ) {
                        Text(
                            text = strings.publicProfileNotFound,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = CaliTextSecondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp)
                        )
                    }
                }
            } else if (targetUser.rankingAnonimo && targetUser.id != currentUser.id) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                        .padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CaliSurfaceCard),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, CaliBorder, RoundedCornerShape(20.dp))
                            .testTag("public_profile_anonymous_card")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                tint = CaliThemeOrange,
                                modifier = Modifier.size(44.dp)
                            )
                            Text(
                                text = strings.anonymousAthleteLabel,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black,
                                color = CaliTextPrimary
                            )
                            Text(
                                text = strings.publicProfileAnonymousLocked,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = CaliTextSecondary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    if (canShowAdminShortcut) {
                        AdminStudentShortcutCard(
                            targetUser = targetUser,
                            isBusy = isActionBusy,
                            onBanClick = { showBanDialog = true },
                            onUnbanClick = { showUnbanConfirm = true },
                            onClearDataClick = { showClearDataConfirm = true },
                            onDeleteAccountClick = { deleteDialogStep = 1 }
                        )
                        Spacer(modifier = Modifier.height(64.dp))
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // 1. Cartão Principal do Atleta
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CaliSurfaceCard),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, CaliBorder, RoundedCornerShape(20.dp))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            AthleteAvatar(
                                fotoBase64 = targetUser.fotoBase64,
                                fotoUrl = targetUser.fotoUrl,
                                nome = targetUser.name,
                                size = 84.dp,
                                borderColor = CaliBrightRed,
                                modifier = Modifier.testTag("public_profile_avatar_button"),
                                onClick = { showFullscreenAvatar = true }
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = targetUser.name.ifBlank { "Atleta CaliForm" },
                                fontSize = 21.sp,
                                fontWeight = FontWeight.Black,
                                color = CaliTextPrimary,
                                textAlign = TextAlign.Center
                            )

                            Text(
                                text = targetUser.studentLevel,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = CaliThemeOrange,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(CaliBrightRed.copy(alpha = 0.14f))
                                    .border(1.dp, CaliBrightRed, RoundedCornerShape(10.dp))
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.EmojiEvents,
                                        contentDescription = null,
                                        tint = CaliBrightRed,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = strings.formatWeeklyRankBadge(targetRank, targetUser.weeklyPoints),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Black,
                                        color = CaliTextPrimary
                                    )
                                }
                            }

                            if (targetUser.targetGoal.isNotBlank()) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(CaliSurfaceElevated)
                                        .border(1.dp, CaliBorder, RoundedCornerShape(12.dp))
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Flag,
                                        contentDescription = null,
                                        tint = CaliThemeOrange,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = targetUser.targetGoal,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = CaliTextPrimary
                                    )
                                }
                            }

                            if (targetUser.id != currentUser.id) {
                                Spacer(modifier = Modifier.height(14.dp))

                                when (friendship?.status) {
                                    FriendshipStatus.ACCEPTED -> {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Button(
                                                onClick = { onOpenChat(targetUser.id) },
                                                colors = ButtonDefaults.buttonColors(containerColor = CaliBrightRed),
                                                shape = RoundedCornerShape(12.dp),
                                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .defaultMinSize(minHeight = 48.dp)
                                                    .testTag("public_profile_message_button")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Filled.Chat,
                                                    contentDescription = null,
                                                    tint = Color.White,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = strings.publicProfileSendMessage,
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.White
                                                )
                                            }

                                            OutlinedButton(
                                                onClick = { showRemoveConfirm = true },
                                                shape = RoundedCornerShape(12.dp),
                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                                                modifier = Modifier
                                                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                                    .testTag("public_profile_remove_friend_button")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.PersonRemove,
                                                    contentDescription = strings.publicProfileRemoveFriend,
                                                    tint = CaliTextAccentRed,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }
                                    FriendshipStatus.PENDING_RECEIVED -> {
                                        Button(
                                            onClick = {
                                                if (!isActionBusy) {
                                                    isActionBusy = true
                                                    coroutineScope.launch {
                                                        onAcceptFriendRequest(targetUser.id)
                                                        isActionBusy = false
                                                    }
                                                }
                                            },
                                            enabled = !isActionBusy,
                                            colors = ButtonDefaults.buttonColors(containerColor = CaliBrightRed),
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .defaultMinSize(minHeight = 48.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = strings.publicProfileAcceptRequest,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White
                                            )
                                        }
                                    }
                                    FriendshipStatus.PENDING_SENT -> {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .defaultMinSize(minHeight = 48.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(CaliSurfaceElevated)
                                                .border(1.dp, CaliBorder, RoundedCornerShape(12.dp))
                                                .padding(12.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = strings.publicProfileRequestPending,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = CaliThemeOrange
                                            )
                                        }
                                    }
                                    null -> {
                                        Button(
                                            onClick = {
                                                if (!isActionBusy) {
                                                    isActionBusy = true
                                                    coroutineScope.launch {
                                                        val res = onSendFriendRequest(
                                                            targetUser.id,
                                                            targetUser.name,
                                                            targetUser.fotoBase64
                                                        )
                                                        if (res.isSuccess) {
                                                            snackbarHostState.showSnackbar(strings.contactsRequestSentSnack)
                                                        }
                                                        isActionBusy = false
                                                    }
                                                }
                                            },
                                            enabled = !isActionBusy,
                                            colors = ButtonDefaults.buttonColors(containerColor = CaliBrightRed),
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .defaultMinSize(minHeight = 48.dp)
                                                .testTag("public_profile_add_friend_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.PersonAdd,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = strings.publicProfileAddFriend,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                OutlinedButton(
                                    onClick = { showReportUserDialog = true },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("public_profile_report_user_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ReportProblem,
                                        contentDescription = strings.publicProfileReportUserBtn,
                                        tint = CaliTextAccentRed,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = strings.publicProfileReportUserBtn,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = CaliTextAccentRed
                                    )
                                }
                            }
                        }
                    }

                    if (canShowAdminShortcut) {
                        AdminStudentShortcutCard(
                            targetUser = targetUser,
                            isBusy = isActionBusy,
                            onBanClick = { showBanDialog = true },
                            onUnbanClick = { showUnbanConfirm = true },
                            onClearDataClick = { showClearDataConfirm = true },
                            onDeleteAccountClick = { deleteDialogStep = 1 }
                        )
                    }

                    // 2. Estatísticas Principais
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CaliSurfaceCard),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, CaliBorder, RoundedCornerShape(18.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = strings.publicProfileStatsHeader,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black,
                                color = CaliThemeOrange
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                PublicStatBox(
                                    icon = Icons.Default.FitnessCenter,
                                    label = strings.statWorkouts,
                                    value = "${targetUser.totalWorkoutsCompleted}",
                                    modifier = Modifier.weight(1f)
                                )
                                PublicStatBox(
                                    icon = Icons.Default.Timer,
                                    label = strings.statMinutes,
                                    value = "${targetUser.totalMinutesTrained}m",
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                PublicStatBox(
                                    icon = Icons.Default.Schedule,
                                    label = strings.statStreak,
                                    value = "${targetUser.currentStreakDays} ${strings.daysUnit}",
                                    modifier = Modifier.weight(1f)
                                )
                                PublicStatBox(
                                    icon = Icons.Default.Star,
                                    label = strings.statMastered,
                                    value = "${targetUser.masteredExerciseIds.size}",
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    // 3. Classe Competitiva e Medalhas
                    AthleteClassAndMedalsCard(currentUser = targetUser)

                    // 4. Conquistas do Atleta
                    ConquistasSection(
                        currentUser = targetUser,
                        posicaoRanking = targetRank,
                        onViewMore = { onOpenAllAchievements(targetUser.id) }
                    )

                    Spacer(modifier = Modifier.height(72.dp))
                }
            }
        }
    }

    if (showRemoveConfirm && targetUser != null) {
        AlertDialog(
            onDismissRequest = { showRemoveConfirm = false },
            containerColor = CaliSurfaceCard,
            title = {
                Text(
                    text = strings.publicProfileRemoveConfirmTitle,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    color = CaliTextPrimary
                )
            },
            text = {
                Text(
                    text = strings.publicProfileRemoveConfirmBody,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = CaliTextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showRemoveConfirm = false
                        coroutineScope.launch {
                            onRemoveFriend(targetUser.id)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CaliBrightRed),
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text(
                        text = strings.publicProfileRemoveAction,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showRemoveConfirm = false },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text(
                        text = strings.cancelAction,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = CaliTextPrimary
                    )
                }
            }
        )
    }

    if (showFullscreenAvatar && targetUser != null) {
        ProfilePhotoViewer(
            fotoBase64 = targetUser.fotoBase64,
            fotoUrl = targetUser.fotoUrl,
            nome = targetUser.name.ifBlank { "Atleta CaliForm" },
            closeText = strings.closeText,
            onDismiss = { showFullscreenAvatar = false }
        )
    }

    if (showReportUserDialog && targetUser != null) {
        var reportTitle by remember { mutableStateOf("") }
        var reportDesc by remember { mutableStateOf("") }
        var isSubmittingReport by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { if (!isSubmittingReport) showReportUserDialog = false },
            containerColor = CaliSurfaceCard,
            shape = RoundedCornerShape(18.dp),
            title = {
                Text(
                    text = strings.publicProfileReportUserTitle,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Black,
                    color = CaliThemeOrange
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = reportTitle,
                        onValueChange = { if (it.length <= 120) reportTitle = it },
                        singleLine = true,
                        placeholder = {
                            Text(
                                text = strings.reportTitleHint,
                                fontSize = 13.sp,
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
                            .testTag("user_report_title_input")
                    )
                    OutlinedTextField(
                        value = reportDesc,
                        onValueChange = { if (it.length <= 1000) reportDesc = it },
                        minLines = 3,
                        maxLines = 5,
                        placeholder = {
                            Text(
                                text = strings.reportDescriptionHint,
                                fontSize = 13.sp,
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
                            .testTag("user_report_desc_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    enabled = !isSubmittingReport && reportTitle.isNotBlank() && reportDesc.isNotBlank(),
                    onClick = {
                        isSubmittingReport = true
                        coroutineScope.launch {
                            val res = onReportUser(
                                targetUser.id,
                                targetUser.name,
                                reportTitle.trim(),
                                reportDesc.trim()
                            )
                            isSubmittingReport = false
                            if (res.isSuccess) {
                                showReportUserDialog = false
                                snackbarHostState.showSnackbar(strings.reportSubmittedSnack)
                            } else {
                                snackbarHostState.showSnackbar(res.exceptionOrNull()?.message ?: strings.saveErrorFallback)
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CaliBrightRed),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("user_report_submit_button")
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
                    enabled = !isSubmittingReport,
                    onClick = { showReportUserDialog = false },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text(
                        text = strings.cancelAction,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = CaliTextPrimary
                    )
                }
            }
        )
    }

    targetUser?.takeIf { canShowAdminShortcut }?.let { shortcutTarget ->
        if (showBanDialog) {
            AdminBanReasonDialog(
                targetCount = 1,
                onConfirmBan = { reason ->
                    showBanDialog = false
                    if (!isActionBusy) {
                        isActionBusy = true
                        coroutineScope.launch {
                            val res = onBanStudent(shortcutTarget.id, reason)
                            isActionBusy = false
                            if (res.isSuccess) {
                                snackbarHostState.showSnackbar(strings.publicProfileAdminBannedSnack)
                            } else {
                                snackbarHostState.showSnackbar(
                                    res.exceptionOrNull()?.message ?: strings.saveErrorFallback
                                )
                            }
                        }
                    }
                },
                onDismiss = { showBanDialog = false }
            )
        }

        if (showUnbanConfirm) {
            AlertDialog(
                onDismissRequest = { if (!isActionBusy) showUnbanConfirm = false },
                containerColor = CaliSurfaceCard,
                title = {
                    Text(
                        text = strings.publicProfileAdminConfirmUnbanTitle,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Black,
                        color = CaliThemeOrange
                    )
                },
                text = {
                    Text(
                        text = strings.publicProfileAdminConfirmUnbanBody,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = CaliTextPrimary
                    )
                },
                confirmButton = {
                    Button(
                        enabled = !isActionBusy,
                        onClick = {
                            showUnbanConfirm = false
                            isActionBusy = true
                            coroutineScope.launch {
                                val res = onUnbanStudent(shortcutTarget.id)
                                isActionBusy = false
                                if (res.isSuccess) {
                                    snackbarHostState.showSnackbar(strings.publicProfileAdminUnbannedSnack)
                                } else {
                                    snackbarHostState.showSnackbar(
                                        res.exceptionOrNull()?.message ?: strings.saveErrorFallback
                                    )
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CaliThemeOrange),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("public_profile_unban_confirm_button")
                    ) {
                        Text(
                            text = strings.publicProfileAdminUnbanBtn,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                    }
                },
                dismissButton = {
                    TextButton(
                        enabled = !isActionBusy,
                        onClick = { showUnbanConfirm = false },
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

        if (showClearDataConfirm) {
            AlertDialog(
                onDismissRequest = { if (!isActionBusy) showClearDataConfirm = false },
                containerColor = CaliSurfaceCard,
                title = {
                    Text(
                        text = strings.adminConfirmClearTitle,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Black,
                        color = CaliThemeOrange
                    )
                },
                text = {
                    Text(
                        text = strings.adminConfirmClearBodyFmt.replace("{count}", "1"),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = CaliTextPrimary
                    )
                },
                confirmButton = {
                    Button(
                        enabled = !isActionBusy,
                        onClick = {
                            showClearDataConfirm = false
                            isActionBusy = true
                            coroutineScope.launch {
                                val res = onClearStudentData(shortcutTarget.id)
                                isActionBusy = false
                                if (res.isSuccess) {
                                    snackbarHostState.showSnackbar(strings.publicProfileAdminClearedSnack)
                                } else {
                                    snackbarHostState.showSnackbar(
                                        res.exceptionOrNull()?.message ?: strings.saveErrorFallback
                                    )
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CaliThemeRed),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("public_profile_clear_confirm_button")
                    ) {
                        Text(
                            text = strings.publicProfileAdminClearBtn,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                    }
                },
                dismissButton = {
                    TextButton(
                        enabled = !isActionBusy,
                        onClick = { showClearDataConfirm = false },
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

        if (deleteDialogStep > 0) {
            AdminDoubleConfirmDeleteDialog(
                targetCount = 1,
                step = deleteDialogStep,
                onAdvanceToStep2 = { deleteDialogStep = 2 },
                onConfirmDelete = {
                    deleteDialogStep = 0
                    if (!isActionBusy) {
                        isActionBusy = true
                        coroutineScope.launch {
                            val res = onDeleteStudentAccount(shortcutTarget.id)
                            isActionBusy = false
                            if (res.isSuccess) {
                                onBack()
                            } else {
                                snackbarHostState.showSnackbar(
                                    res.exceptionOrNull()?.message ?: strings.saveErrorFallback
                                )
                            }
                        }
                    }
                },
                onDismiss = { deleteDialogStep = 0 }
            )
        }
    }
}

@Composable
private fun AdminStudentShortcutCard(
    targetUser: UserProfile,
    isBusy: Boolean,
    onBanClick: () -> Unit,
    onUnbanClick: () -> Unit,
    onClearDataClick: () -> Unit,
    onDeleteAccountClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    Card(
        colors = CardDefaults.cardColors(containerColor = CaliSurfaceCard),
        shape = RoundedCornerShape(18.dp),
        modifier = modifier
            .fillMaxWidth()
            .border(1.5.dp, CaliThemeOrange, RoundedCornerShape(18.dp))
            .testTag("public_profile_admin_shortcut_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.AdminPanelSettings,
                    contentDescription = strings.publicProfileAdminShortcutTitle,
                    tint = CaliThemeRed,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = strings.publicProfileAdminShortcutTitle,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black,
                    color = CaliThemeOrange,
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (targetUser.banido) CaliThemeRed.copy(alpha = 0.22f)
                            else CaliThemeOrange.copy(alpha = 0.16f)
                        )
                        .border(
                            1.dp,
                            if (targetUser.banido) CaliThemeRed else CaliThemeOrange,
                            RoundedCornerShape(8.dp)
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                        .testTag("public_profile_admin_status_badge")
                ) {
                    Text(
                        text = if (targetUser.banido) strings.adminBanBadge else strings.adminActiveBadge,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        color = CaliTextPrimary
                    )
                }
            }

            Text(
                text = strings.publicProfileAdminShortcutSub,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = CaliTextPrimary.copy(alpha = 0.85f)
            )

            // 1. Banir ou Desbanir aluno
            Button(
                enabled = !isBusy,
                onClick = if (targetUser.banido) onUnbanClick else onBanClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (targetUser.banido) CaliThemeOrange else CaliThemeRed
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("public_profile_admin_ban_button")
            ) {
                Icon(
                    imageVector = if (targetUser.banido) Icons.Default.LockOpen else Icons.Default.Block,
                    contentDescription = if (targetUser.banido) {
                        strings.publicProfileAdminUnbanBtn
                    } else {
                        strings.publicProfileAdminBanBtn
                    },
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (targetUser.banido) {
                        strings.publicProfileAdminUnbanBtn
                    } else {
                        strings.publicProfileAdminBanBtn
                    },
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White
                )
            }

            // 2. Eliminar dados
            OutlinedButton(
                enabled = !isBusy,
                onClick = onClearDataClick,
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.5.dp, CaliThemeOrange),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("public_profile_admin_clear_button")
            ) {
                Icon(
                    imageVector = Icons.Default.DeleteSweep,
                    contentDescription = strings.publicProfileAdminClearBtn,
                    tint = CaliThemeOrange,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = strings.publicProfileAdminClearBtn,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Black,
                    color = CaliThemeOrange
                )
            }

            // 3. Eliminar conta
            Button(
                enabled = !isBusy,
                onClick = onDeleteAccountClick,
                colors = ButtonDefaults.buttonColors(containerColor = CaliThemeRed),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("public_profile_admin_delete_button")
            ) {
                Icon(
                    imageVector = Icons.Default.DeleteForever,
                    contentDescription = strings.publicProfileAdminDeleteBtn,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = strings.publicProfileAdminDeleteBtn,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
private fun PublicStatBox(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(CaliSurfaceElevated)
            .border(1.dp, CaliBorder, RoundedCornerShape(12.dp))
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = CaliThemeOrange,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = value,
            fontSize = 17.sp,
            fontWeight = FontWeight.Black,
            color = CaliTextPrimary
        )
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = CaliTextSecondary,
            textAlign = TextAlign.Center
        )
    }
}
