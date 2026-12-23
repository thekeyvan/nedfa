import SwiftUI
import AVFoundation
import Observation

@MainActor @Observable
final class HolidayPresentation {
    static let shared = HolidayPresentation()
    var isPresented = false

    func open() {
        Haptics.tap()
        isPresented = true
    }
}

@MainActor
final class HolidaySpeech {
    private let synthesizer = AVSpeechSynthesizer()

    func play(_ text: String) {
        stop()
        if Audio.shared.has(text) {
            Audio.shared.play(text)
        } else {
            guard let voice = AVSpeechSynthesisVoice(language: "nl-NL") else { return }
            try? AVAudioSession.sharedInstance().setActive(true)
            let utterance = AVSpeechUtterance(string: text)
            utterance.voice = voice
            utterance.rate = AVSpeechUtteranceDefaultSpeechRate * 0.87
            synthesizer.speak(utterance)
        }
    }

    func stop() {
        Audio.shared.stop()
        synthesizer.stopSpeaking(at: .immediate)
    }
}

struct HolidayView: View {
    private enum Part: String, CaseIterable {
        case story = "Verhaal", christmas = "Kerst", newYear = "Oud & nieuw", quiz = "Quiz"
    }

    @Environment(\.dismiss) private var dismiss
    @State private var part: Part = .story
    @State private var speech = HolidaySpeech()

    var body: some View {
        NavigationStack {
            ScrollView {
                VStack(alignment: .leading, spacing: 16) {
                    if part != .story { HolidayArt(chapter: part == .christmas ? "christmas" : "midnight") }
                    VStack(alignment: .leading, spacing: 5) {
                        Eyebrow("Feestdagen · Nederlands A1–A2", color: .goldInk)
                        Text(title).font(.game(29, .black)).accessibilityAddTraits(.isHeader)
                        Persian(text: subtitle, font: .subheadline)
                    }
                    Picker("Onderdeel", selection: $part) {
                        ForEach(Part.allCases, id: \.self) { Text($0.rawValue).tag($0) }
                    }.pickerStyle(.segmented)
                    .padding(6)
                    .background(Color.surface, in: RoundedRectangle(cornerRadius: 16))
                    switch part {
                    case .story:
                        HolidayStory(speech: speech, review: { part = .newYear })
                    case .christmas:
                        phrases(HolidayContent.christmas)
                    case .newYear:
                        phrases(HolidayContent.newYear)
                    case .quiz:
                        HolidayQuiz(speech: speech)
                    }
                }
                .padding(20)
                .padding(.bottom, 20)
            }
            .id(part)
            .gameBackground()
            .navigationTitle("Feestdagen")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .cancellationAction) {
                    Button { dismiss() } label: { Image(systemName: "xmark.circle.fill").font(.title2).foregroundStyle(.secondary) }
                        .accessibilityLabel("Sluiten")
                }
            }
        }
        .onChange(of: part) { _, _ in speech.stop() }
        .onDisappear { speech.stop() }
        .accessibilityIdentifier("holiday-screen")
    }

    private var title: String {
        switch part {
        case .story: "Jouw eerste oud & nieuw"
        case .christmas: "Kerst in Nederland"
        case .newYear: "Oud & nieuw"
        case .quiz: "Wat weet je nog?"
        }
    }

    private var subtitle: String {
        switch part {
        case .story: "به مهمونی سال نو دعوت شدی! دیالوگت رو خودت انتخاب کن."
        case .christmas: "واژه‌ها و جمله‌های کاربردی برای کریسمس"
        case .newYear: "آمادهٔ شب سال نو و تبریک گفتن به هلندی شو."
        case .quiz: "عبارت مناسب هر موقعیت رو انتخاب کن."
        }
    }

    private func phrases(_ list: [HolidayPhrase]) -> some View {
        VStack(spacing: 0) {
            ForEach(list) { phrase in
                HolidayLine(phrase: phrase, speech: speech)
                    .padding(.vertical, 12)
                if phrase.id != list.last?.id { Divider() }
            }
        }
        .card(padding: 14)
    }
}

struct HolidayLine: View {
    let phrase: HolidayPhrase
    let speech: HolidaySpeech

    var body: some View {
        HStack(alignment: .top, spacing: 10) {
            VStack(alignment: .leading, spacing: 5) {
                Text(phrase.nl).font(.body.weight(.semibold))
                    .fixedSize(horizontal: false, vertical: true)
                Persian(text: phrase.fa, font: .subheadline)
            }
            Spacer(minLength: 0)
            Button { speech.play(phrase.nl) } label: {
                Image(systemName: "speaker.wave.2.fill")
                    .font(.system(size: 16, weight: .semibold))
                    .frame(width: 44, height: 44)
                    .foregroundStyle(Color.sky)
                    .background(Color.sky.opacity(0.12), in: Circle())
            }
            .buttonStyle(.plain)
            .accessibilityLabel("Luister: \(phrase.nl)")
        }
    }
}

