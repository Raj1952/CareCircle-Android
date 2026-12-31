package com.carecircle.app.ui.family

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.carecircle.app.model.CareCircleUiState
import com.carecircle.app.model.CareScheduleEntry
import com.carecircle.app.model.FamilyMember
import com.carecircle.app.ui.theme.CareCircleTypography
import com.carecircle.app.ui.theme.CcHairline
import com.carecircle.app.ui.theme.CcHearth
import com.carecircle.app.ui.theme.CcInk
import com.carecircle.app.ui.theme.CcLinen
import com.carecircle.app.ui.theme.CcPaper
import com.carecircle.app.ui.theme.paperBackground

private val WEEK_DAYS: List<Pair<Int, String>> = listOf(
    1 to "Sunday",
    2 to "Monday",
    3 to "Tuesday",
    4 to "Wednesday",
    5 to "Thursday",
    6 to "Friday",
    7 to "Saturday"
)

/**
 * Screen 2c: Simple weekly grid assigning days and notes to family members.
 * Mirrors iOS CareScheduleView.swift 1:1.
 */
@Composable
fun CareScheduleScreen(
    state: CareCircleUiState,
    onAddEntry: (familyMemberId: String, dayOfWeek: Int, notes: String) -> Unit
) {
    var showAddEntrySheet by remember { mutableStateOf(false) }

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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Weekly Care Schedule",
                        style = CareCircleTypography.FamilyHeadingLarge,
                        color = CcInk
                    )
                    Text(
                        text = "Coordinated check-ins, visits, and family calls",
                        style = CareCircleTypography.FamilyCaption,
                        color = CcInk.copy(alpha = 0.6f)
                    )
                }
            }

            // Sunday - Saturday Day Cards
            items(
                items = WEEK_DAYS,
                key = { it.first }
            ) { (dayNumber, dayName) ->
                val entries = state.careSchedule.filter { it.dayOfWeek == dayNumber }
                DayScheduleCard(
                    dayName = dayName,
                    entries = entries,
                    members = state.members
                )
            }

            // Add Entry CTA
            item {
                Button(
                    onClick = { showAddEntrySheet = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp)
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CcHearth,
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
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Assign Day or Add Note",
                        style = CareCircleTypography.FamilyBodyBold,
                        color = CcPaper
                    )
                }
            }
        }
    }

    if (showAddEntrySheet) {
        AddScheduleEntrySheet(
            members = state.members,
            onDismiss = { showAddEntrySheet = false },
            onSave = { memberId, dayOfWeek, notes ->
                onAddEntry(memberId, dayOfWeek, notes)
                showAddEntrySheet = false
            }
        )
    }
}

