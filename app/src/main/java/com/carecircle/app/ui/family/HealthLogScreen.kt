package com.carecircle.app.ui.family

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.DocumentScanner
import androidx.compose.material.icons.outlined.FindInPage
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.carecircle.app.data.DateUtils
import com.carecircle.app.model.CareCircleUiState
import com.carecircle.app.model.FamilyMember
import com.carecircle.app.model.HealthRecord
import com.carecircle.app.ui.theme.CareCircleTypography
import com.carecircle.app.ui.theme.CcHairline
import com.carecircle.app.ui.theme.CcHearth
import com.carecircle.app.ui.theme.CcInk
import com.carecircle.app.ui.theme.CcLinen
import com.carecircle.app.ui.theme.CcPaper
import com.carecircle.app.ui.theme.paperBackground
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Calendar
import java.util.TimeZone

/**
 * Screen 2d: Chronological list of photographed prescriptions/reports with live
 * doctor/tag search and Material 3 photo picker modal sheet.
 * Mirrors iOS HealthLogView.swift 1:1.
 */
@Composable
fun HealthLogScreen(
    state: CareCircleUiState,
    onAddRecord: (
        familyMemberId: String,
        doctorName: String,
        visitDateMillis: Long,
        followUpDateMillis: Long?,
        tags: List<String>,
        photoUri: String
    ) -> Unit
) {
    var searchText by remember { mutableStateOf("") }
    var showAddRecordSheet by remember { mutableStateOf(false) }

    val filteredRecords = remember(state.healthRecords, searchText) {
        val query = searchText.trim()
        if (query.isEmpty()) {
            state.healthRecords
        } else {
            state.healthRecords.filter { record ->
                record.doctorName.contains(query, ignoreCase = true) ||
                    record.tags.any { it.contains(query, ignoreCase = true) }
            }
        }
    }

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
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Header
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Health & Prescription Log",
                        style = CareCircleTypography.FamilyHeadingLarge,
                        color = CcInk
                    )
                    Text(
                        text = "Shared prescriptions, doctor visit records, and reports",
                        style = CareCircleTypography.FamilyCaption,
                        color = CcInk.copy(alpha = 0.6f)
                    )
                }
            }

            // Flat Linen Search Input
            item {
                OutlinedTextField(
                    value = searchText,
                    onValueChange = { searchText = it },
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = "Search",
                            tint = CcInk.copy(alpha = 0.4f),
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    trailingIcon = {
                        if (searchText.isNotEmpty()) {
                            IconButton(onClick = { searchText = "" }) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Clear filter",
                                    tint = CcInk.copy(alpha = 0.45f),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    },
                    placeholder = {
                        Text(
                            text = "Filter by doctor name or tag...",
                            style = CareCircleTypography.FamilyBody,
                            color = CcInk.copy(alpha = 0.4f)
                        )
                    },
                    textStyle = CareCircleTypography.FamilyBody.copy(color = CcInk),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = CcLinen,
                        unfocusedContainerColor = CcLinen,
                        focusedBorderColor = CcHearth,
                        unfocusedBorderColor = CcHairline,
                        cursorColor = CcHearth
                    )
                )
            }

            // Chronological Records List or Empty State
            if (filteredRecords.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 24.dp, bottom = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.FindInPage,
                            contentDescription = null,
                            tint = CcInk.copy(alpha = 0.3f),
                            modifier = Modifier.size(36.dp)
                        )
                        Text(
                            text = "No health records match your filter",
                            style = CareCircleTypography.FamilyBody,
                            color = CcInk.copy(alpha = 0.5f)
                        )
                    }
                }
            } else {
                items(
                    items = filteredRecords,
                    key = { it.id }
                ) { record ->
                    HealthRecordCard(record = record)
                }
            }

            // Add Record CTA
            item {
                Button(
                    onClick = { showAddRecordSheet = true },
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
                        imageVector = Icons.Outlined.PhotoCamera,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Photograph Prescription / Report",
                        style = CareCircleTypography.FamilyBodyBold,
                        color = CcPaper
                    )
                }
            }
        }
    }

    if (showAddRecordSheet) {
        AddHealthRecordSheet(
            members = state.members,
            onDismiss = { showAddRecordSheet = false },
            onSave = { memberId, doctorName, visitDateMillis, followUpDateMillis, tags, photoUri ->
                onAddRecord(
                    memberId,
                    doctorName,
                    visitDateMillis,
                    followUpDateMillis,
                    tags,
                    photoUri
                )
                showAddRecordSheet = false
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HealthRecordCard(record: HealthRecord) {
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
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = record.doctorName,
                        style = CareCircleTypography.FamilyBodyBold,
                        color = CcInk
                    )
                    Text(
                        text = "Visit: ${DateUtils.formatMediumDate(record.visitDateMillis)}",
                        style = CareCircleTypography.familyNumeral(13f),
                        color = CcInk.copy(alpha = 0.6f)
                    )
                }

                val followUpMillis = record.followUpDateMillis
                if (followUpMillis != null) {
                    Column(
                        modifier = Modifier
                            .padding(start = 8.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(CcHearth.copy(alpha = 0.10f))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "Follow-up",
                            style = CareCircleTypography.FamilyCaption,
                            color = CcHearth
                        )
                        Text(
                            text = DateUtils.formatMediumDate(followUpMillis),
                            style = CareCircleTypography.familyNumeral(12f),
                            color = CcInk.copy(alpha = 0.7f)
                        )
                    }
                }
            }

            // Thumbnail + Document label + Tags
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                HealthPhotoThumbnail(
                    photoUri = record.photoUri,
                    size = 60.dp
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Prescription Document",
                        style = CareCircleTypography.FamilyCaption,
                        color = CcInk.copy(alpha = 0.7f)
                    )

                    if (record.tags.isNotEmpty()) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            record.tags.forEach { tag ->
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(CcPaper)
                                        .border(1.dp, CcHairline, CircleShape)
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        text = tag,
                                        style = CareCircleTypography.FamilyCaption,
                                        color = CcInk
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HealthPhotoThumbnail(
    photoUri: String,
    size: Dp
) {
    val context = LocalContext.current
    val bitmap by produceState<Bitmap?>(initialValue = null, key1 = photoUri) {
        value = if (photoUri.isBlank()) {
            null
        } else {
            withContext(Dispatchers.IO) {
                loadThumbnailBitmap(context, photoUri)
            }
        }
    }

    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(10.dp))
            .background(CcPaper)
            .border(1.dp, CcHairline, RoundedCornerShape(10.dp)),
        contentAlignment = Alignment.Center
    ) {
        val decoded = bitmap
        if (decoded != null) {
            Image(
                bitmap = decoded.asImageBitmap(),
                contentDescription = "Prescription photo",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            Icon(
                imageVector = Icons.Outlined.DocumentScanner,
                contentDescription = "Prescription document placeholder",
                tint = CcInk.copy(alpha = 0.5f),
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

private fun loadThumbnailBitmap(context: Context, uriString: String): Bitmap? {
    return try {
        val uri = Uri.parse(uriString)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val source = ImageDecoder.createSource(context.contentResolver, uri)
            ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                val maxSide = maxOf(info.size.width, info.size.height)
                if (maxSide > 256) {
                    val sample = (maxSide / 256).coerceAtLeast(1)
                    decoder.setTargetSampleSize(sample)
                }
                decoder.isMutableRequired = false
            }
        } else {
            @Suppress("DEPRECATION")
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, bounds)
            }
            val maxSide = maxOf(bounds.outWidth, bounds.outHeight)
            val sampleSize = if (maxSide > 256) (maxSide / 256).coerceAtLeast(1) else 1
            val decodeOptions = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOptions)
            }
        }
    } catch (_: Exception) {
        null
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun AddHealthRecordSheet(
    members: List<FamilyMember>,
    onDismiss: () -> Unit,
    onSave: (
        familyMemberId: String,
        doctorName: String,
        visitDateMillis: Long,
        followUpDateMillis: Long?,
        tags: List<String>,
        photoUri: String
    ) -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var doctorName by remember { mutableStateOf("") }
    var selectedMemberId by remember { mutableStateOf("") }
    var memberDropdownExpanded by remember { mutableStateOf(false) }

    var visitDateMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var showVisitDatePicker by remember { mutableStateOf(false) }

    var hasFollowUp by remember { mutableStateOf(false) }
    var followUpDateMillis by remember {
        mutableLongStateOf(
            Calendar.getInstance().apply { add(Calendar.MONTH, 1) }.timeInMillis
        )
    }
    var showFollowUpDatePicker by remember { mutableStateOf(false) }

    var tagInput by remember { mutableStateOf("") }
    var tags by remember { mutableStateOf(listOf("Cardiology", "Prescription")) }

    var selectedPhotoUri by remember { mutableStateOf("") }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: SecurityException) {
                // Non-persistable picker URI is still readable for the active session
            } catch (_: Exception) {
                // Safely ignore unsupported URI flags
            }
            selectedPhotoUri = uri.toString()
        }
    }

    val selectedMemberLabel = members
        .firstOrNull { it.id == selectedMemberId }
        ?.displayName
        ?: "Select Member"

    val canSave = doctorName.isNotBlank()

    fun addCurrentTag() {
        val cleaned = tagInput.trim()
        if (cleaned.isNotEmpty() && tags.none { it.equals(cleaned, ignoreCase = true) }) {
            tags = tags + cleaned
        }
        tagInput = ""
    }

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
                    text = "New Health Record",
                    style = CareCircleTypography.FamilyHeadingSmall,
                    color = CcInk
                )
                TextButton(
                    onClick = {
                        if (canSave) {
                            val memberId = selectedMemberId.ifEmpty {
                                members.firstOrNull()?.id ?: ""
                            }
                            onSave(
                                memberId,
                                doctorName.trim(),
                                visitDateMillis,
                                if (hasFollowUp) followUpDateMillis else null,
                                tags,
                                selectedPhotoUri
                            )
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
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                // Document Information Section
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "DOCUMENT INFORMATION",
                        style = CareCircleTypography.FamilyCaption,
                        color = CcInk.copy(alpha = 0.6f)
                    )

                    OutlinedTextField(
                        value = doctorName,
                        onValueChange = { doctorName = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = {
                            Text(
                                text = "Doctor / Clinic Name",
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

                    // Member Dropdown Picker
                    ExposedDropdownMenuBox(
                        expanded = memberDropdownExpanded,
                        onExpandedChange = { memberDropdownExpanded = !memberDropdownExpanded },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = selectedMemberLabel,
                            onValueChange = {},
                            readOnly = true,
                            label = {
                                Text(
                                    text = "Family Member",
                                    style = CareCircleTypography.FamilyCaption
                                )
                            },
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

                    // Visit Date Row
                    DateSelectorRow(
                        label = "Visit Date",
                        formattedDate = DateUtils.formatMediumDate(visitDateMillis),
                        onClick = { showVisitDatePicker = true }
                    )

                    // Follow-up Toggle
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = CcLinen,
                        border = BorderStroke(1.dp, CcHairline),
                        shadowElevation = 0.dp,
                        tonalElevation = 0.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Has Follow-up Appointment?",
                                style = CareCircleTypography.FamilyBody,
                                color = CcInk
                            )
                            Switch(
                                checked = hasFollowUp,
                                onCheckedChange = { hasFollowUp = it },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = CcPaper,
                                    checkedTrackColor = CcHearth,
                                    uncheckedThumbColor = CcInk.copy(alpha = 0.6f),
                                    uncheckedTrackColor = CcPaper,
                                    uncheckedBorderColor = CcHairline
                                )
                            )
                        }
                    }

                    if (hasFollowUp) {
                        DateSelectorRow(
                            label = "Follow-up Date",
                            formattedDate = DateUtils.formatMediumDate(followUpDateMillis),
                            onClick = { showFollowUpDatePicker = true }
                        )
                    }
                }

                // Photo Attachment Section
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "PHOTO ATTACHMENT",
                        style = CareCircleTypography.FamilyCaption,
                        color = CcInk.copy(alpha = 0.6f)
                    )

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(
                                        ActivityResultContracts.PickVisualMedia.ImageOnly
                                    )
                                )
                            },
                        shape = RoundedCornerShape(12.dp),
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
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            if (selectedPhotoUri.isNotBlank()) {
                                HealthPhotoThumbnail(
                                    photoUri = selectedPhotoUri,
                                    size = 44.dp
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Outlined.AddPhotoAlternate,
                                    contentDescription = null,
                                    tint = CcHearth,
                                    modifier = Modifier.size(22.dp)
                                )
                            }

                            Text(
                                text = if (selectedPhotoUri.isNotBlank()) {
                                    "Photo attached — tap to change"
                                } else {
                                    "Choose from Photos or Camera"
                                },
                                style = CareCircleTypography.FamilyBody,
                                color = CcHearth,
                                modifier = Modifier.weight(1f)
                            )

                            if (selectedPhotoUri.isNotBlank()) {
                                IconButton(
                                    onClick = { selectedPhotoUri = "" },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Remove photo",
                                        tint = CcInk.copy(alpha = 0.55f),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Tags Section
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "TAGS",
                        style = CareCircleTypography.FamilyCaption,
                        color = CcInk.copy(alpha = 0.6f)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = tagInput,
                            onValueChange = { tagInput = it },
                            modifier = Modifier.weight(1f),
                            placeholder = {
                                Text(
                                    text = "Add tag (e.g. Blood Test, Heart)",
                                    style = CareCircleTypography.FamilyBody,
                                    color = CcInk.copy(alpha = 0.4f)
                                )
                            },
                            textStyle = CareCircleTypography.FamilyBody.copy(color = CcInk),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Words,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(onDone = { addCurrentTag() }),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = CcLinen,
                                unfocusedContainerColor = CcLinen,
                                focusedBorderColor = CcHearth,
                                unfocusedBorderColor = CcHairline,
                                cursorColor = CcHearth
                            )
                        )
                        TextButton(onClick = { addCurrentTag() }) {
                            Text(
                                text = "Add",
                                style = CareCircleTypography.FamilyBodyBold,
                                color = CcHearth
                            )
                        }
                    }

                    if (tags.isNotEmpty()) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            tags.forEach { tag ->
                                Row(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(CcLinen)
                                        .border(1.dp, CcHairline, CircleShape)
                                        .clickable { tags = tags.filterNot { it == tag } }
                                        .padding(start = 12.dp, end = 8.dp, top = 6.dp, bottom = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = tag,
                                        style = CareCircleTypography.FamilyCaption,
                                        color = CcInk
                                    )
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Remove $tag",
                                        tint = CcInk.copy(alpha = 0.5f),
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }

    if (showVisitDatePicker) {
        CareCircleDatePickerDialog(
            initialLocalMillis = visitDateMillis,
            onDismiss = { showVisitDatePicker = false },
            onConfirm = { pickedLocalMillis ->
                visitDateMillis = pickedLocalMillis
                showVisitDatePicker = false
            }
        )
    }

    if (showFollowUpDatePicker) {
        CareCircleDatePickerDialog(
            initialLocalMillis = followUpDateMillis,
            onDismiss = { showFollowUpDatePicker = false },
            onConfirm = { pickedLocalMillis ->
                followUpDateMillis = pickedLocalMillis
                showFollowUpDatePicker = false
            }
        )
    }
}

