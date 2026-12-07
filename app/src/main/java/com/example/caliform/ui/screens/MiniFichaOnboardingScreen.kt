package com.example.caliform.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.caliform.i18n.LocalAppStrings
import com.example.caliform.model.UserProfile
import com.example.caliform.model.WeeklyPlanOption
import com.example.ui.theme.CaliBorder
import com.example.ui.theme.CaliSurfaceCard
import com.example.ui.theme.CaliSurfaceDark
import com.example.ui.theme.CaliSurfaceElevated
import com.example.ui.theme.CaliTextMuted
import com.example.ui.theme.CaliTextPrimary
import com.example.ui.theme.CaliTextSecondary
import com.example.ui.theme.CaliThemeOrange
import com.example.ui.theme.CaliThemeRed
import java.util.Calendar
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MiniFichaOnboardingScreen(
    currentUser: UserProfile,
    onSubmitMiniFicha: suspend (
        primeiroNome: String,
        ultimoNome: String,
        genero: String,
        dataNascimento: String,
        idade: Int,
        nivelBase: String,
        planoSemanal: String
    ) -> Result<Unit>,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val coroutineScope = rememberCoroutineScope()

    var firstName by remember(currentUser.id) { mutableStateOf(currentUser.primeiroNome) }
    var lastName by remember(currentUser.id) { mutableStateOf(currentUser.ultimoNome) }
    var selectedGender by remember(currentUser.id) {
        mutableStateOf(
            currentUser.genero.takeIf { it in listOf("Masculino", "Feminino", "Outro") } ?: "Masculino"
        )
    }
    var dobInput by remember(currentUser.id) { mutableStateOf(currentUser.dataNascimento) }
    var selectedLevel by remember(currentUser.id) {
        mutableStateOf(
            currentUser.nivelBase.takeIf { it in listOf("Iniciante", "Intermédio", "Avançado") } ?: "Iniciante"
        )
    }
    var selectedPlan by remember(currentUser.id) {
        mutableStateOf(
            WeeklyPlanOption.fromRawOrNull(currentUser.planoSemanal)?.code ?: WeeklyPlanOption.THREE_PER_WEEK.code
        )
    }
    var isSaving by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val computedAge = remember(dobInput) { computeAgeFromDob(dobInput) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(CaliSurfaceDark)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .testTag("mini_ficha_screen"),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.Badge,
                        contentDescription = strings.miniFichaTitle,
                        tint = CaliThemeOrange,
                        modifier = Modifier.size(26.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = strings.miniFichaTitle,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black,
                            color = CaliTextPrimary
                        )
                        Text(
                            text = strings.miniFichaSubtitle,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = CaliTextSecondary
                        )
                    }
                }
                OutlinedButton(
                    onClick = onLogout,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .testTag("onboarding_logout_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Logout,
                        contentDescription = strings.logoutButton,
                        tint = CaliThemeRed,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            AnimatedVisibility(visible = errorMsg != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(CaliThemeRed.copy(alpha = 0.2f))
                        .border(1.5.dp, CaliThemeRed, RoundedCornerShape(12.dp))
                        .padding(12.dp)
                        .testTag("onboarding_error_banner")
                ) {
                    Text(
                        text = errorMsg.orEmpty(),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = CaliTextPrimary
                    )
                }
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = CaliSurfaceCard),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, CaliBorder, RoundedCornerShape(16.dp))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // 1. Primeiro e Último Nome
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = firstName,
                            onValueChange = { firstName = it },
                            label = {
                                Text(
                                    text = strings.miniFichaFirstNameLabel,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            singleLine = true,
                            colors = miniFichaTextFieldColors(),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("onboarding_first_name_input")
                        )

                        OutlinedTextField(
                            value = lastName,
                            onValueChange = { lastName = it },
                            label = {
                                Text(
                                    text = strings.miniFichaLastNameLabel,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            singleLine = true,
                            colors = miniFichaTextFieldColors(),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("onboarding_last_name_input")
                        )
                    }

                    // 2. Género
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = strings.miniFichaGenderLabel,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            color = CaliThemeOrange
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("onboarding_gender_group"),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                "Masculino" to strings.miniFichaGenderMale,
                                "Feminino" to strings.miniFichaGenderFemale,
                                "Outro" to strings.miniFichaGenderOther
                            ).forEach { (value, label) ->
                                val selected = selectedGender == value
                                MiniFichaChoiceChip(
                                    label = label,
                                    selected = selected,
                                    onClick = { selectedGender = value },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("onboarding_gender_${value.lowercase()}")
                                )
                            }
                        }
                    }

                    // 3. Data de Nascimento + Idade calculada automaticamente
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(
                            value = dobInput,
                            onValueChange = { raw ->
                                dobInput = formatDobTyping(raw)
                            },
                            label = {
                                Text(
                                    text = strings.miniFichaDobLabel,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            placeholder = {
                                Text(
                                    text = strings.miniFichaDobPlaceholder,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = CaliTextMuted
                                )
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            colors = miniFichaTextFieldColors(),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("onboarding_dob_input")
                        )
                        val ageHelperText = if (computedAge != null) {
                            strings.miniFichaAgeCalculatedFmt.replace("{age}", computedAge.toString())
                        } else if (dobInput.isNotBlank()) {
                            strings.miniFichaDobInvalid
                        } else {
                            strings.miniFichaDobPlaceholder
                        }
                        Text(
                            text = ageHelperText,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (computedAge != null) CaliThemeOrange else CaliTextSecondary,
                            modifier = Modifier.testTag("onboarding_computed_age")
                        )
                    }

                    // 4. Nível de atleta (I, M, A)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = strings.miniFichaLevelLabel,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            color = CaliThemeOrange
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("onboarding_level_group"),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                Triple("Iniciante", strings.miniFichaLevelCodeI, "I"),
                                Triple("Intermédio", strings.miniFichaLevelCodeM, "M"),
                                Triple("Avançado", strings.miniFichaLevelCodeA, "A")
                            ).forEach { (value, label, code) ->
                                val selected = selectedLevel == value
                                MiniFichaChoiceChip(
                                    label = label,
                                    selected = selected,
                                    onClick = { selectedLevel = value },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("onboarding_level_${code.lowercase()}")
                                )
                            }
                        }
                    }

                    // 5. Plano Semanal (1t/s .. 5t/s)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = strings.miniFichaWeeklyPlanLabel,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            color = CaliThemeOrange
                        )
                        FlowRow(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("onboarding_weekly_plan_group"),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            WeeklyPlanOption.entries.forEach { option ->
                                val selected = selectedPlan == option.code
                                MiniFichaChoiceChip(
                                    label = option.code,
                                    selected = selected,
                                    onClick = { selectedPlan = option.code },
                                    modifier = Modifier.testTag("onboarding_plan_${option.targetWorkoutsPerWeek}")
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Button(
                        enabled = !isSaving,
                        onClick = {
                            val age = computeAgeFromDob(dobInput)
                            if (firstName.isBlank() || lastName.isBlank() || age == null) {
                                errorMsg = strings.miniFichaErrFillAll
                                return@Button
                            }
                            errorMsg = null
                            isSaving = true
                            coroutineScope.launch {
                                val res = onSubmitMiniFicha(
                                    firstName.trim(),
                                    lastName.trim(),
                                    selectedGender,
                                    dobInput.trim(),
                                    age,
                                    selectedLevel,
                                    selectedPlan
                                )
                                if (res.isFailure) {
                                    errorMsg = res.exceptionOrNull()?.localizedMessage ?: strings.saveErrorFallback
                                }
                                isSaving = false
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CaliThemeRed),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("onboarding_submit_button")
                    ) {
                        if (isSaving) {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(20.dp)
                            )
                        } else {
                            Text(
                                text = strings.miniFichaSubmitButton,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniFichaChoiceChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 56.dp, minHeight = 48.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) CaliThemeRed else CaliSurfaceElevated)
            .border(
                width = 1.dp,
                color = if (selected) CaliThemeRed else CaliBorder,
                shape = RoundedCornerShape(10.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = if (selected) Color.White else CaliTextPrimary,
            maxLines = 1
        )
    }
}

@Composable
private fun miniFichaTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = CaliThemeOrange,
    unfocusedBorderColor = CaliBorder,
    focusedLabelColor = CaliThemeOrange,
    unfocusedLabelColor = CaliTextSecondary,
    focusedTextColor = CaliTextPrimary,
    unfocusedTextColor = CaliTextPrimary,
    focusedContainerColor = CaliSurfaceDark,
    unfocusedContainerColor = CaliSurfaceDark
)

internal fun formatDobTyping(raw: String): String {
    val clean = raw.filter { it.isDigit() || it == '/' }.take(10)
    if (clean.contains('/')) return clean
    val digits = clean.take(8)
    return buildString {
        digits.forEachIndexed { idx, c ->
            if (idx == 2 || idx == 4) append('/')
            append(c)
        }
    }
}

internal fun computeAgeFromDob(dobText: String): Int? {
    val parts = dobText.trim().split("/")
    if (parts.size != 3) return null
    val day = parts[0].toIntOrNull() ?: return null
    val month = parts[1].toIntOrNull() ?: return null
    val year = parts[2].toIntOrNull() ?: return null
    if (year !in 1900..2100 || month !in 1..12 || day !in 1..31) return null

    val dobCal = Calendar.getInstance().apply {
        isLenient = false
        set(Calendar.YEAR, year)
        set(Calendar.MONTH, month - 1)
        set(Calendar.DAY_OF_MONTH, day)
    }
    runCatching { dobCal.timeInMillis }.getOrNull() ?: return null

    val today = Calendar.getInstance()
    var age = today.get(Calendar.YEAR) - year
    val todayMonth = today.get(Calendar.MONTH) + 1
    val todayDay = today.get(Calendar.DAY_OF_MONTH)
    if (todayMonth < month || (todayMonth == month && todayDay < day)) {
        age -= 1
    }
    return age.takeIf { it in 5..120 }
}
