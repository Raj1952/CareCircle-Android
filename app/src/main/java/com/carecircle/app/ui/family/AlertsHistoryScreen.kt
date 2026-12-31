package com.carecircle.app.ui.family

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.carecircle.app.data.DateUtils
import com.carecircle.app.model.AlertResolution
import com.carecircle.app.model.CareAlert
import com.carecircle.app.model.CareCircleUiState
import com.carecircle.app.model.FamilyMember
import com.carecircle.app.ui.theme.CareCircleTypography
import com.carecircle.app.ui.theme.CcAlert
import com.carecircle.app.ui.theme.CcHairline
import com.carecircle.app.ui.theme.CcHearth
import com.carecircle.app.ui.theme.CcInk
import com.carecircle.app.ui.theme.CcLinen
import com.carecircle.app.ui.theme.CcWaiting
import com.carecircle.app.ui.theme.paperBackground

/**
 * Screen 2e: Audit trail of past missed check-in incidents and their resolutions.
 * Mirrors iOS AlertsHistoryView.swift 1:1.
 */
@Composable
fun AlertsHistoryScreen(state: CareCircleUiState) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .paperBackground()
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 24.dp,
                end = 24.dp,
                top = 16.dp,
                bottom = 96.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Alerts & Check-in History",
                        style = CareCircleTypography.FamilyHeadingLarge,
                        color = CcInk
                    )
                    Text(
                        text = "Audit trail of missed check-in events and resolutions",
                        style = CareCircleTypography.FamilyCaption,
                        color = CcInk.copy(alpha = 0.6f)
                    )
                }
            }

            if (state.alerts.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 32.dp, start = 16.dp, end = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.VerifiedUser,
                            contentDescription = null,
                            tint = CcHearth.copy(alpha = 0.5f),
                            modifier = Modifier.size(40.dp)
                        )
                        Text(
                            text = "No Alert Incidents Recorded",
                            style = CareCircleTypography.FamilyHeadingMedium,
                            color = CcInk,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "All daily check-ins have completed smoothly without confirmed missed alerts.",
                            style = CareCircleTypography.FamilyBody,
                            color = CcInk.copy(alpha = 0.6f),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                items(
                    items = state.alerts,
                    key = { it.id }
                ) { alert ->
                    AlertHistoryCard(
                        alert = alert,
                        members = state.members
                    )
                }
            }
        }
    }
}

@Composable
private fun AlertHistoryCard(
    alert: CareAlert,
    members: List<FamilyMember>
) {
    val parent = members.firstOrNull {
        it.id == alert.familyMemberId || it.userId == alert.familyMemberId
    }
    val resolver = alert.resolvedBy?.let { resolverId ->
        members.firstOrNull { it.id == resolverId || it.userId == resolverId }
    }

    val (badgeLabel, badgeTint) = when (alert.resolution) {
        AlertResolution.CONFIRMED_OK -> AlertResolution.CONFIRMED_OK.displayTitle to CcHearth
        AlertResolution.FALSE_ALARM -> AlertResolution.FALSE_ALARM.displayTitle to CcWaiting
        null -> "Unresolved" to CcAlert
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = CcLinen,
        border = BorderStroke(1.dp, CcHairline),
        shadowElevation = 0.dp,
        tonalElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = parent?.displayName ?: "Parent Member",
                        style = CareCircleTypography.FamilyBodyBold,
                        color = CcInk
                    )
                    Text(
                        text = "Date: ${alert.date}",
                        style = CareCircleTypography.familyNumeral(13f),
                        color = CcInk.copy(alpha = 0.6f)
                    )
                }

                Box(
                    modifier = Modifier
                        .padding(start = 8.dp)
                        .clip(CircleShape)
                        .background(badgeTint.copy(alpha = 0.12f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = badgeLabel,
                        style = CareCircleTypography.FamilyCaption,
                        color = badgeTint
                    )
                }
            }

            HorizontalDivider(thickness = 1.dp, color = CcHairline)

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Triggered:",
                        style = CareCircleTypography.FamilyCaption,
                        color = CcInk.copy(alpha = 0.55f)
                    )
                    Text(
                        text = DateUtils.formatShortDateTime(alert.triggeredAtMillis),
                        style = CareCircleTypography.familyNumeral(12f),
                        color = CcInk
                    )
                }

                val resolvedAtMillis = alert.resolvedAtMillis
                if (resolvedAtMillis != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Resolved:",
                            style = CareCircleTypography.FamilyCaption,
                            color = CcInk.copy(alpha = 0.55f)
                        )
                        Text(
                            text = DateUtils.formatShortDateTime(resolvedAtMillis),
                            style = CareCircleTypography.familyNumeral(12f),
                            color = CcInk
                        )
                        val resolverName = resolver?.displayName
                        if (resolverName != null) {
                            Text(
                                text = "by $resolverName",
                                style = CareCircleTypography.FamilyCaption,
                                color = CcInk.copy(alpha = 0.75f)
                            )
                        }
                    }
                }
            }
        }
    }
}