@Composable
private fun DayScheduleCard(
    dayName: String,
    entries: List<CareScheduleEntry>,
    members: List<FamilyMember>
) {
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
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = dayName,
                    style = CareCircleTypography.FamilyHeadingSmall,
                    color = CcInk
                )
                if (entries.isEmpty()) {
                    Text(
                        text = "Unassigned",
                        style = CareCircleTypography.FamilyCaption,
                        color = CcInk.copy(alpha = 0.35f)
                    )
                }
            }

            if (entries.isEmpty()) {
                Text(
                    text = "No planned visit or call scheduled",
                    style = CareCircleTypography.FamilyCaption,
                    color = CcInk.copy(alpha = 0.45f)
                )
            } else {
                entries.forEach { entry ->
                    val member = members.firstOrNull {
                        it.userId == entry.familyMemberId || it.id == entry.familyMemberId
                    }
                    val memberName = member?.displayName ?: "Family Member"

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(top = 6.dp)
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(CcHearth)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = memberName,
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
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun AddScheduleEntrySheet(
    members: List<FamilyMember>,
    onDismiss: () -> Unit,
    onSave: (familyMemberId: String, dayOfWeek: Int, notes: String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedDay by remember { mutableIntStateOf(2) }
    var selectedMemberId by remember { mutableStateOf("") }
    var memberDropdownExpanded by remember { mutableStateOf(false) }
    var notes by remember { mutableStateOf("") }

    val selectedMemberLabel = members
        .firstOrNull { it.id == selectedMemberId }
        ?.displayName
        ?: "Select Member"

    val canSave = notes.isNotBlank()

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
                    text = "Add to Care Schedule",
                    style = CareCircleTypography.FamilyHeadingSmall,
                    color = CcInk
                )
                TextButton(
                    onClick = {
                        if (canSave) {
                            val memberId = selectedMemberId.ifEmpty {
                                members.firstOrNull()?.id ?: ""
                            }
                            onSave(memberId, selectedDay, notes.trim())
                        }
                    },
                    enabled = canSave
                ) {
                    Text(
                        text = "Save",
                        style = CareCircleTypography.FamilyBodyBold,
                        color = if (canSave) CcHearth else CcInk.copy(alpha = 0.3f)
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
                    text = "SCHEDULE ASSIGNMENT",
                    style = CareCircleTypography.FamilyCaption,
                    color = CcInk.copy(alpha = 0.6f)
                )

                // Day of Week Chips
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Day of Week",
                        style = CareCircleTypography.FamilyCaption,
                        color = CcInk.copy(alpha = 0.6f)
                    )
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        WEEK_DAYS.forEach { (num, name) ->
                            val isSelected = selectedDay == num
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(if (isSelected) CcHearth else CcLinen)
                                    .border(
                                        width = 1.dp,
                                        color = if (isSelected) CcHearth else CcHairline,
                                        shape = CircleShape
                                    )
                                    .clickable { selectedDay = num }
                                    .padding(horizontal = 12.dp, vertical = 7.dp)
                            ) {
                                Text(
                                    text = name.take(3),
                                    style = CareCircleTypography.FamilyCaption.copy(
                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                                    ),
                                    color = if (isSelected) CcPaper else CcInk
                                )
                            }
                        }
                    }
                }

                // Family Member Dropdown Picker
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Family Member",
                        style = CareCircleTypography.FamilyCaption,
                        color = CcInk.copy(alpha = 0.6f)
                    )
                    ExposedDropdownMenuBox(
                        expanded = memberDropdownExpanded,
                        onExpandedChange = { memberDropdownExpanded = !memberDropdownExpanded },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = selectedMemberLabel,
                            onValueChange = {},
                            readOnly = true,
                            modifier = Modifier
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                .fillMaxWidth(),
                            textStyle = CareCircleTypography.FamilyBody.copy(
                                color = if (selectedMemberId.isEmpty()) CcInk.copy(alpha = 0.6f) else CcInk
                            ),
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = memberDropdownExpanded)
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = CcLinen,
                                unfocusedContainerColor = CcLinen,
                                focusedBorderColor = CcHearth,
                                unfocusedBorderColor = CcHairline
                            )
                        )
                        ExposedDropdownMenu(
                            expanded = memberDropdownExpanded,
                            onDismissRequest = { memberDropdownExpanded = false },
                            containerColor = CcPaper
                        ) {
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = "Select Member",
                                        style = CareCircleTypography.FamilyBody,
                                        color = CcInk.copy(alpha = 0.6f)
                                    )
                                },
                                onClick = {
                                    selectedMemberId = ""
                                    memberDropdownExpanded = false
                                }
                            )
                            members.forEach { member ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = member.displayName,
                                            style = CareCircleTypography.FamilyBody,
                                            color = CcInk
                                        )
                                    },
                                    onClick = {
                                        selectedMemberId = member.id
                                        memberDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                // Notes Field
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text(
                            text = "Notes (e.g. Bring groceries, call at 2pm)",
                            style = CareCircleTypography.FamilyBody,
                            color = CcInk.copy(alpha = 0.4f)
                        )
                    },
                    textStyle = CareCircleTypography.FamilyBody.copy(color = CcInk),
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences,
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
            }
        }
    }
}
