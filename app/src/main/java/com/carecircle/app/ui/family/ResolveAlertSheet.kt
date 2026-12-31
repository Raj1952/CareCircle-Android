package com.carecircle.app.ui.family

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.carecircle.app.model.AlertResolution
import com.carecircle.app.model.CareAlert
import com.carecircle.app.ui.theme.CareCircleTypography
import com.carecircle.app.ui.theme.CcHairline
import com.carecircle.app.ui.theme.CcHearth
import com.carecircle.app.ui.theme.CcInk
import com.carecircle.app.ui.theme.CcLinen
import com.carecircle.app.ui.theme.CcPaper
import com.carecircle.app.ui.theme.CcWaiting

// One-tap resolution sheet for missed check-in alerts:
// Allows family child member to mark "Confirmed OK" or "False Alarm".
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResolveAlertSheet(
    alert: CareAlert,
    onResolve: (AlertResolution) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = CcPaper,
        contentColor = CcInk,
        tonalElevation = 0.dp,
        dragHandle = {
            BottomSheetDefaults.DragHandle(color = CcInk.copy(alpha = 0.2f))
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp)
                .padding(bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Header
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.VerifiedUser,
                    contentDescription = null,
                    tint = CcHearth,
                    modifier = Modifier.size(40.dp)
                )

                Text(
                    text = "Resolve Missed Check-In",
                    style = CareCircleTypography.FamilyHeadingMedium,
                    color = CcInk,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "Please confirm that you have checked in with your parent and choose how to resolve this alert.",
                    style = CareCircleTypography.FamilyBody,
                    color = CcInk.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center
                )
            }

            // Resolution Options
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                ResolutionOptionCard(
                    title = "Confirmed OK",
                    description = "Spoke with parent; they are safe and confirmed doing well.",
                    icon = Icons.Rounded.CheckCircle,
                    iconTint = CcHearth,
                    onClick = { onResolve(AlertResolution.CONFIRMED_OK) }
                )

                ResolutionOptionCard(
                    title = "False Alarm",
                    description = "Parent was busy, traveling, or check-in was delayed.",
                    icon = Icons.Rounded.History,
                    iconTint = CcWaiting,
                    onClick = { onResolve(AlertResolution.FALSE_ALARM) }
                )
            }

            // Cancel Action
            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
            ) {
                Text(
                    text = "Cancel",
                    style = CareCircleTypography.FamilyBody,
                    color = CcInk
                )
            }
        }
    }
}

@Composable
private fun ResolutionOptionCard(
    title: String,
    description: String,
    icon: ImageVector,
    iconTint: Color,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(CcLinen)
            .border(width = 1.dp, color = CcHairline, shape = shape)
            .clickable(onClick = onClick)
            .padding(18.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = title,
                style = CareCircleTypography.FamilyBodyBold,
                color = CcInk
            )
            Text(
                text = description,
                style = CareCircleTypography.FamilyCaption,
                color = CcInk.copy(alpha = 0.6f)
            )
        }
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(24.dp)
        )
    }
}
