package com.example.caliform.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Handyman
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Weekend
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.caliform.data.CaliformRepository
import com.example.caliform.i18n.LocalAppStrings
import com.example.caliform.model.DifficultyLevel
import com.example.caliform.model.Equipment
import com.example.caliform.model.Exercise
import com.example.caliform.model.SystemControlState
import com.example.caliform.model.Workout
import com.example.caliform.ui.components.PinnedNoticeCard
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

@Composable
fun WorkoutsScreen(
    workouts: List<Workout>,
    onStartWorkout: (Workout) -> Unit,
    onViewExercise: (String) -> Unit,
    onNavigateToAiCoach: () -> Unit,
    exerciseMap: Map<String, Exercise>,
    isWeekendRestDay: Boolean = !CaliformRepository.isScoringDay(),
    systemControlState: SystemControlState = SystemControlState(),
    modifier: Modifier = Modifier
) {
    var selectedEquipFilter by remember { mutableStateOf<Equipment?>(null) }
    val strings = LocalAppStrings.current

    LazyColumn(
        contentPadding = PaddingValues(bottom = 80.dp),
        modifier = modifier
            .fillMaxSize()
            .background(CaliSurfaceDark)
            .testTag("workouts_screen")
    ) {
        // ================= HEADER DA HUB =================
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.workoutsTitle,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = CaliTextPrimary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = strings.workoutsSubtitle,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = CaliTextSecondary
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    // Botão para consultar o Coach Pessoal
                    Box(
                        modifier = Modifier
                            .height(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(CaliNeonLime.copy(alpha = 0.12f))
                            .border(1.dp, CaliNeonLime.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                            .clickable(onClick = onNavigateToAiCoach)
                            .padding(horizontal = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Chat,
                                contentDescription = null,
                                tint = CaliThemeOrange,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = strings.navCoach,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = CaliThemeOrange
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                if (systemControlState.avisoDestaqueAtivo) {
                    PinnedNoticeCard(systemState = systemControlState)
                    Spacer(modifier = Modifier.height(14.dp))
                }

                if (isWeekendRestDay) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(CaliThemeOrange.copy(alpha = 0.14f))
                            .border(1.dp, CaliThemeOrange, RoundedCornerShape(12.dp))
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                            .testTag("weekend_notice_banner"),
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
                    Spacer(modifier = Modifier.height(14.dp))
                }

                // FILTRO RÁPIDO POR EQUIPAMENTO NO PARQUE
                Text(
                    text = strings.equipmentFilterLabel,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = CaliTextSecondary
                )
                Spacer(modifier = Modifier.height(6.dp))
                val scroll = rememberScrollState()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(scroll),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    EquipmentFilterPill(
                        label = strings.filterAll,
                        isSelected = selectedEquipFilter == null,
                        onClick = { selectedEquipFilter = null }
                    )
                    Equipment.values().forEach { eq ->
                        EquipmentFilterPill(
                            label = strings.equipmentShortLabel(eq),
                            isSelected = selectedEquipFilter == eq,
                            onClick = { selectedEquipFilter = if (selectedEquipFilter == eq) null else eq }
                        )
                    }
                }
            }
        }

        // ================= SEÇÃO 1: INICIANTE (RECOLHIDA POR DEFEITO) =================
        item {
            val beginnerWorkouts = workouts.filter {
                it.difficulty == DifficultyLevel.BEGINNER &&
                    (selectedEquipFilter == null || it.equipmentNeeded.contains(selectedEquipFilter))
            }
            LevelHubSection(
                level = DifficultyLevel.BEGINNER,
                title = strings.levelBeginner,
                subtitle = strings.levelBeginnerSub,
                imageRes = R.drawable.img_beginner_training,
                workouts = beginnerWorkouts,
                exerciseMap = exerciseMap,
                onStartWorkout = onStartWorkout,
                onViewExercise = onViewExercise
            )
        }

        // ================= SEÇÃO 2: INTERMÉDIO (RECOLHIDA POR DEFEITO) =================
        item {
            val intermediateWorkouts = workouts.filter {
                it.difficulty == DifficultyLevel.INTERMEDIATE &&
                    (selectedEquipFilter == null || it.equipmentNeeded.contains(selectedEquipFilter))
            }
            LevelHubSection(
                level = DifficultyLevel.INTERMEDIATE,
                title = strings.levelIntermediate,
                subtitle = strings.levelIntermediateSub,
                imageRes = R.drawable.img_intermediate_training,
                workouts = intermediateWorkouts,
                exerciseMap = exerciseMap,
                onStartWorkout = onStartWorkout,
                onViewExercise = onViewExercise
            )
        }

        // ================= SEÇÃO 3: AVANÇADO (RECOLHIDA POR DEFEITO) =================
        item {
            val advancedWorkouts = workouts.filter {
                it.difficulty == DifficultyLevel.ADVANCED &&
                    (selectedEquipFilter == null || it.equipmentNeeded.contains(selectedEquipFilter))
            }
            LevelHubSection(
                level = DifficultyLevel.ADVANCED,
                title = strings.levelAdvanced,
                subtitle = strings.levelAdvancedSub,
                imageRes = R.drawable.img_advanced_training,
                workouts = advancedWorkouts,
                exerciseMap = exerciseMap,
                onStartWorkout = onStartWorkout,
                onViewExercise = onViewExercise
            )
        }
    }
}

