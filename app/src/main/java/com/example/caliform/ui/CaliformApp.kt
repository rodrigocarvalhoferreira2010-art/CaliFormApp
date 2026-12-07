package com.example.caliform.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SportsGymnastics
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.caliform.data.AuthSessionState
import com.example.caliform.data.CaliformRepository
import com.example.caliform.data.CalisthenicsData
import com.example.caliform.i18n.AppLanguage
import com.example.caliform.i18n.LocalAppLanguage
import com.example.caliform.i18n.LocalAppStrings
import com.example.caliform.model.AuthorizedAccount
import com.example.caliform.model.BodyArea
import com.example.caliform.model.DenunciaRecord
import com.example.caliform.model.DenunciaType
import com.example.caliform.model.DifficultyLevel
import com.example.caliform.model.DirectChatMessage
import com.example.caliform.model.Equipment
import com.example.caliform.model.Exercise
import com.example.caliform.model.FriendContact
import com.example.caliform.model.SystemControlState
import com.example.caliform.model.Workout
import com.example.caliform.ui.components.BannedAccountScreen
import com.example.caliform.ui.components.HamburgerTopBar
import com.example.caliform.ui.components.MaintenanceBanner
import com.example.caliform.ui.screens.AdminScreen
import com.example.caliform.ui.screens.AiCoachScreen
import com.example.caliform.ui.screens.AllAchievementsScreen
import com.example.caliform.ui.screens.AuthScreen
import com.example.caliform.ui.screens.CaliformSplashScreen
import com.example.caliform.ui.screens.ChatScreen
import com.example.caliform.ui.screens.ContactsScreen
import com.example.caliform.ui.screens.ExerciseDetailScreen
import com.example.caliform.ui.screens.ExercisesScreen
import com.example.caliform.ui.screens.HistoryScreen
import com.example.caliform.ui.screens.MiniFichaOnboardingScreen
import com.example.caliform.ui.screens.ProfileLoginScreen
import com.example.caliform.ui.screens.PublicProfileScreen
import com.example.caliform.ui.screens.SettingsScreen
import com.example.caliform.ui.screens.WorkoutPlayerScreen
import com.example.caliform.ui.screens.WorkoutsScreen
import com.example.ui.theme.CaliNeonLime
import com.example.ui.theme.CaliSurfaceDark
import com.example.ui.theme.CaliTextPrimary
import com.example.ui.theme.CaliTextSecondary

