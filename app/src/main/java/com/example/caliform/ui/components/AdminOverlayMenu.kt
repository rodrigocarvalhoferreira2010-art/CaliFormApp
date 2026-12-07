package com.example.caliform.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.caliform.i18n.LocalAppStrings
import com.example.caliform.model.AdminTab
import com.example.ui.theme.CaliBorder
import com.example.ui.theme.CaliBrightRed
import com.example.ui.theme.CaliSurfaceCard
import com.example.ui.theme.CaliSurfaceElevated
import com.example.ui.theme.CaliTextPrimary
import com.example.ui.theme.CaliTextSecondary
import com.example.ui.theme.CaliThemeOrange

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminOverlayMenuSheet(
    visible: Boolean,
    activeTab: AdminTab,
    openDenunciasCount: Int,
    onSelectTab: (AdminTab) -> Unit,
    onDismiss: () -> Unit
) {
    if (!visible) return
    val strings = LocalAppStrings.current

    val items: List<Triple<AdminTab, String, ImageVector>> = listOf(
        Triple(AdminTab.REPORTS, strings.adminTabReports, Icons.Default.Analytics),
        Triple(AdminTab.AUTHORIZATION, strings.adminTabAuthorization, Icons.Default.VerifiedUser),
        Triple(AdminTab.USERS, strings.adminTabUsers, Icons.Default.Group),
        Triple(AdminTab.ADMINS, strings.adminTabAdmins, Icons.Default.AdminPanelSettings),
        Triple(AdminTab.INCIDENTS, strings.adminTabIncidents, Icons.Default.ReportProblem),
        Triple(AdminTab.SYSTEM, strings.adminTabSystem, Icons.Default.Tune),
        Triple(AdminTab.LOGS, strings.adminTabLogs, Icons.Default.History)
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = CaliSurfaceCard,
        modifier = Modifier.testTag("admin_overlay_menu_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = strings.adminOverlayMenuTitle,
                fontSize = 17.sp,
                fontWeight = FontWeight.Black,
                color = CaliThemeOrange
            )
            Text(
                text = strings.adminOverlayMenuSub,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = CaliTextSecondary
            )

            Spacer(modifier = Modifier.height(4.dp))

            items.forEach { (tab, label, icon) ->
                val isSelected = tab == activeTab
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 52.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSelected) CaliThemeOrange.copy(alpha = 0.16f) else CaliSurfaceElevated)
                        .border(
                            width = 1.dp,
                            color = if (isSelected) CaliThemeOrange else CaliBorder,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable {
                            onSelectTab(tab)
                            onDismiss()
                        }
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                        .testTag("admin_overlay_item_${tab.name.lowercase()}"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = icon,
                            contentDescription = label,
                            tint = if (isSelected) CaliThemeOrange else CaliTextPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = label,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) CaliThemeOrange else CaliTextPrimary
                        )
                    }

                    if (tab == AdminTab.INCIDENTS && openDenunciasCount > 0) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(CaliBrightRed)
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = openDenunciasCount.toString(),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}
