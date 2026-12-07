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
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import com.example.caliform.data.AdminRepositoryDelegate
import com.example.caliform.i18n.LocalAppStrings
import com.example.caliform.model.AppUserRole
import com.example.caliform.model.AuthorizedAccount
import com.example.ui.theme.CaliBorder
import com.example.ui.theme.CaliSurfaceCard
import com.example.ui.theme.CaliSurfaceDark
import com.example.ui.theme.CaliSurfaceElevated
import com.example.ui.theme.CaliTextMuted
import com.example.ui.theme.CaliTextPrimary
import com.example.ui.theme.CaliTextSecondary
import com.example.ui.theme.CaliThemeOrange
import com.example.ui.theme.CaliThemeRed

@Composable
internal fun AdminAuthorizationTab(
    authorizedAccounts: List<AuthorizedAccount>,
    onAddAuthorizedAccount: (String, AppUserRole) -> Unit,
    onSetAuthorizedAccountActive: (String, Boolean) -> Unit,
    onRemoveAuthorizedAccount: (String) -> Unit
) {
    val strings = LocalAppStrings.current
    var emailInput by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf(AppUserRole.ALUNO) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxSize()
            .testTag("admin_authorization_tab")
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CaliSurfaceCard),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, CaliBorder, RoundedCornerShape(14.dp))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.VerifiedUser,
                            contentDescription = strings.adminAuthTitle,
                            tint = CaliThemeOrange,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = strings.adminAuthTitle,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Black,
                                color = CaliTextPrimary
                            )
                            Text(
                                text = strings.adminAuthSub,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = CaliTextSecondary
                            )
                        }
                    }

                    OutlinedTextField(
                        value = emailInput,
                        onValueChange = { emailInput = it },
                        placeholder = {
                            Text(
                                text = strings.adminAuthEmailHint,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = CaliTextMuted
                            )
                        },
                        singleLine = true,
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
                            .testTag("admin_auth_email_input")
                    )

                    Text(
                        text = strings.adminAuthRoleLabel,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = CaliTextSecondary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            AppUserRole.ALUNO to strings.adminRoleStudentBadge,
                            AppUserRole.PROFESSOR to strings.adminRoleProfessorBadge,
                            AppUserRole.ADM to strings.adminRoleBadge
                        ).forEach { (role, label) ->
                            val isSelected = selectedRole == role
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isSelected) CaliThemeOrange else CaliSurfaceElevated)
                                    .border(
                                        width = 1.dp,
                                        color = if (isSelected) CaliThemeOrange else CaliBorder,
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .clickable { selectedRole = role }
                                    .padding(horizontal = 8.dp, vertical = 10.dp)
                                    .testTag("admin_auth_role_chip_${role.name.lowercase()}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.White else CaliTextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    Button(
                        onClick = {
                            val trimmed = emailInput.trim()
                            if (trimmed.isNotEmpty()) {
                                onAddAuthorizedAccount(trimmed, selectedRole)
                                emailInput = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CaliThemeRed),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("admin_auth_add_button")
                    ) {
                        Text(
                            text = strings.adminAuthAddBtn,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = "${strings.adminAuthListTitle} (${authorizedAccounts.size})",
                fontSize = 14.sp,
                fontWeight = FontWeight.Black,
                color = CaliThemeOrange
            )
        }

        if (authorizedAccounts.isEmpty()) {
            item {
                Text(
                    text = strings.adminAuthEmpty,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = CaliTextSecondary
                )
            }
        } else {
            items(authorizedAccounts, key = { it.emailKey }) { account ->
                val isBootstrap = AdminRepositoryDelegate.isBootstrapEmail(account.email)
                val roleLabel = when (account.presetRole) {
                    AppUserRole.ADM -> strings.adminRoleBadge
                    AppUserRole.PROFESSOR -> strings.adminRoleProfessorBadge
                    AppUserRole.ALUNO -> strings.adminRoleStudentBadge
                }
                val activeGreen = Color(0xFF22C55E)
                val statusColor = if (account.active) activeGreen else CaliThemeRed
                val statusText = if (account.active) strings.adminAuthStatusActive else strings.adminAuthStatusRevoked

                Card(
                    colors = CardDefaults.cardColors(containerColor = CaliSurfaceCard),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, statusColor.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
                        .testTag("admin_auth_item_${account.emailKey}")
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = account.email,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Black,
                                    color = CaliTextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                val badgeLine = if (isBootstrap) {
                                    "$roleLabel • $statusText • ${strings.adminAuthBootstrapBadge}"
                                } else {
                                    "$roleLabel • $statusText"
                                }
                                Text(
                                    text = badgeLine,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = statusColor
                                )
                            }

                            if (!isBootstrap) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedButton(
                                        onClick = { onSetAuthorizedAccountActive(account.emailKey, !account.active) },
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                            .testTag("admin_auth_toggle_${account.emailKey}")
                                    ) {
                                        Text(
                                            text = if (account.active) strings.adminAuthToggleRevoke else strings.adminAuthToggleActivate,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = CaliTextPrimary
                                        )
                                    }

                                    IconButton(
                                        onClick = { onRemoveAuthorizedAccount(account.emailKey) },
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("admin_auth_remove_${account.emailKey}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = strings.adminAuthRemoveBtn,
                                            tint = CaliThemeRed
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
}
