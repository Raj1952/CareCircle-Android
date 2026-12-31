package com.carecircle.app.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.MedicalServices
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.PeopleOutline
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.carecircle.app.data.CareCircleRepository
import com.carecircle.app.model.AppShellMode
import com.carecircle.app.model.CareCircleUiState
import com.carecircle.app.model.MemberRole
import com.carecircle.app.ui.auth.AuthFlowCoordinator
import com.carecircle.app.ui.family.AlertsHistoryScreen
import com.carecircle.app.ui.family.CareScheduleScreen
import com.carecircle.app.ui.family.FamilyCircleScreen
import com.carecircle.app.ui.family.FamilyDashboardScreen
import com.carecircle.app.ui.family.HealthLogScreen
import com.carecircle.app.ui.parent.ParentHomeScreen
import com.carecircle.app.ui.theme.CcHairline
import com.carecircle.app.ui.theme.CcHearth
import com.carecircle.app.ui.theme.CcInk
import com.carecircle.app.ui.theme.CcLinen
import com.carecircle.app.ui.theme.CcPaper
import com.carecircle.app.ui.theme.paperBackground

private data class FamilyTabItem(
    val label: String,
    val icon: ImageVector
)

private val familyTabs = listOf(
    FamilyTabItem(label = "Dashboard", icon = Icons.Outlined.GridView),
    FamilyTabItem(label = "Circle", icon = Icons.Outlined.PeopleOutline),
    FamilyTabItem(label = "Schedule", icon = Icons.Outlined.CalendarToday),
    FamilyTabItem(label = "Health Log", icon = Icons.Outlined.MedicalServices),
    FamilyTabItem(label = "Alerts", icon = Icons.Outlined.NotificationsActive)
)

