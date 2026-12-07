package com.example.caliform.data

import android.content.Context
import android.net.Uri
import android.os.Build
import com.example.R
import com.example.caliform.ai.AiCoachRepository
import com.example.caliform.ai.AiResetManager
import com.example.caliform.ai.UserCoachAiService
import com.example.caliform.i18n.AppLanguage
import com.example.caliform.i18n.AppStrings
import com.example.caliform.i18n.LanguageManager
import com.example.caliform.location.LocationTimezoneResult
import com.example.caliform.location.LocationTimezoneSyncManager
import com.example.caliform.location.TimezoneGeoResolver
import com.example.caliform.model.AdminAuditLog
import com.example.caliform.model.AdminChatThreadSummary
import com.example.caliform.model.AdminMember
import com.example.caliform.model.AdminReportMessage
import com.example.caliform.model.AdminReportsSnapshot
import com.example.caliform.model.AnalyticsSessionRecord
import com.example.caliform.model.AppUserRole
import com.example.caliform.model.AthleteClass
import com.example.caliform.model.AuthorizedAccount
import com.example.caliform.model.BodyArea
import com.example.caliform.model.ChatMessage
import com.example.caliform.model.DayPeriod
import com.example.caliform.model.DenunciaRecord
import com.example.caliform.model.DenunciaStatus
import com.example.caliform.model.DenunciaType
import com.example.caliform.model.DifficultyLevel
import com.example.caliform.model.DirectChatMessage
import com.example.caliform.model.DurationCategory
import com.example.caliform.model.EmailSearchResult
import com.example.caliform.model.Equipment
import com.example.caliform.model.Exercise
import com.example.caliform.model.FriendContact
import com.example.caliform.model.FriendshipStatus
import com.example.caliform.model.GlobalBroadcast
import com.example.caliform.model.HistoryRecord
import com.example.caliform.model.MissionStatus
import com.example.caliform.model.SeasonState
import com.example.caliform.model.StudentRank
import com.example.caliform.model.SystemControlState
import com.example.caliform.model.UserDetailedReport
import com.example.caliform.model.UserProfile
import com.example.caliform.model.WeeklyPlanOption
import com.example.caliform.model.Workout
import com.example.caliform.notifications.CaliFormNotificationManager
import com.example.caliform.notifications.MotivationScheduler
import com.example.caliform.notifications.NotificationSchedulePlanner
import com.example.caliform.ui.components.ChatMessageOptions
import com.example.caliform.util.ProfileImageUtils
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.MetadataChanges
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.UUID
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.roundToInt

sealed class AuthSessionState {
    data object Loading : AuthSessionState()
    data object Unauthenticated : AuthSessionState()
    data class Authenticated(val uid: String) : AuthSessionState()
}

