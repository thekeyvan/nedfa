package nl.nedfa.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowCircleRight
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Seasonal artwork made from Nedfa's original 3D mascot and the app's own colour palette. */
@Composable
fun HolidayArt(chapter: String = "christmas", compact: Boolean = false) {
    val midnight = chapter == "midnight"
    BoxWithConstraints(
        Modifier.fillMaxWidth().height(if (compact) 122.dp else 170.dp)
            .clip(RoundedCornerShape(24.dp)).background(C.navy),
        contentAlignment = Alignment.Center,
    ) {
        val actorSize = minOf(maxHeight * 0.83f, maxWidth * 0.39f)
        HolidayParticles(midnight)
        if (midnight) {
            Row(Modifier.align(Alignment.BottomCenter), verticalAlignment = Alignment.Bottom) {
                MascotActor("cheer", size = actorSize, modifier = Modifier.rotate(-5f))
                MascotActor("wave", size = actorSize, modifier = Modifier.rotate(5f))
            }
            T("00:00", Modifier.align(Alignment.TopCenter).padding(top = 9.dp)
                .background(C.butter, CircleShape).padding(horizontal = 12.dp, vertical = 6.dp),
                style = game(19, FontWeight.Black), color = C.navy)
        } else if (chapter == "christmas") {
            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                HolidayTree(Modifier.size(actorSize * 0.79f, actorSize))
                MascotActor("wave", size = actorSize * 1.16f)
            }
        } else {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Art(if (chapter == "invitation") "themes/wonen" else "themes/eten-drinken", actorSize, 24.dp)
                MascotActor(if (chapter == "invitation") "wave" else "idle", size = actorSize)
            }
        }
    }
}

@Composable
private fun HolidayTree(modifier: Modifier) {
    val mint = C.mint
    val mintEdge = C.mintEdge
    val brand = C.brand
    val butter = C.butter
    val cream = C.cream
    val trunk = C.brandEdge
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        drawOval(Color.Black.copy(alpha = 0.18f), Offset(w * 0.085f, h * 0.865f), Size(w * 0.83f, h * 0.09f))
        drawRoundRect(trunk, Offset(w * 0.415f, h * 0.72f), Size(w * 0.17f, h * 0.2f),
            androidx.compose.ui.geometry.CornerRadius(5.dp.toPx()))
        treeTier(w * 0.95f, h * 0.49f, w * 0.5f, h * 0.65f, mint, mintEdge)
        treeTier(w * 0.76f, h * 0.48f, w * 0.5f, h * 0.46f, mint, mintEdge)
        treeTier(w * 0.53f, h * 0.39f, w * 0.5f, h * 0.30f, mint, mintEdge)
        listOf(
            Triple(Offset(w * 0.40f, h * 0.39f), w * 0.065f, butter),
            Triple(Offset(w * 0.65f, h * 0.56f), w * 0.075f, brand),
            Triple(Offset(w * 0.28f, h * 0.67f), w * 0.06f, cream),
            Triple(Offset(w * 0.55f, h * 0.76f), w * 0.07f, butter),
        ).forEach { (point, radius, color) ->
            drawCircle(Color.Black.copy(alpha = 0.14f), radius, point + Offset(1.dp.toPx(), 2.dp.toPx()))
            drawCircle(color, radius, point)
            drawCircle(Color.White.copy(alpha = 0.58f), radius * 0.24f, point - Offset(radius * 0.25f, radius * 0.25f))
        }
        val center = Offset(w * 0.5f, h * 0.12f)
        val star = Path().apply {
            repeat(10) { i ->
                val angle = i * PI / 5 - PI / 2
                val radius = w * if (i % 2 == 0) 0.13f else 0.056f
                val x = center.x + cos(angle).toFloat() * radius
                val y = center.y + sin(angle).toFloat() * radius
                if (i == 0) moveTo(x, y) else lineTo(x, y)
            }
            close()
        }
        drawPath(star, butter)
    }
}

