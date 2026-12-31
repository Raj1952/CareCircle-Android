package com.carecircle.app.ui.auth

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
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
import com.carecircle.app.model.MemberRole
import com.carecircle.app.ui.theme.CareCircleTypography
import com.carecircle.app.ui.theme.CcHairline
import com.carecircle.app.ui.theme.CcHearth
import com.carecircle.app.ui.theme.CcInk
import com.carecircle.app.ui.theme.CcLinen
import com.carecircle.app.ui.theme.CcPaper
import com.carecircle.app.ui.theme.paperBackground

@Composable
fun ProfileSetupScreen(
    displayName: String,
    selectedRole: MemberRole,
    onDisplayNameChange: (String) -> Unit,
    onRoleChange: (MemberRole) -> Unit,
    onContinue: () -> Unit = {},
    onBack: () -> Unit = {}
) {
    val haptic = LocalHapticFeedback.current
    var isNameFocused by remember { mutableStateOf(false) }

    val isValid = displayName.trim().isNotEmpty()
    val nameBorderColor by animateColorAsState(
        targetValue = if (isNameFocused) CcHearth else CcHairline,
        animationSpec = tween(200),
        label = "ProfileNameBorder"
    )
    val continueButtonColor by animateColorAsState(
        targetValue = if (isValid) CcHearth else CcInk.copy(alpha = 0.20f),
        animationSpec = tween(220),
        label = "ProfileContinueColor"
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
                    text = "Welcome to CareCircle",
                    style = CareCircleTypography.FamilyHeadingLarge,
                    color = CcInk
                )
                Text(
                    text = "How will you be using this device?",
                    style = CareCircleTypography.FamilyBody,
                    color = CcInk.copy(alpha = 0.65f)
                )
            }

            // Role Selection Cards
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                RoleSelectionCard(
                    isSelected = selectedRole == MemberRole.PARENT,
                    icon = Icons.Rounded.Favorite,
                    title = "Parent Mode",
                    description = "Simple, high-contrast screen with one large daily check-in button and medication reminders.",
                    onSelect = {
                        onRoleChange(MemberRole.PARENT)
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                )

                RoleSelectionCard(
                    isSelected = selectedRole == MemberRole.CHILD,
                    icon = Icons.Rounded.Group,
                    title = "Family Caregiver",
                    description = "Coordinate with siblings, monitor parents' check-in status, manage health notes, and receive alerts.",
                    onSelect = {
                        onRoleChange(MemberRole.CHILD)
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                )
            }

            // Display Name Field
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "YOUR NAME",
                    style = CareCircleTypography.familyNumeral(11f).copy(
                        letterSpacing = 1.2.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    color = CcInk.copy(alpha = 0.45f)
                )

                BasicTextField(
                    value = displayName,
                    onValueChange = onDisplayNameChange,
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
                        onDone = {
                            if (isValid) onContinue()
                        }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .onFocusChanged { isNameFocused = it.isFocused },
                    decorationBox = { innerTextField ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(12.dp))
                                .background(CcLinen.copy(alpha = 0.60f))
                                .border(1.5.dp, nameBorderColor, RoundedCornerShape(12.dp))
                                .padding(horizontal = 16.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (displayName.isEmpty()) {
                                Text(
                                    text = if (selectedRole == MemberRole.PARENT) {
                                        "e.g. Dad (Arthur)"
                                    } else {
                                        "e.g. Alice"
                                    },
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
                onClick = onContinue,
                enabled = isValid,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = continueButtonColor,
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
                    text = "Continue",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = FontFamily.SansSerif
                )
            }
        }
    }
}

@Composable
private fun RoleSelectionCard(
    isSelected: Boolean,
    icon: ImageVector,
    title: String,
    description: String,
    onSelect: () -> Unit
) {
    val backgroundColor by animateColorAsState(
        targetValue = if (isSelected) CcLinen.copy(alpha = 0.80f) else CcLinen.copy(alpha = 0.35f),
        animationSpec = tween(220),
        label = "RoleCardBg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) CcHearth else CcHairline,
        animationSpec = tween(220),
        label = "RoleCardBorder"
    )
    val borderWidth by animateDpAsState(
        targetValue = if (isSelected) 2.dp else 1.dp,
        animationSpec = tween(220),
        label = "RoleCardBorderWidth"
    )
    val iconCircleColor by animateColorAsState(
        targetValue = if (isSelected) CcHearth.copy(alpha = 0.15f) else CcLinen,
        animationSpec = tween(220),
        label = "RoleIconBg"
    )
    val iconTint by animateColorAsState(
        targetValue = if (isSelected) CcHearth else CcInk.copy(alpha = 0.60f),
        animationSpec = tween(220),
        label = "RoleIconTint"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(backgroundColor)
            .border(borderWidth, borderColor, RoundedCornerShape(16.dp))
            .clickable(role = Role.RadioButton, onClick = onSelect)
            .semantics(mergeDescendants = true) { selected = isSelected }
            .padding(18.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(iconCircleColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.SansSerif,
                    color = CcInk,
                    modifier = Modifier.weight(1f)
                )

                if (isSelected) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = "Selected",
                        tint = CcHearth,
                        modifier = Modifier.size(22.dp)
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .border(1.5.dp, CcHairline, CircleShape)
                    )
                }
            }

            Text(
                text = description,
                style = CareCircleTypography.FamilyBody.copy(lineHeight = 21.sp),
                color = CcInk.copy(alpha = 0.65f)
            )
        }
    }
}
