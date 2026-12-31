package com.carecircle.app.data

import com.carecircle.app.model.AlertResolution
import com.carecircle.app.model.CareAlert
import com.carecircle.app.model.CareCircleUiState
import com.carecircle.app.model.CareScheduleEntry
import com.carecircle.app.model.CheckinStatus
import com.carecircle.app.model.DailyCheckin
import com.carecircle.app.model.Family
import com.carecircle.app.model.FamilyMember
import com.carecircle.app.model.HealthRecord
import com.carecircle.app.model.Medication
import com.carecircle.app.model.MemberRole
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.Calendar
import java.util.UUID

class CareCircleRepository() {

    private val _state: MutableStateFlow<CareCircleUiState> =
        MutableStateFlow(createInitialState())

    val state: StateFlow<CareCircleUiState> = _state.asStateFlow()

    fun setAuthenticated(authenticated: Boolean) {
        _state.update { current ->
            current.copy(isAuthenticated = authenticated)
        }
    }

    fun completeAuth(
        displayName: String,
        phoneNumber: String,
        role: MemberRole,
        familyName: String? = null
    ) {
        val today = DateUtils.todayDateString()
        val trimmedName = displayName.trim()
        val trimmedPhone = phoneNumber.trim()
        val trimmedFamilyName = familyName?.trim()

        _state.update { current ->
            val updatedFamily = if (!trimmedFamilyName.isNullOrBlank()) {
                current.currentFamily.copy(name = trimmedFamilyName)
            } else {
                current.currentFamily
            }

            val existingMember = current.members.firstOrNull { member ->
                trimmedPhone.isNotBlank() &&
                    member.phoneNumber == trimmedPhone &&
                    member.displayName == trimmedName
            }

            val resolvedMember = existingMember ?: FamilyMember(
                userId = UUID.randomUUID().toString(),
                role = role,
                phoneNumber = trimmedPhone,
                displayName = trimmedName.ifEmpty {
                    if (role == MemberRole.PARENT) "Parent" else "Family Member"
                }
            )

            val updatedMembers = if (existingMember == null) {
                current.members + resolvedMember
            } else {
                current.members
            }

            val updatedCheckins = if (
                role == MemberRole.PARENT &&
                !current.parentCheckins.containsKey(resolvedMember.id)
            ) {
                current.parentCheckins + (
                    resolvedMember.id to DailyCheckin(
                        id = today,
                        status = CheckinStatus.NONE
                    )
                    )
            } else {
                current.parentCheckins
            }

            current.copy(
                isAuthenticated = true,
                currentUserId = resolvedMember.userId,
                currentFamily = updatedFamily,
                members = updatedMembers,
                parentCheckins = updatedCheckins
            )
        }
    }

    // MARK: - Parent Check-in Write Path

    fun recordParentCheckin(memberId: String) {
        val today = DateUtils.todayDateString()
        val now = System.currentTimeMillis()
        _state.update { current ->
            val checkin = (current.parentCheckins[memberId] ?: DailyCheckin(id = today)).copy(
                status = CheckinStatus.OK,
                checkedInAtMillis = now,
                activeAlert = false
            )
            current.copy(parentCheckins = current.parentCheckins + (memberId to checkin))
        }
    }

    // MARK: - Medication Checkoff

    fun toggleMedicationTaken(medId: String) {
        _state.update { current ->
            val updatedMedications = current.medications.map { med ->
                if (med.id == medId) med.copy(isTakenToday = !med.isTakenToday) else med
            }
            current.copy(medications = updatedMedications)
        }
    }

    // MARK: - Alert Simulation & Resolution

    fun simulateGracePeriodTrigger(memberId: String) {
        val today = DateUtils.todayDateString()
        val expiresAt = System.currentTimeMillis() + GRACE_WINDOW_MILLIS
        _state.update { current ->
            val checkin = (current.parentCheckins[memberId] ?: DailyCheckin(id = today)).copy(
                status = CheckinStatus.WAITING,
                graceWindowExpiresAtMillis = expiresAt
            )
            current.copy(parentCheckins = current.parentCheckins + (memberId to checkin))
        }
    }

