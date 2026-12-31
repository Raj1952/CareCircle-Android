package com.carecircle.app.ui.auth

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.carecircle.app.model.MemberRole
import com.carecircle.app.ui.theme.CcInk
import com.carecircle.app.ui.theme.paperBackground

enum class AuthStep {
    WELCOME,
    PHONE,
    OTP,
    PROFILE,
    FAMILY_SETUP,
    NOTIFICATION
}

@Composable
fun AuthFlowCoordinator(
    onAuthComplete: (
        role: MemberRole,
        displayName: String,
        phoneNumber: String,
        familyName: String?
    ) -> Unit
) {
    var currentStep by rememberSaveable { mutableStateOf(AuthStep.WELCOME) }
    var phoneNumber by rememberSaveable { mutableStateOf("") }
    var countryCode by rememberSaveable { mutableStateOf("+1") }
    var otpCode by rememberSaveable { mutableStateOf("") }
    var displayName by rememberSaveable { mutableStateOf("") }
    var selectedRole by rememberSaveable { mutableStateOf(MemberRole.CHILD) }
    var familyName by rememberSaveable { mutableStateOf("The Johnsons") }
    var inviteCode by rememberSaveable { mutableStateOf("") }
    var startedWithInviteCode by rememberSaveable { mutableStateOf(false) }
    var isCreatingFamily by rememberSaveable { mutableStateOf(true) }

    val finishFlow = {
        val resolvedFamilyName = if (isCreatingFamily) {
            familyName.trim().ifBlank { null }
        } else {
            null
        }
        onAuthComplete(
            selectedRole,
            displayName.trim(),
            "$countryCode$phoneNumber",
            resolvedFamilyName
        )
    }

    AnimatedContent(
        targetState = currentStep,
        modifier = Modifier
            .fillMaxSize()
            .paperBackground(),
        transitionSpec = {
            val isForward = targetState.ordinal >= initialState.ordinal
            val slideSpec = tween<androidx.compose.ui.unit.IntOffset>(
                durationMillis = 260,
                easing = FastOutSlowInEasing
            )
            val fadeSpec = tween<Float>(
                durationMillis = 220,
                easing = FastOutSlowInEasing
            )
            if (initialState == AuthStep.WELCOME && isForward) {
                (fadeIn(fadeSpec) + slideInHorizontally(slideSpec) { it / 3 })
                    .togetherWith(slideOutHorizontally(slideSpec) { -it / 3 } + fadeOut(fadeSpec))
            } else if (isForward) {
                (slideInHorizontally(slideSpec) { it } + fadeIn(fadeSpec))
                    .togetherWith(slideOutHorizontally(slideSpec) { -it / 3 } + fadeOut(fadeSpec))
            } else {
                (slideInHorizontally(slideSpec) { -it / 3 } + fadeIn(fadeSpec))
                    .togetherWith(slideOutHorizontally(slideSpec) { it } + fadeOut(fadeSpec))
            }
        },
        label = "AuthStepTransition"
    ) { step ->
        when (step) {
            AuthStep.WELCOME -> {
                WelcomeScreen(
                    onGetStarted = {
                        startedWithInviteCode = false
                        currentStep = AuthStep.PHONE
                    },
                    onHaveInviteCode = {
                        startedWithInviteCode = true
                        currentStep = AuthStep.PHONE
                    }
                )
            }

            AuthStep.PHONE -> {
                PhoneLoginScreen(
                    phoneNumber = phoneNumber,
                    countryCode = countryCode,
                    onPhoneNumberChange = { phoneNumber = it },
                    onCountryCodeChange = { countryCode = it },
                    onSendCode = { currentStep = AuthStep.OTP },
                    onBack = { currentStep = AuthStep.WELCOME }
                )
            }

            AuthStep.OTP -> {
                OtpVerificationScreen(
                    phoneNumber = "$countryCode $phoneNumber",
                    otpCode = otpCode,
                    onOtpCodeChange = { otpCode = it },
                    onVerify = { currentStep = AuthStep.PROFILE },
                    onResend = {},
                    onBack = {
                        otpCode = ""
                        currentStep = AuthStep.PHONE
                    }
                )
            }

            AuthStep.PROFILE -> {
                ProfileSetupScreen(
                    displayName = displayName,
                    selectedRole = selectedRole,
                    onDisplayNameChange = { displayName = it },
                    onRoleChange = { selectedRole = it },
                    onContinue = { currentStep = AuthStep.FAMILY_SETUP },
                    onBack = {
                        otpCode = ""
                        currentStep = AuthStep.OTP
                    }
                )
            }

            AuthStep.FAMILY_SETUP -> {
                FamilySetupScreen(
                    familyName = familyName,
                    inviteCode = inviteCode,
                    initialMode = if (startedWithInviteCode) {
                        FamilySetupMode.JOIN
                    } else {
                        FamilySetupMode.CREATE
                    },
                    onFamilyNameChange = { familyName = it },
                    onInviteCodeChange = { inviteCode = it },
                    onCreateFamily = {
                        isCreatingFamily = true
                        currentStep = AuthStep.NOTIFICATION
                    },
                    onJoinFamily = {
                        isCreatingFamily = false
                        currentStep = AuthStep.NOTIFICATION
                    },
                    onBack = { currentStep = AuthStep.PROFILE }
                )
            }

            AuthStep.NOTIFICATION -> {
                NotificationPermissionScreen(
                    role = selectedRole,
                    onContinue = finishFlow,
                    onSkip = finishFlow
                )
            }
        }
    }
}

@Composable
internal fun AuthBackButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
            contentDescription = null,
            tint = CcInk,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(2.dp))
        Text(
            text = "Back",
            color = CcInk,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            fontFamily = FontFamily.SansSerif
        )
    }
}

/**
 * Leaves room for the floating RootScreen quick-switcher pill when the soft
 * keyboard is closed, while staying snug above the keyboard when open.
 */
@Composable
internal fun authBottomClearance(
    closedPadding: Dp = 76.dp,
    imeOpenPadding: Dp = 16.dp
): Dp {
    val isImeVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0
    return if (isImeVisible) imeOpenPadding else closedPadding
}
