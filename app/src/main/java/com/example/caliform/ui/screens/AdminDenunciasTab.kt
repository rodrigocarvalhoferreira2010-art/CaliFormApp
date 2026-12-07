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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.caliform.i18n.AppStrings
import com.example.caliform.i18n.LocalAppLanguage
import com.example.caliform.i18n.LocalAppStrings
import com.example.caliform.model.DenunciaFilter
import com.example.caliform.model.DenunciaRecord
import com.example.caliform.model.DenunciaStatus
import com.example.caliform.model.DenunciaType
import com.example.ui.theme.CaliBorder
import com.example.ui.theme.CaliBrightRed
import com.example.ui.theme.CaliSurfaceCard
import com.example.ui.theme.CaliSurfaceDark
import com.example.ui.theme.CaliSurfaceElevated
import com.example.ui.theme.CaliTextMuted
import com.example.ui.theme.CaliTextPrimary
import com.example.ui.theme.CaliTextSecondary
import com.example.ui.theme.CaliThemeOrange
import com.example.ui.theme.CaliThemeRed
import java.text.SimpleDateFormat
import java.util.Date

@Composable
internal fun AdminDenunciasTab(
    denuncias: List<DenunciaRecord>,
    onReviewDenuncia: (denunciaId: String, status: DenunciaStatus, adminNotes: String) -> Unit
) {
    val strings = LocalAppStrings.current
    val lang = LocalAppLanguage.current
    var filter by remember { mutableStateOf(DenunciaFilter.ALL) }
    var reviewingItem by remember { mutableStateOf<DenunciaRecord?>(null) }

    val filtered = remember(denuncias, filter) {
        denuncias.filter { item ->
            when (filter) {
                DenunciaFilter.ALL -> true
                DenunciaFilter.BUGS -> item.type == DenunciaType.BUG
                DenunciaFilter.USERS -> item.type == DenunciaType.USER
                DenunciaFilter.OPEN -> item.status == DenunciaStatus.OPEN || item.status == DenunciaStatus.IN_REVIEW
                DenunciaFilter.RESOLVED -> item.status == DenunciaStatus.RESOLVED || item.status == DenunciaStatus.DISMISSED
            }
        }
    }

    val dateFormatter = remember(lang) {
        SimpleDateFormat("dd/MM/yyyy HH:mm", lang.javaLocale())
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .fillMaxSize()
            .testTag("admin_denuncias_tab")
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.ReportProblem,
                    contentDescription = null,
                    tint = CaliThemeOrange,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = strings.adminDenunciasTitle,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Black,
                    color = CaliTextPrimary
                )
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DenunciaFilterPill(strings.adminDenunciasFilterAll, filter == DenunciaFilter.ALL, "admin_denuncia_filter_all") {
                    filter = DenunciaFilter.ALL
                }
                DenunciaFilterPill(strings.adminDenunciasFilterBugs, filter == DenunciaFilter.BUGS, "admin_denuncia_filter_bugs") {
                    filter = DenunciaFilter.BUGS
                }
                DenunciaFilterPill(strings.adminDenunciasFilterUsers, filter == DenunciaFilter.USERS, "admin_denuncia_filter_users") {
                    filter = DenunciaFilter.USERS
                }
                DenunciaFilterPill(strings.adminDenunciasFilterOpen, filter == DenunciaFilter.OPEN, "admin_denuncia_filter_open") {
                    filter = DenunciaFilter.OPEN
                }
                DenunciaFilterPill(strings.adminDenunciasFilterResolved, filter == DenunciaFilter.RESOLVED, "admin_denuncia_filter_resolved") {
                    filter = DenunciaFilter.RESOLVED
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CaliSurfaceCard),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, CaliBorder, RoundedCornerShape(14.dp))
                ) {
                    Text(
                        text = strings.adminDenunciasEmpty,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = CaliTextSecondary,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(filtered, key = { it.id }) { item ->
                val statusColor = when (item.status) {
                    DenunciaStatus.OPEN -> CaliBrightRed
                    DenunciaStatus.IN_REVIEW -> CaliThemeOrange
                    DenunciaStatus.RESOLVED -> CaliSurfaceElevated
                    DenunciaStatus.DISMISSED -> CaliSurfaceElevated
                }
                Card(
                    colors = CardDefaults.cardColors(containerColor = CaliSurfaceCard),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, CaliBorder, RoundedCornerShape(14.dp))
                        .testTag("admin_denuncia_card_${item.id}")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (item.type == DenunciaType.BUG) Icons.Default.BugReport else Icons.Default.ReportProblem,
                                    contentDescription = null,
                                    tint = if (item.type == DenunciaType.BUG) CaliThemeOrange else CaliBrightRed,
                                    modifier = Modifier.size(16.dp)
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (item.type == DenunciaType.BUG) CaliThemeOrange else CaliThemeRed)
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        text = if (item.type == DenunciaType.BUG) strings.adminDenunciasTypeBug else strings.adminDenunciasTypeUser,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color.White
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(statusColor)
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        text = denunciaStatusLabel(item.status, strings),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (item.status == DenunciaStatus.OPEN || item.status == DenunciaStatus.IN_REVIEW) Color.White else CaliTextPrimary
                                    )
                                }
                            }
                            if (item.createdAtMillis > 0L) {
                                Text(
                                    text = dateFormatter.format(Date(item.createdAtMillis)),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = CaliTextMuted
                                )
                            }
                        }

                        Text(
                            text = item.title,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black,
                            color = CaliTextPrimary
                        )
                        Text(
                            text = item.description,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = CaliTextSecondary
                        )

                        val metaLine = buildString {
                            append(item.reporterName.ifBlank { item.reporterUid.take(8) })
                            if (item.type == DenunciaType.USER && item.targetName.isNotBlank()) {
                                append(" -> ")
                                append(item.targetName)
                            }
                        }
                        Text(
                            text = metaLine,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = CaliThemeOrange
                        )

                        if (item.adminNotes.isNotBlank()) {
                            Text(
                                text = item.adminNotes,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = CaliTextMuted
                            )
                        }

                        OutlinedButton(
                            onClick = { reviewingItem = item },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("admin_review_denuncia_${item.id}")
                        ) {
                            Text(
                                text = strings.adminDenunciasReviewBtn,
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

    reviewingItem?.let { current ->
        var selectedStatus by remember(current.id) { mutableStateOf(current.status) }
        var notesInput by remember(current.id) { mutableStateOf(current.adminNotes) }

        AlertDialog(
            onDismissRequest = { reviewingItem = null },
            containerColor = CaliSurfaceCard,
            title = {
                Text(
                    text = strings.adminDenunciasReviewTitle,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Black,
                    color = CaliThemeOrange
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = current.title,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = CaliTextPrimary
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        DenunciaStatus.entries.forEach { st ->
                            val active = selectedStatus == st
                            Box(
                                modifier = Modifier
                                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (active) CaliThemeOrange else CaliSurfaceElevated)
                                    .border(1.dp, if (active) CaliThemeOrange else CaliBorder, RoundedCornerShape(10.dp))
                                    .clickable { selectedStatus = st }
                                    .padding(horizontal = 10.dp, vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = denunciaStatusLabel(st, strings),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (active) Color.White else CaliTextPrimary
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = notesInput,
                        onValueChange = { notesInput = it },
                        placeholder = {
                            Text(
                                text = strings.adminDenunciasNotesHint,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = CaliTextMuted
                            )
                        },
                        minLines = 2,
                        maxLines = 4,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CaliThemeOrange,
                            unfocusedBorderColor = CaliBorder,
                            focusedTextColor = CaliTextPrimary,
                            unfocusedTextColor = CaliTextPrimary,
                            focusedContainerColor = CaliSurfaceDark,
                            unfocusedContainerColor = CaliSurfaceDark
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_denuncia_notes_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onReviewDenuncia(current.id, selectedStatus, notesInput)
                        reviewingItem = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CaliThemeOrange),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("admin_save_denuncia_review_button")
                ) {
                    Text(
                        text = strings.adminSaveChanges,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { reviewingItem = null },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text(
                        text = strings.cancelAction,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = CaliTextSecondary
                    )
                }
            }
        )
    }
}

@Composable
private fun DenunciaFilterPill(
    label: String,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) CaliThemeOrange else CaliSurfaceCard)
            .border(1.dp, if (selected) CaliThemeOrange else CaliBorder, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = if (selected) Color.White else CaliTextPrimary
        )
    }
}

private fun denunciaStatusLabel(status: DenunciaStatus, strings: AppStrings): String = when (status) {
    DenunciaStatus.OPEN -> strings.adminDenunciasStatusOpen
    DenunciaStatus.IN_REVIEW -> strings.adminDenunciasStatusReview
    DenunciaStatus.RESOLVED -> strings.adminDenunciasStatusResolved
    DenunciaStatus.DISMISSED -> strings.adminDenunciasStatusDismissed
}
