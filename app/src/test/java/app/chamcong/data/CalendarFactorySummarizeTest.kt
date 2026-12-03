package app.chamcong.data

import java.time.DayOfWeek
import org.junit.Assert.assertEquals
import org.junit.Test

class CalendarFactorySummarizeTest {

    private fun workedRow(day: Int, site: String = "現場", flag: Boolean = false, otMinutes: Int = 0) =
        DayRow(
            day = day,
            weekdayLabel = "",
            dayOfWeek = DayOfWeek.MONDAY,
            entry = DayEntry(day = day, site = site, hasFlag = flag, overtimeMinutes = otMinutes),
        )

    private fun baseSettings() = PaySettings(
        salaryEnabled = true,
        overtimeEnabled = true,
        flagEnabled = true,
        dailyWageYen = 10_000L,
        overtimeHourYen = 3_000L,
        flagBonusYen = 5_000L,
        monthlyDeductionYen = 1_000L,
    )

    @Test
    fun salaryDisabled_moneyFieldsZero_workDaysStillCounted() {
        val rows = listOf(workedRow(1), workedRow(2), workedRow(3, site = ""))
        val settings = baseSettings().copy(salaryEnabled = false)

        val s = CalendarFactory.summarize(rows, settings)

        assertEquals(2, s.workDays)
        assertEquals(0L, s.workPayYen)
        assertEquals(0L, s.otPayYen)
        assertEquals(0L, s.flagPayYen)
        assertEquals(0L, s.grossYen)
        assertEquals(0L, s.deductionYen)
        assertEquals(0L, s.netYen)
    }

    @Test
    fun salaryEnabled_flagDisabled_flagPayZero_workPayComputed() {
        val rows = listOf(workedRow(1, flag = true), workedRow(2))
        val settings = baseSettings().copy(flagEnabled = false)

        val s = CalendarFactory.summarize(rows, settings)

        assertEquals(2, s.workDays)
        assertEquals(0, s.flagDays)
        assertEquals(20_000L, s.workPayYen)
        assertEquals(0L, s.flagPayYen)
        assertEquals(20_000L, s.grossYen)
        assertEquals(19_000L, s.netYen)
    }

    @Test
    fun salaryEnabled_flagEnabled_flagPayIncluded() {
        val rows = listOf(workedRow(1, flag = true), workedRow(2))
        val settings = baseSettings()

        val s = CalendarFactory.summarize(rows, settings)

        assertEquals(2, s.workDays)
        assertEquals(1, s.flagDays)
        assertEquals(20_000L, s.workPayYen)
        assertEquals(5_000L, s.flagPayYen)
        assertEquals(25_000L, s.grossYen)
        assertEquals(24_000L, s.netYen)
    }

    @Test
    fun overtimeDisabled_otMinutesAndPayZero_despiteEntryOt() {
        val rows = listOf(workedRow(1, otMinutes = 120), workedRow(2, otMinutes = 60))
        val settings = baseSettings().copy(overtimeEnabled = false)

        val s = CalendarFactory.summarize(rows, settings)

        assertEquals(2, s.workDays)
        assertEquals(0, s.overtimeMinutes)
        assertEquals(0L, s.otPayYen)
        assertEquals(20_000L, s.workPayYen)
        assertEquals(20_000L, s.grossYen)
    }
}