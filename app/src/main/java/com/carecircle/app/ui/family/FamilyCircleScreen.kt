package com.carecircle.app.ui.family

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.carecircle.app.model.CareCircleUiState
import com.carecircle.app.model.FamilyMember
import com.carecircle.app.model.MemberRole
import com.carecircle.app.ui.theme.CareCircleTypography
import com.carecircle.app.ui.theme.CcHairline
import com.carecircle.app.ui.theme.CcHearth
import com.carecircle.app.ui.theme.CcInk
import com.carecircle.app.ui.theme.CcLinen
import com.carecircle.app.ui.theme.CcPaper
import com.carecircle.app.ui.theme.paperBackground

/**
 * Screen 2b: Private family circle directory with roles and phone invite sheet.
 * Mirrors iOS FamilyCircleView.swift 1:1.
 */
@Composable
fun FamilyCircleScreen(
    state: CareCircleUiState,
    onInviteMember: (displayName: String, phoneNumber: String, role: MemberRole) -> Unit
) {
    var showInviteSheet by remember { mutableStateOf(false) }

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
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Header
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = state.currentFamily.name,
                        style = CareCircleTypography.FamilyHeadingLarge,
                        color = CcInk
                    )
                    Text(
                        text = "Private family coordination circle",
                        style = CareCircleTypography.FamilyCaption,
                        color = CcInk.copy(alpha = 0.6f)
                    )
                }
            }

            // Section Title
            item {
                Text(
                    text = "Circle Members (${state.members.size})",
                    style = CareCircleTypography.FamilyHeadingMedium,
                    color = CcInk
                )
            }

            // Member Cards
            items(
                items = state.members,
                key = { it.id }
            ) { member ->
                MemberCard(member = member)
            }

            // Invite Affordance
            item {
                Button(
                    onClick = { showInviteSheet = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp)
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CcInk,
                        contentColor = CcPaper
                    ),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 0.dp,
                        pressedElevation = 0.dp,
                        focusedElevation = 0.dp,
                        hoveredElevation = 0.dp,
                        disabledElevation = 0.dp
                    )
                ) {
                    Icon(
                        imageVector = Icons.Outlined.PersonAdd,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Invite Member by Phone",
                        style = CareCircleTypography.FamilyBodyBold,
                        color = CcPaper
                    )
                }
            }
        }
    }

    if (showInviteSheet) {
        InviteMemberSheet(
            onDismiss = { showInviteSheet = false },
            onSendInvite = { displayName, phoneNumber, role ->
                onInviteMember(displayName, phoneNumber, role)
                showInviteSheet = false
            }
        )
    }
}

@Composable
private fun MemberCard(member: FamilyMember) {
    val isParent = member.role == MemberRole.PARENT
    val avatarBackground = if (isParent) CcHearth.copy(alpha = 0.15f) else CcPaper
    val avatarContentColor = if (isParent) CcHearth else CcInk
    val badgeBackground = if (isParent) CcHearth.copy(alpha = 0.12f) else CcInk.copy(alpha = 0.06f)
    val badgeContentColor = if (isParent) CcHearth else CcInk
    val initial = member.displayName.trim().take(1).uppercase().ifEmpty { "?" }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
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
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(avatarBackground)
                    .then(
                        if (!isParent) Modifier.border(1.dp, CcHairline, CircleShape)
                        else Modifier
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = initial,
                    style = CareCircleTypography.FamilyHeadingMedium,
                    color = avatarContentColor
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = member.displayName,
                    style = CareCircleTypography.FamilyBodyBold,
                    color = CcInk
                )
                Text(
                    text = member.phoneNumber,
                    style = CareCircleTypography.familyNumeral(13f),
                    color = CcInk.copy(alpha = 0.55f)
                )
            }

            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(badgeBackground)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = if (isParent) "Parent" else "Child",
                    style = CareCircleTypography.FamilyCaption,
                    color = badgeContentColor
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun InviteMemberSheet(
    onDismiss: () -> Unit,
    onSendInvite: (displayName: String, phoneNumber: String, role: MemberRole) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf(MemberRole.PARENT) }

    val canSubmit = name.isNotBlank() && phone.isNotBlank()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CcPaper,
        contentColor = CcInk,
        tonalElevation = 0.dp,
        scrimColor = CcInk.copy(alpha = 0.35f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(bottom = 24.dp)
        ) {
            // Top Action Bar mirroring iOS sheet toolbar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                TextButton(onClick = onDismiss) {
                    Text(
                        text = "Cancel",
                        style = CareCircleTypography.FamilyBody,
                        color = CcInk
                    )
                }
                Text(
                    text = "Invite to Circle",
                    style = CareCircleTypography.FamilyHeadingSmall,
                    color = CcInk
                )
                TextButton(
                    onClick = {
                        if (canSubmit) {
                            onSendInvite(name.trim(), phone.trim(), selectedRole)
                        }
                    },
                    enabled = canSubmit
                ) {
                    Text(
                        text = "Send Invite",
                        style = CareCircleTypography.FamilyBodyBold,
                        color = if (canSubmit) CcHearth else CcInk.copy(alpha = 0.3f)
                    )
                }
            }

            HorizontalDivider(thickness = 1.dp, color = CcHairline)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "MEMBER DETAILS",
                    style = CareCircleTypography.FamilyCaption,
                    color = CcInk.copy(alpha = 0.6f)
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text(
                            text = "Full Name (e.g. Grandma Rose)",
                            style = CareCircleTypography.FamilyBody,
                            color = CcInk.copy(alpha = 0.4f)
                        )
                    },
                    textStyle = CareCircleTypography.FamilyBody.copy(color = CcInk),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Next
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = CcLinen,
                        unfocusedContainerColor = CcLinen,
                        focusedBorderColor = CcHearth,
                        unfocusedBorderColor = CcHairline,
                        cursorColor = CcHearth
                    )
                )

                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text(
                            text = "Phone Number (e.g. +1 555 123 4567)",
                            style = CareCircleTypography.FamilyBody,
                            color = CcInk.copy(alpha = 0.4f)
                        )
                    },
                    textStyle = CareCircleTypography.familyNumeral(15f).copy(color = CcInk),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Phone,
                        imeAction = ImeAction.Done
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = CcLinen,
                        unfocusedContainerColor = CcLinen,
                        focusedBorderColor = CcHearth,
                        unfocusedBorderColor = CcHairline,
                        cursorColor = CcHearth
                    )
                )

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Role",
                        style = CareCircleTypography.FamilyCaption,
                        color = CcInk.copy(alpha = 0.6f)
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(CcLinen)
                            .border(1.dp, CcHairline, RoundedCornerShape(12.dp))
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        RoleSegmentButton(
                            label = "Parent",
                            selected = selectedRole == MemberRole.PARENT,
                            onClick = { selectedRole = MemberRole.PARENT },
                            modifier = Modifier.weight(1f)
                        )
                        RoleSegmentButton(
                            label = "Child / Caregiver",
                            selected = selectedRole == MemberRole.CHILD,
                            onClick = { selectedRole = MemberRole.CHILD },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RoleSegmentButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(9.dp))
            .background(if (selected) CcPaper else Color.Transparent)
            .then(
                if (selected) Modifier.border(1.dp, CcHairline, RoundedCornerShape(9.dp))
                else Modifier
            )
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = CareCircleTypography.FamilyBody.copy(
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
            ),
            color = if (selected) CcHearth else CcInk.copy(alpha = 0.65f)
        )
    }
}
