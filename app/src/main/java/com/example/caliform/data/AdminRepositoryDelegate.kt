package com.example.caliform.data

import android.content.Context
import com.example.caliform.ai.AdminReportsAiService
import com.example.caliform.ai.AdminReportsContextBuilder
import com.example.caliform.ai.AiResetManager
import com.example.caliform.i18n.AppLanguage
import com.example.caliform.model.AdminAuditLog
import com.example.caliform.model.AdminChatThreadSummary
import com.example.caliform.model.AdminMember
import com.example.caliform.model.AdminReportMessage
import com.example.caliform.model.AdminReportsSnapshot
import com.example.caliform.model.AnalyticsSessionRecord
import com.example.caliform.model.AppUserRole
import com.example.caliform.model.AthleteClass
import com.example.caliform.model.AuthorizedAccount
import com.example.caliform.model.DayPeriod
import com.example.caliform.model.DenunciaRecord
import com.example.caliform.model.DenunciaStatus
import com.example.caliform.model.DenunciaType
import com.example.caliform.model.DirectChatMessage
import com.example.caliform.model.DifficultyLevel
import com.example.caliform.model.GlobalBroadcast
import com.example.caliform.model.HistoryRecord
import com.example.caliform.model.StudentRank
import com.example.caliform.model.SystemControlState
import com.example.caliform.model.UserDetailedReport
import com.example.caliform.model.UserProfile
import com.example.caliform.notifications.CaliFormNotificationManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.Locale
import java.util.UUID

