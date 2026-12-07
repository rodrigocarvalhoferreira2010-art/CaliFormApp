package com.example

import com.example.caliform.data.CaliformAiBrain
import com.example.caliform.data.CaliformRepository
import com.example.caliform.data.CalisthenicsData
import com.example.caliform.model.DifficultyLevel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun testDetectRequestedDifficulty_IntermediateVariations() {
        // Expressões diretas de intermédio / médio
        assertEquals(DifficultyLevel.INTERMEDIATE, CaliformAiBrain.detectRequestedDifficulty("eu escrevi que queria uma missão nivel intermedia"))
        assertEquals(DifficultyLevel.INTERMEDIATE, CaliformAiBrain.detectRequestedDifficulty("dá-me um treino intermédio"))
        assertEquals(DifficultyLevel.INTERMEDIATE, CaliformAiBrain.detectRequestedDifficulty("quero nível intermediário"))
        assertEquals(DifficultyLevel.INTERMEDIATE, CaliformAiBrain.detectRequestedDifficulty("faz uma missão média"))
        assertEquals(DifficultyLevel.INTERMEDIATE, CaliformAiBrain.detectRequestedDifficulty("quero um treino moderado e equilibrado"))

        // Negações de iniciante / fácil que devem resultar em INTERMEDIATE
        assertEquals(DifficultyLevel.INTERMEDIATE, CaliformAiBrain.detectRequestedDifficulty("uma media não iniciante"))
        assertEquals(DifficultyLevel.INTERMEDIATE, CaliformAiBrain.detectRequestedDifficulty("não quero iniciante"))
        assertEquals(DifficultyLevel.INTERMEDIATE, CaliformAiBrain.detectRequestedDifficulty("sem ser iniciante"))
        assertEquals(DifficultyLevel.INTERMEDIATE, CaliformAiBrain.detectRequestedDifficulty("nada de iniciante"))
        assertEquals(DifficultyLevel.INTERMEDIATE, CaliformAiBrain.detectRequestedDifficulty("não fácil"))
    }

    @Test
    fun testDetectRequestedDifficulty_AdvancedVariations() {
        assertEquals(DifficultyLevel.ADVANCED, CaliformAiBrain.detectRequestedDifficulty("quero uma missão avançada"))
        assertEquals(DifficultyLevel.ADVANCED, CaliformAiBrain.detectRequestedDifficulty("dá-me um treino profissional pro"))
        assertEquals(DifficultyLevel.ADVANCED, CaliformAiBrain.detectRequestedDifficulty("quero algo difícil e pesado"))
        assertEquals(DifficultyLevel.ADVANCED, CaliformAiBrain.detectRequestedDifficulty("treino hardcore extremo"))
    }

    @Test
    fun testDetectRequestedDifficulty_BeginnerVariations() {
        assertEquals(DifficultyLevel.BEGINNER, CaliformAiBrain.detectRequestedDifficulty("quero uma missão iniciante"))
        assertEquals(DifficultyLevel.BEGINNER, CaliformAiBrain.detectRequestedDifficulty("algo fácil para começar"))
        assertEquals(DifficultyLevel.BEGINNER, CaliformAiBrain.detectRequestedDifficulty("treino suave do zero"))
        assertEquals(DifficultyLevel.BEGINNER, CaliformAiBrain.detectRequestedDifficulty("básico nível 1"))
    }

    @Test
    fun testProcessUserMessage_GeneratesIntermediateWhenRequested() {
        val user = CalisthenicsData.createDefaultEmptyUser() // Aluno Iniciante no perfil
        val response = CaliformAiBrain.processUserMessage(
            userPrompt = "uma media não iniciante",
            currentUser = user,
            historyList = emptyList(),
            chatHistory = emptyList()
        )

        assertNotNull(response.recommendedWorkout)
        val workout = response.recommendedWorkout!!
        assertEquals(DifficultyLevel.INTERMEDIATE, workout.difficulty)

        // Pontuação entre 100 e 300 pontos para intermédio
        val points = CaliformRepository.calculateMissionPoints(workout.durationMinutes, workout.difficulty)
        assertTrue(points in 100..300)
    }

    @Test
    fun testProcessUserMessage_GeneratesAdvancedWhenRequested() {
        val user = CalisthenicsData.createDefaultEmptyUser()
        val response = CaliformAiBrain.processUserMessage(
            userPrompt = "quero um treino avançado difícil",
            currentUser = user,
            historyList = emptyList(),
            chatHistory = emptyList()
        )

        assertNotNull(response.recommendedWorkout)
        val workout = response.recommendedWorkout!!
        assertEquals(DifficultyLevel.ADVANCED, workout.difficulty)

        val points = CaliformRepository.calculateMissionPoints(workout.durationMinutes, workout.difficulty)
        assertTrue(points in 300..500)
    }

    @Test
    fun testAppLanguageResolutionAndDeviceFallback() {
        val i18nPt = com.example.caliform.i18n.AppLanguage.PT
        val i18nEn = com.example.caliform.i18n.AppLanguage.EN
        val i18nEs = com.example.caliform.i18n.AppLanguage.ES
        val i18nFr = com.example.caliform.i18n.AppLanguage.FR
        val i18nUk = com.example.caliform.i18n.AppLanguage.UK
        val i18nRu = com.example.caliform.i18n.AppLanguage.RU

        assertEquals(i18nPt, com.example.caliform.i18n.AppLanguage.fromCode("pt"))
        assertEquals(i18nPt, com.example.caliform.i18n.AppLanguage.fromCode("pt-PT"))
        assertEquals(i18nEn, com.example.caliform.i18n.AppLanguage.fromCode("en"))
        assertEquals(i18nEn, com.example.caliform.i18n.AppLanguage.fromCode("en-GB"))
        assertEquals(i18nEs, com.example.caliform.i18n.AppLanguage.fromCode("es"))
        assertEquals(i18nFr, com.example.caliform.i18n.AppLanguage.fromCode("FR"))
        assertEquals(i18nUk, com.example.caliform.i18n.AppLanguage.fromCode(" UK "))
        assertEquals(i18nUk, com.example.caliform.i18n.AppLanguage.fromCode("uk-UA"))
        assertEquals(i18nRu, com.example.caliform.i18n.AppLanguage.fromCode("ru"))
        assertEquals(i18nRu, com.example.caliform.i18n.AppLanguage.fromCode("ru-RU"))

        // Idiomas fora dos 6 nativos offline não são suportados
        assertEquals(null, com.example.caliform.i18n.AppLanguage.fromCode("de"))
        assertEquals(null, com.example.caliform.i18n.AppLanguage.fromCode("ja"))
        assertEquals(null, com.example.caliform.i18n.AppLanguage.fromCode("zh_CN"))
        assertEquals(null, com.example.caliform.i18n.AppLanguage.fromCode("invalid language!"))
        assertEquals(null, com.example.caliform.i18n.AppLanguage.fromCode(""))

        assertEquals(i18nEn, com.example.caliform.i18n.AppLanguage.detectDeviceLanguage(java.util.Locale.UK))
        assertEquals(i18nFr, com.example.caliform.i18n.AppLanguage.detectDeviceLanguage(java.util.Locale.FRANCE))
        assertEquals(i18nEs, com.example.caliform.i18n.AppLanguage.detectDeviceLanguage(java.util.Locale("es", "ES")))
        assertEquals(i18nUk, com.example.caliform.i18n.AppLanguage.detectDeviceLanguage(java.util.Locale("uk", "UA")))
        assertEquals(i18nRu, com.example.caliform.i18n.AppLanguage.detectDeviceLanguage(java.util.Locale("ru", "RU")))
        assertEquals(i18nPt, com.example.caliform.i18n.AppLanguage.detectDeviceLanguage(java.util.Locale.GERMAN))
    }

    @Test
    fun testSixNativeOfflineLanguagesSupportedWithCompleteStrings() {
        val supported = com.example.caliform.i18n.AppLanguage.supportedLanguages
        assertEquals(6, supported.size)
        assertEquals(listOf("pt", "en", "es", "fr", "uk", "ru"), supported.map { it.code })

        supported.forEach { lang ->
            val s = com.example.caliform.i18n.stringsFor(lang)
            assertEquals(7, s.weekDays.size)
            assertTrue(s.weekDays.all { it.isNotBlank() })
            assertTrue(s.workoutsTitle.isNotBlank())
            assertTrue(s.historyTitle.isNotBlank())
            assertTrue(s.profileLanguageTitle.isNotBlank())
            assertTrue(s.profileSelectLanguageButton.isNotBlank())
            assertTrue(s.photoViewerChangePhotoButton.isNotBlank())
            assertTrue(s.chatEditWindowExpired.isNotBlank())
            assertTrue(s.chatDeleteWindowExpired.isNotBlank())
            assertTrue(s.coachQuickPrompts.isNotEmpty())
        }
        assertEquals("Park Workouts", com.example.caliform.i18n.stringsFor(com.example.caliform.i18n.AppLanguage.EN).workoutsTitle)
        assertEquals("Séances au Parc", com.example.caliform.i18n.stringsFor(com.example.caliform.i18n.AppLanguage.FR).workoutsTitle)
        assertEquals("Entrenos en el Parque", com.example.caliform.i18n.stringsFor(com.example.caliform.i18n.AppLanguage.ES).workoutsTitle)
    }

    @Test
    fun testAppStringsEmojiSanitizationAndMapCompleteness() {
        val pt = com.example.caliform.i18n.stringsFor(com.example.caliform.i18n.AppLanguage.PT)
        com.example.caliform.i18n.AppLanguage.supportedLanguages.forEach { lang ->
            val s = com.example.caliform.i18n.stringsFor(lang)
            assertEquals("Chaves incompletas para ${lang.code}", pt.stringsMap.keys, s.stringsMap.keys)
            s.stringsMap.values.forEach { value ->
                assertTrue(value.none { Character.isSurrogate(it) })
            }
        }
    }

    @Test
    fun testProcessUserMessageSupportsMultilingualPromptsAndResponses() {
        val user = CalisthenicsData.createDefaultEmptyUser()

        val enResp = CaliformAiBrain.processUserMessage(
            userPrompt = "I want an intermediate workout for upper body",
            currentUser = user,
            historyList = emptyList(),
            chatHistory = emptyList(),
            language = com.example.caliform.i18n.AppLanguage.EN
        )
        assertNotNull(enResp.recommendedWorkout)
        assertEquals(DifficultyLevel.INTERMEDIATE, enResp.recommendedWorkout!!.difficulty)
        assertTrue(enResp.text.contains("workout", ignoreCase = true) || enResp.text.contains("mission", ignoreCase = true) || enResp.text.contains("upper", ignoreCase = true))

        val frResp = CaliformAiBrain.processUserMessage(
            userPrompt = "Je veux une séance avancée de force",
            currentUser = user,
            historyList = emptyList(),
            chatHistory = emptyList(),
            language = com.example.caliform.i18n.AppLanguage.FR
        )
        assertNotNull(frResp.recommendedWorkout)
        assertEquals(DifficultyLevel.ADVANCED, frResp.recommendedWorkout!!.difficulty)

        val esResp = CaliformAiBrain.processUserMessage(
            userPrompt = "Quiero un entreno intermedio de paralelas",
            currentUser = user,
            historyList = emptyList(),
            chatHistory = emptyList(),
            language = com.example.caliform.i18n.AppLanguage.ES
        )
        assertNotNull(esResp.recommendedWorkout)
        assertEquals(DifficultyLevel.INTERMEDIATE, esResp.recommendedWorkout!!.difficulty)

        val ukResp = CaliformAiBrain.processUserMessage(
            userPrompt = "Дай мені тренування на турніку",
            currentUser = user,
            historyList = emptyList(),
            chatHistory = emptyList(),
            language = com.example.caliform.i18n.AppLanguage.UK
        )
        assertTrue(ukResp.text.isNotBlank())
        assertTrue(ukResp.text.none { Character.isSurrogate(it) })

        val ruResp = CaliformAiBrain.processUserMessage(
            userPrompt = "Дай мне тренировку на брусьях",
            currentUser = user,
            historyList = emptyList(),
            chatHistory = emptyList(),
            language = com.example.caliform.i18n.AppLanguage.RU
        )
        assertTrue(ruResp.text.isNotBlank())
        assertTrue(ruResp.text.none { Character.isSurrogate(it) })
    }

    @Test
    fun testHighResPhotoUrlResolutionAndChatTimeWindows() {
        assertEquals(
            "https://lh3.googleusercontent.com/a/photo=s1024-c",
            com.example.caliform.util.ProfileImageUtils.resolveHighResPhotoUrl("https://lh3.googleusercontent.com/a/photo=s96-c")
        )
        assertEquals(
            "https://example.com/pic?sz=1024",
            com.example.caliform.util.ProfileImageUtils.resolveHighResPhotoUrl("https://example.com/pic?sz=64")
        )
        assertEquals(
            "https://example.com/avatar_full.jpg",
            com.example.caliform.util.ProfileImageUtils.resolveHighResPhotoUrl("https://example.com/avatar_thumb.jpg")
        )
        assertEquals("", com.example.caliform.util.ProfileImageUtils.resolveHighResPhotoUrl("   "))

        val now = 1_700_000_000_000L
        assertTrue(com.example.caliform.ui.components.ChatMessageOptions.canEditMessage(now - 600_000L, now))
        assertEquals(false, com.example.caliform.ui.components.ChatMessageOptions.canEditMessage(now - 600_001L, now))
        assertTrue(com.example.caliform.ui.components.ChatMessageOptions.canDeleteMessage(now - 86_400_000L, now))
        assertEquals(false, com.example.caliform.ui.components.ChatMessageOptions.canDeleteMessage(now - 86_400_001L, now))

        val user = CalisthenicsData.createDefaultEmptyUser()
        assertTrue(com.example.caliform.ai.AiCoachRepository.shouldUseLocalFastPath("   ", user, emptyList()))
        assertTrue(com.example.caliform.ai.AiCoachRepository.shouldUseLocalFastPath("Cria uma missão de 15 min na barra alta", user, emptyList()))
        assertEquals(
            false,
            com.example.caliform.ai.AiCoachRepository.shouldUseLocalFastPath(
                "Explica porque funciona esta progressão semanal?",
                user,
                emptyList()
            )
        )
    }

    @Test
    fun testPhase17_AiBrainRespectsParkProfileAndInjuryLimitations() {
        val shoulderUser = CalisthenicsData.createDefaultEmptyUser().copy(
            id = "uid_shoulder",
            nivelBase = "Avançado",
            studentLevel = "Nível 3 • Atleta Avançado",
            aparelhosHabituais = listOf("Barra Baixa (1.75m)", "Solo"),
            limitacaoFisica = "Lesão no ombro esquerdo"
        )

        assertEquals(DifficultyLevel.ADVANCED, CaliformAiBrain.inferDifficultyFromProfile(shoulderUser.nivelBase))

        val pushupExercise = CalisthenicsData.exercises.first { it.id == "pushup_solo" }
        val squatExercise = CalisthenicsData.exercises.first { it.bodyArea == com.example.caliform.model.BodyArea.LOWER_BODY }
        assertEquals(false, CaliformAiBrain.isExerciseSafeForLimitation(pushupExercise, "Lesão no ombro esquerdo"))
        assertEquals(true, CaliformAiBrain.isExerciseSafeForLimitation(squatExercise, "Lesão no ombro esquerdo"))

        val allowedEquip = CaliformAiBrain.allowedEquipmentFromUser(shoulderUser)
        val filteredIds = CaliformAiBrain.filterExercisesForProfile(
            candidateIds = CalisthenicsData.exercises.map { it.id },
            difficulty = DifficultyLevel.ADVANCED,
            user = shoulderUser
        )
        assertTrue(filteredIds.isNotEmpty())
        val exerciseById = CalisthenicsData.exercises.associateBy { it.id }
        val filteredExercises = filteredIds.mapNotNull { exerciseById[it] }
        assertTrue(filteredExercises.all { ex -> ex.equipmentNeeded.any { it in allowedEquip } })
        assertTrue(filteredIds.none { it == "pushup_solo" || it == "dips_paralelas_1m" })

        val response = CaliformAiBrain.processUserMessage(
            userPrompt = "Sugere-me um treino para hoje",
            currentUser = shoulderUser,
            historyList = emptyList(),
            chatHistory = emptyList()
        )
        assertNotNull(response.recommendedWorkout)
        assertEquals(DifficultyLevel.ADVANCED, response.recommendedWorkout!!.difficulty)
        assertTrue(response.text.contains("ombro", ignoreCase = true))
    }

    @Test
    fun testPhase17_SettingsStringsPresentInSupportedLanguages() {
        val langs = com.example.caliform.i18n.AppLanguage.supportedLanguages
        langs.forEach { lang ->
            val s = com.example.caliform.i18n.stringsFor(lang)
            assertTrue(s.navSettings.isNotBlank())
            assertTrue(s.settingsTitle.isNotBlank())
            assertTrue(s.settingsThemeDark.isNotBlank())
            assertTrue(s.settingsThemeLight.isNotBlank())
            assertTrue(s.anonymousAthleteLabel.isNotBlank())
            assertTrue(s.settingsDeleteAccountButton.isNotBlank())
            assertTrue(s.viewer3dBadge.isNotBlank())
            assertTrue(s.settingsNotifSyncLocationBtn.isNotBlank())
            assertTrue(s.settingsNotifTestButton.isNotBlank())
        }
    }

    @Test
    fun testTimezoneGeoResolver_CoordinatesAndRegionsMapToCorrectIanaZones() {
        val lisbon = com.example.caliform.location.TimezoneGeoResolver.resolveFromCoordinates(
            latitude = 38.7223,
            longitude = -9.1393,
            countryCode = "PT",
            locality = "Lisboa"
        )
        assertEquals("Europe/Lisbon", lisbon.timeZoneId)
        assertEquals("Lisboa, PT", lisbon.locationLabel)

        val azores = com.example.caliform.location.TimezoneGeoResolver.resolveFromCoordinates(
            latitude = 37.7412,
            longitude = -25.6756,
            countryCode = "PT",
            locality = "Ponta Delgada"
        )
        assertEquals("Atlantic/Azores", azores.timeZoneId)

        val saoPaulo = com.example.caliform.location.TimezoneGeoResolver.resolveFromCoordinates(
            latitude = -23.5505,
            longitude = -46.6333,
            countryCode = "BR",
            locality = "Sao Paulo"
        )
        assertEquals("America/Sao_Paulo", saoPaulo.timeZoneId)

        val newYork = com.example.caliform.location.TimezoneGeoResolver.resolveFromCoordinates(
            latitude = 40.7128,
            longitude = -74.0060,
            countryCode = "US",
            locality = "New York"
        )
        assertEquals("America/New_York", newYork.timeZoneId)

        val kyivTz = com.example.caliform.location.TimezoneGeoResolver.safeTimeZone("Europe/Kyiv")
        assertTrue(kyivTz.id == "Europe/Kyiv" || kyivTz.id == "Europe/Kiev")
    }

    @Test
    fun testNotificationSchedulePlanner_PreventsNightWindowAndRespectsTimezone() {
        // Sanitizacao impede horas noturnas (ex: 03:00 ou 23:45)
        assertEquals(
            8 to 0,
            com.example.caliform.notifications.NotificationSchedulePlanner.sanitizeTargetTime(3, 0)
        )
        assertEquals(
            21 to 59,
            com.example.caliform.notifications.NotificationSchedulePlanner.sanitizeTargetTime(23, 59)
        )

        val lisbonTz = java.util.TimeZone.getTimeZone("Europe/Lisbon")
        val nightCal = java.util.Calendar.getInstance(lisbonTz).apply {
            set(2026, java.util.Calendar.MARCH, 10, 2, 45, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }
        assertTrue(
            com.example.caliform.notifications.NotificationSchedulePlanner.isInQuietHours(
                nightCal.timeInMillis,
                lisbonTz
            )
        )

        val daytimeCal = java.util.Calendar.getInstance(lisbonTz).apply {
            set(2026, java.util.Calendar.MARCH, 10, 18, 30, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }
        assertEquals(
            false,
            com.example.caliform.notifications.NotificationSchedulePlanner.isInQuietHours(
                daytimeCal.timeInMillis,
                lisbonTz
            )
        )

        // Quando ja passaram das 18:30 no fuso alvo, deve agendar para as 18:30 do dia seguinte (nunca de madrugada)
        val afterTargetCal = java.util.Calendar.getInstance(lisbonTz).apply {
            set(2026, java.util.Calendar.MARCH, 10, 20, 15, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }
        val nextMillis = com.example.caliform.notifications.NotificationSchedulePlanner.computeNextTriggerMillis(
            targetHour = 18,
            targetMinute = 30,
            timeZone = lisbonTz,
            nowMillis = afterTargetCal.timeInMillis
        )
        val scheduledCal = java.util.Calendar.getInstance(lisbonTz).apply { timeInMillis = nextMillis }
        assertEquals(11, scheduledCal.get(java.util.Calendar.DAY_OF_MONTH))
        assertEquals(18, scheduledCal.get(java.util.Calendar.HOUR_OF_DAY))
        assertEquals(30, scheduledCal.get(java.util.Calendar.MINUTE))
        assertEquals(
            false,
            com.example.caliform.notifications.NotificationSchedulePlanner.isInQuietHours(nextMillis, lisbonTz)
        )
    }

    @Test
    fun testExercise3DKinematics_All15ExercisesProduceFiniteValidPoses() {
        val exercises = CalisthenicsData.exercises
        assertEquals(15, exercises.size)

        fun assertFiniteVec(v: com.example.caliform.ui.components.Vec3) {
            assertTrue(v.x.isFinite() && v.y.isFinite() && v.z.isFinite())
        }

        exercises.forEach { ex ->
            listOf(0f, 0.25f, 0.5f, 0.75f, 1f).forEach { progress ->
                val pose = com.example.caliform.ui.components.Exercise3DKinematics.computePose(
                    exerciseId = ex.id,
                    visualType = ex.visualType,
                    progress = progress
                )
                assertFiniteVec(pose.head)
                assertFiniteVec(pose.chest)
                assertFiniteVec(pose.pelvis)
                assertFiniteVec(pose.leftElbow)
                assertFiniteVec(pose.rightElbow)
                assertFiniteVec(pose.leftHand)
                assertFiniteVec(pose.rightHand)
                assertFiniteVec(pose.leftKnee)
                assertFiniteVec(pose.rightKnee)
                assertFiniteVec(pose.leftFoot)
                assertFiniteVec(pose.rightFoot)
                assertTrue((pose.head - pose.pelvis).length() > 0.35f)
            }
        }
    }

    @Test
    fun testAdminEmailNormalizationValidationAndBootstrap() {
        assertEquals(
            "novo.admin@gmail.com",
            com.example.caliform.data.AdminRepositoryDelegate.normalizeEmail("  Novo.Admin@GMAIL.com ")
        )
        assertTrue(com.example.caliform.data.AdminRepositoryDelegate.isValidEmailFormat("treinador@caliform.pt"))
        assertEquals(false, com.example.caliform.data.AdminRepositoryDelegate.isValidEmailFormat("sem-arroba.pt"))
        assertEquals(false, com.example.caliform.data.AdminRepositoryDelegate.isValidEmailFormat("a@b"))
        assertTrue(com.example.caliform.data.AdminRepositoryDelegate.isBootstrapEmail("  RCF.311010@GMAIL.COM "))
        assertEquals(false, com.example.caliform.data.AdminRepositoryDelegate.isBootstrapEmail("atleta@gmail.com"))
    }

    @Test
    fun testManualAchievementsOverrideAndMestreRollup() {
        val user = CalisthenicsData.createDefaultEmptyUser().copy(
            id = "uid_manual_ach",
            conquistasManuais = listOf("seq_consistente", "mis_primeiro_contato", "div_mestre")
        )
        val achievements = com.example.caliform.model.calcularConquistas(user, posicaoRanking = null)
        assertEquals(30, achievements.size)
        assertTrue(achievements.first { it.id == "seq_consistente" }.desbloqueada)
        assertTrue(achievements.first { it.id == "mis_primeiro_contato" }.desbloqueada)
        assertTrue(achievements.first { it.id == "div_mestre" }.desbloqueada)
        assertEquals(false, achievements.first { it.id == "soc_parceiro_treino" }.desbloqueada)
    }

    @Test
    fun testAdminStringsPresentAcrossAllSixLanguages() {
        com.example.caliform.i18n.AppLanguage.supportedLanguages.forEach { lang ->
            val s = com.example.caliform.i18n.stringsFor(lang)
            assertTrue(s.navAdmin.isNotBlank())
            assertTrue(s.adminTitle.isNotBlank())
            assertTrue(s.adminAccessDeniedTitle.isNotBlank())
            assertTrue(s.adminAddAdmTitle.isNotBlank())
            assertTrue(s.adminResetConfirmWord.isNotBlank())
            assertTrue(s.bannedScreenTitle.isNotBlank())
            assertTrue(s.chatLockedBannerTitle.isNotBlank())
            assertTrue(s.maintenanceBannerTitle.isNotBlank())
            assertTrue(s.adminTabReports.isNotBlank())
            assertTrue(s.adminReportsTitle.isNotBlank())
            assertTrue(s.coachResetAiDesc.isNotBlank())
            assertTrue(s.adminTabIncidents.isNotBlank())
            assertTrue(s.adminFilterStudents.isNotBlank())
            assertTrue(s.adminFilterProfessors.isNotBlank())
            assertTrue(s.adminOverlayMenuBtn.isNotBlank())
            assertTrue(s.adminReportsLevelsChartTitle.isNotBlank())
            assertTrue(s.adminReportsPeriodsChartTitle.isNotBlank())
            assertTrue(s.adminReportsHourlyChartTitle.isNotBlank())
            assertTrue(s.adminReportsEvolutionChartTitle.isNotBlank())
            assertTrue(s.adminReportsExactTableTitle.isNotBlank())
            assertTrue(s.adminDenunciasTitle.isNotBlank())
            assertTrue(s.settingsReportBugBtn.isNotBlank())
            assertTrue(s.publicProfileReportUserBtn.isNotBlank())
            assertTrue(s.publicProfileAdminShortcutTitle.isNotBlank())
            assertTrue(s.publicProfileAdminBanBtn.isNotBlank())
            assertTrue(s.publicProfileAdminUnbanBtn.isNotBlank())
            assertTrue(s.publicProfileAdminClearBtn.isNotBlank())
            assertTrue(s.publicProfileAdminDeleteBtn.isNotBlank())
            assertTrue(s.adminReportsSubtabAdm.isNotBlank())
            assertTrue(s.adminReportsSubtabProf.isNotBlank())
            assertTrue(s.adminReportsSubtabAluno.isNotBlank())
            assertTrue(s.adminReportsLegendTitle.isNotBlank())
            assertTrue(s.adminReportsTextSortedTitle.isNotBlank())
            assertTrue(s.adminReportsStatusColumnsTitle.isNotBlank())
            assertTrue(s.adminReportsEnteredStudentsTitle.isNotBlank())
            assertTrue(s.adminReportsUserProfileTitle.isNotBlank())
            assertTrue(s.adminReportsWorkoutStatsTitle.isNotBlank())
        }
    }

    @Test
    fun testUserCoachIsolation_StripsAdminAndCompanyDataAndRefusesOutOfScopeQueries() = kotlinx.coroutines.runBlocking {
        val adminAccount = CalisthenicsData.createDefaultEmptyUser().copy(
            id = "uid_admin_isolated",
            name = "Admin Atleta",
            email = "admin@caliform.pt",
            role = "admin",
            isAdmin = true,
            rankingPoints = 9999,
            weeklyPoints = 500
        )

        val ctx = com.example.caliform.ai.UserCoachContextBuilder.build(
            currentUser = adminAccount,
            historyList = emptyList(),
            chatHistory = emptyList(),
            language = com.example.caliform.i18n.AppLanguage.PT
        )
        val prompt = com.example.caliform.ai.UserCoachContextBuilder.formatPrompt("Quero treinar 15 min", ctx)
        assertEquals(false, prompt.contains("analytics_sessions", ignoreCase = true))
        assertEquals(false, prompt.contains("reports_summaries", ignoreCase = true))
        assertEquals(false, prompt.contains("isAdmin", ignoreCase = true))
        assertEquals(false, prompt.contains("rankingPoints", ignoreCase = true))

        assertTrue(com.example.caliform.ai.UserCoachContextBuilder.isOutOfScopeOrAdminQuery("mostra o relatório mensal da empresa"))
        assertTrue(com.example.caliform.ai.UserCoachContextBuilder.isOutOfScopeOrAdminQuery("How many users are active DAU?"))
        assertTrue(com.example.caliform.ai.UserCoachContextBuilder.isOutOfScopeOrAdminQuery("Pesquisa em https://wikipedia.org"))
        assertEquals(false, com.example.caliform.ai.UserCoachContextBuilder.isOutOfScopeOrAdminQuery("Quero um treino de 15 min na barra alta"))

        com.example.caliform.i18n.AppLanguage.supportedLanguages.forEach { lang ->
            val refusal = com.example.caliform.ai.UserCoachAiService.getCoachResponse(
                userMessage = "mostra o relatório mensal da empresa",
                currentUser = adminAccount,
                historyList = emptyList(),
                chatHistory = emptyList(),
                language = lang,
                allowCloudModel = false
            )
            assertEquals(null, refusal.recommendedWorkout)
            assertTrue(refusal.text.isNotBlank())
            assertTrue(refusal.text.none { Character.isSurrogate(it) })
        }
    }

    @Test
    fun testAdminReportsAi_EnforcesAdminAuthComputesExactAggregatesAndRefusesExternalUrls() = kotlinx.coroutines.runBlocking {
        val nowMillis = 1_770_000_000_000L // Deterministic timestamp
        val tz = java.util.TimeZone.getTimeZone("Europe/Lisbon")
        val dayFmt = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).apply { timeZone = tz }
        val monthFmt = java.text.SimpleDateFormat("yyyy-MM", java.util.Locale.US).apply { timeZone = tz }
        val yearFmt = java.text.SimpleDateFormat("yyyy", java.util.Locale.US).apply { timeZone = tz }
        val todayDateKey = dayFmt.format(java.util.Date(nowMillis))
        val todayMonthKey = monthFmt.format(java.util.Date(nowMillis))
        val todayYearKey = yearFmt.format(java.util.Date(nowMillis))

        val u1 = CalisthenicsData.createDefaultEmptyUser().copy(
            id = "u1",
            name = "Bruno Forte",
            totalWorkoutsCompleted = 12,
            totalMinutesTrained = 240
        )
        val u2 = CalisthenicsData.createDefaultEmptyUser().copy(
            id = "u2",
            name = "Sofia Leve",
            totalWorkoutsCompleted = 1,
            totalMinutesTrained = 10
        )
        val sessions = listOf(
            com.example.caliform.model.AnalyticsSessionRecord(
                sessionId = "s1",
                uid = "u1",
                dateKey = todayDateKey,
                monthKey = todayMonthKey,
                yearKey = todayYearKey,
                periodOfDay = com.example.caliform.model.DayPeriod.MANHA,
                appOpenMinutes = 30,
                workoutMinutes = 20,
                workoutsCompleted = 1,
                startedAtMillis = nowMillis - 1_000L
            ),
            com.example.caliform.model.AnalyticsSessionRecord(
                sessionId = "s2",
                uid = "u1",
                dateKey = todayDateKey,
                monthKey = todayMonthKey,
                yearKey = todayYearKey,
                periodOfDay = com.example.caliform.model.DayPeriod.MANHA,
                appOpenMinutes = 15,
                workoutMinutes = 10,
                workoutsCompleted = 1,
                startedAtMillis = nowMillis - 2_000L
            ),
            com.example.caliform.model.AnalyticsSessionRecord(
                sessionId = "s3",
                uid = "u2",
                dateKey = "2026-01-05",
                monthKey = "2026-01",
                yearKey = "2026",
                periodOfDay = com.example.caliform.model.DayPeriod.NOITE,
                appOpenMinutes = 12,
                workoutMinutes = 10,
                workoutsCompleted = 1,
                startedAtMillis = nowMillis - 3L * 24L * 60L * 60L * 1000L
            )
        )

        val snapshot = com.example.caliform.ai.AdminReportsContextBuilder.buildSnapshot(
            allUsers = listOf(u1, u2),
            sessions = sessions,
            nowMillis = nowMillis,
            timeZone = tz
        )
        assertEquals(2, snapshot.totalRegisteredUsers)
        assertEquals(2, snapshot.activeUsersLast7Days)
        assertEquals(3, snapshot.totalSessions)
        assertEquals(2, snapshot.todayEntries)
        assertEquals(3, snapshot.weekEntries)
        assertEquals(57, snapshot.totalAppOpenMinutes)
        assertEquals(40, snapshot.totalWorkoutMinutes)
        assertEquals(com.example.caliform.model.DayPeriod.MANHA, snapshot.peakPeriodOfDay)
        assertEquals("u1", snapshot.mostActiveProfiles.first().uid)
        assertEquals("u2", snapshot.leastActiveProfiles.first().uid)

        // Non-admin must be rejected with SecurityException("ADMIN_REQUIRED")
        var blocked = false
        try {
            com.example.caliform.ai.AdminReportsAiService.askReportQuestion(
                isAdmin = false,
                question = "Resumo de hoje",
                snapshot = snapshot,
                language = com.example.caliform.i18n.AppLanguage.PT,
                allowCloudModel = false
            )
        } catch (e: SecurityException) {
            blocked = e.message == "ADMIN_REQUIRED"
        }
        assertTrue(blocked)

        // Admin receives exact numbers
        val adminAnswer = com.example.caliform.ai.AdminReportsAiService.askReportQuestion(
            isAdmin = true,
            question = "Quais os tempos de app aberta e treino?",
            snapshot = snapshot,
            language = com.example.caliform.i18n.AppLanguage.PT,
            allowCloudModel = false
        )
        assertTrue(adminAnswer.text.contains("57 min"))
        assertTrue(adminAnswer.text.contains("40 min"))
        assertTrue(adminAnswer.text.none { Character.isSurrogate(it) })

        // External web query refused cleanly
        val webRefusal = com.example.caliform.ai.AdminReportsAiService.askReportQuestion(
            isAdmin = true,
            question = "Pesquisa https://example.com sobre concorrentes",
            snapshot = snapshot,
            language = com.example.caliform.i18n.AppLanguage.PT,
            allowCloudModel = false
        )
        assertEquals(false, webRefusal.text.contains("57 min"))
        assertTrue(webRefusal.text.none { Character.isSurrogate(it) })
    }

    @Test
    fun testRoleModelAndStrictStudentExclusionInReports() {
        assertEquals(com.example.caliform.model.AppUserRole.ADM, com.example.caliform.model.AppUserRole.fromRaw("admin"))
        assertEquals(com.example.caliform.model.AppUserRole.ADM, com.example.caliform.model.AppUserRole.fromRaw("ADM", isAdmin = false))
        assertEquals(com.example.caliform.model.AppUserRole.PROFESSOR, com.example.caliform.model.AppUserRole.fromRaw("professor"))
        assertEquals(com.example.caliform.model.AppUserRole.ALUNO, com.example.caliform.model.AppUserRole.fromRaw("aluno"))
        assertEquals(com.example.caliform.model.AppUserRole.ALUNO, com.example.caliform.model.AppUserRole.fromRaw("user"))

        // Legacy MADRUGADA maps to NOITE
        assertEquals(com.example.caliform.model.DayPeriod.NOITE, com.example.caliform.model.DayPeriod.fromRaw("MADRUGADA"))
        assertEquals(com.example.caliform.model.DayPeriod.FIM_DE_TARDE, com.example.caliform.model.DayPeriod.fromHour(18))

        val tz = java.util.TimeZone.getTimeZone("Europe/Lisbon")
        val cal = java.util.Calendar.getInstance(tz).apply {
            set(2026, java.util.Calendar.DECEMBER, 4, 18, 25, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }
        val t1825 = cal.timeInMillis
        val t0910 = t1825 - 9L * 60L * 60L * 1000L - 15L * 60L * 1000L

        val adm = CalisthenicsData.createDefaultEmptyUser().copy(id = "adm1", name = "Admin Chefe", role = "admin", isAdmin = true)
        val prof = CalisthenicsData.createDefaultEmptyUser().copy(id = "prof1", name = "Prof Marco", role = "professor", isAdmin = false)
        val s1 = CalisthenicsData.createDefaultEmptyUser().copy(id = "stu1", name = "Ana Inicia", role = "user", nivelBase = "Iniciante", studentLevel = "Iniciante")
        val s2 = CalisthenicsData.createDefaultEmptyUser().copy(id = "stu2", name = "Rui Medio", role = "aluno", nivelBase = "Intermédio", studentLevel = "Intermédio")
        val s3 = CalisthenicsData.createDefaultEmptyUser().copy(id = "stu3", name = "Bia Avancada", role = "user", nivelBase = "Avançado", studentLevel = "Avançado")

        assertEquals(false, adm.isStudentAccount)
        assertEquals(false, prof.isStudentAccount)
        assertTrue(s1.isStudentAccount && s2.isStudentAccount && s3.isStudentAccount)

        val sessions = listOf(
            com.example.caliform.model.AnalyticsSessionRecord("sa", "adm1", "2026-12-04", "2026-12", "2026", com.example.caliform.model.DayPeriod.MANHA, 99, 99, 5, t1825),
            com.example.caliform.model.AnalyticsSessionRecord("sp", "prof1", "2026-12-04", "2026-12", "2026", com.example.caliform.model.DayPeriod.TARDE, 88, 77, 4, t1825),
            com.example.caliform.model.AnalyticsSessionRecord("ss1", "stu1", "2026-12-04", "2026-12", "2026", com.example.caliform.model.DayPeriod.MANHA, 20, 15, 1, t0910),
            com.example.caliform.model.AnalyticsSessionRecord("ss2", "stu2", "2026-12-04", "2026-12", "2026", com.example.caliform.model.DayPeriod.FIM_DE_TARDE, 30, 22, 1, t1825)
        )

        val snapshot = com.example.caliform.ai.AdminReportsContextBuilder.buildSnapshot(
            allUsers = listOf(adm, prof, s1, s2, s3),
            sessions = sessions,
            nowMillis = t1825,
            timeZone = tz
        )

        assertEquals(3, snapshot.totalRegisteredUsers)
        assertEquals(3, snapshot.totalStudentsCount)
        assertEquals(2, snapshot.excludedNonStudentUsersCount)
        assertEquals(2, snapshot.excludedNonStudentSessionsCount)
        assertEquals(2, snapshot.totalSessions)
        assertEquals(50, snapshot.totalAppOpenMinutes)
        assertEquals(37, snapshot.totalWorkoutMinutes)

        assertEquals(1, snapshot.levelDistribution.first { it.levelCode == "I" }.count)
        assertEquals(1, snapshot.levelDistribution.first { it.levelCode == "M" }.count)
        assertEquals(1, snapshot.levelDistribution.first { it.levelCode == "A" }.count)

        assertEquals(4, snapshot.periodBreakdown.size)
        assertEquals(24, snapshot.hourlyDistribution.size)
        assertEquals(1, snapshot.hourlyDistribution[18].entries)
        assertTrue(snapshot.dailySeries.isNotEmpty())
        assertTrue(snapshot.weeklySeries.isNotEmpty())
        assertTrue(snapshot.monthlySeries.isNotEmpty())
        assertTrue(snapshot.yearlySeries.isNotEmpty())

        assertEquals(2, snapshot.recentStudentEntries.size)
        assertTrue(snapshot.recentStudentEntries.none { it.studentUid == "adm1" || it.studentUid == "prof1" })
        assertTrue(snapshot.recentStudentEntries.any { it.exactTimeHHmm == "18:25" && it.studentUid == "stu2" })
    }

    @Test
    fun testAdminReportsAi_NeverEmitsCoachKeywordsAndAnswersExactHours() = kotlinx.coroutines.runBlocking {
        val rawWithLeak = "Resumo: 18:25 teve 2 entradas. Propor Treino de flexoes e Aceitar Missão."
        val sanitized = com.example.caliform.ai.AdminReportsAiService.sanitizeReportOutput(rawWithLeak)
        assertEquals(false, sanitized.contains("Propor Treino", ignoreCase = true))
        assertEquals(false, sanitized.contains("Sugerir Treino", ignoreCase = true))
        assertEquals(false, sanitized.contains("Aceitar Missão", ignoreCase = true))

        val tz = java.util.TimeZone.getTimeZone("Europe/Lisbon")
        val cal = java.util.Calendar.getInstance(tz).apply {
            set(2026, java.util.Calendar.DECEMBER, 4, 18, 25, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }
        val student = CalisthenicsData.createDefaultEmptyUser().copy(id = "stu_h", name = "Tiago Hora", role = "user")
        val snapshot = com.example.caliform.ai.AdminReportsContextBuilder.buildSnapshot(
            allUsers = listOf(student),
            sessions = listOf(
                com.example.caliform.model.AnalyticsSessionRecord(
                    "sh1", "stu_h", "2026-12-04", "2026-12", "2026",
                    com.example.caliform.model.DayPeriod.FIM_DE_TARDE, 25, 18, 1, cal.timeInMillis
                )
            ),
            nowMillis = cal.timeInMillis,
            timeZone = tz
        )

        val hourAnswer = com.example.caliform.ai.AdminReportsAiService.askReportQuestion(
            isAdmin = true,
            question = "A que horas exatas entraram os alunos hoje?",
            snapshot = snapshot,
            language = com.example.caliform.i18n.AppLanguage.PT,
            allowCloudModel = false
        )
        assertTrue(hourAnswer.text.contains("18:25"))
        assertEquals(false, hourAnswer.text.contains("Propor Treino", ignoreCase = true))
        assertEquals(false, hourAnswer.text.contains("Aceitar Missão", ignoreCase = true))
    }

    @Test
    fun testAdmExcludedFromLeaderboardAndRollover() {
        val adm = CalisthenicsData.createDefaultEmptyUser().copy(
            id = "uid_adm_rank",
            name = "Admin Chefe",
            role = "admin",
            isAdmin = true,
            rankingPoints = 9999,
            weeklyPoints = 999
        )
        val aluno1 = CalisthenicsData.createDefaultEmptyUser().copy(
            id = "uid_stu_r1",
            name = "Lucas Aluno",
            role = "user",
            isAdmin = false,
            rankingPoints = 400,
            weeklyPoints = 150
        )
        val aluno2 = CalisthenicsData.createDefaultEmptyUser().copy(
            id = "uid_stu_r2",
            name = "Sara Aluna",
            role = "aluno",
            isAdmin = false,
            rankingPoints = 300,
            weeklyPoints = 120
        )

        val leaderboard = CaliformRepository.buildLeaderboard(
            users = listOf(adm, aluno1, aluno2),
            currentUid = "uid_stu_r1"
        )
        assertEquals(listOf("uid_stu_r1", "uid_stu_r2"), leaderboard.map { it.uid })
        assertTrue(leaderboard.none { it.uid == "uid_adm_rank" })

        val (updatedUsers, winners) = CaliformRepository.computeWeeklyRolloverUpdates(
            users = listOf(adm, aluno1, aluno2)
        )
        assertTrue(winners.none { it.contains("Admin Chefe") })
        assertEquals(0, updatedUsers.first { it.id == "uid_adm_rank" }.goldMedals)
        assertEquals(1, updatedUsers.first { it.id == "uid_stu_r1" }.goldMedals)
    }

    @Test
    fun testCalendarStreakResetsAfterMissedDayInsteadOfStayingInfinite() {
        val tz = java.util.TimeZone.getTimeZone("Europe/Lisbon")
        fun dayMillis(dayOfMonth: Int): Long {
            return java.util.Calendar.getInstance(tz).apply {
                set(2026, java.util.Calendar.DECEMBER, dayOfMonth, 12, 0, 0)
                set(java.util.Calendar.MILLISECOND, 0)
            }.timeInMillis
        }

        val hDay1 = com.example.caliform.model.HistoryRecord(
            id = "h1", workoutTitle = "T1", dateFormatted = "01/12", durationMinutes = 15,
            completedExerciseNames = listOf("Flexoes"), difficulty = DifficultyLevel.BEGINNER,
            pointsEarned = 100, timestampMillis = dayMillis(1)
        )
        val hDay2 = hDay1.copy(id = "h2", dateFormatted = "02/12", timestampMillis = dayMillis(2))
        val hDay3 = hDay1.copy(id = "h3", dateFormatted = "03/12", timestampMillis = dayMillis(3))

        // 3 dias consecutivos no proprio dia 3 -> sequencia = 3
        assertEquals(3, CaliformRepository.computeCalendarStreakDays(listOf(hDay1, hDay2, hDay3), dayMillis(3), tz))
        // No dia 4 (ainda pode treinar hoje) -> mantem 3
        assertEquals(3, CaliformRepository.computeCalendarStreakDays(listOf(hDay1, hDay2, hDay3), dayMillis(4), tz))
        // No dia 5 (falhou o dia 4 completo) -> zera para 0 (nao fica preso em 1+)
        assertEquals(0, CaliformRepository.computeCalendarStreakDays(listOf(hDay1, hDay2, hDay3), dayMillis(5), tz))

        // Volta a treinar no dia 5 -> reinicia em 1
        val hDay5 = hDay1.copy(id = "h5", dateFormatted = "05/12", timestampMillis = dayMillis(5))
        assertEquals(1, CaliformRepository.computeCalendarStreakDays(listOf(hDay1, hDay2, hDay3, hDay5), dayMillis(5), tz))
    }

    @Test
    fun testSeparatedRoleReportsChronologicalSeriesAndUserStats() {
        val tz = java.util.TimeZone.getTimeZone("Europe/Lisbon")
        fun ts(day: Int, hour: Int): Long = java.util.Calendar.getInstance(tz).apply {
            set(2026, java.util.Calendar.DECEMBER, day, hour, 15, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }.timeInMillis

        val adm = CalisthenicsData.createDefaultEmptyUser().copy(id = "adm_1", name = "Ze Admin", role = "admin", isAdmin = true)
        val prof = CalisthenicsData.createDefaultEmptyUser().copy(id = "prof_1", name = "Ana Prof", role = "professor")
        val stuEntered = CalisthenicsData.createDefaultEmptyUser().copy(id = "stu_1", name = "Carlos Aluno", role = "user")
        val stuMissing = CalisthenicsData.createDefaultEmptyUser().copy(id = "stu_2", name = "Bruno Aluno", role = "aluno")

        val sessions = listOf(
            com.example.caliform.model.AnalyticsSessionRecord("s_adm", "adm_1", "2026-12-04", "2026-12", "2026", com.example.caliform.model.DayPeriod.MANHA, 12, 0, 0, ts(4, 9)),
            com.example.caliform.model.AnalyticsSessionRecord("s_prof", "prof_1", "2026-12-03", "2026-12", "2026", com.example.caliform.model.DayPeriod.TARDE, 22, 10, 0, ts(3, 14)),
            com.example.caliform.model.AnalyticsSessionRecord("s_stu_new", "stu_1", "2026-12-04", "2026-12", "2026", com.example.caliform.model.DayPeriod.FIM_DE_TARDE, 40, 30, 1, ts(4, 18)),
            com.example.caliform.model.AnalyticsSessionRecord("s_stu_old", "stu_1", "2026-12-01", "2026-12", "2026", com.example.caliform.model.DayPeriod.MANHA, 20, 10, 1, ts(1, 8))
        )

        val snapshot = com.example.caliform.ai.AdminReportsContextBuilder.buildSnapshot(
            allUsers = listOf(adm, prof, stuEntered, stuMissing),
            sessions = sessions,
            nowMillis = ts(4, 19),
            timeZone = tz
        )

        // Separacao estrita por papel
        assertEquals(1, snapshot.admReport.enteredUsersCount)
        assertEquals(0, snapshot.admReport.notEnteredUsersCount)
        assertTrue(snapshot.admReport.entryLogs.all { it.uid == "adm_1" })

        assertEquals(1, snapshot.profReport.enteredUsersCount)
        assertTrue(snapshot.profReport.entryLogs.all { it.uid == "prof_1" })

        assertEquals(1, snapshot.alunoReport.enteredUsersCount)
        assertEquals(1, snapshot.alunoReport.notEnteredUsersCount)
        assertTrue(snapshot.alunoReport.entryLogs.all { it.uid == "stu_1" })

        // Serie diaria estritamente cronologica (2026-12-01 -> 2026-12-04)
        assertEquals(listOf("2026-12-01", "2026-12-04"), snapshot.alunoReport.dailySeries.map { it.keyLabel })
        assertTrue(snapshot.alunoReport.dailySeries[0].sortOrderMillis < snapshot.alunoReport.dailySeries[1].sortOrderMillis)

        // Status Verde/Vermelho ordenado com entradas primeiro (Carlos entered=true -> Bruno entered=false)
        assertEquals(listOf("Carlos Aluno", "Bruno Aluno"), snapshot.alunoReport.usersStatus.map { it.name })
        assertTrue(snapshot.alunoReport.usersStatus[0].hasEntered)
        assertEquals(false, snapshot.alunoReport.usersStatus[1].hasEntered)

        // Relatorio detalhado individual com Max/Min/Media
        val history = listOf(
            com.example.caliform.model.HistoryRecord(
                id = "w1", workoutTitle = "Treino A", dateFormatted = "01/12", durationMinutes = 10,
                completedExerciseNames = listOf("Flexoes"), difficulty = DifficultyLevel.BEGINNER,
                pointsEarned = 100, timestampMillis = ts(1, 8)
            ),
            com.example.caliform.model.HistoryRecord(
                id = "w2", workoutTitle = "Treino B", dateFormatted = "04/12", durationMinutes = 30,
                completedExerciseNames = listOf("Muscle-Up"), difficulty = DifficultyLevel.ADVANCED,
                pointsEarned = 300, timestampMillis = ts(4, 18)
            )
        )
        val detail = com.example.caliform.ai.AdminReportsContextBuilder.buildUserDetailedReport(
            user = stuEntered,
            allSessions = sessions,
            workoutHistory = history,
            allUsers = listOf(adm, prof, stuEntered, stuMissing),
            nowMillis = ts(4, 19),
            timeZone = tz
        )
        assertEquals(2, detail.totalEntries)
        assertEquals(30, detail.workoutStats.maxDurationMinutes)
        assertEquals(10, detail.workoutStats.minDurationMinutes)
        assertEquals(20.0, detail.workoutStats.avgDurationMinutes, 0.01)
        assertEquals(300, detail.workoutStats.maxPoints)
        assertEquals(100, detail.workoutStats.minPoints)
        assertEquals(200.0, detail.workoutStats.avgPoints, 0.01)
        assertEquals(2, detail.workoutStats.activeDaysCount)

        // Pagina 2: Donut por periodo, barras S T Q Q S S D, tabela detalhada e exclusao de ADM no ranking
        assertEquals(2, detail.workoutsCountByPeriod[com.example.caliform.model.UserReportPeriodFilter.ANNUAL])
        assertEquals(1, detail.workoutsCountByPeriod[com.example.caliform.model.UserReportPeriodFilter.DAILY])
        val annualBuckets = detail.levelDistributionByPeriod[com.example.caliform.model.UserReportPeriodFilter.ANNUAL].orEmpty()
        assertEquals(1, annualBuckets.first { it.levelCode == "I" }.count)
        assertEquals(0, annualBuckets.first { it.levelCode == "M" }.count)
        assertEquals(1, annualBuckets.first { it.levelCode == "A" }.count)

        val bars = detail.weekdayBarsByFilter["ALL|ALL"].orEmpty()
        assertEquals(7, bars.size)
        // 2026-12-01 eh Terca (idx 1) = 10m; 2026-12-04 eh Sexta (idx 4) = 30m
        assertEquals(10, bars[1].totalMinutes)
        assertEquals(30, bars[4].totalMinutes)

        val monthlyTable = detail.detailTableByPeriod[com.example.caliform.model.UserTablePeriodFilter.MONTHLY].orEmpty()
        assertEquals(1, monthlyTable.size)
        assertEquals("2026-12", monthlyTable.first().periodLabel)
        assertEquals(2, monthlyTable.first().workoutsCount)
        assertEquals(40, monthlyTable.first().workoutMinutes)
        assertEquals(2, monthlyTable.first().entriesCount)
        assertEquals(400, monthlyTable.first().pointsEarned)

        val admDetail = com.example.caliform.ai.AdminReportsContextBuilder.buildUserDetailedReport(
            user = adm,
            allSessions = sessions,
            workoutHistory = emptyList(),
            allUsers = listOf(adm, prof, stuEntered),
            nowMillis = ts(4, 19),
            timeZone = tz
        )
        assertEquals(null, admDetail.rankPosition)
    }

    @Test
    fun testSnapshotGenderAgeAndWeeklyPlanDemotivationBuckets() {
        val tz = java.util.TimeZone.getTimeZone("Europe/Lisbon")
        val nowMillis = java.util.Calendar.getInstance(tz).apply {
            set(2026, java.util.Calendar.DECEMBER, 4, 18, 0, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }.timeInMillis

        val s1 = CalisthenicsData.createDefaultEmptyUser().copy(
            id = "s_1", name = "Aluno Um", role = "user",
            genero = "Masculino", idade = 16, planoSemanal = "3t/s"
        )
        val s2 = CalisthenicsData.createDefaultEmptyUser().copy(
            id = "s_2", name = "Aluna Dois", role = "aluno",
            genero = "Feminino", idade = 21, planoSemanal = "3t/s"
        )
        val s3 = CalisthenicsData.createDefaultEmptyUser().copy(
            id = "s_3", name = "Atleta Tres", role = "user",
            genero = "Outro", idade = 0, planoSemanal = "5t/s"
        )
        // s1 cumpriu 3 treinos na semana (sem desmotivacao), s2 cumpriu apenas 1 treino (desmotivada face a 3t/s), s3 0 treinos (desmotivado face a 5t/s)
        val sessions = listOf(
            com.example.caliform.model.AnalyticsSessionRecord("sess1", "s_1", "2026-12-03", "2026-12", "2026", com.example.caliform.model.DayPeriod.TARDE, 30, 25, 3, nowMillis - 3600_000L),
            com.example.caliform.model.AnalyticsSessionRecord("sess2", "s_2", "2026-12-04", "2026-12", "2026", com.example.caliform.model.DayPeriod.TARDE, 15, 10, 1, nowMillis - 1800_000L)
        )

        val snapshot = com.example.caliform.ai.AdminReportsContextBuilder.buildSnapshot(
            allUsers = listOf(s1, s2, s3),
            sessions = sessions,
            nowMillis = nowMillis,
            timeZone = tz
        )

        assertEquals(1, snapshot.genderDistribution.first { it.genderCode == "MASCULINO" }.count)
        assertEquals(1, snapshot.genderDistribution.first { it.genderCode == "FEMININO" }.count)
        assertEquals(1, snapshot.genderDistribution.first { it.genderCode == "OUTRO" }.count)
        assertTrue(snapshot.ageDistribution.any { it.count > 0 })

        val plan3 = snapshot.weeklyPlanDistribution.first { it.planCode == "3t/s" }
        assertEquals(2, plan3.totalUsersInPlan)
        assertEquals(1, plan3.adheringUsersCount)
        assertEquals(1, plan3.demotivatedUsersCount)

        val plan5 = snapshot.weeklyPlanDistribution.first { it.planCode == "5t/s" }
        assertEquals(1, plan5.totalUsersInPlan)
        assertEquals(0, plan5.adheringUsersCount)
        assertEquals(1, plan5.demotivatedUsersCount)
    }

    @Test
    fun testMapFirebaseAuthErrorCodesAndLocalizedAuthMessages() {
        assertEquals(
            "EMAIL_PASSWORD_PROVIDER_DISABLED",
            CaliformRepository.mapFirebaseAuthErrorCode("ERROR_OPERATION_NOT_ALLOWED")
        )
        assertEquals(
            "INVALID_PASSWORD",
            CaliformRepository.mapFirebaseAuthErrorCode("ERROR_WRONG_PASSWORD")
        )
        assertEquals(
            "INVALID_PASSWORD",
            CaliformRepository.mapFirebaseAuthErrorCode("ERROR_INVALID_CREDENTIAL")
        )
        assertEquals(
            "ACCOUNT_DISABLED",
            CaliformRepository.mapFirebaseAuthErrorCode("ERROR_USER_DISABLED")
        )
        assertEquals(
            "TOO_MANY_ATTEMPTS",
            CaliformRepository.mapFirebaseAuthErrorCode("ERROR_TOO_MANY_REQUESTS")
        )
        assertEquals(
            "INVALID_EMAIL",
            CaliformRepository.mapFirebaseAuthErrorCode("ERROR_INVALID_EMAIL")
        )
        assertEquals(
            "WEAK_PASSWORD",
            CaliformRepository.mapFirebaseAuthErrorCode("ERROR_WEAK_PASSWORD")
        )
        assertEquals(
            "ACCOUNT_ALREADY_EXISTS_USE_SIGN_IN",
            CaliformRepository.mapFirebaseAuthErrorCode("ERROR_EMAIL_ALREADY_IN_USE")
        )

        com.example.caliform.i18n.AppLanguage.supportedLanguages.forEach { lang ->
            val s = com.example.caliform.i18n.stringsFor(lang)
            assertTrue(s.authErrEmailProviderDisabled.isNotBlank())
            assertTrue(s.authErrAccountDisabled.isNotBlank())
            assertTrue(s.authErrTooManyAttempts.isNotBlank())
            assertTrue(s.authErrNetwork.isNotBlank())
            assertTrue(s.authTabSignIn.isNotBlank())
            assertTrue(s.authTabCreateAccount.isNotBlank())
            assertTrue(s.authCreateSubmitButton.isNotBlank())
            assertTrue(s.authErrAccountExistsUseSignIn.isNotBlank())
            assertTrue(s.authErrAccountNotFoundUseCreate.isNotBlank())
            assertTrue(s.authErrorSendResetCta.isNotBlank())
        }
    }
}


