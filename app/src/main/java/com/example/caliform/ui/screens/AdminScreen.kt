package com.example.caliform.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.caliform.i18n.LocalAppStrings
import com.example.caliform.model.AdminAuditLog
import com.example.caliform.model.AdminChatThreadSummary
import com.example.caliform.model.AdminMember
import com.example.caliform.model.AdminReportMessage
import com.example.caliform.model.AdminReportsSnapshot
import com.example.caliform.model.AdminTab
import com.example.caliform.model.AdminUserFilter
import com.example.caliform.model.AppUserRole
import com.example.caliform.model.AuthorizedAccount
import com.example.caliform.model.DenunciaRecord
import com.example.caliform.model.DenunciaStatus
import com.example.caliform.model.SystemControlState
import com.example.caliform.model.UserDetailedReport
import com.example.caliform.model.UserProfile
import com.example.caliform.ui.components.AdminAccessDeniedView
import com.example.caliform.ui.components.AdminAdjustUserDialog
import com.example.caliform.ui.components.AdminBanReasonDialog
import com.example.caliform.ui.components.AdminDoubleConfirmDeleteDialog
import com.example.caliform.ui.components.AdminOverlayMenuSheet
import com.example.caliform.ui.components.AdminResetRankingDialog
import com.example.ui.theme.CaliBorder
import com.example.ui.theme.CaliSurfaceCard
import com.example.ui.theme.CaliSurfaceDark
import com.example.ui.theme.CaliTextPrimary
import com.example.ui.theme.CaliTextSecondary
import com.example.ui.theme.CaliThemeOrange
import com.example.ui.theme.CaliThemeRed
import kotlinx.coroutines.launch