@Composable
private fun DateSelectorRow(
    label: String,
    formattedDate: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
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
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = CareCircleTypography.FamilyBody,
                color = CcInk
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = formattedDate,
                    style = CareCircleTypography.familyNumeral(13f),
                    color = CcHearth
                )
                Icon(
                    imageVector = Icons.Outlined.CalendarToday,
                    contentDescription = null,
                    tint = CcHearth,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CareCircleDatePickerDialog(
    initialLocalMillis: Long,
    onDismiss: () -> Unit,
    onConfirm: (Long) -> Unit
) {
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = localMillisToUtcMidnight(initialLocalMillis)
    )

    DatePickerDialog(
        onDismissRequest = onDismiss,
        colors = DatePickerDefaults.colors(containerColor = CcPaper),
        confirmButton = {
            TextButton(
                onClick = {
                    val selectedUtc = datePickerState.selectedDateMillis
                    if (selectedUtc != null) {
                        onConfirm(utcMidnightToLocalMillis(selectedUtc))
                    } else {
                        onDismiss()
                    }
                }
            ) {
                Text(
                    text = "Done",
                    style = CareCircleTypography.FamilyBodyBold,
                    color = CcHearth
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = "Cancel",
                    style = CareCircleTypography.FamilyBody,
                    color = CcInk
                )
            }
        }
    ) {
        DatePicker(
            state = datePickerState,
            colors = DatePickerDefaults.colors(
                containerColor = CcPaper,
                selectedDayContainerColor = CcHearth,
                selectedDayContentColor = CcPaper,
                todayDateBorderColor = CcHearth,
                todayContentColor = CcHearth
            )
        )
    }
}

private fun localMillisToUtcMidnight(localMillis: Long): Long {
    val localCal = Calendar.getInstance().apply { timeInMillis = localMillis }
    val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        clear()
        set(
            localCal.get(Calendar.YEAR),
            localCal.get(Calendar.MONTH),
            localCal.get(Calendar.DAY_OF_MONTH)
        )
    }
    return utcCal.timeInMillis
}

private fun utcMidnightToLocalMillis(utcMillis: Long): Long {
    val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        timeInMillis = utcMillis
    }
    val localCal = Calendar.getInstance().apply {
        clear()
        set(
            utcCal.get(Calendar.YEAR),
            utcCal.get(Calendar.MONTH),
            utcCal.get(Calendar.DAY_OF_MONTH),
            12,
            0,
            0
        )
    }
    return localCal.timeInMillis
}
