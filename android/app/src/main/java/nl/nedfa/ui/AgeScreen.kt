package nl.nedfa.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import nl.nedfa.data.parseBirthDate

/** The age question, asked once before anything else. Neutral: nothing is filled in and no age is named. */
@Composable
fun AgeScreen(answer: (LocalDate) -> Unit) {
    var day by rememberSaveable { mutableStateOf("") }
    var month by rememberSaveable { mutableStateOf("") }
    var year by rememberSaveable { mutableStateOf("") }
    var wrong by rememberSaveable { mutableStateOf(false) }
    Column(
        Modifier.fillMaxSize().background(C.ground).statusBarsPadding().navigationBarsPadding().imePadding().verticalScroll(rememberScrollState()).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Spacer(Modifier.height(24.dp))
        Mascot(Mood.wave, 120.dp)
        T("Wanneer ben je geboren?", style = game(28, FontWeight.Black), align = TextAlign.Center)
        Persian("تاریخ تولدت (میلادی) چیست؟", 20, C.text, centered = true)
        Row(Modifier.fillMaxWidth().card(24.dp, 16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            DateField("Dag", day, 2, Modifier.weight(1f)) { day = it; wrong = false }
            DateField("Maand", month, 2, Modifier.weight(1f)) { month = it; wrong = false }
            DateField("Jaar", year, 4, Modifier.weight(1.5f), ImeAction.Done) { year = it; wrong = false }
        }
        if (wrong) {
            T("Deze datum klopt niet. Kijk hem even na.", size = 15.sp, color = C.danger, align = TextAlign.Center)
            Persian("این تاریخ درست نیست. دوباره نگاه کن.", color = C.danger, centered = true)
        }
        GameButton("Verder", {
            val date = parseBirthDate(day, month, year, LocalDate.now())
            if (date == null) wrong = true else answer(date)
        }, enabled = day.isNotEmpty() && month.isNotEmpty() && year.isNotEmpty())
        T("Je geboortedatum blijft op deze telefoon.", size = 13.sp, color = C.secondary, align = TextAlign.Center)
        Persian("تاریخ تولدت فقط روی همین گوشی می‌ماند.", 13, centered = true)
    }
}

@Composable
private fun DateField(label: String, value: String, length: Int, modifier: Modifier, action: ImeAction = ImeAction.Next, onChange: (String) -> Unit) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        T(label, size = 12.sp, weight = FontWeight.Bold, color = C.secondary)
        Box(Modifier.fillMaxWidth().background(C.surface2, RoundedCornerShape(14.dp))) {
            BasicTextField(
                value, { text -> onChange(text.filter { it.isDigit() }.take(length)) },
                Modifier.fillMaxWidth().padding(vertical = 14.dp).semantics { contentDescription = label },
                singleLine = true,
                textStyle = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.Bold, color = C.text, textAlign = TextAlign.Center),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = action),
                cursorBrush = SolidColor(C.brand),
            )
        }
    }
}
