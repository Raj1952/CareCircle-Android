package com.carecircle.app.ui.family

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.HourglassEmpty
import androidx.compose.material.icons.rounded.PriorityHigh
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.carecircle.app.model.CheckinStatus
import com.carecircle.app.model.DailyCheckin
import com.carecircle.app.model.FamilyMember
import com.carecircle.app.ui.theme.CareCircleTypography
import com.carecircle.app.ui.theme.CcAlert
import com.carecircle.app.ui.theme.CcHairline
import com.carecircle.app.ui.theme.CcHearth
import com.carecircle.app.ui.theme.CcInk
import com.carecircle.app.ui.theme.CcPaper
import com.carecircle.app.ui.theme.CcWaiting
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// Signature visual element on the Family Dashboard ("Seats at the Table").
// Represents parents seated around a shared family table:
// - Empty outline: No check-in yet (NONE)
// - Filled hearth: Checked in today (OK)
// - Gold: In grace period after missed check-in (WAITING)
// - Red: Confirmed missed past grace window (MISSED)
@Composable
fun RadialStatusCircles(
    parents: List<FamilyMember>,
    checkins: Map<String, DailyCheckin>,
    onSelectParent: (FamilyMember) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .padding(vertical = 16.dp)
            .size(320.dp),
        contentAlignment = Alignment.Center
    ) {
        // "The Table" — Subtle circular outline representing the hearth/table
        Box(
            modifier = Modifier
                .size(210.dp)
                .border(width = 1.5.dp, color = CcHairline, shape = CircleShape)
        )

        // Table Center Label: Calm, subtle family marker
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "Family Table",
                style = CareCircleTypography.FamilyHeadingSmall,
                color = CcInk.copy(alpha = 0.40f)
            )
            Text(
                text = "${parents.size} ${if (parents.size == 1) "seat" else "seats"}",
                style = CareCircleTypography.FamilyCaption,
                color = CcInk.copy(alpha = 0.35f)
            )
        }

        // Radial placement of parent seats
        if (parents.isEmpty()) {
            Text(
                text = "No parents linked yet",
                style = CareCircleTypography.FamilyCaption,
                color = CcInk.copy(alpha = 0.5f),
                modifier = Modifier.offset(y = 56.dp)
            )
        } else {
            val radiusDp = 105.0
            parents.forEachIndexed { index, parent ->
                val angle = angleForIndex(index = index, total = parents.size)
                val offsetX = (radiusDp * cos(angle)).dp
                val offsetY = (radiusDp * sin(angle)).dp
                val status = checkins[parent.id]?.status ?: CheckinStatus.NONE

                ParentSeat(
                    parent = parent,
                    status = status,
                    onClick = { onSelectParent(parent) },
                    modifier = Modifier.offset(x = offsetX, y = offsetY)
                )
            }
        }
    }
}

private fun angleForIndex(index: Int, total: Int): Double {
    if (total == 1) return -PI / 2.0 // Top
    if (total == 2) {
        return if (index == 0) -PI / 2.0 else PI / 2.0 // Top & Bottom
    }
    val step = (2.0 * PI) / total.toDouble()
    return -PI / 2.0 + step * index.toDouble()
}

@Composable
private fun ParentSeat(
    parent: FamilyMember,
    status: CheckinStatus,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val targetFillColor = when (status) {
        CheckinStatus.OK -> CcHearth
        CheckinStatus.WAITING -> CcWaiting
        CheckinStatus.MISSED -> CcAlert
        CheckinStatus.NONE -> CcPaper
    }
    val targetStrokeColor = when (status) {
        CheckinStatus.NONE -> CcInk.copy(alpha = 0.35f)
        else -> Color.Transparent
    }
    val statusDescription = when (status) {
        CheckinStatus.OK -> "Checked in today"
        CheckinStatus.WAITING -> "In grace period after cutoff"
        CheckinStatus.MISSED -> "Missed check-in alert"
        CheckinStatus.NONE -> "No check-in yet today"
    }

    val fillColor by animateColorAsState(
        targetValue = targetFillColor,
        animationSpec = tween(durationMillis = 260),
        label = "seat_fill_color"
    )
    val strokeColor by animateColorAsState(
        targetValue = targetStrokeColor,
        animationSpec = tween(durationMillis = 260),
        label = "seat_stroke_color"
    )
    val interactionSource = remember { MutableInteractionSource() }

    // Use Box so the 68.dp circle center sits precisely on the 105.dp table ring,
    // with the name label positioned cleanly underneath it.
    Box(
        modifier = modifier
            .semantics(mergeDescendants = true) {
                contentDescription = "${parent.displayName}: $statusDescription"
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(68.dp)
                .clip(CircleShape)
                .background(fillColor)
                .then(
                    if (status == CheckinStatus.NONE) {
                        Modifier.border(width = 2.5.dp, color = strokeColor, shape = CircleShape)
                    } else {
                        Modifier
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            when (status) {
                CheckinStatus.OK -> {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = CcPaper,
                        modifier = Modifier.size(24.dp)
                    )
                }

                CheckinStatus.WAITING -> {
                    Icon(
                        imageVector = Icons.Rounded.HourglassEmpty,
                        contentDescription = null,
                        tint = CcInk,
                        modifier = Modifier.size(22.dp)
                    )
                }

                CheckinStatus.MISSED -> {
                    Icon(
                        imageVector = Icons.Rounded.PriorityHigh,
                        contentDescription = null,
                        tint = CcPaper,
                        modifier = Modifier.size(26.dp)
                    )
                }

                CheckinStatus.NONE -> {
                    Text(
                        text = parent.displayName.take(1).uppercase(),
                        style = CareCircleTypography.FamilyHeadingMedium,
                        color = CcInk.copy(alpha = 0.7f)
                    )
                }
            }
        }

        Text(
            text = parent.displayName,
            style = CareCircleTypography.FamilyCaption,
            color = CcInk,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .offset(y = 49.dp)
                .width(80.dp)
        )
    }
}
