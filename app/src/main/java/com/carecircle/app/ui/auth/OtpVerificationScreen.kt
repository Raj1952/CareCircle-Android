package com.carecircle.app.ui.auth

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.carecircle.app.ui.theme.CareCircleTypography
import com.carecircle.app.ui.theme.CcHairline
import com.carecircle.app.ui.theme.CcHearth
import com.carecircle.app.ui.theme.CcInk
import com.carecircle.app.ui.theme.CcLinen
import com.carecircle.app.ui.theme.CcPaper
import com.carecircle.app.ui.theme.paperBackground
import kotlinx.coroutines.delay

@Composable
fun OtpVerificationScreen(
    phoneNumber: String,
    otpCode: String,
    onOtpCodeChange: (String) -> Unit,
    onVerify: () -> Unit = {},
    onResend: () -> Unit = {},
    onBack: () -> Unit = {}
) {
    val haptic = LocalHapticFeedback.current
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current

    var isFocused by remember { mutableStateOf(false) }
    var timeRemaining by remember { mutableIntStateOf(45) }
    var timerGeneration by remember { mutableIntStateOf(0) }

    val isCodeComplete = otpCode.length == 6
    val buttonColor by animateColorAsState(
        targetValue = if (isCodeComplete) CcHearth else CcInk.copy(alpha = 0.20f),
        animationSpec = tween(220),
        label = "OtpVerifyButtonColor"
    )

    LaunchedEffect(Unit) {
        runCatching { focusRequester.requestFocus() }
        keyboardController?.show()
    }

    LaunchedEffect(timerGeneration) {
        while (timeRemaining > 0) {
            delay(1000L)
            timeRemaining -= 1
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .paperBackground()
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        // Top Navigation
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AuthBackButton(onClick = onBack)
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            // Header
            Text(
                text = "Enter verification code",
                style = CareCircleTypography.FamilyHeadingLarge,
                color = CcInk
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Sent to $phoneNumber. Enter the 6-digit code below to confirm.",
                style = CareCircleTypography.FamilyBody.copy(lineHeight = 22.sp),
                color = CcInk.copy(alpha = 0.65f)
            )

            Spacer(modifier = Modifier.height(36.dp))

            // 6-digit PIN Box Grid driven by single hidden BasicTextField
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        runCatching { focusRequester.requestFocus() }
                        keyboardController?.show()
                    },
                contentAlignment = Alignment.Center
            ) {
                BasicTextField(
                    value = otpCode,
                    onValueChange = { incoming ->
                        val previousLength = otpCode.length
                        val filtered = incoming.filter { it.isDigit() }.take(6)
                        onOtpCodeChange(filtered)
                        if (previousLength < 6 && filtered.length == 6) {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            keyboardController?.hide()
                            onVerify()
                        }
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            if (otpCode.length == 6) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onVerify()
                            }
                        }
                    ),
                    modifier = Modifier
                        .matchParentSize()
                        .alpha(0.01f)
                        .focusRequester(focusRequester)
                        .onFocusChanged { isFocused = it.isFocused }
                        .semantics {
                            contentDescription = "6-digit verification code"
                        }
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    repeat(6) { index ->
                        val digit = otpCode.getOrNull(index)?.toString().orEmpty()
                        val isActive = isFocused && otpCode.length == index
                        OtpDigitCell(
                            digit = digit,
                            isActive = isActive,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Resend Countdown
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                if (timeRemaining > 0) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Didn't receive it? Resend in",
                            style = CareCircleTypography.FamilyCaption,
                            color = CcInk.copy(alpha = 0.55f)
                        )
                        Text(
                            text = "0:${timeRemaining.toString().padStart(2, '0')}",
                            style = CareCircleTypography.familyNumeral(13f),
                            color = CcHearth
                        )
                    }
                } else {
                    TextButton(
                        onClick = {
                            timeRemaining = 45
                            timerGeneration += 1
                            onResend()
                        },
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text(
                            text = "Resend verification code",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = FontFamily.SansSerif,
                            color = CcHearth
                        )
                    }
                }
            }
        }

        // Confirm Button
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(top = 12.dp, bottom = authBottomClearance())
        ) {
            Button(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onVerify()
                },
                enabled = isCodeComplete,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = buttonColor,
                    contentColor = CcPaper,
                    disabledContainerColor = CcInk.copy(alpha = 0.20f),
                    disabledContentColor = CcPaper
                ),
                elevation = ButtonDefaults.buttonElevation(
                    defaultElevation = 0.dp,
                    pressedElevation = 0.dp,
                    disabledElevation = 0.dp
                )
            ) {
                Text(
                    text = "Verify & Continue",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = FontFamily.SansSerif
                )
            }
        }
    }
}

@Composable
private fun OtpDigitCell(
    digit: String,
    isActive: Boolean,
    modifier: Modifier = Modifier
) {
    val borderColor by animateColorAsState(
        targetValue = if (isActive) CcHearth else CcHairline,
        animationSpec = tween(180),
        label = "OtpCellBorderColor"
    )
    val borderWidth by animateDpAsState(
        targetValue = if (isActive) 2.dp else 1.dp,
        animationSpec = tween(180),
        label = "OtpCellBorderWidth"
    )

    Box(
        modifier = modifier
            .height(56.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(CcLinen.copy(alpha = 0.55f))
            .border(borderWidth, borderColor, RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center
    ) {
        if (digit.isNotEmpty()) {
            Text(
                text = digit,
                color = CcInk,
                style = CareCircleTypography.familyNumeral(24f).copy(
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.SansSerif
                )
            )
        }
    }
}
