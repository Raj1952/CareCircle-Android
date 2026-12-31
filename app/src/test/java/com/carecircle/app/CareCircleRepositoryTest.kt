package com.carecircle.app

import com.carecircle.app.data.CareCircleRepository
import com.carecircle.app.data.DateUtils
import com.carecircle.app.model.AlertResolution
import com.carecircle.app.model.CheckinStatus
import com.carecircle.app.model.MemberRole
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class CareCircleRepositoryTest {

    private lateinit var repository: CareCircleRepository

    @Before
    fun setUp() {
        repository = CareCircleRepository()
    }

    @Test
    fun initialSeedState_matchesCareCircleDefaults() {
        val state = repository.state.value

        assertFalse(state.isAuthenticated)
        assertEquals("user_child_alice", state.currentUserId)
        assertEquals("family_default", state.currentFamilyId)
        assertEquals("The Johnsons", state.currentFamily.name)

        // 3 members: 2 parents, 1 child
        assertEquals(3, state.members.size)
        assertEquals(2, state.members.count { it.role == MemberRole.PARENT })
        assertEquals(1, state.members.count { it.role == MemberRole.CHILD })

        // Check-ins: Arthur NONE, Eleanor OK
        val arthurCheckin = state.parentCheckins["member_parent_arthur"]
        assertNotNull(arthurCheckin)
        assertEquals(CheckinStatus.NONE, arthurCheckin!!.status)
        assertNull(arthurCheckin.checkedInAtMillis)
        assertFalse(arthurCheckin.activeAlert)

        val eleanorCheckin = state.parentCheckins["member_parent_eleanor"]
        assertNotNull(eleanorCheckin)
        assertEquals(CheckinStatus.OK, eleanorCheckin!!.status)
        assertNotNull(eleanorCheckin.checkedInAtMillis)
        assertFalse(eleanorCheckin.activeAlert)

        // Seed lists
        assertEquals(3, state.medications.size)
        assertTrue(state.medications.none { it.isTakenToday })
        assertEquals(3, state.careSchedule.size)
        assertEquals(1, state.healthRecords.size)
        assertEquals("Dr. Robert Vance, Cardiology", state.healthRecords.first().doctorName)
        assertTrue(state.alerts.isEmpty())
    }

    @Test
    fun setAuthenticated_updatesFlag() {
        repository.setAuthenticated(true)
        assertTrue(repository.state.value.isAuthenticated)

        repository.setAuthenticated(false)
        assertFalse(repository.state.value.isAuthenticated)
    }

    @Test
    fun completeAuth_withParentRoleAndFamilyName_authenticatesUpdatesFamilyAndInitializesCheckin() {
        val initialMembers = repository.state.value.members.size
        val initialCheckins = repository.state.value.parentCheckins.size

        repository.completeAuth(
            displayName = "Uncle Robert",
            phoneNumber = "+15559990001",
            role = MemberRole.PARENT,
            familyName = "The Millers"
        )

        val state = repository.state.value
        assertTrue(state.isAuthenticated)
        assertEquals("The Millers", state.currentFamily.name)
        assertEquals(initialMembers + 1, state.members.size)

        val added = state.members.last()
        assertEquals("Uncle Robert", added.displayName)
        assertEquals("+15559990001", added.phoneNumber)
        assertEquals(MemberRole.PARENT, added.role)

        assertEquals(initialCheckins + 1, state.parentCheckins.size)
        val newCheckin = state.parentCheckins[added.id]
        assertNotNull(newCheckin)
        assertEquals(CheckinStatus.NONE, newCheckin!!.status)
        assertEquals(DateUtils.todayDateString(), newCheckin.id)
    }

    @Test
    fun completeAuth_withChildRoleAndBlankFamilyName_preservesFamilyNameAndDoesNotCreateCheckin() {
        val originalFamilyName = repository.state.value.currentFamily.name
        val initialCheckins = repository.state.value.parentCheckins.size

        repository.completeAuth(
            displayName = "Sam",
            phoneNumber = "+15559990002",
            role = MemberRole.CHILD,
            familyName = "   "
        )

        val state = repository.state.value
        assertTrue(state.isAuthenticated)
        assertEquals(originalFamilyName, state.currentFamily.name)
        assertEquals(initialCheckins, state.parentCheckins.size)
        val added = state.members.last()
        assertEquals("Sam", added.displayName)
        assertEquals(MemberRole.CHILD, added.role)
        assertNull(state.parentCheckins[added.id])
    }

    @Test
    fun completeAuth_withNullFamilyName_preservesFamilyName() {
        val originalFamilyName = repository.state.value.currentFamily.name

        repository.completeAuth(
            displayName = "Maya",
            phoneNumber = "+15559990003",
            role = MemberRole.CHILD,
            familyName = null
        )

        assertEquals(originalFamilyName, repository.state.value.currentFamily.name)
        assertTrue(repository.state.value.isAuthenticated)
    }

    @Test
    fun recordParentCheckin_setsOkPopulatesTimestampAndClearsActiveAlert() {
        val memberId = "member_parent_arthur"
        repository.simulateMissedAlertTrigger(memberId)
        assertTrue(repository.state.value.parentCheckins[memberId]!!.activeAlert)

        val before = System.currentTimeMillis()
        repository.recordParentCheckin(memberId)
        val after = System.currentTimeMillis()

        val checkin = repository.state.value.parentCheckins[memberId]!!
        assertEquals(CheckinStatus.OK, checkin.status)
        assertFalse(checkin.activeAlert)
        assertNotNull(checkin.checkedInAtMillis)
        assertTrue(checkin.checkedInAtMillis!! in before..after)
    }

    @Test
    fun recordParentCheckin_createsEntryWhenMemberHadNoPriorCheckin() {
        val newId = "member_parent_new"
        repository.recordParentCheckin(newId)

        val checkin = repository.state.value.parentCheckins[newId]
        assertNotNull(checkin)
        assertEquals(CheckinStatus.OK, checkin!!.status)
        assertEquals(DateUtils.todayDateString(), checkin.id)
        assertNotNull(checkin.checkedInAtMillis)
        assertFalse(checkin.activeAlert)
    }

    @Test
    fun toggleMedicationTaken_togglesTrueAndFalseCleanly() {
        val medId = "med1"
        assertFalse(repository.state.value.medications.first { it.id == medId }.isTakenToday)

        repository.toggleMedicationTaken(medId)
        assertTrue(repository.state.value.medications.first { it.id == medId }.isTakenToday)

        // Ensure other medications are unaffected
        assertFalse(repository.state.value.medications.first { it.id == "med2" }.isTakenToday)

        repository.toggleMedicationTaken(medId)
        assertFalse(repository.state.value.medications.first { it.id == medId }.isTakenToday)
    }

    @Test
    fun toggleMedicationTaken_ignoresUnknownId() {
        val before = repository.state.value.medications
        repository.toggleMedicationTaken("non_existent_med")
        assertEquals(before, repository.state.value.medications)
    }

    @Test
    fun simulateGracePeriodTrigger_setsWaitingAndFutureExpiry() {
        val memberId = "member_parent_arthur"
        val now = System.currentTimeMillis()

        repository.simulateGracePeriodTrigger(memberId)

        val checkin = repository.state.value.parentCheckins[memberId]!!
        assertEquals(CheckinStatus.WAITING, checkin.status)
        assertNotNull(checkin.graceWindowExpiresAtMillis)
        assertTrue(checkin.graceWindowExpiresAtMillis!! > now)
    }

    @Test
    fun simulateMissedAlertTrigger_setsMissedActiveAlertAndDeduplicatesOnRepeat() {
        val memberId = "member_parent_arthur"
        val today = DateUtils.todayDateString()
        val expectedAlertId = "alert_${memberId}_$today"

        repository.simulateMissedAlertTrigger(memberId)
        repository.simulateMissedAlertTrigger(memberId)

        val state = repository.state.value
        val checkin = state.parentCheckins[memberId]!!
        assertEquals(CheckinStatus.MISSED, checkin.status)
        assertTrue(checkin.activeAlert)

        assertEquals(1, state.alerts.size)
        val alert = state.alerts.first()
        assertEquals(expectedAlertId, alert.id)
        assertEquals(memberId, alert.familyMemberId)
        assertEquals(today, alert.date)
        assertFalse(alert.isResolved)
        assertNull(alert.resolvedAtMillis)
        assertNull(alert.resolvedBy)
        assertNull(alert.resolution)
    }

    @Test
    fun resolveAlert_confirmedOk_marksResolvedSetsCheckinOkAndClearsActiveAlert() {
        val memberId = "member_parent_arthur"
        repository.simulateMissedAlertTrigger(memberId)
        val alertId = repository.state.value.alerts.first().id

        repository.resolveAlert(alertId, AlertResolution.CONFIRMED_OK)

        val state = repository.state.value
        val alert = state.alerts.first { it.id == alertId }
        assertTrue(alert.isResolved)
        assertEquals(AlertResolution.CONFIRMED_OK, alert.resolution)
        assertEquals(state.currentUserId, alert.resolvedBy)
        assertNotNull(alert.resolvedAtMillis)

        val checkin = state.parentCheckins[memberId]!!
        assertEquals(CheckinStatus.OK, checkin.status)
        assertFalse(checkin.activeAlert)
        assertEquals(AlertResolution.CONFIRMED_OK, checkin.resolution)
        assertEquals(state.currentUserId, checkin.resolvedBy)
        assertNotNull(checkin.resolvedAtMillis)
    }

    @Test
    fun resolveAlert_falseAlarm_marksResolvedClearsActiveAlertAndPreservesMissedStatus() {
        val memberId = "member_parent_arthur"
        repository.simulateMissedAlertTrigger(memberId)
        val alertId = repository.state.value.alerts.first().id

        repository.resolveAlert(alertId, AlertResolution.FALSE_ALARM)

        val state = repository.state.value
        val alert = state.alerts.first { it.id == alertId }
        assertTrue(alert.isResolved)
        assertEquals(AlertResolution.FALSE_ALARM, alert.resolution)
        assertEquals(state.currentUserId, alert.resolvedBy)
        assertNotNull(alert.resolvedAtMillis)

        val checkin = state.parentCheckins[memberId]!!
        assertEquals(CheckinStatus.MISSED, checkin.status)
        assertFalse(checkin.activeAlert)
        assertEquals(AlertResolution.FALSE_ALARM, checkin.resolution)
        assertEquals(state.currentUserId, checkin.resolvedBy)
        assertNotNull(checkin.resolvedAtMillis)
    }

    @Test
    fun addHealthRecord_prependsNewRecordToList() {
        val initialCount = repository.state.value.healthRecords.size
        val visitMillis = System.currentTimeMillis() - 86_400_000L
        val followUpMillis = System.currentTimeMillis() + 86_400_000L * 30

        repository.addHealthRecord(
            familyMemberId = "member_parent_eleanor",
            doctorName = "Dr. Elena Patel, Primary Care",
            visitDateMillis = visitMillis,
            followUpDateMillis = followUpMillis,
            tags = listOf("Annual", "Bloodwork"),
            photoUri = "content://media/sample/1"
        )

        val records = repository.state.value.healthRecords
        assertEquals(initialCount + 1, records.size)
        val newest = records.first()
        assertEquals("member_parent_eleanor", newest.familyMemberId)
        assertEquals("Dr. Elena Patel, Primary Care", newest.doctorName)
        assertEquals(visitMillis, newest.visitDateMillis)
        assertEquals(followUpMillis, newest.followUpDateMillis)
        assertEquals(listOf("Annual", "Bloodwork"), newest.tags)
        assertEquals("content://media/sample/1", newest.photoUri)
        assertEquals(repository.state.value.currentUserId, newest.addedBy)
    }

    @Test
    fun addCareScheduleEntry_appendsNewEntryToList() {
        val initialCount = repository.state.value.careSchedule.size

        repository.addCareScheduleEntry(
            familyMemberId = "member_child_alice",
            dayOfWeek = 6,
            notes = "Afternoon tea and prescription pickup"
        )

        val schedule = repository.state.value.careSchedule
        assertEquals(initialCount + 1, schedule.size)
        val newest = schedule.last()
        assertEquals("member_child_alice", newest.familyMemberId)
        assertEquals(6, newest.dayOfWeek)
        assertEquals("Friday", newest.dayName)
        assertEquals("Afternoon tea and prescription pickup", newest.notes)
    }

    @Test
    fun inviteMember_parentAddsMemberAndInitializesDailyCheckin() {
        val initialMembers = repository.state.value.members.size
        val initialCheckins = repository.state.value.parentCheckins.size

        repository.inviteMember(
            displayName = "Grandma Rose",
            phoneNumber = "+15551234099",
            role = MemberRole.PARENT
        )

        val state = repository.state.value
        assertEquals(initialMembers + 1, state.members.size)
        assertEquals(initialCheckins + 1, state.parentCheckins.size)

        val invited = state.members.last()
        assertEquals("Grandma Rose", invited.displayName)
        assertEquals("+15551234099", invited.phoneNumber)
        assertEquals(MemberRole.PARENT, invited.role)

        val checkin = state.parentCheckins[invited.id]
        assertNotNull(checkin)
        assertEquals(CheckinStatus.NONE, checkin!!.status)
        assertEquals(DateUtils.todayDateString(), checkin.id)
    }

    @Test
    fun inviteMember_childAddsMemberWithoutInitializingCheckin() {
        val initialMembers = repository.state.value.members.size
        val initialCheckins = repository.state.value.parentCheckins.size

        repository.inviteMember(
            displayName = "Ben",
            phoneNumber = "+15551234088",
            role = MemberRole.CHILD
        )

        val state = repository.state.value
        assertEquals(initialMembers + 1, state.members.size)
        assertEquals(initialCheckins, state.parentCheckins.size)

        val invited = state.members.last()
        assertEquals("Ben", invited.displayName)
        assertEquals(MemberRole.CHILD, invited.role)
        assertNull(state.parentCheckins[invited.id])
    }
}