    fun simulateMissedAlertTrigger(memberId: String) {
        val today = DateUtils.todayDateString()
        val now = System.currentTimeMillis()
        val alertId = "alert_${memberId}_$today"
        _state.update { current ->
            val checkin = (current.parentCheckins[memberId] ?: DailyCheckin(id = today)).copy(
                status = CheckinStatus.MISSED,
                activeAlert = true
            )
            val updatedAlerts = if (current.alerts.none { it.id == alertId }) {
                val alert = CareAlert(
                    id = alertId,
                    familyMemberId = memberId,
                    date = today,
                    triggeredAtMillis = now,
                    resolvedAtMillis = null,
                    resolvedBy = null,
                    resolution = null
                )
                listOf(alert) + current.alerts
            } else {
                current.alerts
            }
            current.copy(
                parentCheckins = current.parentCheckins + (memberId to checkin),
                alerts = updatedAlerts
            )
        }
    }

    fun resolveAlert(alertId: String, resolution: AlertResolution) {
        val now = System.currentTimeMillis()
        _state.update { current ->
            val targetAlert = current.alerts.firstOrNull { it.id == alertId } ?: return@update current
            val updatedAlerts = current.alerts.map { alert ->
                if (alert.id == alertId) {
                    alert.copy(
                        resolvedAtMillis = now,
                        resolvedBy = current.currentUserId,
                        resolution = resolution
                    )
                } else {
                    alert
                }
            }

            val parentMemberId = targetAlert.familyMemberId
            val existingCheckin = current.parentCheckins[parentMemberId]
            val updatedCheckins = if (existingCheckin != null) {
                val updatedCheckin = existingCheckin.copy(
                    resolvedAtMillis = now,
                    resolvedBy = current.currentUserId,
                    resolution = resolution,
                    activeAlert = false,
                    status = if (resolution == AlertResolution.CONFIRMED_OK) {
                        CheckinStatus.OK
                    } else {
                        CheckinStatus.MISSED
                    }
                )
                current.parentCheckins + (parentMemberId to updatedCheckin)
            } else {
                current.parentCheckins
            }

            current.copy(
                alerts = updatedAlerts,
                parentCheckins = updatedCheckins
            )
        }
    }

    // MARK: - Add Health Record

    fun addHealthRecord(
        familyMemberId: String,
        doctorName: String,
        visitDateMillis: Long,
        followUpDateMillis: Long?,
        tags: List<String>,
        photoUri: String = ""
    ) {
        _state.update { current ->
            val record = HealthRecord(
                familyMemberId = familyMemberId,
                photoUri = photoUri,
                doctorName = doctorName,
                visitDateMillis = visitDateMillis,
                followUpDateMillis = followUpDateMillis,
                tags = tags,
                addedBy = current.currentUserId
            )
            current.copy(healthRecords = listOf(record) + current.healthRecords)
        }
    }

    // MARK: - Add Care Schedule Entry

    fun addCareScheduleEntry(
        familyMemberId: String,
        dayOfWeek: Int,
        notes: String
    ) {
        _state.update { current ->
            val entry = CareScheduleEntry(
                familyMemberId = familyMemberId,
                dayOfWeek = dayOfWeek,
                notes = notes
            )
            current.copy(careSchedule = current.careSchedule + entry)
        }
    }

    // MARK: - Invite Member

    fun inviteMember(
        displayName: String,
        phoneNumber: String,
        role: MemberRole
    ) {
        val today = DateUtils.todayDateString()
        _state.update { current ->
            val newMember = FamilyMember(
                userId = UUID.randomUUID().toString(),
                role = role,
                phoneNumber = phoneNumber,
                displayName = displayName
            )
            val updatedCheckins = if (role == MemberRole.PARENT) {
                current.parentCheckins + (
                    newMember.id to DailyCheckin(
                        id = today,
                        status = CheckinStatus.NONE
                    )
                    )
            } else {
                current.parentCheckins
            }
            current.copy(
                members = current.members + newMember,
                parentCheckins = updatedCheckins
            )
        }
    }

