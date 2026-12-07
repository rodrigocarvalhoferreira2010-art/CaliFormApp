package com.example.caliform.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Weekend
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.WindowManager
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.caliform.data.CaliformRepository
import com.example.caliform.i18n.LocalAppStrings
import com.example.caliform.model.DifficultyLevel
import com.example.caliform.model.Exercise
import com.example.caliform.model.Workout
import com.example.caliform.ui.components.Exercise3DViewer
import com.example.ui.theme.CaliBorder
import com.example.ui.theme.CaliElectricCyan
import com.example.ui.theme.CaliNeonLime
import com.example.ui.theme.CaliSurfaceCard
import com.example.ui.theme.CaliSurfaceDark
import com.example.ui.theme.CaliSurfaceElevated
import com.example.ui.theme.CaliTextMuted
import com.example.ui.theme.CaliTextPrimary
import com.example.ui.theme.CaliTextSecondary
import com.example.ui.theme.CaliThemeOrange
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class SessionPhase {
    WORK, REST, COMPLETED
}

data class SessionExerciseProgress(
    val stepIndex: Int,
    val roundNumber: Int,
    val exerciseIndex: Int,
    val exerciseId: String,
    val exerciseTitle: String,
    val concluido: Boolean = false
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutPlayerScreen(
    workout: Workout,
    exerciseMap: Map<String, Exercise>,
    defaultRestSeconds: Int = 60,
    timerSoundEnabled: Boolean = true,
    timerVibrationEnabled: Boolean = true,
    keepScreenOn: Boolean = true,
    onFinishAndLog: suspend (
        title: String,
        fullDurationMin: Int,
        completedExerciseNames: List<String>,
        diff: DifficultyLevel,
        completedStepsCount: Int,
        totalStepsCount: Int,
        rating: Int,
        notes: String
    ) -> Result<Unit>,
    onClose: () -> Unit
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    val activity = remember(context) { context.findPlayerActivity() }
    val toneGenerator = remember {
        runCatching { ToneGenerator(AudioManager.STREAM_NOTIFICATION, 85) }.getOrNull()
    }
    DisposableEffect(Unit) {
        onDispose {
            runCatching { toneGenerator?.release() }
        }
    }

    fun triggerTimerFeedback(isCompletion: Boolean) {
        if (timerSoundEnabled) {
            runCatching {
                val tone = if (isCompletion) ToneGenerator.TONE_PROP_ACK else ToneGenerator.TONE_PROP_BEEP
                val duration = if (isCompletion) 240 else 110
                toneGenerator?.startTone(tone, duration)
            }
        }
        if (timerVibrationEnabled) {
            runCatching {
                val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                    vm?.defaultVibrator
                } else {
                    @Suppress("DEPRECATION")
                    context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                }
                if (vibrator?.hasVibrator() == true) {
                    val millis = if (isCompletion) 260L else 75L
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        vibrator.vibrate(
                            VibrationEffect.createOneShot(millis, VibrationEffect.DEFAULT_AMPLITUDE)
                        )
                    } else {
                        @Suppress("DEPRECATION")
                        vibrator.vibrate(millis)
                    }
                }
            }
        }
    }
    // 1. Estado individual por exercício da sessão (todos começam com concluido = false)
    val sessionSteps = remember(workout.id) {
        mutableStateListOf<SessionExerciseProgress>().apply {
            var idx = 0
            for (round in 1..workout.rounds) {
                workout.exerciseIds.forEachIndexed { exIndex, exId ->
                    add(
                        SessionExerciseProgress(
                            stepIndex = idx++,
                            roundNumber = round,
                            exerciseIndex = exIndex,
                            exerciseId = exId,
                            exerciseTitle = exerciseMap[exId]?.title ?: "Exercício ${exIndex + 1}",
                            concluido = false
                        )
                    )
                }
            }
        }
    }

    var currentStepIndex by remember(workout.id) { mutableIntStateOf(0) }
    var phase by remember(workout.id) {
        mutableStateOf(if (sessionSteps.isEmpty()) SessionPhase.COMPLETED else SessionPhase.WORK)
    }
    var isPaused by remember(workout.id) { mutableStateOf(false) }

    val activeStep = sessionSteps.getOrNull(currentStepIndex)
    val currentRound = activeStep?.roundNumber ?: 1
    val currentExerciseIndex = activeStep?.exerciseIndex ?: 0
    val currentExercise = activeStep?.let { exerciseMap[it.exerciseId] }

    val workDuration = workout.workSecPerExercise.coerceAtLeast(1)
    val restDuration = defaultRestSeconds.coerceIn(30, 180)

    var secondsLeft by remember(workout.id) { mutableIntStateOf(workDuration) }
    var totalSecondsElapsed by remember(workout.id) { mutableIntStateOf(0) }
    var currentStepManualIntervention by remember(workout.id) { mutableStateOf(false) }

    var starRating by remember(workout.id) { mutableIntStateOf(5) }
    var sessionNotes by remember(workout.id) { mutableStateOf("") }
    var isSubmitting by remember(workout.id) { mutableStateOf(false) }
    var submitError by remember(workout.id) { mutableStateOf<String?>(null) }
    val coroutineScope = rememberCoroutineScope()

    DisposableEffect(activity, keepScreenOn, phase) {
        val window = activity?.window
        val shouldKeepOn = keepScreenOn && phase != SessionPhase.COMPLETED
        if (window != null) {
            if (shouldKeepOn) {
                window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            } else {
                window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            }
        }
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    // 2. Regra de Conclusão Legítima:
    // Só passa a concluido = true quando o temporizador de WORK atinge 0s naturalmente sem intervenção manual.
    LaunchedEffect(isPaused, phase, currentStepIndex) {
        if (isPaused || phase == SessionPhase.COMPLETED || sessionSteps.isEmpty()) return@LaunchedEffect

        while (!isPaused && phase != SessionPhase.COMPLETED) {
            if (secondsLeft > 0) {
                delay(1000L)
                totalSecondsElapsed++
                secondsLeft = (secondsLeft - 1).coerceAtLeast(0)
                if (secondsLeft in 1..3) {
                    triggerTimerFeedback(isCompletion = false)
                }
            }

            if (secondsLeft == 0) {
                triggerTimerFeedback(isCompletion = true)
                if (phase == SessionPhase.WORK) {
                    if (!currentStepManualIntervention && currentStepIndex in sessionSteps.indices) {
                        val step = sessionSteps[currentStepIndex]
                        if (!step.concluido) {
                            sessionSteps[currentStepIndex] = step.copy(concluido = true)
                        }
                    }
                    delay(300L)
                    if (currentStepIndex >= sessionSteps.lastIndex) {
                        phase = SessionPhase.COMPLETED
                    } else {
                        phase = SessionPhase.REST
                        secondsLeft = restDuration
                    }
                } else if (phase == SessionPhase.REST) {
                    delay(200L)
                    if (currentStepIndex < sessionSteps.lastIndex) {
                        currentStepIndex++
                        currentStepManualIntervention = false
                        phase = SessionPhase.WORK
                        secondsLeft = workDuration
                    } else {
                        phase = SessionPhase.COMPLETED
                    }
                }
                break
            }
        }
    }

    val completedStepsCount = sessionSteps.count { it.concluido }
    val totalStepsCount = sessionSteps.size

    Scaffold(
        containerColor = CaliSurfaceDark,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = CaliSurfaceDark,
                    titleContentColor = CaliTextPrimary
                ),
                navigationIcon = {
                    IconButton(
                        onClick = { if (!isSubmitting) onClose() },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("workout_player_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = strings.exitWorkoutDesc,
                            tint = CaliTextPrimary
                        )
                    }
                },
                title = {
                    Column {
                        Text(
                            text = workout.title,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = strings.formatPlayerProgressSubtitle(
                                isCompleted = phase == SessionPhase.COMPLETED,
                                completedSteps = completedStepsCount,
                                totalSteps = totalStepsCount,
                                currentRound = currentRound,
                                totalRounds = workout.rounds
                            ),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = CaliThemeOrange
                        )
                    }
                },
                actions = {
                    if (phase != SessionPhase.COMPLETED) {
                        Box(
                            modifier = Modifier
                                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                .height(48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(CaliSurfaceCard)
                                .border(1.dp, CaliBorder, RoundedCornerShape(10.dp))
                                .clickable {
                                    // 4. Botão "Terminar": interrompe mantendo exercícios incompletos com concluido = false
                                    isPaused = true
                                    phase = SessionPhase.COMPLETED
                                }
                                .padding(horizontal = 12.dp)
                                .testTag("skip_to_finish_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = strings.finishEarlyButton,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = CaliThemeOrange
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                }
            )
        }
    ) { innerPadding ->
        if (phase == SessionPhase.COMPLETED) {
            // 4 & 5. Cálculos exclusivamente sobre exercícios com concluido == true
            val isWeekendRestDay = remember { !CaliformRepository.isScoringDay() }
            val completedSteps = sessionSteps.filter { it.concluido }
            val completedCount = completedSteps.size
            val totalCount = sessionSteps.size
            val proportionalPoints = if (isWeekendRestDay) {
                0
            } else {
                CaliformRepository.calculateProportionalPoints(
                    fullDurationMinutes = workout.durationMinutes,
                    difficulty = workout.difficulty,
                    completedSteps = completedCount,
                    totalSteps = totalCount
                )
            }
            val proportionalMinutes = CaliformRepository.calculateProportionalDuration(
                fullDurationMinutes = workout.durationMinutes,
                completedSteps = completedCount,
                totalSteps = totalCount
            )
            val proportionalCalories = if (totalCount > 0 && completedCount > 0) {
                ((workout.calorieBurnEstimate * completedCount) / totalCount).coerceAtLeast(1)
            } else {
                0
            }
            val completedExerciseNames = completedSteps.map { it.exerciseTitle }.distinct()
            val hasValidExercises = completedCount > 0
            val scrollState = rememberScrollState()

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .navigationBarsPadding()
                    .verticalScroll(scrollState)
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(6.dp))

                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .background(
                            if (hasValidExercises) CaliNeonLime.copy(alpha = 0.2f)
                            else CaliThemeOrange.copy(alpha = 0.18f)
                        )
                        .border(
                            2.dp,
                            if (hasValidExercises) CaliNeonLime else CaliThemeOrange,
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (hasValidExercises) Icons.Default.Check else Icons.Default.Warning,
                        contentDescription = if (hasValidExercises) strings.completedLabel else strings.zeroExercisesTitle,
                        tint = if (hasValidExercises) CaliNeonLime else CaliThemeOrange,
                        modifier = Modifier.size(42.dp)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = if (hasValidExercises) strings.workoutSummaryTitle else strings.zeroExercisesTitle,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Black,
                    color = if (hasValidExercises) CaliNeonLime else CaliThemeOrange,
                    letterSpacing = 0.6.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = strings.formatCompletedOutOfTotal(completedCount, totalCount),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = CaliTextPrimary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.testTag("workout_completed_count_text")
                )

                Spacer(modifier = Modifier.height(16.dp))

                if (isWeekendRestDay) {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = CaliThemeOrange.copy(alpha = 0.14f)
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, CaliThemeOrange, RoundedCornerShape(14.dp))
                            .testTag("workout_weekend_notice")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Weekend,
                                contentDescription = strings.weekendRestNotice,
                                tint = CaliThemeOrange,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = strings.weekendRestNotice,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = CaliTextPrimary,
                                lineHeight = 18.sp
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                }

                // Cartão de Estatísticas Proporcionais
                Card(
                    colors = CardDefaults.cardColors(containerColor = CaliSurfaceCard),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, CaliBorder, RoundedCornerShape(16.dp))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "+$proportionalPoints pts",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Black,
                                color = if (hasValidExercises) CaliNeonLime else CaliTextMuted,
                                modifier = Modifier.testTag("workout_earned_points_text")
                            )
                            Text(
                                text = strings.rankingLabel,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = CaliTextSecondary
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "$completedCount/$totalCount",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Black,
                                color = CaliTextPrimary
                            )
                            Text(
                                text = strings.completedLabel,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = CaliTextSecondary
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${proportionalMinutes}m",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Black,
                                color = CaliThemeOrange
                            )
                            Text(
                                text = "~$proportionalCalories kcal",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = CaliTextSecondary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Detalhe por exercício (concluido: true vs false)
                Card(
                    colors = CardDefaults.cardColors(containerColor = CaliSurfaceCard),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, CaliBorder, RoundedCornerShape(16.dp))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = strings.validationHeader,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            color = CaliElectricCyan
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        sessionSteps.forEach { step ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = if (step.concluido) Icons.Default.Check else Icons.Default.Close,
                                        contentDescription = if (step.concluido) strings.statusValidated else strings.statusSkipped,
                                        tint = if (step.concluido) CaliNeonLime else CaliTextMuted,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "R${step.roundNumber} • ${step.exerciseTitle}",
                                        fontSize = 13.sp,
                                        fontWeight = if (step.concluido) FontWeight.Bold else FontWeight.Medium,
                                        color = if (step.concluido) CaliTextPrimary else CaliTextMuted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = if (step.concluido) strings.statusValidated else strings.statusSkipped,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (step.concluido) CaliNeonLime else CaliThemeOrange
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (!hasValidExercises) {
                    // 5. Aviso quando 0 exercícios foram concluídos (sem envio ao Firestore)
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = CaliThemeOrange.copy(alpha = 0.14f)
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, CaliThemeOrange, RoundedCornerShape(14.dp))
                            .testTag("zero_completed_warning")
                    ) {
                        Text(
                            text = strings.zeroCompletedWarning,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = CaliTextPrimary,
                            modifier = Modifier.padding(16.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Button(
                        onClick = onClose,
                        colors = ButtonDefaults.buttonColors(containerColor = CaliSurfaceElevated),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("zero_completed_close_button")
                    ) {
                        Text(
                            text = strings.exitWithoutSaving,
                            fontWeight = FontWeight.Black,
                            fontSize = 14.sp,
                            color = CaliTextPrimary
                        )
                    }
                } else {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CaliSurfaceCard),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, CaliBorder, RoundedCornerShape(16.dp))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = strings.ratingHeader,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = CaliElectricCyan
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                (1..5).forEach { star ->
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(CircleShape)
                                            .clickable(enabled = !isSubmitting) { starRating = star },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Star,
                                            contentDescription = "${strings.starDescPrefix} $star",
                                            tint = if (star <= starRating) CaliNeonLime else CaliBorder,
                                            modifier = Modifier.size(30.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = strings.notesOptionalHeader,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = CaliTextMuted
                            )
                            Spacer(modifier = Modifier.height(6.dp))

                            OutlinedTextField(
                                value = sessionNotes,
                                onValueChange = { if (!isSubmitting) sessionNotes = it },
                                enabled = !isSubmitting,
                                placeholder = {
                                    Text(
                                        strings.notesPlaceholder,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = CaliTextMuted
                                    )
                                },
                                maxLines = 3,
                                shape = RoundedCornerShape(10.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = CaliSurfaceElevated,
                                    unfocusedContainerColor = CaliSurfaceElevated,
                                    focusedBorderColor = CaliNeonLime,
                                    unfocusedBorderColor = CaliBorder,
                                    focusedTextColor = CaliTextPrimary,
                                    unfocusedTextColor = CaliTextPrimary
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("workout_player_notes_input")
                            )
                        }
                    }

                    if (submitError != null) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = submitError!!,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = CaliNeonLime,
                            textAlign = TextAlign.Center
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // 5. Trava isSubmitting para impedir cliques repetidos na gravação no Firestore
                    Button(
                        onClick = {
                            if (isSubmitting) return@Button
                            isSubmitting = true
                            submitError = null
                            coroutineScope.launch {
                                val result = onFinishAndLog(
                                    workout.title,
                                    workout.durationMinutes,
                                    completedExerciseNames,
                                    workout.difficulty,
                                    completedCount,
                                    totalCount,
                                    starRating,
                                    sessionNotes
                                )
                                result.onFailure { err ->
                                    submitError = err.localizedMessage
                                        ?: strings.saveErrorFallback
                                    isSubmitting = false
                                }
                            }
                        },
                        enabled = !isSubmitting,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CaliNeonLime,
                            disabledContainerColor = CaliSurfaceElevated
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("save_to_history_button")
                    ) {
                        if (isSubmitting) {
                            CircularProgressIndicator(
                                color = CaliTextPrimary,
                                strokeWidth = 2.5.dp,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = strings.savingToCloud,
                                fontWeight = FontWeight.Black,
                                fontSize = 14.sp,
                                color = CaliTextPrimary
                            )
                        } else {
                            Text(
                                text = strings.formatSaveWorkoutButton(proportionalPoints),
                                fontWeight = FontWeight.Black,
                                fontSize = 14.sp,
                                color = Color.White,
                                letterSpacing = 0.5.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        } else {
            val scrollState = rememberScrollState()
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .navigationBarsPadding()
                    .verticalScroll(scrollState)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val safeTotal = totalStepsCount.coerceAtLeast(1)
                LinearProgressIndicator(
                    progress = { (currentStepIndex + 1).toFloat() / safeTotal.toFloat() },
                    color = CaliNeonLime,
                    trackColor = CaliSurfaceElevated,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(
                                if (phase == SessionPhase.WORK) CaliNeonLime.copy(alpha = 0.2f)
                                else CaliElectricCyan.copy(alpha = 0.2f)
                            )
                            .border(
                                1.dp,
                                if (phase == SessionPhase.WORK) CaliNeonLime else CaliElectricCyan,
                                RoundedCornerShape(6.dp)
                            )
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (phase == SessionPhase.WORK) strings.phaseWork else strings.phaseRest,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            color = if (phase == SessionPhase.WORK) CaliNeonLime else CaliElectricCyan
                        )
                    }

                    Text(
                        text = "${currentExerciseIndex + 1}/${workout.exerciseIds.size} • R$currentRound/${workout.rounds}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = CaliTextSecondary
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = currentExercise?.title ?: activeStep?.exerciseTitle ?: workout.title,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    color = CaliTextPrimary,
                    textAlign = TextAlign.Center
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (currentExercise != null) {
                        Text(
                            text = currentExercise.equipmentNeeded.joinToString(", ") { strings.equipmentShortLabel(it) },
                            fontSize = 12.sp,
                            color = CaliElectricCyan,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Text(
                        text = currentExercise?.targetRepsOrHold ?: "",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = CaliThemeOrange
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (currentExercise != null) {
                    Exercise3DViewer(
                        exerciseId = currentExercise.id,
                        visualType = currentExercise.visualType,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(175.dp),
                        isPlayingExternal = !isPaused && phase == SessionPhase.WORK,
                        compactMode = true
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Contador Circular Central
                Box(
                    modifier = Modifier
                        .size(125.dp)
                        .clip(CircleShape)
                        .background(CaliSurfaceCard)
                        .border(
                            width = 4.dp,
                            color = if (phase == SessionPhase.WORK) CaliNeonLime else CaliElectricCyan,
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "$secondsLeft",
                            fontSize = 40.sp,
                            fontWeight = FontWeight.Black,
                            color = if (phase == SessionPhase.WORK) CaliNeonLime else CaliElectricCyan
                        )
                        Text(
                            text = if (isPaused) strings.statusPaused else if (phase == SessionPhase.WORK) strings.unitSec else strings.phaseRest,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            color = CaliTextSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Controlos (anti-batota: -10s desativado durante WORK para impedir acelerar conclusão)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            if (phase == SessionPhase.REST) {
                                secondsLeft = maxOf(1, secondsLeft - 10)
                            }
                        },
                        enabled = phase == SessionPhase.REST,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(CaliSurfaceElevated)
                            .testTag("workout_player_rewind_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Replay10,
                            contentDescription = if (phase == SessionPhase.REST) {
                                "Reduzir descanso em 10 segundos"
                            } else {
                                "Disponível apenas no descanso"
                            },
                            tint = if (phase == SessionPhase.REST) CaliTextPrimary else CaliTextMuted
                        )
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Button(
                        onClick = { isPaused = !isPaused },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isPaused) CaliNeonLime else CaliSurfaceElevated
                        ),
                        shape = CircleShape,
                        modifier = Modifier
                            .size(56.dp)
                            .testTag("workout_player_play_pause_button")
                    ) {
                        Icon(
                            imageVector = if (isPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                            contentDescription = if (isPaused) strings.playDesc else strings.pauseDesc,
                            tint = if (isPaused) Color.White else CaliTextPrimary,
                            modifier = Modifier.size(26.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    IconButton(
                        onClick = { secondsLeft += 10 },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(CaliSurfaceElevated)
                            .testTag("workout_player_forward_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Forward10,
                            contentDescription = "+10 segundos",
                            tint = CaliTextPrimary
                        )
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    // 3. Avançar / Saltar Exercício: se clicado durante WORK antes dos 0s, mantém concluido = false
                    IconButton(
                        onClick = {
                            if (phase == SessionPhase.WORK && currentStepIndex in sessionSteps.indices) {
                                val step = sessionSteps[currentStepIndex]
                                if (step.concluido) {
                                    sessionSteps[currentStepIndex] = step.copy(concluido = false)
                                }
                            }
                            if (currentStepIndex < sessionSteps.lastIndex) {
                                currentStepIndex++
                                currentStepManualIntervention = false
                                phase = SessionPhase.WORK
                                secondsLeft = workDuration
                            } else {
                                isPaused = true
                                phase = SessionPhase.COMPLETED
                            }
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(CaliSurfaceElevated)
                            .testTag("workout_player_skip_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.SkipNext,
                            contentDescription = strings.skipExerciseDesc,
                            tint = CaliTextPrimary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = if (phase == SessionPhase.WORK) {
                        strings.antiCheatWorkTip
                    } else {
                        strings.antiCheatRestTip
                    },
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = CaliTextMuted,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(12.dp))

                if (currentExercise != null) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CaliSurfaceCard),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, CaliBorder, RoundedCornerShape(12.dp))
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = strings.cuesHeader,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black,
                                color = CaliNeonLime
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            currentExercise.formCues.take(2).forEach { cue ->
                                Text(
                                    text = "• $cue",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = CaliTextPrimary,
                                    modifier = Modifier.padding(vertical = 2.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

private tailrec fun Context.findPlayerActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findPlayerActivity()
    else -> null
}
