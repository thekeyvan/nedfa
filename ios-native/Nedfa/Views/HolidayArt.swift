import SwiftUI

struct HolidayArt: View {
    var chapter: String = "christmas"
    var compact = false

    private var isMidnight: Bool { chapter == "midnight" }

    var body: some View {
        GeometryReader { proxy in
            let size = min(proxy.size.height * 0.83, proxy.size.width * 0.39)
            ZStack {
                Color.navy
                Circle().fill(.white.opacity(0.06)).frame(width: 200).offset(x: 125, y: -70)
                Circle().fill(.white.opacity(0.04)).frame(width: 180).offset(x: -125, y: 100)
                HolidayParticles(fireworks: isMidnight)
                if isMidnight {
                    midnight(size: size)
                } else if chapter == "christmas" {
                    HStack(alignment: .bottom, spacing: 3) {
                        HolidayTree().frame(width: size * 0.79, height: size)
                        MascotActor(pose: .wave, size: size * 1.16)
                    }
                    .frame(maxWidth: .infinity, maxHeight: .infinity)
                } else {
                    HStack(spacing: 10) {
                        Art(name: chapter == "invitation" ? "themes/wonen" : "themes/eten-drinken",
                            size: size, corner: 24)
                        MascotActor(pose: chapter == "invitation" ? .wave : .idle, size: size)
                    }
                }
            }
        }
        .frame(height: compact ? 122 : 170)
        .clipShape(RoundedRectangle(cornerRadius: 24, style: .continuous))
        .accessibilityHidden(true)
    }

    private func midnight(size: CGFloat) -> some View {
        ZStack(alignment: .top) {
            HStack(spacing: 0) {
                MascotActor(pose: .cheer, size: size)
                    .rotationEffect(.degrees(-5))
                MascotActor(pose: .wave, size: size)
                    .rotationEffect(.degrees(5))
            }
            .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .bottom)
            Text("00:00")
                .font(.game(19, .black)).monospacedDigit()
                .foregroundStyle(Color.navy)
                .padding(.horizontal, 12).padding(.vertical, 6)
                .background(Color.butter, in: Capsule())
                .padding(.top, 9)
        }
    }
}

private struct HolidayTree: View {
    var body: some View {
        GeometryReader { proxy in
            let w = proxy.size.width
            let h = proxy.size.height
            ZStack {
                Ellipse().fill(.black.opacity(0.18))
                    .frame(width: w * 0.83, height: h * 0.09)
                    .position(x: w * 0.5, y: h * 0.91)
                RoundedRectangle(cornerRadius: 5)
                    .fill(Color.brandEdge)
                    .frame(width: w * 0.17, height: h * 0.20)
                    .position(x: w * 0.5, y: h * 0.82)
                tier(width: w * 0.95, height: h * 0.49)
                    .position(x: w * 0.5, y: h * 0.65)
                tier(width: w * 0.76, height: h * 0.48)
                    .position(x: w * 0.5, y: h * 0.46)
                tier(width: w * 0.53, height: h * 0.39)
                    .position(x: w * 0.5, y: h * 0.30)
                ornament(.butter, size: w * 0.13).position(x: w * 0.40, y: h * 0.39)
                ornament(.brand, size: w * 0.15).position(x: w * 0.65, y: h * 0.56)
                ornament(.cream, size: w * 0.12).position(x: w * 0.28, y: h * 0.67)
                ornament(.butter, size: w * 0.14).position(x: w * 0.55, y: h * 0.76)
                Image(systemName: "star.fill")
                    .font(.system(size: w * 0.26, weight: .heavy))
                    .foregroundStyle(Color.butter)
                    .shadow(color: Color.butter.opacity(0.4), radius: 5)
                    .position(x: w * 0.5, y: h * 0.12)
            }
        }
    }

    private func tier(width: CGFloat, height: CGFloat) -> some View {
        TreeTier()
            .fill(LinearGradient(colors: [.mint, .mintEdge], startPoint: .topLeading, endPoint: .bottomTrailing))
            .frame(width: width, height: height)
            .shadow(color: .black.opacity(0.16), radius: 2, y: 3)
    }

    private func ornament(_ color: Color, size: CGFloat) -> some View {
        Circle().fill(color.gradient)
            .overlay(alignment: .topLeading) {
                Circle().fill(.white.opacity(0.6)).frame(width: size * 0.24).padding(size * 0.19)
            }
            .frame(width: size, height: size)
            .shadow(color: .black.opacity(0.15), radius: 2, y: 2)
    }
}

private struct TreeTier: Shape {
    func path(in rect: CGRect) -> Path {
        let w = rect.width
        let h = rect.height
        var path = Path()
        path.move(to: CGPoint(x: w * 0.42, y: h * 0.08))
        path.addQuadCurve(to: CGPoint(x: w * 0.58, y: h * 0.08), control: CGPoint(x: w * 0.5, y: -h * 0.08))
        path.addLine(to: CGPoint(x: w * 0.97, y: h * 0.79))
        path.addQuadCurve(to: CGPoint(x: w * 0.87, y: h * 0.96), control: CGPoint(x: w * 1.06, y: h * 0.95))
        path.addQuadCurve(to: CGPoint(x: w * 0.13, y: h * 0.96), control: CGPoint(x: w * 0.5, y: h * 1.04))
        path.addQuadCurve(to: CGPoint(x: w * 0.03, y: h * 0.79), control: CGPoint(x: -w * 0.06, y: h * 0.95))
        path.closeSubpath()
        return path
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
                        let radius = CGFloat(phase) * 52
                        let colors = [Color.butter, Color.mint, Color.brand]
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
                    for index in 0..<22 {
                        let seed = Double(index * 17 % 31) / 31
                        let speed = 0.04 + Double(index % 5) * 0.011
                        let drift = sin(t * 0.8 + Double(index)) * 0.025
                        let x = size.width * CGFloat(seed + drift)
                        let y = size.height * CGFloat((Double(index) / 22 + t * speed).truncatingRemainder(dividingBy: 1))
                        let d = CGFloat(2 + index % 4)
                        context.fill(Path(ellipseIn: CGRect(x: x, y: y, width: d, height: d)), with: .color(.white.opacity(0.30 + Double(index % 3) * 0.16)))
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
            VStack(alignment: .leading, spacing: 10) {
                HolidayArt(compact: true)
                Eyebrow("Feestdagen · A1–A2", color: .goldInk)
                Text("Jouw eerste oud & nieuw").font(.game(23, .black)).foregroundStyle(Color.primary)
                Persian(text: "کریسمس و سال نو رو با یه داستان یاد بگیر.")
                HStack {
                    Text("Start de feestdagen").font(.game(16, .heavy))
                    Spacer()
                    Image(systemName: "arrow.right.circle.fill").font(.title2)
                }.foregroundStyle(Color.brand)
            }.padding(14)
        }
        .buttonStyle(PressableTile())
        .accessibilityIdentifier("holiday-banner")
    }
}
