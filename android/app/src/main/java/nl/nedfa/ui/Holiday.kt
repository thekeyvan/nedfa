package nl.nedfa.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Book
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import nl.nedfa.TrackScreen
import nl.nedfa.data.HolidayContent
import nl.nedfa.data.HolidayPhrase
import nl.nedfa.service.HolidaySpeech

private enum class HolidayPart(val label: String, val title: String, val subtitle: String) {
    STORY("Verhaal", "Jouw eerste oud & nieuw", "به مهمونی سال نو دعوت شدی! دیالوگت رو خودت انتخاب کن."),
    CHRISTMAS("Kerst", "Kerst in Nederland", "واژه‌ها و جمله‌های کاربردی برای کریسمس"),
    NEW_YEAR("Oud & nieuw", "Oud & nieuw", "آمادهٔ شب سال نو و تبریک گفتن به هلندی شو."),
    QUIZ("Quiz", "Wat weet je nog?", "عبارت مناسب هر موقعیت رو انتخاب کن."),
}

/** Full-screen teaching experience; independent of sign-in, progress and the lesson scheduler. */
@Composable
fun HolidayScreen(close: () -> Unit) {
    TrackScreen("Feestdagen")
    BackHandler(onBack = close)
    val context = LocalContext.current
    DisposableEffect(context) {
        HolidaySpeech.open(context)
        onDispose { HolidaySpeech.close() }
    }
    var part by rememberSaveable { mutableStateOf(HolidayPart.STORY) }
    LaunchedEffect(part) { HolidaySpeech.stop() }

    // This full-screen layer also owns otherwise empty touch areas, so taps cannot reach the page beneath.
    Column(Modifier.fillMaxSize().background(C.ground).pointerInput(Unit) {
        awaitPointerEventScope { while (true) awaitPointerEvent() }
    }.statusBarsPadding().navigationBarsPadding()) {
        Box(Modifier.fillMaxWidth().padding(horizontal = 12.dp), contentAlignment = Alignment.Center) {
            T("Feestdagen", style = game(19, FontWeight.Black))
            IconButton(close, Modifier.align(Alignment.CenterStart)) {
                Icon(Icons.Filled.Cancel, "Sluiten", tint = C.secondary, modifier = Modifier.size(28.dp))
            }
        }
        HolidaySpeech.notice?.let {
            T(it, Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 6.dp), size = 14.sp, color = C.secondary)
        }
        key(part) {
            Column(
                Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState()).padding(20.dp).padding(bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                if (part != HolidayPart.STORY) {
                    HolidayArt(if (part == HolidayPart.CHRISTMAS) "christmas" else "midnight")
                }
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Eyebrow("Feestdagen · Nederlands A1–A2", C.goldInk)
                    T(part.title, style = game(29, FontWeight.Black))
                    Persian(part.subtitle)
                }
                HolidayTabs(part) { part = it }
                when (part) {
                    HolidayPart.STORY -> HolidayStory { part = HolidayPart.NEW_YEAR }
                    HolidayPart.CHRISTMAS -> HolidayPhrases(HolidayContent.christmas)
                    HolidayPart.NEW_YEAR -> HolidayPhrases(HolidayContent.newYear)
                    HolidayPart.QUIZ -> HolidayQuiz()
                }
            }
        }
    }
}

@Composable
private fun HolidayTabs(part: HolidayPart, select: (HolidayPart) -> Unit) {
    Row(
        Modifier.fillMaxWidth().background(C.surface, RoundedCornerShape(16.dp)).padding(6.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        HolidayPart.entries.forEach { option ->
            val active = option == part
            Box(
                Modifier.weight(1f).heightIn(min = 48.dp).clip(RoundedCornerShape(11.dp))
                    .background(if (active) C.brand else C.surface2)
                    .semantics { selected = active }
                    .clickable(role = Role.Tab) { select(option) }.padding(horizontal = 3.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                T(option.label, size = 13.sp, weight = FontWeight.Bold,
                    color = if (active) androidx.compose.ui.graphics.Color.White else C.secondary, align = TextAlign.Center)
            }
        }
    }
}

@Composable
private fun HolidayPhrases(phrases: List<HolidayPhrase>) {
    Column(Modifier.fillMaxWidth().card(padding = 14.dp)) {
        phrases.forEachIndexed { index, phrase ->
            if (index > 0) Divider()
            Box(Modifier.padding(vertical = 12.dp)) { HolidayLine(phrase) }
        }
    }
}

@Composable
private fun HolidayLine(phrase: HolidayPhrase) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            T(phrase.nl, size = 16.sp, weight = FontWeight.SemiBold)
            Persian(phrase.fa)
        }
        Box(
            Modifier.size(48.dp).clip(CircleShape).background(C.sky.copy(alpha = 0.12f))
                .clickable(role = Role.Button) { Haptics.tap(); HolidaySpeech.play(phrase.nl) },
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.AutoMirrored.Filled.VolumeUp, "Luister: ${phrase.nl}", tint = C.sky, modifier = Modifier.size(19.dp))
        }
    }
}