@Composable
fun RootScreen(repository: CareCircleRepository) {
    val state by repository.state.collectAsState()
    var currentShell by rememberSaveable { mutableStateOf(AppShellMode.FAMILY) }
    var showingAuthFlow by rememberSaveable { mutableStateOf(false) }
    val haptic = LocalHapticFeedback.current

    val isInAuthOverlay = !state.isAuthenticated || showingAuthFlow
    val activeParentMemberId = state.members
        .firstOrNull { it.userId == state.currentUserId && it.role == MemberRole.PARENT }?.id
        ?: state.members.firstOrNull { it.role == MemberRole.PARENT }?.id
        ?: "member_parent_arthur"

    Box(
        modifier = Modifier
            .fillMaxSize()
            .paperBackground()
    ) {
        // Shell container
        AnimatedContent(
            targetState = if (isInAuthOverlay) "auth" else currentShell.name,
            transitionSpec = {
                fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(180))
            },
            label = "root_shell_transition"
        ) { target ->
            when (target) {
                "auth" -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .statusBarsPadding()
                            .navigationBarsPadding()
                    ) {
                        AuthFlowCoordinator(
                            onAuthComplete = { role, displayName, phoneNumber, familyName ->
                                repository.completeAuth(
                                    displayName = displayName,
                                    phoneNumber = phoneNumber,
                                    role = role,
                                    familyName = familyName
                                )
                                showingAuthFlow = false
                                currentShell = if (role == MemberRole.PARENT) {
                                    AppShellMode.PARENT
                                } else {
                                    AppShellMode.FAMILY
                                }
                            }
                        )
                    }
                }

                AppShellMode.PARENT.name -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .statusBarsPadding()
                            .navigationBarsPadding()
                    ) {
                        ParentHomeScreen(
                            state = state,
                            onCheckIn = { memberId -> repository.recordParentCheckin(memberId) },
                            onToggleMedication = { medId -> repository.toggleMedicationTaken(medId) },
                            parentMemberId = activeParentMemberId
                        )
                    }
                }

                else -> {
                    FamilyShellScaffold(
                        state = state,
                        repository = repository
                    )
                }
            }
        }

        // Floating Quick-Switcher Pills (for Simulator, Previews & Demo Testing)
        val isFamilyShellVisible = !isInAuthOverlay && currentShell == AppShellMode.FAMILY
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = if (isFamilyShellVisible) 92.dp else 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (!state.isAuthenticated && !showingAuthFlow) {
                QuickSwitcherPill(
                    icon = Icons.Rounded.PlayCircle,
                    label = "Skip to Demo",
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        repository.setAuthenticated(true)
                        currentShell = AppShellMode.FAMILY
                    }
                )
            } else {
                QuickSwitcherPill(
                    icon = if (showingAuthFlow) {
                        Icons.Outlined.VerifiedUser
                    } else {
                        Icons.Outlined.Badge
                    },
                    label = if (showingAuthFlow) "Exit Auth" else "Test Auth Flow",
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        if (!state.isAuthenticated) {
                            repository.setAuthenticated(true)
                            showingAuthFlow = false
                        } else {
                            showingAuthFlow = !showingAuthFlow
                        }
                    }
                )

                if (!showingAuthFlow) {
                    QuickSwitcherPill(
                        icon = Icons.Rounded.SwapHoriz,
                        label = if (currentShell == AppShellMode.PARENT) {
                            "Family Dashboard"
                        } else {
                            "Parent Mode"
                        },
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            currentShell = if (currentShell == AppShellMode.PARENT) {
                                AppShellMode.FAMILY
                            } else {
                                AppShellMode.PARENT
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickSwitcherPill(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(CcLinen)
            .border(width = 1.dp, color = CcHairline, shape = CircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = CcInk,
            modifier = Modifier.size(13.dp)
        )
        Text(
            text = label,
            color = CcInk,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            fontFamily = FontFamily.SansSerif,
            maxLines = 1
        )
    }
}

@Composable
private fun FamilyShellScaffold(
    state: CareCircleUiState,
    repository: CareCircleRepository
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = CcPaper,
        contentColor = CcInk,
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CcPaper)
            ) {
                HorizontalDivider(
                    thickness = 1.dp,
                    color = CcHairline
                )
                NavigationBar(
                    containerColor = CcPaper,
                    contentColor = CcInk,
                    tonalElevation = 0.dp
                ) {
                    familyTabs.forEachIndexed { index, tab ->
                        val selected = selectedTab == index
                        NavigationBarItem(
                            selected = selected,
                            onClick = { selectedTab = index },
                            icon = {
                                Icon(
                                    imageVector = tab.icon,
                                    contentDescription = tab.label
                                )
                            },
                            label = {
                                Text(
                                    text = tab.label,
                                    fontSize = 11.sp,
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = CcHearth,
                                selectedTextColor = CcHearth,
                                indicatorColor = CcHearth.copy(alpha = 0.14f),
                                unselectedIconColor = CcInk.copy(alpha = 0.55f),
                                unselectedTextColor = CcInk.copy(alpha = 0.55f)
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(CcPaper)
        ) {
            AnimatedContent(
                targetState = selectedTab,
                transitionSpec = {
                    fadeIn(
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow)
                    ) togetherWith fadeOut(
                        animationSpec = tween(140)
                    )
                },
                label = "family_tab_transition"
            ) { tab ->
                when (tab) {
                    0 -> FamilyDashboardScreen(
                        state = state,
                        onSimulateGrace = { memberId ->
                            repository.simulateGracePeriodTrigger(memberId)
                        },
                        onSimulateMissed = { memberId ->
                            repository.simulateMissedAlertTrigger(memberId)
                        },
                        onCheckIn = { memberId ->
                            repository.recordParentCheckin(memberId)
                        },
                        onResolveAlert = { alertId, resolution ->
                            repository.resolveAlert(alertId, resolution)
                        }
                    )

                    1 -> FamilyCircleScreen(
                        state = state,
                        onInviteMember = { displayName, phoneNumber, role ->
                            repository.inviteMember(
                                displayName = displayName,
                                phoneNumber = phoneNumber,
                                role = role
                            )
                        }
                    )

                    2 -> CareScheduleScreen(
                        state = state,
                        onAddEntry = { familyMemberId, dayOfWeek, notes ->
                            repository.addCareScheduleEntry(
                                familyMemberId = familyMemberId,
                                dayOfWeek = dayOfWeek,
                                notes = notes
                            )
                        }
                    )

                    3 -> HealthLogScreen(
                        state = state,
                        onAddRecord = { familyMemberId, doctorName, visitDateMillis, followUpDateMillis, tags, photoUri ->
                            repository.addHealthRecord(
                                familyMemberId = familyMemberId,
                                doctorName = doctorName,
                                visitDateMillis = visitDateMillis,
                                followUpDateMillis = followUpDateMillis,
                                tags = tags,
                                photoUri = photoUri
                            )
                        }
                    )

                    else -> AlertsHistoryScreen(state = state)
                }
            }
        }
    }
}
