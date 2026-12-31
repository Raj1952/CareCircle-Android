package com.carecircle.app.ui.family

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.carecircle.app.data.DateUtils
import com.carecircle.app.model.AlertResolution
import com.carecircle.app.model.CareAlert
import com.carecircle.app.model.CareCircleUiState
import com.carecircle.app.model.MemberRole
import com.carecircle.app.ui.theme.CareCircleTypography
import com.carecircle.app.ui.theme.CcAlert
import com.carecircle.app.ui.theme.CcHairline
import com.carecircle.app.ui.theme.CcHearth
import com.carecircle.app.ui.theme.CcInk
import com.carecircle.app.ui.theme.CcLinen
import com.carecircle.app.ui.theme.CcPaper
import com.carecircle.app.ui.theme.CcWaiting
import com.carecircle.app.ui.theme.paperBackground

// Family Dashboard Home Screen:
// 1. Signature radial status circles ("Seats at the Table")
// 2. Active alert card with one-tap resolution flow
// 3. Today's medication checklist (read-only from family side)
// 4. This week's care schedule summary
// 5. Test/simulation controls for full loop verification
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FamilyDashboardScreen(
    state: CareCircleUiState,
    onSimulateGrace: (String) -> Unit,
    onSimulateMissed: (String) -> Unit,
    onCheckIn: (String) -> Unit,
    onResolveAlert: (String, AlertResolution) -> Unit
) {
    val parentMembers = remember(state.members) {
        state.members.filter { it.role == MemberRole.PARENT }
    }
    val unresolvedAlerts = remember(state.alerts) {
        state.alerts.filter { !it.isResolved }
    }
    var resolvingAlert by remember { mutableStateOf<CareAlert?>(null) }
    val haptic = LocalHapticFeedback.current
    val todayHeader = remember { DateUtils.formatShortDateHeader(System.currentTimeMillis()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .paperBackground()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(28.dp)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(top = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = state.currentFamily.name,
                    style = CareCircleTypography.FamilyHeadingLarge,
                    color = CcInk
                )
                Text(
                    text = "Today's Family Circle",
                    style = CareCircleTypography.FamilyCaption,
                    color = CcInk.copy(alpha = 0.6f)
                )
            }

            Text(
                text = todayHeader,
                style = CareCircleTypography.familyNumeral(13f),
                color = CcInk,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(CcLinen)
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            )
        }

        // Active Alert Banner (if any parent missed check-in)
        val activeAlert = unresolvedAlerts.firstOrNull()
        if (activeAlert != null) {
            val parentName = state.members
                .firstOrNull { it.id == activeAlert.familyMemberId }
                ?.displayName ?: "A family member"

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(CcAlert)
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Warning,
                        contentDescription = null,
                        tint = CcPaper,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Missed Check-In Alert",
                        style = CareCircleTypography.FamilyBodyBold,
                        color = CcPaper,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = activeAlert.date,
                        style = CareCircleTypography.familyNumeral(12f),
                        color = CcPaper.copy(alpha = 0.8f)
                    )
                }

                Text(
                    text = "$parentName has not checked in today. Grace window elapsed.",
                    style = CareCircleTypography.FamilyBody,
                    color = CcPaper.copy(alpha = 0.95f)
                )

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(CcPaper)
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            resolvingAlert = activeAlert
                        }
                        .heightIn(min = 44.dp)
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Resolve Alert",
                        style = CareCircleTypography.FamilyBodyBold,
                        color = CcAlert
                    )
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = CcAlert,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // Signature Radial Status Circles + Status Legend
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            RadialStatusCircles(
                parents = parentMembers,
                checkins = state.parentCheckins,
                onSelectParent = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }
            )

            FlowRow(
                modifier = Modifier.padding(horizontal = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                LegendItem(
                    color = CcPaper,
                    strokeColor = CcInk.copy(alpha = 0.4f),
                    label = "Waiting"
                )
                LegendItem(color = CcHearth, label = "Checked In")
                LegendItem(color = CcWaiting, label = "Grace Window")
                LegendItem(color = CcAlert, label = "Missed")
            }
        }

        HorizontalDivider(
            modifier = Modifier.padding(horizontal = 24.dp),
            thickness = 1.dp,
            color = CcHairline
        )

        // Today's Medication Checklist (Read-only from Family side)
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Medications Checklist",
                    style = CareCircleTypography.FamilyHeadingMedium,
                    color = CcInk
                )
                Text(
                    text = "Read-only",
                    style = CareCircleTypography.FamilyCaption,
                    color = CcInk.copy(alpha = 0.45f)
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                state.medications.forEach { med ->
                    val isTaken = med.isTakenToday
                    val cardShape = RoundedCornerShape(12.dp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(cardShape)
                            .background(CcLinen)
                            .border(width = 1.dp, color = CcHairline, shape = cardShape)
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(if (isTaken) CcHearth else CcPaper)
                                .then(
                                    if (!isTaken) {
                                        Modifier.border(
                                            width = 1.5.dp,
                                            color = CcInk.copy(alpha = 0.3f),
                                            shape = CircleShape
                                        )
                                    } else {
                                        Modifier
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isTaken) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = CcPaper,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = med.name,
                                style = CareCircleTypography.FamilyBody,
                                color = CcInk
                            )
                            Text(
                                text = med.scheduledTime,
                                style = CareCircleTypography.familyNumeral(12f),
                                color = CcInk.copy(alpha = 0.55f)
                            )
                        }

                        Text(
                            text = if (isTaken) "Taken" else "Pending",
                            style = CareCircleTypography.FamilyCaption,
                            color = if (isTaken) CcHearth else CcInk.copy(alpha = 0.4f)
                        )
                    }
                }
            }
        }

        HorizontalDivider(
            modifier = Modifier.padding(horizontal = 24.dp),
            thickness = 1.dp,
            color = CcHairline
        )

        // This Week's Care Schedule
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "This Week's Care Schedule",
                style = CareCircleTypography.FamilyHeadingMedium,
                color = CcInk,
                modifier = Modifier.padding(horizontal = 24.dp)
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                state.careSchedule.forEach { entry ->
                    val cardShape = RoundedCornerShape(12.dp)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(cardShape)
                            .background(CcLinen)
                            .border(width = 1.dp, color = CcHairline, shape = cardShape)
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = entry.dayName,
                            style = CareCircleTypography.FamilyBodyBold,
                            color = CcInk
                        )
                        Text(
                            text = entry.notes,
                            style = CareCircleTypography.FamilyBody,
                            color = CcInk.copy(alpha = 0.75f)
                        )
                    }
                }
            }
        }

        // Live Backend Loop Simulator (checkin -> grace -> missed -> resolve)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Live Backend Loop Simulator",
                style = CareCircleTypography.FamilyHeadingSmall,
                color = CcInk.copy(alpha = 0.6f),
                modifier = Modifier.padding(horizontal = 24.dp)
            )

            FlowRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SimulatorPill(
                    label = "Simulate Grace",
                    containerColor = CcWaiting.copy(alpha = 0.25f),
                    contentColor = CcInk,
                    onClick = {
                        parentMembers.firstOrNull()?.let { parent ->
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSimulateGrace(parent.id)
                        }
                    }
                )
                SimulatorPill(
                    label = "Simulate Missed",
                    containerColor = CcAlert.copy(alpha = 0.15f),
                    contentColor = CcAlert,
                    onClick = {
                        parentMembers.firstOrNull()?.let { parent ->
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSimulateMissed(parent.id)
                        }
                    }
                )
                SimulatorPill(
                    label = "Check In",
                    containerColor = CcHearth.copy(alpha = 0.15f),
                    contentColor = CcHearth,
                    onClick = {
                        parentMembers.firstOrNull()?.let { parent ->
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onCheckIn(parent.id)
                        }
                    }
                )
            }
        }

        // Generous bottom spacing so floating quick-switcher pills never cover buttons
        Spacer(modifier = Modifier.height(96.dp))
    }

    val alertToResolve = resolvingAlert
    if (alertToResolve != null) {
        ResolveAlertSheet(
            alert = alertToResolve,
            onResolve = { resolution ->
                onResolveAlert(alertToResolve.id, resolution)
                resolvingAlert = null
            },
            onDismiss = { resolvingAlert = null }
        )
    }
}

@Composable
private fun LegendItem(
    color: Color,
    label: String,
    strokeColor: Color? = null
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
                .then(
                    if (strokeColor != null) {
                        Modifier.border(width = 1.dp, color = strokeColor, shape = CircleShape)
                    } else {
                        Modifier
                    }
                )
        )
        Text(
            text = label,
            style = CareCircleTypography.FamilyCaption,
            color = CcInk.copy(alpha = 0.6f)
        )
    }
}

@Composable
private fun SimulatorPill(
    label: String,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit
) {
    Text(
        text = label,
        style = CareCircleTypography.FamilyCaption.copy(
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp
        ),
        color = contentColor,
        modifier = Modifier
            .clip(CircleShape)
            .background(containerColor)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 9.dp)
    )
}