@Composable
fun LevelHubSection(
    level: DifficultyLevel,
    title: String,
    subtitle: String,
    imageRes: Int,
    workouts: List<Workout>,
    exerciseMap: Map<String, Exercise>,
    onStartWorkout: (Workout) -> Unit,
    onViewExercise: (String) -> Unit
) {
    // 1- POR NORMA DIMINUÍDAS (RECOLHIDAS) NO INÍCIO, SÓ ABRE QUANDO CLICAR
    var isExpanded by remember { mutableStateOf(false) }
    val strings = LocalAppStrings.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
    ) {
        // HEADER COM IMAGEM ESCURECIDA DO PRATICANTE
        Card(
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(105.dp)
                .clickable { isExpanded = !isExpanded }
                .border(
                    width = 1.dp,
                    color = if (isExpanded) Color(level.colorHex) else Color(level.colorHex).copy(alpha = 0.5f),
                    shape = RoundedCornerShape(16.dp)
                )
                .testTag("level_header_${level.name}")
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                // Imagem de fundo
                Image(
                    painter = painterResource(id = imageRes),
                    contentDescription = "$title Calistenia",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                // Camada escura com gradiente para contraste e legibilidade
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    Color(0xFF0D0F12).copy(alpha = 0.94f),
                                    Color(0xFF0D0F12).copy(alpha = 0.75f),
                                    Color(0xFF0D0F12).copy(alpha = 0.45f)
                                )
                            )
                        )
                )

                // Conteúdo do cabeçalho
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(Color(level.colorHex))
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = title,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = CaliTextPrimary
                            )
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = subtitle,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = CaliTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (isExpanded) strings.collapseText else "${workouts.size} ${strings.workoutsCountSuffix}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(level.colorHex)
                        )
                    }

                    // Botão Indicador Uniforme de Expansão
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(CaliSurfaceCard.copy(alpha = 0.85f))
                            .border(1.dp, Color(level.colorHex).copy(alpha = 0.5f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = if (isExpanded) strings.collapseText else strings.expandText,
                            tint = Color(level.colorHex),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        }

        // LISTA DE TREINOS DO NÍVEL (Treino 5 min, Treino 15 min, Treino 1h)
        AnimatedVisibility(
            visible = isExpanded,
            enter = expandVertically(tween(250)) + fadeIn(tween(200)),
            exit = shrinkVertically(tween(200)) + fadeOut(tween(150))
        ) {
            Column(
                modifier = Modifier.padding(top = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (workouts.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(CaliSurfaceCard)
                            .padding(12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = strings.noWorkoutsFilterMsg,
                            fontSize = 12.sp,
                            color = CaliTextSecondary
                        )
                    }
                } else {
                    workouts.forEach { workout ->
                        WorkoutHubRowItem(
                            workout = workout,
                            levelColor = Color(level.colorHex),
                            onStart = { onStartWorkout(workout) },
                            onViewExercise = onViewExercise,
                            exerciseMap = exerciseMap
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun WorkoutHubRowItem(
    workout: Workout,
    levelColor: Color,
    onStart: () -> Unit,
    onViewExercise: (String) -> Unit,
    exerciseMap: Map<String, Exercise>
) {
    val strings = LocalAppStrings.current
    Card(
        colors = CardDefaults.cardColors(containerColor = CaliSurfaceCard),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, CaliBorder, RoundedCornerShape(12.dp))
            .testTag("workout_item_${workout.id}")
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            // Linha superior: Duração, Título e Botão Uniforme Iniciar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .height(26.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(CaliNeonLime.copy(alpha = 0.18f))
                            .padding(horizontal = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (workout.durationMinutes <= 15) Icons.Default.ElectricBolt else Icons.Default.Schedule,
                                contentDescription = null,
                                tint = CaliThemeOrange,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${workout.durationMinutes} MIN",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black,
                                color = CaliThemeOrange
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = workout.title,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = CaliTextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Botão "Iniciar" Uniforme e Direito (Material 3 Button)
                Button(
                    onClick = onStart,
                    colors = ButtonDefaults.buttonColors(containerColor = CaliNeonLime),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                    modifier = Modifier
                        .height(36.dp)
                        .testTag("start_workout_${workout.id}")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = strings.startWorkoutDesc,
                            tint = Color.White,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = strings.startButton,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Equipamentos Usados Neste Treino
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Handyman,
                    contentDescription = null,
                    tint = CaliElectricCyan,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = workout.equipmentNeeded.joinToString(", ") { strings.equipmentShortLabel(it) },
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = CaliTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Exercícios Incluídos (Pills Uniformes)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                workout.exerciseIds.take(3).forEach { exId ->
                    val ex = exerciseMap[exId]
                    Box(
                        modifier = Modifier
                            .height(28.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(CaliSurfaceElevated)
                            .border(0.5.dp, CaliBorder, RoundedCornerShape(6.dp))
                            .clickable { onViewExercise(exId) }
                            .padding(horizontal = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = ex?.title ?: exId,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = CaliTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                if (workout.exerciseIds.size > 3) {
                    Box(
                        modifier = Modifier
                            .height(28.dp)
                            .padding(horizontal = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "+${workout.exerciseIds.size - 3}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            color = CaliTextMuted
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EquipmentFilterPill(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .height(36.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(if (isSelected) CaliSurfaceElevated else CaliSurfaceCard)
            .border(
                width = 1.dp,
                color = if (isSelected) CaliNeonLime else CaliBorder,
                shape = RoundedCornerShape(18.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = if (isSelected) CaliNeonLime else CaliTextSecondary
        )
    }
}
