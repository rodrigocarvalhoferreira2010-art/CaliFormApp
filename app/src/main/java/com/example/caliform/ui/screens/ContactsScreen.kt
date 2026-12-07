package com.example.caliform.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.caliform.i18n.LocalAppLanguage
import com.example.caliform.i18n.LocalAppStrings
import com.example.caliform.model.EmailSearchResult
import com.example.caliform.model.FriendContact
import com.example.caliform.model.FriendshipStatus
import com.example.caliform.model.UserProfile
import com.example.caliform.ui.components.AthleteAvatar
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
import java.text.SimpleDateFormat
import java.util.Date
import kotlinx.coroutines.launch

@Composable
fun ContactsScreen(
    currentUser: UserProfile,
    friends: List<FriendContact>,
    allUsers: List<UserProfile>,
    onSearchByEmail: suspend (String) -> Result<EmailSearchResult?>,
    onSendFriendRequest: suspend (targetUid: String, targetName: String, targetFotoBase64: String) -> Result<Unit>,
    onAcceptFriendRequest: suspend (friendUid: String) -> Result<Unit>,
    onDeclineFriendRequest: suspend (friendUid: String) -> Result<Unit>,
    onOpenChat: (friendUid: String) -> Unit,
    onOpenPublicProfile: (targetUid: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val language = LocalAppLanguage.current
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var emailQuery by remember { mutableStateOf("") }
    var isSearching by remember { mutableStateOf(false) }
    var searchError by remember { mutableStateOf<String?>(null) }
    var foundAthlete by remember { mutableStateOf<EmailSearchResult?>(null) }
    var hasSearched by remember { mutableStateOf(false) }
    var actionInFlightUid by remember { mutableStateOf<String?>(null) }

    val usersByUid = remember(allUsers) { allUsers.associateBy { it.id } }
    val pendingReceived = remember(friends) {
        friends.filter { it.status == FriendshipStatus.PENDING_RECEIVED }
    }
    val acceptedFriends = remember(friends) {
        friends.filter { it.status == FriendshipStatus.ACCEPTED }
            .sortedWith(
                compareByDescending<FriendContact> { it.lastMessageTimestampMillis }
                    .thenBy { it.friendName.lowercase() }
            )
    }
    val friendByUid = remember(friends) { friends.associateBy { it.friendUid } }

    fun triggerSearch() {
        if (isSearching) return
        isSearching = true
        searchError = null
        foundAthlete = null
        hasSearched = true
        coroutineScope.launch {
            val res = onSearchByEmail(emailQuery)
            res.onSuccess { match ->
                foundAthlete = match
                if (match == null) {
                    searchError = strings.contactsUserNotFound
                }
            }.onFailure { err ->
                searchError = when (err.message) {
                    "INVALID_EMAIL" -> strings.contactsInvalidEmail
                    "SELF_EMAIL" -> strings.contactsSelfSearchError
                    else -> strings.contactsUserNotFound
                }
            }
            isSearching = false
        }
    }

    Scaffold(
        containerColor = CaliSurfaceDark,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        modifier = modifier.testTag("contacts_screen")
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Cabeçalho
            item {
                Column {
                    Text(
                        text = strings.contactsTitle,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Black,
                        color = CaliThemeOrange
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = strings.contactsSubtitle,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = CaliTextSecondary
                    )
                }
            }

            // 2. Cartão de Pesquisa por Email Exato
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CaliSurfaceCard),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, CaliBorder, RoundedCornerShape(18.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = emailQuery,
                                onValueChange = {
                                    emailQuery = it
                                    if (hasSearched) {
                                        searchError = null
                                    }
                                },
                                placeholder = {
                                    Text(
                                        text = strings.contactsSearchPlaceholder,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = CaliTextMuted
                                    )
                                },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Email,
                                    imeAction = ImeAction.Search
                                ),
                                keyboardActions = KeyboardActions(onSearch = { triggerSearch() }),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = CaliThemeOrange,
                                    unfocusedBorderColor = CaliBorder,
                                    focusedTextColor = CaliTextPrimary,
                                    unfocusedTextColor = CaliTextPrimary,
                                    cursorColor = CaliBrightRed
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("contacts_email_input")
                            )

                            Button(
                                onClick = { triggerSearch() },
                                enabled = !isSearching,
                                colors = ButtonDefaults.buttonColors(containerColor = CaliBrightRed),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                                modifier = Modifier
                                    .defaultMinSize(minWidth = 48.dp, minHeight = 52.dp)
                                    .testTag("contacts_search_button")
                            ) {
                                if (isSearching) {
                                    CircularProgressIndicator(
                                        color = Color.White,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(18.dp)
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.Search,
                                        contentDescription = strings.contactsSearchButton,
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }

                        if (isSearching) {
                            Text(
                                text = strings.contactsSearching,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = CaliThemeOrange
                            )
                        } else if (searchError != null) {
                            Text(
                                text = searchError!!,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = CaliTextAccentRed,
                                modifier = Modifier.testTag("contacts_search_error")
                            )
                        }

                        foundAthlete?.let { match ->
                            val livePeer = usersByUid[match.uid]
                            val displayPhoto = livePeer?.fotoBase64.orEmpty()
                            val displayPhotoUrl = livePeer?.fotoUrl.orEmpty()
                            val displayName = livePeer?.name?.ifBlank { match.nome } ?: match.nome
                            val existingRel = friendByUid[match.uid]

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(CaliSurfaceElevated)
                                    .border(1.dp, CaliThemeOrange.copy(alpha = 0.65f), RoundedCornerShape(14.dp))
                                    .padding(12.dp)
                                    .testTag("contacts_search_result_card"),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = strings.contactsUserFoundTitle,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Black,
                                    color = CaliThemeOrange
                                )

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .defaultMinSize(minHeight = 48.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { onOpenPublicProfile(match.uid) }
                                        .padding(4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    AthleteAvatar(
                                        fotoBase64 = displayPhoto,
                                        fotoUrl = displayPhotoUrl,
                                        nome = displayName,
                                        size = 46.dp,
                                        borderColor = CaliBrightRed
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = displayName,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = CaliTextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = livePeer?.studentLevel ?: match.email,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = CaliTextSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                when (existingRel?.status) {
                                    FriendshipStatus.ACCEPTED -> {
                                        Button(
                                            onClick = { onOpenChat(match.uid) },
                                            colors = ButtonDefaults.buttonColors(containerColor = CaliBrightRed),
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .defaultMinSize(minHeight = 48.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.Chat,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = strings.contactsAlreadyFriendsLabel,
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
                                                .background(CaliSurfaceDark)
                                                .border(1.dp, CaliBorder, RoundedCornerShape(12.dp))
                                                .padding(12.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = strings.contactsRequestPendingSentLabel,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = CaliThemeOrange
                                            )
                                        }
                                    }
                                    FriendshipStatus.PENDING_RECEIVED -> {
                                        Button(
                                            onClick = {
                                                if (actionInFlightUid == null) {
                                                    actionInFlightUid = match.uid
                                                    coroutineScope.launch {
                                                        onAcceptFriendRequest(match.uid)
                                                        actionInFlightUid = null
                                                    }
                                                }
                                            },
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
                                                text = strings.contactsAcceptButton,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White
                                            )
                                        }
                                    }
                                    null -> {
                                        Button(
                                            onClick = {
                                                if (actionInFlightUid == null) {
                                                    actionInFlightUid = match.uid
                                                    coroutineScope.launch {
                                                        val res = onSendFriendRequest(
                                                            match.uid,
                                                            displayName,
                                                            displayPhoto
                                                        )
                                                        if (res.isSuccess) {
                                                            snackbarHostState.showSnackbar(strings.contactsRequestSentSnack)
                                                        }
                                                        actionInFlightUid = null
                                                    }
                                                }
                                            },
                                            enabled = actionInFlightUid != match.uid,
                                            colors = ButtonDefaults.buttonColors(containerColor = CaliBrightRed),
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .defaultMinSize(minHeight = 48.dp)
                                                .testTag("contacts_send_request_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.PersonAdd,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = strings.contactsSendRequestButton,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 3. Pedidos de Amizade Recebidos
            if (pendingReceived.isNotEmpty()) {
                item {
                    Text(
                        text = "${strings.contactsPendingRequestsHeader} (${pendingReceived.size})",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black,
                        color = CaliBrightRed,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                items(pendingReceived, key = { "pending_${it.friendUid}" }) { req ->
                    val liveUser = usersByUid[req.friendUid]
                    val displayName = liveUser?.name?.ifBlank { req.friendName } ?: req.friendName
                    val displayPhoto = liveUser?.fotoBase64?.ifBlank { req.friendFotoBase64 } ?: req.friendFotoBase64
                    val busy = actionInFlightUid == req.friendUid

                    Card(
                        colors = CardDefaults.cardColors(containerColor = CaliSurfaceCard),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.5.dp, CaliBrightRed.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
                            .testTag("pending_request_card_${req.friendUid}")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onOpenPublicProfile(req.friendUid) },
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AthleteAvatar(
                                    fotoBase64 = displayPhoto,
                                    fotoUrl = liveUser?.fotoUrl.orEmpty(),
                                    nome = displayName,
                                    size = 46.dp,
                                    borderColor = CaliBrightRed
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = displayName,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = CaliTextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = strings.contactsNewFriendReqSub,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = CaliThemeOrange
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Default.GroupAdd,
                                    contentDescription = null,
                                    tint = CaliBrightRed,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = {
                                        if (actionInFlightUid == null) {
                                            actionInFlightUid = req.friendUid
                                            coroutineScope.launch {
                                                onAcceptFriendRequest(req.friendUid)
                                                actionInFlightUid = null
                                            }
                                        }
                                    },
                                    enabled = !busy,
                                    colors = ButtonDefaults.buttonColors(containerColor = CaliBrightRed),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("accept_friend_${req.friendUid}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = strings.contactsAcceptButton,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }

                                OutlinedButton(
                                    onClick = {
                                        if (actionInFlightUid == null) {
                                            actionInFlightUid = req.friendUid
                                            coroutineScope.launch {
                                                onDeclineFriendRequest(req.friendUid)
                                                actionInFlightUid = null
                                            }
                                        }
                                    },
                                    enabled = !busy,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("decline_friend_${req.friendUid}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = null,
                                        tint = CaliTextSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = strings.contactsDeclineButton,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = CaliTextPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 4. Lista de Amigos Aceites
            item {
                Text(
                    text = "${strings.contactsMyFriendsHeader} (${acceptedFriends.size})",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Black,
                    color = CaliThemeOrange,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            if (acceptedFriends.isEmpty()) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CaliSurfaceCard),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, CaliBorder, RoundedCornerShape(18.dp))
                            .testTag("contacts_empty_card")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Groups,
                                contentDescription = null,
                                tint = CaliThemeOrange,
                                modifier = Modifier.size(40.dp)
                            )
                            Text(
                                text = strings.contactsNoFriendsTitle,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = CaliTextPrimary,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = strings.contactsNoFriendsBody,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = CaliTextSecondary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                items(acceptedFriends, key = { "friend_${it.friendUid}" }) { contact ->
                    val liveUser = usersByUid[contact.friendUid]
                    val displayName = liveUser?.name?.ifBlank { contact.friendName } ?: contact.friendName
                    val displayPhoto = liveUser?.fotoBase64?.ifBlank { contact.friendFotoBase64 } ?: contact.friendFotoBase64
                    val timeLabel = if (contact.lastMessageTimestampMillis > 0L) {
                        SimpleDateFormat("HH:mm", language.javaLocale())
                            .format(Date(contact.lastMessageTimestampMillis))
                    } else {
                        ""
                    }

                    Card(
                        colors = CardDefaults.cardColors(containerColor = CaliSurfaceCard),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 68.dp)
                            .border(
                                width = if (contact.unreadCount > 0) 1.5.dp else 1.dp,
                                color = if (contact.unreadCount > 0) CaliBrightRed else CaliBorder,
                                shape = RoundedCornerShape(16.dp)
                            )
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onOpenChat(contact.friendUid) }
                            .testTag("friend_row_${contact.friendUid}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AthleteAvatar(
                                fotoBase64 = displayPhoto,
                                fotoUrl = liveUser?.fotoUrl.orEmpty(),
                                nome = displayName,
                                size = 48.dp,
                                borderColor = CaliBrightRed,
                                onClick = { onOpenPublicProfile(contact.friendUid) }
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = displayName,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = CaliTextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (timeLabel.isNotBlank()) {
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = timeLabel,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (contact.unreadCount > 0) CaliBrightRed else CaliTextMuted
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = contact.lastMessage.ifBlank { strings.contactsTapToChat },
                                    fontSize = 13.sp,
                                    fontWeight = if (contact.unreadCount > 0) FontWeight.Bold else FontWeight.SemiBold,
                                    color = if (contact.unreadCount > 0) CaliTextPrimary else CaliTextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (contact.unreadCount > 0) {
                                Spacer(modifier = Modifier.width(10.dp))
                                Box(
                                    modifier = Modifier
                                        .defaultMinSize(minWidth = 26.dp, minHeight = 26.dp)
                                        .clip(CircleShape)
                                        .background(CaliBrightRed)
                                        .padding(horizontal = 7.dp, vertical = 3.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (contact.unreadCount > 99) "99+" else contact.unreadCount.toString(),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color.White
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
