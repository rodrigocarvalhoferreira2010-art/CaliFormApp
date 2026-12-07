package com.example.caliform.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Handyman
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.material3.CircularProgressIndicator
import com.example.caliform.data.CaliformAiBrain
import com.example.caliform.data.CaliformPreferences
import com.example.caliform.data.CaliformRepository
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.caliform.i18n.LocalAppStrings
import com.example.caliform.model.ChatMessage
import com.example.caliform.model.DifficultyLevel
import com.example.caliform.model.Equipment
import com.example.caliform.model.Exercise
import com.example.caliform.model.HistoryRecord
import com.example.caliform.model.MissionStatus
import com.example.caliform.model.UserProfile
import com.example.caliform.model.Workout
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

@Composable
fun AiCoachScreen(
    currentUser: UserProfile,
    historyList: List<HistoryRecord>,
    chatMessages: List<ChatMessage>,
    onSendMessage: (String) -> Unit,
    onAcceptMission: (String) -> Workout?,
    onRejectMission: (String) -> Unit,
    onStartWorkout: (Workout) -> Unit,
    onGenerateCustomWorkout: (DifficultyLevel, Int, List<Equipment>) -> Workout,
    exerciseMap: Map<String, Exercise>,
    isAiTyping: Boolean = false,
    onResetAiChat: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0: Chat Inteligente, 1: Gerador por Equipamentos
    var inputText by remember { mutableStateOf("") }
    val strings = LocalAppStrings.current

    // Gerador de equipamentos inicializado e sincronizado com o Perfil de Parque do utilizador
    var genLevel by remember(currentUser.id, currentUser.nivelBase) {
        mutableStateOf(CaliformAiBrain.inferDifficultyFromProfile(currentUser.nivelBase))
    }
    var genDuration by remember { mutableIntStateOf(15) }
    val genEquipments = remember(currentUser.id) {
        mutableStateListOf<Equipment>().apply {
            val mapped = currentUser.aparelhosHabituais
                .mapNotNull { CaliformPreferences.labelToEquipment(it) }
                .ifEmpty { Equipment.values().toList() }
            addAll(mapped)
        }
    }

    LaunchedEffect(currentUser.aparelhosHabituais) {
        val mapped = currentUser.aparelhosHabituais
            .mapNotNull { CaliformPreferences.labelToEquipment(it) }
        if (mapped.isNotEmpty()) {
            genEquipments.clear()
            genEquipments.addAll(mapped)
        }
    }

    val listState = rememberLazyListState()

    // Rola para a última mensagem ou para o indicador de escrita automaticamente (inclui streaming em tempo real)
    LaunchedEffect(chatMessages.size, chatMessages.lastOrNull()?.text?.length, isAiTyping) {
        val totalItems = chatMessages.size + if (isAiTyping) 1 else 0
        if (totalItems > 0) {
            listState.animateScrollToItem(totalItems - 1)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CaliSurfaceDark)
            .testTag("ai_coach_screen")
    ) {
        // ================= CABEÇALHO DO IA COACH =================
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(CaliSurfaceCard)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(CaliSurfaceElevated)
                                .border(1.5.dp, CaliNeonLime, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Psychology,
                                contentDescription = "Coach CaliForm",
                                tint = CaliThemeOrange,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(CaliThemeOrange)
                                .border(1.5.dp, CaliSurfaceCard, CircleShape)
                                .align(Alignment.BottomEnd)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = strings.coachTitle,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            color = CaliTextPrimary
                        )
                        Text(
                            text = strings.coachOnline,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = CaliThemeOrange
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Botao Reiniciar Sessao da IA Coach
                    IconButton(
                        onClick = onResetAiChat,
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(CaliSurfaceElevated)
                            .border(1.dp, CaliBorder, RoundedCornerShape(10.dp))
                            .testTag("ai_coach_reset_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = strings.coachResetAiDesc,
                            tint = CaliThemeOrange,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    // Badge de treinos registados
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(CaliSurfaceElevated)
                            .border(1.dp, CaliBorder, RoundedCornerShape(10.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = strings.formatStudentWorkoutsCount(historyList.size),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = CaliTextPrimary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Seletor de Abas: Conversa vs Gerador
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(CaliSurfaceDark)
                    .padding(3.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(42.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (selectedTab == 0) CaliNeonLime else Color.Transparent)
                        .clickable { selectedTab = 0 },
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Chat,
                            contentDescription = null,
                            tint = if (selectedTab == 0) Color.White else CaliTextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = strings.coachTabChat,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (selectedTab == 0) Color.White else CaliTextSecondary
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(42.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (selectedTab == 1) CaliNeonLime else Color.Transparent)
                        .clickable { selectedTab = 1 },
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Handyman,
                            contentDescription = null,
                            tint = if (selectedTab == 1) Color.White else CaliTextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = strings.coachTabEquipment,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (selectedTab == 1) Color.White else CaliTextSecondary
                        )
                    }
                }
            }
        }

        // ================= CONTEÚDO =================
        if (selectedTab == 0) {
            // ================= ABA 0: IA CHAT =================
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                LazyColumn(
                    state = listState,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    items(chatMessages, key = { it.id }) { message ->
                        ChatBubble(
                            message = message,
                            currentUser = currentUser,
                            exerciseMap = exerciseMap,
                            onAccept = {
                                val workout = onAcceptMission(message.id)
                                if (workout != null) {
                                    onStartWorkout(workout)
                                }
                            },
                            onReject = { onRejectMission(message.id) }
                        )
                    }

                    if (isAiTyping) {
                        item(key = "ai_typing_indicator") {
                            AiTypingIndicatorBubble()
                        }
                    }
                }

                // Sugestões Rápidas de Pergunta
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    strings.coachQuickPrompts.forEach { preset ->
                        QuickPromptChip(preset.chipLabel) {
                            inputText = preset.promptText
                        }
                    }
                }

                // Barra de Envio de Mensagem
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CaliSurfaceCard)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        placeholder = {
                            Text(
                                text = strings.coachInputPlaceholder,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = CaliTextMuted
                            )
                        },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CaliNeonLime,
                            unfocusedBorderColor = CaliBorder,
                            focusedTextColor = CaliTextPrimary,
                            unfocusedTextColor = CaliTextPrimary,
                            focusedContainerColor = CaliSurfaceDark,
                            unfocusedContainerColor = CaliSurfaceDark
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("ai_chat_input")
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    IconButton(
                        onClick = {
                            if (inputText.isNotBlank()) {
                                onSendMessage(inputText)
                                inputText = ""
                            }
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(CaliNeonLime)
                            .testTag("ai_chat_send_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Send,
                            contentDescription = strings.coachSendDesc,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        } else {
            // ================= ABA 1: GERADOR POR EQUIPAMENTOS DO PARQUE =================
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CaliSurfaceCard),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, CaliBorder, RoundedCornerShape(16.dp))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Handyman,
                                contentDescription = null,
                                tint = CaliNeonLime,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = strings.coachParkEquipmentTitle,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = CaliTextPrimary
                            )
                        }

                        Text(
                            text = strings.coachChooseEquipment,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = CaliTextSecondary,
                            modifier = Modifier.padding(top = 2.dp, bottom = 10.dp)
                        )

                        // 5 Equipamentos específicos do parque
                        val parkEquipmentList = listOf(
                            Equipment.BARRA_175,
                            Equipment.BARRA_225,
                            Equipment.PARALELAS_1M,
                            Equipment.BANCO_ABDOMINAIS,
                            Equipment.SOLO
                        )

                        parkEquipmentList.forEach { equip ->
                            val isChecked = genEquipments.contains(equip)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 48.dp)
                                    .padding(vertical = 3.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isChecked) CaliSurfaceElevated else CaliSurfaceDark)
                                    .border(
                                        1.dp,
                                        if (isChecked) CaliNeonLime.copy(alpha = 0.5f) else CaliBorder,
                                        RoundedCornerShape(8.dp)
                                    )
                                    .clickable {
                                        if (isChecked) {
                                            if (genEquipments.size > 1) genEquipments.remove(equip)
                                        } else {
                                            genEquipments.add(equip)
                                        }
                                    }
                                    .padding(horizontal = 10.dp, vertical = 8.dp)
                            ) {
                                Checkbox(
                                    checked = isChecked,
                                    onCheckedChange = { check ->
                                        if (check) genEquipments.add(equip) else {
                                            if (genEquipments.size > 1) genEquipments.remove(equip)
                                        }
                                    },
                                    colors = CheckboxDefaults.colors(
                                        checkedColor = CaliNeonLime,
                                        checkmarkColor = Color.White,
                                        uncheckedColor = CaliTextMuted
                                    ),
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = strings.equipmentDisplayLabel(equip),
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isChecked) CaliTextPrimary else CaliTextSecondary
                                    )
                                    Text(
                                        text = strings.equipmentDescription(equip),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = CaliTextSecondary,
                                        lineHeight = 16.sp
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Nível do Aluno
                        Text(
                            text = strings.coachLevelHeader,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            color = CaliTextSecondary,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            DifficultyLevel.values().forEach { level ->
                                val isSel = genLevel == level
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSel) Color(level.colorHex) else CaliSurfaceDark)
                                        .border(
                                            1.dp,
                                            if (isSel) Color(level.colorHex) else CaliBorder,
                                            RoundedCornerShape(8.dp)
                                        )
                                        .clickable { genLevel = level },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = strings.difficultyLabel(level),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSel) Color.White else CaliTextPrimary
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Duração pretendida com Slider
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = strings.coachDurationHeader,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black,
                                color = CaliTextSecondary,
                                letterSpacing = 1.sp
                            )
                            val durationFormatted = when {
                                genDuration == 120 -> "120 min (2h)"
                                genDuration >= 60 -> {
                                    val hours = genDuration / 60
                                    val mins = genDuration % 60
                                    if (mins == 0) "${genDuration} min (${hours}h)" else "${genDuration} min (${hours}h ${mins}m)"
                                }
                                else -> "${genDuration} min"
                            }
                            Text(
                                text = durationFormatted,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black,
                                color = CaliThemeOrange
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = strings.coachSliderHint,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = CaliTextSecondary
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        // Bolinha interativa na barra (Slider)
                        Slider(
                            value = genDuration.toFloat(),
                            onValueChange = { newValue ->
                                val stepValue = ((newValue / 5f).toInt() * 5).coerceIn(5, 120)
                                genDuration = stepValue
                            },
                            valueRange = 5f..120f,
                            steps = 22,
                            colors = SliderDefaults.colors(
                                thumbColor = CaliNeonLime,
                                activeTrackColor = CaliNeonLime,
                                inactiveTrackColor = CaliSurfaceDark,
                                activeTickColor = Color.Transparent,
                                inactiveTickColor = Color.Transparent
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp)
                                .testTag("workout_duration_slider")
                        )

                        // Chips rápidos com opções comuns (5m, 15m, 30m, 1h, 90m, 100m, 2h)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            val presetDurations = listOf(
                                5 to "5m",
                                15 to "15m",
                                30 to "30m",
                                60 to "1h",
                                90 to "90m",
                                100 to "100m",
                                120 to "2h"
                            )
                            presetDurations.forEach { (dur, label) ->
                                val isSel = genDuration == dur
                                Box(
                                    modifier = Modifier
                                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSel) CaliNeonLime else CaliSurfaceDark)
                                        .border(
                                            1.dp,
                                            if (isSel) CaliNeonLime else CaliBorder,
                                            RoundedCornerShape(8.dp)
                                        )
                                        .clickable { genDuration = dur }
                                        .padding(horizontal = 12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSel) Color.White else CaliTextPrimary
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        Button(
                            onClick = {
                                val generated = onGenerateCustomWorkout(genLevel, genDuration, genEquipments.toList())
                                onStartWorkout(generated)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CaliThemeRed),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("generate_and_start_ai_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = strings.coachStartGeneratedWorkout,
                                color = Color.White,
                                fontWeight = FontWeight.Black,
                                fontSize = 15.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatBubble(
    message: ChatMessage,
    currentUser: UserProfile,
    exerciseMap: Map<String, Exercise>,
    onAccept: () -> Unit,
    onReject: () -> Unit
) {
    val strings = LocalAppStrings.current
    if (message.isFromAi) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Start
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(CaliSurfaceCard)
                    .border(1.dp, CaliNeonLime, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Chat,
                    contentDescription = "Coach",
                    tint = CaliNeonLime,
                    modifier = Modifier.size(16.dp)
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column(modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 16.dp, bottomEnd = 16.dp, bottomStart = 16.dp))
                        .background(CaliSurfaceCard)
                        .border(1.dp, CaliBorder, RoundedCornerShape(topStart = 4.dp, topEnd = 16.dp, bottomEnd = 16.dp, bottomStart = 16.dp))
                        .padding(14.dp)
                ) {
                    Column {
                        Text(
                            text = message.text,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = CaliTextPrimary,
                            lineHeight = 20.sp
                        )

                        // Cartão de Treino Sugerido pelo Coach
                        if (message.recommendedWorkout != null) {
                            val workout = message.recommendedWorkout
                            Spacer(modifier = Modifier.height(12.dp))

                            Card(
                                colors = CardDefaults.cardColors(containerColor = CaliSurfaceDark),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, CaliNeonLime.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                         Text(
                                            text = strings.coachSuggestedWorkout,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = CaliThemeOrange
                                        )
                                        val missionPoints = CaliformRepository.calculateMissionPoints(workout.durationMinutes, workout.difficulty)
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(CaliSurfaceElevated)
                                                .border(1.dp, CaliThemeOrange.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                                                .padding(horizontal = 7.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = "+$missionPoints pts",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Black,
                                                color = CaliThemeOrange
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(4.dp))

                                    Text(
                                        text = workout.title,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = CaliTextPrimary
                                    )

                                    Text(
                                        text = workout.subtitle,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = CaliTextSecondary,
                                        lineHeight = 17.sp
                                    )

                                    Spacer(modifier = Modifier.height(8.dp))

                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Default.Schedule,
                                                contentDescription = null,
                                                tint = CaliTextSecondary,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = "${workout.durationMinutes} min",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = CaliTextSecondary
                                            )
                                        }

                                        Text(text = "•", color = CaliTextMuted, fontSize = 12.sp, fontWeight = FontWeight.Bold)

                                        Text(
                                            text = strings.difficultyLabel(workout.difficulty),
                                            fontSize = 12.sp,
                                            color = CaliThemeOrange,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    // Botões Interativos: Aceitar (Vermelho) e Recusar
                                    when (message.missionStatus) {
                                        MissionStatus.PENDING -> {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                // Botão Aceitar (Vermelho do tema)
                                                Button(
                                                    onClick = onAccept,
                                                    colors = ButtonDefaults.buttonColors(containerColor = CaliThemeRed),
                                                    shape = RoundedCornerShape(8.dp),
                                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .height(48.dp)
                                                        .testTag("accept_mission_button")
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Check,
                                                        contentDescription = null,
                                                        tint = Color.White,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text(
                                                        text = strings.coachAcceptMission,
                                                        fontSize = 13.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color.White
                                                    )
                                                }

                                                // Botão Recusar
                                                Button(
                                                    onClick = onReject,
                                                    colors = ButtonDefaults.buttonColors(containerColor = CaliSurfaceElevated),
                                                    shape = RoundedCornerShape(8.dp),
                                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .height(48.dp)
                                                        .border(1.dp, CaliBorder, RoundedCornerShape(8.dp))
                                                        .testTag("reject_mission_button")
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Close,
                                                        contentDescription = null,
                                                        tint = CaliTextPrimary,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text(
                                                        text = strings.coachRejectMission,
                                                        fontSize = 13.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = CaliTextPrimary
                                                    )
                                                }
                                            }
                                        }
                                        MissionStatus.ACCEPTED -> {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(CaliNeonLime.copy(alpha = 0.2f))
                                                    .border(1.dp, CaliNeonLime, RoundedCornerShape(8.dp))
                                                    .padding(vertical = 8.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = strings.coachMissionAccepted,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = CaliTextPrimary
                                                )
                                            }
                                        }
                                        MissionStatus.REJECTED -> {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(CaliSurfaceCard)
                                                    .border(1.dp, CaliBorder, RoundedCornerShape(8.dp))
                                                    .padding(vertical = 8.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = strings.coachMissionRejected,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = CaliTextSecondary
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${strings.coachTitle} • ${message.timestamp}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = CaliTextMuted,
                    modifier = Modifier.padding(start = 4.dp)
                )
            }
        }
    } else {
        // Mensagem enviada pelo Aluno
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            Column(horizontalAlignment = Alignment.End) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 4.dp, bottomEnd = 16.dp, bottomStart = 16.dp))
                        .background(CaliNeonLime)
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = message.text,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${currentUser.name} • ${message.timestamp}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = CaliTextMuted,
                    modifier = Modifier.padding(end = 4.dp)
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(CaliSurfaceCard)
                    .border(1.dp, CaliBorder, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = currentUser.avatarInitial,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Black,
                    color = CaliNeonLime
                )
            }
        }
    }
}

