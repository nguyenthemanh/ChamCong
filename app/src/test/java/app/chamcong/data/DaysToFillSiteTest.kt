package app.chamcong.data

import org.junit.Assert.assertEquals
import org.junit.Test

class DaysToFillSiteTest {

    @Test
    fun rangeIsInclusiveEitherDirection() {
        assertEquals((5..12).toList(), daysInFillRange(5, 12))
        assertEquals((5..12).toList(), daysInFillRange(12, 5))
        assertEquals(listOf(7), daysInFillRange(7, 7))
    }
}
