package nl.nedfa.data

import java.time.Instant
import org.junit.Assert.*
import org.junit.Test

class HolidayContentTest {
    @Test fun amsterdamHolidayWindow() {
        val cases = mapOf(
            "2026-12-19T22:59:59Z" to false,
            "2026-12-19T23:00:00Z" to true,
            "2026-12-31T23:00:00Z" to true,
            "2027-01-04T22:59:59Z" to true,
            "2027-01-04T23:00:00Z" to false,
            "2027-08-01T00:00:00Z" to false,
        )
        cases.forEach { (date, expected) ->
            assertEquals(date, expected, HolidayContent.isFeatured(Instant.parse(date)))
        }
    }

    @Test fun eventDeepLinkIsNotAnAuthOrArbitraryLink() {
        listOf("nl.nedfa://feestdagen", "nl.nedfa://feestdagen/", "NL.NEDFA://FEESTDAGEN").forEach {
            assertTrue(it, HolidayContent.isEventUrl(it))
        }
        listOf("nl.nedfa://auth?code=secret", "nl.nedfa://feestdagen?code=secret", "nl.nedfa://feestdagen?",
            "nl.nedfa://feestdagen#x", "nl.nedfa://feestdagen/abc", "nl.nedfa://feestdagen:80",
            "nl.nedfa://x@feestdagen", "https://feestdagen", "nl.nedfa://feestdagen/%2e",
            "nl.nedfa://feestdagen.evil.org", "not a URI").forEach {
            assertFalse(it, HolidayContent.isEventUrl(it))
        }
    }

    @Test fun learningContentHasAllBilingualPhrasesAndStoryTurns() {
        assertEquals(10, HolidayContent.christmas.size)
        assertEquals(12, HolidayContent.newYear.size)
        assertEquals(listOf("invitation", "table", "midnight"), HolidayContent.chapters.map { it.id })
        assertEquals(6, HolidayContent.chapters.sumOf { it.turns.size })
        val phrases = HolidayContent.christmas + HolidayContent.newYear + HolidayContent.chapters.flatMap { chapter ->
            chapter.turns.flatMap { turn ->
                assertEquals(2, turn.choices.size)
                listOf(turn.question) + turn.choices.flatMap { listOf(it.line, it.reply) }
            }
        }
        phrases.forEach {
            assertTrue(it.nl.isNotBlank())
            assertTrue(it.fa.isNotBlank())
        }
        assertEquals(3, HolidayContent.questions.size)
        HolidayContent.questions.forEach { assertTrue(it.correct in it.choices.indices) }
    }
}
