import SwiftUI

struct HolidayQuiz: View {
    private struct Question {
        let prompt: String
        let fa: String
        let choices: [String]
        let correct: Int
    }
    private let questions: [Question] = [
        .init(prompt: "Het is 25 december. Wat zeg je?", fa: "۲۵ دسامبره. چی می‌گی؟",
              choices: ["Gelukkig nieuwjaar!", "Fijne kerstdagen!", "Eet smakelijk!"], correct: 1),
        .init(prompt: "Je zit vol. Wat zeg je?", fa: "سیر شدی. مؤدبانه چی می‌گی؟",
              choices: ["Nee, dank je. Ik zit vol.", "Hoe laat begint het?", "Ja, graag nog één!"], correct: 0),
        .init(prompt: "Het is middernacht op 31 december.", fa: "نیمه‌شب سال نو شده. چی می‌گی؟",
              choices: ["Tot morgen!", "Fijne kerstdagen!", "Gelukkig nieuwjaar!"], correct: 2)
    ]
    let speech: HolidaySpeech
    @State private var index = 0
    @State private var selected: Int?
    @State private var score = 0

    var body: some View {
        VStack(alignment: .leading, spacing: 14) {
            if index < questions.count {
                let question = questions[index]
                Eyebrow("Vraag \(index + 1) van \(questions.count)")
                ThickProgress(value: Double(index) / Double(questions.count))
                HStack(alignment: .center, spacing: 10) {
                    MascotActor(pose: selected == nil ? .think : selected == question.correct ? .cheer : .oops, size: 64)
                    Text(question.prompt).font(.game(21, .heavy))
                        .fixedSize(horizontal: false, vertical: true)
                }
                Persian(text: question.fa)
                ForEach(question.choices.indices, id: \.self) { i in
                    Button {
                        guard selected == nil else { return }
                        selected = i
                        if i == question.correct { score += 1 }
                        speech.play(question.choices[i])
                    } label: {
                        HStack(alignment: .center) {
                            Text(question.choices[i]).font(.game(17, .bold))
                                .multilineTextAlignment(.leading)
                            Spacer()
                            if selected != nil && (i == question.correct || i == selected) {
                                Image(systemName: i == question.correct ? "checkmark.circle.fill" : "xmark.circle.fill")
                                    .foregroundStyle(i == question.correct ? Color.success : Color.danger)
                            }
                        }.padding(14).foregroundStyle(Color.primary)
                    }
                    .buttonStyle(PressableTile(fill: selected == nil ? .surface : i == question.correct ? .mintSoft : i == selected ? .dangerSoft : .surface))
                    .disabled(selected != nil)
                }
                if let selected {
                    Persian(text: selected == question.correct ? "درسته، آفرین!" : "جواب درست رو ببین و یک بار دیگه گوش کن.", color: selected == question.correct ? .success : .danger)
                    if selected != question.correct {
                        Button { speech.play(question.choices[question.correct]) } label: {
                            Label("Luister naar het juiste antwoord", systemImage: "speaker.wave.2")
                        }.font(.subheadline)
                    }
                    Button {
                        speech.stop()
                        index += 1
                        self.selected = nil
                    } label: { Label("Verder", systemImage: "arrow.right") }.buttonStyle(GameButtonStyle())
                }
            } else {
                MascotActor(pose: .cheer, moment: .doubleHop, size: 110, stars: true)
                    .frame(maxWidth: .infinity)
                Text("\(score)/\(questions.count) goed!").font(.game(26, .black))
                Persian(text: "آفرین! دوباره تمرین کن تا همهٔ عبارت‌ها یادت بمونه.")
                Button("Opnieuw") { speech.stop(); index = 0; score = 0; selected = nil }
                    .buttonStyle(GameButtonStyle())
            }
        }.card(padding: 16)
    }
}
