package nl.nedfa.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import nl.nedfa.data.HolidayContent
import nl.nedfa.service.HolidaySpeech

@Composable
fun HolidayQuiz() {
    val questions = HolidayContent.questions
    var index by rememberSaveable { mutableIntStateOf(0) }
    var selected by rememberSaveable { mutableStateOf<Int?>(null) }
    var score by rememberSaveable { mutableIntStateOf(0) }

    Column(Modifier.fillMaxWidth().card(padding = 16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        if (index < questions.size) {
            val question = questions[index]
            Eyebrow("Vraag ${index + 1} van ${questions.size}")
            ThickProgress(index.toDouble() / questions.size)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MascotActor(when (selected) { null -> "think"; question.correct -> "cheer"; else -> "oops" }, size = 64.dp)
                T(question.prompt, Modifier.weight(1f), style = game(21))
            }
            Persian(question.fa)
            question.choices.forEachIndexed { i, choice ->
                PressableTile(
                    onClick = {
                        if (selected == null) {
                            selected = i
                            if (i == question.correct) { score++; Haptics.success() } else Haptics.error()
                            HolidaySpeech.play(choice)
                        }
                    },
                    modifier = Modifier.fillMaxWidth().testTag("holiday-quiz-choice-$i"),
                    fill = when {
                        selected != null && i == question.correct -> C.mintSoft
                        selected == i -> C.dangerSoft
                        else -> C.surface
                    },
                    enabled = selected == null,
                ) {
                    Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        T(choice, Modifier.weight(1f), style = game(17, FontWeight.Bold))
                        if (selected != null && (i == question.correct || i == selected)) {
                            Icon(if (i == question.correct) Icons.Filled.CheckCircle else Icons.Filled.Cancel,
                                if (i == question.correct) "Goed" else "Fout",
                                tint = if (i == question.correct) C.success else C.danger)
                        }
                    }
                }
            }
            selected?.let { answer ->
                Persian(if (answer == question.correct) "درسته، آفرین!" else "جواب درست رو ببین و یک بار دیگه گوش کن.",
                    color = if (answer == question.correct) C.success else C.danger)
                if (answer != question.correct) {
                    TextButton(onClick = { HolidaySpeech.play(question.choices[question.correct]) }) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.AutoMirrored.Filled.VolumeUp, null, tint = C.brand)
                            T("Luister naar het juiste antwoord", color = C.brand)
                        }
                    }
                }
                GameButton("Verder", { HolidaySpeech.stop(); index++; selected = null },
                    Modifier.testTag("holiday-quiz-next"), icon = Icons.AutoMirrored.Filled.ArrowForward)
            }
        } else {
            MascotActor("cheer", moment = MascotMoment.DoubleHop, size = 110.dp, stars = true,
                modifier = Modifier.align(Alignment.CenterHorizontally))
            T("$score/${questions.size} goed!", style = game(26, FontWeight.Black))
            Persian("آفرین! دوباره تمرین کن تا همهٔ عبارت‌ها یادت بمونه.")
            GameButton("Opnieuw", { HolidaySpeech.stop(); index = 0; score = 0; selected = null })
        }
    }
}
