package com.carecircle.app.ui.auth

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.carecircle.app.ui.theme.CareCircleTypography
import com.carecircle.app.ui.theme.CcHairline
import com.carecircle.app.ui.theme.CcHearth
import com.carecircle.app.ui.theme.CcInk
import com.carecircle.app.ui.theme.CcLinen
import com.carecircle.app.ui.theme.CcPaper
import com.carecircle.app.ui.theme.paperBackground

enum class FamilySetupMode {
    CREATE,
    JOIN
}

@Composable
fun FamilySetupScreen(
    familyName: String,
    inviteCode: String,
    initialMode: FamilySetupMode = FamilySetupMode.CREATE,
    onFamilyNameChange: (String) -> Unit,
    onInviteCodeChange: (String) -> Unit,
    onCreateFamily: () -> Unit = {},
    onJoinFamily: () -> Unit = {},
    onBack: () -> Unit = {}
) {
    var setupMode by rememberSaveable { mutableStateOf(initialMode) }
    var isInputFocused by remember { mutableStateOf(false) }

    val inputBorderColor by animateColorAsState(
        targetValue = if (isInputFocused) CcHearth else CcHairline,
        animationSpec = tween(200),
        label = "FamilySetupInputBorder"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .paperBackground()
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        // Navigation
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
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(28.dp)
        ) {
            // Header
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Connect your Family",
                    style = CareCircleTypography.FamilyHeadingLarge,
                    color = CcInk
                )
                Text(
                    text = "Create a shared private circle for your household, or join one already set up.",
                    style = CareCircleTypography.FamilyBody.copy(lineHeight = 22.sp),
                    color = CcInk.copy(alpha = 0.65f)
                )
            }

            // Segmented capsule toggle (Create Circle vs Join Circle)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(percent = 50))
                    .background(CcLinen)
                    .padding(4.dp)
            ) {
                ModeSegmentButton(
                    label = "Create Circle",
                    isSelected = setupMode == FamilySetupMode.CREATE,
                    onClick = { setupMode = FamilySetupMode.CREATE },
                    modifier = Modifier.weight(1f)
                )
                ModeSegmentButton(
                    label = "Join Circle",
                    isSelected = setupMode == FamilySetupMode.JOIN,
                    onClick = { setupMode = FamilySetupMode.JOIN },
                    modifier = Modifier.weight(1f)
                )
            }

            // Dynamic section depending on mode
            AnimatedContent(
                targetState = setupMode,
                transitionSpec = {
                    fadeIn(tween(220, easing = FastOutSlowInEasing))
                        .togetherWith(fadeOut(tween(180, easing = FastOutSlowInEasing)))
                },
                label = "FamilySetupModeContent"
            ) { mode ->
                if (mode == FamilySetupMode.CREATE) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "FAMILY CIRCLE NAME",
                            style = CareCircleTypography.familyNumeral(11f).copy(
                                letterSpacing = 1.2.sp,
                                fontWeight = FontWeight.Medium
                            ),
                            color = CcInk.copy(alpha = 0.45f)
                        )

                        BasicTextField(
                            value = familyName,
                            onValueChange = onFamilyNameChange,
                            singleLine = true,
                            textStyle = TextStyle(
                                color = CcInk,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Medium,
                                fontFamily = FontFamily.SansSerif
                            ),
                            cursorBrush = SolidColor(CcHearth),
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Words,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = { onCreateFamily() }
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .onFocusChanged { isInputFocused = it.isFocused },
                            decorationBox = { innerTextField ->
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(CcLinen.copy(alpha = 0.60f))
                                        .border(1.5.dp, inputBorderColor, RoundedCornerShape(12.dp))
                                        .padding(horizontal = 16.dp),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    if (familyName.isEmpty()) {
                                        Text(
                                            text = "e.g. The Johnsons",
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

                        Text(
                            text = "You can invite parents, siblings, and family members right after.",
                            style = CareCircleTypography.FamilyCaption,
                            color = CcInk.copy(alpha = 0.50f),
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "6-CHARACTER INVITE CODE",
                            style = CareCircleTypography.familyNumeral(11f).copy(
                                letterSpacing = 1.2.sp,
                                fontWeight = FontWeight.Medium
                            ),
                            color = CcInk.copy(alpha = 0.45f)
                        )

                        BasicTextField(
                            value = inviteCode,
                            onValueChange = { incoming ->
                                val sanitized = incoming
                                    .filter { it.isLetterOrDigit() }
                                    .uppercase()
                                    .take(6)
                                onInviteCodeChange(sanitized)
                            },
                            singleLine = true,
                            textStyle = TextStyle(
                                color = CcInk,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                letterSpacing = 2.sp
                            ),
                            cursorBrush = SolidColor(CcHearth),
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Characters,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = { onJoinFamily() }
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .onFocusChanged { isInputFocused = it.isFocused },
                            decorationBox = { innerTextField ->
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(CcLinen.copy(alpha = 0.60f))
                                        .border(1.5.dp, inputBorderColor, RoundedCornerShape(12.dp))
                                        .padding(horizontal = 16.dp),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    if (inviteCode.isEmpty()) {
                                        Text(
                                            text = "e.g. CARE92",
                                            fontSize = 22.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = FontFamily.Monospace,
                                            letterSpacing = 2.sp,
                                            color = CcInk.copy(alpha = 0.35f)
                                        )
                                    }
                                    innerTextField()
                                }
                            }
                        )

                        Text(
                            text = "Ask your family organizer for the 6-character invite code.",
                            style = CareCircleTypography.FamilyCaption,
                            color = CcInk.copy(alpha = 0.50f),
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }

        // CTA Button
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(top = 12.dp, bottom = authBottomClearance())
        ) {
            Button(
                onClick = {
                    if (setupMode == FamilySetupMode.CREATE) {
                        onCreateFamily()
                    } else {
                        onJoinFamily()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CcHearth,
                    contentColor = CcPaper
                ),
                elevation = ButtonDefaults.buttonElevation(
                    defaultElevation = 0.dp,
                    pressedElevation = 0.dp
                )
            ) {
                Text(
                    text = if (setupMode == FamilySetupMode.CREATE) {
                        "Create Family Circle"
                    } else {
                        "Join Family Circle"
                    },
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = FontFamily.SansSerif
                )
            }
        }
    }
}

@Composable
private fun ModeSegmentButton(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor by animateColorAsState(
        targetValue = if (isSelected) CcHearth else Color.Transparent,
        animationSpec = tween(220, easing = FastOutSlowInEasing),
        label = "SegmentBg"
    )
    val textColor by animateColorAsState(
        targetValue = if (isSelected) CcPaper else CcInk,
        animationSpec = tween(220, easing = FastOutSlowInEasing),
        label = "SegmentText"
    )

    Box(
        modifier = modifier
            .height(44.dp)
            .clip(RoundedCornerShape(percent = 50))
            .background(bgColor)
            .clickable(role = Role.Tab, onClick = onClick)
            .semantics { selected = isSelected },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            fontFamily = FontFamily.SansSerif,
            color = textColor
        )
    }
}
