package nl.nedfa.data

import java.net.URI
import java.time.Instant
import java.time.ZoneId

/** The same Dutch / Persian event content and dates as the native iPhone experience. */
data class HolidayPhrase(val nl: String, val fa: String)
data class HolidayChoice(val line: HolidayPhrase, val reply: HolidayPhrase)
data class HolidayTurn(val question: HolidayPhrase, val choices: List<HolidayChoice>)
data class HolidayChapter(val id: String, val title: String, val subtitle: String, val turns: List<HolidayTurn>)
data class HolidayQuestion(val prompt: String, val fa: String, val choices: List<String>, val correct: Int)

object HolidayContent {
    fun isEventUrl(value: String): Boolean {
        val uri = runCatching { URI(value) }.getOrNull() ?: return false
        return uri.scheme.equals("nl.nedfa", ignoreCase = true) &&
            uri.rawAuthority.equals("feestdagen", ignoreCase = true) &&
            (uri.rawPath.isNullOrEmpty() || uri.rawPath == "/") &&
            uri.rawQuery == null && uri.rawFragment == null
    }

    fun isFeatured(now: Instant = Instant.now()): Boolean {
        val date = now.atZone(ZoneId.of("Europe/Amsterdam")).toLocalDate()
        return (date.monthValue == 12 && date.dayOfMonth >= 20) ||
            (date.monthValue == 1 && date.dayOfMonth <= 4)
    }

    val christmas = listOf(
        HolidayPhrase("Kerstmis", "کریسمس"),
        HolidayPhrase("de kerstboom", "درخت کریسمس"),
        HolidayPhrase("de kerstman", "بابانوئل"),
        HolidayPhrase("het kerstcadeau", "هدیه کریسمس"),
        HolidayPhrase("het kerstdiner", "شام کریسمس"),
        HolidayPhrase("Fijne kerstdagen!", "کریسمس مبارک!"),
        HolidayPhrase("Fijne feestdagen!", "تعطیلات خوبی داشته باشی!"),
        HolidayPhrase("Wat doen jullie met kerst?", "برای کریسمس چه کار می‌کنید؟"),
        HolidayPhrase("We eten samen met de familie.", "با خانواده با هم غذا می‌خوریم."),
        HolidayPhrase("Wat een mooie kerstboom!", "چه درخت کریسمس قشنگی!")
    )

    val newYear = listOf(
        HolidayPhrase("Oudejaarsavond", "شب آخر سال"),
        HolidayPhrase("Nieuwjaarsdag", "روز اول سال نو"),
        HolidayPhrase("de oliebol", "شیرینی گرد سرخ‌شدهٔ هلندی"),
        HolidayPhrase("het vuurwerk", "آتش‌بازی"),
        HolidayPhrase("aftellen", "شمارش معکوس کردن"),
        HolidayPhrase("middernacht", "نیمه‌شب"),
        HolidayPhrase("proosten", "به سلامتی نوشیدن"),
        HolidayPhrase("het goede voornemen", "تصمیم یا هدف خوب برای سال نو"),
        HolidayPhrase("Gelukkig nieuwjaar!", "سال نو مبارک!"),
        HolidayPhrase("De beste wensen!", "بهترین آرزوها برای سال نو!"),
        HolidayPhrase("Proost!", "به سلامتی!"),
        HolidayPhrase("Tot volgend jaar!", "تا سال دیگه!")
    )

