package com.example.caliform.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Handyman
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.caliform.i18n.LocalAppStrings
import com.example.caliform.model.Exercise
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
import com.example.ui.theme.CaliThemeRed
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExerciseDetailScreen(
    exercise: Exercise,
    isMastered: Boolean,
    onToggleMastery: (String) -> Unit,
    onBack: () -> Unit,
    onNavigateToExercise: (String) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0: Passos, 1: Pistas & Erros, 2: Prática
    val scrollState = rememberScrollState()
    val strings = LocalAppStrings.current

    var timerRunning by remember { mutableStateOf(false) }
    var secondsRemaining by remember { mutableIntStateOf(45) }
    var practiceTargetSec by remember { mutableIntStateOf(45) }

    LaunchedEffect(timerRunning) {
        if (timerRunning) {
            while (timerRunning && secondsRemaining > 0) {
                delay(1000)
                secondsRemaining--
            }
            if (secondsRemaining <= 0) {
                timerRunning = false
            }
        }
    }

    Scaffold(
        containerColor = CaliSurfaceDark,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = CaliSurfaceDark,
                    titleContentColor = CaliTextPrimary
                ),
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("exercise_detail_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = strings.backDesc,
                            tint = CaliTextPrimary
                        )
                    }
                },
                title = {
                    Text(
                        text = exercise.title,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                },
                actions = {
                    Row(
                        modifier = Modifier
                            .height(34.dp)
                            .clip(RoundedCornerShape(17.dp))
                            .background(if (isMastered) CaliNeonLime.copy(alpha = 0.2f) else CaliSurfaceCard)
                            .border(
                                1.dp,
                                if (isMastered) CaliNeonLime else CaliBorder,
                                RoundedCornerShape(17.dp)
                            )
                            .clickable { onToggleMastery(exercise.id) }
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isMastered) Icons.Default.CheckCircle else Icons.Default.Check,
                            contentDescription = strings.masteryDesc,
                            tint = if (isMastered) CaliNeonLime else CaliTextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isMastered) strings.masteredLabel else strings.masterLabel,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isMastered) CaliNeonLime else CaliTextSecondary
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            // Visualizador Interativo 3D da Mecânica
            Exercise3DViewer(
                exerciseId = exercise.id,
                visualType = exercise.visualType,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(290.dp)
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Linha com Nível e Equipamento
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(exercise.difficulty.colorHex).copy(alpha = 0.2f))
                        .border(1.dp, Color(exercise.difficulty.colorHex), RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = strings.difficultyLabel(exercise.difficulty).uppercase(),
                        color = Color(exercise.difficulty.colorHex),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black
                    )
                }

                Text(
                    text = exercise.targetRepsOrHold,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = CaliThemeOrange
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = exercise.title,
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                color = CaliTextPrimary
            )

            Text(
                text = exercise.subtitle,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = CaliTextSecondary
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Equipamento Necessário
            Card(
                colors = CardDefaults.cardColors(containerColor = CaliSurfaceCard),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, CaliBorder, RoundedCornerShape(12.dp))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Handyman,
                        contentDescription = null,
                        tint = CaliElectricCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = strings.equipmentSectionLabel,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            color = CaliThemeOrange,
                            letterSpacing = 0.6.sp
                        )
                        Text(
                            text = exercise.equipmentNeeded.joinToString(" + ") { strings.equipmentDisplayLabel(it) },
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = CaliTextPrimary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Anatomia Trabalhada
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(CaliSurfaceCard)
                    .border(1.dp, CaliBorder, RoundedCornerShape(12.dp))
                    .padding(12.dp)
            ) {
                Text(
                    text = strings.musclesHeader,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black,
                    color = CaliTextMuted,
                    letterSpacing = 0.8.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row {
                    Text(
                        text = strings.primaryMusclesLabel,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = CaliThemeOrange
                    )
                    Text(
                        text = exercise.primaryMuscles.joinToString(", "),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = CaliTextPrimary
                    )
                }
                Spacer(modifier = Modifier.height(3.dp))
                Row {
                    Text(
                        text = strings.secondaryMusclesLabel,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = CaliTextSecondary
                    )
                    Text(
                        text = exercise.secondaryMuscles.joinToString(", "),
                        fontSize = 12.sp,
                        color = CaliTextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Abas de Detalhe
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = CaliSurfaceDark,
                contentColor = CaliTextPrimary,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                        color = CaliThemeRed
                    )
                }
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    selectedContentColor = CaliTextPrimary,
                    unselectedContentColor = CaliTextMuted,
                    text = {
                        Text(
                            text = strings.tabTechnique,
                            fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.SemiBold,
                            fontSize = 13.sp
                        )
                    }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    selectedContentColor = CaliTextPrimary,
                    unselectedContentColor = CaliTextMuted,
                    text = {
                        Text(
                            text = strings.tabCuesMistakes,
                            fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.SemiBold,
                            fontSize = 13.sp
                        )
                    }
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    selectedContentColor = CaliTextPrimary,
                    unselectedContentColor = CaliTextMuted,
                    text = {
                        Text(
                            text = strings.tabTimer,
                            fontWeight = if (selectedTab == 2) FontWeight.Bold else FontWeight.SemiBold,
                            fontSize = 13.sp
                        )
                    }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            when (selectedTab) {
                0 -> {
                    InstructionSectionPt(
                        badgeTitle = strings.phaseSetupHeader,
                        items = exercise.setupSteps,
                        accentColor = CaliElectricCyan
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    InstructionSectionPt(
                        badgeTitle = strings.phaseExecutionHeader,
                        items = exercise.executionSteps,
                        accentColor = CaliNeonLime
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Card(
                        colors = CardDefaults.cardColors(containerColor = CaliSurfaceCard),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, CaliBorder, RoundedCornerShape(12.dp))
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = strings.breathingHeader,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black,
                                color = CaliElectricCyan
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = exercise.breathingTip,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = CaliTextPrimary
                            )
                        }
                    }
                }

                1 -> {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CaliSurfaceCard),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, CaliNeonLime.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = null,
                                    tint = CaliThemeOrange,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = strings.coachCuesHeader,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Black,
                                    color = CaliThemeOrange
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            exercise.formCues.forEach { cue ->
                                Row(
                                    modifier = Modifier.padding(vertical = 3.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Text(
                                        text = "• ",
                                        color = CaliThemeOrange,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        text = cue,
                                        color = CaliTextPrimary,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Card(
                        colors = CardDefaults.cardColors(containerColor = CaliSurfaceCard),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Color(0xFFFF5252).copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = null,
                                    tint = Color(0xFFFF5252),
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = strings.mistakesHeader,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color(0xFFFF5252)
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            exercise.commonMistakes.forEach { mistake ->
                                Row(
                                    modifier = Modifier.padding(vertical = 3.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Text(
                                        text = "- ",
                                        color = Color(0xFFFF5252),
                                        fontWeight = FontWeight.Black,
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        text = mistake,
                                        color = CaliTextPrimary,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }

                2 -> {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CaliSurfaceCard),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, CaliBorder, RoundedCornerShape(16.dp))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = strings.setTimerHeader,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black,
                                color = CaliElectricCyan,
                                letterSpacing = 0.8.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = strings.setTimerSubtitle,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = CaliTextSecondary
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            Box(
                                modifier = Modifier
                                    .size(124.dp)
                                    .clip(CircleShape)
                                    .background(CaliSurfaceElevated)
                                    .border(
                                        width = 3.dp,
                                        color = if (timerRunning) CaliNeonLime else CaliBorder,
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    val m = secondsRemaining / 60
                                    val s = secondsRemaining % 60
                                    Text(
                                        text = String.format("%02d:%02d", m, s),
                                        fontSize = 26.sp,
                                        fontWeight = FontWeight.Black,
                                        color = if (timerRunning) CaliNeonLime else CaliTextPrimary
                                    )
                                    Text(
                                        text = if (timerRunning) strings.timerActive else strings.timerReady,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Black,
                                        color = if (timerRunning) CaliNeonLime else CaliTextSecondary
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(30, 45, 60, 90).forEach { sec ->
                                    val isSel = practiceTargetSec == sec
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(if (isSel) CaliNeonLime else CaliSurfaceElevated)
                                            .border(
                                                1.dp,
                                                if (isSel) CaliNeonLime else CaliBorder,
                                                RoundedCornerShape(8.dp)
                                            )
                                            .clickable {
                                                practiceTargetSec = sec
                                                secondsRemaining = sec
                                                timerRunning = false
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "${sec}s",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Black,
                                            color = if (isSel) Color.White else CaliTextPrimary
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Button(
                                    onClick = { timerRunning = !timerRunning },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (timerRunning) Color(0xFFEF4444) else CaliNeonLime
                                    ),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("practice_timer_start_button")
                                ) {
                                    Icon(
                                        imageVector = if (timerRunning) Icons.Default.Stop else Icons.Default.PlayArrow,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (timerRunning) strings.timerPause else strings.timerStart,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 13.sp,
                                        color = Color.White
                                    )
                                }

                                IconButton(
                                    onClick = {
                                        timerRunning = false
                                        secondsRemaining = practiceTargetSec
                                    },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(CaliSurfaceElevated)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Refresh,
                                        contentDescription = strings.timerResetDesc,
                                        tint = CaliTextPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Árvore de Progressão
            Card(
                colors = CardDefaults.cardColors(containerColor = CaliSurfaceCard),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, CaliBorder, RoundedCornerShape(14.dp))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = strings.progressionHeader,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        color = CaliNeonLime,
                        letterSpacing = 0.8.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = exercise.progressionStep,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = CaliTextPrimary
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        if (exercise.previousProgression != null) {
                            Box(
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(CaliSurfaceElevated)
                                    .border(1.dp, CaliBorder, RoundedCornerShape(8.dp))
                                    .clickable { onNavigateToExercise(exercise.previousProgression) }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = strings.easierPrev,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CaliTextPrimary
                                )
                            }
                        } else {
                            Text(text = strings.baseLevel, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = CaliTextMuted)
                        }

                        if (exercise.nextProgression != null) {
                            Box(
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(CaliSurfaceElevated)
                                    .border(1.dp, CaliThemeOrange.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                                    .clickable { onNavigateToExercise(exercise.nextProgression) }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = strings.harderNext,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CaliThemeOrange
                                )
                            }
                        } else {
                            Text(text = strings.maxLevel, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = CaliThemeOrange)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun InstructionSectionPt(
    badgeTitle: String,
    items: List<String>,
    accentColor: Color
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CaliSurfaceCard),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, CaliBorder, RoundedCornerShape(12.dp))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = badgeTitle,
                fontSize = 12.sp,
                fontWeight = FontWeight.Black,
                color = accentColor,
                letterSpacing = 0.8.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            items.forEachIndexed { index, step ->
                Row(
                    modifier = Modifier.padding(vertical = 4.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(accentColor.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${index + 1}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            color = accentColor
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = step,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = CaliTextPrimary
                    )
                }
            }
        }
    }
}
