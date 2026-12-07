package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.caliform.data.CaliformRepository
import com.example.caliform.data.CalisthenicsData
import com.example.caliform.model.BodyArea
import com.example.caliform.model.DifficultyLevel
import com.example.caliform.model.DurationCategory
import com.example.caliform.model.Equipment
import kotlinx.coroutines.runBlocking
import kotlin.math.roundToInt
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("CaliForm", appName)
    }

    @Test
    fun `repository filters exercises by body area and difficulty`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = CaliformRepository(context, useCloudSync = false)

        // Upper body beginner
        val upperBeginner = repo.getExercises(
            bodyArea = BodyArea.UPPER_BODY,
            difficulty = DifficultyLevel.BEGINNER,
            equipment = null,
            searchQuery = ""
        )
        assertTrue(upperBeginner.isNotEmpty())
        assertTrue(upperBeginner.all { it.bodyArea == BodyArea.UPPER_BODY && it.difficulty == DifficultyLevel.BEGINNER })

        // Core advanced
        val coreAdvanced = repo.getExercises(
            bodyArea = BodyArea.CORE,
            difficulty = DifficultyLevel.ADVANCED,
            equipment = null,
            searchQuery = ""
        )
        assertTrue(coreAdvanced.isNotEmpty())
        assertTrue(coreAdvanced.all { it.bodyArea == BodyArea.CORE && it.difficulty == DifficultyLevel.ADVANCED })
    }

    @Test
    fun `repository filters exercises by equipment`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = CaliformRepository(context, useCloudSync = false)

        val bar175Ex = repo.getExercises(null, null, Equipment.BARRA_175, "")
        assertTrue(bar175Ex.isNotEmpty())
        assertTrue(bar175Ex.all { it.equipmentNeeded.contains(Equipment.BARRA_175) })

        val dipsEx = repo.getExercises(null, null, Equipment.PARALELAS_1M, "")
        assertTrue(dipsEx.isNotEmpty())
        assertTrue(dipsEx.all { it.equipmentNeeded.contains(Equipment.PARALELAS_1M) })
    }

    @Test
    fun `AI generator creates customized workout for selected equipments`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = CaliformRepository(context, useCloudSync = false)

        val aiWorkout = repo.generateAiWorkout(
            difficulty = DifficultyLevel.BEGINNER,
            durationMinutes = 15,
            selectedEquipment = listOf(Equipment.BARRA_175, Equipment.BANCO_ABDOMINAIS)
        )

        assertNotNull(aiWorkout)
        assertEquals(DifficultyLevel.BEGINNER, aiWorkout.difficulty)
        assertEquals(15, aiWorkout.durationMinutes)
        assertTrue(aiWorkout.isAiGenerated)
        assertTrue(aiWorkout.exerciseIds.isNotEmpty())
    }

    @Test
    fun `repository records completed workout into history and increments points`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = CaliformRepository(context, useCloudSync = false)
        repo.setLocalUserForTests(
            com.example.caliform.model.UserProfile(
                id = "uid_rui",
                name = "Rui Santos",
                email = "rui.santos@gmail.com",
                studentLevel = "Nível 1 • Aluno Iniciante",
                avatarInitial = "R",
                targetGoal = "Aprender flexões e barra baixa"
            )
        )

        val initialHistoryCount = repo.history.value.size
        val initialWorkoutsCompleted = repo.currentUser.value.totalWorkoutsCompleted
        assertEquals(0, repo.currentUser.value.rankingPoints)
        assertEquals(0, repo.currentUser.value.weeklyPoints)

        // Quinta-feira, 19 de Novembro de 2026 (dia útil de pontuação)
        val weekdayCal = java.util.Calendar.getInstance(CaliformRepository.LISBON_TIMEZONE).apply {
            set(2026, java.util.Calendar.NOVEMBER, 19, 15, 0, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }

        repo.recordCompletedWorkout(
            workoutTitle = "Treino 15 min: Circuito do Parque",
            durationMinutes = 15,
            exerciseNames = listOf("Flexões", "Remada Australiana"),
            difficulty = DifficultyLevel.BEGINNER,
            ratingStars = 5,
            notes = "Boa sessão de treino.",
            timestampMillis = weekdayCal.timeInMillis
        )

        assertEquals(initialHistoryCount + 1, repo.history.value.size)
        assertEquals(initialWorkoutsCompleted + 1, repo.currentUser.value.totalWorkoutsCompleted)
        assertEquals("Treino 15 min: Circuito do Parque", repo.history.value.first().workoutTitle)
        assertTrue(repo.currentUser.value.rankingPoints > 0)
        assertTrue(repo.currentUser.value.weeklyPoints > 0)
    }

    @Test
    fun `student leaderboard calculates rank and strictly descending sorted order`() {
        val users = listOf(
            com.example.caliform.model.UserProfile(
                id = "uid_a",
                name = "Carlos Silva",
                email = "",
                studentLevel = "Nível 1 • Aluno Iniciante",
                avatarInitial = "C",
                targetGoal = "Consistência",
                rankingPoints = 120,
                weeklyPoints = 120,
                totalWorkoutsCompleted = 2,
                totalMinutesTrained = 30
            ),
            com.example.caliform.model.UserProfile(
                id = "uid_b",
                name = "Joana Lima",
                email = "",
                studentLevel = "Nível 2 • Praticante Intermédio",
                avatarInitial = "J",
                targetGoal = "Muscle-up",
                rankingPoints = 450,
                weeklyPoints = 450,
                athleteClass = com.example.caliform.model.AthleteClass.OURO,
                totalWorkoutsCompleted = 4,
                totalMinutesTrained = 90
            )
        )

        val leaderboard = CaliformRepository.buildLeaderboard(users, currentUid = "uid_a")
        assertEquals(2, leaderboard.size)
        assertEquals("Joana Lima", leaderboard[0].name)
        assertEquals(1, leaderboard[0].rank)
        assertEquals(false, leaderboard[0].isCurrentUser)
        assertEquals("Carlos Silva", leaderboard[1].name)
        assertEquals(2, leaderboard[1].rank)
        assertEquals(true, leaderboard[1].isCurrentUser)
    }

    @Test
    fun `AI chat memory generates greeting with mission and handles acceptance`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = CaliformRepository(context, useCloudSync = false)

        repo.initAiChatMemory()
        val messages = repo.chatMessages.value
        assertTrue(messages.isNotEmpty())

        val introMsg = messages.first()
        assertTrue(introMsg.isFromAi)
        assertNotNull(introMsg.recommendedWorkout)

        val acceptedWorkout = repo.acceptMission(introMsg.id)
        assertNotNull(acceptedWorkout)
        assertEquals(introMsg.recommendedWorkout!!.id, acceptedWorkout!!.id)

        val updatedMsg = repo.chatMessages.value.find { it.id == introMsg.id }
        assertEquals(com.example.caliform.model.MissionStatus.ACCEPTED, updatedMsg!!.missionStatus)
    }

    @Test
    fun `new athlete profile starts with zeroed stats and empty charts`() {
        val emptyUser = CalisthenicsData.createDefaultEmptyUser()
        assertEquals(0, emptyUser.rankingPoints)
        assertEquals(0, emptyUser.totalWorkoutsCompleted)
        assertEquals(0, emptyUser.totalMinutesTrained)
        assertEquals(0, emptyUser.currentStreakDays)
        assertTrue(emptyUser.masteredExerciseIds.isEmpty())

        val emptyChart = com.example.caliform.ui.components.generateWeeklyDataForStudent(
            user = emptyUser,
            historyList = emptyList()
        )
        assertEquals(7, emptyChart.size)
        assertTrue(emptyChart.all { it.minutes == 0 })
    }

    @Test
    fun `weekly chart maps Wednesday workout strictly to Wednesday and preserves it on Thursday`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = CaliformRepository(context, useCloudSync = false)
        repo.setLocalUserForTests(
            com.example.caliform.model.UserProfile(
                id = "uid_ana",
                name = "Ana Costa",
                email = "ana.costa@gmail.com",
                studentLevel = "Nível 1 • Aluno Iniciante",
                avatarInitial = "A",
                targetGoal = "Treinar"
            )
        )

        val tz = java.util.TimeZone.getTimeZone("Europe/Lisbon")
        // Quarta-feira, 18 de Novembro de 2026 às 15:00
        val wednesdayCal = java.util.Calendar.getInstance(tz).apply {
            set(2026, java.util.Calendar.NOVEMBER, 18, 15, 0, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }
        val wednesdayMillis = wednesdayCal.timeInMillis

        repo.recordCompletedWorkout(
            workoutTitle = "Treino de Quarta",
            durationMinutes = 25,
            exerciseNames = listOf("Flexões"),
            difficulty = DifficultyLevel.BEGINNER,
            timestampMillis = wednesdayMillis
        )

        // Verificar no proprio dia (Quarta-feira): indice 2 ("Qua") deve ter 25m
        val chartOnWednesday = com.example.caliform.ui.components.generateWeeklyDataForStudent(
            user = repo.currentUser.value,
            historyList = repo.history.value,
            nowMillis = wednesdayMillis,
            timeZone = tz
        )
        assertEquals(0, chartOnWednesday[0].minutes) // Seg
        assertEquals(0, chartOnWednesday[1].minutes) // Ter
        assertEquals(25, chartOnWednesday[2].minutes) // Qua
        assertEquals("Qua", chartOnWednesday[2].dayLabel)
        assertEquals(0, chartOnWednesday[3].minutes) // Qui

        // Simular que ja e Quinta-feira (dia seguinte): o treino de Quarta CONTINUA na Quarta!
        val thursdayCal = (wednesdayCal.clone() as java.util.Calendar).apply {
            add(java.util.Calendar.DAY_OF_YEAR, 1)
        }
        val chartOnThursday = com.example.caliform.ui.components.generateWeeklyDataForStudent(
            user = repo.currentUser.value,
            historyList = repo.history.value,
            nowMillis = thursdayCal.timeInMillis,
            timeZone = tz
        )
        assertEquals(25, chartOnThursday[2].minutes) // Continua na Quarta
        assertEquals(0, chartOnThursday[3].minutes)  // Quinta ainda vazia
    }

    @Test
    fun `weekly chart handles Sunday correctly and ignores previous week workouts`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = CaliformRepository(context, useCloudSync = false)
        repo.setLocalUserForTests(
            com.example.caliform.model.UserProfile(
                id = "uid_joao",
                name = "Joao Dias",
                email = "joao.dias@gmail.com",
                studentLevel = "Nível 1 • Aluno Iniciante",
                avatarInitial = "J",
                targetGoal = "Treinar"
            )
        )

        val tz = java.util.TimeZone.getTimeZone("America/New_York")
        // Quarta-feira da semana anterior (11 Nov 2026)
        val lastWeekWed = java.util.Calendar.getInstance(tz).apply {
            set(2026, java.util.Calendar.NOVEMBER, 11, 10, 0, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }.timeInMillis

        // Domingo da semana atual (22 Nov 2026)
        val thisSunday = java.util.Calendar.getInstance(tz).apply {
            set(2026, java.util.Calendar.NOVEMBER, 22, 18, 0, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }.timeInMillis

        repo.recordCompletedWorkout("Treino Antigo", 40, listOf("Flexões"), DifficultyLevel.BEGINNER, timestampMillis = lastWeekWed)
        repo.recordCompletedWorkout("Treino Domingo", 30, listOf("Prancha"), DifficultyLevel.INTERMEDIATE, timestampMillis = thisSunday)

        val chartOnSunday = com.example.caliform.ui.components.generateWeeklyDataForStudent(
            user = repo.currentUser.value,
            historyList = repo.history.value,
            nowMillis = thisSunday,
            timeZone = tz
        )
        assertEquals(0, chartOnSunday[2].minutes)  // Quarta da semana passada NAO entra esta semana
        assertEquals(30, chartOnSunday[6].minutes) // Domingo (indice 6) conta 30m
        assertEquals("Dom", chartOnSunday[6].dayLabel)
    }

    @Test
    fun `anti cheat proportional calculation returns zero for zero completed and scales properly`() {
        assertEquals(
            0,
            CaliformRepository.calculateProportionalPoints(
                fullDurationMinutes = 30,
                difficulty = DifficultyLevel.INTERMEDIATE,
                completedSteps = 0,
                totalSteps = 6
            )
        )
        assertEquals(
            0,
            CaliformRepository.calculateProportionalDuration(
                fullDurationMinutes = 30,
                completedSteps = 0,
                totalSteps = 6
            )
        )

        val fullPoints = CaliformRepository.calculateMissionPoints(30, DifficultyLevel.INTERMEDIATE)
        val halfPoints = CaliformRepository.calculateProportionalPoints(
            fullDurationMinutes = 30,
            difficulty = DifficultyLevel.INTERMEDIATE,
            completedSteps = 3,
            totalSteps = 6
        )
        assertEquals((fullPoints * 0.5f).roundToInt(), halfPoints)
        assertEquals(
            15,
            CaliformRepository.calculateProportionalDuration(
                fullDurationMinutes = 30,
                completedSteps = 3,
                totalSteps = 6
            )
        )
    }

    @Test
    fun `anti cheat submitCompletedWorkout does not add points or history when zero exercises completed`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = CaliformRepository(context, useCloudSync = false)
        repo.setLocalUserForTests(
            com.example.caliform.model.UserProfile(
                id = "uid_anti_zero",
                name = "Miguel Lopes",
                email = "miguel@gmail.com",
                studentLevel = "Nível 1 • Aluno Iniciante",
                avatarInitial = "M",
                targetGoal = "Barra fixa"
            )
        )

        val result = repo.submitCompletedWorkout(
            workoutTitle = "Treino 15 min: Circuito",
            fullWorkoutDurationMinutes = 15,
            completedExerciseNames = emptyList(),
            difficulty = DifficultyLevel.BEGINNER,
            completedStepsCount = 0,
            totalStepsCount = 6
        )

        assertTrue(result.isSuccess)
        assertEquals(0, repo.currentUser.value.rankingPoints)
        assertEquals(0, repo.currentUser.value.totalWorkoutsCompleted)
        assertEquals(0, repo.currentUser.value.totalMinutesTrained)
        assertTrue(repo.history.value.isEmpty())
    }

    @Test
    fun `anti cheat submitCompletedWorkout grants only proportional points for completed exercises`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = CaliformRepository(context, useCloudSync = false)
        repo.setLocalUserForTests(
            com.example.caliform.model.UserProfile(
                id = "uid_anti_half",
                name = "Sofia Martins",
                email = "sofia@gmail.com",
                studentLevel = "Nível 2 • Praticante Intermédio",
                avatarInitial = "S",
                targetGoal = "Dips e remada"
            )
        )

        val expectedPoints = CaliformRepository.calculateProportionalPoints(
            fullDurationMinutes = 30,
            difficulty = DifficultyLevel.INTERMEDIATE,
            completedSteps = 3,
            totalSteps = 6
        )

        val mondayScoringMillis = java.util.Calendar.getInstance(CaliformRepository.LISBON_TIMEZONE).apply {
            set(2026, java.util.Calendar.NOVEMBER, 16, 11, 0, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }.timeInMillis

        val result = repo.submitCompletedWorkout(
            workoutTitle = "Treino 30 min: Superior",
            fullWorkoutDurationMinutes = 30,
            completedExerciseNames = listOf("Flexões", "Remada Australiana"),
            difficulty = DifficultyLevel.INTERMEDIATE,
            completedStepsCount = 3,
            totalStepsCount = 6,
            timestampMillis = mondayScoringMillis
        )

        assertTrue(result.isSuccess)
        assertEquals(expectedPoints, repo.currentUser.value.rankingPoints)
        assertEquals(1, repo.currentUser.value.totalWorkoutsCompleted)
        assertEquals(15, repo.currentUser.value.totalMinutesTrained)
        assertEquals(1, repo.history.value.size)
        assertEquals(listOf("Flexões", "Remada Australiana"), repo.history.value.first().completedExerciseNames)
        assertEquals(expectedPoints, repo.history.value.first().pointsEarned)
    }

    @Test
    fun `weekend workouts award 0 weekly points while still recording workout history`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = CaliformRepository(context, useCloudSync = false)
        repo.setLocalUserForTests(
            com.example.caliform.model.UserProfile(
                id = "uid_weekend",
                name = "Tiago Rocha",
                email = "tiago@gmail.com",
                studentLevel = "Nível 1 • Aluno Iniciante",
                avatarInitial = "T",
                targetGoal = "Consistência"
            )
        )

        val lisbon = CaliformRepository.LISBON_TIMEZONE
        // Sábado, 21 de Novembro de 2026 às 11:00
        val saturdayMillis = java.util.Calendar.getInstance(lisbon).apply {
            set(2026, java.util.Calendar.NOVEMBER, 21, 11, 0, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }.timeInMillis

        // Segunda-feira, 16 de Novembro de 2026 às 11:00
        val mondayMillis = java.util.Calendar.getInstance(lisbon).apply {
            set(2026, java.util.Calendar.NOVEMBER, 16, 11, 0, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }.timeInMillis

        assertEquals(false, CaliformRepository.isScoringDay(saturdayMillis, lisbon))
        assertEquals(true, CaliformRepository.isScoringDay(mondayMillis, lisbon))

        val result = repo.submitCompletedWorkout(
            workoutTitle = "Treino de Sábado",
            fullWorkoutDurationMinutes = 30,
            completedExerciseNames = listOf("Flexões"),
            difficulty = DifficultyLevel.INTERMEDIATE,
            completedStepsCount = 6,
            totalStepsCount = 6,
            timestampMillis = saturdayMillis
        )

        assertTrue(result.isSuccess)
        assertEquals(0, repo.currentUser.value.weeklyPoints)
        assertEquals(0, repo.currentUser.value.rankingPoints)
        assertEquals(1, repo.currentUser.value.totalWorkoutsCompleted)
        assertEquals(1, repo.history.value.size)
        assertEquals(0, repo.history.value.first().pointsEarned)
    }

    @Test
    fun `weekly season key rolls over strictly at Sunday 14h00 Lisbon time`() {
        val lisbon = CaliformRepository.LISBON_TIMEZONE
        val sundayBefore14 = java.util.Calendar.getInstance(lisbon).apply {
            set(2026, java.util.Calendar.NOVEMBER, 22, 13, 59, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }.timeInMillis
        val sundayAt14 = java.util.Calendar.getInstance(lisbon).apply {
            set(2026, java.util.Calendar.NOVEMBER, 22, 14, 0, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }.timeInMillis
        val mondayAfter = java.util.Calendar.getInstance(lisbon).apply {
            set(2026, java.util.Calendar.NOVEMBER, 23, 9, 0, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }.timeInMillis

        assertEquals("2026-W47", CaliformRepository.getCompetitiveWeekKey(sundayBefore14, lisbon))
        assertEquals("2026-W48", CaliformRepository.getCompetitiveWeekKey(sundayAt14, lisbon))
        assertEquals("2026-W48", CaliformRepository.getCompetitiveWeekKey(mondayAfter, lisbon))
    }

    @Test
    fun `progressive 6-class promotion thresholds and PC overflow work accurately`() {
        // Bronze (20 PC) -> Prata (40 PC) -> Ouro (80 PC) -> Platina (120 PC) -> Esmeralda (200 PC) -> Diamante
        assertEquals(com.example.caliform.model.AthleteClass.PRATA to 0, CaliformRepository.applyClassPoints(com.example.caliform.model.AthleteClass.BRONZE, 0, 20))
        assertEquals(com.example.caliform.model.AthleteClass.PRATA to 5, CaliformRepository.applyClassPoints(com.example.caliform.model.AthleteClass.BRONZE, 15, 10))
        assertEquals(com.example.caliform.model.AthleteClass.OURO to 0, CaliformRepository.applyClassPoints(com.example.caliform.model.AthleteClass.PRATA, 20, 20))
        assertEquals(com.example.caliform.model.AthleteClass.PLATINA to 10, CaliformRepository.applyClassPoints(com.example.caliform.model.AthleteClass.OURO, 70, 20))
        assertEquals(com.example.caliform.model.AthleteClass.ESMERALDA to 0, CaliformRepository.applyClassPoints(com.example.caliform.model.AthleteClass.PLATINA, 100, 20))
        assertEquals(com.example.caliform.model.AthleteClass.DIAMANTE to 0, CaliformRepository.applyClassPoints(com.example.caliform.model.AthleteClass.ESMERALDA, 180, 20))
        assertEquals(com.example.caliform.model.AthleteClass.DIAMANTE to 25, CaliformRepository.applyClassPoints(com.example.caliform.model.AthleteClass.DIAMANTE, 5, 20))
    }

    @Test
    fun `weekly rollover awards Top 3 medals, Top 5 PC, and resets weeklyPoints to 0`() {
        val athletes = (1..6).map { idx ->
            com.example.caliform.model.UserProfile(
                id = "uid_$idx",
                name = "Atleta $idx",
                email = "",
                studentLevel = "Nível 1 • Aluno Iniciante",
                avatarInitial = "A",
                targetGoal = "Treinar",
                weeklyPoints = (7 - idx) * 100, // 600, 500, 400, 300, 200, 100
                totalWorkoutsCompleted = 3,
                totalMinutesTrained = 45
            )
        }

        val (updated, summary) = CaliformRepository.computeWeeklyRolloverUpdates(athletes)
        assertEquals(5, summary.size)
        assertTrue(updated.all { it.weeklyPoints == 0 })

        // 1º: +1 Ouro, +20 PC -> promove Bronze -> Prata (0 PC)
        assertEquals(1, updated[0].goldMedals)
        assertEquals(com.example.caliform.model.AthleteClass.PRATA, updated[0].athleteClass)
        assertEquals(0, updated[0].classPoints)

        // 2º: +1 Prata, +10 PC
        assertEquals(1, updated[1].silverMedals)
        assertEquals(com.example.caliform.model.AthleteClass.BRONZE, updated[1].athleteClass)
        assertEquals(10, updated[1].classPoints)

        // 3º: +1 Bronze, +10 PC
        assertEquals(1, updated[2].bronzeMedals)
        assertEquals(10, updated[2].classPoints)

        // 4º & 5º: 0 medalhas, +5 PC
        assertEquals(0, updated[3].goldMedals + updated[3].silverMedals + updated[3].bronzeMedals)
        assertEquals(5, updated[3].classPoints)
        assertEquals(5, updated[4].classPoints)

        // 6º: 0 medalhas, 0 PC
        assertEquals(0, updated[5].classPoints)
        assertEquals(3, updated[5].totalWorkoutsCompleted) // histórico preservado
    }

    @Test
    fun `calcularConquistas computes all 30 achievements and Mestre master achievement accurately`() {
        val starter = com.example.caliform.model.UserProfile(
            id = "uid_conq_1",
            name = "Beatriz Mota",
            email = "",
            studentLevel = "Nível 1",
            avatarInitial = "B",
            targetGoal = "Consistência",
            currentStreakDays = 5,
            totalWorkoutsCompleted = 5,
            totalMinutesTrained = 120,
            rankingPoints = 0,
            missoesIaConcluidas = 1,
            treinosIniciante = 5,
            treinosIntermedio = 1,
            treinosAvancado = 0
        )
        // Rank 2 mas pontuacao = 0 -> conquistas Top 1/2/3 continuam bloqueadas
        val initialList = com.example.caliform.model.calcularConquistas(starter, posicaoRanking = 2)
        assertEquals(30, initialList.size)
        assertTrue(initialList.first { it.id == "div_bem_vindo" }.desbloqueada)
        assertTrue(initialList.first { it.id == "seq_consistente" }.desbloqueada)
        assertTrue(initialList.first { it.id == "seq_consistencia_ferro" }.desbloqueada)
        assertEquals(false, initialList.first { it.id == "seq_mente_corpo_aco" }.desbloqueada)
        assertTrue(initialList.first { it.id == "div_primeiros_passos" }.desbloqueada)
        assertTrue(initialList.first { it.id == "div_salto_nivel" }.desbloqueada)
        assertEquals(false, initialList.first { it.id == "div_versatil" }.desbloqueada)
        assertEquals(false, initialList.first { it.id == "soc_top_3" }.desbloqueada)
        assertEquals(false, initialList.first { it.id == "div_mestre" }.desbloqueada)

        // Com 29 conquistas desbloqueadas, Mestre (30ª) desbloqueia automaticamente
        val champion = starter.copy(
            currentStreakDays = 90,
            totalWorkoutsCompleted = 40,
            totalMinutesTrained = 10_000,
            maiorSessaoMinutos = 120,
            rankingPoints = 500,
            weeklyPoints = 500,
            missoesIaConcluidas = 30,
            missoesSeguidasSemRecusar = 3,
            treinosRecuperacaoConcluidos = 1,
            treinosIniciante = 5,
            treinosIntermedio = 2,
            treinosAvancado = 1,
            totalAmigos = 5,
            mensagensEnviadas = 3,
            melhorPosicaoRanking = 1,
            posicoesRankingAlcancadas = listOf(1, 2, 3)
        )
        val unlockedAll = com.example.caliform.model.calcularConquistas(champion, posicaoRanking = 1)
        assertEquals(30, unlockedAll.size)
        assertTrue(unlockedAll.all { it.desbloqueada })
        assertTrue(unlockedAll.first { it.id == "div_mestre" }.desbloqueada)
    }

    @Test
    fun `submitCompletedWorkout increments missoesIaConcluidas only for concluded AI Coach missions`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = CaliformRepository(context, useCloudSync = false)
        repo.setLocalUserForTests(
            com.example.caliform.model.UserProfile(
                id = "uid_ia_conq",
                name = "Rui Ferreira",
                email = "rui@gmail.com",
                studentLevel = "Nível 1",
                avatarInitial = "R",
                targetGoal = "Treinar com IA"
            )
        )

        // 0 exercícios concluídos -> não incrementa missoesIaConcluidas
        repo.submitCompletedWorkout(
            workoutTitle = "Missão IA",
            fullWorkoutDurationMinutes = 15,
            completedExerciseNames = emptyList(),
            difficulty = DifficultyLevel.BEGINNER,
            completedStepsCount = 0,
            totalStepsCount = 4,
            isFromAiCoach = true
        )
        assertEquals(0, repo.currentUser.value.missoesIaConcluidas)

        // Treino normal (não IA) -> não incrementa missoesIaConcluidas
        repo.submitCompletedWorkout(
            workoutTitle = "Treino Normal",
            fullWorkoutDurationMinutes = 15,
            completedExerciseNames = listOf("Flexões"),
            difficulty = DifficultyLevel.BEGINNER,
            completedStepsCount = 4,
            totalStepsCount = 4,
            isFromAiCoach = false
        )
        assertEquals(0, repo.currentUser.value.missoesIaConcluidas)

        // Missão IA concluída -> incrementa missoesIaConcluidas para 1
        repo.submitCompletedWorkout(
            workoutTitle = "Missão IA Concluída",
            fullWorkoutDurationMinutes = 15,
            completedExerciseNames = listOf("Flexões"),
            difficulty = DifficultyLevel.BEGINNER,
            completedStepsCount = 4,
            totalStepsCount = 4,
            isFromAiCoach = true
        )
        assertEquals(1, repo.currentUser.value.missoesIaConcluidas)
    }

    @Test
    fun `setAccountLanguage persists preference and updates AI Coach greeting immediately`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences("caliform_lang_prefs", Context.MODE_PRIVATE)
        prefs.edit().clear().commit()

        val repo = CaliformRepository(context, useCloudSync = false)
        repo.setLocalUserForTests(
            com.example.caliform.model.UserProfile(
                id = "uid_lang_test",
                name = "Clara Mendes",
                email = "clara@example.com",
                studentLevel = "Nível 1 • Aluno Iniciante",
                avatarInitial = "C",
                targetGoal = "Consistência",
                idioma = "pt"
            )
        )

        assertEquals(com.example.caliform.i18n.AppLanguage.PT, repo.currentLanguage.value)
        assertTrue(repo.chatMessages.value.first().text.contains("Olá", ignoreCase = true))

        repo.setAccountLanguage(com.example.caliform.i18n.AppLanguage.EN)
        assertEquals(com.example.caliform.i18n.AppLanguage.EN, repo.currentLanguage.value)
        assertEquals("en", repo.currentUser.value.idioma)
        assertEquals("en", prefs.getString("last_lang", null))
        assertEquals("en", prefs.getString("lang_uid_uid_lang_test", null))
        assertTrue(repo.chatMessages.value.first().text.contains("Hello", ignoreCase = true))

        repo.setAccountLanguage(com.example.caliform.i18n.AppLanguage.FR)
        assertEquals(com.example.caliform.i18n.AppLanguage.FR, repo.currentLanguage.value)
        assertEquals("fr", repo.currentUser.value.idioma)
        assertTrue(repo.chatMessages.value.first().text.contains("Bonjour", ignoreCase = true))

        repo.setAccountLanguage(com.example.caliform.i18n.AppLanguage.ES)
        assertEquals(com.example.caliform.i18n.AppLanguage.ES, repo.currentLanguage.value)
        assertEquals("es", repo.currentUser.value.idioma)
        assertTrue(repo.chatMessages.value.first().text.contains("Hola", ignoreCase = true))

        // Idiomas restantes entre os 6 nativos offline: Ucraniano e Russo
        repo.setAccountLanguage(com.example.caliform.i18n.AppLanguage.UK)
        assertEquals("uk", repo.currentLanguage.value.code)
        assertEquals("uk", repo.currentUser.value.idioma)
        assertEquals("uk", prefs.getString("last_lang", null))
        assertEquals("uk", prefs.getString("lang_uid_uid_lang_test", null))
        assertEquals(7, repo.currentStrings.value.weekDays.size)

        repo.setAccountLanguage(com.example.caliform.i18n.AppLanguage.RU)
        assertEquals("ru", repo.currentLanguage.value.code)
        assertEquals("ru", repo.currentUser.value.idioma)
        assertEquals("ru", prefs.getString("last_lang", null))
        assertEquals("ru", prefs.getString("lang_uid_uid_lang_test", null))
        assertEquals(7, repo.currentStrings.value.weekDays.size)

        // Novo repositório lê a preferência persistida
        val restoredRepo = CaliformRepository(context, useCloudSync = false)
        assertEquals("ru", restoredRepo.currentLanguage.value.code)
        assertEquals("ru", restoredRepo.currentStrings.value.language.code)
    }

    @Test
    fun `leaderboard masks other athletes with rankingAnonimo true while keeping own name visible`() {
        val currentUser = com.example.caliform.model.UserProfile(
            id = "uid_me",
            name = "Carlos Silva",
            email = "",
            studentLevel = "Nível 1 • Iniciante",
            avatarInitial = "C",
            targetGoal = "Consistência",
            weeklyPoints = 150,
            rankingAnonimo = true
        )
        val hiddenPeer = com.example.caliform.model.UserProfile(
            id = "uid_peer",
            name = "Mariana Tavares",
            email = "",
            studentLevel = "Nível 2 • Intermédio",
            avatarInitial = "M",
            targetGoal = "Handstand",
            weeklyPoints = 300,
            rankingAnonimo = true
        )

        val board = CaliformRepository.buildLeaderboard(
            users = listOf(currentUser, hiddenPeer),
            currentUid = "uid_me",
            anonymousAthleteLabel = "Atleta Anónimo"
        )

        assertEquals(2, board.size)
        assertEquals("Atleta Anónimo", board[0].name)
        assertEquals("A", board[0].avatarInitial)
        assertEquals(false, board[0].isCurrentUser)

        assertEquals("Carlos Silva", board[1].name)
        assertEquals("C", board[1].avatarInitial)
        assertEquals(true, board[1].isCurrentUser)
    }

    @Test
    fun `phase 17 settings setters update currentUser, theme flow, and clear translation cache cleanly`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = CaliformRepository(context, useCloudSync = false)
        repo.setLocalUserForTests(
            com.example.caliform.model.UserProfile(
                id = "uid_settings_test",
                name = "Helena Mota",
                email = "helena@example.com",
                studentLevel = "Nível 1 • Iniciante",
                avatarInitial = "H",
                targetGoal = "Treinar no parque"
            )
        )

        assertEquals(true, repo.isDarkTheme.value)

        repo.setAppTheme("light")
        assertEquals(false, repo.isDarkTheme.value)
        assertEquals("light", repo.currentUser.value.tema)

        repo.setDefaultRestSeconds(90)
        assertEquals(90, repo.currentUser.value.descansoPadraoSegundos)

        repo.setTimerSoundEnabled(false)
        repo.setTimerVibrationEnabled(false)
        repo.setKeepScreenOn(false)
        assertEquals(false, repo.currentUser.value.somCronometro)
        assertEquals(false, repo.currentUser.value.vibracaoCronometro)
        assertEquals(false, repo.currentUser.value.manterEcraLigado)

        repo.setBaseTrainingLevel("Intermédio")
        assertEquals("Intermédio", repo.currentUser.value.nivelBase)

        repo.setPhysicalLimitation("Dor ligeira no pulso direito")
        assertEquals("Dor ligeira no pulso direito", repo.currentUser.value.limitacaoFisica)

        repo.setAnonymousRanking(true)
        assertEquals(true, repo.currentUser.value.rankingAnonimo)

        repo.toggleHabitualEquipment("Barra Baixa (1.75m)")
        assertEquals(false, repo.currentUser.value.aparelhosHabituais.contains("Barra Baixa (1.75m)"))

        var cached = com.example.caliform.data.CaliformPreferences.readSettings(context, "uid_settings_test")
        repeat(40) {
            org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle()
            cached = com.example.caliform.data.CaliformPreferences.readSettings(context, "uid_settings_test")
            if (cached.tema == "light" && cached.descansoPadraoSegundos == 90 && cached.rankingAnonimo) {
                return@repeat
            }
            kotlinx.coroutines.delay(25L)
        }
        assertEquals("light", cached.tema)
        assertEquals(90, cached.descansoPadraoSegundos)
        assertEquals(true, cached.rankingAnonimo)

        repo.setAppTheme("dark")
        assertEquals(true, repo.isDarkTheme.value)
    }

    @Test
    fun `phase 18 recovery workouts, mission streak reset, notifications flags, and social helpers work accurately`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = CaliformRepository(context, useCloudSync = false)
        repo.setLocalUserForTests(
            com.example.caliform.model.UserProfile(
                id = "uid_phase18",
                name = "Nuno Ribeiro",
                email = "nuno@example.com",
                studentLevel = "Nível 1 • Iniciante",
                avatarInitial = "N",
                targetGoal = "Consistência",
                rankingAnonimo = false
            )
        )

        // 1. Submissão de treino de recuperação de nível Avançado com duração 65 min
        val mondayMillis = java.util.Calendar.getInstance(CaliformRepository.LISBON_TIMEZONE).apply {
            set(2026, java.util.Calendar.NOVEMBER, 16, 10, 0, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }.timeInMillis

        repo.submitCompletedWorkout(
            workoutTitle = "Missão Recuperação Ombro",
            fullWorkoutDurationMinutes = 65,
            completedExerciseNames = listOf("Mobilidade Escapular", "Prancha"),
            difficulty = DifficultyLevel.ADVANCED,
            completedStepsCount = 4,
            totalStepsCount = 4,
            timestampMillis = mondayMillis,
            isFromAiCoach = true,
            isRecoveryWorkout = true
        )
        assertEquals(1, repo.currentUser.value.missoesIaConcluidas)
        assertEquals(1, repo.currentUser.value.missoesSeguidasSemRecusar)
        assertEquals(1, repo.currentUser.value.treinosRecuperacaoConcluidos)
        assertEquals(1, repo.currentUser.value.treinosAvancado)
        assertEquals(65, repo.currentUser.value.maiorSessaoMinutos)

        // 2. Recusar missão reinicia missoesSeguidasSemRecusar para 0
        val introId = repo.chatMessages.value.first().id
        repo.rejectMission(introId)
        assertEquals(0, repo.currentUser.value.missoesSeguidasSemRecusar)

        // 3. Toggles de notificações sincronizados
        repo.setNotifMensagens(false)
        repo.setNotifMotivacao(false)
        repo.setNotifAtualizacoes(false)
        assertEquals(false, repo.currentUser.value.notifMensagens)
        assertEquals(false, repo.currentUser.value.notifMotivacao)
        assertEquals(false, repo.currentUser.value.notifAtualizacoes)

        // 4. Utilitários sociais e avatar Base64
        assertEquals(
            CaliformRepository.encodeEmailIndexKey("  NUNO@Example.COM "),
            CaliformRepository.encodeEmailIndexKey("nuno@example.com")
        )
        assertEquals(64, CaliformRepository.encodeEmailIndexKey("nuno@example.com").length)
        assertEquals("uid_a_uid_b", CaliformRepository.buildChatId("uid_b", "uid_a"))

        // Codificação/Descodificação de imagem Base64 480x480
        val sampleBmp = android.graphics.Bitmap.createBitmap(640, 480, android.graphics.Bitmap.Config.ARGB_8888)
        sampleBmp.eraseColor(android.graphics.Color.RED)
        val encoded = com.example.caliform.util.ProfileImageUtils.encodeBitmapToProfileBase64(sampleBmp)
        assertTrue(encoded.isNotBlank())
        assertTrue(encoded.length <= com.example.caliform.util.ProfileImageUtils.MAX_BASE64_LENGTH)
        val decoded = com.example.caliform.util.ProfileImageUtils.decodeBase64ToBitmap(encoded)
        assertNotNull(decoded)
        assertEquals(480, decoded!!.width)
        assertEquals(480, decoded.height)

        // Mascaramento anónimo oculta UID para terceiros mas mantém visível para o próprio
        val hiddenPeer = com.example.caliform.model.UserProfile(
            id = "uid_secret",
            name = "Inês Duarte",
            email = "",
            studentLevel = "Nível 2",
            avatarInitial = "I",
            targetGoal = "Barra",
            fotoBase64 = encoded,
            weeklyPoints = 300,
            rankingAnonimo = true
        )
        val maskedBoard = CaliformRepository.buildLeaderboard(
            users = listOf(hiddenPeer),
            currentUid = "uid_phase18",
            anonymousAthleteLabel = "Atleta Anónimo"
        )
        assertEquals("", maskedBoard[0].uid)
        assertEquals("", maskedBoard[0].fotoBase64)
        assertEquals(true, maskedBoard[0].isAnonymousMasked)
    }

    @Test
    fun `exclusive podium achievements match exact ranks without cascading higher places`() {
        val baseUser = com.example.caliform.model.UserProfile(
            id = "uid_podium",
            name = "Diogo Marques",
            email = "",
            studentLevel = "Nível 3 • Avançado",
            avatarInitial = "D",
            targetGoal = "Pódio",
            rankingPoints = 250,
            weeklyPoints = 250,
            melhorPosicaoRanking = 1,
            posicoesRankingAlcancadas = emptyList()
        )

        val rank1Only = com.example.caliform.model.calcularConquistas(baseUser, posicaoRanking = 1)
        assertEquals(true, rank1Only.first { it.id == "soc_top_1" }.desbloqueada)
        assertEquals(false, rank1Only.first { it.id == "soc_top_2" }.desbloqueada)
        assertEquals(false, rank1Only.first { it.id == "soc_top_3" }.desbloqueada)

        val rank2Only = com.example.caliform.model.calcularConquistas(baseUser.copy(melhorPosicaoRanking = 0), posicaoRanking = 2)
        assertEquals(false, rank2Only.first { it.id == "soc_top_1" }.desbloqueada)
        assertEquals(true, rank2Only.first { it.id == "soc_top_2" }.desbloqueada)
        assertEquals(false, rank2Only.first { it.id == "soc_top_3" }.desbloqueada)

        val rank3Only = com.example.caliform.model.calcularConquistas(baseUser.copy(melhorPosicaoRanking = 0), posicaoRanking = 3)
        assertEquals(false, rank3Only.first { it.id == "soc_top_1" }.desbloqueada)
        assertEquals(false, rank3Only.first { it.id == "soc_top_2" }.desbloqueada)
        assertEquals(true, rank3Only.first { it.id == "soc_top_3" }.desbloqueada)

        val historical1And3 = com.example.caliform.model.calcularConquistas(
            baseUser.copy(melhorPosicaoRanking = 1, posicoesRankingAlcancadas = listOf(1, 3)),
            posicaoRanking = null
        )
        assertEquals(true, historical1And3.first { it.id == "soc_top_1" }.desbloqueada)
        assertEquals(false, historical1And3.first { it.id == "soc_top_2" }.desbloqueada)
        assertEquals(true, historical1And3.first { it.id == "soc_top_3" }.desbloqueada)
    }

    @Test
    fun `direct chat rejects edit after 10m and delete after 24h`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = CaliformRepository(context, useCloudSync = false)
        repo.setLocalUserForTests(
            com.example.caliform.model.UserProfile(
                id = "uid_chat_limits",
                name = "Joana Lima",
                email = "joana@example.com",
                studentLevel = "Nível 1 • Iniciante",
                avatarInitial = "J",
                targetGoal = "Consistência"
            )
        )
        assertTrue(repo.sendFriendRequest("uid_peer_limits", "Bruno Cruz").isSuccess)
        assertTrue(repo.acceptFriendRequest("uid_peer_limits").isSuccess)

        val now = System.currentTimeMillis()
        repo.setActiveChatMessagesForTests(
            listOf(
                com.example.caliform.model.DirectChatMessage(
                    id = "msg_11m",
                    senderUid = "uid_chat_limits",
                    recipientUid = "uid_peer_limits",
                    text = "Mensagem com 11 min",
                    timestampMillis = now - (11L * 60L * 1000L)
                ),
                com.example.caliform.model.DirectChatMessage(
                    id = "msg_25h",
                    senderUid = "uid_chat_limits",
                    recipientUid = "uid_peer_limits",
                    text = "Mensagem com 25 horas",
                    timestampMillis = now - (25L * 60L * 60L * 1000L)
                )
            )
        )

        val editExpired = repo.editDirectChatMessage("uid_peer_limits", "msg_11m", "Editado")
        assertTrue(editExpired.isFailure)
        assertEquals(repo.currentStrings.value.chatEditWindowExpired, editExpired.exceptionOrNull()?.message)

        val deleteExpired = repo.deleteDirectChatMessage("uid_peer_limits", "msg_25h")
        assertTrue(deleteExpired.isFailure)
        assertEquals(repo.currentStrings.value.chatDeleteWindowExpired, deleteExpired.exceptionOrNull()?.message)
    }

    @Test
    fun `direct chat edit and delete mutate activeChatMessages and latest friend preview`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = CaliformRepository(context, useCloudSync = false)
        repo.setLocalUserForTests(
            com.example.caliform.model.UserProfile(
                id = "uid_chat_me",
                name = "Tiago Mendes",
                email = "tiago@example.com",
                studentLevel = "Nível 2 • Intermédio",
                avatarInitial = "T",
                targetGoal = "Muscle-Up"
            )
        )

        assertTrue(repo.sendFriendRequest("uid_chat_peer", "Rita Faria").isSuccess)
        assertTrue(repo.acceptFriendRequest("uid_chat_peer").isSuccess)
        assertTrue(repo.sendDirectChatMessage("uid_chat_peer", "Mensagem inicial").isSuccess)
        assertTrue(repo.sendDirectChatMessage("uid_chat_peer", "Segunda mensagem").isSuccess)

        val secondId = repo.activeChatMessages.value.last().id
        assertTrue(repo.editDirectChatMessage("uid_chat_peer", secondId, "Segunda mensagem editada").isSuccess)
        val editedMsg = repo.activeChatMessages.value.last()
        assertEquals("Segunda mensagem editada", editedMsg.text)
        assertEquals(true, editedMsg.edited)
        assertEquals("Segunda mensagem editada", repo.friends.value.first { it.friendUid == "uid_chat_peer" }.lastMessage)

        assertTrue(repo.deleteDirectChatMessage("uid_chat_peer", secondId).isSuccess)
        assertEquals(1, repo.activeChatMessages.value.size)
        assertEquals("Mensagem inicial", repo.friends.value.first { it.friendUid == "uid_chat_peer" }.lastMessage)
    }

    @Test
    fun `compact achievements prioritize 4 items and AllAchievements filter handles status and category`() {
        val user = com.example.caliform.model.UserProfile(
            id = "uid_ach_filter",
            name = "Sofia Rocha",
            email = "",
            studentLevel = "Nível 1 • Iniciante",
            avatarInitial = "S",
            targetGoal = "Força",
            totalWorkoutsCompleted = 1,
            totalMinutesTrained = 20,
            totalAmigos = 1
        )
        val all = com.example.caliform.model.calcularConquistas(user, posicaoRanking = null)
        val compact = com.example.caliform.ui.components.prioritizeCompactConquistas(all, limit = 4)
        assertEquals(4, compact.size)

        val unlockedOnly = com.example.caliform.ui.screens.filterAchievements(
            conquistas = all,
            statusFilter = com.example.caliform.ui.screens.AchievementStatusFilter.UNLOCKED,
            categoryFilter = com.example.caliform.model.ConquistaCategoria.TODAS
        )
        assertTrue(unlockedOnly.isNotEmpty() && unlockedOnly.all { it.desbloqueada })

        val lockedSocialOnly = com.example.caliform.ui.screens.filterAchievements(
            conquistas = all,
            statusFilter = com.example.caliform.ui.screens.AchievementStatusFilter.LOCKED,
            categoryFilter = com.example.caliform.model.ConquistaCategoria.SOCIAL
        )
        assertTrue(
            lockedSocialOnly.isNotEmpty() &&
                lockedSocialOnly.all { !it.desbloqueada && it.categoria == com.example.caliform.model.ConquistaCategoria.SOCIAL }
        )
    }

    @Test
    fun `repository updates daytime reminder hour and timezone diagnostics cleanly`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = CaliformRepository(context, useCloudSync = false)
        repo.setLocalUserForTests(
            com.example.caliform.model.UserProfile(
                id = "uid_notif_tz",
                name = "Marco Silva",
                email = "marco@example.com",
                studentLevel = "Nível 2 • Intermédio",
                avatarInitial = "M",
                targetGoal = "Consistência"
            )
        )

        // Hora noturna (03:00) deve ser sanitizada para horario diurno >= 08:00
        repo.setNotificationReminderTime(3, 15)
        assertEquals(8, repo.currentUser.value.notifHora)
        assertEquals(15, repo.currentUser.value.notifMinuto)

        // Hora diurna valida (19:00) e mantida
        repo.setNotificationReminderTime(19, 0)
        assertEquals(19, repo.currentUser.value.notifHora)
        assertEquals(0, repo.currentUser.value.notifMinuto)

        val tzResult = repo.syncLocationAndTimezoneNow()
        assertTrue(tzResult.timeZoneId.isNotBlank())
        assertEquals(tzResult.timeZoneId, repo.currentUser.value.zonaHoraria)
        assertEquals(tzResult.timeZoneId, repo.notificationDiagnostics.value.timeZoneId)
        assertEquals(19, repo.notificationDiagnostics.value.reminderHour)

        // Verifica que janela noturna 03:00 bloqueia disparo em handleTrigger sem notificar
        val prefTimeZone = com.example.caliform.data.CaliformPreferences.getEffectiveTimeZoneFast(context)
        val cal3am = java.util.Calendar.getInstance(prefTimeZone).apply {
            set(java.util.Calendar.HOUR_OF_DAY, 3)
            set(java.util.Calendar.MINUTE, 10)
        }
        assertTrue(
            com.example.caliform.notifications.NotificationSchedulePlanner.isInQuietHours(
                cal3am.timeInMillis,
                prefTimeZone
            )
        )
    }
}