    val chapters = listOf(
        HolidayChapter("invitation", "De uitnodiging", "یک دعوت دوستانه", listOf(
            HolidayTurn(HolidayPhrase("Kom je op oudejaarsavond bij ons?", "شب سال نو میای خونهٔ ما؟"), listOf(
                HolidayChoice(HolidayPhrase("Ja, gezellig! Hoe laat?", "آره، چه خوب! ساعت چند؟"), HolidayPhrase("Om acht uur. Tot dan!", "ساعت هشت. تا اون موقع!")),
                HolidayChoice(HolidayPhrase("Leuk! Mag ik iets meenemen?", "چه خوب! چیزی با خودم بیارم؟"), HolidayPhrase("Graag, neem iets lekkers mee.", "با کمال میل، یه چیز خوشمزه بیار."))
            )),
            HolidayTurn(HolidayPhrase("Wat neem je mee?", "چی با خودت میاری؟"), listOf(
                HolidayChoice(HolidayPhrase("Ik neem oliebollen mee.", "اولی‌بولن میارم."), HolidayPhrase("Heerlijk, dank je!", "عالیه، مرسی!")),
                HolidayChoice(HolidayPhrase("Ik neem iets te drinken mee.", "یه چیزی برای نوشیدن میارم."), HolidayPhrase("Prima, tot vanavond!", "عالیه، تا امشب!"))
            ))
        )),
        HolidayChapter("table", "Aan tafel", "سر میز مهمونی", listOf(
            HolidayTurn(HolidayPhrase("Wil je nog een oliebol?", "یه اولی‌بول دیگه می‌خوای؟"), listOf(
                HolidayChoice(HolidayPhrase("Ja, graag!", "بله، ممنون!"), HolidayPhrase("Alsjeblieft. Eet smakelijk!", "بفرما. نوش جان!")),
                HolidayChoice(HolidayPhrase("Nee, dank je. Ik zit vol.", "نه، ممنون. سیرم."), HolidayPhrase("Geen probleem!", "اشکالی نداره!"))
            )),
            HolidayTurn(HolidayPhrase("Heb je goede voornemens?", "برای سال نو هدفی داری؟"), listOf(
                HolidayChoice(HolidayPhrase("Ik wil beter Nederlands spreken.", "می‌خوام هلندی رو بهتر صحبت کنم."), HolidayPhrase("Wat een mooi doel!", "چه هدف خوبی!")),
                HolidayChoice(HolidayPhrase("Ik wil meer sporten.", "می‌خوام بیشتر ورزش کنم."), HolidayPhrase("Goed idee!", "ایدهٔ خوبیه!"))
            ))
        )),
        HolidayChapter("midnight", "Bijna twaalf!", "شمارش معکوس و جشن", listOf(
            HolidayTurn(HolidayPhrase("Het is bijna twaalf uur. Tel je mee?", "تقریباً ساعت دوازده‌ست. با ما می‌شمری؟"), listOf(
                HolidayChoice(HolidayPhrase("Ja! Drie, twee, één!", "آره! سه، دو، یک!"), HolidayPhrase("Gelukkig nieuwjaar!", "سال نو مبارک!")),
                HolidayChoice(HolidayPhrase("Natuurlijk, laten we aftellen!", "حتماً، بیا شمارش معکوس کنیم!"), HolidayPhrase("Drie, twee, één!", "سه، دو، یک!"))
            )),
            HolidayTurn(HolidayPhrase("Gelukkig nieuwjaar!", "سال نو مبارک!"), listOf(
                HolidayChoice(HolidayPhrase("Jij ook! De beste wensen!", "تو هم همین‌طور! بهترین آرزوها!"), HolidayPhrase("Dank je. Proost!", "مرسی. به سلامتی!")),
                HolidayChoice(HolidayPhrase("Dank je, een heel fijn nieuwjaar!", "مرسی، سال نوی خیلی خوبی داشته باشی!"), HolidayPhrase("Voor jou ook!", "برای تو هم همین‌طور!"))
            ))
        ))
    )

    val questions = listOf(
        HolidayQuestion("Het is 25 december. Wat zeg je?", "۲۵ دسامبره. چی می‌گی؟", listOf("Gelukkig nieuwjaar!", "Fijne kerstdagen!", "Eet smakelijk!"), 1),
        HolidayQuestion("Je zit vol. Wat zeg je?", "سیر شدی. مؤدبانه چی می‌گی؟", listOf("Nee, dank je. Ik zit vol.", "Hoe laat begint het?", "Ja, graag nog één!"), 0),
        HolidayQuestion("Het is middernacht op 31 december.", "نیمه‌شب سال نو شده. چی می‌گی؟", listOf("Tot morgen!", "Fijne kerstdagen!", "Gelukkig nieuwjaar!"), 2)
    )
}
