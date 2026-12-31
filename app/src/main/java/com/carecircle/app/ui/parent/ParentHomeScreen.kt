package com.carecircle.app.ui.parent

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.carecircle.app.data.DateUtils
import com.carecircle.app.model.CareCircleUiState
import com.carecircle.app.model.CheckinStatus
import com.carecircle.app.model.DailyCheckin
import com.carecircle.app.model.Medication
import com.carecircle.app.ui.theme.CareCircleTypography
import com.carecircle.app.ui.theme.CcHairline
import com.carecircle.app.ui.theme.CcHearth
import com.carecircle.app.ui.theme.CcInk
import com.carecircle.app.ui.theme.CcLinen
import com.carecircle.app.ui.theme.CcPaper

@Composable
fun ParentHomeScreen(
    state: CareCircleUiState,
    onCheckIn: (String) -> Unit,
    onToggleMedication: (String) -> Unit,
    parentMemberId: String = "member_parent_arthur"
) {
    val haptic = LocalHapticFeedback.current
    var showingHelpModal by remember { mutableStateOf(false) }

    val currentCheckin: DailyCheckin? = state.parentCheckins[parentMemberId]
    val isCheckedInToday = currentCheckin?.status == CheckinStatus.OK

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CcPaper)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar: small low-contrast Help affordance in top-right corner
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(top = 12.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .clip(CircleShape)
                        .clickable(
                            role = Role.Button,
                            onClickLabel = "Open help and emergency options"
                        ) {
                            showingHelpModal = true
                        }
                        .clearAndSetSemantics {
                            role = Role.Button
                            contentDescription = "Need Help or Emergency Assistance"
                            onClick(label = "Open help and emergency options") {
                                showingHelpModal = true
                                true
                            }
                        },
                    contentAlignment = Alignment.CenterEnd
                ) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(CcLinen.copy(alpha = 0.60f))
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Help",
                            style = CareCircleTypography.ParentCallout,
                            color = CcInk.copy(alpha = 0.40f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Large circular primary check-in button
            CheckInCircleSection(
                isCheckedInToday = isCheckedInToday,
                checkedInAtMillis = currentCheckin?.checkedInAtMillis,
                onCheckIn = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onCheckIn(parentMemberId)
                }
            )

            Spacer(modifier = Modifier.height(36.dp))

            // Hairline divider
            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 24.dp),
                thickness = 1.dp,
                color = CcHairline
            )

            Spacer(modifier = Modifier.height(36.dp))

            // Today's Medications section
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Text(
                    text = "Today's Medications",
                    style = CareCircleTypography.ParentHeadline,
                    color = CcInk,
                    modifier = Modifier
                        .padding(horizontal = 24.dp)
                        .semantics { heading() }
                )

                if (state.medications.isEmpty()) {
                    Text(
                        text = "No scheduled medications today",
                        style = CareCircleTypography.ParentBody,
                        color = CcInk.copy(alpha = 0.60f),
                        modifier = Modifier.padding(horizontal = 24.dp)
                    )
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        state.medications.forEach { medication ->
                            MedicationRow(
                                medication = medication,
                                onToggle = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onToggleMedication(medication.id)
                                }
                            )
                        }
                    }
                }
            }

            // Generous bottom clearance so floating quick-switcher pills never overlap content
            Spacer(modifier = Modifier.height(104.dp))
        }
    }

    if (showingHelpModal) {
        ParentHelpModal(
            onDismiss = { showingHelpModal = false }
        )
    }
}