    companion object {
        private const val TWO_HOURS_MILLIS = 2L * 3600L * 1000L
        private const val GRACE_WINDOW_MILLIS = 90L * 60L * 1000L

        private fun createInitialState(): CareCircleUiState {
            val now = System.currentTimeMillis()
            val today = DateUtils.todayDateString()

            val visitDateMillis = Calendar.getInstance().apply {
                timeInMillis = now
                add(Calendar.DAY_OF_YEAR, -14)
            }.timeInMillis

            val followUpDateMillis = Calendar.getInstance().apply {
                timeInMillis = now
                add(Calendar.MONTH, 3)
            }.timeInMillis

            return CareCircleUiState(
                isAuthenticated = false,
                currentUserId = "user_child_alice",
                currentFamilyId = "family_default",
                currentFamily = Family(
                    id = "family_default",
                    name = "The Johnsons",
                    createdBy = "user_child_alice"
                ),
                members = listOf(
                    FamilyMember(
                        id = "member_parent_arthur",
                        userId = "user_parent_arthur",
                        role = MemberRole.PARENT,
                        phoneNumber = "+15551234001",
                        displayName = "Dad (Arthur)"
                    ),
                    FamilyMember(
                        id = "member_parent_eleanor",
                        userId = "user_parent_eleanor",
                        role = MemberRole.PARENT,
                        phoneNumber = "+15551234002",
                        displayName = "Mom (Eleanor)"
                    ),
                    FamilyMember(
                        id = "member_child_alice",
                        userId = "user_child_alice",
                        role = MemberRole.CHILD,
                        phoneNumber = "+15551234003",
                        displayName = "Alice"
                    )
                ),
                parentCheckins = mapOf(
                    "member_parent_arthur" to DailyCheckin(
                        id = today,
                        status = CheckinStatus.NONE
                    ),
                    "member_parent_eleanor" to DailyCheckin(
                        id = today,
                        checkedInAtMillis = now - TWO_HOURS_MILLIS,
                        status = CheckinStatus.OK
                    )
                ),
                medications = listOf(
                    Medication(
                        id = "med1",
                        name = "Blood Pressure (Lisinopril 10mg)",
                        scheduledTime = "08:00 AM",
                        createdBy = "user_child_alice",
                        isTakenToday = false
                    ),
                    Medication(
                        id = "med2",
                        name = "Vitamin D3 Supplement",
                        scheduledTime = "12:00 PM",
                        createdBy = "user_child_alice",
                        isTakenToday = false
                    ),
                    Medication(
                        id = "med3",
                        name = "Evening Heart Support",
                        scheduledTime = "08:00 PM",
                        createdBy = "user_child_alice",
                        isTakenToday = false
                    )
                ),
                careSchedule = listOf(
                    CareScheduleEntry(
                        id = "cs1",
                        familyMemberId = "user_child_alice",
                        dayOfWeek = 2,
                        notes = "Visit for groceries & lunch"
                    ),
                    CareScheduleEntry(
                        id = "cs2",
                        familyMemberId = "user_child_alice",
                        dayOfWeek = 4,
                        notes = "Phone call catchup"
                    ),
                    CareScheduleEntry(
                        id = "cs3",
                        familyMemberId = "user_child_alice",
                        dayOfWeek = 7,
                        notes = "Family Sunday dinner"
                    )
                ),
                healthRecords = listOf(
                    HealthRecord(
                        id = "hr1",
                        familyMemberId = "member_parent_arthur",
                        photoUri = "",
                        doctorName = "Dr. Robert Vance, Cardiology",
                        visitDateMillis = visitDateMillis,
                        followUpDateMillis = followUpDateMillis,
                        tags = listOf("Heart", "Cardiology", "Prescription Updated"),
                        addedBy = "user_child_alice"
                    )
                ),
                alerts = emptyList()
            )
        }
    }
}