class CaliformRepository(
    private val context: Context,
    private val useCloudSync: Boolean = true
) {

    private val repositoryScope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private var firestoreSyncJob: Job? = null
    private var privateEmailCache: String = ""
    private val isSubmittingWorkout = AtomicBoolean(false)
    private val languageManager = LanguageManager(context)
    @Volatile
    private var pendingLanguageSyncCode: String? = null
    @Volatile
    private var hasExplicitThemeChange: Boolean = false

    val currentLanguage: StateFlow<AppLanguage> = languageManager.currentLanguage
    val currentLanguageCode: StateFlow<String> = languageManager.currentLanguageCode
    val currentStrings: StateFlow<AppStrings> = languageManager.currentStrings

    private val _authSessionState = MutableStateFlow<AuthSessionState>(
        if (useCloudSync) AuthSessionState.Loading else AuthSessionState.Unauthenticated
    )
    val authSessionState: StateFlow<AuthSessionState> = _authSessionState.asStateFlow()

    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    private val _currentUser = MutableStateFlow(CalisthenicsData.createDefaultEmptyUser())
    val currentUser: StateFlow<UserProfile> = _currentUser.asStateFlow()

    private val _history = MutableStateFlow<List<HistoryRecord>>(emptyList())
    val history: StateFlow<List<HistoryRecord>> = _history.asStateFlow()

    private val _allUsers = MutableStateFlow<List<UserProfile>>(emptyList())
    val allUsers: StateFlow<List<UserProfile>> = _allUsers.asStateFlow()

    private val _leaderboard = MutableStateFlow<List<StudentRank>>(emptyList())
    val leaderboard: StateFlow<List<StudentRank>> = _leaderboard.asStateFlow()

    private val _masteredExercises = MutableStateFlow<Set<String>>(emptySet())
    val masteredExercises: StateFlow<Set<String>> = _masteredExercises.asStateFlow()

    private val _allWorkouts = MutableStateFlow(CalisthenicsData.workouts)
    val allWorkouts: StateFlow<List<Workout>> = _allWorkouts.asStateFlow()

    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _isAiTyping = MutableStateFlow(false)
    val isAiTyping: StateFlow<Boolean> = _isAiTyping.asStateFlow()

    private val _isAccountLoading = MutableStateFlow(false)
    val isAccountLoading: StateFlow<Boolean> = _isAccountLoading.asStateFlow()

    private val _accountLoadingMessage = MutableStateFlow("A carregar conta do aluno...")
    val accountLoadingMessage: StateFlow<String> = _accountLoadingMessage.asStateFlow()

    private val _syncError = MutableStateFlow<String?>(null)
    val syncError: StateFlow<String?> = _syncError.asStateFlow()

    private val _isInitialDataLoaded = MutableStateFlow(!useCloudSync)
    val isInitialDataLoaded: StateFlow<Boolean> = _isInitialDataLoaded.asStateFlow()

    private val _isDarkTheme = MutableStateFlow(CaliformPreferences.getCachedDarkTheme(context))
    val isDarkTheme: StateFlow<Boolean> = _isDarkTheme.asStateFlow()

    private val _seasonState = MutableStateFlow(SeasonState(currentWeekId = getCompetitiveWeekKey()))
    val seasonState: StateFlow<SeasonState> = _seasonState.asStateFlow()

    private val _friends = MutableStateFlow<List<FriendContact>>(emptyList())
    val friends: StateFlow<List<FriendContact>> = _friends.asStateFlow()

    private val _unreadSocialCount = MutableStateFlow(0)
    val unreadSocialCount: StateFlow<Int> = _unreadSocialCount.asStateFlow()

    private val _activeChatMessages = MutableStateFlow<List<DirectChatMessage>>(emptyList())
    val activeChatMessages: StateFlow<List<DirectChatMessage>> = _activeChatMessages.asStateFlow()

    private val _notificationDiagnostics = MutableStateFlow(
        CaliformPreferences.getNotificationDiagnosticsFast(context)
    )
    val notificationDiagnostics: StateFlow<NotificationDiagnosticsSnapshot> =
        _notificationDiagnostics.asStateFlow()

    private var directChatListenerJob: Job? = null
    private var activeChatFriendUid: String? = null
    @Volatile
    private var lastObservedAuthUid: String = ""
    @Volatile
    private var activeTelemetrySessionId: String = ""
    @Volatile
    private var activeTelemetrySessionUid: String = ""
    @Volatile
    private var activeTelemetryStartedAtMillis: Long = 0L
    @Volatile
    private var activeTelemetryCreatedInCloud: Boolean = false
    @Volatile
    private var activeTelemetryAppOpenMinutes: Int = 0
    @Volatile
    private var activeTelemetryWorkoutMinutes: Int = 0
    @Volatile
    private var activeTelemetryWorkoutsCompleted: Int = 0

    private val adminDelegate = AdminRepositoryDelegate(
        context = context,
        useCloudSync = useCloudSync,
        getDb = { getDb() },
        getAuth = { getAuth() },
        currentUserFlow = _currentUser,
        allUsersFlow = _allUsers,
        historyFlow = _history,
        leaderboardFlow = _leaderboard,
        activeChatMessagesFlow = _activeChatMessages,
        getAnonymousLabel = { currentStrings.value.anonymousAthleteLabel },
        getCurrentEmail = { privateEmailCache.ifBlank { _currentUser.value.email } },
        getCurrentLanguage = { currentLanguage.value }
    )

    val isCurrentUserAdmin: StateFlow<Boolean> = adminDelegate.isCurrentUserAdmin
    val adminsList: StateFlow<List<AdminMember>> = adminDelegate.adminsList
    val systemControlState: StateFlow<SystemControlState> = adminDelegate.systemControlState
    val globalBroadcasts: StateFlow<List<GlobalBroadcast>> = adminDelegate.globalBroadcasts
    val adminAuditLogs: StateFlow<List<AdminAuditLog>> = adminDelegate.adminAuditLogs
    val adminUserEmails: StateFlow<Map<String, String>> = adminDelegate.adminUserEmails
    val adminChatThreads: StateFlow<List<AdminChatThreadSummary>> = adminDelegate.adminChatThreads
    val adminReportsSnapshot: StateFlow<AdminReportsSnapshot> = adminDelegate.adminReportsSnapshot
    val adminReportMessages: StateFlow<List<AdminReportMessage>> = adminDelegate.adminReportMessages
    val isAdminReportAiTyping: StateFlow<Boolean> = adminDelegate.isAdminReportAiTyping
    val denunciasList: StateFlow<List<DenunciaRecord>> = adminDelegate.denunciasList
    val authorizedAccounts: StateFlow<List<AuthorizedAccount>> = adminDelegate.authorizedAccounts

    init {
        AiResetManager.purgeLegacyResiduesIfNeeded(context)
        initAiChatMemory()
        if (useCloudSync) {
            observeFirebaseAuth()
        }
        repositoryScope.launch(Dispatchers.IO) {
            runCatching { CaliFormNotificationManager.ensureChannels(context) }
            CaliformPreferences.saveActiveLanguageFast(context, currentLanguage.value.code)
            val localSettings = CaliformPreferences.readSettings(context, null)
            if (!hasExplicitThemeChange) {
                _isDarkTheme.value = localSettings.tema != "light"
            }
            CaliformPreferences.saveNotificationFlagsFast(
                context,
                notifMensagens = localSettings.notifMensagens,
                notifMotivacao = localSettings.notifMotivacao,
                notifAtualizacoes = localSettings.notifAtualizacoes
            )
            CaliformPreferences.saveReminderTimeFast(
                context,
                localSettings.notifHora,
                localSettings.notifMinuto
            )
            val syncedTz = when {
                useCloudSync && LocationTimezoneSyncManager.hasLocationPermission(context) ->
                    LocationTimezoneSyncManager.syncCurrentLocationAndTimezone(context)
                localSettings.zonaHoraria.isBlank() ->
                    TimezoneGeoResolver.resolveDeviceFallback()
                else -> {
                    val tz = TimezoneGeoResolver.safeTimeZone(localSettings.zonaHoraria)
                    LocationTimezoneResult(
                        timeZoneId = tz.id,
                        utcOffsetLabel = TimezoneGeoResolver.formatUtcOffset(tz),
                        locationLabel = localSettings.localizacaoTexto,
                        source = CaliformPreferences.getNotificationDiagnosticsFast(context).locationSource
                    )
                }
            }
            CaliformPreferences.saveTimezoneSyncFast(context, syncedTz)
            runCatching {
                MotivationScheduler.scheduleOrCancel(context, localSettings.notifMotivacao)
            }
            refreshNotificationDiagnostics()
        }
    }

    fun refreshNotificationDiagnostics() {
        _notificationDiagnostics.value = CaliformPreferences.getNotificationDiagnosticsFast(context)
    }

    private fun activeUserTimeZone(): TimeZone {
        val userZone = _currentUser.value.zonaHoraria
        return if (userZone.isNotBlank()) {
            TimezoneGeoResolver.safeTimeZone(userZone, CaliformPreferences.getEffectiveTimeZoneFast(context))
        } else {
            CaliformPreferences.getEffectiveTimeZoneFast(context)
        }
    }

    private fun applyLanguageLocally(language: AppLanguage, uid: String? = null, email: String? = null) {
        val changed = languageManager.applyLanguage(
            language = language,
            uid = uid?.ifBlank { null } ?: _currentUser.value.id.ifBlank { null },
            email = email?.ifBlank { null } ?: privateEmailCache.ifBlank { _currentUser.value.email }
        )
        if (_currentUser.value.idioma != language.code) {
            _currentUser.value = _currentUser.value.copy(idioma = language.code)
        }
        if (changed) {
            refreshAiIntroIfUntouched()
            if (_allUsers.value.isNotEmpty()) {
                _leaderboard.value = buildLeaderboard(
                    users = _allUsers.value,
                    currentUid = _currentUser.value.id,
                    anonymousAthleteLabel = currentStrings.value.anonymousAthleteLabel
                )
            }
        }
    }

    private fun refreshAiIntroIfUntouched() {
        val currentMsgs = _chatMessages.value
        if (currentMsgs.isEmpty() || (currentMsgs.size == 1 && currentMsgs.first().id == "ai_msg_intro")) {
            initAiChatMemory()
        }
    }

    fun setAccountLanguage(language: AppLanguage) {
        pendingLanguageSyncCode = if (useCloudSync) language.code else null
        applyLanguageLocally(
            language = language,
            uid = _currentUser.value.id.ifBlank { null },
            email = privateEmailCache.ifBlank { _currentUser.value.email }
        )

        if (!useCloudSync) return
        val uid = runCatching { getAuth().currentUser?.uid }.getOrNull()
        if (uid == null) {
            pendingLanguageSyncCode = null
            return
        }
        repositoryScope.launch {
            try {
                getDb().collection("users").document(uid)
                    .update(
                        mapOf(
                            "idioma" to language.code,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    .await()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (pendingLanguageSyncCode == language.code) {
                    pendingLanguageSyncCode = null
                }
                handleFirestoreError(e, OperationType.UPDATE, "users/$uid")
            }
        }
    }

    private fun ensureFirebaseAppInitialized() {
        if (FirebaseApp.getApps(context).isEmpty()) {
            FirebaseApp.initializeApp(context)
        }
    }

    private fun getAuth(): FirebaseAuth {
        ensureFirebaseAppInitialized()
        return Firebase.auth
    }

    private fun getDb(): FirebaseFirestore {
        ensureFirebaseAppInitialized()
        return FirebaseFirestore.getInstance(context.getString(R.string.firestore_database_id))
    }

    private fun authStateFlow(auth: FirebaseAuth): Flow<FirebaseUser?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            trySend(firebaseAuth.currentUser)
        }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }

    private fun observeFirebaseAuth() {
        val auth = try {
            getAuth()
        } catch (e: Exception) {
            Log.e("CaliformAuth", "FirebaseAuth init failed", e)
            _authSessionState.value = AuthSessionState.Unauthenticated
            return
        }

        authStateFlow(auth)
            .onEach { firebaseUser ->
                if (firebaseUser == null) {
                    lastObservedAuthUid = ""
                    resetSessionTelemetryState()
                    stopFirestoreSync()
                    stopDirectChatListener()
                    privateEmailCache = ""
                    _currentUser.value = CalisthenicsData.createDefaultEmptyUser()
                    _history.value = emptyList()
                    _allUsers.value = emptyList()
                    _leaderboard.value = emptyList()
                    _friends.value = emptyList()
                    _unreadSocialCount.value = 0
                    _masteredExercises.value = emptySet()
                    _seasonState.value = SeasonState(currentWeekId = getCompetitiveWeekKey())
                    _isLoggedIn.value = false
                    _isInitialDataLoaded.value = true
                    _authSessionState.value = AuthSessionState.Unauthenticated
                    resetCoachAiSession()
                } else {
                    if (lastObservedAuthUid.isNotBlank() && lastObservedAuthUid != firebaseUser.uid) {
                        resetSessionTelemetryState()
                        resetCoachAiSession()
                        adminDelegate.resetAdminReportsAi()
                    }
                    lastObservedAuthUid = firebaseUser.uid
                    privateEmailCache = firebaseUser.email.orEmpty()
                    val cachedAccountLang = languageManager.loadCachedLanguageForAccount(firebaseUser.uid, privateEmailCache)
                    if (cachedAccountLang != null) {
                        applyLanguageLocally(cachedAccountLang, firebaseUser.uid, privateEmailCache)
                    }
                    _isLoggedIn.value = true
                    _authSessionState.value = AuthSessionState.Authenticated(firebaseUser.uid)
                    startFirestoreSync(firebaseUser)
                }
            }
            .launchIn(repositoryScope)
    }

    suspend fun signInOrRegisterAuthorizedAccount(
        rawEmail: String,
        rawPassword: String,
        preferCreateAccount: Boolean? = null
    ): Result<Unit> {
        val cleanEmail = AdminRepositoryDelegate.normalizeEmail(rawEmail)
        if (!AdminRepositoryDelegate.isValidEmailFormat(cleanEmail)) {
            return Result.failure(IllegalArgumentException("INVALID_EMAIL"))
        }
        if (rawPassword.length < 6) {
            return Result.failure(IllegalArgumentException("WEAK_PASSWORD"))
        }

        val isBootstrap = AdminRepositoryDelegate.isBootstrapEmail(cleanEmail)
        if (!useCloudSync) {
            val allowedEntry = adminDelegate.authorizedAccounts.value.firstOrNull {
                AdminRepositoryDelegate.normalizeEmail(it.email) == cleanEmail && it.active
            }
            if (!isBootstrap && allowedEntry == null) {
                return Result.failure(SecurityException("EMAIL_NOT_AUTHORIZED"))
            }
            val existingUser = _allUsers.value.firstOrNull {
                AdminRepositoryDelegate.normalizeEmail(it.email) == cleanEmail
            }
            if (preferCreateAccount == true && existingUser != null) {
                return Result.failure(IllegalArgumentException("ACCOUNT_ALREADY_EXISTS_USE_SIGN_IN"))
            }
            val resolvedRole = when {
                isBootstrap -> AppUserRole.ADM
                allowedEntry != null -> allowedEntry.presetRole
                else -> AppUserRole.ALUNO
            }
            val userToUse = existingUser ?: CalisthenicsData.createDefaultEmptyUser().copy(
                id = "usr_" + encodeEmailIndexKey(cleanEmail).take(12),
                name = cleanEmail.substringBefore("@").replace(".", " ")
                    .replaceFirstChar { it.uppercase() }.ifBlank { "Atleta CaliForm" },
                email = cleanEmail,
                role = resolvedRole.firestoreValue,
                isAdmin = resolvedRole == AppUserRole.ADM,
                miniFichaConcluida = false
            )
            if (existingUser == null) {
                _allUsers.value = _allUsers.value + userToUse
            }
            privateEmailCache = cleanEmail
            setLocalUserForTests(userToUse)
            return Result.success(Unit)
        }

        return try {
            val auth = getAuth()
            var isNewUser = false
            val authResult = if (preferCreateAccount == true) {
                isNewUser = true
                try {
                    auth.createUserWithEmailAndPassword(cleanEmail, rawPassword).await()
                } catch (_: FirebaseAuthUserCollisionException) {
                    return Result.failure(IllegalArgumentException("ACCOUNT_ALREADY_EXISTS_USE_SIGN_IN"))
                }
            } else {
                try {
                    auth.signInWithEmailAndPassword(cleanEmail, rawPassword).await()
                } catch (_: FirebaseAuthInvalidUserException) {
                    return Result.failure(IllegalArgumentException("ACCOUNT_NOT_FOUND_USE_CREATE"))
                } catch (_: FirebaseAuthInvalidCredentialsException) {
                    return Result.failure(IllegalArgumentException("INVALID_PASSWORD_OR_NEEDS_RESET"))
                }
            }

            val firebaseUser = authResult.user
                ?: return Result.failure(IllegalStateException("AUTH_USER_NULL"))
            if (authResult.additionalUserInfo?.isNewUser == true) {
                isNewUser = true
            }

            if (!isBootstrap) {
                val emailKey = encodeEmailIndexKey(cleanEmail)
                val allowDoc = runCatching {
                    getDb().collection("authorized_accounts").document(emailKey).get().await()
                }.getOrNull()
                val isAuthorized = allowDoc != null && allowDoc.exists() && allowDoc.getBoolean("active") == true
                if (!isAuthorized) {
                    if (isNewUser) {
                        runCatching { firebaseUser.delete().await() }
                    }
                    runCatching { auth.signOut() }
                    return Result.failure(SecurityException("EMAIL_NOT_AUTHORIZED"))
                }
            }

            ensureUserDocumentExists(firebaseUser)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val mapped = mapFirebaseAuthException(e)
            Log.w("CaliformAuth", "School email sign-in failed (${e::class.simpleName}): ${e.message}")
            Result.failure(mapped)
        }
    }

    private fun startFirestoreSync(firebaseUser: FirebaseUser) {
        stopFirestoreSync()
        val uid = firebaseUser.uid
        val db = getDb()
        val syncRootJob = SupervisorJob()
        firestoreSyncJob = syncRootJob
        val scope = CoroutineScope(Dispatchers.Main + syncRootJob)

        _isInitialDataLoaded.value = false
        var userReady = false
        var leaderboardReady = false
        fun markReadyIfComplete() {
            if (userReady && leaderboardReady) {
                _isInitialDataLoaded.value = true
            }
        }

        // Garante que o utilizador nunca fica bloqueado sem rede no parque
        scope.launch {
            kotlinx.coroutines.delay(2200L)
            _isInitialDataLoaded.value = true
        }

        scope.launch {
            ensureUserDocumentExists(firebaseUser)
            adminDelegate.ensureBootstrapAdminIfMatched(firebaseUser, _currentUser.value.name)
            userReady = true
            markReadyIfComplete()
            checkAndRunWeeklySeasonRollover(uid)
            if (LocationTimezoneSyncManager.hasLocationPermission(context) ||
                _currentUser.value.zonaHoraria.isBlank()
            ) {
                runCatching { syncLocationAndTimezoneNow() }
            }
        }

        adminDelegate.startPublicSystemListeners(scope, uid)

        // 0. Controlo da Temporada Semanal (/system/season)
        db.collection("system").document("season")
            .snapshots()
            .onEach { doc ->
                if (doc.exists()) {
                    val winners = (doc.get("lastWinners") as? List<*>)
                        ?.mapNotNull { it as? String }
                        ?: emptyList()
                    _seasonState.value = SeasonState(
                        currentWeekId = doc.getString("currentWeekId").orEmpty().ifBlank { getCompetitiveWeekKey() },
                        lastClosedWeekId = doc.getString("lastClosedWeekId").orEmpty(),
                        lastWinners = winners
                    )
                }
            }
            .catch { e ->
                if (e is CancellationException) throw e
                handleFirestoreError(e as? Exception ?: Exception(e), OperationType.GET, "system/season")
            }
            .launchIn(scope)

        // 1. Perfil público do aluno autenticado (/users/{uid})
        db.collection("users").document(uid)
            .snapshots(MetadataChanges.INCLUDE)
            .onEach { doc ->
                if (doc.exists()) {
                    val cloudLang = AppLanguage.fromCode(doc.getString("idioma"))
                    val pendingCode = pendingLanguageSyncCode
                    val mapped = mapUserSnapshot(doc, overrideEmail = privateEmailCache)
                    if (pendingCode != null) {
                        if (cloudLang?.code == pendingCode) {
                            pendingLanguageSyncCode = null
                        }
                        _currentUser.value = mapped.copy(idioma = currentLanguage.value.code)
                    } else {
                        if (cloudLang != null) {
                            applyLanguageLocally(cloudLang, uid, privateEmailCache)
                        }
                        _currentUser.value = mapped
                    }
                    _masteredExercises.value = mapped.masteredExerciseIds
                    _isDarkTheme.value = mapped.tema != "light"
                    CaliformPreferences.saveNotificationFlagsFast(
                        context,
                        notifMensagens = mapped.notifMensagens,
                        notifMotivacao = mapped.notifMotivacao,
                        notifAtualizacoes = mapped.notifAtualizacoes
                    )
                    CaliformPreferences.saveReminderTimeFast(
                        context,
                        mapped.notifHora,
                        mapped.notifMinuto
                    )
                    if (mapped.zonaHoraria.isNotBlank()) {
                        val tz = TimezoneGeoResolver.safeTimeZone(mapped.zonaHoraria)
                        CaliformPreferences.saveTimezoneSyncFast(
                            context,
                            LocationTimezoneResult(
                                timeZoneId = tz.id,
                                utcOffsetLabel = TimezoneGeoResolver.formatUtcOffset(tz),
                                locationLabel = mapped.localizacaoTexto,
                                source = CaliformPreferences.getNotificationDiagnosticsFast(context).locationSource
                            )
                        )
                    }
                    runCatching {
                        MotivationScheduler.scheduleOrCancel(context, mapped.notifMotivacao)
                    }
                    refreshNotificationDiagnostics()
                    scope.launch {
                        CaliformPreferences.saveSettings(
                            context = context,
                            uid = uid,
                            settings = settingsFromUser(mapped)
                        )
                    }
                    userReady = true
                    markReadyIfComplete()
                }
            }
            .catch { e ->
                if (e is CancellationException) throw e
                handleFirestoreError(e as? Exception ?: Exception(e), OperationType.GET, "users/$uid")
            }
            .launchIn(scope)

        // 2. Email privado do proprietário (/users/{uid}/private/account)
        db.collection("users").document(uid)
            .collection("private").document("account")
            .snapshots()
            .onEach { doc ->
                val email = doc.getString("email").orEmpty().ifBlank { firebaseUser.email.orEmpty() }
                privateEmailCache = email
                if (_currentUser.value.id == uid) {
                    _currentUser.value = _currentUser.value.copy(email = email)
                }
                adminDelegate.recomputeAdminStatus(syncScope = scope, uidOverride = uid)
            }
            .catch { e ->
                if (e is CancellationException) throw e
                handleFirestoreError(e as? Exception ?: Exception(e), OperationType.GET, "users/$uid/private/account")
            }
            .launchIn(scope)

        // 3. Histórico de treinos do aluno (/users/{uid}/history)
        db.collection("users").document(uid)
            .collection("history")
            .orderBy("timestampMillis", Query.Direction.DESCENDING)
            .snapshots(MetadataChanges.INCLUDE)
            .onEach { snap ->
                val records = snap.documents.mapNotNull { doc -> mapHistorySnapshot(doc) }
                _history.value = records
                syncStreakWithHistory(records, uid, scope)
            }
            .catch { e ->
                if (e is CancellationException) throw e
                handleFirestoreError(e as? Exception ?: Exception(e), OperationType.LIST, "users/$uid/history")
            }
            .launchIn(scope)

        // 4. Ranking semanal em tempo real (/users)
        db.collection("users")
            .snapshots()
            .onEach { snap ->
                val globalUsers = snap.documents
                    .map { doc ->
                        val isMe = doc.id == uid
                        mapUserSnapshot(doc, overrideEmail = if (isMe) privateEmailCache else "")
                    }
                    .filter { u -> !isMockAccount(u.id, u.email, u.name) }

                _allUsers.value = globalUsers
                val board = buildLeaderboard(
                    users = globalUsers,
                    currentUid = uid,
                    anonymousAthleteLabel = currentStrings.value.anonymousAthleteLabel
                )
                _leaderboard.value = board

                // Registar posições exclusivas do pódio (Top 1 / Top 2 / Top 3) quando tem pontos ativos
                val myRank = board.find { it.isCurrentUser }?.rank
                val me = _currentUser.value
                if (myRank != null && myRank in 1..3 && (me.rankingPoints > 0 || me.weeklyPoints > 0)) {
                    val updatedBest = if (me.melhorPosicaoRanking == 0 || myRank < me.melhorPosicaoRanking) {
                        myRank
                    } else {
                        me.melhorPosicaoRanking
                    }
                    val updatedPositions = (me.posicoesRankingAlcancadas + myRank).distinct().sorted()
                    if (updatedBest != me.melhorPosicaoRanking || updatedPositions != me.posicoesRankingAlcancadas) {
                        _currentUser.value = me.copy(
                            melhorPosicaoRanking = updatedBest,
                            posicoesRankingAlcancadas = updatedPositions
                        )
                        scope.launch {
                            runCatching {
                                db.collection("users").document(uid).update(
                                    mapOf(
                                        "melhorPosicaoRanking" to updatedBest.toLong(),
                                        "posicoesRankingAlcancadas" to updatedPositions.map { it.toLong() },
                                        "updatedAt" to FieldValue.serverTimestamp()
                                    )
                                ).await()
                            }
                        }
                    }
                }

                leaderboardReady = true
                markReadyIfComplete()
            }
            .catch { e ->
                if (e is CancellationException) throw e
                handleFirestoreError(e as? Exception ?: Exception(e), OperationType.LIST, "users")
            }
            .launchIn(scope)

        // 5. Contactos, pedidos de amizade e mensagens por ler (/users/{uid}/friends)
        var isFirstFriendsSnapshot = true
        var previousFriendsByUid = emptyMap<String, FriendContact>()
        db.collection("users").document(uid)
            .collection("friends")
            .snapshots()
            .onEach { snap ->
                val mapped = snap.documents.map { doc ->
                    FriendContact(
                        friendUid = doc.getString("friendUid").orEmpty().ifBlank { doc.id },
                        friendName = doc.getString("friendName").orEmpty().ifBlank { "Atleta CaliForm" },
                        friendFotoBase64 = doc.getString("friendFotoBase64").orEmpty(),
                        status = FriendshipStatus.fromRaw(doc.getString("status")),
                        lastMessage = doc.getString("lastMessage").orEmpty(),
                        lastMessageTimestampMillis = doc.getLong("lastMessageTimestampMillis") ?: 0L,
                        unreadCount = (doc.getLong("unreadCount") ?: 0L).toInt().coerceAtLeast(0)
                    )
                }.sortedWith(
                    compareBy<FriendContact> {
                        when (it.status) {
                            FriendshipStatus.PENDING_RECEIVED -> 0
                            FriendshipStatus.ACCEPTED -> 1
                            FriendshipStatus.PENDING_SENT -> 2
                        }
                    }.thenByDescending { it.lastMessageTimestampMillis }
                        .thenBy { it.friendName.lowercase(Locale.ROOT) }
                )

                if (!isFirstFriendsSnapshot && _currentUser.value.notifMensagens) {
                    mapped.forEach { contact ->
                        val prev = previousFriendsByUid[contact.friendUid]
                        if (contact.status == FriendshipStatus.PENDING_RECEIVED &&
                            prev?.status != FriendshipStatus.PENDING_RECEIVED
                        ) {
                            CaliFormNotificationManager.showFriendRequestNotification(
                                context = context,
                                requesterName = contact.friendName,
                                requesterUid = contact.friendUid
                            )
                        } else if (contact.status == FriendshipStatus.ACCEPTED &&
                            contact.unreadCount > (prev?.unreadCount ?: 0) &&
                            contact.friendUid != activeChatFriendUid
                        ) {
                            CaliFormNotificationManager.showMessageNotification(
                                context = context,
                                senderUid = contact.friendUid,
                                senderName = contact.friendName,
                                previewText = contact.lastMessage
                            )
                        }
                    }
                }
                isFirstFriendsSnapshot = false
                previousFriendsByUid = mapped.associateBy { it.friendUid }

                _friends.value = mapped
                recomputeUnreadSocialCount(mapped)

                // Reconciliar totalAmigos no perfil próprio
                val acceptedCount = mapped.count { it.status == FriendshipStatus.ACCEPTED }
                val current = _currentUser.value
                if (current.id == uid && acceptedCount != current.totalAmigos) {
                    _currentUser.value = current.copy(totalAmigos = acceptedCount)
                    scope.launch {
                        runCatching {
                            db.collection("users").document(uid).update(
                                mapOf(
                                    "totalAmigos" to acceptedCount.toLong(),
                                    "updatedAt" to FieldValue.serverTimestamp()
                                )
                            ).await()
                        }
                    }
                }

                // Se o chat com este amigo estiver aberto e houver não lidas, limpar
                val openUid = activeChatFriendUid
                if (openUid != null && mapped.any { it.friendUid == openUid && it.unreadCount > 0 }) {
                    scope.launch {
                        runCatching {
                            db.collection("users").document(uid)
                                .collection("friends").document(openUid)
                                .update(
                                    mapOf(
                                        "unreadCount" to 0L,
                                        "updatedAt" to FieldValue.serverTimestamp()
                                    )
                                ).await()
                        }
                    }
                }
            }
            .catch { e ->
                if (e is CancellationException) throw e
                handleFirestoreError(e as? Exception ?: Exception(e), OperationType.LIST, "users/$uid/friends")
            }
            .launchIn(scope)
    }

    private fun stopFirestoreSync() {
        adminDelegate.resetState()
        firestoreSyncJob?.cancel()
        firestoreSyncJob = null
    }

    private suspend fun ensureUserDocumentExists(firebaseUser: FirebaseUser) {
        val uid = firebaseUser.uid
        val db = getDb()
        val userRef = db.collection("users").document(uid)
        val privateRef = userRef.collection("private").document("account")

        val resolvedName = firebaseUser.displayName?.trim().orEmpty()
            .ifBlank {
                firebaseUser.email?.substringBefore("@")
                    ?.replace(".", " ")
                    ?.replaceFirstChar { it.uppercase() }
                    .orEmpty()
            }
            .ifBlank { "Atleta CaliForm" }
            .take(60)
        val initial = resolvedName.firstOrNull()?.uppercase() ?: "A"
        val resolvedEmail = firebaseUser.email.orEmpty().take(254)

        val resolvedPhotoUrl = ProfileImageUtils.resolveHighResPhotoUrl(firebaseUser.photoUrl?.toString()).take(1024)

        val resolvedInitialLang = languageManager.loadCachedLanguageForAccount(uid, resolvedEmail)
            ?: currentLanguage.value

        val localSettings = CaliformPreferences.readSettings(context, uid)

        try {
            val snapshot = userRef.get().await()
            val fallbackGeo = TimezoneGeoResolver.resolveDeviceFallback()
            val resolvedZone = localSettings.zonaHoraria.ifBlank { fallbackGeo.timeZoneId }.take(64)
            val resolvedLoc = localSettings.localizacaoTexto.ifBlank { fallbackGeo.locationLabel }.take(120)
            val (resolvedHour, resolvedMinute) = NotificationSchedulePlanner.sanitizeTargetTime(
                localSettings.notifHora,
                localSettings.notifMinuto
            )
            if (!snapshot.exists()) {
                val userPayload = mapOf(
                    "uid" to uid,
                    "nome" to resolvedName,
                    "studentLevel" to "Nível 1 • Aluno Iniciante",
                    "avatarInitial" to initial,
                    "targetGoal" to "Dominar as bases do parque de calistenia",
                    "fotoBase64" to "",
                    "fotoUrl" to resolvedPhotoUrl,
                    "pontuacao" to 0L,
                    "pontuacaoSemanal" to 0L,
                    "classeAtual" to AthleteClass.BRONZE.name,
                    "pontosClasse" to 0L,
                    "medalhasOuro" to 0L,
                    "medalhasPrata" to 0L,
                    "medalhasBronze" to 0L,
                    "currentStreakDays" to 0L,
                    "totalWorkoutsCompleted" to 0L,
                    "totalMinutesTrained" to 0L,
                    "missoesIaConcluidas" to 0L,
                    "treinosIniciante" to 0L,
                    "treinosIntermedio" to 0L,
                    "treinosAvancado" to 0L,
                    "missoesSeguidasSemRecusar" to 0L,
                    "treinosRecuperacaoConcluidos" to 0L,
                    "maiorSessaoMinutos" to 0L,
                    "totalAmigos" to 0L,
                    "mensagensEnviadas" to 0L,
                    "melhorPosicaoRanking" to 0L,
                    "posicoesRankingAlcancadas" to emptyList<Long>(),
                    "idioma" to resolvedInitialLang.code,
                    "tema" to localSettings.tema,
                    "descansoPadraoSegundos" to localSettings.descansoPadraoSegundos.toLong(),
                    "somCronometro" to localSettings.somCronometro,
                    "vibracaoCronometro" to localSettings.vibracaoCronometro,
                    "manterEcraLigado" to localSettings.manterEcraLigado,
                    "aparelhosHabituais" to localSettings.aparelhosHabituais,
                    "nivelBase" to localSettings.nivelBase,
                    "limitacaoFisica" to localSettings.limitacaoFisica,
                    "rankingAnonimo" to localSettings.rankingAnonimo,
                    "notifMensagens" to localSettings.notifMensagens,
                    "notifMotivacao" to localSettings.notifMotivacao,
                    "notifAtualizacoes" to localSettings.notifAtualizacoes,
                    "zonaHoraria" to resolvedZone,
                    "localizacaoTexto" to resolvedLoc,
                    "notifHora" to resolvedHour.toLong(),
                    "notifMinuto" to resolvedMinute.toLong(),
                    "masteredExerciseIds" to emptyList<String>(),
                    "primeiroNome" to "",
                    "ultimoNome" to "",
                    "genero" to "",
                    "dataNascimento" to "",
                    "idade" to 0L,
                    "planoSemanal" to "",
                    "miniFichaConcluida" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                userRef.set(userPayload).await()
                applyLanguageLocally(resolvedInitialLang, uid, resolvedEmail)
                _isDarkTheme.value = localSettings.tema != "light"
            } else {
                // Garante migração segura para contas existentes (inclui campos Fase 17, 18 e fuso horário)
                val cloudLang = AppLanguage.fromCode(snapshot.getString("idioma"))
                val finalLang = cloudLang ?: resolvedInitialLang
                val existingFotoUrl = snapshot.getString("fotoUrl").orEmpty()
                val upgradedExistingUrl = ProfileImageUtils.resolveHighResPhotoUrl(existingFotoUrl).take(1024)
                val needsFotoUrlMigration = !snapshot.contains("fotoUrl") ||
                    (existingFotoUrl.isNotBlank() && upgradedExistingUrl != existingFotoUrl)
                val existingNotifHour = snapshot.getLong("notifHora")?.toInt()
                val needsNotifHourSanitize = existingNotifHour != null &&
                    existingNotifHour !in NotificationSchedulePlanner.MIN_DAYTIME_HOUR..NotificationSchedulePlanner.MAX_DAYTIME_HOUR
                val needsMigration = !snapshot.contains("classeAtual") ||
                    !snapshot.contains("pontuacaoSemanal") ||
                    !snapshot.contains("pontosClasse") ||
                    !snapshot.contains("medalhasOuro") ||
                    !snapshot.contains("medalhasPrata") ||
                    !snapshot.contains("medalhasBronze") ||
                    !snapshot.contains("missoesIaConcluidas") ||
                    !snapshot.contains("fotoBase64") ||
                    needsFotoUrlMigration ||
                    !snapshot.contains("treinosIniciante") ||
                    !snapshot.contains("treinosIntermedio") ||
                    !snapshot.contains("treinosAvancado") ||
                    !snapshot.contains("missoesSeguidasSemRecusar") ||
                    !snapshot.contains("treinosRecuperacaoConcluidos") ||
                    !snapshot.contains("maiorSessaoMinutos") ||
                    !snapshot.contains("totalAmigos") ||
                    !snapshot.contains("mensagensEnviadas") ||
                    !snapshot.contains("melhorPosicaoRanking") ||
                    !snapshot.contains("posicoesRankingAlcancadas") ||
                    !snapshot.contains("tema") ||
                    !snapshot.contains("descansoPadraoSegundos") ||
                    !snapshot.contains("somCronometro") ||
                    !snapshot.contains("vibracaoCronometro") ||
                    !snapshot.contains("manterEcraLigado") ||
                    !snapshot.contains("aparelhosHabituais") ||
                    !snapshot.contains("nivelBase") ||
                    !snapshot.contains("limitacaoFisica") ||
                    !snapshot.contains("rankingAnonimo") ||
                    !snapshot.contains("notifMensagens") ||
                    !snapshot.contains("notifMotivacao") ||
                    !snapshot.contains("notifAtualizacoes") ||
                    !snapshot.contains("zonaHoraria") ||
                    !snapshot.contains("localizacaoTexto") ||
                    !snapshot.contains("notifHora") ||
                    !snapshot.contains("notifMinuto") ||
                    !snapshot.contains("miniFichaConcluida") ||
                    needsNotifHourSanitize ||
                    cloudLang == null
                if (needsMigration) {
                    val migrationMap = mutableMapOf<String, Any>(
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    if (!snapshot.contains("pontuacaoSemanal")) migrationMap["pontuacaoSemanal"] = 0L
                    if (!snapshot.contains("classeAtual")) migrationMap["classeAtual"] = AthleteClass.BRONZE.name
                    if (!snapshot.contains("pontosClasse")) migrationMap["pontosClasse"] = 0L
                    if (!snapshot.contains("medalhasOuro")) migrationMap["medalhasOuro"] = 0L
                    if (!snapshot.contains("medalhasPrata")) migrationMap["medalhasPrata"] = 0L
                    if (!snapshot.contains("medalhasBronze")) migrationMap["medalhasBronze"] = 0L
                    if (!snapshot.contains("missoesIaConcluidas")) migrationMap["missoesIaConcluidas"] = 0L
                    if (!snapshot.contains("fotoBase64")) migrationMap["fotoBase64"] = ""
                    if (!snapshot.contains("fotoUrl")) {
                        migrationMap["fotoUrl"] = resolvedPhotoUrl
                    } else if (existingFotoUrl.isNotBlank() && upgradedExistingUrl != existingFotoUrl) {
                        migrationMap["fotoUrl"] = upgradedExistingUrl
                    }
                    if (!snapshot.contains("treinosIniciante")) migrationMap["treinosIniciante"] = 0L
                    if (!snapshot.contains("treinosIntermedio")) migrationMap["treinosIntermedio"] = 0L
                    if (!snapshot.contains("treinosAvancado")) migrationMap["treinosAvancado"] = 0L
                    if (!snapshot.contains("missoesSeguidasSemRecusar")) migrationMap["missoesSeguidasSemRecusar"] = 0L
                    if (!snapshot.contains("treinosRecuperacaoConcluidos")) migrationMap["treinosRecuperacaoConcluidos"] = 0L
                    if (!snapshot.contains("maiorSessaoMinutos")) migrationMap["maiorSessaoMinutos"] = 0L
                    if (!snapshot.contains("totalAmigos")) migrationMap["totalAmigos"] = 0L
                    if (!snapshot.contains("mensagensEnviadas")) migrationMap["mensagensEnviadas"] = 0L
                    if (!snapshot.contains("melhorPosicaoRanking")) migrationMap["melhorPosicaoRanking"] = 0L
                    if (!snapshot.contains("posicoesRankingAlcancadas")) {
                        val legacyBest = (snapshot.getLong("melhorPosicaoRanking") ?: 0L).toInt()
                        migrationMap["posicoesRankingAlcancadas"] = if (legacyBest in 1..3) listOf(legacyBest.toLong()) else emptyList<Long>()
                    }
                    if (cloudLang == null) migrationMap["idioma"] = finalLang.code
                    if (!snapshot.contains("tema")) migrationMap["tema"] = localSettings.tema
                    if (!snapshot.contains("descansoPadraoSegundos")) migrationMap["descansoPadraoSegundos"] = localSettings.descansoPadraoSegundos.toLong()
                    if (!snapshot.contains("somCronometro")) migrationMap["somCronometro"] = localSettings.somCronometro
                    if (!snapshot.contains("vibracaoCronometro")) migrationMap["vibracaoCronometro"] = localSettings.vibracaoCronometro
                    if (!snapshot.contains("manterEcraLigado")) migrationMap["manterEcraLigado"] = localSettings.manterEcraLigado
                    if (!snapshot.contains("aparelhosHabituais")) migrationMap["aparelhosHabituais"] = localSettings.aparelhosHabituais
                    if (!snapshot.contains("nivelBase")) migrationMap["nivelBase"] = localSettings.nivelBase
                    if (!snapshot.contains("limitacaoFisica")) migrationMap["limitacaoFisica"] = localSettings.limitacaoFisica
                    if (!snapshot.contains("rankingAnonimo")) migrationMap["rankingAnonimo"] = localSettings.rankingAnonimo
                    if (!snapshot.contains("notifMensagens")) migrationMap["notifMensagens"] = localSettings.notifMensagens
                    if (!snapshot.contains("notifMotivacao")) migrationMap["notifMotivacao"] = localSettings.notifMotivacao
                    if (!snapshot.contains("notifAtualizacoes")) migrationMap["notifAtualizacoes"] = localSettings.notifAtualizacoes
                    if (!snapshot.contains("zonaHoraria")) migrationMap["zonaHoraria"] = resolvedZone
                    if (!snapshot.contains("localizacaoTexto")) migrationMap["localizacaoTexto"] = resolvedLoc
                    if (!snapshot.contains("notifHora") || needsNotifHourSanitize) migrationMap["notifHora"] = resolvedHour.toLong()
                    if (!snapshot.contains("notifMinuto")) migrationMap["notifMinuto"] = resolvedMinute.toLong()
                    if (!snapshot.contains("primeiroNome")) migrationMap["primeiroNome"] = ""
                    if (!snapshot.contains("ultimoNome")) migrationMap["ultimoNome"] = ""
                    if (!snapshot.contains("genero")) migrationMap["genero"] = ""
                    if (!snapshot.contains("dataNascimento")) migrationMap["dataNascimento"] = ""
                    if (!snapshot.contains("idade")) migrationMap["idade"] = 0L
                    if (!snapshot.contains("planoSemanal")) migrationMap["planoSemanal"] = ""
                    if (!snapshot.contains("miniFichaConcluida")) migrationMap["miniFichaConcluida"] = false
                    userRef.update(migrationMap).await()
                }
                applyLanguageLocally(finalLang, uid, resolvedEmail)
                val mapped = mapUserSnapshot(snapshot, overrideEmail = resolvedEmail)
                _currentUser.value = mapped.copy(idioma = finalLang.code)
                _masteredExercises.value = mapped.masteredExerciseIds
                _isDarkTheme.value = mapped.tema != "light"
                CaliformPreferences.saveSettings(context, uid, settingsFromUser(mapped))
            }

            val privateSnap = privateRef.get().await()
            if (!privateSnap.exists()) {
                val privatePayload = mapOf(
                    "uid" to uid,
                    "email" to resolvedEmail,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                privateRef.set(privatePayload).await()
            } else {
                val existingEmail = privateSnap.getString("email").orEmpty()
                if (resolvedEmail.isNotBlank() && existingEmail != resolvedEmail) {
                    privateRef.update(
                        mapOf(
                            "email" to resolvedEmail,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }

            if (resolvedEmail.isNotBlank()) {
                val emailKey = encodeEmailIndexKey(resolvedEmail)
                val currentNome = _currentUser.value.name.ifBlank { resolvedName }.take(60)
                runCatching {
                    db.collection("email_index").document(emailKey)
                        .set(
                            mapOf(
                                "uid" to uid,
                                "nome" to currentNome,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                        .await()
                }
            }
            initAiChatMemory()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/$uid")
            _syncError.value = "Erro ao sincronizar conta na nuvem."
        }
    }

    /**
     * Fecho semanal automático (Domingo às 14:00, hora de Lisboa) protegido por runTransaction:
     * 1. Lê o Top 5 semanal atual ordenado por pontuacaoSemanal DESC.
     * 2. Atribui medalhas ao Top 3 (Ouro, Prata, Bronze).
     * 3. Atribui Pontos de Classe (PC): 1.º +20, 2.º/3.º +10, 4.º/5.º +5 e promove classes automaticamente.
     * 4. Zera pontuacaoSemanal de todos os utilizadores para a nova semana mantendo histórico, medalhas e classe.
     */
    suspend fun checkAndRunWeeklySeasonRollover(
        currentUid: String,
        nowMillis: Long = System.currentTimeMillis()
    ) {
        if (!useCloudSync || currentUid.isBlank()) return
        val targetWeekId = getCompetitiveWeekKey(nowMillis, LISBON_TIMEZONE)
        val db = getDb()
        val seasonRef = db.collection("system").document("season")

        try {
            val quickSnap = seasonRef.get().await()
            if (quickSnap.exists() && quickSnap.getString("currentWeekId") == targetWeekId) {
                return
            }

            val candidateDocs = db.collection("users").get().await().documents
                .take(450)

            db.runTransaction { tx ->
                // 1. Todas as leituras antes de qualquer escrita
                val freshSeason = tx.get(seasonRef)
                if (!freshSeason.exists()) {
                    tx.set(
                        seasonRef,
                        mapOf(
                            "currentWeekId" to targetWeekId,
                            "lastClosedWeekId" to "",
                            "lastClosedByUid" to currentUid,
                            "lastWinners" to emptyList<String>(),
                            "lastClosedAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    return@runTransaction
                }

                val existingWeekId = freshSeason.getString("currentWeekId").orEmpty()
                if (existingWeekId == targetWeekId) {
                    return@runTransaction
                }

                val freshUserSnaps = candidateDocs.mapNotNull { doc ->
                    val snap = tx.get(doc.reference)
                    if (snap.exists()) snap else null
                }

                val freshProfiles = freshUserSnaps
                    .map { snap -> mapUserSnapshot(snap) }
                    .filter { u -> !isMockAccount(u.id, u.email, u.name) }

                val (updatedProfiles, winnersSummary) = computeWeeklyRolloverUpdates(freshProfiles)
                val updatedByUid = updatedProfiles.associateBy { it.id }

                freshUserSnaps.forEach { snap ->
                    val updated = updatedByUid[snap.id]
                    if (updated != null) {
                        val needsResetOrReward =
                            (snap.getLong("pontuacaoSemanal") ?: 0L) != 0L ||
                                !snap.contains("pontuacaoSemanal") ||
                                !snap.contains("classeAtual") ||
                                updated.goldMedals != (snap.getLong("medalhasOuro") ?: 0L).toInt() ||
                                updated.silverMedals != (snap.getLong("medalhasPrata") ?: 0L).toInt() ||
                                updated.bronzeMedals != (snap.getLong("medalhasBronze") ?: 0L).toInt() ||
                                updated.classPoints != (snap.getLong("pontosClasse") ?: 0L).toInt() ||
                                updated.athleteClass.name != snap.getString("classeAtual")

                        if (needsResetOrReward) {
                            tx.update(
                                snap.reference,
                                mapOf(
                                    "pontuacaoSemanal" to 0L,
                                    "classeAtual" to updated.athleteClass.name,
                                    "pontosClasse" to updated.classPoints.toLong(),
                                    "medalhasOuro" to updated.goldMedals.toLong(),
                                    "medalhasPrata" to updated.silverMedals.toLong(),
                                    "medalhasBronze" to updated.bronzeMedals.toLong(),
                                    "updatedAt" to FieldValue.serverTimestamp()
                                )
                            )
                        }
                    }
                }

                tx.update(
                    seasonRef,
                    mapOf(
                        "currentWeekId" to targetWeekId,
                        "lastClosedWeekId" to existingWeekId,
                        "lastClosedByUid" to currentUid,
                        "lastWinners" to winnersSummary.take(5),
                        "lastClosedAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "system/season")
        }
    }

    private fun mapUserSnapshot(doc: DocumentSnapshot, overrideEmail: String = ""): UserProfile {
        val rawMastered = (doc.get("masteredExerciseIds") as? List<*>)
            ?.mapNotNull { it as? String }
            ?.toSet()
            ?: emptySet()
        val rawHabitual = (doc.get("aparelhosHabituais") as? List<*>)
            ?.mapNotNull { it as? String }
            ?.filter { it in CaliformPreferences.DEFAULT_EQUIPMENT_LABELS }
            ?.takeIf { it.isNotEmpty() }
            ?: CaliformPreferences.DEFAULT_EQUIPMENT_LABELS
        val nome = doc.getString("nome").orEmpty().ifBlank { "Atleta CaliForm" }
        val avatar = doc.getString("avatarInitial").orEmpty()
            .ifBlank { nome.firstOrNull()?.uppercase() ?: "A" }
        val rawTema = if (doc.getString("tema") == "light") "light" else "dark"
        val rawRest = (doc.getLong("descansoPadraoSegundos")?.toInt() ?: 60)
            .let { if (it in CaliformPreferences.REST_DURATION_OPTIONS) it else 60 }
        val rawLevelBase = doc.getString("nivelBase").orEmpty()
            .let { if (it in CaliformPreferences.BASE_LEVEL_OPTIONS) it else "Iniciante" }
        val rawReachedRanks = (doc.get("posicoesRankingAlcancadas") as? List<*>)
            ?.mapNotNull { (it as? Number)?.toInt() }
            ?.filter { it in 1..3 }
            ?.distinct()
            ?.sorted()
            ?: emptyList()
        val rawZone = doc.getString("zonaHoraria").orEmpty().take(64)
        val rawLoc = doc.getString("localizacaoTexto").orEmpty().take(120)
        val (rawNotifHour, rawNotifMinute) = NotificationSchedulePlanner.sanitizeTargetTime(
            (doc.getLong("notifHora") ?: NotificationSchedulePlanner.DEFAULT_MOTIVATION_HOUR.toLong()).toInt(),
            (doc.getLong("notifMinuto") ?: NotificationSchedulePlanner.DEFAULT_MOTIVATION_MINUTE.toLong()).toInt()
        )
        val rawManualAchievements = (doc.get("conquistasManuais") as? List<*>)
            ?.mapNotNull { it as? String }
            ?.distinct()
            ?: emptyList()
        val rawRole = doc.getString("role").orEmpty().ifBlank { "user" }
        val rawIsAdmin = doc.getBoolean("isAdmin") ?: rawRole.equals("admin", ignoreCase = true)
        return UserProfile(
            id = doc.id,
            name = nome,
            email = overrideEmail,
            studentLevel = doc.getString("studentLevel").orEmpty().ifBlank { "Nível 1 • Aluno Iniciante" },
            avatarInitial = avatar,
            targetGoal = doc.getString("targetGoal").orEmpty().ifBlank { "Dominar as bases do parque de calistenia" },
            fotoBase64 = doc.getString("fotoBase64").orEmpty(),
            fotoUrl = ProfileImageUtils.resolveHighResPhotoUrl(doc.getString("fotoUrl")).take(1024),
            currentStreakDays = (doc.getLong("currentStreakDays") ?: 0L).toInt(),
            totalWorkoutsCompleted = (doc.getLong("totalWorkoutsCompleted") ?: 0L).toInt(),
            totalMinutesTrained = (doc.getLong("totalMinutesTrained") ?: 0L).toInt(),
            rankingPoints = (doc.getLong("pontuacao") ?: 0L).toInt(),
            weeklyPoints = (doc.getLong("pontuacaoSemanal") ?: 0L).toInt(),
            athleteClass = AthleteClass.fromRaw(doc.getString("classeAtual")),
            classPoints = (doc.getLong("pontosClasse") ?: 0L).toInt(),
            goldMedals = (doc.getLong("medalhasOuro") ?: 0L).toInt(),
            silverMedals = (doc.getLong("medalhasPrata") ?: 0L).toInt(),
            bronzeMedals = (doc.getLong("medalhasBronze") ?: 0L).toInt(),
            missoesIaConcluidas = (doc.getLong("missoesIaConcluidas") ?: 0L).toInt(),
            treinosIniciante = (doc.getLong("treinosIniciante") ?: 0L).toInt(),
            treinosIntermedio = (doc.getLong("treinosIntermedio") ?: 0L).toInt(),
            treinosAvancado = (doc.getLong("treinosAvancado") ?: 0L).toInt(),
            missoesSeguidasSemRecusar = (doc.getLong("missoesSeguidasSemRecusar") ?: 0L).toInt(),
            treinosRecuperacaoConcluidos = (doc.getLong("treinosRecuperacaoConcluidos") ?: 0L).toInt(),
            maiorSessaoMinutos = (doc.getLong("maiorSessaoMinutos") ?: 0L).toInt(),
            totalAmigos = (doc.getLong("totalAmigos") ?: 0L).toInt(),
            mensagensEnviadas = (doc.getLong("mensagensEnviadas") ?: 0L).toInt(),
            melhorPosicaoRanking = (doc.getLong("melhorPosicaoRanking") ?: 0L).toInt(),
            posicoesRankingAlcancadas = rawReachedRanks,
            idioma = AppLanguage.fromCode(doc.getString("idioma"))?.code ?: currentLanguage.value.code,
            tema = rawTema,
            descansoPadraoSegundos = rawRest,
            somCronometro = doc.getBoolean("somCronometro") ?: true,
            vibracaoCronometro = doc.getBoolean("vibracaoCronometro") ?: true,
            manterEcraLigado = doc.getBoolean("manterEcraLigado") ?: true,
            aparelhosHabituais = rawHabitual,
            nivelBase = rawLevelBase,
            limitacaoFisica = doc.getString("limitacaoFisica").orEmpty().take(200),
            rankingAnonimo = doc.getBoolean("rankingAnonimo") ?: false,
            notifMensagens = doc.getBoolean("notifMensagens") ?: true,
            notifMotivacao = doc.getBoolean("notifMotivacao") ?: true,
            notifAtualizacoes = doc.getBoolean("notifAtualizacoes") ?: true,
            zonaHoraria = rawZone,
            localizacaoTexto = rawLoc,
            notifHora = rawNotifHour,
            notifMinuto = rawNotifMinute,
            masteredExerciseIds = rawMastered,
            role = rawRole,
            isAdmin = rawIsAdmin,
            banido = doc.getBoolean("banido") ?: false,
            banMotivo = doc.getString("banMotivo").orEmpty(),
            banAtMillis = doc.getLong("banAtMillis") ?: 0L,
            conquistasManuais = rawManualAchievements,
            primeiroNome = doc.getString("primeiroNome").orEmpty().take(40),
            ultimoNome = doc.getString("ultimoNome").orEmpty().take(40),
            genero = doc.getString("genero").orEmpty().take(20),
            dataNascimento = doc.getString("dataNascimento").orEmpty().take(16),
            idade = (doc.getLong("idade") ?: 0L).toInt().coerceIn(0, 120),
            planoSemanal = doc.getString("planoSemanal").orEmpty().take(10),
            miniFichaConcluida = doc.getBoolean("miniFichaConcluida") ?: false
        )
    }

    private fun settingsFromUser(user: UserProfile): LocalSettingsState = LocalSettingsState(
        tema = if (user.tema == "light") "light" else "dark",
        descansoPadraoSegundos = user.descansoPadraoSegundos,
        somCronometro = user.somCronometro,
        vibracaoCronometro = user.vibracaoCronometro,
        manterEcraLigado = user.manterEcraLigado,
        aparelhosHabituais = user.aparelhosHabituais,
        nivelBase = user.nivelBase,
        limitacaoFisica = user.limitacaoFisica,
        rankingAnonimo = user.rankingAnonimo,
        notifMensagens = user.notifMensagens,
        notifMotivacao = user.notifMotivacao,
        notifAtualizacoes = user.notifAtualizacoes,
        zonaHoraria = user.zonaHoraria,
        localizacaoTexto = user.localizacaoTexto,
        notifHora = user.notifHora,
        notifMinuto = user.notifMinuto
    )

    private fun mapHistorySnapshot(doc: DocumentSnapshot): HistoryRecord? {
        val workoutTitle = doc.getString("workoutTitle") ?: return null
        val diffName = doc.getString("difficulty") ?: DifficultyLevel.BEGINNER.name
        val difficulty = runCatching { DifficultyLevel.valueOf(diffName) }.getOrDefault(DifficultyLevel.BEGINNER)
        val completedExercises = (doc.get("completedExerciseNames") as? List<*>)
            ?.mapNotNull { it as? String }
            ?: emptyList()
        return HistoryRecord(
            id = doc.id,
            workoutTitle = workoutTitle,
            dateFormatted = doc.getString("dateFormatted").orEmpty(),
            durationMinutes = (doc.getLong("durationMinutes") ?: 0L).toInt(),
            completedExerciseNames = completedExercises,
            difficulty = difficulty,
            ratingStars = (doc.getLong("ratingStars") ?: 5L).toInt(),
            notes = doc.getString("notes").orEmpty(),
            pointsEarned = (doc.getLong("pointsEarned") ?: 0L).toInt(),
            timestampMillis = doc.getLong("timestampMillis") ?: System.currentTimeMillis()
        )
    }

    // ================= SESSÃO & PERFIL =================

    suspend fun signOut() {
        withContext(NonCancellable) {
            lastObservedAuthUid = ""
            resetSessionTelemetryState()
            stopFirestoreSync()
            stopDirectChatListener()
            if (useCloudSync) {
                runCatching {
                    getAuth().signOut()
                }
            }
            privateEmailCache = ""
            _currentUser.value = CalisthenicsData.createDefaultEmptyUser()
            _history.value = emptyList()
            _allUsers.value = emptyList()
            _leaderboard.value = emptyList()
            _friends.value = emptyList()
            _unreadSocialCount.value = 0
            _masteredExercises.value = emptySet()
            _isLoggedIn.value = false
            _authSessionState.value = AuthSessionState.Unauthenticated
            resetCoachAiSession()
        }
    }

    fun logout() {
        repositoryScope.launch {
            signOut()
        }
    }

    fun updateProfile(name: String, studentLevel: String, targetGoal: String) {
        val current = _currentUser.value
        val cleanName = name.trim().ifBlank { current.name }.take(60)
        val cleanLevel = studentLevel.trim().ifBlank { current.studentLevel }.take(60)
        val cleanGoal = targetGoal.trim().ifBlank { current.targetGoal }.take(160)
        val initial = cleanName.firstOrNull()?.uppercase() ?: "A"

        val updated = current.copy(
            name = cleanName,
            studentLevel = cleanLevel,
            avatarInitial = initial,
            targetGoal = cleanGoal
        )
        _currentUser.value = updated

        if (!useCloudSync) return
        val uid = getAuth().currentUser?.uid ?: return
        repositoryScope.launch {
            try {
                getDb().collection("users").document(uid)
                    .update(
                        mapOf(
                            "nome" to cleanName,
                            "avatarInitial" to initial,
                            "studentLevel" to cleanLevel,
                            "targetGoal" to cleanGoal,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    .await()
                val email = privateEmailCache.ifBlank { current.email }
                if (email.isNotBlank()) {
                    runCatching {
                        getDb().collection("email_index").document(encodeEmailIndexKey(email))
                            .set(
                                mapOf(
                                    "uid" to uid,
                                    "nome" to cleanName,
                                    "updatedAt" to FieldValue.serverTimestamp()
                                )
                            )
                            .await()
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.UPDATE, "users/$uid")
            }
        }
    }

    suspend fun submitOnboardingMiniFicha(
        primeiroNome: String,
        ultimoNome: String,
        genero: String,
        dataNascimento: String,
        idade: Int,
        nivelBase: String,
        planoSemanal: String
    ): Result<Unit> {
        val cleanFirst = primeiroNome.trim().take(40)
        val cleanLast = ultimoNome.trim().take(40)
        if (cleanFirst.isBlank() || cleanLast.isBlank()) {
            return Result.failure(IllegalArgumentException("EMPTY_NAME"))
        }
        val cleanGender = when (genero.trim()) {
            "Masculino", "Feminino", "Outro" -> genero.trim()
            else -> return Result.failure(IllegalArgumentException("INVALID_GENDER"))
        }
        val cleanDob = dataNascimento.trim().take(16)
        val safeAge = idade.coerceIn(5, 120)
        val cleanNivel = if (nivelBase in CaliformPreferences.BASE_LEVEL_OPTIONS) nivelBase else "Iniciante"
        val planOption = WeeklyPlanOption.fromRawOrNull(planoSemanal)
            ?: return Result.failure(IllegalArgumentException("INVALID_WEEKLY_PLAN"))

        val fullName = "$cleanFirst $cleanLast".trim().take(60)
        val initial = ((cleanFirst.firstOrNull()?.toString().orEmpty() +
            cleanLast.firstOrNull()?.toString().orEmpty()).uppercase(Locale.ROOT))
            .ifBlank { "A" }
            .take(2)

        val current = _currentUser.value
        val studentLevelText = when (cleanNivel) {
            "Avançado" -> "Nível 1 • Aluno Avançado"
            "Intermédio" -> "Nível 1 • Aluno Intermédio"
            else -> "Nível 1 • Aluno Iniciante"
        }

        val updated = current.copy(
            name = fullName,
            avatarInitial = initial,
            nivelBase = cleanNivel,
            studentLevel = studentLevelText,
            primeiroNome = cleanFirst,
            ultimoNome = cleanLast,
            genero = cleanGender,
            dataNascimento = cleanDob,
            idade = safeAge,
            planoSemanal = planOption.code,
            miniFichaConcluida = true
        )
        _currentUser.value = updated
        if (_allUsers.value.isNotEmpty()) {
            _allUsers.value = _allUsers.value.map { if (it.id == updated.id) updated else it }
            _leaderboard.value = buildLeaderboard(
                users = _allUsers.value,
                currentUid = updated.id,
                anonymousAthleteLabel = currentStrings.value.anonymousAthleteLabel
            )
        }
        CaliformPreferences.saveSettings(context, updated.id, settingsFromUser(updated))

        if (!useCloudSync) return Result.success(Unit)
        val uid = runCatching { getAuth().currentUser?.uid }.getOrNull()
            ?: return Result.failure(IllegalStateException("NOT_SIGNED_IN"))

        return try {
            getDb().collection("users").document(uid).update(
                mapOf(
                    "nome" to fullName,
                    "avatarInitial" to initial,
                    "nivelBase" to cleanNivel,
                    "studentLevel" to studentLevelText,
                    "primeiroNome" to cleanFirst,
                    "ultimoNome" to cleanLast,
                    "genero" to cleanGender,
                    "dataNascimento" to cleanDob,
                    "idade" to safeAge.toLong(),
                    "planoSemanal" to planOption.code,
                    "miniFichaConcluida" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            val email = privateEmailCache.ifBlank { current.email }
            if (email.isNotBlank()) {
                runCatching {
                    getDb().collection("email_index").document(encodeEmailIndexKey(email))
                        .set(
                            mapOf(
                                "uid" to uid,
                                "nome" to fullName,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                        .await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/$uid")
            Result.failure(e)
        }
    }

    suspend fun updateProfilePhotoFromUri(uri: Uri): Result<Unit> {
        val encoded = withContext(Dispatchers.IO) {
            ProfileImageUtils.encodeUriToProfileBase64(context, uri)
        }
        if (encoded.isNullOrBlank()) {
            return Result.failure(IllegalArgumentException("Não foi possível processar a imagem selecionada."))
        }
        return updateProfilePhoto(encoded)
    }

    suspend fun updateProfilePhoto(fotoBase64: String): Result<Unit> {
        val cleanPhoto = fotoBase64.take(ProfileImageUtils.MAX_BASE64_LENGTH)
        val previous = _currentUser.value
        val updated = if (cleanPhoto.isBlank()) {
            previous.copy(fotoBase64 = "", fotoUrl = "")
        } else {
            previous.copy(fotoBase64 = cleanPhoto)
        }
        _currentUser.value = updated
        if (_allUsers.value.isNotEmpty()) {
            _allUsers.value = _allUsers.value.map { if (it.id == updated.id) updated else it }
            _leaderboard.value = buildLeaderboard(
                users = _allUsers.value,
                currentUid = updated.id,
                anonymousAthleteLabel = currentStrings.value.anonymousAthleteLabel
            )
        }

        if (!useCloudSync) return Result.success(Unit)
        val uid = runCatching { getAuth().currentUser?.uid }.getOrNull()
            ?: return Result.failure(IllegalStateException("Sessão expirada."))
        return try {
            val payload = mutableMapOf<String, Any>(
                "fotoBase64" to cleanPhoto,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (cleanPhoto.isBlank()) {
                payload["fotoUrl"] = ""
            }
            getDb().collection("users").document(uid)
                .update(payload)
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            _currentUser.value = previous
            handleFirestoreError(e, OperationType.UPDATE, "users/$uid")
            Result.failure(e)
        }
    }

    // ================= DEFINIÇÕES DA CONTA E PREFERÊNCIAS (FASE 17) =================

    private fun persistUserSettingsChange(
        updatedUser: UserProfile,
        firestoreFields: Map<String, Any>
    ) {
        hasExplicitThemeChange = true
        _currentUser.value = updatedUser
        _isDarkTheme.value = updatedUser.tema != "light"
        if (_allUsers.value.isNotEmpty()) {
            _allUsers.value = _allUsers.value.map { if (it.id == updatedUser.id) updatedUser else it }
            _leaderboard.value = buildLeaderboard(
                users = _allUsers.value,
                currentUid = updatedUser.id,
                anonymousAthleteLabel = currentStrings.value.anonymousAthleteLabel
            )
        }

        val uidOrNull = updatedUser.id.ifBlank { null }
        val localSnapshot = settingsFromUser(updatedUser)
        CaliformPreferences.cacheDarkThemeFast(context, localSnapshot.tema)

        repositoryScope.launch {
            CaliformPreferences.saveSettings(context, uidOrNull, localSnapshot)
            if (!useCloudSync) return@launch
            val uid = runCatching { getAuth().currentUser?.uid }.getOrNull() ?: return@launch
            try {
                val payload = firestoreFields.toMutableMap().apply {
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                getDb().collection("users").document(uid)
                    .update(payload)
                    .await()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.UPDATE, "users/$uid")
            }
        }
    }

    fun setAppTheme(tema: String) {
        val cleanTema = if (tema == "light") "light" else "dark"
        val updated = _currentUser.value.copy(tema = cleanTema)
        persistUserSettingsChange(updated, mapOf("tema" to cleanTema))
    }

    fun setDefaultRestSeconds(seconds: Int) {
        val cleanSeconds = if (seconds in CaliformPreferences.REST_DURATION_OPTIONS) seconds else 60
        val updated = _currentUser.value.copy(descansoPadraoSegundos = cleanSeconds)
        persistUserSettingsChange(updated, mapOf("descansoPadraoSegundos" to cleanSeconds.toLong()))
    }

    fun setTimerSoundEnabled(enabled: Boolean) {
        val updated = _currentUser.value.copy(somCronometro = enabled)
        persistUserSettingsChange(updated, mapOf("somCronometro" to enabled))
    }

    fun setTimerVibrationEnabled(enabled: Boolean) {
        val updated = _currentUser.value.copy(vibracaoCronometro = enabled)
        persistUserSettingsChange(updated, mapOf("vibracaoCronometro" to enabled))
    }

    fun setKeepScreenOn(enabled: Boolean) {
        val updated = _currentUser.value.copy(manterEcraLigado = enabled)
        persistUserSettingsChange(updated, mapOf("manterEcraLigado" to enabled))
    }

    fun toggleHabitualEquipment(equipmentLabel: String) {
        if (equipmentLabel !in CaliformPreferences.DEFAULT_EQUIPMENT_LABELS) return
        val current = _currentUser.value.aparelhosHabituais
        val nextList = if (equipmentLabel in current) {
            if (current.size <= 1) return
            current.filterNot { it == equipmentLabel }
        } else {
            CaliformPreferences.DEFAULT_EQUIPMENT_LABELS.filter { it == equipmentLabel || it in current }
        }
        val updated = _currentUser.value.copy(aparelhosHabituais = nextList)
        persistUserSettingsChange(updated, mapOf("aparelhosHabituais" to nextList))
    }

    fun setBaseTrainingLevel(level: String) {
        val cleanLevel = if (level in CaliformPreferences.BASE_LEVEL_OPTIONS) level else "Iniciante"
        val updated = _currentUser.value.copy(nivelBase = cleanLevel)
        persistUserSettingsChange(updated, mapOf("nivelBase" to cleanLevel))
    }

    fun setPhysicalLimitation(limitation: String) {
        val clean = limitation.trim().take(200)
        val updated = _currentUser.value.copy(limitacaoFisica = clean)
        persistUserSettingsChange(updated, mapOf("limitacaoFisica" to clean))
    }

    fun setAnonymousRanking(anonymous: Boolean) {
        val updated = _currentUser.value.copy(rankingAnonimo = anonymous)
        persistUserSettingsChange(updated, mapOf("rankingAnonimo" to anonymous))
    }

    fun setNotifMensagens(enabled: Boolean) {
        val updated = _currentUser.value.copy(notifMensagens = enabled)
        CaliformPreferences.saveNotificationFlagsFast(
            context,
            notifMensagens = enabled,
            notifMotivacao = updated.notifMotivacao,
            notifAtualizacoes = updated.notifAtualizacoes
        )
        persistUserSettingsChange(updated, mapOf("notifMensagens" to enabled))
    }

    fun setNotifMotivacao(enabled: Boolean) {
        val updated = _currentUser.value.copy(notifMotivacao = enabled)
        CaliformPreferences.saveNotificationFlagsFast(
            context,
            notifMensagens = updated.notifMensagens,
            notifMotivacao = enabled,
            notifAtualizacoes = updated.notifAtualizacoes
        )
        runCatching {
            MotivationScheduler.scheduleOrCancel(context, enabled)
        }
        refreshNotificationDiagnostics()
        persistUserSettingsChange(updated, mapOf("notifMotivacao" to enabled))
    }

    fun setNotifAtualizacoes(enabled: Boolean) {
        val updated = _currentUser.value.copy(notifAtualizacoes = enabled)
        CaliformPreferences.saveNotificationFlagsFast(
            context,
            notifMensagens = updated.notifMensagens,
            notifMotivacao = updated.notifMotivacao,
            notifAtualizacoes = enabled
        )
        persistUserSettingsChange(updated, mapOf("notifAtualizacoes" to enabled))
    }

    suspend fun syncLocationAndTimezoneNow(): LocationTimezoneResult {
        val result = if (useCloudSync) {
            LocationTimezoneSyncManager.syncCurrentLocationAndTimezone(context)
        } else {
            TimezoneGeoResolver.resolveDeviceFallback()
        }
        CaliformPreferences.saveTimezoneSyncFast(context, result)
        val updated = _currentUser.value.copy(
            zonaHoraria = result.timeZoneId.take(64),
            localizacaoTexto = result.locationLabel.take(120)
        )
        persistUserSettingsChange(
            updatedUser = updated,
            firestoreFields = mapOf(
                "zonaHoraria" to updated.zonaHoraria,
                "localizacaoTexto" to updated.localizacaoTexto
            )
        )
        runCatching {
            MotivationScheduler.scheduleOrCancel(context, updated.notifMotivacao)
        }
        refreshNotificationDiagnostics()
        return result
    }

    fun setNotificationReminderTime(hour: Int, minute: Int) {
        val (safeHour, safeMinute) = NotificationSchedulePlanner.sanitizeTargetTime(hour, minute)
        CaliformPreferences.saveReminderTimeFast(context, safeHour, safeMinute)
        val updated = _currentUser.value.copy(
            notifHora = safeHour,
            notifMinuto = safeMinute
        )
        persistUserSettingsChange(
            updatedUser = updated,
            firestoreFields = mapOf(
                "notifHora" to safeHour.toLong(),
                "notifMinuto" to safeMinute.toLong()
            )
        )
        runCatching {
            MotivationScheduler.scheduleOrCancel(context, updated.notifMotivacao)
        }
        refreshNotificationDiagnostics()
    }

    fun sendDiagnosticTestNotification(): Boolean {
        val diag = CaliformPreferences.getNotificationDiagnosticsFast(context)
        val sent = CaliFormNotificationManager.showDiagnosticTestNotification(
            context = context,
            locationSummary = diag.locationLabel,
            zoneId = diag.timeZoneId
        )
        val status = if (sent) "TEST_SENT" else "TEST_BLOCKED_PERMISSION"
        CaliformPreferences.recordScheduleDiagnosticFast(
            context = context,
            nextScheduledMillis = diag.nextScheduledMillis,
            status = status
        )
        refreshNotificationDiagnostics()
        return sent
    }

    suspend fun changeAccountPassword(
        oldPassword: String,
        newPassword: String,
        confirmNewPassword: String
    ): Result<Unit> {
        if (oldPassword.isBlank()) {
            return Result.failure(IllegalArgumentException("EMPTY_OLD_PASSWORD"))
        }
        if (newPassword.length < 6) {
            return Result.failure(IllegalArgumentException("WEAK_PASSWORD"))
        }
        if (newPassword != confirmNewPassword) {
            return Result.failure(IllegalArgumentException("PASSWORDS_DO_NOT_MATCH"))
        }
        if (newPassword == oldPassword) {
            return Result.failure(IllegalArgumentException("NEW_PASSWORD_SAME_AS_OLD"))
        }
        if (!useCloudSync) {
            return Result.success(Unit)
        }
        return try {
            val auth = getAuth()
            val firebaseUser = auth.currentUser
                ?: return Result.failure(IllegalStateException("SESSION_EXPIRED"))
            val email = firebaseUser.email?.trim().orEmpty()
                .ifBlank { privateEmailCache.trim() }
                .ifBlank { _currentUser.value.email.trim() }
            if (email.isBlank()) {
                return Result.failure(IllegalArgumentException("INVALID_EMAIL"))
            }
            val credential = EmailAuthProvider.getCredential(email, oldPassword)
            try {
                firebaseUser.reauthenticate(credential).await()
            } catch (e: FirebaseAuthInvalidCredentialsException) {
                return Result.failure(IllegalArgumentException("INVALID_OLD_PASSWORD"))
            } catch (e: FirebaseAuthInvalidUserException) {
                return Result.failure(IllegalArgumentException("INVALID_OLD_PASSWORD"))
            }
            firebaseUser.updatePassword(newPassword).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val mapped = mapFirebaseAuthException(e)
            Log.w("CaliformAuth", "Change password failed (${e::class.simpleName}): ${e.message}")
            Result.failure(mapped)
        }
    }

    suspend fun sendPasswordResetConfirmationEmail(rawEmail: String = ""): Result<String> {
        val cleanEmail = AdminRepositoryDelegate.normalizeEmail(
            rawEmail.ifBlank { privateEmailCache.ifBlank { _currentUser.value.email } }
        )
        if (!AdminRepositoryDelegate.isValidEmailFormat(cleanEmail)) {
            return Result.failure(IllegalArgumentException("INVALID_EMAIL"))
        }
        val isBootstrap = AdminRepositoryDelegate.isBootstrapEmail(cleanEmail)
        if (!useCloudSync) {
            val isAuthorized = isBootstrap || adminDelegate.authorizedAccounts.value.any {
                AdminRepositoryDelegate.normalizeEmail(it.email) == cleanEmail && it.active
            }
            if (!isAuthorized) {
                return Result.failure(SecurityException("EMAIL_NOT_AUTHORIZED"))
            }
            return Result.success(cleanEmail)
        }
        return try {
            val auth = getAuth()
            auth.sendPasswordResetEmail(cleanEmail).await()
            Result.success(cleanEmail)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val mapped = mapFirebaseAuthException(e)
            Log.w("CaliformAuth", "Password reset email failed (${e::class.simpleName}): ${e.message}")
            Result.failure(mapped)
        }
    }

    suspend fun deleteAccountAndData(): Result<Unit> {
        val activeUid = _currentUser.value.id.ifBlank { null }
        val activeEmail = privateEmailCache.ifBlank { _currentUser.value.email }
        if (AdminRepositoryDelegate.isBootstrapEmail(activeEmail)) {
            return Result.failure(IllegalStateException("CANNOT_DELETE_BOOTSTRAP_ADMIN"))
        }
        if (!useCloudSync) {
            CaliformPreferences.clearUserSettings(context, activeUid)
            signOut()
            return Result.success(Unit)
        }

        val auth = getAuth()
        val firebaseUser = auth.currentUser
            ?: return Result.failure(IllegalStateException("Sessão expirada."))
        if (AdminRepositoryDelegate.isBootstrapEmail(firebaseUser.email)) {
            return Result.failure(IllegalStateException("CANNOT_DELETE_BOOTSTRAP_ADMIN"))
        }
        val uid = firebaseUser.uid
        val db = getDb()

        return try {
            stopFirestoreSync()
            stopDirectChatListener()
            // 1. Apagar histórico na subcoleção /users/{uid}/history antes de apagar Auth
            val historySnap = db.collection("users").document(uid)
                .collection("history")
                .get()
                .await()
            if (!historySnap.isEmpty) {
                val chunks = historySnap.documents.chunked(400)
                for (chunk in chunks) {
                    val batch = db.batch()
                    chunk.forEach { doc -> batch.delete(doc.reference) }
                    batch.commit().await()
                }
            }
            // 1b. Apagar amigos em /users/{uid}/friends e índice de email
            val friendsSnap = runCatching {
                db.collection("users").document(uid).collection("friends").get().await()
            }.getOrNull()
            if (friendsSnap != null && !friendsSnap.isEmpty) {
                val chunks = friendsSnap.documents.chunked(400)
                for (chunk in chunks) {
                    val batch = db.batch()
                    chunk.forEach { doc -> batch.delete(doc.reference) }
                    batch.commit().await()
                }
            }
            val emailToRemove = privateEmailCache.ifBlank { firebaseUser.email.orEmpty() }
            if (emailToRemove.isNotBlank()) {
                runCatching {
                    db.collection("email_index").document(encodeEmailIndexKey(emailToRemove))
                        .delete()
                        .await()
                }
            }
            // 2. Apagar documento privado /users/{uid}/private/account
            runCatching {
                db.collection("users").document(uid)
                    .collection("private").document("account")
                    .delete()
                    .await()
            }
            // 3. Apagar perfil público /users/{uid}
            db.collection("users").document(uid).delete().await()

            // 4. Apagar utilizador Firebase Authentication
            firebaseUser.delete().await()

            // 5. Limpar DataStore e caches locais
            withContext(NonCancellable) {
                CaliformPreferences.clearUserSettings(context, uid)
                languageManager.clearAll()
                privateEmailCache = ""
                _isDarkTheme.value = true
                _currentUser.value = CalisthenicsData.createDefaultEmptyUser()
                _history.value = emptyList()
                _allUsers.value = emptyList()
                _leaderboard.value = emptyList()
                _friends.value = emptyList()
                _unreadSocialCount.value = 0
                _masteredExercises.value = emptySet()
                _isLoggedIn.value = false
                _authSessionState.value = AuthSessionState.Unauthenticated
                initAiChatMemory()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: FirebaseAuthRecentLoginRequiredException) {
            startFirestoreSync(firebaseUser)
            Result.failure(e)
        } catch (e: Exception) {
            startFirestoreSync(firebaseUser)
            handleFirestoreError(e, OperationType.DELETE, "users/$uid")
            Result.failure(e)
        }
    }

    fun setAccountLoading(loading: Boolean, message: String = "A carregar conta do aluno...") {
        _accountLoadingMessage.value = message
        _isAccountLoading.value = loading
    }

    // ================= TEST SUPPORT (SEM MOCKS NA APP REAL) =================

    internal fun setLocalUserForTests(user: UserProfile) {
        val userLang = AppLanguage.fromCode(user.idioma) ?: currentLanguage.value
        languageManager.applyLanguage(userLang, user.id, user.email)
        hasExplicitThemeChange = true
        _currentUser.value = user.copy(idioma = userLang.code)
        _isDarkTheme.value = user.tema != "light"
        _masteredExercises.value = user.masteredExerciseIds
        _allUsers.value = listOf(_currentUser.value)
        _leaderboard.value = buildLeaderboard(
            users = _allUsers.value,
            currentUid = user.id,
            anonymousAthleteLabel = currentStrings.value.anonymousAthleteLabel
        )
        _isLoggedIn.value = true
        _authSessionState.value = AuthSessionState.Authenticated(user.id)
        adminDelegate.recomputeAdminStatus(uidOverride = user.id)
        initAiChatMemory()
    }

    internal fun setActiveChatMessagesForTests(messages: List<DirectChatMessage>) {
        _activeChatMessages.value = messages
    }

    internal fun setAllUsersForTests(users: List<UserProfile>) {
        _allUsers.value = users
        _leaderboard.value = buildLeaderboard(
            users = users,
            currentUid = _currentUser.value.id,
            anonymousAthleteLabel = currentStrings.value.anonymousAthleteLabel
        )
    }

    internal fun setAdminsForTests(admins: List<AdminMember>) {
        adminDelegate.setAdminsForTests(admins)
    }

    internal fun setSystemControlForTests(state: SystemControlState) {
        adminDelegate.setSystemControlForTests(state)
    }

    internal fun setAnalyticsSessionsForTests(sessions: List<AnalyticsSessionRecord>) {
        adminDelegate.setAnalyticsSessionsForTests(sessions)
    }

    internal fun setDenunciasForTests(list: List<DenunciaRecord>) {
        adminDelegate.setDenunciasForTests(list)
    }

    internal fun setHistoryForTests(
        records: List<HistoryRecord>,
        referenceMillis: Long = System.currentTimeMillis()
    ) {
        _history.value = records
        val uid = _currentUser.value.id
        val actualStreak = computeCalendarStreakDays(records, referenceMillis, activeUserTimeZone())
        val updated = _currentUser.value.copy(currentStreakDays = actualStreak)
        _currentUser.value = updated
        if (uid.isNotBlank() && _allUsers.value.isNotEmpty()) {
            _allUsers.value = _allUsers.value.map { if (it.id == uid) updated else it }
        }
        adminDelegate.setUserHistoryForTests(uid, records)
    }

    internal fun setUserHistoryForTests(uid: String, records: List<HistoryRecord>) {
        adminDelegate.setUserHistoryForTests(uid, records)
    }

    private fun syncStreakWithHistory(
        records: List<HistoryRecord>,
        uid: String,
        scope: CoroutineScope,
        referenceMillis: Long = System.currentTimeMillis()
    ) {
        val cur = _currentUser.value
        if (cur.id != uid) return
        val actualStreak = computeCalendarStreakDays(records, referenceMillis, activeUserTimeZone())
        if (cur.currentStreakDays != actualStreak) {
            val updated = cur.copy(currentStreakDays = actualStreak)
            _currentUser.value = updated
            if (_allUsers.value.isNotEmpty()) {
                _allUsers.value = _allUsers.value.map { if (it.id == uid) updated else it }
            }
            if (useCloudSync) {
                scope.launch {
                    runCatching {
                        getDb().collection("users").document(uid)
                            .update(
                                mapOf(
                                    "currentStreakDays" to actualStreak.toLong(),
                                    "updatedAt" to FieldValue.serverTimestamp()
                                )
                            )
                            .await()
                    }
                }
            }
        }
    }

    // ================= ADMINISTRACAO & MODERACAO =================

    suspend fun loadUserDetailedReport(targetUid: String): Result<UserDetailedReport> =
        adminDelegate.loadUserDetailedReport(targetUid)

    suspend fun refreshAdminUserEmails() = adminDelegate.refreshUserEmailsCache()

    suspend fun addAdminByEmail(rawEmail: String): Result<AdminMember> =
        adminDelegate.addAdminByEmail(rawEmail)

    suspend fun revokeAdmin(targetUid: String): Result<Unit> =
        adminDelegate.revokeAdmin(targetUid)

    suspend fun banUsers(targetUids: List<String>, reason: String): Result<Int> =
        adminDelegate.banUsers(targetUids, reason)

    suspend fun unbanUsers(targetUids: List<String>): Result<Int> =
        adminDelegate.unbanUsers(targetUids)

    suspend fun clearUsersProgress(targetUids: List<String>): Result<Int> =
        adminDelegate.clearUsersProgress(targetUids)

    suspend fun deleteUsersByAdmin(targetUids: List<String>): Result<Int> =
        adminDelegate.deleteUsersByAdmin(targetUids)

    suspend fun adjustUserScoreAndAchievements(
        targetUid: String,
        newTotalPoints: Int,
        newWeeklyPoints: Int,
        manualAchievementIds: List<String>
    ): Result<Unit> = adminDelegate.adjustUserScoreAndAchievements(
        targetUid = targetUid,
        newTotalPoints = newTotalPoints,
        newWeeklyPoints = newWeeklyPoints,
        manualAchievementIds = manualAchievementIds
    )

    suspend fun resetGlobalRanking(): Result<Int> =
        adminDelegate.resetGlobalRanking()

    suspend fun sendGlobalBroadcast(title: String, message: String): Result<Unit> =
        adminDelegate.sendGlobalBroadcast(title, message)

    suspend fun setChatsLocked(locked: Boolean, reason: String): Result<Unit> =
        adminDelegate.setChatsLocked(locked, reason)

    suspend fun updatePinnedNotice(active: Boolean, title: String, text: String): Result<Unit> =
        adminDelegate.updatePinnedNotice(active, title, text)

    suspend fun setMaintenanceMode(enabled: Boolean, message: String): Result<Unit> =
        adminDelegate.setMaintenanceMode(enabled, message)

    suspend fun refreshAdminChatsForModeration(): Result<Unit> =
        adminDelegate.refreshAdminChatsForModeration()

    suspend fun deleteMessageAsAdmin(chatId: String, messageId: String): Result<Unit> =
        adminDelegate.deleteMessageAsAdmin(chatId, messageId)

    suspend fun refreshAdminReports(): Result<Unit> =
        adminDelegate.refreshAdminReports()

    suspend fun askAdminReportsAi(question: String): Result<Unit> =
        adminDelegate.askAdminReportsAi(question)

    fun resetAdminReportsAi() {
        adminDelegate.resetAdminReportsAi()
    }

    suspend fun setUserRoleByAdmin(targetUid: String, newRole: AppUserRole): Result<Unit> =
        adminDelegate.setUserRoleByAdmin(targetUid, newRole)

    suspend fun submitDenuncia(
        type: DenunciaType,
        title: String,
        description: String,
        targetUid: String = "",
        targetName: String = ""
    ): Result<DenunciaRecord> = adminDelegate.submitDenuncia(
        type = type,
        title = title,
        description = description,
        targetUid = targetUid,
        targetName = targetName
    )

    suspend fun reviewDenuncia(
        denunciaId: String,
        newStatus: DenunciaStatus,
        adminNotes: String
    ): Result<Unit> = adminDelegate.reviewDenuncia(denunciaId, newStatus, adminNotes)

    suspend fun addAuthorizedAccount(
        rawEmail: String,
        presetRole: AppUserRole
    ): Result<AuthorizedAccount> = adminDelegate.addAuthorizedAccount(rawEmail, presetRole)

    suspend fun setAuthorizedAccountActive(
        emailKey: String,
        active: Boolean
    ): Result<Unit> = adminDelegate.setAuthorizedAccountActive(emailKey, active)

    suspend fun removeAuthorizedAccount(emailKey: String): Result<Unit> =
        adminDelegate.removeAuthorizedAccount(emailKey)

    internal fun setAuthorizedAccountsForTests(list: List<AuthorizedAccount>) {
        adminDelegate.setAuthorizedAccountsForTests(list)
    }

    fun resetCoachAiSession() {
        _isAiTyping.value = false
        AiResetManager.resetCoachSession(context, _chatMessages) {
            initAiChatMemory()
        }
    }

    private fun resetSessionTelemetryState() {
        activeTelemetrySessionId = ""
        activeTelemetrySessionUid = ""
        activeTelemetryStartedAtMillis = 0L
        activeTelemetryCreatedInCloud = false
        activeTelemetryAppOpenMinutes = 0
        activeTelemetryWorkoutMinutes = 0
        activeTelemetryWorkoutsCompleted = 0
    }

    suspend fun recordSessionHeartbeat(
        addAppOpenMinutes: Int = 1,
        addWorkoutMinutes: Int = 0,
        addWorkoutsCompleted: Int = 0
    ) {
        if (!useCloudSync) return
        val uid = runCatching { getAuth().currentUser?.uid }.getOrNull() ?: return
        val nowMillis = System.currentTimeMillis()
        val tz = activeUserTimeZone()

        if (activeTelemetrySessionId.isBlank() || activeTelemetrySessionUid != uid) {
            activeTelemetrySessionId = "sess_" + UUID.randomUUID().toString().replace("-", "").take(18)
            activeTelemetrySessionUid = uid
            activeTelemetryStartedAtMillis = nowMillis
            activeTelemetryCreatedInCloud = false
            activeTelemetryAppOpenMinutes = 0
            activeTelemetryWorkoutMinutes = 0
            activeTelemetryWorkoutsCompleted = 0
        }

        activeTelemetryAppOpenMinutes = (activeTelemetryAppOpenMinutes + addAppOpenMinutes.coerceAtLeast(0)).coerceIn(0, 1440)
        activeTelemetryWorkoutMinutes = (activeTelemetryWorkoutMinutes + addWorkoutMinutes.coerceAtLeast(0)).coerceIn(0, 600)
        activeTelemetryWorkoutsCompleted = (activeTelemetryWorkoutsCompleted + addWorkoutsCompleted.coerceAtLeast(0)).coerceIn(0, 50)

        val cal = Calendar.getInstance(tz).apply { timeInMillis = activeTelemetryStartedAtMillis }
        val dateKey = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { timeZone = tz }.format(cal.time)
        val monthKey = SimpleDateFormat("yyyy-MM", Locale.US).apply { timeZone = tz }.format(cal.time)
        val yearKey = SimpleDateFormat("yyyy", Locale.US).apply { timeZone = tz }.format(cal.time)
        val period = DayPeriod.fromHour(cal.get(Calendar.HOUR_OF_DAY))

        val docRef = getDb().collection("analytics_sessions").document(activeTelemetrySessionId)
        runCatching {
            if (!activeTelemetryCreatedInCloud) {
                docRef.set(
                    mapOf(
                        "sessionId" to activeTelemetrySessionId,
                        "uid" to uid,
                        "dateKey" to dateKey,
                        "monthKey" to monthKey,
                        "yearKey" to yearKey,
                        "periodOfDay" to period.firestoreValue,
                        "appOpenMinutes" to activeTelemetryAppOpenMinutes.toLong(),
                        "workoutMinutes" to activeTelemetryWorkoutMinutes.toLong(),
                        "workoutsCompleted" to activeTelemetryWorkoutsCompleted.toLong(),
                        "startedAtMillis" to activeTelemetryStartedAtMillis,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                activeTelemetryCreatedInCloud = true
            } else {
                docRef.update(
                    mapOf(
                        "appOpenMinutes" to activeTelemetryAppOpenMinutes.toLong(),
                        "workoutMinutes" to activeTelemetryWorkoutMinutes.toLong(),
                        "workoutsCompleted" to activeTelemetryWorkoutsCompleted.toLong(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
        }
    }

    // ================= RANKING E SISTEMA DE PONTOS =================

    companion object {
        val LISBON_TIMEZONE: TimeZone = TimeZone.getTimeZone("Europe/Lisbon")

        /**
         * Regra 1: Dias de Pontuação são apenas Segunda a Sexta (Sábado e Domingo = 0 pts).
         */
        fun isScoringDay(
            timestampMillis: Long = System.currentTimeMillis(),
            timeZone: TimeZone = LISBON_TIMEZONE
        ): Boolean {
            val cal = Calendar.getInstance(timeZone).apply { timeInMillis = timestampMillis }
            return when (cal.get(Calendar.DAY_OF_WEEK)) {
                Calendar.SATURDAY, Calendar.SUNDAY -> false
                else -> true
            }
        }

        /**
         * Regra 2: Identificador da semana competitiva (ex.: "2026-W47").
         * A partir de Domingo às 14:00 (hora de Lisboa), o identificador avança para a semana seguinte,
         * acionando o fecho semanal exatamente uma vez.
         */
        fun getCompetitiveWeekKey(
            timestampMillis: Long = System.currentTimeMillis(),
            timeZone: TimeZone = LISBON_TIMEZONE
        ): String {
            val cal = Calendar.getInstance(timeZone).apply {
                timeInMillis = timestampMillis
                firstDayOfWeek = Calendar.MONDAY
                minimalDaysInFirstWeek = 4
            }
            val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
            val hour = cal.get(Calendar.HOUR_OF_DAY)
            if (dayOfWeek == Calendar.SUNDAY && hour >= 14) {
                cal.add(Calendar.DAY_OF_YEAR, 1)
            }
            val weekYear = cal.weekYear
            val weekOfYear = cal.get(Calendar.WEEK_OF_YEAR)
            return "$weekYear-W${weekOfYear.toString().padStart(2, '0')}"
        }

        /**
         * Regra 3: Aplica Pontos de Classe (PC) e promove automaticamente de classe com transporte de excedente.
         * Bronze (20) -> Prata (40) -> Ouro (80) -> Platina (120) -> Esmeralda (200) -> Diamante (máx).
         */
        fun applyClassPoints(
            startClass: AthleteClass,
            startPc: Int,
            addedPc: Int
        ): Pair<AthleteClass, Int> {
            var currentCls = startClass
            var pc = (startPc + addedPc).coerceAtLeast(0)
            while (true) {
                val threshold = currentCls.requiredPcForNext ?: break
                val nextCls = currentCls.nextClass() ?: break
                if (pc >= threshold) {
                    pc -= threshold
                    currentCls = nextCls
                } else {
                    break
                }
            }
            return currentCls to pc
        }

        /**
         * Regra 2: Calcula as recompensas do Top 5 (medalhas no Top 3 + PC no Top 5) e zera pontuacaoSemanal.
         */
        fun computeWeeklyRolloverUpdates(users: List<UserProfile>): Pair<List<UserProfile>, List<String>> {
            val activeRanked = users
                .filter { u ->
                    !isMockAccount(u.id, u.email, u.name) &&
                        u.appRole != AppUserRole.ADM &&
                        !u.isAdmin
                }
                .sortedWith(
                    compareByDescending<UserProfile> { it.weeklyPoints }
                        .thenByDescending { it.totalWorkoutsCompleted }
                        .thenByDescending { it.totalMinutesTrained }
                )

            val top5Scoring = activeRanked.filter { it.weeklyPoints > 0 }.take(5)
            val rankIndexByUid = top5Scoring.mapIndexed { index, user -> user.id to index }.toMap()
            val winnersSummary = top5Scoring.mapIndexed { index, user ->
                val pcAward = when (index) {
                    0 -> 20
                    1, 2 -> 10
                    else -> 5
                }
                "${index + 1}.º ${user.name} (+$pcAward PC)"
            }

            val updatedList = users.map { user ->
                val isAdm = user.appRole == AppUserRole.ADM || user.isAdmin
                val pos = if (isAdm) null else rankIndexByUid[user.id]
                val pcGain = when (pos) {
                    0 -> 20
                    1, 2 -> 10
                    3, 4 -> 5
                    else -> 0
                }
                val goldGain = if (pos == 0) 1 else 0
                val silverGain = if (pos == 1) 1 else 0
                val bronzeGain = if (pos == 2) 1 else 0
                val (nextClass, nextPc) = applyClassPoints(user.athleteClass, user.classPoints, pcGain)

                user.copy(
                    weeklyPoints = 0,
                    athleteClass = nextClass,
                    classPoints = nextPc,
                    goldMedals = user.goldMedals + goldGain,
                    silverMedals = user.silverMedals + silverGain,
                    bronzeMedals = user.bronzeMedals + bronzeGain
                )
            }
            return updatedList to winnersSummary
        }

        fun isMockAccount(id: String, email: String, name: String): Boolean {
            val lowerEmail = email.lowercase().trim()
            val lowerName = name.lowercase().trim()
            val lowerId = id.lowercase().trim()
            return lowerId in listOf("user_1", "user_2", "user_3", "user_4", "user_5", "user_6", "user_default") ||
                lowerId.startsWith("user_") ||
                lowerEmail.contains("@aluno.pt") ||
                lowerEmail.contains("@parque.pt") ||
                lowerEmail.contains("@streetworkout.pt") ||
                lowerEmail.contains("@elite.pt") ||
                lowerName.contains("alexandre") ||
                lowerName.contains("diogo") ||
                lowerName.contains("gonçalo") ||
                lowerName.contains("goncalo") ||
                lowerName.contains("beatriz") ||
                lowerName.contains("tiago") ||
                lowerName.contains("marta")
        }

        fun buildLeaderboard(
            users: List<UserProfile>,
            currentUid: String,
            anonymousAthleteLabel: String = "Atleta Anónimo"
        ): List<StudentRank> {
            // Regra de papéis: contas com papel ADM nunca entram no ranking/classificação de alunos
            val sorted = users
                .filter { u ->
                    !isMockAccount(u.id, u.email, u.name) &&
                        u.appRole != AppUserRole.ADM &&
                        !u.isAdmin
                }
                .sortedWith(
                    compareByDescending<UserProfile> { it.weeklyPoints }
                        .thenByDescending { it.totalWorkoutsCompleted }
                        .thenByDescending { it.totalMinutesTrained }
                )
            return sorted.mapIndexed { index, user ->
                val isMe = user.id == currentUid
                val maskName = user.rankingAnonimo && !isMe
                val visibleName = if (maskName) anonymousAthleteLabel else user.name
                val visibleInitial = if (maskName) {
                    anonymousAthleteLabel.firstOrNull()?.uppercase() ?: "A"
                } else {
                    user.avatarInitial
                }
                StudentRank(
                    uid = if (maskName) "" else user.id,
                    rank = index + 1,
                    name = visibleName,
                    avatarInitial = visibleInitial,
                    fotoBase64 = if (maskName) "" else user.fotoBase64,
                    fotoUrl = if (maskName) "" else user.fotoUrl,
                    studentLevel = user.studentLevel,
                    points = user.weeklyPoints,
                    workoutsCompleted = user.totalWorkoutsCompleted,
                    athleteClass = user.athleteClass,
                    goldMedals = user.goldMedals,
                    silverMedals = user.silverMedals,
                    bronzeMedals = user.bronzeMedals,
                    isCurrentUser = isMe,
                    isAnonymousMasked = maskName
                )
            }
        }

        fun encodeEmailIndexKey(email: String): String {
            val normalized = email.trim().lowercase(Locale.ROOT)
            val digest = MessageDigest.getInstance("SHA-256").digest(normalized.toByteArray(Charsets.UTF_8))
            return digest.joinToString("") { byte -> "%02x".format(byte) }
        }

        fun buildChatId(uid1: String, uid2: String): String {
            return listOf(uid1.trim(), uid2.trim()).sorted().joinToString("_")
        }

        /**
         * Sistema de pontuação das missões:
         * - Iniciante: 25 a 100 pontos
         * - Intermédio: 100 a 300 pontos
         * - Avançado: 300 a 500 pontos
         */
        fun calculateMissionPoints(durationMinutes: Int, difficulty: DifficultyLevel): Int {
            val clampedDuration = durationMinutes.coerceIn(5, 120)
            val progress = (clampedDuration - 5).toFloat() / (120 - 5).toFloat()

            return when (difficulty) {
                DifficultyLevel.BEGINNER -> (25 + (75 * progress)).toInt()
                DifficultyLevel.INTERMEDIATE -> (100 + (200 * progress)).toInt()
                DifficultyLevel.ADVANCED -> (300 + (200 * progress)).toInt()
            }
        }

        /**
         * Pontos proporcionais exclusivamente aos exercícios efetivamente concluídos.
         * Devolve 0 se 0 exercícios forem concluídos (regra Anti-Batota).
         */
        fun calculateProportionalPoints(
            fullDurationMinutes: Int,
            difficulty: DifficultyLevel,
            completedSteps: Int,
            totalSteps: Int
        ): Int {
            if (completedSteps <= 0 || totalSteps <= 0) return 0
            val ratio = (completedSteps.coerceAtMost(totalSteps).toFloat() / totalSteps.toFloat())
            val fullPoints = calculateMissionPoints(fullDurationMinutes, difficulty)
            return (fullPoints * ratio).roundToInt().coerceAtLeast(1)
        }

        /**
         * Pontos semanais finais aplicando simultaneamente Anti-Batota e regra Segunda a Sexta.
         */
        fun calculateWeeklyWorkoutPoints(
            fullDurationMinutes: Int,
            difficulty: DifficultyLevel,
            completedSteps: Int,
            totalSteps: Int,
            timestampMillis: Long = System.currentTimeMillis(),
            timeZone: TimeZone = LISBON_TIMEZONE
        ): Int {
            if (!isScoringDay(timestampMillis, timeZone)) return 0
            return calculateProportionalPoints(fullDurationMinutes, difficulty, completedSteps, totalSteps)
        }

        /**
         * Duração proporcional registada com base nos exercícios concluídos.
         * Devolve 0 se nenhum exercício tiver sido concluído.
         */
        fun calculateProportionalDuration(
            fullDurationMinutes: Int,
            completedSteps: Int,
            totalSteps: Int
        ): Int {
            if (completedSteps <= 0 || totalSteps <= 0) return 0
            val ratio = (completedSteps.coerceAtMost(totalSteps).toFloat() / totalSteps.toFloat())
            return (fullDurationMinutes.coerceIn(1, 600) * ratio).roundToInt().coerceAtLeast(1)
        }

        /**
         * Calcula a sequência diária real de treinos sem nunca ficar infinita:
         * - Se não treinou hoje NEM ontem (falhou pelo menos 1 dia completo), reinicia imediatamente a 0.
         * - Caso contrário, conta dias consecutivos até encontrar o primeiro dia sem treino.
         */
        fun computeCalendarStreakDays(
            history: List<HistoryRecord>,
            referenceMillis: Long,
            timeZone: TimeZone = LISBON_TIMEZONE
        ): Int {
            if (history.isEmpty()) return 0
            val dayFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { this.timeZone = timeZone }
            val trainedDayKeys = history.map { rec ->
                dayFmt.format(Date(rec.timestampMillis))
            }.toSet()

            val cal = Calendar.getInstance(timeZone).apply { timeInMillis = referenceMillis }
            val todayKey = dayFmt.format(cal.time)
            if (!trainedDayKeys.contains(todayKey)) {
                cal.add(Calendar.DAY_OF_YEAR, -1)
                val yesterdayKey = dayFmt.format(cal.time)
                if (!trainedDayKeys.contains(yesterdayKey)) {
                    return 0
                }
            }

            var streak = 0
            while (true) {
                val key = dayFmt.format(cal.time)
                if (trainedDayKeys.contains(key)) {
                    streak++
                    cal.add(Calendar.DAY_OF_YEAR, -1)
                } else {
                    break
                }
            }
            return streak
        }

        fun mapFirebaseAuthErrorCode(errorCode: String?): String? = when (errorCode) {
            "ERROR_OPERATION_NOT_ALLOWED" -> "EMAIL_PASSWORD_PROVIDER_DISABLED"
            "ERROR_WRONG_PASSWORD", "ERROR_INVALID_CREDENTIAL" -> "INVALID_PASSWORD"
            "ERROR_EMAIL_ALREADY_IN_USE" -> "ACCOUNT_ALREADY_EXISTS_USE_SIGN_IN"
            "ERROR_USER_DISABLED" -> "ACCOUNT_DISABLED"
            "ERROR_TOO_MANY_REQUESTS" -> "TOO_MANY_ATTEMPTS"
            "ERROR_INVALID_EMAIL" -> "INVALID_EMAIL"
            "ERROR_WEAK_PASSWORD" -> "WEAK_PASSWORD"
            else -> null
        }

        fun mapFirebaseAuthException(error: Exception): Exception {
            if (error is FirebaseNetworkException) {
                return IllegalStateException("NETWORK_ERROR")
            }
            val authEx = error as? FirebaseAuthException ?: return error
            return when (mapFirebaseAuthErrorCode(authEx.errorCode)) {
                "EMAIL_PASSWORD_PROVIDER_DISABLED" -> IllegalStateException("EMAIL_PASSWORD_PROVIDER_DISABLED")
                "INVALID_PASSWORD" -> IllegalArgumentException("INVALID_PASSWORD")
                "ACCOUNT_ALREADY_EXISTS_USE_SIGN_IN" -> IllegalArgumentException("ACCOUNT_ALREADY_EXISTS_USE_SIGN_IN")
                "ACCOUNT_DISABLED" -> SecurityException("ACCOUNT_DISABLED")
                "TOO_MANY_ATTEMPTS" -> IllegalStateException("TOO_MANY_ATTEMPTS")
                "INVALID_EMAIL" -> IllegalArgumentException("INVALID_EMAIL")
                "WEAK_PASSWORD" -> IllegalArgumentException("WEAK_PASSWORD")
                else -> error
            }
        }
    }

    fun calculateMissionPoints(durationMinutes: Int, difficulty: DifficultyLevel): Int {
        return Companion.calculateMissionPoints(durationMinutes, difficulty)
    }

    fun getStudentLeaderboard(): List<StudentRank> {
        if (_leaderboard.value.isNotEmpty()) {
            return _leaderboard.value
        }
        val current = _currentUser.value
        if (!_isLoggedIn.value || current.id.isBlank()) {
            return emptyList()
        }
        return buildLeaderboard(
            users = _allUsers.value.ifEmpty { listOf(current) },
            currentUid = current.id,
            anonymousAthleteLabel = currentStrings.value.anonymousAthleteLabel
        )
    }

    fun toggleMastery(exerciseId: String) {
        val currentSet = _masteredExercises.value.toMutableSet()
        if (currentSet.contains(exerciseId)) {
            currentSet.remove(exerciseId)
        } else {
            currentSet.add(exerciseId)
        }
        _masteredExercises.value = currentSet
        val updatedUser = _currentUser.value.copy(masteredExerciseIds = currentSet)
        _currentUser.value = updatedUser

        if (!useCloudSync) return
        val uid = getAuth().currentUser?.uid ?: return
        repositoryScope.launch {
            try {
                getDb().collection("users").document(uid)
                    .update(
                        mapOf(
                            "masteredExerciseIds" to currentSet.toList(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    .await()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.UPDATE, "users/$uid")
            }
        }
    }

    suspend fun submitCompletedWorkout(
        workoutTitle: String,
        fullWorkoutDurationMinutes: Int,
        completedExerciseNames: List<String>,
        difficulty: DifficultyLevel,
        completedStepsCount: Int,
        totalStepsCount: Int,
        ratingStars: Int = 5,
        notes: String = "",
        timestampMillis: Long = System.currentTimeMillis(),
        isFromAiCoach: Boolean = false,
        isRecoveryWorkout: Boolean = false
    ): Result<Unit> {
        // Regra Anti-Batota: 0 exercícios concluídos ou conta banida -> nunca envia pontos
        if (_currentUser.value.banido) {
            return Result.failure(IllegalStateException(currentStrings.value.bannedScreenTitle))
        }
        if (completedStepsCount <= 0 || totalStepsCount <= 0 || completedExerciseNames.isEmpty()) {
            return Result.success(Unit)
        }

        if (!isSubmittingWorkout.compareAndSet(false, true)) {
            return Result.failure(IllegalStateException("Submissão já em curso."))
        }

        return try {
            val isAdmAccount = _currentUser.value.appRole == AppUserRole.ADM || _currentUser.value.isAdmin
            val scoringDay = isScoringDay(timestampMillis, LISBON_TIMEZONE)
            val proportionalMinutes = calculateProportionalDuration(
                fullDurationMinutes = fullWorkoutDurationMinutes,
                completedSteps = completedStepsCount,
                totalSteps = totalStepsCount
            ).coerceIn(1, 600)
            // Contas ADM nunca somam pontos para o ranking de alunos
            val proportionalPoints = if (isAdmAccount) {
                0
            } else {
                calculateWeeklyWorkoutPoints(
                    fullDurationMinutes = fullWorkoutDurationMinutes,
                    difficulty = difficulty,
                    completedSteps = completedStepsCount,
                    totalSteps = totalStepsCount,
                    timestampMillis = timestampMillis,
                    timeZone = LISBON_TIMEZONE
                ).coerceIn(0, 10000)
            }

            val safeCompletedCount = completedStepsCount.coerceAtMost(totalStepsCount)
            val lang = currentLanguage.value
            val defaultSummaryNote = when (lang.code.substringBefore('-')) {
                "pt" -> if (scoringDay) {
                    "Concluídos $safeCompletedCount de $totalStepsCount exercícios. +$proportionalPoints pts no ranking semanal!"
                } else {
                    "Treino de fim de semana ($safeCompletedCount de $totalStepsCount exercícios). 0 pts no ranking (conta apenas Seg–Sex)."
                }
                "fr" -> if (scoringDay) {
                    "$safeCompletedCount sur $totalStepsCount exercices validés. +$proportionalPoints pts au classement hebdo !"
                } else {
                    "Séance du week-end ($safeCompletedCount sur $totalStepsCount exercices). 0 pt (Lun–Ven uniquement)."
                }
                "es" -> if (scoringDay) {
                    "Completados $safeCompletedCount de $totalStepsCount ejercicios. +$proportionalPoints pts en el ranking semanal."
                } else {
                    "Entreno de fin de semana ($safeCompletedCount de $totalStepsCount ejercicios). 0 pts (solo Lun–Vie)."
                }
                "uk" -> if (scoringDay) {
                    "Виконано $safeCompletedCount з $totalStepsCount вправ. +$proportionalPoints балів у тижневому рейтингу!"
                } else {
                    "Тренування вихідного дня ($safeCompletedCount з $totalStepsCount вправ). 0 балів у рейтингу (лише Пн–Пт)."
                }
                "ru" -> if (scoringDay) {
                    "Выполнено $safeCompletedCount из $totalStepsCount упражнений. +$proportionalPoints очков в недельном рейтинге!"
                } else {
                    "Тренировка выходного дня ($safeCompletedCount из $totalStepsCount упражнений). 0 очков (только Пн–Пт)."
                }
                else -> if (scoringDay) {
                    "Completed $safeCompletedCount of $totalStepsCount exercises. +$proportionalPoints pts in weekly ranking!"
                } else {
                    "Weekend session ($safeCompletedCount of $totalStepsCount exercises). 0 ranking pts (Mon–Fri only)."
                }
            }
            val effectiveNotes = notes.trim().ifBlank { defaultSummaryNote }

            val record = buildHistoryRecord(
                workoutTitle = workoutTitle,
                durationMinutes = proportionalMinutes,
                exerciseNames = completedExerciseNames,
                difficulty = difficulty,
                ratingStars = ratingStars,
                notes = effectiveNotes,
                pointsEarned = proportionalPoints,
                timestampMillis = timestampMillis
            )

            val previousHistory = _history.value
            val previousUser = _currentUser.value
            val previousAllUsers = _allUsers.value
            val previousLeaderboard = _leaderboard.value

            val updatedHistory = listOf(record) + previousHistory
            val realStreak = calculateCalendarStreakDays(updatedHistory, timestampMillis)
            val newMaxSession = maxOf(previousUser.maiorSessaoMinutos, proportionalMinutes)
            val begInc = if (difficulty == DifficultyLevel.BEGINNER) 1 else 0
            val intInc = if (difficulty == DifficultyLevel.INTERMEDIATE) 1 else 0
            val advInc = if (difficulty == DifficultyLevel.ADVANCED) 1 else 0
            val aiInc = if (isFromAiCoach) 1 else 0
            val recInc = if (isRecoveryWorkout) 1 else 0

            val updatedUser = previousUser.copy(
                totalWorkoutsCompleted = previousUser.totalWorkoutsCompleted + 1,
                totalMinutesTrained = previousUser.totalMinutesTrained + proportionalMinutes,
                currentStreakDays = realStreak,
                rankingPoints = previousUser.rankingPoints + proportionalPoints,
                weeklyPoints = previousUser.weeklyPoints + proportionalPoints,
                missoesIaConcluidas = previousUser.missoesIaConcluidas + aiInc,
                treinosIniciante = previousUser.treinosIniciante + begInc,
                treinosIntermedio = previousUser.treinosIntermedio + intInc,
                treinosAvancado = previousUser.treinosAvancado + advInc,
                missoesSeguidasSemRecusar = previousUser.missoesSeguidasSemRecusar + aiInc,
                treinosRecuperacaoConcluidos = previousUser.treinosRecuperacaoConcluidos + recInc,
                maiorSessaoMinutos = newMaxSession
            )

            CaliformPreferences.saveLastWorkoutTimestamp(context, timestampMillis)

            _history.value = updatedHistory
            _currentUser.value = updatedUser
            _allUsers.value = previousAllUsers.map { if (it.id == updatedUser.id) updatedUser else it }
            _leaderboard.value = buildLeaderboard(
                users = _allUsers.value,
                currentUid = updatedUser.id,
                anonymousAthleteLabel = currentStrings.value.anonymousAthleteLabel
            )

            if (useCloudSync) {
                val uid = getAuth().currentUser?.uid
                    ?: throw IllegalStateException("Sessão expirada. Inicia sessão novamente.")
                val db = getDb()
                try {
                    val historyPayload = mapOf(
                        "workoutTitle" to record.workoutTitle,
                        "dateFormatted" to record.dateFormatted.take(40),
                        "durationMinutes" to proportionalMinutes.toLong(),
                        "completedExerciseNames" to record.completedExerciseNames,
                        "difficulty" to difficulty.name,
                        "ratingStars" to record.ratingStars.toLong(),
                        "notes" to record.notes,
                        "pointsEarned" to proportionalPoints.toLong(),
                        "timestampMillis" to timestampMillis,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                    db.collection("users").document(uid)
                        .collection("history").document(record.id)
                        .set(historyPayload)
                        .await()

                    // Atualização direta no documento do utilizador com FieldValue.increment
                    val userUpdates = mutableMapOf<String, Any>(
                        "pontuacao" to FieldValue.increment(proportionalPoints.toLong()),
                        "pontuacaoSemanal" to FieldValue.increment(proportionalPoints.toLong()),
                        "totalWorkoutsCompleted" to FieldValue.increment(1L),
                        "totalMinutesTrained" to FieldValue.increment(proportionalMinutes.toLong()),
                        "currentStreakDays" to realStreak.toLong(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    when (difficulty) {
                        DifficultyLevel.BEGINNER -> userUpdates["treinosIniciante"] = FieldValue.increment(1L)
                        DifficultyLevel.INTERMEDIATE -> userUpdates["treinosIntermedio"] = FieldValue.increment(1L)
                        DifficultyLevel.ADVANCED -> userUpdates["treinosAvancado"] = FieldValue.increment(1L)
                    }
                    if (isFromAiCoach) {
                        userUpdates["missoesIaConcluidas"] = FieldValue.increment(1L)
                        userUpdates["missoesSeguidasSemRecusar"] = FieldValue.increment(1L)
                    }
                    if (isRecoveryWorkout) {
                        userUpdates["treinosRecuperacaoConcluidos"] = FieldValue.increment(1L)
                    }
                    if (newMaxSession > previousUser.maiorSessaoMinutos) {
                        userUpdates["maiorSessaoMinutos"] = newMaxSession.toLong()
                    }
                    db.collection("users").document(uid)
                        .update(userUpdates)
                        .await()
                } catch (e: CancellationException) {
                    // Reverter estado otimista se cancelado antes de concluir
                    _history.value = previousHistory
                    _currentUser.value = previousUser
                    _allUsers.value = previousAllUsers
                    _leaderboard.value = previousLeaderboard
                    throw e
                } catch (e: Exception) {
                    _history.value = previousHistory
                    _currentUser.value = previousUser
                    _allUsers.value = previousAllUsers
                    _leaderboard.value = previousLeaderboard
                    handleFirestoreError(e, OperationType.WRITE, "users/$uid/history/${record.id}")
                    return Result.failure(e)
                }
            }

            onWorkoutCompletedAiNotice(record)
            repositoryScope.launch {
                recordSessionHeartbeat(
                    addAppOpenMinutes = 0,
                    addWorkoutMinutes = proportionalMinutes,
                    addWorkoutsCompleted = 1
                )
            }
            Result.success(Unit)
        } finally {
            isSubmittingWorkout.set(false)
        }
    }

    internal fun recordCompletedWorkout(
        workoutTitle: String,
        durationMinutes: Int,
        exerciseNames: List<String>,
        difficulty: DifficultyLevel,
        ratingStars: Int = 5,
        notes: String = "",
        timestampMillis: Long = System.currentTimeMillis(),
        isFromAiCoach: Boolean = false,
        isRecoveryWorkout: Boolean = false
    ) {
        if (exerciseNames.isEmpty() || durationMinutes <= 0) return

        val isAdmAccount = _currentUser.value.appRole == AppUserRole.ADM || _currentUser.value.isAdmin
        val safeDuration = durationMinutes.coerceIn(1, 600)
        val scoringDay = isScoringDay(timestampMillis, LISBON_TIMEZONE)
        val pointsEarned = if (!isAdmAccount && scoringDay) calculateMissionPoints(safeDuration, difficulty) else 0
        val defaultNote = if (isAdmAccount) {
            "Treino registado pela conta ADM (0 pts no ranking de alunos)."
        } else if (scoringDay) {
            "Missão concluída com boa forma. +$pointsEarned pontos no ranking semanal!"
        } else {
            "Treino livre de fim de semana concluído. 0 pts no ranking (conta apenas Seg–Sex)."
        }
        val record = buildHistoryRecord(
            workoutTitle = workoutTitle,
            durationMinutes = safeDuration,
            exerciseNames = exerciseNames,
            difficulty = difficulty,
            ratingStars = ratingStars,
            notes = notes.ifBlank { defaultNote },
            pointsEarned = pointsEarned,
            timestampMillis = timestampMillis
        )

        val updatedHistory = listOf(record) + _history.value
        _history.value = updatedHistory

        val realStreak = calculateCalendarStreakDays(updatedHistory, timestampMillis)
        val user = _currentUser.value
        val newMaxSession = maxOf(user.maiorSessaoMinutos, safeDuration)
        val begInc = if (difficulty == DifficultyLevel.BEGINNER) 1 else 0
        val intInc = if (difficulty == DifficultyLevel.INTERMEDIATE) 1 else 0
        val advInc = if (difficulty == DifficultyLevel.ADVANCED) 1 else 0
        val aiInc = if (isFromAiCoach) 1 else 0
        val recInc = if (isRecoveryWorkout) 1 else 0

        val updatedUser = user.copy(
            totalWorkoutsCompleted = user.totalWorkoutsCompleted + 1,
            totalMinutesTrained = user.totalMinutesTrained + safeDuration,
            currentStreakDays = realStreak,
            rankingPoints = user.rankingPoints + pointsEarned,
            weeklyPoints = user.weeklyPoints + pointsEarned,
            missoesIaConcluidas = user.missoesIaConcluidas + aiInc,
            treinosIniciante = user.treinosIniciante + begInc,
            treinosIntermedio = user.treinosIntermedio + intInc,
            treinosAvancado = user.treinosAvancado + advInc,
            missoesSeguidasSemRecusar = user.missoesSeguidasSemRecusar + aiInc,
            treinosRecuperacaoConcluidos = user.treinosRecuperacaoConcluidos + recInc,
            maiorSessaoMinutos = newMaxSession
        )
        CaliformPreferences.saveLastWorkoutTimestamp(context, timestampMillis)
        _currentUser.value = updatedUser
        _allUsers.value = _allUsers.value.map { if (it.id == updatedUser.id) updatedUser else it }
        _leaderboard.value = buildLeaderboard(
            users = _allUsers.value,
            currentUid = updatedUser.id,
            anonymousAthleteLabel = currentStrings.value.anonymousAthleteLabel
        )

        onWorkoutCompletedAiNotice(record)

        if (!useCloudSync) return
        val uid = getAuth().currentUser?.uid ?: return
        repositoryScope.launch {
            val db = getDb()
            try {
                val historyPayload = mapOf(
                    "workoutTitle" to record.workoutTitle,
                    "dateFormatted" to record.dateFormatted.take(40),
                    "durationMinutes" to safeDuration.toLong(),
                    "completedExerciseNames" to record.completedExerciseNames,
                    "difficulty" to difficulty.name,
                    "ratingStars" to record.ratingStars.toLong(),
                    "notes" to record.notes,
                    "pointsEarned" to pointsEarned.toLong(),
                    "timestampMillis" to timestampMillis,
                    "createdAt" to FieldValue.serverTimestamp()
                )
                db.collection("users").document(uid)
                    .collection("history").document(record.id)
                    .set(historyPayload)
                    .await()

                // Atualização direta no documento do utilizador com FieldValue.increment
                val userUpdates = mutableMapOf<String, Any>(
                    "pontuacao" to FieldValue.increment(pointsEarned.toLong()),
                    "pontuacaoSemanal" to FieldValue.increment(pointsEarned.toLong()),
                    "totalWorkoutsCompleted" to FieldValue.increment(1L),
                    "totalMinutesTrained" to FieldValue.increment(safeDuration.toLong()),
                    "currentStreakDays" to realStreak.toLong(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                when (difficulty) {
                    DifficultyLevel.BEGINNER -> userUpdates["treinosIniciante"] = FieldValue.increment(1L)
                    DifficultyLevel.INTERMEDIATE -> userUpdates["treinosIntermedio"] = FieldValue.increment(1L)
                    DifficultyLevel.ADVANCED -> userUpdates["treinosAvancado"] = FieldValue.increment(1L)
                }
                if (isFromAiCoach) {
                    userUpdates["missoesIaConcluidas"] = FieldValue.increment(1L)
                    userUpdates["missoesSeguidasSemRecusar"] = FieldValue.increment(1L)
                }
                if (isRecoveryWorkout) {
                    userUpdates["treinosRecuperacaoConcluidos"] = FieldValue.increment(1L)
                }
                if (newMaxSession > user.maiorSessaoMinutos) {
                    userUpdates["maiorSessaoMinutos"] = newMaxSession.toLong()
                }
                db.collection("users").document(uid)
                    .update(userUpdates)
                    .await()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.WRITE, "users/$uid/history/${record.id}")
            }
        }
    }

    private fun buildHistoryRecord(
        workoutTitle: String,
        durationMinutes: Int,
        exerciseNames: List<String>,
        difficulty: DifficultyLevel,
        ratingStars: Int,
        notes: String,
        pointsEarned: Int,
        timestampMillis: Long
    ): HistoryRecord {
        val lang = currentLanguage.value
        val strings = currentStrings.value
        val locale = lang.javaLocale()
        val recordDate = Date(timestampMillis)
        val userTimeZone = activeUserTimeZone()
        val cal = Calendar.getInstance(userTimeZone).apply { timeInMillis = timestampMillis }
        val dayAbbrev = when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> strings.weekDays.getOrElse(0) { "Seg" }
            Calendar.TUESDAY -> strings.weekDays.getOrElse(1) { "Ter" }
            Calendar.WEDNESDAY -> strings.weekDays.getOrElse(2) { "Qua" }
            Calendar.THURSDAY -> strings.weekDays.getOrElse(3) { "Qui" }
            Calendar.FRIDAY -> strings.weekDays.getOrElse(4) { "Sex" }
            Calendar.SATURDAY -> strings.weekDays.getOrElse(5) { "Sáb" }
            Calendar.SUNDAY -> strings.weekDays.getOrElse(6) { "Dom" }
            else -> ""
        }
        val (datePart, hourPart) = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val zoneId = TimezoneGeoResolver.toZoneId(userTimeZone.id)
            val zoned = Instant.ofEpochMilli(timestampMillis).atZone(zoneId)
            val dFmt = DateTimeFormatter.ofPattern("dd/MM", locale)
            val hFmt = DateTimeFormatter.ofPattern("HH:mm", locale)
            zoned.format(dFmt) to zoned.format(hFmt)
        } else {
            SimpleDateFormat("dd/MM", locale).apply { timeZone = userTimeZone }.format(recordDate) to
                SimpleDateFormat("HH:mm", locale).apply { timeZone = userTimeZone }.format(recordDate)
        }
        val dateStr = "$dayAbbrev, $datePart • $hourPart"
        val safeDuration = durationMinutes.coerceIn(1, 600)
        val safeRating = ratingStars.coerceIn(1, 5)
        val safeTitle = workoutTitle.trim().ifBlank { strings.parkSubtitle }.take(120)
        val safeNotes = notes.trim().take(500)
        val safeExercises = exerciseNames.take(50)
        val recordId = "hist_" + UUID.randomUUID().toString().replace("-", "").take(12)

        return HistoryRecord(
            id = recordId,
            workoutTitle = safeTitle,
            dateFormatted = dateStr,
            durationMinutes = safeDuration,
            completedExerciseNames = safeExercises,
            difficulty = difficulty,
            ratingStars = safeRating,
            notes = safeNotes,
            pointsEarned = pointsEarned,
            timestampMillis = timestampMillis
        )
    }

    private fun calculateCalendarStreakDays(history: List<HistoryRecord>, referenceMillis: Long): Int {
        return computeCalendarStreakDays(history, referenceMillis, activeUserTimeZone())
    }

    fun clearHistory() {
        _history.value = emptyList()
        initAiChatMemory()
        if (!useCloudSync) return
        val uid = getAuth().currentUser?.uid ?: return
        repositoryScope.launch {
            val db = getDb()
            try {
                val snap = db.collection("users").document(uid)
                    .collection("history")
                    .get()
                    .await()
                if (!snap.isEmpty) {
                    val batch = db.batch()
                    snap.documents.forEach { doc -> batch.delete(doc.reference) }
                    batch.commit().await()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.DELETE, "users/$uid/history")
            }
        }
    }

    // ================= IA CHAT COM MEMÓRIA DE CONTA E HISTÓRICO =================

    fun initAiChatMemory() {
        val user = _currentUser.value
        val lang = currentLanguage.value
        val s = currentStrings.value
        val recentHistory = _history.value.firstOrNull()
        val timeNow = SimpleDateFormat("HH:mm", lang.javaLocale()).format(Date())

        val greetingText: String
        val recommendedWorkout: Workout

        if (recentHistory != null) {
            val exSummary = recentHistory.completedExerciseNames.take(3).joinToString(", ")
            greetingText = s.aiIntroWithHistoryFmt
                .replace("{name}", user.name)
                .replace("{workout}", recentHistory.workoutTitle)
                .replace("{mins}", recentHistory.durationMinutes.toString())
                .replace("{exercises}", exSummary)

            recommendedWorkout = createAdaptiveMission(
                title = s.aiRecommendedBalanceTitle,
                subtitle = s.aiRecommendedBalanceSub,
                targetDuration = 15,
                preferredLevel = if (recentHistory.difficulty == DifficultyLevel.ADVANCED) DifficultyLevel.INTERMEDIATE else recentHistory.difficulty,
                focusArea = if (recentHistory.workoutTitle.contains("Superiores", ignoreCase = true)) BodyArea.CORE else BodyArea.UPPER_BODY
            )
        } else {
            greetingText = s.aiIntroFreshFmt
                .replace("{name}", user.name)
                .replace("{level}", user.studentLevel)

            recommendedWorkout = createAdaptiveMission(
                title = s.aiStarterTitle,
                subtitle = s.aiStarterSub,
                targetDuration = 15,
                preferredLevel = DifficultyLevel.BEGINNER,
                focusArea = BodyArea.UPPER_BODY
            )
        }

        _chatMessages.value = listOf(
            ChatMessage(
                id = "ai_msg_intro",
                isFromAi = true,
                text = greetingText,
                timestamp = timeNow,
                recommendedWorkout = recommendedWorkout,
                missionStatus = MissionStatus.PENDING
            )
        )
    }

    fun sendUserChatMessage(userText: String) {
        if (userText.isBlank()) return
        val lang = currentLanguage.value
        val timeNow = SimpleDateFormat("HH:mm", lang.javaLocale()).format(Date())
        val userMsg = ChatMessage(
            id = "msg_" + UUID.randomUUID().toString().take(6),
            isFromAi = false,
            text = userText,
            timestamp = timeNow
        )

        val historyAfterUser = _chatMessages.value + userMsg
        _chatMessages.value = historyAfterUser
        _isAiTyping.value = true

        repositoryScope.launch {
            try {
                UserCoachAiService.streamCoachResponse(
                    userMessage = userText,
                    currentUser = _currentUser.value,
                    historyList = _history.value,
                    chatHistory = historyAfterUser,
                    language = lang,
                    allowCloudModel = useCloudSync
                ).collect { streamedMsg ->
                    _isAiTyping.value = false
                    val currentList = _chatMessages.value
                    val idx = currentList.indexOfFirst { it.id == streamedMsg.id }
                    _chatMessages.value = if (idx >= 0) {
                        currentList.toMutableList().apply { set(idx, streamedMsg) }
                    } else {
                        currentList + streamedMsg
                    }
                }
            } finally {
                _isAiTyping.value = false
            }
        }
    }

    fun acceptMission(messageId: String): Workout? {
        var chosenWorkout: Workout? = null
        val updated = _chatMessages.value.map { msg ->
            if (msg.id == messageId && msg.recommendedWorkout != null) {
                chosenWorkout = msg.recommendedWorkout
                msg.copy(missionStatus = MissionStatus.ACCEPTED)
            } else msg
        }
        _chatMessages.value = updated

        chosenWorkout?.let { chosen ->
            val lang = currentLanguage.value
            val s = currentStrings.value
            val timeNow = SimpleDateFormat("HH:mm", lang.javaLocale()).format(Date())
            val confirmText = s.aiAcceptConfirmFmt.replace("{title}", chosen.title)
            val confirmMsg = ChatMessage(
                id = "ai_msg_" + UUID.randomUUID().toString().take(6),
                isFromAi = true,
                text = confirmText,
                timestamp = timeNow
            )
            _chatMessages.value = _chatMessages.value + confirmMsg
        }
        return chosenWorkout
    }

    fun rejectMission(messageId: String) {
        val updated = _chatMessages.value.map { msg ->
            if (msg.id == messageId) {
                msg.copy(missionStatus = MissionStatus.REJECTED)
            } else msg
        }
        _chatMessages.value = updated

        // Recusar uma missão reinicia o contador de missões seguidas sem recusar (Foco Total)
        if (_currentUser.value.missoesSeguidasSemRecusar != 0) {
            _currentUser.value = _currentUser.value.copy(missoesSeguidasSemRecusar = 0)
            if (useCloudSync) {
                val uid = runCatching { getAuth().currentUser?.uid }.getOrNull()
                if (!uid.isNullOrBlank()) {
                    repositoryScope.launch {
                        runCatching {
                            getDb().collection("users").document(uid).update(
                                mapOf(
                                    "missoesSeguidasSemRecusar" to 0L,
                                    "updatedAt" to FieldValue.serverTimestamp()
                                )
                            ).await()
                        }
                    }
                }
            }
        }

        val lang = currentLanguage.value
        val s = currentStrings.value
        val timeNow = SimpleDateFormat("HH:mm", lang.javaLocale()).format(Date())
        val alternativeWorkout = createAdaptiveMission(
            title = s.aiAltMissionTitle,
            subtitle = s.aiAltMissionSub,
            targetDuration = 5,
            preferredLevel = DifficultyLevel.BEGINNER,
            focusArea = BodyArea.CORE
        )

        val rejectionFeedback = ChatMessage(
            id = "ai_msg_" + UUID.randomUUID().toString().take(6),
            isFromAi = true,
            text = s.aiRejectMsg,
            timestamp = timeNow,
            recommendedWorkout = alternativeWorkout,
            missionStatus = MissionStatus.PENDING
        )
        _chatMessages.value = _chatMessages.value + rejectionFeedback
    }

    // ================= CONTACTOS, AMIZADE E CHAT EM TEMPO REAL (FASE 18) =================

    private fun recomputeUnreadSocialCount(list: List<FriendContact>) {
        _unreadSocialCount.value = list.sumOf { friend ->
            when (friend.status) {
                FriendshipStatus.PENDING_RECEIVED -> 1
                FriendshipStatus.ACCEPTED -> friend.unreadCount.coerceAtLeast(0)
                FriendshipStatus.PENDING_SENT -> 0
            }
        }
    }

    suspend fun searchAthleteByEmail(rawEmail: String): Result<EmailSearchResult?> {
        val cleanEmail = rawEmail.trim().lowercase(Locale.ROOT)
        if (cleanEmail.isBlank() || !cleanEmail.contains("@") || !cleanEmail.contains(".")) {
            return Result.failure(IllegalArgumentException("INVALID_EMAIL"))
        }
        val myEmail = privateEmailCache.ifBlank { _currentUser.value.email }.trim().lowercase(Locale.ROOT)
        if (myEmail.isNotBlank() && cleanEmail == myEmail) {
            return Result.failure(IllegalArgumentException("SELF_EMAIL"))
        }

        if (!useCloudSync) {
            val foundLocal = _allUsers.value.firstOrNull { it.email.equals(cleanEmail, ignoreCase = true) }
            return if (foundLocal == null) {
                Result.success(null)
            } else if (foundLocal.id == _currentUser.value.id) {
                Result.failure(IllegalArgumentException("SELF_EMAIL"))
            } else {
                Result.success(EmailSearchResult(uid = foundLocal.id, nome = foundLocal.name, email = cleanEmail))
            }
        }

        val myUid = runCatching { getAuth().currentUser?.uid }.getOrNull()
            ?: return Result.failure(IllegalStateException("Sessão expirada."))

        return try {
            val key = encodeEmailIndexKey(cleanEmail)
            val snap = getDb().collection("email_index").document(key).get().await()
            if (!snap.exists()) {
                Result.success(null)
            } else {
                val targetUid = snap.getString("uid").orEmpty()
                if (targetUid.isBlank()) {
                    Result.success(null)
                } else if (targetUid == myUid) {
                    Result.failure(IllegalArgumentException("SELF_EMAIL"))
                } else {
                    val liveName = _allUsers.value.find { it.id == targetUid }?.name
                        ?: snap.getString("nome").orEmpty().ifBlank { "Atleta CaliForm" }
                    Result.success(EmailSearchResult(uid = targetUid, nome = liveName, email = cleanEmail))
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, "email_index")
            Result.failure(e)
        }
    }

    suspend fun sendFriendRequest(
        targetUid: String,
        targetName: String,
        targetFotoBase64: String = ""
    ): Result<Unit> {
        val me = _currentUser.value
        val myUid = if (useCloudSync) {
            runCatching { getAuth().currentUser?.uid }.getOrNull()
                ?: return Result.failure(IllegalStateException("Sessão expirada."))
        } else {
            me.id
        }
        if (targetUid.isBlank() || targetUid == myUid) {
            return Result.failure(IllegalArgumentException("Utilizador inválido."))
        }
        val resolvedTargetName = targetName.trim().ifBlank { "Atleta CaliForm" }.take(60)
        val resolvedTargetPhoto = targetFotoBase64.take(ProfileImageUtils.MAX_BASE64_LENGTH)

        if (!useCloudSync) {
            val next = _friends.value.filterNot { it.friendUid == targetUid } + FriendContact(
                friendUid = targetUid,
                friendName = resolvedTargetName,
                friendFotoBase64 = resolvedTargetPhoto,
                status = FriendshipStatus.PENDING_SENT
            )
            _friends.value = next
            recomputeUnreadSocialCount(next)
            return Result.success(Unit)
        }

        val db = getDb()
        return try {
            val batch = db.batch()
            val myRef = db.collection("users").document(myUid).collection("friends").document(targetUid)
            val peerRef = db.collection("users").document(targetUid).collection("friends").document(myUid)

            batch.set(
                myRef,
                mapOf(
                    "friendUid" to targetUid,
                    "friendName" to resolvedTargetName,
                    "friendFotoBase64" to resolvedTargetPhoto,
                    "status" to FriendshipStatus.PENDING_SENT.rawValue,
                    "lastMessage" to "",
                    "lastMessageTimestampMillis" to 0L,
                    "unreadCount" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                peerRef,
                mapOf(
                    "friendUid" to myUid,
                    "friendName" to me.name.ifBlank { "Atleta CaliForm" }.take(60),
                    "friendFotoBase64" to me.fotoBase64.take(ProfileImageUtils.MAX_BASE64_LENGTH),
                    "status" to FriendshipStatus.PENDING_RECEIVED.rawValue,
                    "lastMessage" to "",
                    "lastMessageTimestampMillis" to 0L,
                    "unreadCount" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/$myUid/friends/$targetUid")
            Result.failure(e)
        }
    }

    suspend fun acceptFriendRequest(friendUid: String): Result<Unit> {
        val me = _currentUser.value
        val myUid = if (useCloudSync) {
            runCatching { getAuth().currentUser?.uid }.getOrNull()
                ?: return Result.failure(IllegalStateException("Sessão expirada."))
        } else {
            me.id
        }
        if (friendUid.isBlank() || friendUid == myUid) {
            return Result.failure(IllegalArgumentException("Utilizador inválido."))
        }

        if (!useCloudSync) {
            val next = _friends.value.map {
                if (it.friendUid == friendUid) it.copy(status = FriendshipStatus.ACCEPTED) else it
            }
            _friends.value = next
            recomputeUnreadSocialCount(next)
            _currentUser.value = me.copy(totalAmigos = next.count { it.status == FriendshipStatus.ACCEPTED })
            return Result.success(Unit)
        }

        val db = getDb()
        val chatId = buildChatId(myUid, friendUid)
        val participants = listOf(myUid, friendUid).sorted()

        return try {
            val myFriendRef = db.collection("users").document(myUid).collection("friends").document(friendUid)
            val peerFriendRef = db.collection("users").document(friendUid).collection("friends").document(myUid)
            val chatRef = db.collection("chats").document(chatId)

            val chatExists = runCatching { chatRef.get().await().exists() }.getOrDefault(false)
            val batch = db.batch()
            batch.update(
                myFriendRef,
                mapOf(
                    "status" to FriendshipStatus.ACCEPTED.rawValue,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                peerFriendRef,
                mapOf(
                    "status" to FriendshipStatus.ACCEPTED.rawValue,
                    "friendName" to me.name.ifBlank { "Atleta CaliForm" }.take(60),
                    "friendFotoBase64" to me.fotoBase64.take(ProfileImageUtils.MAX_BASE64_LENGTH),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            if (!chatExists) {
                batch.set(
                    chatRef,
                    mapOf(
                        "participantUids" to participants,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/$myUid/friends/$friendUid")
            Result.failure(e)
        }
    }

    suspend fun declineFriendRequest(friendUid: String): Result<Unit> {
        return removeFriend(friendUid)
    }

    suspend fun removeFriend(friendUid: String): Result<Unit> {
        val me = _currentUser.value
        val myUid = if (useCloudSync) {
            runCatching { getAuth().currentUser?.uid }.getOrNull()
                ?: return Result.failure(IllegalStateException("Sessão expirada."))
        } else {
            me.id
        }
        if (friendUid.isBlank()) return Result.success(Unit)

        if (!useCloudSync) {
            val next = _friends.value.filterNot { it.friendUid == friendUid }
            _friends.value = next
            recomputeUnreadSocialCount(next)
            _currentUser.value = me.copy(totalAmigos = next.count { it.status == FriendshipStatus.ACCEPTED })
            return Result.success(Unit)
        }

        val db = getDb()
        return try {
            val myFriendRef = db.collection("users").document(myUid).collection("friends").document(friendUid)
            val peerFriendRef = db.collection("users").document(friendUid).collection("friends").document(myUid)
            runCatching { myFriendRef.delete().await() }
            runCatching { peerFriendRef.delete().await() }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "users/$myUid/friends/$friendUid")
            Result.failure(e)
        }
    }

    fun startDirectChatListener(friendUid: String) {
        stopDirectChatListener()
        if (friendUid.isBlank()) return
        activeChatFriendUid = friendUid

        if (!useCloudSync) return
        val myUid = runCatching { getAuth().currentUser?.uid }.getOrNull() ?: return
        val db = getDb()
        val chatId = buildChatId(myUid, friendUid)

        val job = SupervisorJob()
        directChatListenerJob = job
        val scope = CoroutineScope(Dispatchers.Main + job)

        // Limpar contador de não lidas ao abrir a conversa
        scope.launch {
            runCatching {
                db.collection("users").document(myUid)
                    .collection("friends").document(friendUid)
                    .update(
                        mapOf(
                            "unreadCount" to 0L,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    .await()
            }
        }

        db.collection("chats").document(chatId)
            .collection("messages")
            .orderBy("timestampMillis", Query.Direction.ASCENDING)
            .limitToLast(200)
            .snapshots(MetadataChanges.INCLUDE)
            .onEach { snap ->
                val list = snap.documents.mapNotNull { doc ->
                    val text = doc.getString("text") ?: return@mapNotNull null
                    DirectChatMessage(
                        id = doc.id,
                        senderUid = doc.getString("senderUid").orEmpty(),
                        recipientUid = doc.getString("recipientUid").orEmpty(),
                        text = text,
                        timestampMillis = doc.getLong("timestampMillis") ?: 0L,
                        edited = doc.getBoolean("edited") ?: false,
                        editedAtMillis = doc.getLong("editedAtMillis") ?: 0L
                    )
                }
                _activeChatMessages.value = list
            }
            .catch { e ->
                if (e is CancellationException) throw e
                handleFirestoreError(e as? Exception ?: Exception(e), OperationType.LIST, "chats/$chatId/messages")
            }
            .launchIn(scope)
    }

    fun stopDirectChatListener() {
        directChatListenerJob?.cancel()
        directChatListenerJob = null
        activeChatFriendUid = null
        _activeChatMessages.value = emptyList()
    }

    suspend fun sendDirectChatMessage(friendUid: String, rawText: String): Result<Unit> {
        if (_currentUser.value.banido) {
            return Result.failure(IllegalStateException(currentStrings.value.bannedScreenTitle))
        }
        if (systemControlState.value.chatsBloqueados) {
            return Result.failure(IllegalStateException(currentStrings.value.chatLockedBannerTitle))
        }
        val cleanText = rawText.trim().take(1000)
        if (cleanText.isBlank()) return Result.success(Unit)
        val friendship = _friends.value.find { it.friendUid == friendUid }
        if (friendship == null || friendship.status != FriendshipStatus.ACCEPTED) {
            return Result.failure(IllegalStateException(currentStrings.value.chatFriendsOnlyNotice))
        }

        val now = System.currentTimeMillis()
        val me = _currentUser.value
        val myUid = if (useCloudSync) {
            runCatching { getAuth().currentUser?.uid }.getOrNull()
                ?: return Result.failure(IllegalStateException("Sessão expirada."))
        } else {
            me.id
        }
        val msgId = "dmsg_" + UUID.randomUUID().toString().replace("-", "").take(16)

        if (!useCloudSync) {
            val newMsg = DirectChatMessage(
                id = msgId,
                senderUid = myUid,
                recipientUid = friendUid,
                text = cleanText,
                timestampMillis = now
            )
            _activeChatMessages.value = _activeChatMessages.value + newMsg
            _currentUser.value = me.copy(mensagensEnviadas = me.mensagensEnviadas + 1)
            _friends.value = _friends.value.map {
                if (it.friendUid == friendUid) {
                    it.copy(lastMessage = cleanText, lastMessageTimestampMillis = now, unreadCount = 0)
                } else it
            }
            return Result.success(Unit)
        }

        val db = getDb()
        val chatId = buildChatId(myUid, friendUid)
        val participants = listOf(myUid, friendUid).sorted()

        return try {
            val chatRef = db.collection("chats").document(chatId)
            val chatSnap = runCatching { chatRef.get().await() }.getOrNull()
            if (chatSnap == null || !chatSnap.exists()) {
                chatRef.set(
                    mapOf(
                        "participantUids" to participants,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            val batch = db.batch()
            val msgRef = chatRef.collection("messages").document(msgId)
            val myFriendRef = db.collection("users").document(myUid).collection("friends").document(friendUid)
            val peerFriendRef = db.collection("users").document(friendUid).collection("friends").document(myUid)
            val myUserRef = db.collection("users").document(myUid)

            batch.set(
                msgRef,
                mapOf(
                    "senderUid" to myUid,
                    "recipientUid" to friendUid,
                    "text" to cleanText,
                    "timestampMillis" to now,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                myFriendRef,
                mapOf(
                    "lastMessage" to cleanText.take(200),
                    "lastMessageTimestampMillis" to now,
                    "unreadCount" to 0L,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                peerFriendRef,
                mapOf(
                    "lastMessage" to cleanText.take(200),
                    "lastMessageTimestampMillis" to now,
                    "unreadCount" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                myUserRef,
                mapOf(
                    "mensagensEnviadas" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            _currentUser.value = _currentUser.value.copy(mensagensEnviadas = _currentUser.value.mensagensEnviadas + 1)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "chats/$chatId/messages/$msgId")
            Result.failure(e)
        }
    }

    suspend fun editDirectChatMessage(
        friendUid: String,
        messageId: String,
        rawNewText: String
    ): Result<Unit> {
        if (_currentUser.value.banido) {
            return Result.failure(IllegalStateException(currentStrings.value.bannedScreenTitle))
        }
        if (systemControlState.value.chatsBloqueados) {
            return Result.failure(IllegalStateException(currentStrings.value.chatLockedBannerTitle))
        }
        val cleanText = rawNewText.trim().take(1000)
        if (cleanText.isBlank()) {
            return Result.failure(IllegalArgumentException("Mensagem vazia."))
        }
        val friendship = _friends.value.find { it.friendUid == friendUid }
        if (friendship == null || friendship.status != FriendshipStatus.ACCEPTED) {
            return Result.failure(IllegalStateException(currentStrings.value.chatFriendsOnlyNotice))
        }
        val me = _currentUser.value
        val myUid = if (useCloudSync) {
            runCatching { getAuth().currentUser?.uid }.getOrNull()
                ?: return Result.failure(IllegalStateException("Sessão expirada."))
        } else {
            me.id
        }
        val target = _activeChatMessages.value.find { it.id == messageId }
        if (!useCloudSync && target == null) {
            return Result.failure(IllegalStateException("Mensagem não encontrada."))
        }
        if (target != null && target.senderUid != myUid) {
            return Result.failure(IllegalAccessException("Sem permissão para editar esta mensagem."))
        }

        val now = System.currentTimeMillis()
        if (target != null && !ChatMessageOptions.canEditMessage(target.timestampMillis, now)) {
            return Result.failure(IllegalStateException(currentStrings.value.chatEditWindowExpired))
        }
        val isLatest = _activeChatMessages.value.lastOrNull()?.id == messageId

        if (!useCloudSync) {
            _activeChatMessages.value = _activeChatMessages.value.map { msg ->
                if (msg.id == messageId) msg.copy(text = cleanText, edited = true, editedAtMillis = now) else msg
            }
            if (isLatest) {
                _friends.value = _friends.value.map {
                    if (it.friendUid == friendUid) it.copy(lastMessage = cleanText.take(200)) else it
                }
            }
            return Result.success(Unit)
        }

        val db = getDb()
        val chatId = buildChatId(myUid, friendUid)
        return try {
            val msgRef = db.collection("chats").document(chatId)
                .collection("messages").document(messageId)
            if (target == null) {
                val msgSnap = msgRef.get().await()
                val senderUid = msgSnap.getString("senderUid").orEmpty()
                if (senderUid != myUid) {
                    return Result.failure(IllegalAccessException("Sem permissão para editar esta mensagem."))
                }
                val sentAtMillis = msgSnap.getTimestamp("createdAt")?.toDate()?.time
                    ?: msgSnap.getLong("timestampMillis")
                    ?: 0L
                if (!ChatMessageOptions.canEditMessage(sentAtMillis, now)) {
                    return Result.failure(IllegalStateException(currentStrings.value.chatEditWindowExpired))
                }
            }
            val batch = db.batch()
            batch.update(
                msgRef,
                mapOf(
                    "text" to cleanText,
                    "edited" to true,
                    "editedAt" to FieldValue.serverTimestamp(),
                    "editedAtMillis" to now
                )
            )
            if (isLatest) {
                val myFriendRef = db.collection("users").document(myUid).collection("friends").document(friendUid)
                val peerFriendRef = db.collection("users").document(friendUid).collection("friends").document(myUid)
                batch.update(
                    myFriendRef,
                    mapOf(
                        "lastMessage" to cleanText.take(200),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.update(
                    peerFriendRef,
                    mapOf(
                        "lastMessage" to cleanText.take(200),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "chats/$chatId/messages/$messageId")
            Result.failure(e)
        }
    }

    suspend fun deleteDirectChatMessage(
        friendUid: String,
        messageId: String
    ): Result<Unit> {
        val friendship = _friends.value.find { it.friendUid == friendUid }
        if (friendship == null || friendship.status != FriendshipStatus.ACCEPTED) {
            return Result.failure(IllegalStateException(currentStrings.value.chatFriendsOnlyNotice))
        }
        val me = _currentUser.value
        val myUid = if (useCloudSync) {
            runCatching { getAuth().currentUser?.uid }.getOrNull()
                ?: return Result.failure(IllegalStateException("Sessão expirada."))
        } else {
            me.id
        }
        val currentMsgs = _activeChatMessages.value
        val target = currentMsgs.find { it.id == messageId }
        if (!useCloudSync && target == null) {
            return Result.failure(IllegalStateException("Mensagem não encontrada."))
        }
        if (target != null && target.senderUid != myUid) {
            return Result.failure(IllegalAccessException("Sem permissão para apagar esta mensagem."))
        }

        val now = System.currentTimeMillis()
        if (target != null && !ChatMessageOptions.canDeleteMessage(target.timestampMillis, now)) {
            return Result.failure(IllegalStateException(currentStrings.value.chatDeleteWindowExpired))
        }

        val wasLatest = currentMsgs.lastOrNull()?.id == messageId
        val remaining = currentMsgs.filterNot { it.id == messageId }
        val newLatest = remaining.lastOrNull()
        val newLastText = newLatest?.text?.take(200).orEmpty()
        val newLastTs = newLatest?.timestampMillis ?: 0L

        if (!useCloudSync) {
            _activeChatMessages.value = remaining
            if (wasLatest) {
                _friends.value = _friends.value.map {
                    if (it.friendUid == friendUid) {
                        it.copy(lastMessage = newLastText, lastMessageTimestampMillis = newLastTs)
                    } else it
                }
            }
            return Result.success(Unit)
        }

        val db = getDb()
        val chatId = buildChatId(myUid, friendUid)
        return try {
            val msgRef = db.collection("chats").document(chatId)
                .collection("messages").document(messageId)
            if (target == null) {
                val msgSnap = msgRef.get().await()
                val senderUid = msgSnap.getString("senderUid").orEmpty()
                if (senderUid != myUid) {
                    return Result.failure(IllegalAccessException("Sem permissão para apagar esta mensagem."))
                }
                val sentAtMillis = msgSnap.getTimestamp("createdAt")?.toDate()?.time
                    ?: msgSnap.getLong("timestampMillis")
                    ?: 0L
                if (!ChatMessageOptions.canDeleteMessage(sentAtMillis, now)) {
                    return Result.failure(IllegalStateException(currentStrings.value.chatDeleteWindowExpired))
                }
            }
            val batch = db.batch()
            batch.delete(msgRef)
            if (wasLatest) {
                val myFriendRef = db.collection("users").document(myUid).collection("friends").document(friendUid)
                val peerFriendRef = db.collection("users").document(friendUid).collection("friends").document(myUid)
                batch.update(
                    myFriendRef,
                    mapOf(
                        "lastMessage" to newLastText,
                        "lastMessageTimestampMillis" to newLastTs,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.update(
                    peerFriendRef,
                    mapOf(
                        "lastMessage" to newLastText,
                        "lastMessageTimestampMillis" to newLastTs,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "chats/$chatId/messages/$messageId")
            Result.failure(e)
        }
    }

    private fun onWorkoutCompletedAiNotice(record: HistoryRecord) {
        val lang = currentLanguage.value
        val s = currentStrings.value
        val timeNow = SimpleDateFormat("HH:mm", lang.javaLocale()).format(Date())
        val noticeText = s.aiWorkoutDoneNoticeFmt
            .replace("{title}", record.workoutTitle)
            .replace("{mins}", record.durationMinutes.toString())
            .replace("{pts}", record.pointsEarned.toString())
        val notice = ChatMessage(
            id = "ai_msg_" + UUID.randomUUID().toString().take(6),
            isFromAi = true,
            text = noticeText,
            timestamp = timeNow
        )
        _chatMessages.value = _chatMessages.value + notice
    }

    private fun createAdaptiveMission(
        title: String,
        subtitle: String,
        targetDuration: Int,
        preferredLevel: DifficultyLevel,
        focusArea: BodyArea
    ): Workout {
        val user = _currentUser.value
        val allowedEquip = CaliformAiBrain.allowedEquipmentFromUser(user)
        val allEx = CalisthenicsData.exercises
        val safeEx = allEx.filter { ex ->
            ex.equipmentNeeded.any { it in allowedEquip } &&
                CaliformAiBrain.isExerciseSafeForLimitation(ex, user.limitacaoFisica)
        }.ifEmpty { allEx }
        val filtered = safeEx.filter { it.bodyArea == focusArea || it.difficulty == preferredLevel }
        val pool = if (filtered.size >= 3) filtered else safeEx
        val count = if (targetDuration <= 5) 3 else 4
        val chosen = pool.shuffled().take(count)

        val durationCat = when {
            targetDuration <= 5 -> DurationCategory.FIVE_MIN
            targetDuration <= 15 -> DurationCategory.FIFTEEN_MIN
            targetDuration <= 30 -> DurationCategory.THIRTY_MIN
            targetDuration <= 60 -> DurationCategory.SIXTY_MIN
            else -> DurationCategory.TWO_HOURS
        }

        val neededEquip = chosen.flatMap { it.equipmentNeeded }.distinct()
        val adaptiveDesc = currentStrings.value.aiAdaptiveWorkoutDesc

        return Workout(
            id = "mission_" + UUID.randomUUID().toString().take(6),
            title = title,
            subtitle = subtitle,
            durationCategory = durationCat,
            durationMinutes = targetDuration,
            difficulty = preferredLevel,
            bodyArea = focusArea,
            equipmentNeeded = neededEquip.ifEmpty { listOf(Equipment.SOLO) },
            description = adaptiveDesc,
            exerciseIds = chosen.map { it.id },
            rounds = if (targetDuration <= 5) 2 else if (targetDuration <= 30) 3 else 5,
            workSecPerExercise = 40,
            restSecBetweenExercises = 20,
            calorieBurnEstimate = targetDuration * 9,
            isAiGenerated = true
        )
    }

    // ================= PLANIFICADOR MANUAL RÁPIDO =================

    fun generateAiWorkout(
        difficulty: DifficultyLevel,
        durationMinutes: Int,
        selectedEquipment: List<Equipment>,
        focusPrompt: String = ""
    ): Workout {
        val allEx = CalisthenicsData.exercises

        val equipmentSet = selectedEquipment.toSet()
        val matchingExercises = allEx.filter { ex ->
            ex.equipmentNeeded.any { it in equipmentSet }
        }

        val candidatePool = if (matchingExercises.size >= 2) matchingExercises else {
            allEx.filter { ex -> ex.equipmentNeeded.any { it in equipmentSet } || ex.equipmentNeeded.contains(Equipment.SOLO) }
        }

        val sortedByLevel = candidatePool.sortedBy { ex ->
            if (ex.difficulty == difficulty) 0 else 1
        }

        val countNeeded = when {
            durationMinutes <= 5 -> 3
            durationMinutes <= 15 -> 4
            else -> 6
        }

        val chosenExercises = sortedByLevel.take(countNeeded).ifEmpty {
            allEx.take(countNeeded)
        }

        val durationCat = when {
            durationMinutes <= 5 -> DurationCategory.FIVE_MIN
            durationMinutes <= 15 -> DurationCategory.FIFTEEN_MIN
            durationMinutes <= 30 -> DurationCategory.THIRTY_MIN
            durationMinutes <= 60 -> DurationCategory.SIXTY_MIN
            else -> DurationCategory.TWO_HOURS
        }

        val rounds = when {
            durationMinutes <= 5 -> 2
            durationMinutes <= 15 -> 3
            durationMinutes <= 30 -> 4
            durationMinutes <= 60 -> 5
            durationMinutes <= 90 -> 6
            durationMinutes <= 100 -> 7
            else -> 8
        }

        val strings = currentStrings.value
        val equipNames = selectedEquipment.joinToString(", ") { strings.equipmentShortLabel(it) }
        val promptSuffix = if (focusPrompt.isNotBlank()) " • $focusPrompt" else ""

        val aiWorkout = Workout(
            id = "ai_plan_" + UUID.randomUUID().toString().take(6),
            title = strings.aiPlanTitleFmt
                .replace("{mins}", durationMinutes.toString())
                .replace("{equip}", equipNames),
            subtitle = "${strings.aiPlanSub}$promptSuffix",
            durationCategory = durationCat,
            durationMinutes = durationMinutes,
            difficulty = difficulty,
            bodyArea = BodyArea.FULL_BODY_SKILLS,
            equipmentNeeded = selectedEquipment,
            description = strings.aiPlanDescFmt
                .replace("{level}", strings.difficultyLabel(difficulty))
                .replace("{equip}", equipNames),
            exerciseIds = chosenExercises.map { it.id },
            rounds = rounds,
            workSecPerExercise = if (difficulty == DifficultyLevel.BEGINNER) 40 else 45,
            restSecBetweenExercises = if (difficulty == DifficultyLevel.BEGINNER) 25 else 20,
            calorieBurnEstimate = durationMinutes * 9,
            isAiGenerated = true
        )

        _allWorkouts.value = listOf(aiWorkout) + _allWorkouts.value
        return aiWorkout
    }

    fun getExercises(bodyArea: BodyArea?, difficulty: DifficultyLevel?, equipment: Equipment?, searchQuery: String): List<Exercise> {
        return CalisthenicsData.exercises.filter { exercise ->
            val matchesArea = bodyArea == null || exercise.bodyArea == bodyArea
            val matchesDiff = difficulty == null || exercise.difficulty == difficulty
            val matchesEquip = equipment == null || exercise.equipmentNeeded.contains(equipment)
            val matchesSearch = searchQuery.isBlank() ||
                exercise.title.contains(searchQuery, ignoreCase = true) ||
                exercise.subtitle.contains(searchQuery, ignoreCase = true) ||
                exercise.primaryMuscles.any { it.contains(searchQuery, ignoreCase = true) }
            matchesArea && matchesDiff && matchesEquip && matchesSearch
        }
    }

    fun getWorkoutsByLevel(difficulty: DifficultyLevel): List<Workout> {
        return _allWorkouts.value.filter { it.difficulty == difficulty }
    }

    fun getExerciseById(id: String): Exercise? {
        return CalisthenicsData.exercises.find { it.id == id }
    }

    fun getWorkoutById(id: String): Workout? {
        return _allWorkouts.value.find { it.id == id }
    }
}