internal class AdminRepositoryDelegate(
    private val context: Context,
    private val useCloudSync: Boolean,
    private val getDb: () -> FirebaseFirestore,
    private val getAuth: () -> FirebaseAuth,
    private val currentUserFlow: MutableStateFlow<UserProfile>,
    private val allUsersFlow: MutableStateFlow<List<UserProfile>>,
    private val historyFlow: MutableStateFlow<List<com.example.caliform.model.HistoryRecord>>,
    private val leaderboardFlow: MutableStateFlow<List<StudentRank>>,
    private val activeChatMessagesFlow: MutableStateFlow<List<DirectChatMessage>>,
    private val getAnonymousLabel: () -> String,
    private val getCurrentEmail: () -> String,
    private val getCurrentLanguage: () -> AppLanguage = { AppLanguage.PT }
) {
    private val _isCurrentUserAdmin = MutableStateFlow(false)
    val isCurrentUserAdmin: StateFlow<Boolean> = _isCurrentUserAdmin.asStateFlow()

    private val _adminsList = MutableStateFlow<List<AdminMember>>(emptyList())
    val adminsList: StateFlow<List<AdminMember>> = _adminsList.asStateFlow()

    private val _systemControlState = MutableStateFlow(SystemControlState())
    val systemControlState: StateFlow<SystemControlState> = _systemControlState.asStateFlow()

    private val _globalBroadcasts = MutableStateFlow<List<GlobalBroadcast>>(emptyList())
    val globalBroadcasts: StateFlow<List<GlobalBroadcast>> = _globalBroadcasts.asStateFlow()

    private val _adminAuditLogs = MutableStateFlow<List<AdminAuditLog>>(emptyList())
    val adminAuditLogs: StateFlow<List<AdminAuditLog>> = _adminAuditLogs.asStateFlow()

    private val _adminUserEmails = MutableStateFlow<Map<String, String>>(emptyMap())
    val adminUserEmails: StateFlow<Map<String, String>> = _adminUserEmails.asStateFlow()

    private val _adminChatThreads = MutableStateFlow<List<AdminChatThreadSummary>>(emptyList())
    val adminChatThreads: StateFlow<List<AdminChatThreadSummary>> = _adminChatThreads.asStateFlow()

    private val _adminAnalyticsSessions = MutableStateFlow<List<AnalyticsSessionRecord>>(emptyList())

    private val _adminReportsSnapshot = MutableStateFlow(AdminReportsSnapshot())
    val adminReportsSnapshot: StateFlow<AdminReportsSnapshot> = _adminReportsSnapshot.asStateFlow()

    private val _adminReportMessages = MutableStateFlow<List<AdminReportMessage>>(emptyList())
    val adminReportMessages: StateFlow<List<AdminReportMessage>> = _adminReportMessages.asStateFlow()

    private val _isAdminReportAiTyping = MutableStateFlow(false)
    val isAdminReportAiTyping: StateFlow<Boolean> = _isAdminReportAiTyping.asStateFlow()

    private val _denunciasList = MutableStateFlow<List<DenunciaRecord>>(emptyList())
    val denunciasList: StateFlow<List<DenunciaRecord>> = _denunciasList.asStateFlow()

    private val _authorizedAccounts = MutableStateFlow<List<AuthorizedAccount>>(emptyList())
    val authorizedAccounts: StateFlow<List<AuthorizedAccount>> = _authorizedAccounts.asStateFlow()

    private val testUserHistories = mutableMapOf<String, List<HistoryRecord>>()
    private var hasOwnAdminDoc: Boolean = false
    private var adminListenersJob: Job? = null

    companion object {
        const val BOOTSTRAP_ADMIN_EMAIL = "rcf.311010@gmail.com"
        private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

        fun normalizeEmail(raw: String): String = raw.trim().lowercase(Locale.ROOT)

        fun isValidEmailFormat(raw: String): Boolean {
            val clean = normalizeEmail(raw)
            return clean.length in 5..254 && EMAIL_REGEX.matches(clean)
        }

        fun isBootstrapEmail(raw: String?): Boolean =
            raw?.trim()?.equals(BOOTSTRAP_ADMIN_EMAIL, ignoreCase = true) == true
    }

    fun resetState() {
        stopAdminOnlyListeners()
        hasOwnAdminDoc = false
        _isCurrentUserAdmin.value = false
        _adminsList.value = emptyList()
        _systemControlState.value = SystemControlState()
        _globalBroadcasts.value = emptyList()
        _adminAuditLogs.value = emptyList()
        _adminUserEmails.value = emptyMap()
        _adminChatThreads.value = emptyList()
        _adminAnalyticsSessions.value = emptyList()
        _adminReportsSnapshot.value = AdminReportsSnapshot()
        _denunciasList.value = emptyList()
        _authorizedAccounts.value = emptyList()
        _isAdminReportAiTyping.value = false
        AiResetManager.resetAdminReportsSession(context, _adminReportMessages)
    }

    fun recomputeAdminStatus(syncScope: CoroutineScope? = null, uidOverride: String? = null) {
        val user = currentUserFlow.value
        val activeEmail = getCurrentEmail().ifBlank { user.email }
        val activeUid = uidOverride?.ifBlank { null } ?: user.id
        val isLocalAdmin = !useCloudSync && (
            user.isAdmin ||
                user.role.equals("admin", ignoreCase = true) ||
                (activeUid.isNotBlank() && _adminsList.value.any { it.uid == activeUid })
            )
        val nextIsAdmin = hasOwnAdminDoc || isBootstrapEmail(activeEmail) || isLocalAdmin
        val changed = _isCurrentUserAdmin.value != nextIsAdmin
        _isCurrentUserAdmin.value = nextIsAdmin

        if (changed && !nextIsAdmin) {
            _adminAnalyticsSessions.value = emptyList()
            _adminReportsSnapshot.value = AdminReportsSnapshot()
            _denunciasList.value = emptyList()
            _isAdminReportAiTyping.value = false
            AiResetManager.resetAdminReportsSession(context, _adminReportMessages)
        }

        if (useCloudSync && syncScope != null && changed) {
            if (nextIsAdmin) {
                startAdminOnlyListeners(syncScope)
            } else {
                stopAdminOnlyListeners()
            }
        }
    }

    fun startPublicSystemListeners(scope: CoroutineScope, uid: String) {
        val db = getDb()

        // 1. Verificar documento proprio em /admins/{uid}
        db.collection("admins").document(uid)
            .snapshots()
            .onEach { doc ->
                hasOwnAdminDoc = doc.exists()
                recomputeAdminStatus(syncScope = scope, uidOverride = uid)
            }
            .catch { e ->
                if (e is CancellationException) throw e
                hasOwnAdminDoc = false
                recomputeAdminStatus(syncScope = scope, uidOverride = uid)
            }
            .launchIn(scope)

        // 2. Estado global do sistema (/system/config)
        db.collection("system").document("config")
            .snapshots()
            .onEach { doc ->
                if (doc.exists()) {
                    _systemControlState.value = SystemControlState(
                        chatsBloqueados = doc.getBoolean("chatsBloqueados") ?: false,
                        chatsBloqueioMotivo = doc.getString("chatsBloqueioMotivo").orEmpty(),
                        avisoDestaqueAtivo = doc.getBoolean("avisoDestaqueAtivo") ?: false,
                        avisoDestaqueTitulo = doc.getString("avisoDestaqueTitulo").orEmpty(),
                        avisoDestaqueTexto = doc.getString("avisoDestaqueTexto").orEmpty(),
                        modoManutencao = doc.getBoolean("modoManutencao") ?: false,
                        manutencaoMensagem = doc.getString("manutencaoMensagem").orEmpty(),
                        updatedByUid = doc.getString("updatedByUid").orEmpty(),
                        updatedAtMillis = doc.getTimestamp("updatedAt")?.toDate()?.time ?: 0L
                    )
                } else {
                    _systemControlState.value = SystemControlState()
                }
            }
            .catch { e ->
                if (e is CancellationException) throw e
                handleFirestoreError(e as? Exception ?: Exception(e), OperationType.GET, "system/config")
            }
            .launchIn(scope)

        // 3. Avisos globais (/system/config/broadcasts)
        var isFirstSnapshot = true
        db.collection("system").document("config")
            .collection("broadcasts")
            .orderBy("timestampMillis", Query.Direction.DESCENDING)
            .limit(20)
            .snapshots()
            .onEach { snap ->
                val list = snap.documents.mapNotNull { doc ->
                    val title = doc.getString("title") ?: return@mapNotNull null
                    val message = doc.getString("message") ?: return@mapNotNull null
                    GlobalBroadcast(
                        id = doc.id,
                        title = title,
                        message = message,
                        senderUid = doc.getString("senderUid").orEmpty(),
                        senderName = doc.getString("senderName").orEmpty(),
                        timestampMillis = doc.getLong("timestampMillis") ?: 0L
                    )
                }
                _globalBroadcasts.value = list

                val latest = list.firstOrNull()
                if (latest != null) {
                    val lastSeen = CaliformPreferences.getLastSeenBroadcastIdFast(context)
                    val isRecentInitial = (System.currentTimeMillis() - latest.timestampMillis) <= 3_600_000L
                    val shouldNotify = latest.id != lastSeen && (
                        !isFirstSnapshot || lastSeen.isNotBlank() || isRecentInitial
                        )
                    if (shouldNotify) {
                        CaliformPreferences.saveLastSeenBroadcastIdFast(context, latest.id)
                        CaliFormNotificationManager.showSystemUpdateNotification(
                            context = context,
                            title = latest.title,
                            body = latest.message
                        )
                    } else if (isFirstSnapshot && lastSeen.isBlank()) {
                        CaliformPreferences.saveLastSeenBroadcastIdFast(context, latest.id)
                    }
                }
                isFirstSnapshot = false
            }
            .catch { e ->
                if (e is CancellationException) throw e
                handleFirestoreError(e as? Exception ?: Exception(e), OperationType.LIST, "system/config/broadcasts")
            }
            .launchIn(scope)

        recomputeAdminStatus(syncScope = scope, uidOverride = uid)
    }

    suspend fun ensureBootstrapAdminIfMatched(firebaseUser: FirebaseUser, resolvedName: String) {
        val email = normalizeEmail(firebaseUser.email.orEmpty())
        if (!isBootstrapEmail(email)) return
        val uid = firebaseUser.uid
        val db = getDb()

        val adminRef = db.collection("admins").document(uid)
        val existingAdmin = runCatching { adminRef.get().await() }.getOrNull()
        if (existingAdmin == null || !existingAdmin.exists()) {
            val payload = mapOf(
                "uid" to uid,
                "email" to email,
                "nome" to resolvedName.trim().ifBlank { "Administrador" }.take(60),
                "addedByUid" to uid,
                "addedByEmail" to email,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            runCatching { adminRef.set(payload).await() }
        }
        runCatching {
            db.collection("users").document(uid)
                .update(
                    mapOf(
                        "role" to "admin",
                        "isAdmin" to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
        }
        val bootstrapEmailKey = CaliformRepository.encodeEmailIndexKey(BOOTSTRAP_ADMIN_EMAIL)
        val authAccRef = db.collection("authorized_accounts").document(bootstrapEmailKey)
        val existingAuthAcc = runCatching { authAccRef.get().await() }.getOrNull()
        val nowMillis = System.currentTimeMillis()
        if (existingAuthAcc == null || !existingAuthAcc.exists()) {
            runCatching {
                authAccRef.set(
                    mapOf(
                        "emailKey" to bootstrapEmailKey,
                        "email" to BOOTSTRAP_ADMIN_EMAIL,
                        "presetRole" to AppUserRole.ADM.firestoreValue,
                        "active" to true,
                        "addedByUid" to uid,
                        "addedByEmail" to email,
                        "createdAtMillis" to nowMillis,
                        "updatedAtMillis" to nowMillis,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
        } else if (existingAuthAcc.getBoolean("active") != true ||
            existingAuthAcc.getString("presetRole") != AppUserRole.ADM.firestoreValue
        ) {
            runCatching {
                authAccRef.update(
                    mapOf(
                        "active" to true,
                        "presetRole" to AppUserRole.ADM.firestoreValue,
                        "updatedAtMillis" to nowMillis,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
        }
        hasOwnAdminDoc = true
        _isCurrentUserAdmin.value = true
    }

    private fun startAdminOnlyListeners(parentScope: CoroutineScope) {
        stopAdminOnlyListeners()
        val job = SupervisorJob(parentScope.coroutineContext[Job])
        adminListenersJob = job
        val scope = CoroutineScope(Dispatchers.Main + job)
        val db = getDb()

        // Lista de administradores ativos
        db.collection("admins")
            .snapshots()
            .onEach { snap ->
                _adminsList.value = snap.documents.map { doc ->
                    AdminMember(
                        uid = doc.getString("uid").orEmpty().ifBlank { doc.id },
                        email = doc.getString("email").orEmpty(),
                        nome = doc.getString("nome").orEmpty().ifBlank { "Administrador" },
                        addedByUid = doc.getString("addedByUid").orEmpty(),
                        addedByEmail = doc.getString("addedByEmail").orEmpty(),
                        addedAtMillis = doc.getTimestamp("createdAt")?.toDate()?.time ?: 0L
                    )
                }.sortedBy { it.nome.lowercase(Locale.ROOT) }
            }
            .catch { e ->
                if (e is CancellationException) throw e
                handleFirestoreError(e as? Exception ?: Exception(e), OperationType.LIST, "admins")
            }
            .launchIn(scope)

        // Registo de auditoria
        db.collection("admin_logs")
            .orderBy("timestampMillis", Query.Direction.DESCENDING)
            .limit(100)
            .snapshots()
            .onEach { snap ->
                _adminAuditLogs.value = snap.documents.map { doc ->
                    AdminAuditLog(
                        id = doc.id,
                        adminUid = doc.getString("adminUid").orEmpty(),
                        adminName = doc.getString("adminName").orEmpty(),
                        actionType = doc.getString("actionType").orEmpty(),
                        targetSummary = doc.getString("targetSummary").orEmpty(),
                        details = doc.getString("details").orEmpty(),
                        timestampMillis = doc.getLong("timestampMillis") ?: 0L
                    )
                }
            }
            .catch { e ->
                if (e is CancellationException) throw e
                handleFirestoreError(e as? Exception ?: Exception(e), OperationType.LIST, "admin_logs")
            }
            .launchIn(scope)

        // Lista de denuncias (bugs e utilizadores)
        db.collection("denuncias")
            .orderBy("createdAtMillis", Query.Direction.DESCENDING)
            .limit(100)
            .snapshots()
            .onEach { snap ->
                _denunciasList.value = snap.documents.mapNotNull { doc ->
                    val title = doc.getString("title") ?: return@mapNotNull null
                    DenunciaRecord(
                        id = doc.getString("denunciaId").orEmpty().ifBlank { doc.id },
                        type = DenunciaType.fromRaw(doc.getString("type")),
                        status = DenunciaStatus.fromRaw(doc.getString("status")),
                        reporterUid = doc.getString("reporterUid").orEmpty(),
                        reporterName = doc.getString("reporterName").orEmpty(),
                        targetUid = doc.getString("targetUid").orEmpty(),
                        targetName = doc.getString("targetName").orEmpty(),
                        title = title,
                        description = doc.getString("description").orEmpty(),
                        adminNotes = doc.getString("adminNotes").orEmpty(),
                        reviewedByUid = doc.getString("reviewedByUid").orEmpty(),
                        createdAtMillis = doc.getLong("createdAtMillis") ?: 0L,
                        updatedAtMillis = doc.getLong("updatedAtMillis") ?: 0L
                    )
                }
            }
            .catch { e ->
                if (e is CancellationException) throw e
                handleFirestoreError(e as? Exception ?: Exception(e), OperationType.LIST, "denuncias")
            }
            .launchIn(scope)

        // Lista de contas autorizadas pela escola (/authorized_accounts)
        db.collection("authorized_accounts")
            .orderBy("updatedAtMillis", Query.Direction.DESCENDING)
            .limit(300)
            .snapshots()
            .onEach { snap ->
                _authorizedAccounts.value = snap.documents.mapNotNull { doc ->
                    val email = doc.getString("email") ?: return@mapNotNull null
                    AuthorizedAccount(
                        emailKey = doc.getString("emailKey").orEmpty().ifBlank { doc.id },
                        email = email,
                        presetRole = AppUserRole.fromRaw(doc.getString("presetRole"), isAdmin = false),
                        active = doc.getBoolean("active") ?: true,
                        addedByUid = doc.getString("addedByUid").orEmpty(),
                        addedByEmail = doc.getString("addedByEmail").orEmpty(),
                        createdAtMillis = doc.getLong("createdAtMillis") ?: 0L,
                        updatedAtMillis = doc.getLong("updatedAtMillis") ?: 0L
                    )
                }.sortedWith(
                    compareByDescending<AuthorizedAccount> { it.active }
                        .thenBy { it.email.lowercase(Locale.ROOT) }
                )
            }
            .catch { e ->
                if (e is CancellationException) throw e
                handleFirestoreError(e as? Exception ?: Exception(e), OperationType.LIST, "authorized_accounts")
            }
            .launchIn(scope)

        // Enriquecer emails privados para gestao de alunos
        scope.launch(Dispatchers.IO) {
            refreshUserEmailsCache()
        }
    }

    private fun stopAdminOnlyListeners() {
        adminListenersJob?.cancel()
        adminListenersJob = null
    }

    suspend fun refreshUserEmailsCache() {
        if (!_isCurrentUserAdmin.value) return
        if (!useCloudSync) {
            val map = allUsersFlow.value.associate { it.id to it.email }
            _adminUserEmails.value = map
            return
        }
        val db = getDb()
        val users = allUsersFlow.value.take(250)
        val collected = _adminUserEmails.value.toMutableMap()
        users.forEach { user ->
            if (user.id.isNotBlank() && !collected.containsKey(user.id)) {
                val email = runCatching {
                    db.collection("users").document(user.id)
                        .collection("private").document("account")
                        .get().await()
                        .getString("email").orEmpty()
                }.getOrDefault("")
                if (email.isNotBlank()) {
                    collected[user.id] = email
                }
            }
        }
        _adminUserEmails.value = collected
    }

    private fun requireAdminUid(): String {
        if (!_isCurrentUserAdmin.value) {
            throw SecurityException("ADMIN_REQUIRED")
        }
        return if (useCloudSync) {
            runCatching { getAuth().currentUser?.uid }.getOrNull()
                ?: throw IllegalStateException("Sessao expirada.")
        } else {
            currentUserFlow.value.id.ifBlank { "admin_local" }
        }
    }

    private suspend fun recordAuditLog(
        actionType: String,
        targetSummary: String,
        details: String
    ) {
        val adminUid = requireAdminUid()
        val adminName = currentUserFlow.value.name.trim().ifBlank { "Administrador" }.take(60)
        val now = System.currentTimeMillis()
        val logId = "log_" + UUID.randomUUID().toString().replace("-", "").take(16)
        val entry = AdminAuditLog(
            id = logId,
            adminUid = adminUid,
            adminName = adminName,
            actionType = actionType.take(60),
            targetSummary = targetSummary.take(200),
            details = details.take(600),
            timestampMillis = now
        )
        _adminAuditLogs.value = (listOf(entry) + _adminAuditLogs.value).take(100)

        if (!useCloudSync) return
        runCatching {
            getDb().collection("admin_logs").document(logId)
                .set(
                    mapOf(
                        "adminUid" to adminUid,
                        "adminName" to entry.adminName,
                        "actionType" to entry.actionType,
                        "targetSummary" to entry.targetSummary,
                        "details" to entry.details,
                        "timestampMillis" to now,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
        }.onFailure { err ->
            handleFirestoreError(err as? Exception ?: Exception(err), OperationType.CREATE, "admin_logs/$logId")
        }
    }

    suspend fun addAdminByEmail(rawEmail: String): Result<AdminMember> {
        val myUid = runCatching { requireAdminUid() }.getOrElse { return Result.failure(it) }
        val cleanEmail = normalizeEmail(rawEmail)
        if (!isValidEmailFormat(cleanEmail)) {
            return Result.failure(IllegalArgumentException("INVALID_EMAIL"))
        }

        val myEmail = normalizeEmail(getCurrentEmail().ifBlank { currentUserFlow.value.email })
        val now = System.currentTimeMillis()

        if (!useCloudSync) {
            val foundUser = allUsersFlow.value.firstOrNull {
                normalizeEmail(it.email) == cleanEmail
            } ?: return Result.failure(IllegalStateException("USER_NOT_FOUND"))

            val member = AdminMember(
                uid = foundUser.id,
                email = cleanEmail,
                nome = foundUser.name.ifBlank { "Administrador" }.take(60),
                addedByUid = myUid,
                addedByEmail = myEmail,
                addedAtMillis = now
            )
            _adminsList.value = (_adminsList.value.filterNot { it.uid == foundUser.id } + member)
                .sortedBy { it.nome.lowercase(Locale.ROOT) }
            allUsersFlow.value = allUsersFlow.value.map {
                if (it.id == foundUser.id) it.copy(role = "admin", isAdmin = true) else it
            }
            if (currentUserFlow.value.id == foundUser.id) {
                currentUserFlow.value = currentUserFlow.value.copy(role = "admin", isAdmin = true)
            }
            leaderboardFlow.value = CaliformRepository.buildLeaderboard(
                users = allUsersFlow.value,
                currentUid = currentUserFlow.value.id,
                anonymousAthleteLabel = getAnonymousLabel()
            )
            _adminReportsSnapshot.value = AdminReportsContextBuilder.buildSnapshot(
                allUsers = allUsersFlow.value,
                sessions = _adminAnalyticsSessions.value
            )
            recordAuditLog("ADD_ADMIN", "${member.nome} ($cleanEmail)", "Permissao de administrador atribuida.")
            return Result.success(member)
        }

        return try {
            val db = getDb()
            val emailKey = CaliformRepository.encodeEmailIndexKey(cleanEmail)
            val indexSnap = db.collection("email_index").document(emailKey).get().await()
            var targetUid = indexSnap.getString("uid").orEmpty()
            var targetName = indexSnap.getString("nome").orEmpty()

            if (targetUid.isBlank()) {
                refreshUserEmailsCache()
                val cachedMatch = _adminUserEmails.value.entries.firstOrNull {
                    normalizeEmail(it.value) == cleanEmail
                }
                if (cachedMatch != null) {
                    targetUid = cachedMatch.key
                    targetName = allUsersFlow.value.find { it.id == targetUid }?.name.orEmpty()
                }
            }
            if (targetUid.isBlank()) {
                return Result.failure(IllegalStateException("USER_NOT_FOUND"))
            }

            val resolvedName = targetName.ifBlank {
                allUsersFlow.value.find { it.id == targetUid }?.name.orEmpty()
            }.ifBlank { "Atleta CaliForm" }.take(60)

            val batch = db.batch()
            val adminRef = db.collection("admins").document(targetUid)
            val userRef = db.collection("users").document(targetUid)
            batch.set(
                adminRef,
                mapOf(
                    "uid" to targetUid,
                    "email" to cleanEmail,
                    "nome" to resolvedName,
                    "addedByUid" to myUid,
                    "addedByEmail" to myEmail.take(254),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                userRef,
                mapOf(
                    "role" to "admin",
                    "isAdmin" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()

            allUsersFlow.value = allUsersFlow.value.map {
                if (it.id == targetUid) it.copy(role = "admin", isAdmin = true) else it
            }
            leaderboardFlow.value = CaliformRepository.buildLeaderboard(
                users = allUsersFlow.value,
                currentUid = currentUserFlow.value.id,
                anonymousAthleteLabel = getAnonymousLabel()
            )
            _adminReportsSnapshot.value = AdminReportsContextBuilder.buildSnapshot(
                allUsers = allUsersFlow.value,
                sessions = _adminAnalyticsSessions.value
            )
            val member = AdminMember(
                uid = targetUid,
                email = cleanEmail,
                nome = resolvedName,
                addedByUid = myUid,
                addedByEmail = myEmail,
                addedAtMillis = now
            )
            recordAuditLog("ADD_ADMIN", "$resolvedName ($cleanEmail)", "Permissao de administrador atribuida.")
            Result.success(member)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "admins")
            Result.failure(e)
        }
    }

    suspend fun revokeAdmin(targetUid: String): Result<Unit> {
        val myUid = runCatching { requireAdminUid() }.getOrElse { return Result.failure(it) }
        if (targetUid.isBlank() || targetUid == myUid) {
            return Result.failure(IllegalStateException("CANNOT_REVOKE_SELF"))
        }
        if (_adminsList.value.size <= 1) {
            return Result.failure(IllegalStateException("LAST_ADMIN"))
        }
        val targetMember = _adminsList.value.find { it.uid == targetUid }
        val targetEmail = targetMember?.email.orEmpty()
            .ifBlank { _adminUserEmails.value[targetUid].orEmpty() }
            .ifBlank { allUsersFlow.value.find { it.id == targetUid }?.email.orEmpty() }
        if (isBootstrapEmail(targetEmail)) {
            return Result.failure(IllegalStateException("CANNOT_REVOKE_BOOTSTRAP_ADMIN"))
        }

        if (!useCloudSync) {
            _adminsList.value = _adminsList.value.filterNot { it.uid == targetUid }
            allUsersFlow.value = allUsersFlow.value.map {
                if (it.id == targetUid) it.copy(role = "user", isAdmin = false) else it
            }
            leaderboardFlow.value = CaliformRepository.buildLeaderboard(
                users = allUsersFlow.value,
                currentUid = currentUserFlow.value.id,
                anonymousAthleteLabel = getAnonymousLabel()
            )
            _adminReportsSnapshot.value = AdminReportsContextBuilder.buildSnapshot(
                allUsers = allUsersFlow.value,
                sessions = _adminAnalyticsSessions.value
            )
            recordAuditLog(
                "REVOKE_ADMIN",
                targetMember?.let { "${it.nome} (${it.email})" } ?: targetUid,
                "Permissao de administrador revogada."
            )
            return Result.success(Unit)
        }

        return try {
            val db = getDb()
            val batch = db.batch()
            batch.delete(db.collection("admins").document(targetUid))
            batch.update(
                db.collection("users").document(targetUid),
                mapOf(
                    "role" to "user",
                    "isAdmin" to false,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            allUsersFlow.value = allUsersFlow.value.map {
                if (it.id == targetUid) it.copy(role = "user", isAdmin = false) else it
            }
            leaderboardFlow.value = CaliformRepository.buildLeaderboard(
                users = allUsersFlow.value,
                currentUid = currentUserFlow.value.id,
                anonymousAthleteLabel = getAnonymousLabel()
            )
            _adminReportsSnapshot.value = AdminReportsContextBuilder.buildSnapshot(
                allUsers = allUsersFlow.value,
                sessions = _adminAnalyticsSessions.value
            )
            recordAuditLog(
                "REVOKE_ADMIN",
                targetMember?.let { "${it.nome} (${it.email})" } ?: targetUid,
                "Permissao de administrador revogada."
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "admins/$targetUid")
            Result.failure(e)
        }
    }

    private fun isProtectedBootstrapUid(uid: String): Boolean {
        val knownEmail = _adminUserEmails.value[uid].orEmpty()
            .ifBlank { allUsersFlow.value.find { it.id == uid }?.email.orEmpty() }
            .ifBlank { _adminsList.value.find { it.uid == uid }?.email.orEmpty() }
        return isBootstrapEmail(knownEmail)
    }

    suspend fun banUsers(targetUids: List<String>, reason: String): Result<Int> {
        val myUid = runCatching { requireAdminUid() }.getOrElse { return Result.failure(it) }
        val filtered = targetUids.distinct().filter {
            it.isNotBlank() && it != myUid && !isProtectedBootstrapUid(it)
        }
        if (filtered.isEmpty()) {
            return Result.failure(IllegalStateException("CANNOT_BAN_SELF"))
        }
        val cleanReason = reason.trim().take(300)
        val now = System.currentTimeMillis()

        if (!useCloudSync) {
            allUsersFlow.value = allUsersFlow.value.map { u ->
                if (u.id in filtered) u.copy(banido = true, banMotivo = cleanReason, banAtMillis = now) else u
            }
            recordAuditLog("BAN_USERS", "${filtered.size} contas", cleanReason.ifBlank { "Sem motivo especificado" })
            return Result.success(filtered.size)
        }

        return try {
            val db = getDb()
            filtered.chunked(400).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { uid ->
                    batch.update(
                        db.collection("users").document(uid),
                        mapOf(
                            "banido" to true,
                            "banMotivo" to cleanReason,
                            "banAtMillis" to now,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                batch.commit().await()
            }
            allUsersFlow.value = allUsersFlow.value.map { u ->
                if (u.id in filtered) u.copy(banido = true, banMotivo = cleanReason, banAtMillis = now) else u
            }
            val namesSummary = allUsersFlow.value
                .filter { it.id in filtered }
                .joinToString(", ") { it.name }
                .ifBlank { "${filtered.size} utilizadores" }
            recordAuditLog("BAN_USERS", namesSummary, cleanReason.ifBlank { "Conta suspensa pelo administrador." })
            Result.success(filtered.size)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users")
            Result.failure(e)
        }
    }

    suspend fun unbanUsers(targetUids: List<String>): Result<Int> {
        runCatching { requireAdminUid() }.getOrElse { return Result.failure(it) }
        val filtered = targetUids.distinct().filter { it.isNotBlank() }
        if (filtered.isEmpty()) return Result.success(0)

        if (!useCloudSync) {
            allUsersFlow.value = allUsersFlow.value.map { u ->
                if (u.id in filtered) u.copy(banido = false, banMotivo = "", banAtMillis = 0L) else u
            }
            recordAuditLog("UNBAN_USERS", "${filtered.size} contas", "Banimento levantado.")
            return Result.success(filtered.size)
        }

        return try {
            val db = getDb()
            filtered.chunked(400).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { uid ->
                    batch.update(
                        db.collection("users").document(uid),
                        mapOf(
                            "banido" to false,
                            "banMotivo" to "",
                            "banAtMillis" to 0L,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                batch.commit().await()
            }
            allUsersFlow.value = allUsersFlow.value.map { u ->
                if (u.id in filtered) u.copy(banido = false, banMotivo = "", banAtMillis = 0L) else u
            }
            val namesSummary = allUsersFlow.value
                .filter { it.id in filtered }
                .joinToString(", ") { it.name }
                .ifBlank { "${filtered.size} utilizadores" }
            recordAuditLog("UNBAN_USERS", namesSummary, "Banimento levantado pelo administrador.")
            Result.success(filtered.size)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users")
            Result.failure(e)
        }
    }

    suspend fun clearUsersProgress(targetUids: List<String>): Result<Int> {
        runCatching { requireAdminUid() }.getOrElse { return Result.failure(it) }
        val filtered = targetUids.distinct().filter { it.isNotBlank() }
        if (filtered.isEmpty()) return Result.success(0)

        fun zeroProfile(u: UserProfile): UserProfile = u.copy(
            rankingPoints = 0,
            weeklyPoints = 0,
            athleteClass = AthleteClass.BRONZE,
            classPoints = 0,
            goldMedals = 0,
            silverMedals = 0,
            bronzeMedals = 0,
            totalWorkoutsCompleted = 0,
            totalMinutesTrained = 0,
            currentStreakDays = 0,
            missoesIaConcluidas = 0,
            treinosIniciante = 0,
            treinosIntermedio = 0,
            treinosAvancado = 0,
            missoesSeguidasSemRecusar = 0,
            treinosRecuperacaoConcluidos = 0,
            maiorSessaoMinutos = 0,
            melhorPosicaoRanking = 0,
            posicoesRankingAlcancadas = emptyList(),
            masteredExerciseIds = emptySet(),
            conquistasManuais = emptyList()
        )

        if (!useCloudSync) {
            allUsersFlow.value = allUsersFlow.value.map { if (it.id in filtered) zeroProfile(it) else it }
            if (currentUserFlow.value.id in filtered) {
                currentUserFlow.value = zeroProfile(currentUserFlow.value)
                historyFlow.value = emptyList()
            }
            leaderboardFlow.value = CaliformRepository.buildLeaderboard(
                users = allUsersFlow.value,
                currentUid = currentUserFlow.value.id,
                anonymousAthleteLabel = getAnonymousLabel()
            )
            recordAuditLog("CLEAR_USER_DATA", "${filtered.size} contas", "Progresso e historico reiniciados.")
            return Result.success(filtered.size)
        }

        return try {
            val db = getDb()
            filtered.forEach { uid ->
                val historySnap = db.collection("users").document(uid).collection("history").get().await()
                historySnap.documents.chunked(400).forEach { chunk ->
                    val batch = db.batch()
                    chunk.forEach { doc -> batch.delete(doc.reference) }
                    batch.commit().await()
                }
                db.collection("users").document(uid).update(
                    mapOf(
                        "pontuacao" to 0L,
                        "pontuacaoSemanal" to 0L,
                        "classeAtual" to AthleteClass.BRONZE.name,
                        "pontosClasse" to 0L,
                        "medalhasOuro" to 0L,
                        "medalhasPrata" to 0L,
                        "medalhasBronze" to 0L,
                        "totalWorkoutsCompleted" to 0L,
                        "totalMinutesTrained" to 0L,
                        "currentStreakDays" to 0L,
                        "missoesIaConcluidas" to 0L,
                        "treinosIniciante" to 0L,
                        "treinosIntermedio" to 0L,
                        "treinosAvancado" to 0L,
                        "missoesSeguidasSemRecusar" to 0L,
                        "treinosRecuperacaoConcluidos" to 0L,
                        "maiorSessaoMinutos" to 0L,
                        "melhorPosicaoRanking" to 0L,
                        "posicoesRankingAlcancadas" to emptyList<Long>(),
                        "masteredExerciseIds" to emptyList<String>(),
                        "conquistasManuais" to emptyList<String>(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            allUsersFlow.value = allUsersFlow.value.map { if (it.id in filtered) zeroProfile(it) else it }
            if (currentUserFlow.value.id in filtered) {
                currentUserFlow.value = zeroProfile(currentUserFlow.value)
                historyFlow.value = emptyList()
            }
            leaderboardFlow.value = CaliformRepository.buildLeaderboard(
                users = allUsersFlow.value,
                currentUid = currentUserFlow.value.id,
                anonymousAthleteLabel = getAnonymousLabel()
            )
            val namesSummary = allUsersFlow.value
                .filter { it.id in filtered }
                .joinToString(", ") { it.name }
                .ifBlank { "${filtered.size} utilizadores" }
            recordAuditLog("CLEAR_USER_DATA", namesSummary, "Progresso, pontos e historico reiniciados.")
            Result.success(filtered.size)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users")
            Result.failure(e)
        }
    }

    suspend fun deleteUsersByAdmin(targetUids: List<String>): Result<Int> {
        val myUid = runCatching { requireAdminUid() }.getOrElse { return Result.failure(it) }
        val filtered = targetUids.distinct().filter {
            it.isNotBlank() && it != myUid && !isProtectedBootstrapUid(it)
        }
        if (filtered.isEmpty()) {
            return Result.failure(IllegalStateException("CANNOT_DELETE_SELF"))
        }
        val namesSummary = allUsersFlow.value
            .filter { it.id in filtered }
            .joinToString(", ") { it.name }
            .ifBlank { "${filtered.size} utilizadores" }

        if (!useCloudSync) {
            allUsersFlow.value = allUsersFlow.value.filterNot { it.id in filtered }
            _adminsList.value = _adminsList.value.filterNot { it.uid in filtered }
            leaderboardFlow.value = CaliformRepository.buildLeaderboard(
                users = allUsersFlow.value,
                currentUid = currentUserFlow.value.id,
                anonymousAthleteLabel = getAnonymousLabel()
            )
            recordAuditLog("DELETE_ACCOUNTS", namesSummary, "Contas e subcolecoes removidas da base de dados.")
            return Result.success(filtered.size)
        }

        return try {
            val db = getDb()
            filtered.forEach { uid ->
                val historySnap = runCatching {
                    db.collection("users").document(uid).collection("history").get().await()
                }.getOrNull()
                historySnap?.documents?.chunked(400)?.forEach { chunk ->
                    val batch = db.batch()
                    chunk.forEach { doc -> batch.delete(doc.reference) }
                    batch.commit().await()
                }

                val friendsSnap = runCatching {
                    db.collection("users").document(uid).collection("friends").get().await()
                }.getOrNull()
                friendsSnap?.documents?.chunked(400)?.forEach { chunk ->
                    val batch = db.batch()
                    chunk.forEach { doc -> batch.delete(doc.reference) }
                    batch.commit().await()
                }

                val knownEmail = _adminUserEmails.value[uid].orEmpty().ifBlank {
                    runCatching {
                        db.collection("users").document(uid)
                            .collection("private").document("account")
                            .get().await().getString("email").orEmpty()
                    }.getOrDefault("")
                }
                if (knownEmail.isNotBlank()) {
                    runCatching {
                        db.collection("email_index")
                            .document(CaliformRepository.encodeEmailIndexKey(knownEmail))
                            .delete().await()
                    }
                }
                runCatching {
                    db.collection("users").document(uid)
                        .collection("private").document("account")
                        .delete().await()
                }
                runCatching {
                    db.collection("admins").document(uid).delete().await()
                }
                db.collection("users").document(uid).delete().await()
            }
            allUsersFlow.value = allUsersFlow.value.filterNot { it.id in filtered }
            _adminsList.value = _adminsList.value.filterNot { it.uid in filtered }
            leaderboardFlow.value = CaliformRepository.buildLeaderboard(
                users = allUsersFlow.value,
                currentUid = currentUserFlow.value.id,
                anonymousAthleteLabel = getAnonymousLabel()
            )
            recordAuditLog("DELETE_ACCOUNTS", namesSummary, "Dados removidos da Cloud Firestore pelo administrador.")
            Result.success(filtered.size)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "users")
            Result.failure(e)
        }
    }

    suspend fun adjustUserScoreAndAchievements(
        targetUid: String,
        newTotalPoints: Int,
        newWeeklyPoints: Int,
        manualAchievementIds: List<String>
    ): Result<Unit> {
        runCatching { requireAdminUid() }.getOrElse { return Result.failure(it) }
        val safeTotal = newTotalPoints.coerceIn(0, 10_000_000)
        val safeWeekly = newWeeklyPoints.coerceIn(0, 1_000_000)
        val safeAchievements = manualAchievementIds.distinct().take(40)
        val targetName = allUsersFlow.value.find { it.id == targetUid }?.name ?: targetUid

        if (!useCloudSync) {
            allUsersFlow.value = allUsersFlow.value.map {
                if (it.id == targetUid) {
                    it.copy(
                        rankingPoints = safeTotal,
                        weeklyPoints = safeWeekly,
                        conquistasManuais = safeAchievements
                    )
                } else it
            }
            if (currentUserFlow.value.id == targetUid) {
                currentUserFlow.value = currentUserFlow.value.copy(
                    rankingPoints = safeTotal,
                    weeklyPoints = safeWeekly,
                    conquistasManuais = safeAchievements
                )
            }
            leaderboardFlow.value = CaliformRepository.buildLeaderboard(
                users = allUsersFlow.value,
                currentUid = currentUserFlow.value.id,
                anonymousAthleteLabel = getAnonymousLabel()
            )
            recordAuditLog(
                "ADJUST_USER_SCORE",
                targetName,
                "Semanal: $safeWeekly pts | Total: $safeTotal pts | Conquistas manuais: ${safeAchievements.size}"
            )
            return Result.success(Unit)
        }

        return try {
            getDb().collection("users").document(targetUid).update(
                mapOf(
                    "pontuacao" to safeTotal.toLong(),
                    "pontuacaoSemanal" to safeWeekly.toLong(),
                    "conquistasManuais" to safeAchievements,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            recordAuditLog(
                "ADJUST_USER_SCORE",
                targetName,
                "Semanal: $safeWeekly pts | Total: $safeTotal pts | Conquistas manuais: ${safeAchievements.size}"
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/$targetUid")
            Result.failure(e)
        }
    }

    suspend fun resetGlobalRanking(): Result<Int> {
        runCatching { requireAdminUid() }.getOrElse { return Result.failure(it) }

        if (!useCloudSync) {
            val count = allUsersFlow.value.size
            allUsersFlow.value = allUsersFlow.value.map { it.copy(rankingPoints = 0, weeklyPoints = 0) }
            currentUserFlow.value = currentUserFlow.value.copy(rankingPoints = 0, weeklyPoints = 0)
            leaderboardFlow.value = CaliformRepository.buildLeaderboard(
                users = allUsersFlow.value,
                currentUid = currentUserFlow.value.id,
                anonymousAthleteLabel = getAnonymousLabel()
            )
            recordAuditLog("RESET_GLOBAL_RANKING", "$count utilizadores", "Ranking global e semanal zerado.")
            return Result.success(count)
        }

        return try {
            val db = getDb()
            val docs = db.collection("users").get().await().documents
            docs.chunked(400).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { doc ->
                    batch.update(
                        doc.reference,
                        mapOf(
                            "pontuacao" to 0L,
                            "pontuacaoSemanal" to 0L,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                batch.commit().await()
            }
            recordAuditLog("RESET_GLOBAL_RANKING", "${docs.size} utilizadores", "Ranking global e semanal zerado.")
            Result.success(docs.size)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users")
            Result.failure(e)
        }
    }

    suspend fun sendGlobalBroadcast(title: String, message: String): Result<Unit> {
        val myUid = runCatching { requireAdminUid() }.getOrElse { return Result.failure(it) }
        val cleanTitle = title.trim().take(120)
        val cleanMessage = message.trim().take(600)
        if (cleanTitle.isBlank() || cleanMessage.isBlank()) {
            return Result.failure(IllegalArgumentException("EMPTY_BROADCAST"))
        }
        val senderName = currentUserFlow.value.name.trim().ifBlank { "Administrador" }.take(60)
        val now = System.currentTimeMillis()
        val id = "bcast_" + UUID.randomUUID().toString().replace("-", "").take(16)
        val broadcast = GlobalBroadcast(
            id = id,
            title = cleanTitle,
            message = cleanMessage,
            senderUid = myUid,
            senderName = senderName,
            timestampMillis = now
        )

        if (!useCloudSync) {
            _globalBroadcasts.value = (listOf(broadcast) + _globalBroadcasts.value).take(20)
            recordAuditLog("GLOBAL_BROADCAST", cleanTitle, cleanMessage)
            return Result.success(Unit)
        }

        return try {
            getDb().collection("system").document("config")
                .collection("broadcasts").document(id)
                .set(
                    mapOf(
                        "title" to cleanTitle,
                        "message" to cleanMessage,
                        "senderUid" to myUid,
                        "senderName" to senderName,
                        "timestampMillis" to now,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            recordAuditLog("GLOBAL_BROADCAST", cleanTitle, cleanMessage)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "system/config/broadcasts/$id")
            Result.failure(e)
        }
    }

    suspend fun setChatsLocked(locked: Boolean, reason: String): Result<Unit> {
        val current = _systemControlState.value
        val next = current.copy(
            chatsBloqueados = locked,
            chatsBloqueioMotivo = if (locked) reason.trim().take(250) else ""
        )
        return writeSystemControlState(
            nextState = next,
            actionType = if (locked) "CHAT_LOCK" else "CHAT_UNLOCK",
            targetSummary = if (locked) "Chats bloqueados" else "Chats desbloqueados",
            details = next.chatsBloqueioMotivo.ifBlank { "Estado dos chats atualizado." }
        )
    }

    suspend fun updatePinnedNotice(active: Boolean, title: String, text: String): Result<Unit> {
        val current = _systemControlState.value
        val next = current.copy(
            avisoDestaqueAtivo = active,
            avisoDestaqueTitulo = title.trim().take(120),
            avisoDestaqueTexto = text.trim().take(500)
        )
        return writeSystemControlState(
            nextState = next,
            actionType = "PINNED_NOTICE",
            targetSummary = if (active) next.avisoDestaqueTitulo.ifBlank { "Aviso ativo" } else "Aviso desativado",
            details = next.avisoDestaqueTexto
        )
    }

    suspend fun setMaintenanceMode(enabled: Boolean, message: String): Result<Unit> {
        val current = _systemControlState.value
        val next = current.copy(
            modoManutencao = enabled,
            manutencaoMensagem = if (enabled) message.trim().take(300) else ""
        )
        return writeSystemControlState(
            nextState = next,
            actionType = "MAINTENANCE_MODE",
            targetSummary = if (enabled) "Modo manutencao ativado" else "Modo manutencao desativado",
            details = next.manutencaoMensagem
        )
    }

    private suspend fun writeSystemControlState(
        nextState: SystemControlState,
        actionType: String,
        targetSummary: String,
        details: String
    ): Result<Unit> {
        val myUid = runCatching { requireAdminUid() }.getOrElse { return Result.failure(it) }
        val now = System.currentTimeMillis()
        val updated = nextState.copy(updatedByUid = myUid, updatedAtMillis = now)
        _systemControlState.value = updated

        if (!useCloudSync) {
            recordAuditLog(actionType, targetSummary, details)
            return Result.success(Unit)
        }

        return try {
            getDb().collection("system").document("config")
                .set(
                    mapOf(
                        "chatsBloqueados" to updated.chatsBloqueados,
                        "chatsBloqueioMotivo" to updated.chatsBloqueioMotivo,
                        "avisoDestaqueAtivo" to updated.avisoDestaqueAtivo,
                        "avisoDestaqueTitulo" to updated.avisoDestaqueTitulo,
                        "avisoDestaqueTexto" to updated.avisoDestaqueTexto,
                        "modoManutencao" to updated.modoManutencao,
                        "manutencaoMensagem" to updated.manutencaoMensagem,
                        "updatedByUid" to myUid,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            recordAuditLog(actionType, targetSummary, details)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "system/config")
            Result.failure(e)
        }
    }

    suspend fun refreshAdminChatsForModeration(): Result<Unit> {
        runCatching { requireAdminUid() }.getOrElse { return Result.failure(it) }
        if (!useCloudSync) return Result.success(Unit)

        return try {
            val db = getDb()
            val usersById = allUsersFlow.value.associateBy { it.id }
            val chatsSnap = db.collection("chats").limit(25).get().await()
            val threads = chatsSnap.documents.map { chatDoc ->
                val participants = (chatDoc.get("participantUids") as? List<*>)
                    ?.mapNotNull { it as? String }
                    ?: emptyList()
                val names = participants.map { pUid -> usersById[pUid]?.name ?: pUid.take(8) }
                val msgSnap = chatDoc.reference.collection("messages")
                    .orderBy("timestampMillis", Query.Direction.DESCENDING)
                    .limit(20)
                    .get().await()
                val msgs = msgSnap.documents.mapNotNull { mDoc ->
                    val text = mDoc.getString("text") ?: return@mapNotNull null
                    DirectChatMessage(
                        id = mDoc.id,
                        senderUid = mDoc.getString("senderUid").orEmpty(),
                        recipientUid = mDoc.getString("recipientUid").orEmpty(),
                        text = text,
                        timestampMillis = mDoc.getLong("timestampMillis") ?: 0L,
                        edited = mDoc.getBoolean("edited") ?: false,
                        editedAtMillis = mDoc.getLong("editedAtMillis") ?: 0L
                    )
                }
                AdminChatThreadSummary(
                    chatId = chatDoc.id,
                    participantUids = participants,
                    participantNames = names,
                    messages = msgs
                )
            }
            _adminChatThreads.value = threads
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, "chats")
            Result.failure(e)
        }
    }

    suspend fun deleteMessageAsAdmin(chatId: String, messageId: String): Result<Unit> {
        runCatching { requireAdminUid() }.getOrElse { return Result.failure(it) }
        if (chatId.isBlank() || messageId.isBlank()) {
            return Result.failure(IllegalArgumentException("INVALID_MESSAGE"))
        }

        if (useCloudSync) {
            try {
                getDb().collection("chats").document(chatId)
                    .collection("messages").document(messageId)
                    .delete().await()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.DELETE, "chats/$chatId/messages/$messageId")
                return Result.failure(e)
            }
        }

        _adminChatThreads.value = _adminChatThreads.value.map { thread ->
            if (thread.chatId == chatId) {
                thread.copy(messages = thread.messages.filterNot { it.id == messageId })
            } else thread
        }
        activeChatMessagesFlow.value = activeChatMessagesFlow.value.filterNot { it.id == messageId }
        recordAuditLog("DELETE_CHAT_MESSAGE", "Chat $chatId", "Mensagem $messageId removida por moderacao.")
        return Result.success(Unit)
    }

    suspend fun refreshAdminReports(): Result<Unit> {
        val adminUid = runCatching { requireAdminUid() }.getOrElse { return Result.failure(it) }
        if (!useCloudSync) {
            _adminReportsSnapshot.value = AdminReportsContextBuilder.buildSnapshot(
                allUsers = allUsersFlow.value,
                sessions = _adminAnalyticsSessions.value
            )
            return Result.success(Unit)
        }

        return try {
            val db = getDb()
            val snap = db.collection("analytics_sessions")
                .orderBy("startedAtMillis", Query.Direction.DESCENDING)
                .limit(1000)
                .get()
                .await()

            val sessions = snap.documents.mapNotNull { doc ->
                val uid = doc.getString("uid") ?: return@mapNotNull null
                val dateKey = doc.getString("dateKey").orEmpty()
                val monthKey = doc.getString("monthKey").orEmpty()
                val yearKey = doc.getString("yearKey").orEmpty()
                val startedAt = doc.getLong("startedAtMillis") ?: return@mapNotNull null
                AnalyticsSessionRecord(
                    sessionId = doc.getString("sessionId").orEmpty().ifBlank { doc.id },
                    uid = uid,
                    dateKey = dateKey,
                    monthKey = monthKey,
                    yearKey = yearKey,
                    periodOfDay = DayPeriod.fromRaw(doc.getString("periodOfDay").orEmpty()),
                    appOpenMinutes = (doc.getLong("appOpenMinutes") ?: 0L).toInt(),
                    workoutMinutes = (doc.getLong("workoutMinutes") ?: 0L).toInt(),
                    workoutsCompleted = (doc.getLong("workoutsCompleted") ?: 0L).toInt(),
                    startedAtMillis = startedAt
                )
            }
            _adminAnalyticsSessions.value = sessions

            val snapshot = AdminReportsContextBuilder.buildSnapshot(
                allUsers = allUsersFlow.value,
                sessions = sessions
            )
            _adminReportsSnapshot.value = snapshot

            runCatching {
                val summaryId = "snapshot_latest"
                val summaryRef = db.collection("reports_summaries").document(summaryId)
                val exists = summaryRef.get().await().exists()
                val commonFields = mapOf(
                    "summaryId" to summaryId,
                    "granularity" to "SNAPSHOT",
                    "periodKey" to (snapshot.peakMonthKey.ifBlank { "ALL" }).take(20),
                    "totalEntries" to snapshot.totalSessions.toLong(),
                    "activeUsersCount" to snapshot.activeUsersLast7Days.toLong(),
                    "totalAppOpenMinutes" to snapshot.totalAppOpenMinutes.toLong(),
                    "totalWorkoutMinutes" to snapshot.totalWorkoutMinutes.toLong(),
                    "peakPeriodOfDay" to (snapshot.peakPeriodOfDay?.firestoreValue ?: "NONE"),
                    "generatedByUid" to adminUid,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (exists) {
                    summaryRef.update(commonFields).await()
                } else {
                    summaryRef.set(commonFields + ("createdAt" to FieldValue.serverTimestamp())).await()
                }
            }

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, "analytics_sessions")
            Result.failure(e)
        }
    }

    suspend fun askAdminReportsAi(question: String): Result<Unit> {
        runCatching { requireAdminUid() }.getOrElse { return Result.failure(it) }
        val cleanQuestion = question.trim().take(600)
        if (cleanQuestion.isBlank()) {
            return Result.failure(IllegalArgumentException("EMPTY_QUESTION"))
        }

        if (useCloudSync && _adminReportsSnapshot.value.generatedAtMillis == 0L) {
            refreshAdminReports()
        } else if (!useCloudSync) {
            _adminReportsSnapshot.value = AdminReportsContextBuilder.buildSnapshot(
                allUsers = allUsersFlow.value,
                sessions = _adminAnalyticsSessions.value
            )
        }

        val lang = getCurrentLanguage()
        val timeNow = java.text.SimpleDateFormat("HH:mm", lang.javaLocale()).format(java.util.Date())
        val userMsg = AdminReportMessage(
            id = "adm_q_" + UUID.randomUUID().toString().take(8),
            isFromAi = false,
            text = cleanQuestion,
            timestamp = timeNow
        )
        _adminReportMessages.value = _adminReportMessages.value + userMsg
        _isAdminReportAiTyping.value = true

        return try {
            val aiMsg = AdminReportsAiService.askReportQuestion(
                isAdmin = _isCurrentUserAdmin.value,
                question = cleanQuestion,
                snapshot = _adminReportsSnapshot.value,
                language = lang,
                allowCloudModel = useCloudSync
            )
            _adminReportMessages.value = _adminReportMessages.value + aiMsg
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        } finally {
            _isAdminReportAiTyping.value = false
        }
    }

    fun resetAdminReportsAi() {
        _isAdminReportAiTyping.value = false
        AiResetManager.resetAdminReportsSession(context, _adminReportMessages)
    }

    suspend fun setUserRoleByAdmin(
        targetUid: String,
        newRole: AppUserRole
    ): Result<Unit> {
        val myUid = runCatching { requireAdminUid() }.getOrElse { return Result.failure(it) }
        if (targetUid.isBlank() || targetUid == myUid) {
            return Result.failure(IllegalStateException("CANNOT_CHANGE_OWN_ROLE"))
        }
        if (newRole == AppUserRole.ADM) {
            return Result.failure(IllegalArgumentException("USE_ADD_ADMIN"))
        }
        val targetUser = allUsersFlow.value.find { it.id == targetUid }
        if (isProtectedBootstrapUid(targetUid)) {
            return Result.failure(IllegalStateException("CANNOT_CHANGE_BOOTSTRAP_ROLE"))
        }
        if (targetUser != null && targetUser.appRole == AppUserRole.ADM) {
            return Result.failure(IllegalStateException("REVOKE_ADMIN_FIRST"))
        }

        val roleValue = newRole.firestoreValue
        val targetName = targetUser?.name?.ifBlank { targetUid } ?: targetUid

        if (!useCloudSync) {
            allUsersFlow.value = allUsersFlow.value.map { user ->
                if (user.id == targetUid) user.copy(role = roleValue, isAdmin = false) else user
            }
            _adminReportsSnapshot.value = AdminReportsContextBuilder.buildSnapshot(
                allUsers = allUsersFlow.value,
                sessions = _adminAnalyticsSessions.value
            )
            recordAuditLog(
                actionType = "SET_USER_ROLE",
                targetSummary = targetName,
                details = "Papel atualizado para ${newRole.name}."
            )
            return Result.success(Unit)
        }

        return try {
            getDb().collection("users").document(targetUid).update(
                mapOf(
                    "role" to roleValue,
                    "isAdmin" to false,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            allUsersFlow.value = allUsersFlow.value.map { user ->
                if (user.id == targetUid) user.copy(role = roleValue, isAdmin = false) else user
            }
            _adminReportsSnapshot.value = AdminReportsContextBuilder.buildSnapshot(
                allUsers = allUsersFlow.value,
                sessions = _adminAnalyticsSessions.value
            )
            recordAuditLog(
                actionType = "SET_USER_ROLE",
                targetSummary = targetName,
                details = "Papel atualizado para ${newRole.name}."
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/$targetUid")
            Result.failure(e)
        }
    }

    suspend fun submitDenuncia(
        type: DenunciaType,
        title: String,
        description: String,
        targetUid: String = "",
        targetName: String = ""
    ): Result<DenunciaRecord> {
        val cleanTitle = title.trim().take(120)
        val cleanDesc = description.trim().take(1000)
        if (cleanTitle.isBlank() || cleanDesc.isBlank()) {
            return Result.failure(IllegalArgumentException("EMPTY_DENUNCIA"))
        }
        val currentUser = currentUserFlow.value
        if (currentUser.banido) {
            return Result.failure(IllegalStateException("USER_BANNED"))
        }
        val myUid = if (useCloudSync) {
            runCatching { getAuth().currentUser?.uid }.getOrNull()
                ?: return Result.failure(IllegalStateException("NOT_SIGNED_IN"))
        } else {
            currentUser.id.ifBlank { "local_user" }
        }
        val cleanTargetUid = if (type == DenunciaType.USER) targetUid.trim().take(128) else ""
        val cleanTargetName = if (type == DenunciaType.USER) targetName.trim().take(60) else ""
        if (type == DenunciaType.USER && (cleanTargetUid.isBlank() || cleanTargetUid == myUid)) {
            return Result.failure(IllegalArgumentException("INVALID_TARGET_USER"))
        }

        val now = System.currentTimeMillis()
        val id = "den_" + UUID.randomUUID().toString().replace("-", "").take(16)
        val reporterName = currentUser.name.trim().ifBlank { "Atleta CaliForm" }.take(60)
        val record = DenunciaRecord(
            id = id,
            type = type,
            status = DenunciaStatus.OPEN,
            reporterUid = myUid,
            reporterName = reporterName,
            targetUid = cleanTargetUid,
            targetName = cleanTargetName,
            title = cleanTitle,
            description = cleanDesc,
            adminNotes = "",
            reviewedByUid = "",
            createdAtMillis = now,
            updatedAtMillis = now
        )

        if (!useCloudSync) {
            _denunciasList.value = listOf(record) + _denunciasList.value
            return Result.success(record)
        }

        return try {
            getDb().collection("denuncias").document(id)
                .set(
                    mapOf(
                        "denunciaId" to id,
                        "type" to record.type.firestoreValue,
                        "status" to record.status.firestoreValue,
                        "reporterUid" to record.reporterUid,
                        "reporterName" to record.reporterName,
                        "targetUid" to record.targetUid,
                        "targetName" to record.targetName,
                        "title" to record.title,
                        "description" to record.description,
                        "adminNotes" to "",
                        "reviewedByUid" to "",
                        "createdAtMillis" to now,
                        "updatedAtMillis" to now,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            Result.success(record)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "denuncias/$id")
            Result.failure(e)
        }
    }

    suspend fun reviewDenuncia(
        denunciaId: String,
        newStatus: DenunciaStatus,
        adminNotes: String
    ): Result<Unit> {
        val myUid = runCatching { requireAdminUid() }.getOrElse { return Result.failure(it) }
        if (denunciaId.isBlank()) {
            return Result.failure(IllegalArgumentException("INVALID_DENUNCIA_ID"))
        }
        val cleanNotes = adminNotes.trim().take(600)
        val now = System.currentTimeMillis()
        val existing = _denunciasList.value.find { it.id == denunciaId }

        if (!useCloudSync) {
            _denunciasList.value = _denunciasList.value.map { item ->
                if (item.id == denunciaId) {
                    item.copy(
                        status = newStatus,
                        adminNotes = cleanNotes,
                        reviewedByUid = myUid,
                        updatedAtMillis = now
                    )
                } else item
            }
            recordAuditLog(
                actionType = "REVIEW_DENUNCIA",
                targetSummary = existing?.title ?: denunciaId,
                details = "Estado: ${newStatus.firestoreValue} | ${cleanNotes.ifBlank { "-" }}"
            )
            return Result.success(Unit)
        }

        return try {
            getDb().collection("denuncias").document(denunciaId)
                .update(
                    mapOf(
                        "status" to newStatus.firestoreValue,
                        "adminNotes" to cleanNotes,
                        "reviewedByUid" to myUid,
                        "updatedAtMillis" to now,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            recordAuditLog(
                actionType = "REVIEW_DENUNCIA",
                targetSummary = existing?.title ?: denunciaId,
                details = "Estado: ${newStatus.firestoreValue} | ${cleanNotes.ifBlank { "-" }}"
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "denuncias/$denunciaId")
            Result.failure(e)
        }
    }

    suspend fun loadUserDetailedReport(targetUid: String): Result<UserDetailedReport> {
        runCatching { requireAdminUid() }.getOrElse { return Result.failure(it) }
        val user = allUsersFlow.value.find { it.id == targetUid }
            ?: return Result.failure(IllegalArgumentException("USER_NOT_FOUND"))

        val history: List<HistoryRecord> = if (!useCloudSync) {
            testUserHistories[targetUid]
                ?: if (targetUid == currentUserFlow.value.id) historyFlow.value else emptyList()
        } else {
            try {
                val snap = getDb().collection("users").document(targetUid)
                    .collection("history")
                    .orderBy("timestampMillis", Query.Direction.DESCENDING)
                    .limit(100)
                    .get()
                    .await()
                snap.documents.mapNotNull { doc ->
                    val workoutTitle = doc.getString("workoutTitle") ?: return@mapNotNull null
                    val diffName = doc.getString("difficulty") ?: DifficultyLevel.BEGINNER.name
                    val difficulty = runCatching { DifficultyLevel.valueOf(diffName) }
                        .getOrDefault(DifficultyLevel.BEGINNER)
                    val completedExercises = (doc.get("completedExerciseNames") as? List<*>)
                        ?.mapNotNull { it as? String }
                        ?: emptyList()
                    HistoryRecord(
                        id = doc.id,
                        workoutTitle = workoutTitle,
                        dateFormatted = doc.getString("dateFormatted").orEmpty(),
                        durationMinutes = (doc.getLong("durationMinutes") ?: 0L).toInt(),
                        completedExerciseNames = completedExercises,
                        difficulty = difficulty,
                        ratingStars = (doc.getLong("ratingStars") ?: 5L).toInt(),
                        notes = doc.getString("notes").orEmpty(),
                        pointsEarned = (doc.getLong("pointsEarned") ?: 0L).toInt(),
                        timestampMillis = doc.getLong("timestampMillis") ?: 0L
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.LIST, "users/$targetUid/history")
                return Result.failure(e)
            }
        }

        val report = AdminReportsContextBuilder.buildUserDetailedReport(
            user = user,
            allSessions = _adminAnalyticsSessions.value,
            workoutHistory = history,
            allUsers = allUsersFlow.value,
            anonymousAthleteLabel = getAnonymousLabel()
        )
        return Result.success(report)
    }

    suspend fun addAuthorizedAccount(
        rawEmail: String,
        presetRole: AppUserRole
    ): Result<AuthorizedAccount> {
        val myUid = runCatching { requireAdminUid() }.getOrElse { return Result.failure(it) }
        val cleanEmail = normalizeEmail(rawEmail)
        if (!isValidEmailFormat(cleanEmail)) {
            return Result.failure(IllegalArgumentException("INVALID_EMAIL"))
        }
        val emailKey = CaliformRepository.encodeEmailIndexKey(cleanEmail)
        val myEmail = normalizeEmail(getCurrentEmail().ifBlank { currentUserFlow.value.email }).take(254)
        val now = System.currentTimeMillis()
        val existingEntry = _authorizedAccounts.value.find { it.emailKey == emailKey }
        val createdMillis = existingEntry?.createdAtMillis?.takeIf { it > 0L } ?: now
        val entry = AuthorizedAccount(
            emailKey = emailKey,
            email = cleanEmail,
            presetRole = presetRole,
            active = true,
            addedByUid = myUid,
            addedByEmail = myEmail,
            createdAtMillis = createdMillis,
            updatedAtMillis = now
        )

        if (!useCloudSync) {
            _authorizedAccounts.value = (_authorizedAccounts.value.filterNot { it.emailKey == emailKey } + entry)
                .sortedWith(
                    compareByDescending<AuthorizedAccount> { it.active }
                        .thenBy { it.email.lowercase(Locale.ROOT) }
                )
            val matchedUser = allUsersFlow.value.firstOrNull { normalizeEmail(it.email) == cleanEmail }
            if (matchedUser != null && matchedUser.id != myUid) {
                when (presetRole) {
                    AppUserRole.ADM -> addAdminByEmail(cleanEmail)
                    AppUserRole.PROFESSOR, AppUserRole.ALUNO -> setUserRoleByAdmin(matchedUser.id, presetRole)
                }
            }
            recordAuditLog(
                actionType = "AUTHORIZE_EMAIL",
                targetSummary = cleanEmail,
                details = "Autorizado como ${presetRole.name}."
            )
            return Result.success(entry)
        }

        return try {
            val db = getDb()
            val ref = db.collection("authorized_accounts").document(emailKey)
            val snap = runCatching { ref.get().await() }.getOrNull()
            if (snap != null && snap.exists()) {
                ref.update(
                    mapOf(
                        "presetRole" to presetRole.firestoreValue,
                        "active" to true,
                        "addedByUid" to myUid,
                        "addedByEmail" to myEmail,
                        "updatedAtMillis" to now,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.set(
                    mapOf(
                        "emailKey" to emailKey,
                        "email" to cleanEmail,
                        "presetRole" to presetRole.firestoreValue,
                        "active" to true,
                        "addedByUid" to myUid,
                        "addedByEmail" to myEmail,
                        "createdAtMillis" to createdMillis,
                        "updatedAtMillis" to now,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            // Se a conta já existir no sistema, sincroniza papel imediatamente
            val indexSnap = runCatching { db.collection("email_index").document(emailKey).get().await() }.getOrNull()
            val targetUid = indexSnap?.getString("uid").orEmpty()
            if (targetUid.isNotBlank() && targetUid != myUid) {
                if (presetRole == AppUserRole.ADM) {
                    addAdminByEmail(cleanEmail)
                } else {
                    val targetUser = allUsersFlow.value.find { it.id == targetUid }
                    if (targetUser == null || targetUser.appRole != AppUserRole.ADM) {
                        setUserRoleByAdmin(targetUid, presetRole)
                    }
                }
            }

            recordAuditLog(
                actionType = "AUTHORIZE_EMAIL",
                targetSummary = cleanEmail,
                details = "Autorizado como ${presetRole.name}."
            )
            Result.success(entry)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "authorized_accounts/$emailKey")
            Result.failure(e)
        }
    }

    suspend fun setAuthorizedAccountActive(emailKey: String, active: Boolean): Result<Unit> {
        runCatching { requireAdminUid() }.getOrElse { return Result.failure(it) }
        if (emailKey.isBlank()) return Result.failure(IllegalArgumentException("INVALID_KEY"))
        val existing = _authorizedAccounts.value.find { it.emailKey == emailKey }
        if (existing != null && isBootstrapEmail(existing.email) && !active) {
            return Result.failure(IllegalStateException("CANNOT_DISABLE_BOOTSTRAP_ADMIN"))
        }
        val now = System.currentTimeMillis()
        if (!useCloudSync) {
            _authorizedAccounts.value = _authorizedAccounts.value.map {
                if (it.emailKey == emailKey) it.copy(active = active, updatedAtMillis = now) else it
            }.sortedWith(
                compareByDescending<AuthorizedAccount> { it.active }
                    .thenBy { it.email.lowercase(Locale.ROOT) }
            )
            recordAuditLog(
                actionType = "TOGGLE_AUTH_EMAIL",
                targetSummary = existing?.email ?: emailKey.take(12),
                details = if (active) "Ativado." else "Desativado."
            )
            return Result.success(Unit)
        }
        return try {
            getDb().collection("authorized_accounts").document(emailKey)
                .update(
                    mapOf(
                        "active" to active,
                        "updatedAtMillis" to now,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            recordAuditLog(
                actionType = "TOGGLE_AUTH_EMAIL",
                targetSummary = existing?.email ?: emailKey.take(12),
                details = if (active) "Ativado." else "Desativado."
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "authorized_accounts/$emailKey")
            Result.failure(e)
        }
    }

    suspend fun removeAuthorizedAccount(emailKey: String): Result<Unit> {
        runCatching { requireAdminUid() }.getOrElse { return Result.failure(it) }
        if (emailKey.isBlank()) return Result.failure(IllegalArgumentException("INVALID_KEY"))
        val existing = _authorizedAccounts.value.find { it.emailKey == emailKey }
        if (existing != null && isBootstrapEmail(existing.email)) {
            return Result.failure(IllegalStateException("CANNOT_REMOVE_BOOTSTRAP_ADMIN"))
        }
        if (!useCloudSync) {
            _authorizedAccounts.value = _authorizedAccounts.value.filterNot { it.emailKey == emailKey }
            recordAuditLog(
                actionType = "REMOVE_AUTH_EMAIL",
                targetSummary = existing?.email ?: emailKey.take(12),
                details = "Removido da lista de autorizados."
            )
            return Result.success(Unit)
        }
        return try {
            getDb().collection("authorized_accounts").document(emailKey).delete().await()
            recordAuditLog(
                actionType = "REMOVE_AUTH_EMAIL",
                targetSummary = existing?.email ?: emailKey.take(12),
                details = "Removido da lista de autorizados."
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "authorized_accounts/$emailKey")
            Result.failure(e)
        }
    }

    fun setAuthorizedAccountsForTests(list: List<AuthorizedAccount>) {
        _authorizedAccounts.value = list
    }

    fun setUserHistoryForTests(uid: String, records: List<HistoryRecord>) {
        if (uid.isNotBlank()) {
            testUserHistories[uid] = records
        }
    }

    fun setAnalyticsSessionsForTests(sessions: List<AnalyticsSessionRecord>) {
        _adminAnalyticsSessions.value = sessions
        _adminReportsSnapshot.value = AdminReportsContextBuilder.buildSnapshot(
            allUsers = allUsersFlow.value,
            sessions = sessions
        )
    }

    fun setAdminsForTests(admins: List<AdminMember>) {
        _adminsList.value = admins
        recomputeAdminStatus()
    }

    fun setSystemControlForTests(state: SystemControlState) {
        _systemControlState.value = state
    }

    fun setDenunciasForTests(list: List<DenunciaRecord>) {
        _denunciasList.value = list
    }
}
