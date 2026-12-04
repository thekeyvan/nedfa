package nl.nedfa.data

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.time.LocalDate
import java.time.Period

/** What the app offers at an age (Google Play Families). Without an answer to the age question: nothing of this. */
data class AgeRules(
    /** Google sign-in and linking. */
    val account: Boolean,
    /** Free text sent to us. */
    val feedback: Boolean,
    /** The news, the other learning sites and every other link that leaves the app, except Privacy. */
    val outsideLinks: Boolean,
) {
    companion object {
        fun of(birth: LocalDate?, today: LocalDate): AgeRules {
            val years = birth?.let { Period.between(it, today).years } ?: -1
            return AgeRules(account = years >= 16, feedback = years >= 16, outsideLinks = years >= 13)
        }
    }
}

/** The typed birth date, or null when it isn't a real date of someone alive today. Persian and Arabic digits count too. */
fun parseBirthDate(day: String, month: String, year: String, today: LocalDate): LocalDate? {
    if (year.length != 4) return null
    val date = runCatching { LocalDate.of(year.toInt(), month.toInt(), day.toInt()) }.getOrNull() ?: return null
    return date.takeIf { !it.isAfter(today) && it.isAfter(today.minusYears(120)) }
}

/**
 * The answer to the age question. Only on this phone and never sent. It has its own file, so wiping progress or
 * deleting the account leaves it, and it is asked only once.
 */
object Age {
    private lateinit var store: SharedPreferences
    var birth by mutableStateOf<LocalDate?>(null); private set

    val known get() = birth != null
    val rules get() = AgeRules.of(birth, LocalDate.now())

    fun init(context: Context) {
        store = context.getSharedPreferences("nedfa.age", Context.MODE_PRIVATE)
        birth = store.getString("birth", null)?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
    }

    fun answer(date: LocalDate) {
        if (known) return
        birth = date
        store.edit().putString("birth", date.toString()).apply()
    }
}