@Composable
private fun HolidayStory(review: () -> Unit) {
    var chapter by rememberSaveable { mutableIntStateOf(0) }
    var turn by rememberSaveable { mutableIntStateOf(0) }
    var selected by rememberSaveable { mutableStateOf<Int?>(null) }
    var complete by rememberSaveable { mutableStateOf(false) }
    val current = HolidayContent.chapters[chapter]
    val dialogue = current.turns[turn]
    val step = HolidayContent.chapters.take(chapter).sumOf { it.turns.size } + turn + 1
    val total = HolidayContent.chapters.sumOf { it.turns.size }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        if (complete) {
            HolidayArt("midnight")
            T("Gelukkig nieuwjaar!", style = game(28, FontWeight.Black))
            Persian("آفرین! هر سه موقعیت رو به هلندی پشت سر گذاشتی.", size = 16, color = C.text)
            GameButton("Bekijk de woorden", review, icon = Icons.Filled.Book)
            PressableTile({ HolidaySpeech.stop(); chapter = 0; turn = 0; selected = null; complete = false }, Modifier.fillMaxWidth()) {
                T("Speel opnieuw", Modifier.fillMaxWidth().padding(16.dp), style = game(17), color = C.brand, align = TextAlign.Center)
            }
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Eyebrow("Scène ${chapter + 1} van ${HolidayContent.chapters.size}", modifier = Modifier.weight(1f))
                T("$step/$total", style = game(15), color = C.secondary)
            }
            ThickProgress((step - 1).toDouble() / total)
            HolidayArt(current.id)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                T(current.title, style = game(23, FontWeight.Black))
                Persian(current.subtitle)
            }
            Column(Modifier.fillMaxWidth().card(padding = 14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                HolidaySpeaker("Mila", "wave", C.brand)
                HolidayLine(dialogue.question)
            }
            Eyebrow("Wat zeg jij?")
            dialogue.choices.forEachIndexed { index, choice ->
                PressableTile(
                    onClick = { if (selected == null) { Haptics.tap(); selected = index; HolidaySpeech.play(choice.line.nl) } },
                    modifier = Modifier.fillMaxWidth().testTag("holiday-choice-$index"),
                    fill = if (selected == index) C.mintSoft else C.surface,
                    enabled = selected == null,
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(13.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top,
                    ) {
                        Icon(if (selected == index) Icons.Filled.CheckCircle else Icons.Filled.ChatBubble, null,
                            tint = if (selected == index) C.success else C.brand)
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            T(choice.line.nl, style = game(17, FontWeight.Bold))
                            Persian(choice.line.fa)
                        }
                    }
                }
            }
            selected?.let { index ->
                Column(Modifier.fillMaxWidth().card(padding = 14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    HolidaySpeaker("Mila · reactie", "cheer", C.success)
                    HolidayLine(dialogue.choices[index].reply)
                }
                GameButton(
                    if (step == total) "Vier het nieuwe jaar!" else "Verder",
                    {
                        HolidaySpeech.stop(); selected = null
                        when {
                            turn + 1 < current.turns.size -> turn++
                            chapter + 1 < HolidayContent.chapters.size -> { chapter++; turn = 0 }
                            else -> complete = true
                        }
                    },
                    Modifier.testTag("holiday-next"), icon = Icons.AutoMirrored.Filled.ArrowForward,
                )
            }
        }
    }
}

@Composable
private fun HolidaySpeaker(name: String, pose: String, color: androidx.compose.ui.graphics.Color) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        MascotActor(pose, size = 44.dp, shadow = false,
            modifier = Modifier.background(C.butterSoft, RoundedCornerShape(13.dp)))
        Eyebrow(name, color)
    }
}
