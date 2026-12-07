package com.example.caliform.ui.screens

import android.os.Build
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.caliform.i18n.LocalAppLanguage
import com.example.caliform.i18n.LocalAppStrings
import com.example.caliform.model.DirectChatMessage
import com.example.caliform.model.FriendContact
import com.example.caliform.model.FriendshipStatus
import com.example.caliform.model.SystemControlState
import com.example.caliform.model.UserProfile
import com.example.caliform.ui.components.AthleteAvatar
import com.example.caliform.ui.components.ChatMessageOptions
import com.example.caliform.ui.components.ChatMessageOptionsMenu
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
import java.text.SimpleDateFormat
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ChatScreen(
    currentUser: UserProfile,
    friendUid: String,
    friends: List<FriendContact>,
    allUsers: List<UserProfile>,
    messages: List<DirectChatMessage>,
    onBack: () -> Unit,
    onOpenPublicProfile: (String) -> Unit,
    onSendMessage: suspend (friendUid: String, text: String) -> Result<Unit>,
    onEditMessage: suspend (friendUid: String, messageId: String, newText: String) -> Result<Unit> = { _, _, _ -> Result.success(Unit) },
    onDeleteMessage: suspend (friendUid: String, messageId: String) -> Result<Unit> = { _, _ -> Result.success(Unit) },
    systemControlState: SystemControlState = SystemControlState(),
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val language = LocalAppLanguage.current
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val listState = rememberLazyListState()

    var draftText by remember { mutableStateOf("") }
    var isSending by remember { mutableStateOf(false) }
    var expandedMenuMsgId by remember { mutableStateOf<String?>(null) }
    var editingMessage by remember { mutableStateOf<DirectChatMessage?>(null) }
    var editingDraft by remember { mutableStateOf("") }
    var deletingMessage by remember { mutableStateOf<DirectChatMessage?>(null) }
    var isMutatingMessage by remember { mutableStateOf(false) }
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    val contact = remember(friends, friendUid) {
        friends.find { it.friendUid == friendUid }
    }
    val liveUser = remember(allUsers, friendUid) {
        allUsers.find { it.id == friendUid }
    }
    val friendName = liveUser?.name?.ifBlank { contact?.friendName }
        ?: contact?.friendName
        ?: "Atleta CaliForm"
    val friendPhoto = liveUser?.fotoBase64?.ifBlank { contact?.friendFotoBase64 }
        ?: contact?.friendFotoBase64
        ?: ""
    val friendPhotoUrl = liveUser?.fotoUrl.orEmpty()
    val isAcceptedFriend = contact?.status == FriendshipStatus.ACCEPTED
    val isChatLocked = systemControlState.chatsBloqueados
    val canInteractChat = isAcceptedFriend && !isChatLocked

    LaunchedEffect(Unit) {
        while (true) {
            delay(15_000L)
            nowMillis = System.currentTimeMillis()
        }
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            nowMillis = System.currentTimeMillis()
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    fun sendCurrentDraft() {
        val text = draftText.trim()
        if (text.isBlank() || isSending || !canInteractChat) return
        isSending = true
        draftText = ""
        coroutineScope.launch {
            val res = onSendMessage(friendUid, text)
            res.onFailure { err ->
                draftText = text
                snackbarHostState.showSnackbar(err.message ?: strings.chatFriendsOnlyNotice)
            }
            isSending = false
        }
    }

    Scaffold(
        containerColor = CaliSurfaceDark,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .testTag("chat_screen")
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // ================= TOP BAR CLICÁVEL =================
            Surface(
                color = CaliSurfaceCard,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(width = 1.dp, color = CaliBorder)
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
                            .testTag("chat_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = strings.backDesc,
                            tint = CaliTextPrimary
                        )
                    }

                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onOpenPublicProfile(friendUid) }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                            .testTag("chat_topbar_profile_button"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AthleteAvatar(
                            fotoBase64 = friendPhoto,
                            fotoUrl = friendPhotoUrl,
                            nome = friendName,
                            size = 40.dp,
                            borderColor = CaliBrightRed
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = friendName,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Black,
                                color = CaliTextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = liveUser?.studentLevel ?: strings.chatOpenProfileDesc,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = CaliThemeOrange,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            if (isChatLocked) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CaliBrightRed.copy(alpha = 0.16f))
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                        .testTag("chat_locked_banner"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = strings.chatLockedBannerTitle,
                        tint = CaliBrightRed,
                        modifier = Modifier.size(18.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.chatLockedBannerTitle,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            color = CaliTextAccentRed
                        )
                        if (systemControlState.chatsBloqueioMotivo.isNotBlank()) {
                            Text(
                                text = systemControlState.chatsBloqueioMotivo,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = CaliTextPrimary
                            )
                        }
                    }
                }
            }

            if (!isAcceptedFriend) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CaliBrightRed.copy(alpha = 0.14f))
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        tint = CaliBrightRed,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = strings.chatFriendsOnlyNotice,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = CaliTextAccentRed
                    )
                }
            }

            // ================= MENSAGENS =================
            if (messages.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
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
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Chat,
                                contentDescription = null,
                                tint = CaliBrightRed,
                                modifier = Modifier.size(36.dp)
                            )
                            Text(
                                text = strings.chatEmptyTitle,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = CaliTextPrimary,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = strings.chatEmptyBody,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = CaliTextSecondary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp),
                    contentPadding = PaddingValues(vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(messages, key = { it.id }) { msg ->
                        val isMine = msg.senderUid == currentUser.id
                        val canEdit = isMine && canInteractChat &&
                            ChatMessageOptions.canEditMessage(msg.timestampMillis, nowMillis)
                        val canDelete = isMine && canInteractChat &&
                            ChatMessageOptions.canDeleteMessage(msg.timestampMillis, nowMillis)
                        val timeFormatted = formatChatMessageTime(msg.timestampMillis, language.javaLocale())
                        val bubbleShape = RoundedCornerShape(
                            topStart = 16.dp,
                            topEnd = 16.dp,
                            bottomStart = if (isMine) 16.dp else 4.dp,
                            bottomEnd = if (isMine) 4.dp else 16.dp
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            if (isMine && isAcceptedFriend && (canEdit || canDelete)) {
                                ChatMessageOptionsMenu(
                                    message = msg,
                                    nowMillis = nowMillis,
                                    expanded = expandedMenuMsgId == msg.id,
                                    editLabel = strings.chatEditMessage,
                                    deleteLabel = strings.chatDeleteMessage,
                                    onExpand = { expandedMenuMsgId = msg.id },
                                    onDismiss = { expandedMenuMsgId = null },
                                    onEditClick = {
                                        editingMessage = msg
                                        editingDraft = msg.text
                                    },
                                    onDeleteClick = { deletingMessage = msg }
                                )
                            }

                            Column(
                                modifier = Modifier
                                    .widthIn(max = 270.dp)
                                    .clip(bubbleShape)
                                    .background(if (isMine) CaliBrightRed else CaliSurfaceCard)
                                    .then(
                                        if (!isMine) {
                                            Modifier.border(1.dp, CaliBorder, bubbleShape)
                                        } else Modifier
                                    )
                                    .then(
                                        if (canEdit || canDelete) {
                                            Modifier.combinedClickable(
                                                onClick = {},
                                                onLongClick = { expandedMenuMsgId = msg.id }
                                            )
                                        } else Modifier
                                    )
                                    .padding(horizontal = 14.dp, vertical = 10.dp)
                                    .testTag("chat_bubble_${msg.id}")
                            ) {
                                Text(
                                    text = msg.text,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isMine) Color.White else CaliTextPrimary,
                                    lineHeight = 19.sp
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.align(Alignment.End),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    if (msg.edited) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(if (isMine) CaliSurfaceCard else CaliSurfaceElevated)
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = strings.chatEditedLabel,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = CaliThemeOrange,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                    Text(
                                        text = timeFormatted,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isMine) Color.White.copy(alpha = 0.9f) else CaliTextMuted
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // ================= BARRA DE ENVIO =================
            Surface(
                color = CaliSurfaceCard,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(width = 1.dp, color = CaliBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = draftText,
                        onValueChange = { if (it.length <= 1000) draftText = it },
                        enabled = canInteractChat,
                        placeholder = {
                            Text(
                                text = if (isChatLocked) strings.chatLockedBannerTitle else strings.chatInputPlaceholder,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = CaliTextMuted
                            )
                        },
                        maxLines = 4,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(onSend = { sendCurrentDraft() }),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CaliThemeOrange,
                            unfocusedBorderColor = CaliBorder,
                            focusedTextColor = CaliTextPrimary,
                            unfocusedTextColor = CaliTextPrimary,
                            cursorColor = CaliBrightRed
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("chat_message_input")
                    )

                    val canSend = canInteractChat && draftText.trim().isNotEmpty() && !isSending
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(if (canSend) CaliBrightRed else CaliSurfaceElevated)
                            .border(
                                1.dp,
                                if (canSend) CaliBrightRed else CaliBorder,
                                CircleShape
                            )
                            .clickable(enabled = canSend) { sendCurrentDraft() }
                            .testTag("chat_send_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = strings.chatSendDesc,
                            tint = if (canSend) Color.White else CaliTextMuted,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }

    editingMessage?.let { targetMsg ->
        AlertDialog(
            onDismissRequest = { if (!isMutatingMessage) editingMessage = null },
            containerColor = CaliSurfaceCard,
            title = {
                Text(
                    text = strings.chatEditDialogTitle,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    color = CaliThemeOrange
                )
            },
            text = {
                OutlinedTextField(
                    value = editingDraft,
                    onValueChange = { if (it.length <= 1000) editingDraft = it },
                    maxLines = 5,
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
                        .testTag("chat_edit_input")
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val trimmed = editingDraft.trim()
                        if (trimmed.isNotEmpty() && !isMutatingMessage) {
                            isMutatingMessage = true
                            coroutineScope.launch {
                                val res = onEditMessage(friendUid, targetMsg.id, trimmed)
                                res.onFailure { err ->
                                    snackbarHostState.showSnackbar(err.message ?: strings.saveErrorFallback)
                                }
                                isMutatingMessage = false
                                editingMessage = null
                            }
                        }
                    },
                    enabled = editingDraft.trim().isNotEmpty() && !isMutatingMessage,
                    colors = ButtonDefaults.buttonColors(containerColor = CaliThemeRed),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("chat_edit_save_button")
                ) {
                    Text(
                        text = strings.chatEditSaveAction,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { if (!isMutatingMessage) editingMessage = null },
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

    deletingMessage?.let { targetMsg ->
        AlertDialog(
            onDismissRequest = { if (!isMutatingMessage) deletingMessage = null },
            containerColor = CaliSurfaceCard,
            title = {
                Text(
                    text = strings.chatDeleteDialogTitle,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    color = CaliTextPrimary
                )
            },
            text = {
                Text(
                    text = strings.chatDeleteDialogBody,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = CaliTextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (!isMutatingMessage) {
                            isMutatingMessage = true
                            coroutineScope.launch {
                                val res = onDeleteMessage(friendUid, targetMsg.id)
                                res.onFailure { err ->
                                    snackbarHostState.showSnackbar(err.message ?: strings.saveErrorFallback)
                                }
                                isMutatingMessage = false
                                deletingMessage = null
                            }
                        }
                    },
                    enabled = !isMutatingMessage,
                    colors = ButtonDefaults.buttonColors(containerColor = CaliThemeRed),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("chat_delete_confirm_button")
                ) {
                    Text(
                        text = strings.chatDeleteConfirmAction,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { if (!isMutatingMessage) deletingMessage = null },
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
}

private fun formatChatMessageTime(timestampMillis: Long, locale: Locale): String {
    val safeMillis = timestampMillis.coerceAtLeast(0L)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        return Instant.ofEpochMilli(safeMillis)
            .atZone(ZoneId.systemDefault())
            .format(DateTimeFormatter.ofPattern("HH:mm", locale))
    }
    return SimpleDateFormat("HH:mm", locale).format(Date(safeMillis))
}
