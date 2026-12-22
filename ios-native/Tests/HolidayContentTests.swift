import Foundation

@main
struct HolidayContentTests {
    static func main() {
        let positive = [
            "nl.nedfa://feestdagen",
            "nl.nedfa://feestdagen/"
        ]
        for value in positive {
            precondition(HolidayContent.isEventURL(URL(string: value)!))
        }
        let negative = [
            "nl.nedfa://auth?code=example",
            "nl.nedfa://feestdagen?code=example",
            "https://nedfa.nl/feestdagen",
            "nl.nedfa://feestdagen/other"
        ]
        for value in negative {
            precondition(!HolidayContent.isEventURL(URL(string: value)!))
        }
        let formatter = ISO8601DateFormatter()
        func date(_ value: String) -> Date { formatter.date(from: value)! }
        precondition(!HolidayContent.isFeatured(on: date("2026-12-19T22:59:59Z")))
        precondition(HolidayContent.isFeatured(on: date("2026-12-19T23:00:00Z")))
        precondition(HolidayContent.isFeatured(on: date("2027-01-04T22:59:59Z")))
        precondition(!HolidayContent.isFeatured(on: date("2027-01-04T23:00:00Z")))
        precondition(HolidayContent.chapters.count == 3)
        precondition(HolidayContent.chapters.flatMap(\.turns).count == 6)
        for turn in HolidayContent.chapters.flatMap(\.turns) {
            precondition(turn.choices.count == 2)
            precondition(turn.choices.allSatisfy { !$0.line.fa.isEmpty && !$0.reply.fa.isEmpty })
        }
        precondition(HolidayContent.christmas.count == 10 && HolidayContent.newYear.count == 12)
        print("Holiday routing, seasonal dates and content passed.")
    }
}
