package com.ankool29.osccolony.ui

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.ankool29.osccolony.Moteur
import com.ankool29.osccolony.modele.Reglage
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

private const val N = Moteur.COTE
private const val IMG = 128 // image deux fois plus fine que la grille, puis lissée à l'affichage

/** Du creux (nuit) à la bosse (abricot clair). */
private val TEINTES = IntArray(256).also { t ->
    val c = listOf(0xFF0E1B3A, 0xFF33276B, 0xFF6E3B86, 0xFFC75F76, 0xFFF2A265, 0xFFFCE3AE).map { it.toInt() }
    for (i in t.indices) {
        val p = i / 255f * (c.size - 1); val k = p.toInt().coerceAtMost(c.size - 2); val f = p - k
        fun m(s: Int) = (((c[k] shr s) and 255) * (1 - f) + ((c[k + 1] shr s) and 255) * f).toInt()
        t[i] = (m(16) shl 16) or (m(8) shl 8) or m(0)
    }
}

private val LUCIOLES = listOf(Luciole, Color(0xFF7DE8E0), Color(0xFFFFC94D), Color(0xFFFF8FA8), Color(0xFFB7A6FF))

@Composable
fun VueMembrane(e: Etat, m: Modifier) {
    val u = remember { FloatArray(N * N) }
    val pos = remember { FloatArray(Moteur.POINTS) }
    val px = remember { IntArray(IMG * IMG) }
    val bmp = remember { Bitmap.createBitmap(IMG, IMG, Bitmap.Config.ARGB_8888) }
    val image = remember { bmp.asImageBitmap() }
    val trajet = remember { Path() }
    var tic by remember { mutableLongStateOf(0L) }
    LaunchedEffect(Unit) {
        while (true) withFrameNanos { t ->
            Moteur.vue(u, pos)
            peindre(u, px)
            bmp.setPixels(px, 0, IMG, 0, 0, IMG, IMG)
            tic = t
        }
    }
    Canvas(m.clip(RoundedCornerShape(18.dp)).semantics { contentDescription = "Membrane" }.pointerInput(Unit) {
        awaitPointerEventScope {
            val places = arrayOfNulls<PointerId>(Moteur.DOIGTS)
            try {
                while (true) {
                    val ev = awaitPointerEvent()
                    for (c in ev.changes) {
                        var j = places.indexOf(c.id)
                        if (!c.pressed) { if (j >= 0) { Moteur.doigt(j, 0, 0f, 0f, 0f); places[j] = null }; continue }
                        if (j < 0) { if (c.previousPressed) continue; j = places.indexOf(null); if (j < 0) continue; places[j] = c.id }
                        // le stylet dose avec sa pression ; au doigt, la force est fixe
                        val f = if (c.type == PointerType.Stylus) (c.pressure * 1.3f).coerceIn(.05f, 1f) else .75f
                        val mode = if (c.type == PointerType.Eraser) 2 else e.geste
                        Moteur.doigt(j, mode, (c.position.x / size.width).coerceIn(0f, 1f), (c.position.y / size.height).coerceIn(0f, 1f), f)
                        c.consume()
                    }
                }
            } finally {
                for (j in places.indices) if (places[j] != null) Moteur.doigt(j, 0, 0f, 0f, 0f)
            }
        }
    }) {
        tic // redessine à chaque image
        drawImage(image, IntOffset.Zero, IntSize(IMG, IMG), IntOffset.Zero, IntSize(size.width.toInt(), size.height.toInt()), filterQuality = FilterQuality.High)
        val pet = .45f * e.valeurs[Reglage.PETALES.ordinal]; val ray = .05f + .40f * e.valeurs[Reglage.RAYON.ordinal]
        fun point(a: Float): Offset { val r = ray * (1 + pet * cos(5 * a)) / (1 + pet); return Offset((.5f + r * cos(a)) * size.width, (.5f + r * sin(a)) * size.height) }
        trajet.rewind()
        for (i in 0..180) { val p = point(i / 180f * 6.2831855f); if (i == 0) trajet.moveTo(p.x, p.y) else trajet.lineTo(p.x, p.y) }
        val joue = pos.any { it >= 0 }
        drawPath(trajet, Luciole.copy(alpha = if (joue) .28f else .12f), style = Stroke(7.dp.toPx()))
        drawPath(trajet, Luciole.copy(alpha = if (joue) .95f else .55f), style = Stroke(1.6.dp.toPx()))
        // une luciole par membre, une couleur par colonie ; groupées, leurs halos s'additionnent
        pos.forEachIndexed { i, v ->
            if (v >= 0) {
                val p = point(v * 6.2831855f); val c = LUCIOLES[(i / Moteur.ESSAIM) % LUCIOLES.size]
                drawCircle(c.copy(alpha = .22f), 10.dp.toPx(), p, blendMode = BlendMode.Plus)
                drawCircle(c, 4.dp.toPx(), p); drawCircle(Color.White, 2.dp.toPx(), p)
            }
        }
    }
}

private fun peindre(u: FloatArray, px: IntArray) {
    var o = 0
    for (y in 0 until IMG) {
        val fy = y * (N - 1f) / (IMG - 1); val iy = fy.toInt().coerceAtMost(N - 2); val ty = fy - iy
        for (x in 0 until IMG) {
            val fx = x * (N - 1f) / (IMG - 1); val ix = fx.toInt().coerceAtMost(N - 2); val tx = fx - ix
            val i = iy * N + ix; val a = u[i]; val b = u[i + 1]; val c = u[i + N]; val d = u[i + N + 1]
            val h = (a + (b - a) * tx) * (1 - ty) + (c + (d - c) * tx) * ty
            val gx = ((b - a) * (1 - ty) + (d - c) * ty) * 5f; val gy = ((c - a) * (1 - tx) + (d - b) * tx) * 5f
            // lumière rasante venant d'en haut à gauche
            val l = ((gx * .55f + gy * .7f + .75f) / sqrt(1 + gx * gx + gy * gy) / .75f).coerceIn(.25f, 1.7f)
            val t = TEINTES[((h * .42f + .42f) * 255).toInt().coerceIn(0, 255)]
            fun k(s: Int) = (((t shr s) and 255) * l).toInt().coerceAtMost(255)
            px[o++] = (255 shl 24) or (k(16) shl 16) or (k(8) shl 8) or k(0)
        }
    }
}
