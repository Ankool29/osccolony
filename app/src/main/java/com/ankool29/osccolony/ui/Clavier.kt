package com.ankool29.osccolony.ui

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

private const val BLANCHES = 10
private val GAMME = intArrayOf(0, 2, 4, 5, 7, 9, 11)
private fun blanche(i: Int) = GAMME[i % 7] + 12 * (i / 7)
private fun aNoire(i: Int) = i % 7 !in intArrayOf(2, 6)

/** Do de gauche, en numérotation MPC (60 = Do 3). */
private fun base(octave: Int) = 12 * (octave + 2)

private fun toucheEn(p: Offset, w: Float, h: Float, octave: Int): Int? {
    if (p.x < 0 || p.x >= w || p.y < -h * .1f || p.y >= h * 1.1f) return null
    val l = w / BLANCHES; val i = (p.x / l).toInt().coerceIn(0, BLANCHES - 1); val f = p.x / l - i
    val n = if (p.y < h * .6f && f > .68f && aNoire(i) && i < BLANCHES - 1) blanche(i) + 1 else if (p.y < h * .6f && f < .32f && i > 0 && aNoire(i - 1)) blanche(i) - 1 else blanche(i)
    return (base(octave) + n).takeIf { it in 0..127 }
}

@Composable
fun Clavier(octaveVoulue: Int, m: Modifier, jouer: (Int, Boolean) -> Unit) {
    val octave by rememberUpdatedState(octaveVoulue)
    val tenues = remember { mutableStateMapOf<PointerId, Int>() }
    fun lacher(id: PointerId) { val n = tenues.remove(id) ?: return; if (n !in tenues.values) jouer(n, false) }
    Canvas(m.semantics { contentDescription = "Clavier" }.pointerInput(Unit) {
        awaitPointerEventScope {
            try {
                while (true) {
                    for (c in awaitPointerEvent().changes) {
                        if (!c.pressed) { lacher(c.id); continue }
                        if (!c.previousPressed || c.id in tenues || c.positionChange2()) {
                            val n = toucheEn(c.position, size.width.toFloat(), size.height.toFloat(), octave)
                            // changer d'octave ne coupe pas une touche immobile
                            if (c.id in tenues && !c.positionChange2()) continue
                            if (n != tenues[c.id]) { lacher(c.id); if (n != null) { val deja = n in tenues.values; tenues[c.id] = n; if (!deja) jouer(n, true) } }
                        }
                        c.consume()
                    }
                }
            } finally { tenues.keys.toList().forEach(::lacher) }
        }
    }) {
        val l = size.width / BLANCHES; val j = 1.dp.toPx(); val r = CornerRadius(5.dp.toPx()); val b = base(octave)
        for (i in 0 until BLANCHES) drawRoundRect(if (b + blanche(i) in tenues.values) Luciole else Encre, Offset(i * l + j, 0f), Size(l - 2 * j, size.height), r)
        for (i in 0 until BLANCHES - 1) if (aNoire(i)) drawRoundRect(if (b + blanche(i) + 1 in tenues.values) Luciole else Fond, Offset((i + .68f) * l, -r.y), Size(l * .64f, size.height * .6f + r.y), r)
    }
}

private fun androidx.compose.ui.input.pointer.PointerInputChange.positionChange2() = position != previousPosition