@Composable
fun CaliformApp(
    externalRepository: CaliformRepository? = null
) {
    val context = LocalContext.current
    val repository = remember(externalRepository) { externalRepository ?: CaliformRepository(context) }

    val authSessionState by repository.authSessionState.collectAsState()
    val isInitialDataLoaded by repository.isInitialDataLoaded.collectAsState()
    val currentUser by repository.currentUser.collectAsState()
    val allUsers by repository.allUsers.collectAsState()
    val leaderboard by repository.leaderboard.collectAsState()
    val historyList by repository.history.collectAsState()
    val masteredExerciseIds by repository.masteredExercises.collectAsState()
    val allWorkouts by repository.allWorkouts.collectAsState()
    val chatMessages by repository.chatMessages.collectAsState()
    val isAiTyping by repository.isAiTyping.collectAsState()
    val seasonState by repository.seasonState.collectAsState()
    val currentLanguage by repository.currentLanguage.collectAsState()
    val currentLanguageCode by repository.currentLanguageCode.collectAsState()
    val appStrings by repository.currentStrings.collectAsState()
    val isDarkTheme by repository.isDarkTheme.collectAsState()
    val friends by repository.friends.collectAsState()
    val unreadSocialCount by repository.unreadSocialCount.collectAsState()
    val activeChatMessages by repository.activeChatMessages.collectAsState()
    val notificationDiagnostics by repository.notificationDiagnostics.collectAsState()
    val isCurrentUserAdmin by repository.isCurrentUserAdmin.collectAsState()
    val adminsList by repository.adminsList.collectAsState()
    val systemControlState by repository.systemControlState.collectAsState()
    val adminAuditLogs by repository.adminAuditLogs.collectAsState()
    val adminUserEmails by repository.adminUserEmails.collectAsState()
    val adminChatThreads by repository.adminChatThreads.collectAsState()
    val adminReportsSnapshot by repository.adminReportsSnapshot.collectAsState()
    val adminReportMessages by repository.adminReportMessages.collectAsState()
    val isAdminReportAiTyping by repository.isAdminReportAiTyping.collectAsState()
    val denunciasList by repository.denunciasList.collectAsState()
    val authorizedAccounts by repository.authorizedAccounts.collectAsState()

    val exerciseMap = remember { CalisthenicsData.exercises.associateBy { it.id } }

    val resolvedStrings = remember(currentLanguageCode, appStrings) { appStrings }

    CompositionLocalProvider(
        LocalAppLanguage provides currentLanguage,
        LocalAppStrings provides resolvedStrings
    ) {
        // ================= CONTROLO DE SESSÃO FIREBASE AUTH =================
        when (val state = authSessionState) {
            AuthSessionState.Loading -> {
                CaliformSplashScreen(message = appStrings.splashCheckingSession)
            }
            AuthSessionState.Unauthenticated -> {
                AuthScreen(
                    onAuthenticateWithEmail = { email, password, isCreateAccount ->
                        repository.signInOrRegisterAuthorizedAccount(
                            rawEmail = email,
                            rawPassword = password,
                            preferCreateAccount = isCreateAccount
                        )
                    },
                    onSendPasswordReset = { email ->
                        repository.sendPasswordResetConfirmationEmail(email)
                    }
                )
            }
            is AuthSessionState.Authenticated -> {
                var minSplashElapsed by remember(state.uid) { mutableStateOf(false) }
                LaunchedEffect(state.uid) {
                    kotlinx.coroutines.delay(900L)
                    minSplashElapsed = true
                }

                if (!isInitialDataLoaded || !minSplashElapsed) {
                    CaliformSplashScreen(message = appStrings.splashSyncingAccount)
                } else {
                    LaunchedEffect(state.uid) {
                        repository.recordSessionHeartbeat(addAppOpenMinutes = 1)
                        while (true) {
                            kotlinx.coroutines.delay(60_000L)
                            repository.recordSessionHeartbeat(addAppOpenMinutes = 1)
                        }
                    }
                    key(state.uid) {
                        AuthenticatedCaliformContent(
                            repository = repository,
                            currentUser = currentUser,
                            allUsers = allUsers,
                            leaderboard = leaderboard.ifEmpty { repository.getStudentLeaderboard() },
                            historyList = historyList,
                            masteredExerciseIds = masteredExerciseIds,
                            allWorkouts = allWorkouts,
                            chatMessages = chatMessages,
                            isAiTyping = isAiTyping,
                            seasonState = seasonState,
                            currentLanguage = currentLanguage,
                            isDarkTheme = isDarkTheme,
                            friends = friends,
                            unreadSocialCount = unreadSocialCount,
                            activeChatMessages = activeChatMessages,
                            notificationDiagnostics = notificationDiagnostics,
                            isCurrentUserAdmin = isCurrentUserAdmin,
                            adminsList = adminsList,
                            systemControlState = systemControlState,
                            adminAuditLogs = adminAuditLogs,
                            adminUserEmails = adminUserEmails,
                            adminChatThreads = adminChatThreads,
                            adminReportsSnapshot = adminReportsSnapshot,
                            adminReportMessages = adminReportMessages,
                            isAdminReportAiTyping = isAdminReportAiTyping,
                            denunciasList = denunciasList,
                            authorizedAccounts = authorizedAccounts,
                            exerciseMap = exerciseMap
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AuthenticatedCaliformContent(
    repository: CaliformRepository,
    currentUser: com.example.caliform.model.UserProfile,
    allUsers: List<com.example.caliform.model.UserProfile>,
    leaderboard: List<com.example.caliform.model.StudentRank>,
    historyList: List<com.example.caliform.model.HistoryRecord>,
    masteredExerciseIds: Set<String>,
    allWorkouts: List<Workout>,
    chatMessages: List<com.example.caliform.model.ChatMessage>,
    isAiTyping: Boolean,
    seasonState: com.example.caliform.model.SeasonState,
    currentLanguage: AppLanguage,
    isDarkTheme: Boolean,
    friends: List<FriendContact>,
    unreadSocialCount: Int,
    activeChatMessages: List<DirectChatMessage>,
    notificationDiagnostics: com.example.caliform.data.NotificationDiagnosticsSnapshot,
    isCurrentUserAdmin: Boolean,
    adminsList: List<com.example.caliform.model.AdminMember>,
    systemControlState: SystemControlState,
    adminAuditLogs: List<com.example.caliform.model.AdminAuditLog>,
    adminUserEmails: Map<String, String>,
    adminChatThreads: List<com.example.caliform.model.AdminChatThreadSummary>,
    adminReportsSnapshot: com.example.caliform.model.AdminReportsSnapshot,
    adminReportMessages: List<com.example.caliform.model.AdminReportMessage>,
    isAdminReportAiTyping: Boolean,
    denunciasList: List<DenunciaRecord>,
    authorizedAccounts: List<AuthorizedAccount>,
    exerciseMap: Map<String, Exercise>
) {
    val strings = LocalAppStrings.current
    if (currentUser.banido && !isCurrentUserAdmin) {
        BannedAccountScreen(
            user = currentUser,
            onLogout = { repository.logout() }
        )
        return
    }
    if (!currentUser.miniFichaConcluida) {
        MiniFichaOnboardingScreen(
            currentUser = currentUser,
            onSubmitMiniFicha = { first, last, gender, dob, age, level, plan ->
                repository.submitOnboardingMiniFicha(
                    primeiroNome = first,
                    ultimoNome = last,
                    genero = gender,
                    dataNascimento = dob,
                    idade = age,
                    nivelBase = level,
                    planoSemanal = plan
                )
            },
            onLogout = { repository.logout() }
        )
        return
    }
    var currentScreen by remember { mutableStateOf("workouts") } // workouts, exercises, ai_coach, history, profile, settings, contacts, admin
    var isHamburgerExpanded by remember { mutableStateOf(false) }

    var selectedExercise by remember { mutableStateOf<Exercise?>(null) }
    var activeWorkout by remember { mutableStateOf<Workout?>(null) }
    var activeChatFriendUid by remember { mutableStateOf<String?>(null) }
    var publicProfileTargetUid by remember { mutableStateOf<String?>(null) }
    var allAchievementsTargetUid by remember { mutableStateOf<String?>(null) }

    DisposableEffect(activeChatFriendUid) {
        val uid = activeChatFriendUid
        if (!uid.isNullOrBlank()) {
            repository.startDirectChatListener(uid)
        } else {
            repository.stopDirectChatListener()
        }
        onDispose {
            if (!uid.isNullOrBlank()) {
                repository.stopDirectChatListener()
            }
        }
    }

    // Filtros de Exercícios
    var selectedArea by remember { mutableStateOf<BodyArea?>(null) }
    var selectedExerciseDifficulty by remember { mutableStateOf<DifficultyLevel?>(null) }
    var selectedExerciseEquipment by remember { mutableStateOf<Equipment?>(null) }
    var searchQuery by remember { mutableStateOf("") }

    // Gerenciador do Botão Físico "Retroceder"
    BackHandler(
        enabled = isHamburgerExpanded ||
            allAchievementsTargetUid != null ||
            publicProfileTargetUid != null ||
            activeChatFriendUid != null ||
            selectedExercise != null ||
            activeWorkout != null ||
            currentScreen != "workouts"
    ) {
        if (isHamburgerExpanded) {
            isHamburgerExpanded = false
        } else if (allAchievementsTargetUid != null) {
            allAchievementsTargetUid = null
        } else if (publicProfileTargetUid != null) {
            publicProfileTargetUid = null
        } else if (activeChatFriendUid != null) {
            activeChatFriendUid = null
        } else if (selectedExercise != null) {
            selectedExercise = null
        } else if (activeWorkout != null) {
            activeWorkout = null
        } else if (currentScreen != "workouts") {
            currentScreen = "workouts"
        }
    }

    // Reprodutor Ativo do Treino
    if (activeWorkout != null) {
        val workoutBeingPlayed = activeWorkout!!
        WorkoutPlayerScreen(
            workout = workoutBeingPlayed,
            exerciseMap = exerciseMap,
            defaultRestSeconds = currentUser.descansoPadraoSegundos,
            timerSoundEnabled = currentUser.somCronometro,
            timerVibrationEnabled = currentUser.vibracaoCronometro,
            keepScreenOn = currentUser.manterEcraLigado,
            onFinishAndLog = { title, fullDurationMin, completedExNames, diff, completedSteps, totalSteps, rating, notes ->
                val result = repository.submitCompletedWorkout(
                    workoutTitle = title,
                    fullWorkoutDurationMinutes = fullDurationMin,
                    completedExerciseNames = completedExNames,
                    difficulty = diff,
                    completedStepsCount = completedSteps,
                    totalStepsCount = totalSteps,
                    ratingStars = rating,
                    notes = notes,
                    isFromAiCoach = workoutBeingPlayed.isAiGenerated,
                    isRecoveryWorkout = workoutBeingPlayed.isRecoveryWorkout
                )
                if (result.isSuccess) {
                    activeWorkout = null
                    currentScreen = "history"
                }
                result
            },
            onClose = { activeWorkout = null }
        )
        return
    }

    // Detalhe do Exercício
    if (selectedExercise != null) {
        val ex = selectedExercise!!
        ExerciseDetailScreen(
            exercise = ex,
            isMastered = masteredExerciseIds.contains(ex.id),
            onToggleMastery = { id -> repository.toggleMastery(id) },
            onBack = { selectedExercise = null },
            onNavigateToExercise = { nextId ->
                val next = repository.getExerciseById(nextId)
                if (next != null) {
                    selectedExercise = next
                }
            }
        )
        return
    }

    // Ecrã Completo de Conquistas e Medalhas com Filtros ("Ver Mais")
    if (allAchievementsTargetUid != null) {
        val targetUid = allAchievementsTargetUid!!
        val targetProfile = if (targetUid == currentUser.id) {
            currentUser
        } else {
            allUsers.find { it.id == targetUid } ?: currentUser
        }
        val targetRankPos = leaderboard.find { it.uid == targetUid }?.rank
        AllAchievementsScreen(
            targetUser = targetProfile,
            posicaoRanking = targetRankPos,
            onBack = { allAchievementsTargetUid = null }
        )
        return
    }

    // Perfil Público de Outro Atleta
    if (publicProfileTargetUid != null) {
        PublicProfileScreen(
            targetUid = publicProfileTargetUid!!,
            currentUser = currentUser,
            allUsers = allUsers,
            leaderboard = leaderboard,
            friends = friends,
            onBack = { publicProfileTargetUid = null },
            onSendFriendRequest = { uid, name, foto ->
                repository.sendFriendRequest(uid, name, foto)
            },
            onAcceptFriendRequest = { uid -> repository.acceptFriendRequest(uid) },
            onOpenChat = { uid ->
                publicProfileTargetUid = null
                currentScreen = "contacts"
                activeChatFriendUid = uid
            },
            onRemoveFriend = { uid ->
                val res = repository.removeFriend(uid)
                if (res.isSuccess) {
                    if (activeChatFriendUid == uid) {
                        activeChatFriendUid = null
                    }
                    publicProfileTargetUid = null
                }
                res
            },
            onOpenAllAchievements = { uid -> allAchievementsTargetUid = uid },
            onReportUser = { targetUid, targetName, title, description ->
                repository.submitDenuncia(
                    type = DenunciaType.USER,
                    title = title,
                    description = description,
                    targetUid = targetUid,
                    targetName = targetName
                ).map {}
            },
            isViewerAdmin = isCurrentUserAdmin,
            onBanStudent = { uid, reason -> repository.banUsers(listOf(uid), reason) },
            onUnbanStudent = { uid -> repository.unbanUsers(listOf(uid)) },
            onClearStudentData = { uid -> repository.clearUsersProgress(listOf(uid)) },
            onDeleteStudentAccount = { uid -> repository.deleteUsersByAdmin(listOf(uid)) }
        )
        return
    }

    // Chat Direto com Amigo
    if (activeChatFriendUid != null) {
        ChatScreen(
            currentUser = currentUser,
            friendUid = activeChatFriendUid!!,
            friends = friends,
            allUsers = allUsers,
            messages = activeChatMessages,
            onBack = { activeChatFriendUid = null },
            onOpenPublicProfile = { uid -> publicProfileTargetUid = uid },
            onSendMessage = { friendUid, text -> repository.sendDirectChatMessage(friendUid, text) },
            onEditMessage = { friendUid, msgId, newText ->
                repository.editDirectChatMessage(friendUid, msgId, newText)
            },
            onDeleteMessage = { friendUid, msgId ->
                repository.deleteDirectChatMessage(friendUid, msgId)
            },
            systemControlState = systemControlState
        )
        return
    }

    Scaffold(
        containerColor = CaliSurfaceDark,
        topBar = {
            HamburgerTopBar(
                currentUser = currentUser,
                isExpanded = isHamburgerExpanded,
                onToggleMenu = { isHamburgerExpanded = !isHamburgerExpanded },
                currentScreen = currentScreen,
                unreadSocialCount = unreadSocialCount,
                isAdmin = isCurrentUserAdmin,
                onNavigate = { screen ->
                    if (screen == "admin" && !isCurrentUserAdmin) {
                        currentScreen = "workouts"
                    } else {
                        currentScreen = screen
                    }
                    isHamburgerExpanded = false
                },
                onLogout = {
                    repository.logout()
                    isHamburgerExpanded = false
                }
            )
        },
        bottomBar = {
            // Barra inferior com 5 categorias: Treinos, Exercícios, Coach, Histórico, Perfil
            NavigationBar(
                containerColor = CaliSurfaceDark,
                contentColor = CaliTextPrimary,
                modifier = Modifier
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .testTag("main_bottom_nav_bar")
            ) {
                // 1. Treinos
                NavigationBarItem(
                    selected = currentScreen == "workouts",
                    onClick = {
                        currentScreen = "workouts"
                        isHamburgerExpanded = false
                    },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.FitnessCenter,
                            contentDescription = strings.navWorkouts
                        )
                    },
                    label = {
                        Text(
                            text = strings.navWorkouts,
                            fontSize = 12.sp,
                            fontWeight = if (currentScreen == "workouts") FontWeight.Bold else FontWeight.SemiBold,
                            maxLines = 1
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.White,
                        selectedTextColor = CaliNeonLime,
                        indicatorColor = CaliNeonLime,
                        unselectedIconColor = CaliTextSecondary,
                        unselectedTextColor = CaliTextSecondary
                    ),
                    modifier = Modifier.testTag("nav_item_workouts")
                )

                // 2. Exercícios
                NavigationBarItem(
                    selected = currentScreen == "exercises",
                    onClick = {
                        currentScreen = "exercises"
                        isHamburgerExpanded = false
                    },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.SportsGymnastics,
                            contentDescription = strings.navExercises
                        )
                    },
                    label = {
                        Text(
                            text = strings.navExercises,
                            fontSize = 12.sp,
                            fontWeight = if (currentScreen == "exercises") FontWeight.Bold else FontWeight.SemiBold,
                            maxLines = 1
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.White,
                        selectedTextColor = CaliNeonLime,
                        indicatorColor = CaliNeonLime,
                        unselectedIconColor = CaliTextSecondary,
                        unselectedTextColor = CaliTextSecondary
                    ),
                    modifier = Modifier.testTag("nav_item_exercises")
                )

                // 3. Coach Pessoal
                NavigationBarItem(
                    selected = currentScreen == "ai_coach",
                    onClick = {
                        currentScreen = "ai_coach"
                        isHamburgerExpanded = false
                    },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Chat,
                            contentDescription = strings.navCoach
                        )
                    },
                    label = {
                        Text(
                            text = strings.navCoach,
                            fontSize = 12.sp,
                            fontWeight = if (currentScreen == "ai_coach") FontWeight.Bold else FontWeight.SemiBold,
                            maxLines = 1
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.White,
                        selectedTextColor = CaliNeonLime,
                        indicatorColor = CaliNeonLime,
                        unselectedIconColor = CaliTextSecondary,
                        unselectedTextColor = CaliTextSecondary
                    ),
                    modifier = Modifier.testTag("nav_item_ai_coach")
                )

                // 4. Histórico
                NavigationBarItem(
                    selected = currentScreen == "history",
                    onClick = {
                        currentScreen = "history"
                        isHamburgerExpanded = false
                    },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.History,
                            contentDescription = strings.navHistory
                        )
                    },
                    label = {
                        Text(
                            text = strings.navHistory,
                            fontSize = 12.sp,
                            fontWeight = if (currentScreen == "history") FontWeight.Bold else FontWeight.SemiBold,
                            maxLines = 1
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.White,
                        selectedTextColor = CaliNeonLime,
                        indicatorColor = CaliNeonLime,
                        unselectedIconColor = CaliTextSecondary,
                        unselectedTextColor = CaliTextSecondary
                    ),
                    modifier = Modifier.testTag("nav_item_history")
                )

                // 5. Perfil
                NavigationBarItem(
                    selected = currentScreen == "profile",
                    onClick = {
                        currentScreen = "profile"
                        isHamburgerExpanded = false
                    },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = strings.navProfile
                        )
                    },
                    label = {
                        Text(
                            text = strings.navProfile,
                            fontSize = 12.sp,
                            fontWeight = if (currentScreen == "profile") FontWeight.Bold else FontWeight.SemiBold,
                            maxLines = 1
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.White,
                        selectedTextColor = CaliNeonLime,
                        indicatorColor = CaliNeonLime,
                        unselectedIconColor = CaliTextSecondary,
                        unselectedTextColor = CaliTextSecondary
                    ),
                    modifier = Modifier.testTag("nav_item_profile")
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            MaintenanceBanner(systemState = systemControlState)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
            when (currentScreen) {
                "workouts" -> {
                    WorkoutsScreen(
                        workouts = allWorkouts,
                        onStartWorkout = { workout -> activeWorkout = workout },
                        onViewExercise = { exId ->
                            val ex = repository.getExerciseById(exId)
                            if (ex != null) {
                                selectedExercise = ex
                            }
                        },
                        onNavigateToAiCoach = { currentScreen = "ai_coach" },
                        exerciseMap = exerciseMap,
                        isWeekendRestDay = !CaliformRepository.isScoringDay(),
                        systemControlState = systemControlState
                    )
                }

                "exercises" -> {
                    val filteredExercises = repository.getExercises(
                        bodyArea = selectedArea,
                        difficulty = selectedExerciseDifficulty,
                        equipment = selectedExerciseEquipment,
                        searchQuery = searchQuery
                    )
                    ExercisesScreen(
                        exercises = filteredExercises,
                        masteredExerciseIds = masteredExerciseIds,
                        selectedArea = selectedArea,
                        onSelectArea = { selectedArea = it },
                        selectedDifficulty = selectedExerciseDifficulty,
                        onSelectDifficulty = { selectedExerciseDifficulty = it },
                        selectedEquipment = selectedExerciseEquipment,
                        onSelectEquipment = { selectedExerciseEquipment = it },
                        searchQuery = searchQuery,
                        onSearchQueryChange = { searchQuery = it },
                        onExerciseClick = { ex -> selectedExercise = ex }
                    )
                }

                "ai_coach" -> {
                    AiCoachScreen(
                        currentUser = currentUser,
                        historyList = historyList,
                        chatMessages = chatMessages,
                        onSendMessage = { prompt -> repository.sendUserChatMessage(prompt) },
                        onAcceptMission = { messageId -> repository.acceptMission(messageId) },
                        onRejectMission = { messageId -> repository.rejectMission(messageId) },
                        onStartWorkout = { workout -> activeWorkout = workout },
                        onGenerateCustomWorkout = { level, durationMin, equipList ->
                            repository.generateAiWorkout(level, durationMin, equipList)
                        },
                        exerciseMap = exerciseMap,
                        isAiTyping = isAiTyping,
                        onResetAiChat = { repository.resetCoachAiSession() }
                    )
                }

                "history" -> {
                    HistoryScreen(
                        currentUser = currentUser,
                        historyList = historyList,
                        onClearHistory = { repository.clearHistory() },
                        onRepeatWorkout = { title ->
                            val match = allWorkouts.find { it.title == title }
                            if (match != null) {
                                activeWorkout = match
                            }
                        }
                    )
                }

                "profile" -> {
                    ProfileLoginScreen(
                        currentUser = currentUser,
                        allUsers = allUsers,
                        leaderboard = leaderboard,
                        seasonState = seasonState,
                        onUpdateProfile = { name, level, goal ->
                            repository.updateProfile(name, level, goal)
                        },
                        onUpdateProfilePhotoUri = { uri ->
                            repository.updateProfilePhotoFromUri(uri)
                        },
                        onOpenPublicProfile = { uid ->
                            publicProfileTargetUid = uid
                        },
                        onOpenAllAchievements = {
                            allAchievementsTargetUid = currentUser.id
                        },
                        onLogout = { repository.logout() },
                        exerciseMap = exerciseMap,
                        historyList = historyList
                    )
                }

                "contacts" -> {
                    ContactsScreen(
                        currentUser = currentUser,
                        friends = friends,
                        allUsers = allUsers,
                        onSearchByEmail = { email -> repository.searchAthleteByEmail(email) },
                        onSendFriendRequest = { uid, name, foto ->
                            repository.sendFriendRequest(uid, name, foto)
                        },
                        onAcceptFriendRequest = { uid -> repository.acceptFriendRequest(uid) },
                        onDeclineFriendRequest = { uid -> repository.declineFriendRequest(uid) },
                        onOpenChat = { uid -> activeChatFriendUid = uid },
                        onOpenPublicProfile = { uid -> publicProfileTargetUid = uid }
                    )
                }

                "settings" -> {
                    SettingsScreen(
                        currentUser = currentUser,
                        currentLanguage = currentLanguage,
                        isDarkTheme = isDarkTheme,
                        onSelectTheme = { tema -> repository.setAppTheme(tema) },
                        onSelectLanguage = { selected -> repository.setAccountLanguage(selected) },
                        onSelectRestSeconds = { seconds -> repository.setDefaultRestSeconds(seconds) },
                        onToggleTimerSound = { enabled -> repository.setTimerSoundEnabled(enabled) },
                        onToggleTimerVibration = { enabled -> repository.setTimerVibrationEnabled(enabled) },
                        onToggleKeepScreenOn = { enabled -> repository.setKeepScreenOn(enabled) },
                        onToggleHabitualEquipment = { label -> repository.toggleHabitualEquipment(label) },
                        onSelectBaseLevel = { level -> repository.setBaseTrainingLevel(level) },
                        onSavePhysicalLimitation = { limitation -> repository.setPhysicalLimitation(limitation) },
                        onToggleAnonymousRanking = { anonymous -> repository.setAnonymousRanking(anonymous) },
                        onUpdateProfilePhotoUri = { uri -> repository.updateProfilePhotoFromUri(uri) },
                        onRemoveProfilePhoto = { repository.updateProfilePhoto("") },
                        onToggleNotifMessages = { enabled -> repository.setNotifMensagens(enabled) },
                        onToggleNotifMotivation = { enabled -> repository.setNotifMotivacao(enabled) },
                        onToggleNotifUpdates = { enabled -> repository.setNotifAtualizacoes(enabled) },
                        notificationDiagnostics = notificationDiagnostics,
                        onSyncLocationTimezone = { repository.syncLocationAndTimezoneNow().timeZoneId },
                        onSelectReminderTime = { hour, minute -> repository.setNotificationReminderTime(hour, minute) },
                        onSendTestNotification = { repository.sendDiagnosticTestNotification() },
                        isAdmin = isCurrentUserAdmin,
                        onOpenAdminPanel = {
                            if (isCurrentUserAdmin) currentScreen = "admin"
                        },
                        onReportBug = { title, description ->
                            repository.submitDenuncia(
                                type = DenunciaType.BUG,
                                title = title,
                                description = description
                            ).map {}
                        },
                        onChangePassword = { oldPass, newPass, confirmPass ->
                            repository.changeAccountPassword(oldPass, newPass, confirmPass)
                        },
                        onSendPasswordResetEmail = { email ->
                            repository.sendPasswordResetConfirmationEmail(email)
                        },
                        onLogout = { repository.logout() },
                        onDeleteAccount = { repository.deleteAccountAndData() }
                    )
                }

                "admin" -> {
                    AdminScreen(
                        isAdmin = isCurrentUserAdmin,
                        currentUser = currentUser,
                        allUsers = allUsers,
                        userEmails = adminUserEmails,
                        adminsList = adminsList,
                        systemState = systemControlState,
                        auditLogs = adminAuditLogs,
                        chatThreads = adminChatThreads,
                        onBackHome = { currentScreen = "workouts" },
                        onRefreshEmails = { repository.refreshAdminUserEmails() },
                        onAddAdminByEmail = { email -> repository.addAdminByEmail(email) },
                        onRevokeAdmin = { uid -> repository.revokeAdmin(uid) },
                        onBanUsers = { uids, reason -> repository.banUsers(uids, reason) },
                        onUnbanUsers = { uids -> repository.unbanUsers(uids) },
                        onClearUsersProgress = { uids -> repository.clearUsersProgress(uids) },
                        onDeleteUsers = { uids -> repository.deleteUsersByAdmin(uids) },
                        onAdjustUserScoreAndAchievements = { uid, total, weekly, manual ->
                            repository.adjustUserScoreAndAchievements(uid, total, weekly, manual)
                        },
                        onResetGlobalRanking = { repository.resetGlobalRanking() },
                        onSendGlobalBroadcast = { title, msg -> repository.sendGlobalBroadcast(title, msg) },
                        onSetChatsLocked = { locked, reason -> repository.setChatsLocked(locked, reason) },
                        onUpdatePinnedNotice = { active, title, text -> repository.updatePinnedNotice(active, title, text) },
                        onSetMaintenanceMode = { enabled, msg -> repository.setMaintenanceMode(enabled, msg) },
                        onRefreshChatsForModeration = { repository.refreshAdminChatsForModeration() },
                        onDeleteChatMessage = { chatId, msgId -> repository.deleteMessageAsAdmin(chatId, msgId) },
                        reportsSnapshot = adminReportsSnapshot,
                        reportMessages = adminReportMessages,
                        isReportAiTyping = isAdminReportAiTyping,
                        onRefreshReports = { repository.refreshAdminReports() },
                        onAskReportsAi = { question -> repository.askAdminReportsAi(question) },
                        onResetReportsAi = { repository.resetAdminReportsAi() },
                        denunciasList = denunciasList,
                        onSetUserRole = { uid, newRole -> repository.setUserRoleByAdmin(uid, newRole) },
                        onReviewDenuncia = { denunciaId, newStatus, adminNotes ->
                            repository.reviewDenuncia(denunciaId, newStatus, adminNotes)
                        },
                        onLoadUserDetailedReport = { targetUid ->
                            repository.loadUserDetailedReport(targetUid)
                        },
                        authorizedAccounts = authorizedAccounts,
                        onAddAuthorizedAccount = { email, role ->
                            repository.addAuthorizedAccount(email, role)
                        },
                        onSetAuthorizedAccountActive = { emailKey, active ->
                            repository.setAuthorizedAccountActive(emailKey, active)
                        },
                        onRemoveAuthorizedAccount = { emailKey ->
                            repository.removeAuthorizedAccount(emailKey)
                        }
                    )
                }
            }
            }
        }
    }
}