private fun DrawScope.treeTier(w: Float, h: Float, centerX: Float, centerY: Float, mint: Color, edge: Color) {
    val left = centerX - w / 2
    val top = centerY - h / 2
    fun x(v: Float) = left + w * v
    fun y(v: Float) = top + h * v
    val path = Path().apply {
        moveTo(x(0.42f), y(0.08f))
        quadraticTo(x(0.5f), y(-0.08f), x(0.58f), y(0.08f))
        lineTo(x(0.97f), y(0.79f))
        quadraticTo(x(1.06f), y(0.95f), x(0.87f), y(0.96f))
        quadraticTo(x(0.5f), y(1.04f), x(0.13f), y(0.96f))
        quadraticTo(x(-0.06f), y(0.95f), x(0.03f), y(0.79f))
        close()
    }
    drawPath(path, Brush.linearGradient(listOf(mint, edge), Offset(left, top), Offset(left + w, top + h)))
}

@Composable
private fun HolidayParticles(fireworks: Boolean) {
    val still = reduceMotion()
    var time by remember { mutableFloatStateOf(1f) }
    LaunchedEffect(still) {
        if (still) { time = 1f; return@LaunchedEffect }
        val start = withFrameNanos { it }
        while (true) {
            withFrameNanos { frame ->
                val next = ((frame - start) / 1_000_000_000.0).toFloat()
                if (next - time >= 1f / 24f || next < time) time = next
            }
        }
    }
    val colors = listOf(C.butter, C.mint, C.brand)
    Canvas(Modifier.fillMaxSize()) {
        drawCircle(Color.White.copy(alpha = 0.06f), 100.dp.toPx(), Offset(size.width * 0.85f, -20.dp.toPx()))
        drawCircle(Color.White.copy(alpha = 0.04f), 90.dp.toPx(), Offset(size.width * 0.15f, size.height + 20.dp.toPx()))
        if (fireworks) {
            repeat(3) { burst ->
                val phase = (time / 2.8f + burst * 0.33f) % 1f
                val center = Offset(size.width * (0.18f + burst * 0.32f), size.height * if (burst == 1) 0.18f else 0.32f)
                repeat(14) { point ->
                    val angle = point * PI / 7
                    val radius = 52.dp.toPx() * phase * (0.75f + point % 3 * 0.12f)
                    val vector = Offset(cos(angle).toFloat() * radius, sin(angle).toFloat() * radius)
                    drawLine(colors[burst].copy(alpha = maxOf(0.15f, 1 - phase)), center + vector * 0.65f,
                        center + vector, 2.dp.toPx(), cap = StrokeCap.Round)
                }
            }
        } else {
            repeat(22) { i ->
                val seed = (i * 17 % 31) / 31f
                val speed = 0.04f + i % 5 * 0.011f
                val drift = sin(time * 0.8f + i) * 0.025f
                val point = Offset(size.width * (seed + drift), size.height * ((i / 22f + time * speed) % 1f))
                drawCircle(Color.White.copy(alpha = 0.30f + i % 3 * 0.16f), (2 + i % 4).dp.toPx() / 2, point)
            }
        }
    }
}

@Composable
fun HolidayHomeBanner(open: () -> Unit, modifier: Modifier = Modifier) {
    PressableTile(open, modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            HolidayArt(compact = true)
            Eyebrow("Feestdagen · A1–A2", C.goldInk)
            T("Jouw eerste oud & nieuw", style = game(23, FontWeight.Black))
            Persian("کریسمس و سال نو رو با یه داستان یاد بگیر.")
            Row(verticalAlignment = Alignment.CenterVertically) {
                T("Start de feestdagen", Modifier.weight(1f), style = game(16), color = C.brand)
                Icon(Icons.Filled.ArrowCircleRight, null, tint = C.brand, modifier = Modifier.size(26.dp))
            }
        }
    }
}