@Composable
private fun CheckInCircleSection(
    isCheckedInToday: Boolean,
    checkedInAtMillis: Long?,
    onCheckIn: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        animationSpec = spring(
            dampingRatio = 0.7f,
            stiffness = Spring.StiffnessMedium
        ),
        label = "checkInPressScale"
    )

    val circleFillColor by animateColorAsState(
        targetValue = if (isCheckedInToday) CcLinen else CcHearth,
        animationSpec = tween(durationMillis = 280),
        label = "checkInCircleFill"
    )

    val circleBorderColor by animateColorAsState(
        targetValue = if (isCheckedInToday) CcInk.copy(alpha = 0.15f) else Color.Transparent,
        animationSpec = tween(durationMillis = 280),
        label = "checkInCircleBorderColor"
    )

    val circleBorderWidth by animateDpAsState(
        targetValue = if (isCheckedInToday) 2.dp else 0.dp,
        animationSpec = tween(durationMillis = 280),
        label = "checkInCircleBorderWidth"
    )

    val formattedTime = checkedInAtMillis?.let { DateUtils.formatTime(it) }
    val accessibilityLabel = if (isCheckedInToday) {
        "You have already checked in today"
    } else {
        "I'm okay today. Tap to check in."
    }
    val accessibilityHint = if (isCheckedInToday) {
        "Reconfirm your status"
    } else {
        "Notifies your family that you are doing well today"
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(
            modifier = Modifier
                .size(240.dp)
                .graphicsLayer {
                    scaleX = pressScale
                    scaleY = pressScale
                }
                .clip(CircleShape)
                .background(circleFillColor, CircleShape)
                .then(
                    if (circleBorderWidth > 0.dp) {
                        Modifier.border(
                            width = circleBorderWidth,
                            color = circleBorderColor,
                            shape = CircleShape
                        )
                    } else {
                        Modifier
                    }
                )
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    role = Role.Button,
                    onClickLabel = accessibilityHint,
                    onClick = onCheckIn
                )
                .clearAndSetSemantics {
                    role = Role.Button
                    contentDescription = accessibilityLabel
                    if (isCheckedInToday && formattedTime != null) {
                        stateDescription = "Checked in at $formattedTime"
                    }
                    onClick(label = accessibilityHint) {
                        onCheckIn()
                        true
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            AnimatedContent(
                targetState = isCheckedInToday,
                transitionSpec = {
                    (fadeIn(tween(240)) + scaleIn(
                        initialScale = 0.92f,
                        animationSpec = spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMediumLow)
                    )) togetherWith fadeOut(tween(160))
                },
                label = "checkInCircleContent"
            ) { checkedIn ->
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (checkedIn) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = CcInk,
                            modifier = Modifier.size(44.dp)
                        )

                        Text(
                            text = "You're checked in",
                            style = CareCircleTypography.ParentHeadline,
                            color = CcInk,
                            textAlign = TextAlign.Center
                        )

                        if (formattedTime != null) {
                            Text(
                                text = formattedTime,
                                style = CareCircleTypography.ParentCallout,
                                color = CcInk.copy(alpha = 0.60f),
                                textAlign = TextAlign.Center
                            )
                        }
                    } else {
                        Text(
                            text = "I'm okay\ntoday.",
                            style = CareCircleTypography.ParentButton.copy(
                                lineHeight = (CareCircleTypography.ParentButton.fontSize.value + 4f).sp
                            ),
                            color = CcPaper,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        if (!isCheckedInToday) {
            Text(
                text = "Tap circle once to let family know you are okay",
                style = CareCircleTypography.ParentCallout,
                color = CcInk.copy(alpha = 0.65f),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 32.dp)
            )
        }
    }
}

@Composable
internal fun MedicationRow(
    medication: Medication,
    onToggle: () -> Unit
) {
    val isTaken = medication.isTakenToday

    val checkboxFill by animateColorAsState(
        targetValue = if (isTaken) CcHearth else CcPaper,
        animationSpec = tween(durationMillis = 200),
        label = "medCheckboxFill"
    )

    val checkboxBorderColor by animateColorAsState(
        targetValue = if (isTaken) Color.Transparent else CcInk.copy(alpha = 0.30f),
        animationSpec = tween(durationMillis = 200),
        label = "medCheckboxBorder"
    )

    val shape = RoundedCornerShape(16.dp)
    val checkboxShape = RoundedCornerShape(12.dp)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .clip(shape)
            .clickable(
                role = Role.Checkbox,
                onClickLabel = "Toggle medication status",
                onClick = onToggle
            )
            .clearAndSetSemantics {
                role = Role.Checkbox
                contentDescription = "${medication.name}, scheduled for ${medication.scheduledTime}"
                stateDescription = if (isTaken) "Taken" else "Not yet taken"
                onClick(label = "Toggle medication status") {
                    onToggle()
                    true
                }
            },
        shape = shape,
        color = CcLinen,
        border = BorderStroke(1.dp, CcHairline),
        shadowElevation = 0.dp,
        tonalElevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Large rounded checkbox
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(checkboxShape)
                    .background(checkboxFill, checkboxShape)
                    .border(
                        width = 2.dp,
                        color = checkboxBorderColor,
                        shape = checkboxShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isTaken) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = CcPaper,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = medication.name,
                    style = CareCircleTypography.ParentBody,
                    color = if (isTaken) CcInk.copy(alpha = 0.72f) else CcInk,
                    textDecoration = if (isTaken) TextDecoration.LineThrough else TextDecoration.None
                )

                Text(
                    text = medication.scheduledTime,
                    style = CareCircleTypography.ParentCallout,
                    color = CcInk.copy(alpha = 0.60f)
                )
            }
        }
    }
}
