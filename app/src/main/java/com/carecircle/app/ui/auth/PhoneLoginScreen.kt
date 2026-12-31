package com.carecircle.app.ui.auth

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.PanTool
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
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

private data class CountryOption(val code: String, val label: String)

private val countryOptions = listOf(
    CountryOption("+1", "+1 (United States / Canada)"),
    CountryOption("+44", "+44 (United Kingdom)"),
    CountryOption("+61", "+61 (Australia)"),
    CountryOption("+91", "+91 (India)"),
    CountryOption("+49", "+49 (Germany)")
)

@Composable
fun PhoneLoginScreen(
    phoneNumber: String,
    countryCode: String = "+1",
    onPhoneNumberChange: (String) -> Unit,
    onCountryCodeChange: (String) -> Unit,
    onSendCode: () -> Unit = {},
    onBack: () -> Unit = {}
) {
    val haptic = LocalHapticFeedback.current
    val focusRequester = remember { FocusRequester() }
    var isFieldFocused by remember { mutableStateOf(false) }
    var showingCountryPicker by remember { mutableStateOf(false) }

    val isValidPhone = remember(phoneNumber) {
        phoneNumber.count { it.isDigit() } >= 10
    }

    val borderColor by animateColorAsState(
        targetValue = if (isFieldFocused) CcHearth else CcHairline,
        animationSpec = tween(200),
        label = "PhoneFieldBorder"
    )
    val buttonColor by animateColorAsState(
        targetValue = if (isValidPhone) CcHearth else CcInk.copy(alpha = 0.20f),
        animationSpec = tween(220),
        label = "PhoneContinueColor"
    )

    LaunchedEffect(Unit) {
        runCatching { focusRequester.requestFocus() }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .paperBackground()
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        // Top Navigation Bar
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

            // Title & Instruction
            Text(
                text = "What's your phone number?",
                style = CareCircleTypography.FamilyHeadingLarge,
                color = CcInk
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "We'll send a 6-digit verification code to keep your family circle private and secure.",
                style = CareCircleTypography.FamilyBody.copy(lineHeight = 22.sp),
                color = CcInk.copy(alpha = 0.65f)
            )

            Spacer(modifier = Modifier.height(36.dp))

            // Phone Input Box
            Text(
                text = "MOBILE NUMBER",
                style = CareCircleTypography.familyNumeral(11f).copy(
                    letterSpacing = 1.2.sp,
                    fontWeight = FontWeight.Medium
                ),
                color = CcInk.copy(alpha = 0.45f)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Country Code selector pill
                Box {
                    Row(
                        modifier = Modifier
                            .height(54.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(CcLinen)
                            .border(1.dp, CcHairline, RoundedCornerShape(12.dp))
                            .clickable { showingCountryPicker = true }
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = countryCode,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = FontFamily.SansSerif,
                            color = CcInk
                        )
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = "Select country code",
                            tint = CcInk.copy(alpha = 0.45f),
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    DropdownMenu(
                        expanded = showingCountryPicker,
                        onDismissRequest = { showingCountryPicker = false },
                        modifier = Modifier.background(CcPaper)
                    ) {
                        countryOptions.forEach { option ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = option.label,
                                        color = if (option.code == countryCode) CcHearth else CcInk,
                                        fontSize = 15.sp,
                                        fontWeight = if (option.code == countryCode) {
                                            FontWeight.SemiBold
                                        } else {
                                            FontWeight.Normal
                                        }
                                    )
                                },
                                onClick = {
                                    onCountryCodeChange(option.code)
                                    showingCountryPicker = false
                                }
                            )
                        }
                    }
                }

                // Number Input Field
                BasicTextField(
                    value = phoneNumber,
                    onValueChange = onPhoneNumberChange,
                    singleLine = true,
                    textStyle = TextStyle(
                        color = CcInk,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium,
                        fontFamily = FontFamily.SansSerif,
                        fontFeatureSettings = "tnum"
                    ),
                    cursorBrush = SolidColor(CcHearth),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Phone,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            if (isValidPhone) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onSendCode()
                            }
                        }
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                        .focusRequester(focusRequester)
                        .onFocusChanged { isFieldFocused = it.isFocused },
                    decorationBox = { innerTextField ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(12.dp))
                                .background(CcLinen.copy(alpha = 0.60f))
                                .border(1.5.dp, borderColor, RoundedCornerShape(12.dp))
                                .padding(horizontal = 16.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (phoneNumber.isEmpty()) {
                                Text(
                                    text = "(555) 000-0000",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Medium,
                                    fontFamily = FontFamily.SansSerif,
                                    color = CcInk.copy(alpha = 0.35f)
                                )
                            }
                            innerTextField()
                        }
                    }
                )
            }
        }

        // Privacy Reassurance & CTA Button
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(top = 12.dp, bottom = authBottomClearance()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.PanTool,
                    contentDescription = null,
                    tint = CcInk.copy(alpha = 0.40f),
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "No passwords. We sign you in securely via SMS.",
                    style = CareCircleTypography.FamilyCaption,
                    color = CcInk.copy(alpha = 0.50f)
                )
            }

            Button(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onSendCode()
                },
                enabled = isValidPhone,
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
                    text = "Continue with SMS",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = FontFamily.SansSerif
                )
            }
        }
    }
}
