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

private const val IMG = Moteur.COTE

private val LUCIOLES = listOf(Luciole, Color(0xFF7DE8E0), Color(0xFFFFC94D), Color(0xFFFF8FA8), Color(0xFFB7A6FF))

@Composable
fun VueMembrane(e: Etat, m: Modifier) {
    val pos = remember { FloatArray(Moteur.POINTS) }
    val px = remember { IntArray(IMG * IMG) }
    val bmp = remember { Bitmap.createBitmap(IMG, IMG, Bitmap.Config.ARGB_8888) }
    val image = remember { bmp.asImageBitmap() }
    val trajet = remember { Path() }
    var tic by remember { mutableLongStateOf(0L) }
    LaunchedEffect(Unit) {
        while (true) withFrameNanos { t ->
            Moteur.positions(pos)
            Moteur.peindre(px)
            bmp.setPixels(px, 0, IMG, 0, 0, IMG, IMG)
            tic = t
        }
    }
    Canvas(m.clip(RoundedCornerShape(18.dp)).semantics { contentDescription = "Membrane" }.pointerInput(Unit) {
        awaitPointerEventScope {
            val places = arrayOfNulls<PointerId>(Moteur.DOIGTS - 1) // le dernier est réservé à la pression du clavier MIDI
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
