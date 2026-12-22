import SwiftUI

enum HolidayPalette {
    static let pine = Color(red: 0.06, green: 0.29, blue: 0.23)
    static let midnight = Color(red: 0.08, green: 0.13, blue: 0.30)
    static let gold = Color(red: 1, green: 0.81, blue: 0.42)
    static let berry = Color(red: 0.72, green: 0.17, blue: 0.24)
}

struct HolidayArt: View {
    var chapter: String = "christmas"
    var compact = false

    private var isMidnight: Bool { chapter == "midnight" }
    private var ornaments: String {
        switch chapter {
        case "invitation": return "🏠"
        case "table": return "☕️"
        case "midnight": return "🥂"
        default: return "🎄"
        }
    }

    var body: some View {
        ZStack {
            LinearGradient(colors: isMidnight
                           ? [HolidayPalette.midnight, Color.navy]
                           : [HolidayPalette.pine, HolidayPalette.midnight],
                           startPoint: .topLeading, endPoint: .bottomTrailing)
            Circle().fill(HolidayPalette.gold.opacity(0.13)).frame(width: 180).offset(x: 120, y: -70)
            Circle().fill(.white.opacity(0.06)).frame(width: 190).offset(x: -125, y: 120)
            HolidayParticles(fireworks: isMidnight)
            HStack(alignment: .bottom, spacing: 15) {
                if chapter == "christmas" {
                    Text("🎄").font(.system(size: compact ? 72 : 98))
                    Text("🎁").font(.system(size: compact ? 42 : 55)).offset(y: 8)
                } else {
                    HolidayCharacter(shirt: HolidayPalette.berry, hair: Color(red: 0.28, green: 0.16, blue: 0.12), hat: chapter == "invitation")
                    VStack(spacing: 0) {
                        if isMidnight {
                            Text("00:00").font(.game(18, .black)).foregroundStyle(HolidayPalette.gold).monospacedDigit()
                        }
                        Text(ornaments).font(.system(size: 44))
                    }.offset(y: -14)
                    HolidayCharacter(shirt: Color.sky, hair: Color(red: 0.14, green: 0.09, blue: 0.07), hat: false)
                }
            }
            .padding(.bottom, 8)
            .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .center)
            if chapter == "christmas" {
                VStack {
                    HStack { Spacer(); Text("🎅🏼").font(.system(size: compact ? 34 : 43)).rotationEffect(.degrees(9)) }
                    Spacer()
                }.padding(12)
            }
        }
        .frame(height: compact ? 130 : 174)
        .clipShape(RoundedRectangle(cornerRadius: 24))
        .accessibilityHidden(true)
    }
}

private struct HolidayCharacter: View {
    let shirt: Color
    let hair: Color
    let hat: Bool

    var body: some View {
        VStack(spacing: -5) {
            ZStack(alignment: .top) {
                RoundedRectangle(cornerRadius: 24).fill(hair).frame(width: 55, height: 61)
                RoundedRectangle(cornerRadius: 19).fill(Color(red: 0.96, green: 0.72, blue: 0.53))
                    .frame(width: 49, height: 48).offset(y: 10)
                HStack(spacing: 13) {
                    Circle().fill(HolidayPalette.midnight).frame(width: 4, height: 5)
                    Circle().fill(HolidayPalette.midnight).frame(width: 4, height: 5)
                }.offset(y: 29)
                Capsule().fill(Color(red: 0.60, green: 0.25, blue: 0.20))
                    .frame(width: 13, height: 3).offset(y: 43)
                if hat {
                    RoundedRectangle(cornerRadius: 10).fill(HolidayPalette.berry).frame(width: 58, height: 17)
                        .overlay(alignment: .bottom) { Capsule().fill(.white).frame(height: 7) }
                    Circle().fill(.white).frame(width: 10).offset(x: 19, y: -7)
                }
            }
            RoundedRectangle(cornerRadius: 24).fill(shirt).frame(width: 77, height: 52)
                .overlay(alignment: .top) {
                    Capsule().fill(.white.opacity(0.7)).frame(width: 29, height: 7).padding(.top, 6)
                }
        }
        .shadow(color: .black.opacity(0.22), radius: 5, y: 4)
    }
}

struct HolidayParticles: View {
    let fireworks: Bool
    @Environment(\.accessibilityReduceMotion) private var reduceMotion

    var body: some View {
        TimelineView(.animation(minimumInterval: 1.0 / 24, paused: reduceMotion)) { timeline in
            Canvas { context, size in
                let t = reduceMotion ? 1.0 : timeline.date.timeIntervalSinceReferenceDate
                if fireworks {
                    for burst in 0..<3 {
                        let phase = (t / 2.8 + Double(burst) * 0.33).truncatingRemainder(dividingBy: 1)
                        let center = CGPoint(x: size.width * (0.18 + CGFloat(burst) * 0.32),
                                             y: size.height * (burst == 1 ? 0.18 : 0.32))
                        let radius = CGFloat(phase) * 41
                        let colors = [HolidayPalette.gold, Color.mint, Color.pink]
                        for point in 0..<14 {
                            let a = Double(point) * .pi / 7
                            let length = radius * CGFloat(0.75 + Double(point % 3) * 0.12)
                            let end = CGPoint(x: center.x + CGFloat(cos(a)) * length, y: center.y + CGFloat(sin(a)) * length)
                            let start = CGPoint(x: center.x + CGFloat(cos(a)) * length * 0.65, y: center.y + CGFloat(sin(a)) * length * 0.65)
                            var path = Path()
                            path.move(to: start)
                            path.addLine(to: end)
                            context.stroke(path, with: .color(colors[burst].opacity(max(0.15, 1 - phase))), style: StrokeStyle(lineWidth: 2, lineCap: .round))
                        }
                    }
                } else {
                    for index in 0..<33 {
                        let seed = Double(index * 17 % 31) / 31
                        let speed = 0.04 + Double(index % 5) * 0.011
                        let drift = sin(t * 0.8 + Double(index)) * 0.025
                        let x = size.width * CGFloat(seed + drift)
                        let y = size.height * CGFloat((Double(index) / 33 + t * speed).truncatingRemainder(dividingBy: 1))
                        let d = CGFloat(2 + index % 4)
                        context.fill(Path(ellipseIn: CGRect(x: x, y: y, width: d, height: d)), with: .color(.white.opacity(0.35 + Double(index % 3) * 0.16)))
                    }
                }
            }
        }
        .allowsHitTesting(false)
        .accessibilityHidden(true)
    }
}

struct HolidayHomeBanner: View {
    let open: () -> Void
    var body: some View {
        Button(action: open) {
            VStack(alignment: .leading, spacing: 12) {
                HolidayArt(compact: true)
                Eyebrow("Feestdagen · A1–A2", color: .goldInk)
                Text("Jouw eerste oud & nieuw").font(.game(23, .black)).foregroundStyle(Color.primary)
                Persian(text: "کریسمس و سال نو را با یک داستان یاد بگیر.")
                HStack {
                    Text("Start de feestdagen").font(.game(16, .heavy))
                    Spacer()
                    Image(systemName: "arrow.right.circle.fill").font(.title2)
                }.foregroundStyle(Color.brand)
            }.padding(12)
        }
        .buttonStyle(PressableTile())
        .accessibilityIdentifier("holiday-banner")
    }
}
