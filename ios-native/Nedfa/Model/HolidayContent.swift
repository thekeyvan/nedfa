import Foundation

struct HolidayPhrase: Identifiable {
    let nl: String
    let fa: String
    var id: String { nl }
}

struct HolidayChoice {
    let line: HolidayPhrase
    let reply: HolidayPhrase
}

struct HolidayTurn {
    let question: HolidayPhrase
    let choices: [HolidayChoice]
}

struct HolidayChapter: Identifiable {
    let id: String
    let title: String
    let subtitle: String
    let turns: [HolidayTurn]
}

enum HolidayContent {
    static func isEventURL(_ url: URL) -> Bool {
        url.scheme?.lowercased() == "nl.nedfa" && url.host?.lowercased() == "feestdagen"
            && (url.path.isEmpty || url.path == "/") && url.query == nil
    }

    static func isFeatured(on date: Date = Date()) -> Bool {
        var calendar = Calendar(identifier: .gregorian)
        calendar.timeZone = TimeZone(identifier: "Europe/Amsterdam") ?? .current
        let parts = calendar.dateComponents([.month, .day], from: date)
        return (parts.month == 12 && (parts.day ?? 0) >= 20)
            || (parts.month == 1 && (parts.day ?? 32) <= 4)
    }

    static let christmas: [HolidayPhrase] = [
        .init(nl: "Kerstmis", fa: "کریسمس"),
        .init(nl: "de kerstboom", fa: "درخت کریسمس"),
        .init(nl: "de kerstman", fa: "بابانوئل"),
        .init(nl: "het kerstcadeau", fa: "هدیه کریسمس"),
        .init(nl: "het kerstdiner", fa: "شام کریسمس"),
        .init(nl: "Fijne kerstdagen!", fa: "کریسمس مبارک!"),
        .init(nl: "Fijne feestdagen!", fa: "تعطیلات خوبی داشته باشی!"),
        .init(nl: "Wat doen jullie met kerst?", fa: "برای کریسمس چه کار می‌کنید؟"),
        .init(nl: "We eten samen met de familie.", fa: "با خانواده با هم غذا می‌خوریم."),
        .init(nl: "Wat een mooie kerstboom!", fa: "چه درخت کریسمس قشنگی!")
    ]

    static let newYear: [HolidayPhrase] = [
        .init(nl: "Oudejaarsavond", fa: "شب آخر سال"),
        .init(nl: "Nieuwjaarsdag", fa: "روز اول سال نو"),
        .init(nl: "de oliebol", fa: "شیرینی گرد سرخ‌شدهٔ هلندی"),
        .init(nl: "het vuurwerk", fa: "آتش‌بازی"),
        .init(nl: "aftellen", fa: "شمارش معکوس کردن"),
        .init(nl: "middernacht", fa: "نیمه‌شب"),
        .init(nl: "proosten", fa: "به سلامتی نوشیدن"),
        .init(nl: "het goede voornemen", fa: "تصمیم یا هدف خوب برای سال نو"),
        .init(nl: "Gelukkig nieuwjaar!", fa: "سال نو مبارک!"),
        .init(nl: "De beste wensen!", fa: "بهترین آرزوها برای سال نو!"),
        .init(nl: "Proost!", fa: "به سلامتی!"),
        .init(nl: "Tot volgend jaar!", fa: "تا سال دیگه!")
    ]

    static let chapters: [HolidayChapter] = [
        .init(id: "invitation", title: "De uitnodiging", subtitle: "یک دعوت دوستانه",
              turns: [
                turn("Kom je op oudejaarsavond bij ons?", "شب سال نو میای خونهٔ ما؟",
                     ("Ja, gezellig! Hoe laat?", "آره، چه خوب! ساعت چند؟", "Om acht uur. Tot dan!", "ساعت هشت. تا اون موقع!"),
                     ("Leuk! Mag ik iets meenemen?", "چه خوب! چیزی با خودم بیارم؟", "Graag, neem iets lekkers mee.", "با کمال میل، یه چیز خوشمزه بیار.")),
                turn("Wat neem je mee?", "چی با خودت میاری؟",
                     ("Ik neem oliebollen mee.", "اولی‌بولن میارم.", "Heerlijk, dank je!", "عالیه، مرسی!"),
                     ("Ik neem iets te drinken mee.", "یه چیزی برای نوشیدن میارم.", "Prima, tot vanavond!", "عالیه، تا امشب!"))
              ]),
        .init(id: "table", title: "Aan tafel", subtitle: "سر میز مهمونی",
              turns: [
                turn("Wil je nog een oliebol?", "یه اولی‌بول دیگه می‌خوای؟",
                     ("Ja, graag!", "بله، ممنون!", "Alsjeblieft. Eet smakelijk!", "بفرما. نوش جان!"),
                     ("Nee, dank je. Ik zit vol.", "نه، ممنون. سیرم.", "Geen probleem!", "اشکالی نداره!")),
                turn("Heb je goede voornemens?", "برای سال نو هدفی داری؟",
                     ("Ik wil beter Nederlands spreken.", "می‌خوام هلندی رو بهتر صحبت کنم.", "Wat een mooi doel!", "چه هدف خوبی!"),
                     ("Ik wil meer sporten.", "می‌خوام بیشتر ورزش کنم.", "Goed idee!", "ایدهٔ خوبیه!"))
              ]),
        .init(id: "midnight", title: "Bijna twaalf!", subtitle: "شمارش معکوس و جشن",
              turns: [
                turn("Het is bijna twaalf uur. Tel je mee?", "تقریباً ساعت دوازده‌ست. با ما می‌شمری؟",
                     ("Ja! Drie, twee, één!", "آره! سه، دو، یک!", "Gelukkig nieuwjaar!", "سال نو مبارک!"),
                     ("Natuurlijk, laten we aftellen!", "حتماً، بیا شمارش معکوس کنیم!", "Drie, twee, één!", "سه، دو، یک!")),
                turn("Gelukkig nieuwjaar!", "سال نو مبارک!",
                     ("Jij ook! De beste wensen!", "تو هم همین‌طور! بهترین آرزوها!", "Dank je. Proost!", "مرسی. به سلامتی!"),
                     ("Dank je, een heel fijn nieuwjaar!", "مرسی، سال نوی خیلی خوبی داشته باشی!", "Voor jou ook!", "برای تو هم همین‌طور!"))
              ])
    ]

    private static func turn(_ question: String, _ translation: String,
                             _ first: (String, String, String, String),
                             _ second: (String, String, String, String)) -> HolidayTurn {
        func choice(_ item: (String, String, String, String)) -> HolidayChoice {
            .init(line: .init(nl: item.0, fa: item.1), reply: .init(nl: item.2, fa: item.3))
        }
        return .init(question: .init(nl: question, fa: translation), choices: [choice(first), choice(second)])
    }
}