@Composable
fun AdminScreen(
    isAdmin: Boolean,
    currentUser: UserProfile,
    allUsers: List<UserProfile>,
    userEmails: Map<String, String>,
    adminsList: List<AdminMember>,
    systemState: SystemControlState,
    auditLogs: List<AdminAuditLog>,
    chatThreads: List<AdminChatThreadSummary>,
    onBackHome: () -> Unit,
    onRefreshEmails: suspend () -> Unit,
    onAddAdminByEmail: suspend (String) -> Result<AdminMember>,
    onRevokeAdmin: suspend (String) -> Result<Unit>,
    onBanUsers: suspend (List<String>, String) -> Result<Int>,
    onUnbanUsers: suspend (List<String>) -> Result<Int>,
    onClearUsersProgress: suspend (List<String>) -> Result<Int>,
    onDeleteUsers: suspend (List<String>) -> Result<Int>,
    onAdjustUserScoreAndAchievements: suspend (String, Int, Int, List<String>) -> Result<Unit>,
    onResetGlobalRanking: suspend () -> Result<Int>,
    onSendGlobalBroadcast: suspend (String, String) -> Result<Unit>,
    onSetChatsLocked: suspend (Boolean, String) -> Result<Unit>,
    onUpdatePinnedNotice: suspend (Boolean, String, String) -> Result<Unit>,
    onSetMaintenanceMode: suspend (Boolean, String) -> Result<Unit>,
    onRefreshChatsForModeration: suspend () -> Result<Unit>,
    onDeleteChatMessage: suspend (String, String) -> Result<Unit>,
    reportsSnapshot: AdminReportsSnapshot = AdminReportsSnapshot(),
    reportMessages: List<AdminReportMessage> = emptyList(),
    isReportAiTyping: Boolean = false,
    onRefreshReports: suspend () -> Result<Unit> = { Result.success(Unit) },
    onAskReportsAi: suspend (String) -> Result<Unit> = { Result.success(Unit) },
    onResetReportsAi: () -> Unit = {},
    denunciasList: List<DenunciaRecord> = emptyList(),
    onSetUserRole: suspend (String, AppUserRole) -> Result<Unit> = { _, _ -> Result.success(Unit) },
    onReviewDenuncia: suspend (String, DenunciaStatus, String) -> Result<Unit> = { _, _, _ -> Result.success(Unit) },
    onLoadUserDetailedReport: suspend (String) -> Result<UserDetailedReport> = {
        Result.failure(IllegalStateException("NOT_CONFIGURED"))
    },
    authorizedAccounts: List<AuthorizedAccount> = emptyList(),
    onAddAuthorizedAccount: suspend (String, AppUserRole) -> Result<AuthorizedAccount> = { _, _ ->
        Result.failure(IllegalStateException("NOT_CONFIGURED"))
    },
    onSetAuthorizedAccountActive: suspend (String, Boolean) -> Result<Unit> = { _, _ -> Result.success(Unit) },
    onRemoveAuthorizedAccount: suspend (String) -> Result<Unit> = { Result.success(Unit) },
    modifier: Modifier = Modifier
) {
    if (!isAdmin) {
        AdminAccessDeniedView(onBackHome = onBackHome, modifier = modifier)
        return
    }

    val strings = LocalAppStrings.current
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var activeTab by remember { mutableStateOf(AdminTab.USERS) }
    var showOverlayMenu by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var userFilter by remember { mutableStateOf(AdminUserFilter.ALL) }
    var selectedUids by remember { mutableStateOf(emptySet<String>()) }

    var pendingBanUids by remember { mutableStateOf<List<String>?>(null) }
    var pendingClearUids by remember { mutableStateOf<List<String>?>(null) }
    var pendingDeleteUids by remember { mutableStateOf<List<String>?>(null) }
    var deleteDialogStep by remember { mutableIntStateOf(0) }
    var showResetRankingDialog by remember { mutableStateOf(false) }
    var adjustingUser by remember { mutableStateOf<UserProfile?>(null) }

    LaunchedEffect(Unit) {
        onRefreshEmails()
    }

    LaunchedEffect(activeTab) {
        if (activeTab == AdminTab.REPORTS) {
            onRefreshReports()
        }
    }

    fun showActionResult(result: Result<*>, customErrorMap: Map<String, String> = emptyMap()) {
        coroutineScope.launch {
            result.onSuccess {
                snackbarHostState.showSnackbar(strings.adminActionDoneSnack)
            }.onFailure { err ->
                val mapped = customErrorMap[err.message]
                    ?: when (err.message) {
                        "INVALID_EMAIL" -> strings.contactsInvalidEmail
                        "USER_NOT_FOUND" -> strings.contactsUserNotFound
                        "LAST_ADMIN", "CANNOT_REVOKE_SELF" -> strings.adminCannotRemoveLast
                        "CANNOT_DISABLE_BOOTSTRAP_ADMIN", "CANNOT_REMOVE_BOOTSTRAP_ADMIN" -> strings.adminAuthErrBootstrapProtected
                        else -> err.message ?: strings.saveErrorFallback
                    }
                snackbarHostState.showSnackbar(mapped)
            }
        }
    }

    Scaffold(
        containerColor = CaliSurfaceDark,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        modifier = modifier
            .fillMaxSize()
            .testTag("admin_screen")
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AdminPanelSettings,
                            contentDescription = strings.adminTitle,
                            tint = CaliThemeOrange,
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = strings.adminTitle,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Black,
                                color = CaliTextPrimary
                            )
                            val activePageLabel = when (activeTab) {
                                AdminTab.REPORTS -> strings.adminTabReports
                                AdminTab.AUTHORIZATION -> strings.adminTabAuthorization
                                AdminTab.USERS -> strings.adminTabUsers
                                AdminTab.ADMINS -> strings.adminTabAdmins
                                AdminTab.INCIDENTS -> strings.adminTabIncidents
                                AdminTab.SYSTEM -> strings.adminTabSystem
                                AdminTab.LOGS -> strings.adminTabLogs
                            }
                            Text(
                                text = "${strings.adminSubtitle} • $activePageLabel",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = CaliTextSecondary
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = { showOverlayMenu = true },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .testTag("admin_overlay_menu_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Menu,
                            contentDescription = strings.adminOverlayMenuBtn,
                            tint = CaliThemeOrange,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = strings.adminOverlayMenuBtn,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            color = CaliTextPrimary
                        )
                    }
                }
            }

            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when (activeTab) {
                    AdminTab.USERS -> AdminUsersTab(
                        currentUid = currentUser.id,
                        allUsers = allUsers,
                        userEmails = userEmails,
                        searchQuery = searchQuery,
                        onSearchQueryChange = { searchQuery = it },
                        filter = userFilter,
                        onSelectFilter = { userFilter = it },
                        selectedUids = selectedUids,
                        onToggleSelectUid = { uid ->
                            selectedUids = if (uid in selectedUids) selectedUids - uid else selectedUids + uid
                        },
                        onSelectAllFiltered = { filtered ->
                            selectedUids = filtered.map { it.id }.toSet()
                        },
                        onClearSelection = { selectedUids = emptySet() },
                        onRequestBan = { uids -> pendingBanUids = uids },
                        onUnbanUsers = { uids ->
                            coroutineScope.launch {
                                val res = onUnbanUsers(uids)
                                if (res.isSuccess) selectedUids = emptySet()
                                showActionResult(res)
                            }
                        },
                        onRequestClearProgress = { uids -> pendingClearUids = uids },
                        onRequestDeleteUsers = { uids ->
                            pendingDeleteUids = uids
                            deleteDialogStep = 1
                        },
                        onOpenAdjustUser = { user -> adjustingUser = user },
                        onSetUserRole = { uid, role ->
                            coroutineScope.launch {
                                showActionResult(onSetUserRole(uid, role))
                            }
                        }
                    )

                    AdminTab.ADMINS -> AdminAdminsTab(
                        currentUid = currentUser.id,
                        adminsList = adminsList,
                        onAddAdminByEmail = { email ->
                            coroutineScope.launch {
                                showActionResult(onAddAdminByEmail(email))
                            }
                        },
                        onRevokeAdmin = { uid ->
                            coroutineScope.launch {
                                showActionResult(onRevokeAdmin(uid))
                            }
                        }
                    )

                    AdminTab.SYSTEM -> AdminSystemTab(
                        systemState = systemState,
                        chatThreads = chatThreads,
                        onSendBroadcast = { title, message ->
                            coroutineScope.launch {
                                showActionResult(onSendGlobalBroadcast(title, message))
                            }
                        },
                        onSaveChatLock = { locked, reason ->
                            coroutineScope.launch {
                                showActionResult(onSetChatsLocked(locked, reason))
                            }
                        },
                        onSavePinnedNotice = { active, title, text ->
                            coroutineScope.launch {
                                showActionResult(onUpdatePinnedNotice(active, title, text))
                            }
                        },
                        onSaveMaintenanceMode = { enabled, message ->
                            coroutineScope.launch {
                                showActionResult(onSetMaintenanceMode(enabled, message))
                            }
                        },
                        onOpenResetRankingDialog = { showResetRankingDialog = true },
                        onRefreshChats = {
                            coroutineScope.launch {
                                val res = onRefreshChatsForModeration()
                                if (res.isFailure) showActionResult(res)
                            }
                        },
                        onDeleteChatMessage = { chatId, msgId ->
                            coroutineScope.launch {
                                showActionResult(onDeleteChatMessage(chatId, msgId))
                            }
                        }
                    )

                    AdminTab.LOGS -> AdminLogsTab(logs = auditLogs)

                    AdminTab.INCIDENTS -> AdminDenunciasTab(
                        denuncias = denunciasList,
                        onReviewDenuncia = { denunciaId, newStatus, adminNotes ->
                            coroutineScope.launch {
                                showActionResult(onReviewDenuncia(denunciaId, newStatus, adminNotes))
                            }
                        }
                    )

                    AdminTab.REPORTS -> AdminReportsTab(
                        snapshot = reportsSnapshot,
                        reportMessages = reportMessages,
                        isReportAiTyping = isReportAiTyping,
                        onRefreshReports = {
                            coroutineScope.launch {
                                val res = onRefreshReports()
                                if (res.isFailure) showActionResult(res)
                            }
                        },
                        onAskReportsAi = { question ->
                            coroutineScope.launch {
                                val res = onAskReportsAi(question)
                                if (res.isFailure) showActionResult(res)
                            }
                        },
                        onResetReportsAi = {
                            onResetReportsAi()
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar(strings.adminActionDoneSnack)
                            }
                        },
                        onLoadUserDetailedReport = onLoadUserDetailedReport
                    )

                    AdminTab.AUTHORIZATION -> AdminAuthorizationTab(
                        authorizedAccounts = authorizedAccounts,
                        onAddAuthorizedAccount = { email, role ->
                            coroutineScope.launch {
                                showActionResult(onAddAuthorizedAccount(email, role))
                            }
                        },
                        onSetAuthorizedAccountActive = { emailKey, active ->
                            coroutineScope.launch {
                                showActionResult(onSetAuthorizedAccountActive(emailKey, active))
                            }
                        },
                        onRemoveAuthorizedAccount = { emailKey ->
                            coroutineScope.launch {
                                showActionResult(onRemoveAuthorizedAccount(emailKey))
                            }
                        }
                    )
                }
            }
        }
    }

    AdminOverlayMenuSheet(
        visible = showOverlayMenu,
        activeTab = activeTab,
        openDenunciasCount = denunciasList.count {
            it.status == DenunciaStatus.OPEN || it.status == DenunciaStatus.IN_REVIEW
        },
        onSelectTab = { selected -> activeTab = selected },
        onDismiss = { showOverlayMenu = false }
    )

    pendingBanUids?.let { targets ->
        AdminBanReasonDialog(
            targetCount = targets.size,
            onConfirmBan = { reason ->
                pendingBanUids = null
                coroutineScope.launch {
                    val res = onBanUsers(targets, reason)
                    if (res.isSuccess) selectedUids = emptySet()
                    showActionResult(res)
                }
            },
            onDismiss = { pendingBanUids = null }
        )
    }

    pendingClearUids?.let { targets ->
        AlertDialog(
            onDismissRequest = { pendingClearUids = null },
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
                    text = strings.adminConfirmClearBodyFmt.replace("{count}", targets.size.toString()),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = CaliTextPrimary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val uids = targets
                        pendingClearUids = null
                        coroutineScope.launch {
                            val res = onClearUsersProgress(uids)
                            if (res.isSuccess) selectedUids = emptySet()
                            showActionResult(res)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CaliThemeRed),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("admin_confirm_clear_button")
                ) {
                    Text(strings.adminActionClearData, fontSize = 13.sp, fontWeight = FontWeight.Black, color = Color.White)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { pendingClearUids = null },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text(strings.cancelAction, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = CaliTextSecondary)
                }
            }
        )
    }

    pendingDeleteUids?.let { targets ->
        if (deleteDialogStep > 0) {
            AdminDoubleConfirmDeleteDialog(
                targetCount = targets.size,
                step = deleteDialogStep,
                onAdvanceToStep2 = { deleteDialogStep = 2 },
                onConfirmDelete = {
                    pendingDeleteUids = null
                    deleteDialogStep = 0
                    coroutineScope.launch {
                        val res = onDeleteUsers(targets)
                        if (res.isSuccess) selectedUids = emptySet()
                        showActionResult(res)
                    }
                },
                onDismiss = {
                    pendingDeleteUids = null
                    deleteDialogStep = 0
                }
            )
        }
    }

    if (showResetRankingDialog) {
        AdminResetRankingDialog(
            onConfirmReset = {
                showResetRankingDialog = false
                coroutineScope.launch {
                    showActionResult(onResetGlobalRanking())
                }
            },
            onDismiss = { showResetRankingDialog = false }
        )
    }

    adjustingUser?.let { target ->
        AdminAdjustUserDialog(
            targetUser = target,
            onSave = { totalPts, weeklyPts, manualIds ->
                adjustingUser = null
                coroutineScope.launch {
                    showActionResult(
                        onAdjustUserScoreAndAchievements(target.id, totalPts, weeklyPts, manualIds)
                    )
                }
            },
            onDismiss = { adjustingUser = null }
        )
    }
}
