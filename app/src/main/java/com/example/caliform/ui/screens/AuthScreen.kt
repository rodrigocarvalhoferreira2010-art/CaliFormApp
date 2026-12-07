package com.example.caliform.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.caliform.i18n.LocalAppStrings
import com.example.caliform.ui.components.CaliformBrandWordmark
import com.example.ui.theme.CaliBorder
import com.example.ui.theme.CaliSurfaceCard
import com.example.ui.theme.CaliSurfaceDark
import com.example.ui.theme.CaliSurfaceElevated
import com.example.ui.theme.CaliTextMuted
import com.example.ui.theme.CaliTextPrimary
import com.example.ui.theme.CaliTextSecondary
import com.example.ui.theme.CaliThemeOrange
import com.example.ui.theme.CaliThemeRed
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

@Composable
fun AuthScreen(
    onAuthenticateWithEmail: suspend (String, String, Boolean) -> Result<Unit>,
    onSendPasswordReset: suspend (String) -> Result<String> = { Result.success(it) },
    modifier: Modifier = Modifier
) {
    val coroutineScope = rememberCoroutineScope()
    val strings = LocalAppStrings.current

    var isCreateAccountMode by remember { mutableStateOf(false) }
    var emailInput by remember { mutableStateOf("") }
    var passwordInput by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var isSigningIn by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isResetEligibleError by remember { mutableStateOf(false) }
    var showSwitchToCreateCta by remember { mutableStateOf(false) }
    var infoMessage by remember { mutableStateOf<String?>(null) }
    var showForgotDialog by remember { mutableStateOf(false) }
    var resetEmailInput by remember { mutableStateOf("") }
    var resetDialogError by remember { mutableStateOf<String?>(null) }
    var isSendingReset by remember { mutableStateOf(false) }

    fun submitCredentials() {
        if (isSigningIn) return
        val cleanEmail = emailInput.trim()
        errorMessage = null
        isResetEligibleError = false
        showSwitchToCreateCta = false
        infoMessage = null
        isSigningIn = true
        coroutineScope.launch {
            var keepLoading = false
            try {
                val res = onAuthenticateWithEmail(cleanEmail, passwordInput, isCreateAccountMode)
                if (res.isSuccess) {
                    keepLoading = true
                } else {
                    val code = res.exceptionOrNull()?.message
                    when (code) {
                        "INVALID_PASSWORD_OR_NEEDS_RESET", "INVALID_PASSWORD" -> {
                            isResetEligibleError = true
                            errorMessage = strings.authErrInvalidPasswordOrGoogle
                        }
                        "ACCOUNT_ALREADY_EXISTS_USE_SIGN_IN" -> {
                            isResetEligibleError = true
                            isCreateAccountMode = false
                            errorMessage = strings.authErrAccountExistsUseSignIn
                        }
                        "ACCOUNT_NOT_FOUND_USE_CREATE" -> {
                            showSwitchToCreateCta = true
                            errorMessage = strings.authErrAccountNotFoundUseCreate
                        }
                        "INVALID_EMAIL" -> errorMessage = strings.contactsInvalidEmail
                        "WEAK_PASSWORD" -> errorMessage = strings.authErrWeakPassword
                        "EMAIL_NOT_AUTHORIZED" -> errorMessage = strings.authErrNotAuthorized
                        "EMAIL_PASSWORD_PROVIDER_DISABLED" -> errorMessage = strings.authErrEmailProviderDisabled
                        "ACCOUNT_DISABLED" -> errorMessage = strings.authErrAccountDisabled
                        "TOO_MANY_ATTEMPTS" -> errorMessage = strings.authErrTooManyAttempts
                        "NETWORK_ERROR" -> errorMessage = strings.authErrNetwork
                        else -> errorMessage = res.exceptionOrNull()?.localizedMessage ?: strings.authErrFirebase
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                errorMessage = "${strings.authErrUnexpectedPrefix}${e.message ?: ""}"
            } finally {
                if (!keepLoading) {
                    isSigningIn = false
                }
            }
        }
    }

    if (isSigningIn) {
        CaliformSplashScreen(
            message = strings.splashSyncingAccount,
            modifier = modifier
        )
        return
    }

    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CaliSurfaceDark)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp, vertical = 28.dp)
            .testTag("auth_screen"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            CaliformBrandWordmark(
                fontSize = 38.sp,
                letterSpacing = 0.8.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = strings.authSubtitle,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = CaliTextSecondary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(CaliSurfaceElevated)
                    .border(1.dp, CaliThemeOrange.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp)
                    .testTag("auth_school_notice_badge")
            ) {
                Icon(
                    imageVector = Icons.Default.School,
                    contentDescription = null,
                    tint = CaliThemeOrange,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = strings.authSchoolNotice,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black,
                    color = CaliThemeOrange
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            AnimatedVisibility(visible = infoMessage != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(CaliThemeOrange.copy(alpha = 0.18f))
                        .border(1.5.dp, CaliThemeOrange, RoundedCornerShape(12.dp))
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                        .testTag("auth_info_banner")
                ) {
                    Text(
                        text = infoMessage ?: "",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = CaliTextPrimary,
                        lineHeight = 18.sp
                    )
                }
            }

            AnimatedVisibility(visible = errorMessage != null) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(CaliThemeRed.copy(alpha = 0.2f))
                        .border(1.5.dp, CaliThemeRed, RoundedCornerShape(12.dp))
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                        .testTag("auth_error_banner")
                ) {
                    Text(
                        text = errorMessage ?: "",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = CaliTextPrimary,
                        lineHeight = 18.sp
                    )
                    if (isResetEligibleError) {
                        OutlinedButton(
                            onClick = {
                                resetEmailInput = emailInput.trim()
                                resetDialogError = null
                                showForgotDialog = true
                            },
                            border = BorderStroke(1.2.dp, CaliThemeOrange),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("auth_error_reset_cta_button")
                        ) {
                            Text(
                                text = strings.authErrorSendResetCta,
                                color = CaliThemeOrange,
                                fontWeight = FontWeight.Black,
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                    if (showSwitchToCreateCta) {
                        OutlinedButton(
                            onClick = {
                                isCreateAccountMode = true
                                errorMessage = null
                                showSwitchToCreateCta = false
                            },
                            border = BorderStroke(1.2.dp, CaliThemeOrange),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("auth_error_switch_create_cta")
                        ) {
                            Text(
                                text = strings.authTabCreateAccount,
                                color = CaliThemeOrange,
                                fontWeight = FontWeight.Black,
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = CaliSurfaceCard),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, CaliBorder, RoundedCornerShape(20.dp))
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = strings.authCardTitle,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        color = CaliThemeOrange,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = strings.authCardHeadline,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = CaliTextPrimary,
                        lineHeight = 22.sp
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(CaliSurfaceDark)
                            .border(1.dp, CaliBorder, RoundedCornerShape(12.dp))
                            .padding(4.dp)
                    ) {
                        Button(
                            onClick = {
                                isCreateAccountMode = false
                                errorMessage = null
                                isResetEligibleError = false
                                showSwitchToCreateCta = false
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (!isCreateAccountMode) CaliThemeRed else Color.Transparent,
                                contentColor = if (!isCreateAccountMode) Color.White else CaliTextSecondary
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("auth_mode_sign_in_tab")
                        ) {
                            Text(
                                text = strings.authTabSignIn,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Black,
                                textAlign = TextAlign.Center
                            )
                        }
                        Button(
                            onClick = {
                                isCreateAccountMode = true
                                errorMessage = null
                                isResetEligibleError = false
                                showSwitchToCreateCta = false
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isCreateAccountMode) CaliThemeRed else Color.Transparent,
                                contentColor = if (isCreateAccountMode) Color.White else CaliTextSecondary
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("auth_mode_create_tab")
                        ) {
                            Text(
                                text = strings.authTabCreateAccount,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Black,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    OutlinedTextField(
                        value = emailInput,
                        onValueChange = { emailInput = it },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Email,
                                contentDescription = null,
                                tint = CaliThemeOrange
                            )
                        },
                        label = {
                            Text(
                                text = strings.authEmailLabel,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        placeholder = {
                            Text(
                                text = strings.authEmailPlaceholder,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = CaliTextMuted
                            )
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        singleLine = true,
                        colors = authFieldColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("auth_email_input")
                    )

                    OutlinedTextField(
                        value = passwordInput,
                        onValueChange = { passwordInput = it },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                tint = CaliThemeOrange
                            )
                        },
                        trailingIcon = {
                            IconButton(
                                onClick = { passwordVisible = !passwordVisible },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = if (passwordVisible) {
                                        strings.authHidePasswordDesc
                                    } else {
                                        strings.authShowPasswordDesc
                                    },
                                    tint = CaliTextSecondary
                                )
                            }
                        },
                        label = {
                            Text(
                                text = strings.authPasswordLabel,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        placeholder = {
                            Text(
                                text = strings.authPasswordPlaceholder,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = CaliTextMuted
                            )
                        },
                        visualTransformation = if (passwordVisible) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        singleLine = true,
                        colors = authFieldColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("auth_password_input")
                    )

                    Button(
                        onClick = { submitCredentials() },
                        colors = ButtonDefaults.buttonColors(containerColor = CaliThemeRed),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("auth_unified_submit_button")
                    ) {
                        Text(
                            text = if (isCreateAccountMode) {
                                strings.authCreateSubmitButton
                            } else {
                                strings.authUnifiedSubmitButton
                            },
                            color = Color.White,
                            fontWeight = FontWeight.Black,
                            fontSize = 15.sp
                        )
                    }

                    TextButton(
                        onClick = {
                            resetEmailInput = emailInput.trim()
                            resetDialogError = null
                            showForgotDialog = true
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("auth_forgot_password_button")
                    ) {
                        Text(
                            text = strings.authForgotPasswordButton,
                            color = CaliThemeOrange,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center
                        )
                    }

                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(CaliSurfaceElevated)
                            .border(1.dp, CaliBorder, RoundedCornerShape(14.dp))
                            .padding(14.dp)
                    ) {
                        BenefitRow(
                            icon = Icons.Default.FitnessCenter,
                            text = strings.authBenefit1
                        )
                        BenefitRow(
                            icon = Icons.Default.EmojiEvents,
                            text = strings.authBenefit2
                        )
                        BenefitRow(
                            icon = Icons.Default.CloudDone,
                            text = strings.authBenefit3
                        )
                    }
                }
            }
        }
    }

    if (showForgotDialog) {
        AlertDialog(
            onDismissRequest = { if (!isSendingReset) showForgotDialog = false },
            containerColor = CaliSurfaceCard,
            shape = RoundedCornerShape(18.dp),
            title = {
                Text(
                    text = strings.authResetConfirmTitle,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Black,
                    color = CaliThemeOrange
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = strings.authResetConfirmBody,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = CaliTextPrimary,
                        lineHeight = 19.sp
                    )
                    OutlinedTextField(
                        value = resetEmailInput,
                        onValueChange = {
                            resetEmailInput = it
                            resetDialogError = null
                        },
                        singleLine = true,
                        label = {
                            Text(
                                text = strings.authResetEmailLabel,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        placeholder = {
                            Text(
                                text = strings.authEmailPlaceholder,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = CaliTextMuted
                            )
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        colors = authFieldColors(),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("auth_reset_email_input")
                    )
                    if (resetDialogError != null) {
                        Text(
                            text = resetDialogError.orEmpty(),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = CaliThemeRed,
                            modifier = Modifier.testTag("auth_reset_dialog_error")
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = !isSendingReset,
                    onClick = {
                        isSendingReset = true
                        resetDialogError = null
                        coroutineScope.launch {
                            val res = onSendPasswordReset(resetEmailInput.trim())
                            isSendingReset = false
                            if (res.isSuccess) {
                                val targetEmail = res.getOrDefault(resetEmailInput.trim())
                                showForgotDialog = false
                                errorMessage = null
                                infoMessage = strings.authResetSentNoticeFmt.replace("{email}", targetEmail)
                            } else {
                                val code = res.exceptionOrNull()?.message
                                resetDialogError = when (code) {
                                    "INVALID_EMAIL" -> strings.contactsInvalidEmail
                                    "EMAIL_NOT_AUTHORIZED" -> strings.authErrNotAuthorized
                                    "EMAIL_PASSWORD_PROVIDER_DISABLED" -> strings.authErrEmailProviderDisabled
                                    "TOO_MANY_ATTEMPTS" -> strings.authErrTooManyAttempts
                                    "NETWORK_ERROR" -> strings.authErrNetwork
                                    else -> res.exceptionOrNull()?.localizedMessage ?: strings.authErrFirebase
                                }
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CaliThemeRed),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("auth_reset_confirm_send_button")
                ) {
                    if (isSendingReset) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Text(
                        text = strings.authResetConfirmSendButton,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !isSendingReset,
                    onClick = { showForgotDialog = false },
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
private fun authFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = CaliThemeOrange,
    unfocusedBorderColor = CaliBorder,
    focusedLabelColor = CaliThemeOrange,
    unfocusedLabelColor = CaliTextSecondary,
    focusedTextColor = CaliTextPrimary,
    unfocusedTextColor = CaliTextPrimary,
    focusedContainerColor = CaliSurfaceDark,
    unfocusedContainerColor = CaliSurfaceDark
)

@Composable
private fun BenefitRow(
    icon: ImageVector,
    text: String
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = CaliThemeOrange,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = text,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = CaliTextSecondary,
            lineHeight = 18.sp
        )
    }
}
