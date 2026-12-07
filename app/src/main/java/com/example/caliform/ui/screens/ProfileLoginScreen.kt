package com.example.caliform.ui.screens

import android.net.Uri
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
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.caliform.i18n.LocalAppStrings
import com.example.caliform.model.Exercise
import com.example.caliform.model.HistoryRecord
import com.example.caliform.model.SeasonState
import com.example.caliform.model.StudentRank
import com.example.caliform.model.UserProfile
import com.example.caliform.ui.components.AthleteAvatar
import com.example.caliform.ui.components.AthleteClassAndMedalsCard
import com.example.caliform.ui.components.ClassMiniBadge
import com.example.caliform.ui.components.ConquistasSection
import com.example.caliform.ui.components.ProfilePhotoViewer
import com.example.caliform.ui.components.StudentProgressChart
import com.example.ui.theme.CaliBorder
import com.example.ui.theme.CaliBrightRed
import com.example.ui.theme.CaliElectricCyan
import com.example.ui.theme.CaliNeonLime
import com.example.ui.theme.CaliSurfaceCard
import com.example.ui.theme.CaliSurfaceDark
import com.example.ui.theme.CaliSurfaceElevated
import com.example.ui.theme.CaliTextAccentRed
import com.example.ui.theme.CaliTextMuted
import com.example.ui.theme.CaliTextPrimary
import com.example.ui.theme.CaliTextSecondary
import com.example.ui.theme.CaliThemeOrange
import kotlinx.coroutines.launch

