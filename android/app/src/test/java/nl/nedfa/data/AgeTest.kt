package nl.nedfa.data

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AgeTest {
    private val today = LocalDate.of(2026, 12, 4)
    private fun rules(birth: String, on: LocalDate = today) = AgeRules.of(LocalDate.parse(birth), on)

    private val child = AgeRules(account = false, feedback = false, outsideLinks = false)
    private val teen = AgeRules(account = false, feedback = false, outsideLinks = true)
    private val older = AgeRules(account = true, feedback = true, outsideLinks = true)

    @Test fun nothingWithoutAnAnswer() = assertEquals(child, AgeRules.of(null, today))

    @Test fun thirteenFromTheBirthday() {
        assertEquals(child, rules("2013-12-05"))
        assertEquals(teen, rules("2013-12-04"))
        assertEquals(teen, rules("2013-12-03"))
    }

    @Test fun sixteenFromTheBirthday() {
        assertEquals(teen, rules("2010-12-05"))
        assertEquals(older, rules("2010-12-04"))
        assertEquals(older, rules("1980-01-01"))
    }

    @Test fun bornOnALeapDayTurnsOlderOnTheFirstOfMarch() {
        assertEquals(child, rules("2012-02-29", LocalDate.of(2025, 2, 28)))
        assertEquals(teen, rules("2012-02-29", LocalDate.of(2025, 3, 1)))
    }

    @Test fun readsARealDate() {
        assertEquals(LocalDate.of(1990, 3, 7), parseBirthDate("7", "03", "1990", today))
        assertEquals(LocalDate.of(1990, 3, 7), parseBirthDate("۷", "٣", "۱۹۹۰", today))
        assertEquals(today, parseBirthDate("4", "12", "2026", today))
    }

    @Test fun refusesWhatIsNoBirthDate() {
        assertNull(parseBirthDate("31", "2", "2000", today))
        assertNull(parseBirthDate("5", "12", "2026", today))
        assertNull(parseBirthDate("1", "1", "90", today))
        assertNull(parseBirthDate("1", "1", "1370", today))
        assertNull(parseBirthDate("", "1", "2000", today))
    }
}
