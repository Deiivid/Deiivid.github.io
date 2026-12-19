import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.pow
import kotlin.math.sin
import kotlin.random.Random

/**
 * Cielo de estrellas como el de la ciudad de Janus: puntos suaves cian y blancos, alguno ámbar,
 * que derivan despacio, parpadean y al salir por un lado entran por el otro.
 * Con movimiento reducido se quedan quietas.
 */
private class Star(
    val x: Float,
    val y: Float,
    val depth: Float,
    val size: Float,
    val phase: Float,
    val twinkle: Float,
    val brightness: Float,
    val color: Color
)

private val StarCyan = Color(0xFF73CCFF)
private val StarWhite = Color(0xFFE6F5FF)
private val StarAmber = Color(0xFFFFA866)

private fun makeStars(count: Int): List<Star> {
    val r = Random(23)
    return List(count) {
        val qz = r.nextFloat()
        val qw = r.nextFloat()
        val color = if (qw > 0.86f) StarAmber else lerp(StarCyan, StarWhite, qz)
        Star(
            x = r.nextFloat(),
            y = r.nextFloat(),
            depth = 0.3f + 1.5f * r.nextFloat(),
            size = 0.6f + 2.6f * r.nextFloat().pow(6),
            phase = r.nextFloat() * 90f,
            twinkle = 0.6f + 2f * qz,
            brightness = 0.3f + 0.7f * qw,
            color = color
        )
    }
}

private fun lerp(a: Color, b: Color, t: Float) = Color(
    red = a.red + (b.red - a.red) * t,
    green = a.green + (b.green - a.green) * t,
    blue = a.blue + (b.blue - a.blue) * t
)

private fun wrap(v: Float) = v - floor(v)

@Composable
internal fun Starfield(modifier: Modifier = Modifier, scroll: () -> Int = { 0 }) {
    val stars = remember { makeStars(320) }
    val reduced = LocalReducedMotion.current
    var time by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(reduced) {
        if (reduced) {
            time = 0f
            return@LaunchedEffect
        }
        val start = withFrameNanos { it }
        while (true) {
            withFrameNanos { now -> time = (now - start) / 1_000_000_000f }
        }
    }

    Canvas(modifier) {
        drawStars(stars, time, scroll().toFloat())
    }
}

private fun DrawScope.drawStars(stars: List<Star>, t: Float, scrollPx: Float) {
    val w = size.width
    val h = size.height
    if (w <= 0f || h <= 0f) return
    // Densidad parecida en cualquier pantalla: menos estrellas en móvil.
    val visible = (stars.size * (w * h / (1600f * 900f))).toInt().coerceIn(90, stars.size)
    val density = this.density
    for (i in 0 until visible) {
        val s = stars[i]
        // Deriva lenta en diagonal con un leve vaivén, como en Janus; las cercanas se mueven más.
        val dx = 0.0045f * s.depth * t + 0.006f * sin(t * 0.23f + s.y * 60f)
        val dy = 0.0013f * s.depth * t + 0.006f * cos(t * 0.19f + s.x * 70f) - scrollPx * 0.00012f * s.depth
        val x = wrap(s.x + dx) * w
        val y = wrap(s.y + dy) * h
        val blink = 0.62f + 0.38f * sin(t * s.twinkle + s.phase)
        val alpha = (blink * s.brightness).coerceIn(0f, 1f)
        val radius = s.size * density
        val center = Offset(x, y)
        drawCircle(s.color.copy(alpha = alpha * 0.10f), radius * 4.2f, center)
        drawCircle(s.color.copy(alpha = alpha * 0.22f), radius * 2f, center)
        drawCircle(s.color.copy(alpha = alpha * 0.9f), radius * 0.75f, center)
    }
}
