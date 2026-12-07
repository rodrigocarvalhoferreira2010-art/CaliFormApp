package com.example.caliform.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.caliform.i18n.LocalAppLanguage
import com.example.caliform.i18n.LocalAppStrings
import com.example.caliform.model.AdminAuditLog
import com.example.caliform.model.AdminChatThreadSummary
import com.example.caliform.model.AdminMember
import com.example.caliform.model.AdminUserFilter
import com.example.caliform.model.AppUserRole
import com.example.caliform.model.SystemControlState
import com.example.caliform.model.UserProfile
import com.example.caliform.ui.components.AthleteAvatar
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
internal fun AdminUsersTab(
    currentUid: String,
    allUsers: List<UserProfile>,
    userEmails: Map<String, String>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    filter: AdminUserFilter,
    onSelectFilter: (AdminUserFilter) -> Unit,
    selectedUids: Set<String>,
    onToggleSelectUid: (String) -> Unit,
    onSelectAllFiltered: (List<UserProfile>) -> Unit,
    onClearSelection: () -> Unit,
    onRequestBan: (List<String>) -> Unit,
    onUnbanUsers: (List<String>) -> Unit,
    onRequestClearProgress: (List<String>) -> Unit,
    onRequestDeleteUsers: (List<String>) -> Unit,
    onOpenAdjustUser: (UserProfile) -> Unit,
    onSetUserRole: (String, AppUserRole) -> Unit = { _, _ -> }
) {
    val strings = LocalAppStrings.current
    val filteredUsers = remember(allUsers, userEmails, searchQuery, filter) {
        val q = searchQuery.trim().lowercase()
        allUsers.filter { u ->
            val resolvedEmail = userEmails[u.id].orEmpty().ifBlank { u.email }
            val matchesFilter = when (filter) {
                AdminUserFilter.ALL -> true
                AdminUserFilter.ACTIVE -> !u.banido
                AdminUserFilter.BANNED -> u.banido
                AdminUserFilter.STUDENTS -> u.appRole == AppUserRole.ALUNO
                AdminUserFilter.PROFESSORS -> u.appRole == AppUserRole.PROFESSOR
                AdminUserFilter.ADMINS -> u.appRole == AppUserRole.ADM
            }
            val matchesQuery = q.isBlank() ||
                u.name.lowercase().contains(q) ||
                resolvedEmail.lowercase().contains(q) ||
                u.id.lowercase().contains(q)
            matchesFilter && matchesQuery
        }.sortedBy { it.name.lowercase() }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .fillMaxSize()
            .testTag("admin_users_tab")
    ) {
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                singleLine = true,
                leadingIcon = {
                    Icon(Icons.Default.Search, contentDescription = null, tint = CaliThemeOrange)
                },
                placeholder = {
                    Text(
                        text = strings.adminSearchHint,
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
                    focusedContainerColor = CaliSurfaceCard,
                    unfocusedContainerColor = CaliSurfaceCard
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("admin_search_input")
            )
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AdminFilterPill(strings.adminFilterAll, filter == AdminUserFilter.ALL, "admin_filter_all") {
                    onSelectFilter(AdminUserFilter.ALL)
                }
                AdminFilterPill(strings.adminFilterStudents, filter == AdminUserFilter.STUDENTS, "admin_filter_students") {
                    onSelectFilter(AdminUserFilter.STUDENTS)
                }
                AdminFilterPill(strings.adminFilterProfessors, filter == AdminUserFilter.PROFESSORS, "admin_filter_professors") {
                    onSelectFilter(AdminUserFilter.PROFESSORS)
                }
                AdminFilterPill(strings.adminFilterActive, filter == AdminUserFilter.ACTIVE, "admin_filter_active") {
                    onSelectFilter(AdminUserFilter.ACTIVE)
                }
                AdminFilterPill(strings.adminFilterBanned, filter == AdminUserFilter.BANNED, "admin_filter_banned") {
                    onSelectFilter(AdminUserFilter.BANNED)
                }
                AdminFilterPill(strings.adminFilterAdmins, filter == AdminUserFilter.ADMINS, "admin_filter_admins") {
                    onSelectFilter(AdminUserFilter.ADMINS)
                }
            }
        }

        item {
            val allFilteredSelected = filteredUsers.isNotEmpty() && filteredUsers.all { it.id in selectedUids }
            Card(
                colors = CardDefaults.cardColors(containerColor = CaliSurfaceCard),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, CaliBorder, RoundedCornerShape(14.dp))
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = strings.adminSelectedCountFmt.replace("{count}", selectedUids.size.toString()),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            color = CaliThemeOrange
                        )
                        OutlinedButton(
                            onClick = {
                                if (allFilteredSelected || selectedUids.isNotEmpty()) {
                                    onClearSelection()
                                } else {
                                    onSelectAllFiltered(filteredUsers)
                                }
                            },
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("admin_select_all_button")
                        ) {
                            Text(
                                text = if (allFilteredSelected || selectedUids.isNotEmpty()) {
                                    strings.adminClearSelection
                                } else {
                                    strings.adminSelectAll
                                },
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = CaliTextPrimary
                            )
                        }
                    }

                    if (selectedUids.isNotEmpty()) {
                        val targets = selectedUids.toList()
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AdminBatchButton(
                                label = strings.adminActionBan,
                                color = CaliBrightRed,
                                testTag = "admin_batch_ban_button"
                            ) { onRequestBan(targets) }
                            AdminBatchButton(
                                label = strings.adminActionUnban,
                                color = CaliThemeOrange,
                                testTag = "admin_batch_unban_button"
                            ) { onUnbanUsers(targets) }
                            AdminBatchButton(
                                label = strings.adminActionClearData,
                                color = CaliSurfaceElevated,
                                testTag = "admin_batch_clear_button"
                            ) { onRequestClearProgress(targets) }
                            AdminBatchButton(
                                label = strings.adminActionDeleteAccount,
                                color = CaliThemeRed,
                                testTag = "admin_batch_delete_button"
                            ) { onRequestDeleteUsers(targets) }
                        }
                    }
                }
            }
        }

        items(filteredUsers, key = { it.id }) { user ->
            val resolvedEmail = userEmails[user.id].orEmpty().ifBlank { user.email }
            val isSelected = user.id in selectedUids
            val isSelf = user.id == currentUid

            Card(
                colors = CardDefaults.cardColors(containerColor = CaliSurfaceCard),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = if (isSelected) CaliThemeOrange else CaliBorder,
                        shape = RoundedCornerShape(14.dp)
                    )
                    .testTag("admin_user_card_${user.id}")
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = isSelected,
                            onCheckedChange = { onToggleSelectUid(user.id) },
                            colors = CheckboxDefaults.colors(
                                checkedColor = CaliThemeOrange,
                                checkmarkColor = Color.White
                            ),
                            modifier = Modifier
                                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                .testTag("admin_user_checkbox_${user.id}")
                        )
                        AthleteAvatar(
                            fotoBase64 = user.fotoBase64,
                            fotoUrl = user.fotoUrl,
                            nome = user.name,
                            size = 40.dp,
                            borderColor = if (user.banido) CaliBrightRed else CaliThemeOrange
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = user.name,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black,
                                color = CaliTextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (resolvedEmail.isNotBlank()) {
                                Text(
                                    text = resolvedEmail,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = CaliTextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = "${user.weeklyPoints} sem | ${user.rankingPoints} total",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = CaliThemeOrange
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            when (user.appRole) {
                                AppUserRole.ADM -> AdminStatusTag(strings.adminRoleBadge, CaliThemeOrange)
                                AppUserRole.PROFESSOR -> AdminStatusTag(strings.adminRoleProfessorBadge, CaliBrightRed)
                                AppUserRole.ALUNO -> AdminStatusTag(strings.adminRoleStudentBadge, CaliSurfaceElevated)
                            }
                            if (user.banido) {
                                AdminStatusTag(strings.adminBanBadge, CaliBrightRed)
                            } else {
                                AdminStatusTag(strings.adminActiveBadge, CaliSurfaceElevated)
                            }
                        }
                        Row {
                            IconButton(
                                onClick = { onOpenAdjustUser(user) },
                                modifier = Modifier
                                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                    .testTag("admin_adjust_user_${user.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = strings.adminActionAdjustScore,
                                    tint = CaliThemeOrange
                                )
                            }
                            if (!isSelf) {
                                IconButton(
                                    onClick = {
                                        if (user.banido) onUnbanUsers(listOf(user.id))
                                        else onRequestBan(listOf(user.id))
                                    },
                                    modifier = Modifier
                                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                        .testTag("admin_ban_user_${user.id}")
                                ) {
                                    Icon(
                                        imageVector = if (user.banido) Icons.Default.CheckCircle else Icons.Default.Block,
                                        contentDescription = if (user.banido) strings.adminActionUnban else strings.adminActionBan,
                                        tint = if (user.banido) CaliThemeOrange else CaliBrightRed
                                    )
                                }
                            }
                            IconButton(
                                onClick = { onRequestClearProgress(listOf(user.id)) },
                                modifier = Modifier
                                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                    .testTag("admin_clear_user_${user.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CleaningServices,
                                    contentDescription = strings.adminActionClearData,
                                    tint = CaliTextSecondary
                                )
                            }
                            if (!isSelf) {
                                IconButton(
                                    onClick = { onRequestDeleteUsers(listOf(user.id)) },
                                    modifier = Modifier
                                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                        .testTag("admin_delete_user_${user.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.DeleteForever,
                                        contentDescription = strings.adminActionDeleteAccount,
                                        tint = CaliThemeRed
                                    )
                                }
                            }
                        }
                    }

                    if (!isSelf && user.appRole != AppUserRole.ADM) {
                        val nextRole = if (user.appRole == AppUserRole.PROFESSOR) {
                            AppUserRole.ALUNO
                        } else {
                            AppUserRole.PROFESSOR
                        }
                        val toggleLabel = if (user.appRole == AppUserRole.PROFESSOR) {
                            strings.adminToggleRoleToStudent
                        } else {
                            strings.adminToggleRoleToProfessor
                        }
                        OutlinedButton(
                            onClick = { onSetUserRole(user.id, nextRole) },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("admin_toggle_role_${user.id}")
                        ) {
                            Text(
                                text = toggleLabel,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = CaliThemeOrange
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun AdminAdminsTab(
    currentUid: String,
    adminsList: List<AdminMember>,
    onAddAdminByEmail: (String) -> Unit,
    onRevokeAdmin: (String) -> Unit
) {
    val strings = LocalAppStrings.current
    var emailInput by remember { mutableStateOf("") }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxSize()
            .testTag("admin_admins_tab")
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CaliSurfaceCard),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, CaliBorder, RoundedCornerShape(16.dp))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.PersonAdd,
                            contentDescription = strings.adminAddAdmTitle,
                            tint = CaliThemeOrange,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.adminAddAdmTitle,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black,
                            color = CaliThemeOrange
                        )
                    }
                    Text(
                        text = strings.adminAddAdmSub,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = CaliTextSecondary
                    )
                    OutlinedTextField(
                        value = emailInput,
                        onValueChange = { emailInput = it },
                        singleLine = true,
                        placeholder = {
                            Text(
                                text = strings.adminAddAdmEmailHint,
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
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("admin_add_email_input")
                    )
                    Button(
                        onClick = {
                            val clean = emailInput.trim()
                            onAddAdminByEmail(clean)
                            emailInput = ""
                        },
                        enabled = emailInput.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = CaliThemeRed),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("admin_add_submit_button")
                    ) {
                        Text(
                            text = strings.adminAddAdmButton,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = strings.adminCurrentAdminsTitle,
                fontSize = 14.sp,
                fontWeight = FontWeight.Black,
                color = CaliTextPrimary
            )
        }

        items(adminsList, key = { it.uid }) { admin ->
            val canRevoke = adminsList.size > 1 && admin.uid != currentUid
            Card(
                colors = CardDefaults.cardColors(containerColor = CaliSurfaceCard),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, CaliBorder, RoundedCornerShape(14.dp))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AdminPanelSettings,
                            contentDescription = null,
                            tint = CaliThemeOrange,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = admin.nome,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black,
                                color = CaliTextPrimary
                            )
                            Text(
                                text = admin.email,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = CaliTextSecondary
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = { onRevokeAdmin(admin.uid) },
                        enabled = canRevoke,
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("admin_revoke_button_${admin.uid}")
                    ) {
                        Text(
                            text = strings.adminRevokeButton,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (canRevoke) CaliTextAccentRed else CaliTextSecondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun AdminSystemTab(
    systemState: SystemControlState,
    chatThreads: List<AdminChatThreadSummary>,
    onSendBroadcast: (title: String, message: String) -> Unit,
    onSaveChatLock: (locked: Boolean, reason: String) -> Unit,
    onSavePinnedNotice: (active: Boolean, title: String, text: String) -> Unit,
    onSaveMaintenanceMode: (enabled: Boolean, message: String) -> Unit,
    onOpenResetRankingDialog: () -> Unit,
    onRefreshChats: () -> Unit,
    onDeleteChatMessage: (chatId: String, messageId: String) -> Unit
) {
    val strings = LocalAppStrings.current
    var broadcastTitle by remember { mutableStateOf("") }
    var broadcastMessage by remember { mutableStateOf("") }
    var chatLocked by remember(systemState.chatsBloqueados) { mutableStateOf(systemState.chatsBloqueados) }
    var chatLockReason by remember(systemState.chatsBloqueioMotivo) { mutableStateOf(systemState.chatsBloqueioMotivo) }
    var noticeActive by remember(systemState.avisoDestaqueAtivo) { mutableStateOf(systemState.avisoDestaqueAtivo) }
    var noticeTitle by remember(systemState.avisoDestaqueTitulo) { mutableStateOf(systemState.avisoDestaqueTitulo) }
    var noticeBody by remember(systemState.avisoDestaqueTexto) { mutableStateOf(systemState.avisoDestaqueTexto) }
    var maintEnabled by remember(systemState.modoManutencao) { mutableStateOf(systemState.modoManutencao) }
    var maintMsg by remember(systemState.manutencaoMensagem) { mutableStateOf(systemState.manutencaoMensagem) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .testTag("admin_system_tab"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Notificacao Global
        AdminSystemSectionCard(title = strings.adminBroadcastTitle, icon = Icons.Default.Campaign) {
            OutlinedTextField(
                value = broadcastTitle,
                onValueChange = { if (it.length <= 120) broadcastTitle = it },
                singleLine = true,
                placeholder = { Text(strings.adminBroadcastTitleHint, fontSize = 13.sp, fontWeight = FontWeight.SemiBold) },
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("admin_broadcast_title_input")
            )
            OutlinedTextField(
                value = broadcastMessage,
                onValueChange = { if (it.length <= 600) broadcastMessage = it },
                placeholder = { Text(strings.adminBroadcastMsgHint, fontSize = 13.sp, fontWeight = FontWeight.SemiBold) },
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("admin_broadcast_msg_input")
            )
            Button(
                onClick = {
                    onSendBroadcast(broadcastTitle, broadcastMessage)
                    broadcastTitle = ""
                    broadcastMessage = ""
                },
                enabled = broadcastTitle.isNotBlank() && broadcastMessage.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = CaliBrightRed),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("admin_broadcast_send_button")
            ) {
                Text(strings.adminBroadcastSendButton, fontSize = 13.sp, fontWeight = FontWeight.Black, color = Color.White)
            }
        }

        // 2. Bloqueio de Chats
        AdminSystemSectionCard(title = strings.adminChatLockTitle, icon = Icons.Default.Lock) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = strings.adminChatLockSub,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = CaliTextSecondary,
                    modifier = Modifier.weight(1f)
                )
                Switch(
                    checked = chatLocked,
                    onCheckedChange = { chatLocked = it },
                    colors = SwitchDefaults.colors(checkedTrackColor = CaliThemeRed),
                    modifier = Modifier.testTag("admin_chat_lock_switch")
                )
            }
            OutlinedTextField(
                value = chatLockReason,
                onValueChange = { if (it.length <= 250) chatLockReason = it },
                placeholder = { Text(strings.adminChatLockReasonHint, fontSize = 13.sp, fontWeight = FontWeight.SemiBold) },
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("admin_chat_lock_reason_input")
            )
            Button(
                onClick = { onSaveChatLock(chatLocked, chatLockReason) },
                colors = ButtonDefaults.buttonColors(containerColor = CaliThemeRed),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("admin_chat_lock_save_button")
            ) {
                Text(strings.adminSaveChanges, fontSize = 13.sp, fontWeight = FontWeight.Black, color = Color.White)
            }
        }

        // 3. Aviso Fixado do Dia
        AdminSystemSectionCard(title = strings.adminPinnedNoticeTitle, icon = Icons.Default.Campaign) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = strings.adminPinnedNoticeTitle,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = CaliTextPrimary
                )
                Switch(
                    checked = noticeActive,
                    onCheckedChange = { noticeActive = it },
                    colors = SwitchDefaults.colors(checkedTrackColor = CaliThemeOrange),
                    modifier = Modifier.testTag("admin_pinned_notice_switch")
                )
            }
            OutlinedTextField(
                value = noticeTitle,
                onValueChange = { if (it.length <= 120) noticeTitle = it },
                placeholder = { Text(strings.adminPinnedNoticeTitleHint, fontSize = 13.sp, fontWeight = FontWeight.SemiBold) },
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
            )
            OutlinedTextField(
                value = noticeBody,
                onValueChange = { if (it.length <= 500) noticeBody = it },
                placeholder = { Text(strings.adminPinnedNoticeBodyHint, fontSize = 13.sp, fontWeight = FontWeight.SemiBold) },
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
            )
            Button(
                onClick = { onSavePinnedNotice(noticeActive, noticeTitle, noticeBody) },
                colors = ButtonDefaults.buttonColors(containerColor = CaliThemeOrange),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("admin_pinned_notice_save_button")
            ) {
                Text(strings.adminPinnedNoticeSaveBtn, fontSize = 13.sp, fontWeight = FontWeight.Black, color = Color.White)
            }
        }

        // 4. Modo de Manutencao
        AdminSystemSectionCard(title = strings.adminMaintenanceTitle, icon = Icons.Default.AdminPanelSettings) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = strings.adminMaintenanceSub,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = CaliTextSecondary,
                    modifier = Modifier.weight(1f)
                )
                Switch(
                    checked = maintEnabled,
                    onCheckedChange = { maintEnabled = it },
                    colors = SwitchDefaults.colors(checkedTrackColor = CaliThemeOrange),
                    modifier = Modifier.testTag("admin_maintenance_switch")
                )
            }
            OutlinedTextField(
                value = maintMsg,
                onValueChange = { if (it.length <= 300) maintMsg = it },
                placeholder = { Text(strings.adminMaintenanceMsgHint, fontSize = 13.sp, fontWeight = FontWeight.SemiBold) },
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
            )
            Button(
                onClick = { onSaveMaintenanceMode(maintEnabled, maintMsg) },
                colors = ButtonDefaults.buttonColors(containerColor = CaliSurfaceElevated),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .border(1.dp, CaliThemeOrange, RoundedCornerShape(10.dp))
                    .testTag("admin_maintenance_save_button")
            ) {
                Text(strings.adminSaveChanges, fontSize = 13.sp, fontWeight = FontWeight.Black, color = CaliTextPrimary)
            }
        }

        // 5. Reiniciar Ranking Global
        AdminSystemSectionCard(title = strings.adminResetRankingTitle, icon = Icons.Default.DeleteForever) {
            Text(
                text = strings.adminResetRankingSub,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = CaliTextSecondary
            )
            Button(
                onClick = onOpenResetRankingDialog,
                colors = ButtonDefaults.buttonColors(containerColor = CaliThemeRed),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("admin_open_reset_ranking_button")
            ) {
                Text(strings.adminResetRankingButton, fontSize = 13.sp, fontWeight = FontWeight.Black, color = Color.White)
            }
        }

        // 6. Moderacao de Mensagens
        AdminSystemSectionCard(title = strings.adminChatModeratorTitle, icon = Icons.Default.Refresh) {
            Text(
                text = strings.adminChatModeratorSub,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = CaliTextSecondary
            )
            OutlinedButton(
                onClick = onRefreshChats,
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("admin_refresh_chats_button")
            ) {
                Text(strings.adminChatModeratorRefresh, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = CaliTextPrimary)
            }
            if (chatThreads.isEmpty()) {
                Text(
                    text = strings.adminChatModeratorEmpty,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = CaliTextSecondary
                )
            } else {
                chatThreads.forEach { thread ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(CaliSurfaceElevated)
                            .border(1.dp, CaliBorder, RoundedCornerShape(10.dp))
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = thread.participantNames.joinToString(" & "),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            color = CaliThemeOrange
                        )
                        thread.messages.take(10).forEach { msg ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = msg.text,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = CaliTextPrimary,
                                    modifier = Modifier.weight(1f),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                IconButton(
                                    onClick = { onDeleteChatMessage(thread.chatId, msg.id) },
                                    modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = strings.chatDeleteMessage,
                                        tint = CaliBrightRed
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun AdminLogsTab(logs: List<AdminAuditLog>) {
    val strings = LocalAppStrings.current
    val locale = LocalAppLanguage.current.javaLocale()

    if (logs.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .testTag("admin_logs_tab"),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = strings.adminLogsEmpty,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = CaliTextSecondary
            )
        }
        return
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .fillMaxSize()
            .testTag("admin_logs_tab")
    ) {
        items(logs, key = { it.id }) { log ->
            val timeStr = remember(log.timestampMillis, locale) {
                SimpleDateFormat("dd/MM/yyyy HH:mm", locale).format(Date(log.timestampMillis))
            }
            Card(
                colors = CardDefaults.cardColors(containerColor = CaliSurfaceCard),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, CaliBorder, RoundedCornerShape(14.dp))
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = log.actionType,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            color = CaliThemeOrange
                        )
                        Text(
                            text = timeStr,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = CaliTextSecondary
                        )
                    }
                    Text(
                        text = "${log.adminName} -> ${log.targetSummary}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = CaliTextPrimary
                    )
                    if (log.details.isNotBlank()) {
                        Text(
                            text = log.details,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = CaliTextSecondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminFilterPill(
    label: String,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) CaliThemeRed else CaliSurfaceCard)
            .border(1.dp, if (selected) CaliThemeRed else CaliBorder, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Black,
            color = if (selected) Color.White else CaliTextPrimary
        )
    }
}

@Composable
private fun AdminBatchButton(
    label: String,
    color: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = color),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .testTag(testTag)
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Black,
            color = if (color == CaliSurfaceElevated) CaliTextPrimary else Color.White
        )
    }
}

@Composable
private fun AdminStatusTag(label: String, bgColor: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bgColor.copy(alpha = 0.22f))
            .border(1.dp, bgColor, RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Black,
            color = if (bgColor == CaliBrightRed) CaliTextAccentRed else CaliTextPrimary
        )
    }
}

@Composable
private fun AdminSystemSectionCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    content: @Composable () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CaliSurfaceCard),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, CaliBorder, RoundedCornerShape(16.dp))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = title, tint = CaliThemeOrange, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black,
                    color = CaliThemeOrange
                )
            }
            content()
        }
    }
}