private struct HolidayStory: View {
    let speech: HolidaySpeech
    let review: () -> Void
    @State private var chapter = 0
    @State private var turn = 0
    @State private var selected: Int?
    @State private var complete = false

    private var current: HolidayChapter { HolidayContent.chapters[chapter] }
    private var dialogue: HolidayTurn { current.turns[turn] }
    private var step: Int { chapter * 2 + turn + 1 }

    var body: some View {
        VStack(alignment: .leading, spacing: 14) {
            if complete {
                HolidayArt(chapter: "midnight")
                Text("Gelukkig nieuwjaar!").font(.game(28, .black))
                Persian(text: "آفرین! هر سه موقعیت رو به هلندی پشت سر گذاشتی.", font: .body, color: .primary)
                Button(action: review) { Label("Bekijk de woorden", systemImage: "book.fill") }.buttonStyle(GameButtonStyle())
                Button("Speel opnieuw", action: restart)
                    .buttonStyle(GameButtonStyle(color: .surface, edge: .edge, foreground: .brand))
            } else {
                HStack {
                    Eyebrow("Scène \(chapter + 1) van 3")
                    Spacer()
                    Text("\(step)/6").font(.game(15, .heavy)).foregroundStyle(.secondary)
                }
                ThickProgress(value: Double(step - 1) / 6, color: .mint)
                HolidayArt(chapter: current.id)
                VStack(alignment: .leading, spacing: 4) {
                    Text(current.title).font(.game(23, .black))
                    Persian(text: current.subtitle)
                }
                VStack(alignment: .leading, spacing: 8) {
                    HolidaySpeaker(name: "Mila", pose: .wave, color: .brand)
                    HolidayLine(phrase: dialogue.question, speech: speech)
                }.card(padding: 14)
                Eyebrow("Wat zeg jij?")
                ForEach(dialogue.choices.indices, id: \.self) { index in
                    choiceButton(index)
                }
                if let selected {
                    VStack(alignment: .leading, spacing: 8) {
                        HolidaySpeaker(name: "Mila · reactie", pose: .cheer, color: .success)
                        HolidayLine(phrase: dialogue.choices[selected].reply, speech: speech)
                    }.card(padding: 14)
                    Button(action: next) {
                        Label(step == 6 ? "Vier het nieuwe jaar!" : "Verder", systemImage: "arrow.right")
                    }
                    .buttonStyle(GameButtonStyle())
                    .accessibilityIdentifier("holiday-next")
                }
            }
        }
        .onChange(of: step) { _, _ in speech.stop() }
    }

    private func choiceButton(_ index: Int) -> some View {
        let choice = dialogue.choices[index]
        return Button {
            Haptics.tap()
            selected = index
            speech.play(choice.line.nl)
        } label: {
            HStack(alignment: .top, spacing: 10) {
                Image(systemName: selected == index ? "checkmark.circle.fill" : "bubble.left.fill")
                    .foregroundStyle(selected == index ? Color.success : Color.brand)
                VStack(alignment: .leading, spacing: 5) {
                    Text(choice.line.nl).font(.game(17, .bold)).foregroundStyle(.primary)
                        .multilineTextAlignment(.leading)
                    Persian(text: choice.line.fa)
                }
                Spacer(minLength: 0)
            }
            .padding(13)
        }
        .buttonStyle(PressableTile(fill: selected == index ? .mintSoft : .surface))
        .disabled(selected != nil)
        .accessibilityIdentifier("holiday-choice-\(index)")
    }

    private func next() {
        speech.stop()
        selected = nil
        if turn + 1 < current.turns.count { turn += 1 }
        else if chapter + 1 < HolidayContent.chapters.count { chapter += 1; turn = 0 }
        else { complete = true }
    }

    private func restart() {
        speech.stop()
        chapter = 0
        turn = 0
        selected = nil
        complete = false
    }
}

private struct HolidaySpeaker: View {
    let name: String
    let pose: MascotPose
    let color: Color

    var body: some View {
        HStack(spacing: 8) {
            MascotActor(pose: pose, size: 44, shadow: false)
                .background(Color.butterSoft, in: RoundedRectangle(cornerRadius: 13))
            Eyebrow(name, color: color)
            Spacer()
        }
    }
}