@Composable
private fun QuickPromptChip(text: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(CaliSurfaceElevated)
            .border(1.dp, CaliBorder, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Text(
            text = text,
            fontSize = 12.sp,
            color = CaliTextPrimary,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun AiTypingIndicatorBubble() {
    val strings = LocalAppStrings.current
    val infiniteTransition = rememberInfiniteTransition(label = "typing_dots")
    val dotAlpha1 by infiniteTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 500),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dot1"
    )
    val dotAlpha2 by infiniteTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 500, delayMillis = 180),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dot2"
    )
    val dotAlpha3 by infiniteTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 500, delayMillis = 360),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dot3"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ai_typing_indicator"),
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(CaliSurfaceCard)
                .border(1.dp, CaliNeonLime, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Chat,
                contentDescription = "Coach",
                tint = CaliNeonLime,
                modifier = Modifier.size(16.dp)
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 16.dp, bottomEnd = 16.dp, bottomStart = 16.dp))
                .background(CaliSurfaceCard)
                .border(1.dp, CaliBorder, RoundedCornerShape(topStart = 4.dp, topEnd = 16.dp, bottomEnd = 16.dp, bottomStart = 16.dp))
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(
                    modifier = Modifier.size(14.dp),
                    color = CaliNeonLime,
                    strokeWidth = 2.dp
                )

                Spacer(modifier = Modifier.width(10.dp))

                Text(
                    text = strings.coachPreparingText,
                    fontSize = 13.sp,
                    color = CaliTextPrimary,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.width(6.dp))

                // Três círculos pulsantes (...)
                Row(horizontalArrangement = Arrangement.spacedBy(3.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .clip(CircleShape)
                            .background(CaliNeonLime.copy(alpha = dotAlpha1))
                    )
                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .clip(CircleShape)
                            .background(CaliNeonLime.copy(alpha = dotAlpha2))
                    )
                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .clip(CircleShape)
                            .background(CaliNeonLime.copy(alpha = dotAlpha3))
                    )
                }
            }
        }
    }
}