@Composable
fun ProfileLoginScreen(
    currentUser: UserProfile,
    allUsers: List<UserProfile>,
    leaderboard: List<StudentRank>,
    seasonState: SeasonState = SeasonState(),
    onSwitchUser: (UserProfile) -> Unit = {},
    onLoginOrCreate: (name: String, email: String, level: String, goal: String) -> Unit = { _, _, _, _ -> },
    onUpdateProfile: (name: String, level: String, goal: String) -> Unit = { _, _, _ -> },
    onUpdateProfilePhotoUri: suspend (Uri) -> Result<Unit> = { Result.success(Unit) },
    onOpenPublicProfile: (String) -> Unit = {},
    onOpenAllAchievements: () -> Unit = {},
    onLogout: () -> Unit,
    exerciseMap: Map<String, Exercise>,
    historyList: List<HistoryRecord> = emptyList(),
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val coroutineScope = rememberCoroutineScope()
    var showEditDialog by remember { mutableStateOf(false) }
    var editName by remember { mutableStateOf(currentUser.name) }
    var editGoal by remember { mutableStateOf(currentUser.targetGoal) }
    var editLevel by remember { mutableStateOf(currentUser.studentLevel) }
    var isUploadingPhoto by remember { mutableStateOf(false) }
    var photoStatusMessage by remember { mutableStateOf<String?>(null) }
    var showPhotoViewer by remember { mutableStateOf(false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            isUploadingPhoto = true
            photoStatusMessage = null
            coroutineScope.launch {
                val res = onUpdateProfilePhotoUri(uri)
                photoStatusMessage = if (res.isSuccess) {
                    strings.avatarPhotoUpdatedSnack
                } else {
                    strings.avatarPhotoErrorSnack
                }
                isUploadingPhoto = false
            }
        }
    }

    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CaliSurfaceDark)
            .verticalScroll(scrollState)
            .padding(16.dp)
            .testTag("profile_login_screen")
    ) {
        // ================= CARTÃO DE PERFIL ATIVO =================
        Card(
            colors = CardDefaults.cardColors(containerColor = CaliSurfaceCard),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, CaliBorder, RoundedCornerShape(20.dp))
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(contentAlignment = Alignment.Center) {
                    AthleteAvatar(
                        fotoBase64 = currentUser.fotoBase64,
                        fotoUrl = currentUser.fotoUrl,
                        nome = currentUser.name,
                        size = 76.dp,
                        borderColor = CaliBrightRed,
                        showEditBadge = true,
                        editBadgeContentDescription = strings.avatarChangePhotoDesc,
                        modifier = Modifier.testTag("profile_avatar_picker_button"),
                        onClick = {
                            if (currentUser.fotoBase64.isNotBlank() || currentUser.fotoUrl.isNotBlank()) {
                                showPhotoViewer = true
                            } else {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                        }
                    )
                    if (isUploadingPhoto) {
                        CircularProgressIndicator(
                            color = CaliThemeOrange,
                            strokeWidth = 2.5.dp,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }

                if (photoStatusMessage != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = photoStatusMessage!!,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = CaliThemeOrange,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = currentUser.name.ifBlank { "Atleta CaliForm" },
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    color = CaliTextPrimary
                )

                Text(
                    text = currentUser.studentLevel,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = CaliThemeOrange
                )

                if (currentUser.email.isNotBlank()) {
                    Text(
                        text = currentUser.email,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = CaliTextSecondary
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                val myRank = leaderboard.find { it.isCurrentUser }?.rank
                val rankText = strings.formatWeeklyRankBadge(myRank, currentUser.weeklyPoints)
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(CaliSurfaceElevated)
                        .border(1.dp, CaliNeonLime, RoundedCornerShape(12.dp))
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.EmojiEvents,
                            contentDescription = null,
                            tint = Color(0xFFFBBF24),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = rankText,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            color = CaliTextPrimary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(CaliSurfaceElevated)
                        .border(1.dp, CaliBorder, RoundedCornerShape(10.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Flag,
                            contentDescription = null,
                            tint = CaliElectricCyan,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = currentUser.targetGoal,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = CaliTextSecondary,
                            maxLines = 2
                        )
                    }

                    IconButton(
                        onClick = {
                            editName = currentUser.name
                            editGoal = currentUser.targetGoal
                            editLevel = currentUser.studentLevel
                            showEditDialog = true
                        },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = strings.profileEditGoalDesc,
                            tint = CaliNeonLime,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatMetricCard(
                        icon = Icons.Default.Timer,
                        label = strings.streakDaysLabel,
                        value = "${currentUser.currentStreakDays}",
                        modifier = Modifier.weight(1f)
                    )
                    StatMetricCard(
                        icon = Icons.Default.FitnessCenter,
                        label = strings.completedWorkoutsLabel,
                        value = "${currentUser.totalWorkoutsCompleted}",
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatMetricCard(
                        icon = Icons.Default.Schedule,
                        label = strings.statMinutes,
                        value = "${currentUser.totalMinutesTrained}m",
                        modifier = Modifier.weight(1f)
                    )
                    StatMetricCard(
                        icon = Icons.Default.Star,
                        label = strings.statMastered,
                        value = "${currentUser.masteredExerciseIds.size}",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ================= GRÁFICO DINÂMICO DE PROGRESSO =================
        StudentProgressChart(
            currentUser = currentUser,
            historyList = historyList
        )

        Spacer(modifier = Modifier.height(20.dp))

        // ================= CARTÃO DE CLASSE, PROGRESSO PC & SALA DE MEDALHAS =================
        AthleteClassAndMedalsCard(currentUser = currentUser)

        Spacer(modifier = Modifier.height(16.dp))

        // ================= CLASSIFICAÇÃO / RANKING SEMANAL =================
        Card(
            colors = CardDefaults.cardColors(containerColor = CaliSurfaceCard),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, CaliBorder, RoundedCornerShape(18.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${strings.weeklyRankingPrefix} • ${seasonState.currentWeekId.ifBlank { strings.currentWeekFallback }}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            color = CaliThemeOrange,
                            letterSpacing = 0.8.sp
                        )
                        Text(
                            text = strings.rankingScheduleSub,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = CaliTextPrimary
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(CaliSurfaceElevated)
                            .border(1.dp, CaliBorder, RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "${leaderboard.size} ${strings.athletesCountSuffix}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = CaliThemeOrange
                        )
                    }
                }

                if (seasonState.lastWinners.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(CaliSurfaceElevated)
                            .border(1.dp, CaliBorder, RoundedCornerShape(10.dp))
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "${strings.lastWeekPrefix} (${seasonState.lastClosedWeekId}): ${seasonState.lastWinners.take(3).joinToString(" • ")}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = CaliTextSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                val athletesWithPoints = leaderboard.filter { it.points > 0 }
                val showPodium = athletesWithPoints.size >= 2

                if (showPodium) {
                    val top3 = athletesWithPoints.take(3)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        if (top3.size >= 2) {
                            PodiumColumn(
                                rank = top3[1],
                                positionLabel = strings.podiumPlace2,
                                badgeColor = Color(0xFFE2E8F0),
                                height = 110.dp,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        PodiumColumn(
                            rank = top3[0],
                            positionLabel = strings.podiumPlace1,
                            badgeColor = Color(0xFFFBBF24),
                            height = 135.dp,
                            modifier = Modifier.weight(1.1f)
                        )

                        if (top3.size >= 3) {
                            PodiumColumn(
                                rank = top3[2],
                                positionLabel = strings.podiumPlace3,
                                badgeColor = Color(0xFFCD7F32),
                                height = 95.dp,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                } else if (athletesWithPoints.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(CaliSurfaceElevated)
                            .border(1.dp, CaliBorder, RoundedCornerShape(12.dp))
                            .padding(14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = strings.noWeeklyPointsEmpty,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = CaliTextSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    leaderboard.forEach { studentRank ->
                        val isMe = studentRank.isCurrentUser
                        val canOpenPublic = !studentRank.isAnonymousMasked && studentRank.uid.isNotBlank() && !isMe
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isMe) CaliNeonLime.copy(alpha = 0.15f) else CaliSurfaceDark)
                                .border(
                                    width = if (isMe) 1.5.dp else 1.dp,
                                    color = if (isMe) CaliNeonLime else CaliBorder,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .then(
                                    if (canOpenPublic) {
                                        Modifier.clickable { onOpenPublicProfile(studentRank.uid) }
                                    } else {
                                        Modifier
                                    }
                                )
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                                .testTag("leaderboard_row_${studentRank.rank}"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = "#${studentRank.rank}",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Black,
                                    color = when (studentRank.rank) {
                                        1 -> Color(0xFFFBBF24)
                                        2 -> Color(0xFFE2E8F0)
                                        3 -> Color(0xFFCD7F32)
                                        else -> CaliTextMuted
                                    },
                                    modifier = Modifier.width(28.dp)
                                )

                                AthleteAvatar(
                                    fotoBase64 = if (studentRank.isAnonymousMasked) "" else studentRank.fotoBase64,
                                    fotoUrl = if (studentRank.isAnonymousMasked) "" else studentRank.fotoUrl,
                                    nome = studentRank.name,
                                    size = 34.dp,
                                    borderColor = if (isMe) CaliNeonLime else CaliBorder
                                )

                                Spacer(modifier = Modifier.width(10.dp))

                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = studentRank.name,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isMe) CaliNeonLime else CaliTextPrimary
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        ClassMiniBadge(athleteClass = studentRank.athleteClass)
                                    }

                                    Text(
                                        text = strings.formatStudentWorkoutsCount(studentRank.workoutsCompleted),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = CaliTextSecondary
                                    )
                                }
                            }

                            Text(
                                text = "${studentRank.points} ${strings.pointsSuffix}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Black,
                                color = if (isMe) CaliNeonLime else CaliElectricCyan
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(CaliSurfaceElevated)
                        .border(1.dp, CaliBorder, RoundedCornerShape(10.dp))
                        .padding(12.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = CaliElectricCyan,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = strings.weeklyRulesTitle,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black,
                                color = CaliThemeOrange
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = strings.weeklyRulesBody,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = CaliTextSecondary,
                            lineHeight = 18.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        // ================= CONQUISTAS E MEDALHAS DO PARQUE =================
        val rankingPosition = leaderboard.find { it.isCurrentUser }?.rank
        ConquistasSection(
            currentUser = currentUser,
            posicaoRanking = rankingPosition,
            onViewMore = onOpenAllAchievements
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = onLogout,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444).copy(alpha = 0.15f)),
            shape = RoundedCornerShape(12.dp),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .border(1.dp, Color(0xFFEF4444).copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                .testTag("profile_logout_button")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                contentDescription = null,
                tint = Color(0xFFEF4444),
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = strings.logoutUpper,
                fontSize = 13.sp,
                fontWeight = FontWeight.Black,
                color = CaliTextAccentRed
            )
        }

        Spacer(modifier = Modifier.height(30.dp))
    }

    if (showEditDialog) {
        val levelChoices = strings.formatProfileLevelChoices()
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            containerColor = CaliSurfaceElevated,
            title = {
                Text(
                    text = strings.editProfileTitle,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = CaliTextPrimary
                )
            },
            text = {
                Column {
                    Text(strings.editNameLabel, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = CaliTextSecondary)
                    Spacer(modifier = Modifier.height(3.dp))
                    OutlinedTextField(
                        value = editName,
                        onValueChange = { editName = it },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CaliNeonLime,
                            unfocusedBorderColor = CaliBorder,
                            focusedTextColor = CaliTextPrimary,
                            unfocusedTextColor = CaliTextPrimary,
                            focusedContainerColor = CaliSurfaceDark,
                            unfocusedContainerColor = CaliSurfaceDark
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(strings.editLevelLabel, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = CaliTextSecondary)
                    Spacer(modifier = Modifier.height(4.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        levelChoices.forEach { lvl ->
                            val isSel = editLevel == lvl
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 48.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSel) CaliNeonLime else CaliSurfaceDark)
                                    .clickable { editLevel = lvl }
                                    .padding(horizontal = 10.dp, vertical = 10.dp),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                Text(
                                    text = lvl,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSel) Color.White else CaliTextPrimary
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(strings.editGoalLabel, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = CaliTextSecondary)
                    Spacer(modifier = Modifier.height(3.dp))
                    OutlinedTextField(
                        value = editGoal,
                        onValueChange = { editGoal = it },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CaliElectricCyan,
                            unfocusedBorderColor = CaliBorder,
                            focusedTextColor = CaliTextPrimary,
                            unfocusedTextColor = CaliTextPrimary,
                            focusedContainerColor = CaliSurfaceDark,
                            unfocusedContainerColor = CaliSurfaceDark
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateProfile(editName.trim(), editLevel, editGoal.trim())
                        showEditDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CaliNeonLime),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text(
                        text = strings.saveAction,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showEditDialog = false },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text(text = strings.cancelAction, color = CaliTextSecondary)
                }
            }
        )
    }

    if (showPhotoViewer) {
        ProfilePhotoViewer(
            fotoBase64 = currentUser.fotoBase64,
            fotoUrl = currentUser.fotoUrl,
            nome = currentUser.name.ifBlank { "Atleta CaliForm" },
            closeText = strings.closeText,
            changePhotoText = strings.photoViewerChangePhotoButton,
            onChangePhotoClick = {
                photoPickerLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            },
            onDismiss = { showPhotoViewer = false }
        )
    }
}

@Composable
private fun PodiumColumn(
    rank: StudentRank,
    positionLabel: String,
    badgeColor: Color,
    height: Dp,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(badgeColor.copy(alpha = 0.2f))
                .border(1.dp, badgeColor, RoundedCornerShape(6.dp))
                .padding(horizontal = 6.dp, vertical = 2.dp)
        ) {
            Text(
                text = positionLabel,
                fontSize = 12.sp,
                fontWeight = FontWeight.Black,
                color = badgeColor
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        AthleteAvatar(
            fotoBase64 = if (rank.isAnonymousMasked) "" else rank.fotoBase64,
            fotoUrl = if (rank.isAnonymousMasked) "" else rank.fotoUrl,
            nome = rank.name,
            size = 38.dp,
            borderColor = if (rank.isCurrentUser) CaliNeonLime else badgeColor
        )

        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = rank.name.split(" ").firstOrNull() ?: rank.name,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = if (rank.isCurrentUser) CaliThemeOrange else CaliTextPrimary,
            maxLines = 1
        )
        Text(
            text = "${rank.points}p",
            fontSize = 12.sp,
            fontWeight = FontWeight.Black,
            color = CaliThemeOrange
        )

        Spacer(modifier = Modifier.height(6.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .clip(RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp))
                .background(
                    if (rank.isCurrentUser) CaliNeonLime.copy(alpha = 0.25f) else CaliSurfaceElevated
                )
                .border(
                    width = 1.dp,
                    color = if (rank.isCurrentUser) CaliNeonLime else badgeColor.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "#${rank.rank}",
                fontSize = 18.sp,
                fontWeight = FontWeight.Black,
                color = if (rank.isCurrentUser) CaliNeonLime else badgeColor
            )
        }
    }
}

@Composable
private fun StatMetricCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CaliSurfaceElevated),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier.border(1.dp, CaliBorder, RoundedCornerShape(12.dp))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = CaliNeonLime,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = value,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Black,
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
    }
}
