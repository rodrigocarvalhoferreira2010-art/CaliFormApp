package com.example.caliform.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.caliform.model.DirectChatMessage
import com.example.ui.theme.CaliSurfaceCard
import com.example.ui.theme.CaliTextMuted
import com.example.ui.theme.CaliTextPrimary
import com.example.ui.theme.CaliThemeOrange
import com.example.ui.theme.CaliThemeRed

object ChatMessageOptions {
    const val CHAT_EDIT_WINDOW_MS: Long = 10L * 60L * 1000L
    const val CHAT_DELETE_WINDOW_MS: Long = 24L * 60L * 60L * 1000L

    fun canEditMessage(
        sentAtMillis: Long,
        nowMillis: Long = System.currentTimeMillis()
    ): Boolean {
        if (sentAtMillis <= 0L) return false
        val elapsed = nowMillis - sentAtMillis
        return elapsed in 0L..CHAT_EDIT_WINDOW_MS
    }

    fun canDeleteMessage(
        sentAtMillis: Long,
        nowMillis: Long = System.currentTimeMillis()
    ): Boolean {
        if (sentAtMillis <= 0L) return false
        val elapsed = nowMillis - sentAtMillis
        return elapsed in 0L..CHAT_DELETE_WINDOW_MS
    }
}

@Composable
fun ChatMessageOptionsMenu(
    message: DirectChatMessage,
    nowMillis: Long,
    expanded: Boolean,
    editLabel: String,
    deleteLabel: String,
    onExpand: () -> Unit,
    onDismiss: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val allowEdit = ChatMessageOptions.canEditMessage(message.timestampMillis, nowMillis)
    val allowDelete = ChatMessageOptions.canDeleteMessage(message.timestampMillis, nowMillis)

    if (!allowEdit && !allowDelete) return

    Box(modifier = modifier) {
        IconButton(
            onClick = onExpand,
            modifier = Modifier
                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                .testTag("chat_message_more_${message.id}")
        ) {
            Icon(
                imageVector = Icons.Default.MoreVert,
                contentDescription = if (allowEdit) editLabel else deleteLabel,
                tint = CaliTextMuted,
                modifier = Modifier.size(18.dp)
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = onDismiss,
            containerColor = CaliSurfaceCard
        ) {
            if (allowEdit) {
                DropdownMenuItem(
                    text = {
                        Text(
                            text = editLabel,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = CaliTextPrimary
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = editLabel,
                            tint = CaliThemeOrange
                        )
                    },
                    onClick = {
                        onDismiss()
                        onEditClick()
                    },
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("chat_action_edit_${message.id}")
                )
            }
            if (allowDelete) {
                DropdownMenuItem(
                    text = {
                        Text(
                            text = deleteLabel,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = CaliThemeRed
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = deleteLabel,
                            tint = CaliThemeRed
                        )
                    },
                    onClick = {
                        onDismiss()
                        onDeleteClick()
                    },
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("chat_action_delete_${message.id}")
                )
            }
        }
    }
}
