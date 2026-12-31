package com.carecircle.app.model

import java.text.DateFormatSymbols
import java.util.Locale
import java.util.UUID

// MARK: - Role & Status Enums

enum class MemberRole {
    PARENT,
    CHILD
}

enum class CheckinStatus {
    OK,
    WAITING,
    MISSED,
    NONE
}

enum class AlertResolution(
    val rawValue: String,
    val displayTitle: String
) {
    CONFIRMED_OK("confirmed_ok", "Confirmed OK"),
    FALSE_ALARM("false_alarm", "False Alarm")
}

enum class AppShellMode(
    val label: String
) {
    PARENT("Parent Mode"),
    FAMILY("Family Mode")
}

// MARK: - Family Model

data class Family(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val createdBy: String,
    val createdAtMillis: Long = System.currentTimeMillis()
)

// MARK: - Member Model

data class FamilyMember(
    val id: String = UUID.randomUUID().toString(),
    val userId: String,
    val role: MemberRole,
    val phoneNumber: String,
    val displayName: String,
    val fcmToken: String? = null
)

// MARK: - Check-in Model

data class DailyCheckin(
    val id: String,
    val checkedInAtMillis: Long? = null,
    val status: CheckinStatus = CheckinStatus.NONE,
    val graceWindowExpiresAtMillis: Long? = null,
    val resolvedAtMillis: Long? = null,
    val resolvedBy: String? = null,
    val resolution: AlertResolution? = null,
    val activeAlert: Boolean = false
)

// MARK: - Medication Model

data class Medication(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val scheduledTime: String,
    val createdBy: String,
    val isTakenToday: Boolean = false
)

// MARK: - Health Record

data class HealthRecord(
    val id: String = UUID.randomUUID().toString(),
    val familyMemberId: String,
    val photoUri: String = "",
    val doctorName: String,
    val visitDateMillis: Long,
    val followUpDateMillis: Long? = null,
    val tags: List<String> = emptyList(),
    val addedBy: String
)

// MARK: - Care Schedule Entry

data class CareScheduleEntry(
    val id: String = UUID.randomUUID().toString(),
    val familyMemberId: String,
    val dayOfWeek: Int, // 1 = Sunday, 2 = Monday, ... 7 = Saturday
    val notes: String
) {
    val dayName: String
        get() {
            val weekdays = DateFormatSymbols.getInstance(Locale.US).weekdays
            return if (dayOfWeek in 1..7) weekdays[dayOfWeek] else "Day $dayOfWeek"
        }
}

// MARK: - Care Alert

data class CareAlert(
    val id: String = UUID.randomUUID().toString(),
    val familyMemberId: String,
    val date: String,
    val triggeredAtMillis: Long = System.currentTimeMillis(),
    val resolvedAtMillis: Long? = null,
    val resolvedBy: String? = null,
    val resolution: AlertResolution? = null
) {
    val isResolved: Boolean
        get() = resolvedAtMillis != null && resolution != null
}

// MARK: - Reactive UI State

data class CareCircleUiState(
    val isAuthenticated: Boolean = false,
    val currentUserId: String = "user_child_alice",
    val currentFamilyId: String = "family_default",
    val currentFamily: Family,
    val members: List<FamilyMember>,
    val parentCheckins: Map<String, DailyCheckin>,
    val medications: List<Medication>,
    val careSchedule: List<CareScheduleEntry>,
    val healthRecords: List<HealthRecord>,
    val alerts: List<CareAlert>
)
