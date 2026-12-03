package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.LessonMotif
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Renders a distinct, theme-adaptive thematic artwork for each lesson motif,
 * optionally blended with bundled editorial hero banners for epics/classical works,
 * guaranteeing zero broken images even completely offline.
 */
@Composable
fun LessonThematicArtwork(
    motif: LessonMotif,
    lessonNumberLabel: String,
    modifier: Modifier = Modifier,
    showBadge: Boolean = true
) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val tertiary = MaterialTheme.colorScheme.tertiary
    val container = MaterialTheme.colorScheme.primaryContainer
    val bgDeep = MaterialTheme.colorScheme.surfaceContainerLowest

    val palette = when (motif) {
        LessonMotif.PRAISE_COSMOS -> listOf(Color(0xFF2B1B3D), primary, Color(0xFFF6D365))
        LessonMotif.SPRING_AND_STONE -> listOf(Color(0xFF173642), Color(0xFF4FD1C5), secondary)
        LessonMotif.SCHOLAR_LAMP -> listOf(Color(0xFF3E2414), Color(0xFFF5B041), primary)
        LessonMotif.JUSTICE_WALL -> listOf(Color(0xFF422119), Color(0xFFD98880), primary)
        LessonMotif.BROKEN_CHAINS -> listOf(Color(0xFF341A18), Color(0xFFE57373), secondary)
        LessonMotif.DOVE_AND_SECRET -> listOf(Color(0xFF1A342B), Color(0xFF81C784), primary)
        LessonMotif.ROSE_AND_NIGHTINGALE -> listOf(Color(0xFF46192A), Color(0xFFF48FB1), primary)
        LessonMotif.DESERT_CARAVAN -> listOf(Color(0xFF402A14), Color(0xFFFFCC80), secondary)
        LessonMotif.ARTIST_EASEL -> listOf(Color(0xFF2B223A), Color(0xFFFF8A65), tertiary)
        LessonMotif.NAVAL_WAVES -> listOf(Color(0xFF0E293D), Color(0xFF4FC3F7), primary)
        LessonMotif.CYPRESS_HOMELAND -> listOf(Color(0xFF143325), Color(0xFF66BB6A), primary)
        LessonMotif.ARCHER_BOW -> listOf(Color(0xFF3D1D13), Color(0xFFFFB74D), Color(0xFFE53935))
        LessonMotif.FORTRESS_HORSEMAN -> listOf(Color(0xFF33211C), Color(0xFFD7CCC8), primary)
        LessonMotif.PARROT_APOTHECARY -> listOf(Color(0xFF163826), Color(0xFF4CAF50), Color(0xFFFFCA28))
        LessonMotif.WINTER_STARLIGHT -> listOf(Color(0xFF162238), Color(0xFF90CAF9), primary)
        LessonMotif.GOLDEN_DAWN -> listOf(Color(0xFF462512), Color(0xFFFFD54F), Color(0xFFFF7043))
        LessonMotif.STARRY_PRAYER -> listOf(Color(0xFF1A1733), Color(0xFFB39DDB), primary)
    }

    val optionalBackdropRes = when (motif) {
        LessonMotif.ARCHER_BOW, LessonMotif.FORTRESS_HORSEMAN, LessonMotif.CYPRESS_HOMELAND ->
            R.drawable.hero_shahnameh_epic_1796325982594
        LessonMotif.PRAISE_COSMOS, LessonMotif.SCHOLAR_LAMP, LessonMotif.PARROT_APOTHECARY ->
            R.drawable.hero_persian_library_1796325981433
        else -> null
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(palette[0], container.copy(alpha = 0.85f), bgDeep)
                )
            )
    ) {
        if (optionalBackdropRes != null) {
            Image(
                painter = painterResource(id = optionalBackdropRes),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(0.28f)
            )
        }

        Canvas(modifier = Modifier.fillMaxSize()) {
            drawPersiaArchGrid(accent = palette[1].copy(alpha = 0.16f))
            drawLessonMotifScene(motif = motif, main = palette[1], highlight = palette[2])
        }

        if (showBadge) {
            Surface(
                color = bgDeep.copy(alpha = 0.80f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp)
            ) {
                Text(
                    text = lessonNumberLabel,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = palette[1],
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
    }
}

private fun DrawScope.drawPersiaArchGrid(accent: Color) {
    val w = size.width
    val h = size.height
    drawCircle(
        color = accent,
        radius = h * 0.52f,
        center = Offset(w * 0.85f, h * 0.22f),
        style = Stroke(width = 2.5f)
    )
    drawCircle(
        color = accent,
        radius = h * 0.34f,
        center = Offset(w * 0.85f, h * 0.22f),
        style = Stroke(width = 1.5f)
    )
    // Subtle geometric 8-point star lines
    val cx = w * 0.85f
    val cy = h * 0.22f
    val r = h * 0.42f
    for (i in 0 until 8) {
        val angle = (i * 45.0) * PI / 180.0
        drawLine(
            color = accent,
            start = Offset(cx, cy),
            end = Offset(cx + (r * cos(angle)).toFloat(), cy + (r * sin(angle)).toFloat()),
            strokeWidth = 1.2f
        )
    }
}

private fun DrawScope.drawLessonMotifScene(motif: LessonMotif, main: Color, highlight: Color) {
    val w = size.width
    val h = size.height
    when (motif) {
        LessonMotif.PRAISE_COSMOS, LessonMotif.STARRY_PRAYER -> {
            // Crescent moon + orbital planets + star bursts
            drawCircle(color = highlight.copy(alpha = 0.9f), radius = h * 0.17f, center = Offset(w * 0.26f, h * 0.38f))
            drawCircle(color = Color(0xFF1A1733), radius = h * 0.14f, center = Offset(w * 0.29f, h * 0.34f))
            drawCircle(color = main, radius = 6f, center = Offset(w * 0.45f, h * 0.28f))
            drawCircle(color = highlight, radius = 4f, center = Offset(w * 0.56f, h * 0.55f))
            drawCircle(color = main.copy(alpha = 0.7f), radius = 8f, center = Offset(w * 0.16f, h * 0.70f))
        }
        LessonMotif.SPRING_AND_STONE -> {
            // Mountain silhouette + winding spring river + pebble stone
            val mountain = Path().apply {
                moveTo(0f, h)
                lineTo(w * 0.22f, h * 0.32f)
                lineTo(w * 0.48f, h * 0.75f)
                lineTo(w * 0.65f, h * 0.42f)
                lineTo(w, h)
                close()
            }
            drawPath(mountain, color = main.copy(alpha = 0.25f))
            val stream = Path().apply {
                moveTo(w * 0.24f, h * 0.36f)
                cubicTo(w * 0.34f, h * 0.55f, w * 0.14f, h * 0.78f, w * 0.52f, h * 0.95f)
            }
            drawPath(stream, color = highlight, style = Stroke(width = 7f, cap = StrokeCap.Round))
            drawOval(color = main, topLeft = Offset(w * 0.55f, h * 0.58f), size = Size(w * 0.20f, h * 0.25f))
        }
        LessonMotif.SCHOLAR_LAMP -> {
            // Lantern glow + open book lines
            drawCircle(color = highlight.copy(alpha = 0.22f), radius = h * 0.36f, center = Offset(w * 0.3f, h * 0.48f))
            drawCircle(color = main, radius = h * 0.12f, center = Offset(w * 0.3f, h * 0.44f))
            drawLine(color = highlight, start = Offset(w * 0.22f, h * 0.72f), end = Offset(w * 0.68f, h * 0.72f), strokeWidth = 5f, cap = StrokeCap.Round)
            drawLine(color = main.copy(alpha = 0.7f), start = Offset(w * 0.28f, h * 0.82f), end = Offset(w * 0.62f, h * 0.82f), strokeWidth = 4f, cap = StrokeCap.Round)
        }
        LessonMotif.JUSTICE_WALL, LessonMotif.BROKEN_CHAINS -> {
            // Classical arch / scales of justice
            drawLine(color = main, start = Offset(w * 0.35f, h * 0.24f), end = Offset(w * 0.35f, h * 0.84f), strokeWidth = 6f, cap = StrokeCap.Round)
            drawLine(color = highlight, start = Offset(w * 0.15f, h * 0.36f), end = Offset(w * 0.55f, h * 0.36f), strokeWidth = 5f, cap = StrokeCap.Round)
            drawCircle(color = main.copy(alpha = 0.8f), radius = h * 0.10f, center = Offset(w * 0.18f, h * 0.60f), style = Stroke(width = 3.5f))
            drawCircle(color = highlight.copy(alpha = 0.8f), radius = h * 0.10f, center = Offset(w * 0.52f, h * 0.60f), style = Stroke(width = 3.5f))
        }
        LessonMotif.DOVE_AND_SECRET, LessonMotif.PARROT_APOTHECARY -> {
            // Stylized bird wing arcs + jewel chest
            val wing = Path().apply {
                moveTo(w * 0.16f, h * 0.64f)
                quadraticTo(w * 0.36f, h * 0.20f, w * 0.58f, h * 0.48f)
                quadraticTo(w * 0.38f, h * 0.56f, w * 0.16f, h * 0.64f)
            }
            drawPath(wing, color = main.copy(alpha = 0.85f))
            drawCircle(color = highlight, radius = 8f, center = Offset(w * 0.56f, h * 0.44f))
        }
        LessonMotif.ROSE_AND_NIGHTINGALE -> {
            // Layered lotus / rose petals
            val cx = w * 0.34f
            val cy = h * 0.55f
            for (i in 0 until 6) {
                val angle = (i * 60.0) * PI / 180.0
                drawCircle(
                    color = main.copy(alpha = 0.45f),
                    radius = h * 0.16f,
                    center = Offset(cx + (h * 0.11f * cos(angle)).toFloat(), cy + (h * 0.11f * sin(angle)).toFloat())
                )
            }
            drawCircle(color = highlight, radius = h * 0.10f, center = Offset(cx, cy))
        }
        LessonMotif.DESERT_CARAVAN, LessonMotif.GOLDEN_DAWN -> {
            // Rolling dunes + rising sun rays
            drawCircle(color = highlight.copy(alpha = 0.85f), radius = h * 0.18f, center = Offset(w * 0.32f, h * 0.45f))
            val dune1 = Path().apply {
                moveTo(0f, h)
                quadraticTo(w * 0.32f, h * 0.52f, w * 0.72f, h)
                close()
            }
            val dune2 = Path().apply {
                moveTo(w * 0.35f, h)
                quadraticTo(w * 0.72f, h * 0.58f, w, h * 0.86f)
                lineTo(w, h)
                close()
            }
            drawPath(dune1, color = main.copy(alpha = 0.55f))
            drawPath(dune2, color = main.copy(alpha = 0.35f))
        }
        LessonMotif.ARTIST_EASEL -> {
            // Palette & brush strokes
            drawOval(color = main.copy(alpha = 0.65f), topLeft = Offset(w * 0.16f, h * 0.34f), size = Size(w * 0.34f, h * 0.46f))
            drawCircle(color = highlight, radius = 9f, center = Offset(w * 0.25f, h * 0.50f))
            drawCircle(color = Color(0xFF4FC3F7), radius = 8f, center = Offset(w * 0.35f, h * 0.45f))
            drawCircle(color = Color(0xFFFFD54F), radius = 8f, center = Offset(w * 0.40f, h * 0.60f))
        }
        LessonMotif.NAVAL_WAVES -> {
            // Ocean waves & sail triangle
            val sail = Path().apply {
                moveTo(w * 0.36f, h * 0.22f)
                lineTo(w * 0.52f, h * 0.62f)
                lineTo(w * 0.24f, h * 0.62f)
                close()
            }
            drawPath(sail, color = highlight.copy(alpha = 0.85f))
            for (row in 0..2) {
                val y = h * (0.68f + row * 0.11f)
                val wave = Path().apply {
                    moveTo(0f, y)
                    quadraticTo(w * 0.25f, y - 16f, w * 0.5f, y)
                    quadraticTo(w * 0.75f, y + 16f, w, y)
                }
                drawPath(wave, color = main.copy(alpha = 0.85f - row * 0.2f), style = Stroke(width = 5f, cap = StrokeCap.Round))
            }
        }
        LessonMotif.CYPRESS_HOMELAND -> {
            // Iconic Persian cypress (Sarv) silhouette
            val cypress = Path().apply {
                moveTo(w * 0.32f, h * 0.18f)
                cubicTo(w * 0.46f, h * 0.38f, w * 0.45f, h * 0.76f, w * 0.32f, h * 0.88f)
                cubicTo(w * 0.19f, h * 0.76f, w * 0.18f, h * 0.38f, w * 0.32f, h * 0.18f)
            }
            drawPath(cypress, color = main.copy(alpha = 0.85f))
            drawCircle(color = highlight.copy(alpha = 0.75f), radius = h * 0.12f, center = Offset(w * 0.54f, h * 0.34f))
        }
        LessonMotif.ARCHER_BOW, LessonMotif.FORTRESS_HORSEMAN -> {
            // Chachi bow arc + arrow + fortress battlements
            drawArc(
                color = main,
                startAngle = -65f,
                sweepAngle = 130f,
                useCenter = false,
                topLeft = Offset(w * 0.16f, h * 0.24f),
                size = Size(w * 0.28f, h * 0.58f),
                style = Stroke(width = 6f, cap = StrokeCap.Round)
            )
            drawLine(color = highlight, start = Offset(w * 0.18f, h * 0.53f), end = Offset(w * 0.62f, h * 0.45f), strokeWidth = 5f, cap = StrokeCap.Round)
        }
        LessonMotif.WINTER_STARLIGHT -> {
            // Snowflake crystal + warm heart ember
            val cx = w * 0.30f
            val cy = h * 0.50f
            for (i in 0 until 6) {
                val angle = (i * 60.0) * PI / 180.0
                drawLine(
                    color = main.copy(alpha = 0.8f),
                    start = Offset(cx, cy),
                    end = Offset(cx + (h * 0.24f * cos(angle)).toFloat(), cy + (h * 0.24f * sin(angle)).toFloat()),
                    strokeWidth = 4f,
                    cap = StrokeCap.Round
                )
            }
            drawCircle(color = highlight, radius = h * 0.08f, center = Offset(cx, cy))
        }
    }
}
