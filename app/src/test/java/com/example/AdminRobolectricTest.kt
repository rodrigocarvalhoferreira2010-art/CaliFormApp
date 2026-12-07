package com.example

import android.Manifest
import android.app.Application
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.test.core.app.ApplicationProvider
import com.example.caliform.ai.AiResetManager
import com.example.caliform.data.CaliformRepository
import com.example.caliform.i18n.AppLanguage
import com.example.caliform.i18n.LocalAppLanguage
import com.example.caliform.i18n.LocalAppStrings
import com.example.caliform.i18n.stringsFor
import com.example.caliform.model.AdminMember
import com.example.caliform.model.AnalyticsSessionRecord
import com.example.caliform.model.AppUserRole
import com.example.caliform.model.DayPeriod
import com.example.caliform.model.DenunciaRecord
import com.example.caliform.model.DenunciaStatus
import com.example.caliform.model.DenunciaType
import com.example.caliform.model.FriendContact
import com.example.caliform.model.FriendshipStatus
import com.example.caliform.model.SystemControlState
import com.example.caliform.model.UserProfile
import com.example.caliform.notifications.CaliFormNotificationManager
import com.example.caliform.ui.CaliformApp
import com.example.caliform.ui.components.HamburgerTopBar
import com.example.caliform.ui.screens.AdminScreen
import com.example.caliform.ui.screens.AuthScreen
import com.example.caliform.ui.screens.ChatScreen
import com.example.caliform.ui.screens.PublicProfileScreen
import com.example.caliform.ui.screens.SettingsScreen
import com.example.ui.theme.CaliFormTheme
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class AdminRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun makeAthlete(
        uid: String,
        name: String,
        email: String,
        isAdmin: Boolean = false,
        weeklyPoints: Int = 100,
        rankingPoints: Int = 200,
        role: String = if (isAdmin) "admin" else "user"
    ) = UserProfile(
        id = uid,
        name = name,
        email = email,
        studentLevel = "Nível 2 • Intermédio",
        avatarInitial = name.firstOrNull()?.uppercase() ?: "A",
        targetGoal = "Muscle-Up",
        weeklyPoints = weeklyPoints,
        rankingPoints = rankingPoints,
        role = role,
        isAdmin = isAdmin
    )

    @Test
    fun `admin repository operations enforce authorization, last-admin protection, ban, clear, broadcast, and audit logs`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = CaliformRepository(context, useCloudSync = false)
        val adminUser = makeAthlete("uid_admin", "Admin Principal", "rcf.311010@gmail.com", isAdmin = true, weeklyPoints = 300, rankingPoints = 600)
        val studentA = makeAthlete("uid_stu_a", "Diogo Silva", "diogo@caliform.pt", weeklyPoints = 250, rankingPoints = 500)
        val studentB = makeAthlete("uid_stu_b", "Ines Costa", "ines@caliform.pt", weeklyPoints = 150, rankingPoints = 350)

        repo.setLocalUserForTests(adminUser)
        repo.setAllUsersForTests(listOf(adminUser, studentA, studentB))
        repo.setAdminsForTests(
            listOf(AdminMember(uid = "uid_admin", email = "rcf.311010@gmail.com", nome = "Admin Principal"))
        )

        assertTrue(repo.isCurrentUserAdmin.value)

        // 1. Add ADM: valida formato e utilizador inexistente
        val invalidRes = repo.addAdminByEmail("invalido")
        assertTrue(invalidRes.isFailure)
        assertEquals("INVALID_EMAIL", invalidRes.exceptionOrNull()?.message)

        val missingRes = repo.addAdminByEmail("desconhecido@caliform.pt")
        assertTrue(missingRes.isFailure)
        assertEquals("USER_NOT_FOUND", missingRes.exceptionOrNull()?.message)

        // Nao permite remover o ultimo admin ou o proprio
        assertTrue(repo.revokeAdmin("uid_admin").isFailure)

        // Adicionar Diogo normalizando maiusculas/espacos
        val addRes = repo.addAdminByEmail("  DIOGO@CALIFORM.PT ")
        assertTrue(addRes.isSuccess)
        assertEquals(2, repo.adminsList.value.size)
        assertTrue(repo.allUsers.value.first { it.id == "uid_stu_a" }.isAdmin)

        // Revogar Diogo funciona enquanto houver mais que 1 admin
        assertTrue(repo.revokeAdmin("uid_stu_a").isSuccess)
        assertEquals(1, repo.adminsList.value.size)
        assertEquals(false, repo.allUsers.value.first { it.id == "uid_stu_a" }.isAdmin)

        // Agora com apenas 1 admin, tentar revogar admin falha (ou proprio)
        assertTrue(repo.revokeAdmin("uid_admin").isFailure)

        // 2. Banir e desbanir utilizadores
        val banRes = repo.banUsers(listOf("uid_stu_a", "uid_stu_b"), "Violacao das regras")
        assertEquals(2, banRes.getOrNull())
        assertTrue(repo.allUsers.value.first { it.id == "uid_stu_a" }.banido)
        assertEquals("Violacao das regras", repo.allUsers.value.first { it.id == "uid_stu_b" }.banMotivo)

        assertTrue(repo.unbanUsers(listOf("uid_stu_a")).isSuccess)
        assertEquals(false, repo.allUsers.value.first { it.id == "uid_stu_a" }.banido)

        // 3. Limpar dados do aluno
        assertTrue(repo.clearUsersProgress(listOf("uid_stu_a")).isSuccess)
        val clearedA = repo.allUsers.value.first { it.id == "uid_stu_a" }
        assertEquals(0, clearedA.weeklyPoints)
        assertEquals(0, clearedA.rankingPoints)

        // 4. Ajustar pontos e conquistas manuais
        assertTrue(
            repo.adjustUserScoreAndAchievements(
                targetUid = "uid_stu_a",
                newTotalPoints = 900,
                newWeeklyPoints = 420,
                manualAchievementIds = listOf("seq_consistente", "div_mestre")
            ).isSuccess
        )
        val adjustedA = repo.allUsers.value.first { it.id == "uid_stu_a" }
        assertEquals(900, adjustedA.rankingPoints)
        assertEquals(420, adjustedA.weeklyPoints)
        assertEquals(listOf("seq_consistente", "div_mestre"), adjustedA.conquistasManuais)

        // 5. Reset global do ranking
        assertTrue(repo.resetGlobalRanking().isSuccess)
        assertTrue(repo.allUsers.value.all { it.rankingPoints == 0 && it.weeklyPoints == 0 })

        // 6. Bloqueio global de chats impede envio e edicao de mensagens
        assertTrue(repo.setChatsLocked(true, "Manutencao do chat").isSuccess)
        assertTrue(repo.systemControlState.value.chatsBloqueados)

        repo.sendFriendRequest("uid_stu_a", "Diogo Silva")
        repo.acceptFriendRequest("uid_stu_a")
        val blockedSend = repo.sendDirectChatMessage("uid_stu_a", "Teste bloqueado")
        assertTrue(blockedSend.isFailure)

        // 7. Registo de auditoria preenchido cronologicamente
        assertTrue(repo.adminAuditLogs.value.any { it.actionType == "ADD_ADMIN" })
        assertTrue(repo.adminAuditLogs.value.any { it.actionType == "BAN_USERS" })
        assertTrue(repo.adminAuditLogs.value.any { it.actionType == "RESET_GLOBAL_RANKING" })
        assertTrue(repo.adminAuditLogs.value.any { it.actionType == "CHAT_LOCK" })
    }

    @Test
    fun `non admin user cannot see admin entries and receives access denied on direct admin route`() {
        val strings = stringsFor(AppLanguage.PT)
        val regularUser = makeAthlete("uid_regular", "Atleta Normal", "atleta@caliform.pt", isAdmin = false)

        composeRule.setContent {
            CaliFormTheme(darkTheme = true) {
                CompositionLocalProvider(
                    LocalAppLanguage provides AppLanguage.PT,
                    LocalAppStrings provides strings
                ) {
                    HamburgerTopBar(
                        currentUser = regularUser,
                        isExpanded = true,
                        onToggleMenu = {},
                        currentScreen = "workouts",
                        onNavigate = {},
                        onLogout = {},
                        isAdmin = false
                    )
                    SettingsScreen(
                        currentUser = regularUser,
                        currentLanguage = AppLanguage.PT,
                        isDarkTheme = true,
                        onSelectTheme = {},
                        onSelectLanguage = {},
                        onSelectRestSeconds = {},
                        onToggleTimerSound = {},
                        onToggleTimerVibration = {},
                        onToggleKeepScreenOn = {},
                        onToggleHabitualEquipment = {},
                        onSelectBaseLevel = {},
                        onSavePhysicalLimitation = {},
                        onToggleAnonymousRanking = {},
                        isAdmin = false,
                        onLogout = {},
                        onDeleteAccount = { Result.success(Unit) }
                    )
                    AdminScreen(
                        isAdmin = false,
                        currentUser = regularUser,
                        allUsers = listOf(regularUser),
                        userEmails = emptyMap(),
                        adminsList = emptyList(),
                        systemState = SystemControlState(),
                        auditLogs = emptyList(),
                        chatThreads = emptyList(),
                        onBackHome = {},
                        onRefreshEmails = {},
                        onAddAdminByEmail = { Result.failure(IllegalStateException()) },
                        onRevokeAdmin = { Result.failure(IllegalStateException()) },
                        onBanUsers = { _, _ -> Result.failure(IllegalStateException()) },
                        onUnbanUsers = { Result.failure(IllegalStateException()) },
                        onClearUsersProgress = { Result.failure(IllegalStateException()) },
                        onDeleteUsers = { Result.failure(IllegalStateException()) },
                        onAdjustUserScoreAndAchievements = { _, _, _, _ -> Result.failure(IllegalStateException()) },
                        onResetGlobalRanking = { Result.failure(IllegalStateException()) },
                        onSendGlobalBroadcast = { _, _ -> Result.failure(IllegalStateException()) },
                        onSetChatsLocked = { _, _ -> Result.failure(IllegalStateException()) },
                        onUpdatePinnedNotice = { _, _, _ -> Result.failure(IllegalStateException()) },
                        onSetMaintenanceMode = { _, _ -> Result.failure(IllegalStateException()) },
                        onRefreshChatsForModeration = { Result.success(Unit) },
                        onDeleteChatMessage = { _, _ -> Result.failure(IllegalStateException()) }
                    )
                }
            }
        }

        composeRule.onNodeWithTag("menu_admin_item").assertDoesNotExist()
        composeRule.onNodeWithTag("settings_open_admin_button").assertDoesNotExist()
        composeRule.onNodeWithTag("admin_screen").assertDoesNotExist()
        composeRule.onNodeWithTag("admin_access_denied_screen").assertIsDisplayed()
    }

    @Test
    fun `banned user sees banned gate screen and locked chat disables composer`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = CaliformRepository(context, useCloudSync = false)
        val bannedUser = makeAthlete("uid_banned", "Conta Suspensa", "ban@caliform.pt", isAdmin = false)
            .copy(banido = true, banMotivo = "Linguagem impropria no chat")
        repo.setLocalUserForTests(bannedUser)

        composeRule.setContent {
            CaliFormTheme(darkTheme = true) {
                CaliformApp(externalRepository = repo)
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("banned_account_screen").assertIsDisplayed()
        composeRule.onNodeWithText("Linguagem impropria no chat").assertIsDisplayed()
        composeRule.onNodeWithTag("banned_logout_button").assertIsDisplayed()
    }

    @Test
    fun `locked chat displays lock banner and disables message input`() {
        val strings = stringsFor(AppLanguage.PT)
        val me = makeAthlete("uid_me", "Joao", "joao@caliform.pt")
        val friend = makeAthlete("uid_fr", "Ana", "ana@caliform.pt")
        val friends = listOf(
            FriendContact(friendUid = "uid_fr", friendName = "Ana", status = FriendshipStatus.ACCEPTED)
        )

        composeRule.setContent {
            CaliFormTheme(darkTheme = true) {
                CompositionLocalProvider(
                    LocalAppLanguage provides AppLanguage.PT,
                    LocalAppStrings provides strings
                ) {
                    ChatScreen(
                        currentUser = me,
                        friendUid = "uid_fr",
                        friends = friends,
                        allUsers = listOf(me, friend),
                        messages = emptyList(),
                        onBack = {},
                        onOpenPublicProfile = {},
                        onSendMessage = { _, _ -> Result.success(Unit) },
                        systemControlState = SystemControlState(
                            chatsBloqueados = true,
                            chatsBloqueioMotivo = "Chat encerrado temporariamente"
                        )
                    )
                }
            }
        }

        composeRule.onNodeWithTag("chat_locked_banner").assertIsDisplayed()
        composeRule.onNodeWithText("Chat encerrado temporariamente").assertIsDisplayed()
        composeRule.onNodeWithTag("chat_message_input").assertIsNotEnabled()
    }

    @Test
    fun `ai reset manager purges legacy chat_history and isolates coach from admin reports`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val legacyPrefs = context.getSharedPreferences("chat_history", Context.MODE_PRIVATE)
        legacyPrefs.edit().putString("old_prompt", "residuo antigo").commit()
        context.getSharedPreferences("caliform_ai_isolation_store", Context.MODE_PRIVATE).edit().clear().commit()

        val purged = AiResetManager.purgeLegacyResiduesIfNeeded(context)
        assertTrue(purged)
        assertEquals("", context.getSharedPreferences("chat_history", Context.MODE_PRIVATE).getString("old_prompt", ""))
        assertEquals(AiResetManager.CURRENT_ISOLATION_SCHEMA_VERSION, AiResetManager.getIsolationSchemaVersion(context))

        val repo = CaliformRepository(context, useCloudSync = false)
        val adminUser = makeAthlete("uid_adm_rep", "Gestor Parque", "gestor@caliform.pt", isAdmin = true)
        val student = makeAthlete("uid_stu_rep", "Aluno Ativo", "aluno@caliform.pt", isAdmin = false)
        repo.setLocalUserForTests(adminUser)
        repo.setAllUsersForTests(listOf(adminUser, student))
        repo.setAdminsForTests(listOf(AdminMember(uid = "uid_adm_rep", email = "gestor@caliform.pt", nome = "Gestor Parque")))

        val now = System.currentTimeMillis()
        repo.setAnalyticsSessionsForTests(
            listOf(
                AnalyticsSessionRecord(
                    sessionId = "sess_test_1",
                    uid = "uid_stu_rep",
                    dateKey = "2026-12-03",
                    monthKey = "2026-12",
                    yearKey = "2026",
                    periodOfDay = DayPeriod.TARDE,
                    appOpenMinutes = 25,
                    workoutMinutes = 18,
                    workoutsCompleted = 1,
                    startedAtMillis = now
                )
            )
        )

        // IA Coach deve recusar pedidos de relatorio administrativo mesmo quando usada por um admin
        repo.sendUserChatMessage("mostra o relatório mensal da empresa")
        org.robolectric.shadows.ShadowLooper.idleMainLooper()
        val lastCoachMsg = repo.chatMessages.value.last()
        assertTrue(lastCoachMsg.isFromAi)
        assertEquals(null, lastCoachMsg.recommendedWorkout)

        // IA Analista de Relatorios responde com dados exatos da sessao e pode ser reiniciada isoladamente
        val askRes = repo.askAdminReportsAi("Quais os tempos de app aberta e treino?")
        assertTrue(askRes.isSuccess)
        assertEquals(2, repo.adminReportMessages.value.size)
        assertTrue(repo.adminReportMessages.value.last().text.contains("25 min"))

        repo.resetAdminReportsAi()
        assertTrue(repo.adminReportMessages.value.isEmpty())
        assertTrue(repo.chatMessages.value.isNotEmpty())
    }

    @Test
    fun `admin reports tab renders metrics and dispatches analyst queries in compose`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = CaliformRepository(context, useCloudSync = false)
        val adminUser = makeAthlete("uid_adm_ui", "Admin Relatorios", "adm@caliform.pt", isAdmin = true)
        val professorUser = makeAthlete("uid_prof_ui", "Prof Carlos", "prof@caliform.pt", isAdmin = false, role = "professor")
        val studentUser = makeAthlete("uid_stu_ui", "Aluna Maria", "maria@caliform.pt", isAdmin = false, role = "user")
        repo.setLocalUserForTests(adminUser)
        repo.setAllUsersForTests(listOf(adminUser, professorUser, studentUser))
        repo.setAdminsForTests(listOf(AdminMember(uid = "uid_adm_ui", email = "adm@caliform.pt", nome = "Admin Relatorios")))
        repo.setAnalyticsSessionsForTests(
            listOf(
                AnalyticsSessionRecord(
                    sessionId = "sess_adm_ignored",
                    uid = "uid_adm_ui",
                    dateKey = "2026-12-04",
                    monthKey = "2026-12",
                    yearKey = "2026",
                    periodOfDay = DayPeriod.MANHA,
                    appOpenMinutes = 99,
                    workoutMinutes = 80,
                    workoutsCompleted = 2,
                    startedAtMillis = System.currentTimeMillis()
                ),
                AnalyticsSessionRecord(
                    sessionId = "sess_prof_ignored",
                    uid = "uid_prof_ui",
                    dateKey = "2026-12-04",
                    monthKey = "2026-12",
                    yearKey = "2026",
                    periodOfDay = DayPeriod.TARDE,
                    appOpenMinutes = 60,
                    workoutMinutes = 50,
                    workoutsCompleted = 1,
                    startedAtMillis = System.currentTimeMillis()
                ),
                AnalyticsSessionRecord(
                    sessionId = "sess_stu_valid",
                    uid = "uid_stu_ui",
                    dateKey = "2026-12-04",
                    monthKey = "2026-12",
                    yearKey = "2026",
                    periodOfDay = DayPeriod.FIM_DE_TARDE,
                    appOpenMinutes = 42,
                    workoutMinutes = 30,
                    workoutsCompleted = 1,
                    startedAtMillis = System.currentTimeMillis()
                )
            )
        )

        val strings = stringsFor(AppLanguage.PT)
        composeRule.setContent {
            CaliFormTheme(darkTheme = true) {
                CompositionLocalProvider(
                    LocalAppLanguage provides AppLanguage.PT,
                    LocalAppStrings provides strings
                ) {
                    val snapshot = repo.adminReportsSnapshot.value
                    val msgs = repo.adminReportMessages.value
                    AdminScreen(
                        isAdmin = true,
                        currentUser = adminUser,
                        allUsers = listOf(adminUser, professorUser, studentUser),
                        userEmails = emptyMap(),
                        adminsList = repo.adminsList.value,
                        systemState = SystemControlState(),
                        auditLogs = emptyList(),
                        chatThreads = emptyList(),
                        onBackHome = {},
                        onRefreshEmails = {},
                        onAddAdminByEmail = { Result.failure(IllegalStateException()) },
                        onRevokeAdmin = { Result.failure(IllegalStateException()) },
                        onBanUsers = { _, _ -> Result.failure(IllegalStateException()) },
                        onUnbanUsers = { Result.failure(IllegalStateException()) },
                        onClearUsersProgress = { Result.failure(IllegalStateException()) },
                        onDeleteUsers = { Result.failure(IllegalStateException()) },
                        onAdjustUserScoreAndAchievements = { _, _, _, _ -> Result.failure(IllegalStateException()) },
                        onResetGlobalRanking = { Result.failure(IllegalStateException()) },
                        onSendGlobalBroadcast = { _, _ -> Result.failure(IllegalStateException()) },
                        onSetChatsLocked = { _, _ -> Result.failure(IllegalStateException()) },
                        onUpdatePinnedNotice = { _, _, _ -> Result.failure(IllegalStateException()) },
                        onSetMaintenanceMode = { _, _ -> Result.failure(IllegalStateException()) },
                        onRefreshChatsForModeration = { Result.success(Unit) },
                        onDeleteChatMessage = { _, _ -> Result.failure(IllegalStateException()) },
                        reportsSnapshot = snapshot,
                        reportMessages = msgs,
                        onRefreshReports = { repo.refreshAdminReports() },
                        onAskReportsAi = { q -> repo.askAdminReportsAi(q) },
                        onResetReportsAi = { repo.resetAdminReportsAi() },
                        onLoadUserDetailedReport = { uid -> repo.loadUserDetailedReport(uid) }
                    )
                }
            }
        }

        // Apenas o botao unico "Paginas" deve existir (sem botoes soltos)
        composeRule.onNodeWithTag("admin_overlay_menu_button").assertIsDisplayed()
        composeRule.onNodeWithTag("admin_tab_users").assertDoesNotExist()
        composeRule.onNodeWithTag("admin_tab_reports").assertDoesNotExist()
        composeRule.onNodeWithTag("admin_tab_admins").assertDoesNotExist()
        composeRule.onNodeWithTag("admin_tab_system").assertDoesNotExist()
        composeRule.onNodeWithTag("admin_tab_logs").assertDoesNotExist()
        composeRule.onNodeWithTag("admin_tab_incidents").assertDoesNotExist()

        // Navega pelo menu Paginas -> Relatorios
        composeRule.onNodeWithTag("admin_overlay_menu_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("admin_overlay_item_reports").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("admin_reports_tab").assertIsDisplayed()
        composeRule.onNodeWithTag("admin_reports_subtab_adm").assertIsDisplayed()
        composeRule.onNodeWithTag("admin_reports_subtab_prof").assertIsDisplayed()
        composeRule.onNodeWithTag("admin_reports_subtab_aluno").assertIsDisplayed()
        composeRule.onNodeWithTag("admin_reports_students_scope_badge").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("admin_reports_hourly_chart").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("admin_reports_evolution_chart").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("admin_reports_exact_table").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("admin_reports_aluno_legend").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("admin_reports_aluno_text_sorted").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("admin_reports_kpi_grid").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("admin_reports_levels_chart").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("admin_reports_periods_chart").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("admin_reports_input").performScrollTo().performTextInput("Resumo hoje")
        composeRule.onNodeWithTag("admin_reports_ask_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals(2, repo.adminReportMessages.value.size)
        val aiReply = repo.adminReportMessages.value.last().text
        assertTrue(aiReply.contains("42 min"))
        assertEquals(false, aiReply.contains("Propor Treino", ignoreCase = true))
    }

    @Test
    fun `admin reports separates ADM PROF ALUNO subtabs, searches entered students, and opens detailed user profile dialog`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = CaliformRepository(context, useCloudSync = false)
        val admEntered = makeAthlete("uid_adm_1", "Beatriz Admin", "bea@caliform.pt", isAdmin = true, role = "admin")
        val admMissing = makeAthlete("uid_adm_2", "Carlos Admin", "carlos.adm@caliform.pt", isAdmin = true, role = "admin")
        val profEntered = makeAthlete("uid_prof_1", "Prof Tiago", "tiago.prof@caliform.pt", isAdmin = false, role = "professor")
        val stuEntered1 = makeAthlete("uid_stu_1", "Andre Barra", "andre@caliform.pt", isAdmin = false, role = "user")
        val stuEntered2 = makeAthlete("uid_stu_2", "Zoe Paralelas", "zoe@caliform.pt", isAdmin = false, role = "aluno")
        val stuMissing = makeAthlete("uid_stu_3", "Miguel Ausente", "miguel@caliform.pt", isAdmin = false, role = "user")

        repo.setLocalUserForTests(admEntered)
        repo.setAllUsersForTests(listOf(admEntered, admMissing, profEntered, stuEntered1, stuEntered2, stuMissing))
        repo.setAdminsForTests(
            listOf(
                AdminMember("uid_adm_1", "bea@caliform.pt", "Beatriz Admin"),
                AdminMember("uid_adm_2", "carlos.adm@caliform.pt", "Carlos Admin")
            )
        )
        val now = System.currentTimeMillis()
        repo.setAnalyticsSessionsForTests(
            listOf(
                AnalyticsSessionRecord("sa1", "uid_adm_1", "2026-12-04", "2026-12", "2026", DayPeriod.MANHA, 10, 0, 0, now - 30_000L),
                AnalyticsSessionRecord("sp1", "uid_prof_1", "2026-12-04", "2026-12", "2026", DayPeriod.TARDE, 15, 5, 0, now - 20_000L),
                AnalyticsSessionRecord("ss1", "uid_stu_1", "2026-12-04", "2026-12", "2026", DayPeriod.TARDE, 35, 25, 2, now - 10_000L),
                AnalyticsSessionRecord("ss2", "uid_stu_2", "2026-12-04", "2026-12", "2026", DayPeriod.NOITE, 20, 15, 1, now)
            )
        )
        repo.setUserHistoryForTests(
            "uid_stu_1",
            listOf(
                com.example.caliform.model.HistoryRecord(
                    id = "hw1",
                    workoutTitle = "Barra Baixa 1.75m",
                    dateFormatted = "04/12/2026",
                    durationMinutes = 30,
                    completedExerciseNames = listOf("Remada Australiana"),
                    difficulty = com.example.caliform.model.DifficultyLevel.INTERMEDIATE,
                    pointsEarned = 220,
                    timestampMillis = now - 5_000L
                ),
                com.example.caliform.model.HistoryRecord(
                    id = "hw2",
                    workoutTitle = "Solo Forca",
                    dateFormatted = "03/12/2026",
                    durationMinutes = 10,
                    completedExerciseNames = listOf("Flexoes"),
                    difficulty = com.example.caliform.model.DifficultyLevel.BEGINNER,
                    pointsEarned = 80,
                    timestampMillis = now - 86_400_000L
                )
            )
        )

        val strings = stringsFor(AppLanguage.PT)
        composeRule.setContent {
            val snapshot by repo.adminReportsSnapshot.collectAsState()
            val msgs by repo.adminReportMessages.collectAsState()
            CaliFormTheme(darkTheme = true) {
                CompositionLocalProvider(
                    LocalAppLanguage provides AppLanguage.PT,
                    LocalAppStrings provides strings
                ) {
                    AdminScreen(
                        isAdmin = true,
                        currentUser = admEntered,
                        allUsers = repo.allUsers.value,
                        userEmails = emptyMap(),
                        adminsList = repo.adminsList.value,
                        systemState = SystemControlState(),
                        auditLogs = emptyList(),
                        chatThreads = emptyList(),
                        onBackHome = {},
                        onRefreshEmails = {},
                        onAddAdminByEmail = { Result.failure(IllegalStateException()) },
                        onRevokeAdmin = { Result.failure(IllegalStateException()) },
                        onBanUsers = { _, _ -> Result.failure(IllegalStateException()) },
                        onUnbanUsers = { Result.failure(IllegalStateException()) },
                        onClearUsersProgress = { Result.failure(IllegalStateException()) },
                        onDeleteUsers = { Result.failure(IllegalStateException()) },
                        onAdjustUserScoreAndAchievements = { _, _, _, _ -> Result.failure(IllegalStateException()) },
                        onResetGlobalRanking = { Result.failure(IllegalStateException()) },
                        onSendGlobalBroadcast = { _, _ -> Result.failure(IllegalStateException()) },
                        onSetChatsLocked = { _, _ -> Result.failure(IllegalStateException()) },
                        onUpdatePinnedNotice = { _, _, _ -> Result.failure(IllegalStateException()) },
                        onSetMaintenanceMode = { _, _ -> Result.failure(IllegalStateException()) },
                        onRefreshChatsForModeration = { Result.success(Unit) },
                        onDeleteChatMessage = { _, _ -> Result.failure(IllegalStateException()) },
                        reportsSnapshot = snapshot,
                        reportMessages = msgs,
                        onRefreshReports = { repo.refreshAdminReports() },
                        onAskReportsAi = { q -> repo.askAdminReportsAi(q) },
                        onResetReportsAi = { repo.resetAdminReportsAi() },
                        onLoadUserDetailedReport = { uid -> repo.loadUserDetailedReport(uid) }
                    )
                }
            }
        }

        composeRule.onNodeWithTag("admin_overlay_menu_button").performClick()
        composeRule.onNodeWithTag("admin_overlay_item_reports").performClick()
        composeRule.waitForIdle()

        // 1. Sub-aba ADM mostra apenas entradas ADM
        composeRule.onNodeWithTag("admin_reports_subtab_adm").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("admin_reports_adm_hourly_chart").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("admin_reports_adm_legend").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("admin_reports_adm_text_sorted").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("admin_reports_prof_hourly_chart").assertDoesNotExist()

        // 2. Sub-aba PROF mostra apenas entradas PROF
        composeRule.onNodeWithTag("admin_reports_subtab_prof").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("admin_reports_prof_hourly_chart").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("admin_reports_prof_legend").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("admin_reports_prof_text_sorted").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("admin_reports_adm_hourly_chart").assertDoesNotExist()

        // 3. Sub-aba ALUNO tem lista de alunos que entraram com pesquisa no fundo
        composeRule.onNodeWithTag("admin_reports_subtab_aluno").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("admin_reports_entered_students_section").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("admin_reports_entered_student_uid_stu_1").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("admin_reports_entered_student_uid_stu_2").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("admin_reports_entered_student_uid_stu_3").assertDoesNotExist()

        composeRule.onNodeWithTag("admin_reports_student_search_input").performScrollTo().performTextInput("Zoe")
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("admin_reports_entered_student_uid_stu_2").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("admin_reports_entered_student_uid_stu_1").assertDoesNotExist()

        // 4. Blocos separados Verde/Vermelho por papel e clique para abrir perfil completo
        composeRule.onNodeWithTag("admin_reports_status_blocks").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("admin_reports_status_col_adm").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("admin_reports_status_col_prof").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("admin_reports_status_col_aluno").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("admin_reports_user_status_uid_stu_1").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("admin_user_report_profile_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("admin_user_profile_hourly_chart").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("admin_user_profile_line_chart").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("admin_user_profile_workout_stats").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("admin_user_profile_workout_history").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("admin_user_profile_close_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("admin_user_report_profile_dialog").assertDoesNotExist()

        // 5. Clicar num aluno que NAO entrou tambem abre o perfil completo sem erro
        composeRule.onNodeWithTag("admin_reports_user_status_uid_stu_3").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("admin_user_report_profile_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("admin_user_profile_workout_stats").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("admin_user_profile_close_button").performClick()
    }

    @Test
    fun `professor role is blocked from admin entries and direct admin route`() {
        val strings = stringsFor(AppLanguage.PT)
        val professorUser = makeAthlete("uid_prof", "Professor Park", "prof@caliform.pt", isAdmin = false, role = "professor")

        composeRule.setContent {
            CaliFormTheme(darkTheme = true) {
                CompositionLocalProvider(
                    LocalAppLanguage provides AppLanguage.PT,
                    LocalAppStrings provides strings
                ) {
                    HamburgerTopBar(
                        currentUser = professorUser,
                        isExpanded = true,
                        onToggleMenu = {},
                        currentScreen = "workouts",
                        onNavigate = {},
                        onLogout = {},
                        isAdmin = false
                    )
                    SettingsScreen(
                        currentUser = professorUser,
                        currentLanguage = AppLanguage.PT,
                        isDarkTheme = true,
                        onSelectTheme = {},
                        onSelectLanguage = {},
                        onSelectRestSeconds = {},
                        onToggleTimerSound = {},
                        onToggleTimerVibration = {},
                        onToggleKeepScreenOn = {},
                        onToggleHabitualEquipment = {},
                        onSelectBaseLevel = {},
                        onSavePhysicalLimitation = {},
                        onToggleAnonymousRanking = {},
                        isAdmin = false,
                        onLogout = {},
                        onDeleteAccount = { Result.success(Unit) }
                    )
                    AdminScreen(
                        isAdmin = false,
                        currentUser = professorUser,
                        allUsers = listOf(professorUser),
                        userEmails = emptyMap(),
                        adminsList = emptyList(),
                        systemState = SystemControlState(),
                        auditLogs = emptyList(),
                        chatThreads = emptyList(),
                        onBackHome = {},
                        onRefreshEmails = {},
                        onAddAdminByEmail = { Result.failure(IllegalStateException()) },
                        onRevokeAdmin = { Result.failure(IllegalStateException()) },
                        onBanUsers = { _, _ -> Result.failure(IllegalStateException()) },
                        onUnbanUsers = { Result.failure(IllegalStateException()) },
                        onClearUsersProgress = { Result.failure(IllegalStateException()) },
                        onDeleteUsers = { Result.failure(IllegalStateException()) },
                        onAdjustUserScoreAndAchievements = { _, _, _, _ -> Result.failure(IllegalStateException()) },
                        onResetGlobalRanking = { Result.failure(IllegalStateException()) },
                        onSendGlobalBroadcast = { _, _ -> Result.failure(IllegalStateException()) },
                        onSetChatsLocked = { _, _ -> Result.failure(IllegalStateException()) },
                        onUpdatePinnedNotice = { _, _, _ -> Result.failure(IllegalStateException()) },
                        onSetMaintenanceMode = { _, _ -> Result.failure(IllegalStateException()) },
                        onRefreshChatsForModeration = { Result.success(Unit) },
                        onDeleteChatMessage = { _, _ -> Result.failure(IllegalStateException()) }
                    )
                }
            }
        }

        composeRule.onNodeWithTag("menu_admin_item").assertDoesNotExist()
        composeRule.onNodeWithTag("settings_open_admin_button").assertDoesNotExist()
        composeRule.onNodeWithTag("admin_access_denied_screen").assertIsDisplayed()
    }

    @Test
    fun `admin overlay menu navigates to denuncias tab and filters bug reports`() {
        val adminUser = makeAthlete("uid_adm_ov", "Admin Overlay", "adm.ov@caliform.pt", isAdmin = true)
        val bugDenuncia = DenunciaRecord(
            id = "den_bug_1",
            type = DenunciaType.BUG,
            status = DenunciaStatus.OPEN,
            reporterUid = "uid_stu_1",
            reporterName = "Diogo",
            title = "Erro no temporizador",
            description = "O ecra piscou ao pausar"
        )
        val userDenuncia = DenunciaRecord(
            id = "den_usr_1",
            type = DenunciaType.USER,
            status = DenunciaStatus.OPEN,
            reporterUid = "uid_stu_2",
            reporterName = "Ines",
            targetUid = "uid_stu_3",
            targetName = "Carlos",
            title = "Linguagem abusiva",
            description = "Insultos no chat"
        )
        val strings = stringsFor(AppLanguage.PT)

        composeRule.setContent {
            CaliFormTheme(darkTheme = true) {
                CompositionLocalProvider(
                    LocalAppLanguage provides AppLanguage.PT,
                    LocalAppStrings provides strings
                ) {
                    AdminScreen(
                        isAdmin = true,
                        currentUser = adminUser,
                        allUsers = listOf(adminUser),
                        userEmails = emptyMap(),
                        adminsList = emptyList(),
                        systemState = SystemControlState(),
                        auditLogs = emptyList(),
                        chatThreads = emptyList(),
                        onBackHome = {},
                        onRefreshEmails = {},
                        onAddAdminByEmail = { Result.failure(IllegalStateException()) },
                        onRevokeAdmin = { Result.failure(IllegalStateException()) },
                        onBanUsers = { _, _ -> Result.failure(IllegalStateException()) },
                        onUnbanUsers = { Result.failure(IllegalStateException()) },
                        onClearUsersProgress = { Result.failure(IllegalStateException()) },
                        onDeleteUsers = { Result.failure(IllegalStateException()) },
                        onAdjustUserScoreAndAchievements = { _, _, _, _ -> Result.failure(IllegalStateException()) },
                        onResetGlobalRanking = { Result.failure(IllegalStateException()) },
                        onSendGlobalBroadcast = { _, _ -> Result.failure(IllegalStateException()) },
                        onSetChatsLocked = { _, _ -> Result.failure(IllegalStateException()) },
                        onUpdatePinnedNotice = { _, _, _ -> Result.failure(IllegalStateException()) },
                        onSetMaintenanceMode = { _, _ -> Result.failure(IllegalStateException()) },
                        onRefreshChatsForModeration = { Result.success(Unit) },
                        onDeleteChatMessage = { _, _ -> Result.failure(IllegalStateException()) },
                        denunciasList = listOf(bugDenuncia, userDenuncia)
                    )
                }
            }
        }

        composeRule.onNodeWithTag("admin_overlay_menu_button").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("admin_overlay_menu_sheet").assertIsDisplayed()
        composeRule.onNodeWithTag("admin_overlay_item_incidents").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("admin_denuncias_tab").assertIsDisplayed()
        composeRule.onNodeWithTag("admin_denuncia_card_den_bug_1").assertIsDisplayed()
        composeRule.onNodeWithTag("admin_denuncias_tab").performScrollToNode(hasTestTag("admin_denuncia_card_den_usr_1"))
        composeRule.onNodeWithTag("admin_denuncia_card_den_usr_1").assertIsDisplayed()

        composeRule.onNodeWithTag("admin_denuncias_tab").performScrollToNode(hasTestTag("admin_denuncia_filter_bugs"))
        composeRule.onNodeWithTag("admin_denuncia_filter_bugs").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("admin_denuncia_card_den_bug_1").assertIsDisplayed()
        composeRule.onNodeWithTag("admin_denuncia_card_den_usr_1").assertDoesNotExist()
    }

    @Test
    fun `end to end denuncia submission, review, and role toggle update repository and exclude professor from reports`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = CaliformRepository(context, useCloudSync = false)
        val adminUser = makeAthlete("uid_adm_e2e", "Admin Master", "rcf.311010@gmail.com", isAdmin = true)
        val studentUser = makeAthlete("uid_stu_e2e", "Pedro Aluno", "pedro@caliform.pt", isAdmin = false, role = "user")

        repo.setLocalUserForTests(adminUser)
        repo.setAllUsersForTests(listOf(adminUser, studentUser))
        repo.setAdminsForTests(listOf(AdminMember("uid_adm_e2e", "rcf.311010@gmail.com", "Admin Master")))
        repo.setAnalyticsSessionsForTests(
            listOf(
                AnalyticsSessionRecord(
                    "sess_pedro", "uid_stu_e2e", "2026-12-04", "2026-12", "2026",
                    DayPeriod.TARDE, 25, 20, 1, System.currentTimeMillis()
                )
            )
        )
        assertEquals(1, repo.adminReportsSnapshot.value.totalStudentsCount)
        assertEquals(25, repo.adminReportsSnapshot.value.totalAppOpenMinutes)

        // Submeter bug e denuncia de utilizador
        val bugRes = repo.submitDenuncia(DenunciaType.BUG, "Falha de video", "Nao reproduziu no parque")
        assertTrue(bugRes.isSuccess)
        val usrRes = repo.submitDenuncia(DenunciaType.USER, "Spam no chat", "Enviou 15 mensagens", "uid_stu_e2e", "Pedro Aluno")
        assertTrue(usrRes.isSuccess)
        assertEquals(2, repo.denunciasList.value.size)

        // Rever denuncia como admin
        val reviewRes = repo.reviewDenuncia(bugRes.getOrThrow().id, DenunciaStatus.RESOLVED, "Corrigido na v2")
        assertTrue(reviewRes.isSuccess)
        assertEquals(DenunciaStatus.RESOLVED, repo.denunciasList.value.first { it.id == bugRes.getOrThrow().id }.status)
        assertTrue(repo.adminAuditLogs.value.any { it.actionType == "REVIEW_DENUNCIA" })

        // Promover Pedro de Aluno -> Professor: deve ser excluido automaticamente das estatisticas de alunos
        val roleRes = repo.setUserRoleByAdmin("uid_stu_e2e", AppUserRole.PROFESSOR)
        assertTrue(roleRes.isSuccess)
        assertEquals(AppUserRole.PROFESSOR, repo.allUsers.value.first { it.id == "uid_stu_e2e" }.appRole)
        assertEquals(0, repo.adminReportsSnapshot.value.totalStudentsCount)
        assertEquals(0, repo.adminReportsSnapshot.value.totalAppOpenMinutes)
        assertEquals(2, repo.adminReportsSnapshot.value.excludedNonStudentUsersCount)
        assertTrue(repo.adminAuditLogs.value.any { it.actionType == "SET_USER_ROLE" })
    }

    @Test
    fun `public profile admin shortcut visible only for ADM viewing non-self student`() {
        val strings = stringsFor(AppLanguage.PT)
        val adminUser = makeAthlete("uid_adm_pp", "Admin Chefe", "adm.pp@caliform.pt", isAdmin = true)
        val professor = makeAthlete("uid_prof_pp", "Prof Rui", "prof.pp@caliform.pt", isAdmin = false, role = "professor")
        val student = makeAthlete("uid_stu_pp", "Aluno Vasco", "vasco@caliform.pt", isAdmin = false, role = "user")
        val all = listOf(adminUser, professor, student)

        var targetUidState by mutableStateOf(student.id)
        var viewerUserState by mutableStateOf(adminUser)
        var viewerAdminState by mutableStateOf(true)

        composeRule.setContent {
            CaliFormTheme(darkTheme = true) {
                CompositionLocalProvider(LocalAppLanguage provides AppLanguage.PT, LocalAppStrings provides strings) {
                    PublicProfileScreen(
                        targetUid = targetUidState,
                        currentUser = viewerUserState,
                        allUsers = all,
                        leaderboard = emptyList(),
                        friends = emptyList(),
                        onBack = {},
                        onSendFriendRequest = { _, _, _ -> Result.success(Unit) },
                        onAcceptFriendRequest = { Result.success(Unit) },
                        onOpenChat = {},
                        onRemoveFriend = { Result.success(Unit) },
                        isViewerAdmin = viewerAdminState
                    )
                }
            }
        }

        // 1. ADM visualiza aluno -> mostra atalho
        composeRule.onNodeWithTag("public_profile_admin_shortcut_card").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("public_profile_admin_ban_button").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("public_profile_admin_clear_button").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("public_profile_admin_delete_button").performScrollTo().assertIsDisplayed()

        // 2. ADM visualiza Professor -> NAO mostra atalho
        composeRule.runOnIdle {
            targetUidState = professor.id
            viewerUserState = adminUser
            viewerAdminState = true
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("public_profile_admin_shortcut_card").assertDoesNotExist()

        // 3. ADM visualiza a propria conta -> NAO mostra atalho
        composeRule.runOnIdle {
            targetUidState = adminUser.id
            viewerUserState = adminUser
            viewerAdminState = true
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("public_profile_admin_shortcut_card").assertDoesNotExist()

        // 4. Professor ou Aluno visualiza Aluno -> NAO mostra atalho
        composeRule.runOnIdle {
            targetUidState = student.id
            viewerUserState = professor
            viewerAdminState = false
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("public_profile_admin_shortcut_card").assertDoesNotExist()
    }

    @Test
    fun `public profile admin shortcut executes ban unban clear data and delete with confirmation`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = CaliformRepository(context, useCloudSync = false)
        val adminUser = makeAthlete("uid_adm_sc", "Admin Gestor", "rcf.311010@gmail.com", isAdmin = true)
        val student = makeAthlete("uid_stu_sc", "Lucas Barra", "lucas@caliform.pt", weeklyPoints = 220, rankingPoints = 780)
            .copy(
                totalWorkoutsCompleted = 9,
                totalMinutesTrained = 180,
                currentStreakDays = 4,
                missoesIaConcluidas = 3,
                masteredExerciseIds = setOf("pushup_solo")
            )
        repo.setLocalUserForTests(adminUser)
        repo.setAllUsersForTests(listOf(adminUser, student))
        repo.setAdminsForTests(listOf(AdminMember(uid = "uid_adm_sc", email = "rcf.311010@gmail.com", nome = "Admin Gestor")))

        val strings = stringsFor(AppLanguage.PT)
        var didBackAfterDelete = false

        composeRule.setContent {
            val allUsersState by repo.allUsers.collectAsState()
            val currentState by repo.currentUser.collectAsState()
            val isAdminState by repo.isCurrentUserAdmin.collectAsState()
            CaliFormTheme(darkTheme = true) {
                CompositionLocalProvider(LocalAppLanguage provides AppLanguage.PT, LocalAppStrings provides strings) {
                    PublicProfileScreen(
                        targetUid = student.id,
                        currentUser = currentState,
                        allUsers = allUsersState,
                        leaderboard = emptyList(),
                        friends = emptyList(),
                        onBack = { didBackAfterDelete = true },
                        onSendFriendRequest = { _, _, _ -> Result.success(Unit) },
                        onAcceptFriendRequest = { Result.success(Unit) },
                        onOpenChat = {},
                        onRemoveFriend = { Result.success(Unit) },
                        isViewerAdmin = isAdminState,
                        onBanStudent = { uid, reason -> repo.banUsers(listOf(uid), reason) },
                        onUnbanStudent = { uid -> repo.unbanUsers(listOf(uid)) },
                        onClearStudentData = { uid -> repo.clearUsersProgress(listOf(uid)) },
                        onDeleteStudentAccount = { uid -> repo.deleteUsersByAdmin(listOf(uid)) }
                    )
                }
            }
        }

        // 1. Banir aluno com confirmacao e motivo
        composeRule.onNodeWithTag("public_profile_admin_ban_button").performScrollTo().performClick()
        composeRule.onNodeWithTag("admin_ban_reason_input").performTextInput("Conduta inadequada")
        composeRule.onNodeWithTag("admin_confirm_ban_button").performClick()
        composeRule.mainClock.advanceTimeBy(5_000L)
        composeRule.waitForIdle()
        assertTrue(repo.allUsers.value.first { it.id == student.id }.banido)
        composeRule.onNodeWithText(strings.publicProfileAdminUnbanBtn).performScrollTo().assertIsDisplayed()

        // 2. Desbanir aluno com confirmacao
        composeRule.onNodeWithTag("public_profile_admin_ban_button").performScrollTo().performClick()
        composeRule.onNodeWithTag("public_profile_unban_confirm_button").performClick()
        composeRule.mainClock.advanceTimeBy(5_000L)
        composeRule.waitForIdle()
        assertEquals(false, repo.allUsers.value.first { it.id == student.id }.banido)

        // 3. Eliminar dados do aluno mantendo a conta ativa
        composeRule.onNodeWithTag("public_profile_admin_clear_button").performScrollTo().performClick()
        composeRule.onNodeWithTag("public_profile_clear_confirm_button").performClick()
        composeRule.mainClock.advanceTimeBy(5_000L)
        composeRule.waitForIdle()
        val cleared = repo.allUsers.value.firstOrNull { it.id == student.id }
        assertNotNull(cleared)
        assertEquals(0, cleared!!.rankingPoints)
        assertEquals(0, cleared.weeklyPoints)
        assertEquals(0, cleared.totalWorkoutsCompleted)
        assertTrue(cleared.masteredExerciseIds.isEmpty())

        // 4. Eliminar conta com dupla confirmacao
        composeRule.onNodeWithTag("public_profile_admin_delete_button").performScrollTo().performClick()
        composeRule.onNodeWithTag("admin_delete_step1_confirm").performClick()
        composeRule.onNodeWithTag("admin_delete_step2_confirm").performClick()
        composeRule.waitForIdle()
        assertEquals(null, repo.allUsers.value.firstOrNull { it.id == student.id })
        assertTrue(didBackAfterDelete)
    }

    @Test
    fun `notifications and manifest metadata use CF monogram without shield`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        Shadows.shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        val notifManager = app.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val shadowManager = Shadows.shadowOf(notifManager)
        notifManager.cancelAll()

        val sent = CaliFormNotificationManager.showDiagnosticTestNotification(
            context = app,
            locationSummary = "Lisboa, PT",
            zoneId = "Europe/Lisbon"
        )
        assertTrue(sent)

        val posted = shadowManager.allNotifications
        assertTrue(posted.isNotEmpty())
        val notification = posted.last()
        assertEquals(R.drawable.ic_notification_cf, notification.smallIcon.resId)
        assertEquals(0xFFFF0505.toInt(), notification.color)
        assertNotNull(notification.getLargeIcon())

        val appInfo = app.packageManager.getApplicationInfo(
            app.packageName,
            PackageManager.GET_META_DATA
        )
        val fcmDefaultIcon = appInfo.metaData?.getInt("com.google.firebase.messaging.default_notification_icon")
        val fcmDefaultColor = appInfo.metaData?.getInt("com.google.firebase.messaging.default_notification_color")
        assertEquals(R.drawable.ic_notification_cf, fcmDefaultIcon)
        assertEquals(R.color.cali_notification_accent, fcmDefaultColor)
    }

    @Test
    fun `school allowlist blocks unauthorized email, allows authorized email, and triggers mini-ficha onboarding gate`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = CaliformRepository(context, useCloudSync = false)
        val adminUser = makeAthlete("uid_adm_school", "Admin Escola", "rcf.311010@gmail.com", isAdmin = true)
        repo.setLocalUserForTests(adminUser)
        repo.setAdminsForTests(listOf(AdminMember("uid_adm_school", "rcf.311010@gmail.com", "Admin Escola")))
        repo.setAuthorizedAccountsForTests(emptyList())

        // 1. E-mail nao autorizado falha com EMAIL_NOT_AUTHORIZED
        val blockedLogin = repo.signInOrRegisterAuthorizedAccount("intruso@escola.pt", "segredo123")
        assertTrue(blockedLogin.isFailure)
        assertEquals("EMAIL_NOT_AUTHORIZED", blockedLogin.exceptionOrNull()?.message)

        // 2. ADM autoriza aluno na lista branca escolar
        val addedRes = repo.addAuthorizedAccount("novo.aluno@escola.pt", AppUserRole.ALUNO)
        assertTrue(addedRes.isSuccess)
        assertEquals(1, repo.authorizedAccounts.value.size)

        // 3. Aluno autorizado entra e cai na Mini-Ficha obrigatoria (miniFichaConcluida = false)
        val allowedLogin = repo.signInOrRegisterAuthorizedAccount("novo.aluno@escola.pt", "segredo123")
        assertTrue(allowedLogin.isSuccess)
        assertEquals(false, repo.currentUser.value.miniFichaConcluida)

        // 4. UI mostra MiniFichaOnboardingScreen antes da aplicacao principal
        composeRule.setContent {
            CaliFormTheme(darkTheme = true) {
                CaliformApp(externalRepository = repo)
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("mini_ficha_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("onboarding_first_name_input").performTextInput("Marco")
        composeRule.onNodeWithTag("onboarding_last_name_input").performTextInput("Ferreira")
        composeRule.onNodeWithTag("onboarding_dob_input").performTextInput("15/05/2008")
        composeRule.onNodeWithTag("onboarding_plan_4").performScrollTo().performClick()
        composeRule.onNodeWithTag("onboarding_submit_button").performScrollTo().performClick()
        composeRule.waitForIdle()

        assertTrue(repo.currentUser.value.miniFichaConcluida)
        assertEquals("Marco Ferreira", repo.currentUser.value.name)
        assertEquals("4t/s", repo.currentUser.value.planoSemanal)
        composeRule.onNodeWithTag("mini_ficha_screen").assertDoesNotExist()
    }

    @Test
    fun `admin authorization tab adds, toggles, and removes school emails via overlay menu`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = CaliformRepository(context, useCloudSync = false)
        val adminUser = makeAthlete("uid_adm_auth_ui", "Admin Auth", "rcf.311010@gmail.com", isAdmin = true)
        repo.setLocalUserForTests(adminUser)
        repo.setAllUsersForTests(listOf(adminUser))
        repo.setAdminsForTests(listOf(AdminMember("uid_adm_auth_ui", "rcf.311010@gmail.com", "Admin Auth")))
        repo.setAuthorizedAccountsForTests(emptyList())

        val strings = stringsFor(AppLanguage.PT)
        composeRule.setContent {
            val authorizedState by repo.authorizedAccounts.collectAsState()
            CaliFormTheme(darkTheme = true) {
                CompositionLocalProvider(
                    LocalAppLanguage provides AppLanguage.PT,
                    LocalAppStrings provides strings
                ) {
                    AdminScreen(
                        isAdmin = true,
                        currentUser = adminUser,
                        allUsers = repo.allUsers.value,
                        userEmails = emptyMap(),
                        adminsList = repo.adminsList.value,
                        systemState = SystemControlState(),
                        auditLogs = emptyList(),
                        chatThreads = emptyList(),
                        onBackHome = {},
                        onRefreshEmails = {},
                        onAddAdminByEmail = { Result.failure(IllegalStateException()) },
                        onRevokeAdmin = { Result.failure(IllegalStateException()) },
                        onBanUsers = { _, _ -> Result.failure(IllegalStateException()) },
                        onUnbanUsers = { Result.failure(IllegalStateException()) },
                        onClearUsersProgress = { Result.failure(IllegalStateException()) },
                        onDeleteUsers = { Result.failure(IllegalStateException()) },
                        onAdjustUserScoreAndAchievements = { _, _, _, _ -> Result.failure(IllegalStateException()) },
                        onResetGlobalRanking = { Result.failure(IllegalStateException()) },
                        onSendGlobalBroadcast = { _, _ -> Result.failure(IllegalStateException()) },
                        onSetChatsLocked = { _, _ -> Result.failure(IllegalStateException()) },
                        onUpdatePinnedNotice = { _, _, _ -> Result.failure(IllegalStateException()) },
                        onSetMaintenanceMode = { _, _ -> Result.failure(IllegalStateException()) },
                        onRefreshChatsForModeration = { Result.success(Unit) },
                        onDeleteChatMessage = { _, _ -> Result.failure(IllegalStateException()) },
                        authorizedAccounts = authorizedState,
                        onAddAuthorizedAccount = { email, role -> repo.addAuthorizedAccount(email, role) },
                        onSetAuthorizedAccountActive = { key, active -> repo.setAuthorizedAccountActive(key, active) },
                        onRemoveAuthorizedAccount = { key -> repo.removeAuthorizedAccount(key) }
                    )
                }
            }
        }

        composeRule.onNodeWithTag("admin_overlay_menu_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("admin_overlay_item_authorization").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("admin_authorization_tab").assertIsDisplayed()
        composeRule.onNodeWithTag("admin_auth_email_input").performTextInput("aluna.clara@escola.pt")
        composeRule.onNodeWithTag("admin_auth_role_chip_aluno").performClick()
        composeRule.onNodeWithTag("admin_auth_add_button").performClick()
        composeRule.waitForIdle()

        assertEquals(1, repo.authorizedAccounts.value.size)
        val key = repo.authorizedAccounts.value.first().emailKey
        composeRule.onNodeWithTag("admin_authorization_tab")
            .performScrollToNode(hasTestTag("admin_auth_item_$key"))
        composeRule.onNodeWithTag("admin_auth_item_$key").assertIsDisplayed()
        composeRule.onNodeWithTag("admin_authorization_tab")
            .performScrollToNode(hasTestTag("admin_auth_toggle_$key"))
        composeRule.onNodeWithTag("admin_auth_toggle_$key").performClick()
        composeRule.waitForIdle()
        assertEquals(false, repo.authorizedAccounts.value.first().active)

        composeRule.onNodeWithTag("admin_authorization_tab")
            .performScrollToNode(hasTestTag("admin_auth_remove_$key"))
        composeRule.onNodeWithTag("admin_auth_remove_$key").performClick()
        composeRule.waitForIdle()
        assertTrue(repo.authorizedAccounts.value.isEmpty())
    }

    @Test
    fun `page 2 user detailed report and page 3 gender, age, weekly plan and line callout render accurately`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = CaliformRepository(context, useCloudSync = false)
        val adminUser = makeAthlete("uid_adm_p2", "Admin Painel", "rcf.311010@gmail.com", isAdmin = true)
        val studentUser = makeAthlete("uid_stu_p2", "Rita Escola", "rita@escola.pt", isAdmin = false, role = "user")
            .copy(genero = "Feminino", idade = 17, planoSemanal = "3t/s")
        repo.setLocalUserForTests(adminUser)
        repo.setAllUsersForTests(listOf(adminUser, studentUser))
        repo.setAdminsForTests(listOf(AdminMember("uid_adm_p2", "rcf.311010@gmail.com", "Admin Painel")))
        val now = System.currentTimeMillis()
        repo.setAnalyticsSessionsForTests(
            listOf(
                AnalyticsSessionRecord(
                    sessionId = "sess_rita_1",
                    uid = "uid_stu_p2",
                    dateKey = "2026-12-04",
                    monthKey = "2026-12",
                    yearKey = "2026",
                    periodOfDay = DayPeriod.TARDE,
                    appOpenMinutes = 30,
                    workoutMinutes = 25,
                    workoutsCompleted = 1,
                    startedAtMillis = now
                )
            )
        )
        repo.setUserHistoryForTests(
            "uid_stu_p2",
            listOf(
                com.example.caliform.model.HistoryRecord(
                    id = "hr_rita_1",
                    workoutTitle = "Barra Baixa 1.75m",
                    dateFormatted = "04/12/2026",
                    durationMinutes = 25,
                    completedExerciseNames = listOf("Remada Australiana"),
                    difficulty = com.example.caliform.model.DifficultyLevel.INTERMEDIATE,
                    pointsEarned = 200,
                    timestampMillis = now
                )
            )
        )

        val strings = stringsFor(AppLanguage.PT)
        composeRule.setContent {
            val snapshot by repo.adminReportsSnapshot.collectAsState()
            val msgs by repo.adminReportMessages.collectAsState()
            CaliFormTheme(darkTheme = true) {
                CompositionLocalProvider(
                    LocalAppLanguage provides AppLanguage.PT,
                    LocalAppStrings provides strings
                ) {
                    AdminScreen(
                        isAdmin = true,
                        currentUser = adminUser,
                        allUsers = repo.allUsers.value,
                        userEmails = emptyMap(),
                        adminsList = repo.adminsList.value,
                        systemState = SystemControlState(),
                        auditLogs = emptyList(),
                        chatThreads = emptyList(),
                        onBackHome = {},
                        onRefreshEmails = {},
                        onAddAdminByEmail = { Result.failure(IllegalStateException()) },
                        onRevokeAdmin = { Result.failure(IllegalStateException()) },
                        onBanUsers = { _, _ -> Result.failure(IllegalStateException()) },
                        onUnbanUsers = { Result.failure(IllegalStateException()) },
                        onClearUsersProgress = { Result.failure(IllegalStateException()) },
                        onDeleteUsers = { Result.failure(IllegalStateException()) },
                        onAdjustUserScoreAndAchievements = { _, _, _, _ -> Result.failure(IllegalStateException()) },
                        onResetGlobalRanking = { Result.failure(IllegalStateException()) },
                        onSendGlobalBroadcast = { _, _ -> Result.failure(IllegalStateException()) },
                        onSetChatsLocked = { _, _ -> Result.failure(IllegalStateException()) },
                        onUpdatePinnedNotice = { _, _, _ -> Result.failure(IllegalStateException()) },
                        onSetMaintenanceMode = { _, _ -> Result.failure(IllegalStateException()) },
                        onRefreshChatsForModeration = { Result.success(Unit) },
                        onDeleteChatMessage = { _, _ -> Result.failure(IllegalStateException()) },
                        reportsSnapshot = snapshot,
                        reportMessages = msgs,
                        onRefreshReports = { repo.refreshAdminReports() },
                        onAskReportsAi = { q -> repo.askAdminReportsAi(q) },
                        onResetReportsAi = { repo.resetAdminReportsAi() },
                        onLoadUserDetailedReport = { uid -> repo.loadUserDetailedReport(uid) }
                    )
                }
            }
        }

        composeRule.onNodeWithTag("admin_overlay_menu_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("admin_overlay_item_reports").performClick()
        composeRule.waitForIdle()

        // Pagina 3: callout do grafico linear + novos graficos de Genero, Idade e Plano Semanal
        composeRule.onNodeWithTag("admin_reports_line_callout").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("admin_reports_gender_chart").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("admin_reports_age_chart").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("admin_reports_weekly_plan_chart").performScrollTo().assertIsDisplayed()

        // Abrir Pagina 2 (Relatorio individual da Rita)
        composeRule.onNodeWithTag("admin_reports_user_status_uid_stu_p2").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("admin_user_report_profile_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("admin_user_profile_back_button").assertIsDisplayed()
        composeRule.onNodeWithTag("admin_user_profile_workouts_donut").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("admin_user_profile_weekday_bars").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("admin_user_profile_detail_table").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("admin_user_profile_back_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("admin_user_report_profile_dialog").assertDoesNotExist()
    }

    @Test
    fun `bootstrap admin has permanent access and cannot be revoked, banned, deleted or demoted`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = CaliformRepository(context, useCloudSync = false)
        val secondaryAdmin = makeAthlete("uid_adm_sec", "Segundo Admin", "adm2@escola.pt", isAdmin = true)
        val bootstrapAdmin = makeAthlete("uid_adm_boot", "Admin Principal", "rcf.311010@gmail.com", isAdmin = true)
        repo.setLocalUserForTests(secondaryAdmin)
        repo.setAllUsersForTests(listOf(secondaryAdmin, bootstrapAdmin))
        repo.setAdminsForTests(
            listOf(
                AdminMember("uid_adm_sec", "adm2@escola.pt", "Segundo Admin"),
                AdminMember("uid_adm_boot", "rcf.311010@gmail.com", "Admin Principal")
            )
        )

        val revokeRes = repo.revokeAdmin("uid_adm_boot")
        assertTrue(revokeRes.isFailure)
        assertEquals("CANNOT_REVOKE_BOOTSTRAP_ADMIN", revokeRes.exceptionOrNull()?.message)

        val banRes = repo.banUsers(listOf("uid_adm_boot"), "Teste")
        assertTrue(banRes.isFailure)

        val deleteRes = repo.deleteUsersByAdmin(listOf("uid_adm_boot"))
        assertTrue(deleteRes.isFailure)

        val demoteRes = repo.setUserRoleByAdmin("uid_adm_boot", AppUserRole.ALUNO)
        assertTrue(demoteRes.isFailure)
        assertEquals("CANNOT_CHANGE_BOOTSTRAP_ROLE", demoteRes.exceptionOrNull()?.message)

        // Bootstrap admin tambem nao pode apagar a propria conta permanente
        repo.setLocalUserForTests(bootstrapAdmin)
        val selfDelete = repo.deleteAccountAndData()
        assertTrue(selfDelete.isFailure)
        assertEquals("CANNOT_DELETE_BOOTSTRAP_ADMIN", selfDelete.exceptionOrNull()?.message)

        // Reset de palavra-passe rejeita email nao autorizado e aceita conta bootstrap
        val unauthorizedReset = repo.sendPasswordResetConfirmationEmail("desconhecido@escola.pt")
        assertTrue(unauthorizedReset.isFailure)
        assertEquals("EMAIL_NOT_AUTHORIZED", unauthorizedReset.exceptionOrNull()?.message)

        val bootstrapReset = repo.sendPasswordResetConfirmationEmail("rcf.311010@gmail.com")
        assertTrue(bootstrapReset.isSuccess)
        assertEquals("rcf.311010@gmail.com", bootstrapReset.getOrNull())
    }

    @Test
    fun `repository changeAccountPassword enforces old password and double new password validation`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = CaliformRepository(context, useCloudSync = false)
        val bootstrapUser = makeAthlete("uid_boot_repo", "Admin Principal", "rcf.311010@gmail.com", isAdmin = true)
        repo.setLocalUserForTests(bootstrapUser)

        assertEquals(
            "EMPTY_OLD_PASSWORD",
            repo.changeAccountPassword("", "NovaSenha123", "NovaSenha123").exceptionOrNull()?.message
        )
        assertEquals(
            "WEAK_PASSWORD",
            repo.changeAccountPassword("Antiga123", "123", "123").exceptionOrNull()?.message
        )
        assertEquals(
            "PASSWORDS_DO_NOT_MATCH",
            repo.changeAccountPassword("Antiga123", "NovaSenha123", "Diferente456").exceptionOrNull()?.message
        )
        assertEquals(
            "NEW_PASSWORD_SAME_AS_OLD",
            repo.changeAccountPassword("Mesma123", "Mesma123", "Mesma123").exceptionOrNull()?.message
        )
        assertTrue(repo.changeAccountPassword("Antiga123", "NovaSenha123", "NovaSenha123").isSuccess)
    }

    @Test
    fun `settings bottom password change requires old password plus double new password and supports confirmation recovery`() {
        val bootstrapUser = makeAthlete("uid_boot_settings", "Admin Principal", "rcf.311010@gmail.com", isAdmin = true)

        var capturedChange: Triple<String, String, String>? = null
        var capturedResetEmail: String? = null
        val strings = stringsFor(AppLanguage.PT)
        composeRule.setContent {
            CaliFormTheme(darkTheme = true) {
                CompositionLocalProvider(
                    LocalAppLanguage provides AppLanguage.PT,
                    LocalAppStrings provides strings
                ) {
                    SettingsScreen(
                        currentUser = bootstrapUser,
                        currentLanguage = AppLanguage.PT,
                        isDarkTheme = true,
                        onSelectTheme = {},
                        onSelectLanguage = {},
                        onSelectRestSeconds = {},
                        onToggleTimerSound = {},
                        onToggleTimerVibration = {},
                        onToggleKeepScreenOn = {},
                        onToggleHabitualEquipment = {},
                        onSelectBaseLevel = {},
                        onSavePhysicalLimitation = {},
                        onToggleAnonymousRanking = {},
                        onChangePassword = { oldP, newP, confirmP ->
                            capturedChange = Triple(oldP, newP, confirmP)
                            Result.success(Unit)
                        },
                        onSendPasswordResetEmail = { email ->
                            capturedResetEmail = email
                            Result.success(email)
                        },
                        onLogout = {},
                        onDeleteAccount = { Result.failure(IllegalStateException("CANNOT_DELETE_BOOTSTRAP_ADMIN")) }
                    )
                }
            }
        }

        // Secao final nas Definicoes: testar primeiro fluxo de recuperacao com confirmacao por email
        composeRule.onNodeWithTag("settings_forgot_password_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_reset_email_input").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_reset_confirm_button").performClick()
        composeRule.waitForIdle()
        assertEquals("rcf.311010@gmail.com", capturedResetEmail)

        // Avancar relogio para snackbar desaparecer antes de interagir com o card final
        composeRule.mainClock.advanceTimeBy(5000L)
        composeRule.waitForIdle()

        // Abrir Alterar Palavra-passe
        composeRule.onNodeWithTag("settings_change_password_button").performScrollTo().performClick()
        composeRule.waitForIdle()

        // Erro se repetir nova senha diferente
        composeRule.onNodeWithTag("change_password_old_input").performTextInput("AntigaPass1")
        composeRule.onNodeWithTag("change_password_new_input").performTextInput("NovaPass222")
        composeRule.onNodeWithTag("change_password_confirm_input").performTextInput("ErradaPass333")
        composeRule.onNodeWithTag("change_password_submit_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("change_password_error_text").assertIsDisplayed()

        // Corrigir repeticao da nova senha
        composeRule.onNodeWithTag("change_password_confirm_input").performTextReplacement("NovaPass222")
        composeRule.onNodeWithTag("change_password_submit_button").performClick()
        composeRule.waitForIdle()
        assertEquals(Triple("AntigaPass1", "NovaPass222", "NovaPass222"), capturedChange)
    }

    @Test
    fun `auth screen forgot password confirmation step sends email notice`() {
        var sentTo: String? = null
        val capturedModes = mutableListOf<Boolean>()
        val strings = stringsFor(AppLanguage.PT)
        composeRule.setContent {
            CaliFormTheme(darkTheme = true) {
                CompositionLocalProvider(
                    LocalAppLanguage provides AppLanguage.PT,
                    LocalAppStrings provides strings
                ) {
                    AuthScreen(
                        onAuthenticateWithEmail = { _, _, isCreateAccount ->
                            capturedModes.add(isCreateAccount)
                            if (isCreateAccount) {
                                Result.failure(IllegalArgumentException("ACCOUNT_ALREADY_EXISTS_USE_SIGN_IN"))
                            } else {
                                Result.failure(IllegalArgumentException("INVALID_PASSWORD_OR_NEEDS_RESET"))
                            }
                        },
                        onSendPasswordReset = { email ->
                            sentTo = email
                            Result.success(email)
                        }
                    )
                }
            }
        }

        composeRule.onNodeWithTag("auth_mode_create_tab").performScrollTo().performClick()
        composeRule.onNodeWithTag("auth_email_input").performScrollTo().performTextInput("rcf.311010@gmail.com")
        composeRule.onNodeWithTag("auth_password_input").performScrollTo().performTextInput("QualquerSenha123")
        composeRule.onNodeWithTag("auth_unified_submit_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals(listOf(true), capturedModes)

        composeRule.onNodeWithTag("auth_mode_sign_in_tab").performScrollTo().performClick()
        composeRule.onNodeWithTag("auth_unified_submit_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertEquals(listOf(true, false), capturedModes)

        composeRule.onNodeWithTag("auth_error_banner").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("auth_error_reset_cta_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("auth_reset_email_input").assertIsDisplayed()
        composeRule.onNodeWithTag("auth_reset_confirm_send_button").performClick()
        composeRule.waitForIdle()

        assertEquals("rcf.311010@gmail.com", sentTo)
        composeRule.onNodeWithTag("auth_info_banner").performScrollTo().assertIsDisplayed()
    }
}

