package com.ankool29.osccolony.sable

import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/** Un trait solide, x et y de 0 à 1. Le ton va de -1 (grave) à 1 (aigu). [tourne] : elle tourne autour du centre. */
data class Planche(val x0: Float, val y0: Float, val x1: Float, val y1: Float, val ton: Float, val tourne: Boolean = false) {
    /** Distance d'un point à la planche, en largeurs de boîte ([h] : hauteur de la boîte). */
    fun distance(x: Float, y: Float, h: Float): Float {
        val ex = x1 - x0; val ey = (y1 - y0) * h; val rx = x - x0; val ry = (y - y0) * h; val l = ex * ex + ey * ey
        val t = if (l > 1e-9f) ((rx * ex + ry * ey) / l).coerceIn(0f, 1f) else 0f
        return hypot(rx - t * ex, ry - t * ey)
    }

    companion object {
        /** Une planche tracée au doigt : longue, elle est grave ; courte, elle est aiguë. */
        fun tracee(x0: Float, y0: Float, x1: Float, y1: Float, h: Float) = Planche(x0, y0, x1, y1, (1f - 2f * (hypot(x1 - x0, (y1 - y0) * h) - .06f) / .74f).coerceIn(-1f, 1f))
    }
}

/** Les décors tout faits. */
enum class Decor(val nom: String) {
    SABLIER("Sablier"), MARCHES("Marches"), TAMIS("Tamis"), MOULIN("Moulin");

    fun planches(h: Float): List<Planche> = when (this) {
        SABLIER -> { val g = .065f; val p = .5f - g; val e = .02f; val y = .24f
            listOf(Planche(0f, .5f - y, p, .5f - e, -.6f), Planche(1f, .5f - y, 1 - p, .5f - e, -.2f), Planche(p, .5f - e, p, .5f + e, .9f), Planche(1 - p, .5f - e, 1 - p, .5f + e, .9f), Planche(p, .5f + e, 0f, .5f + y, .2f), Planche(1 - p, .5f + e, 1f, .5f + y, .6f)) }
        MARCHES -> List(6) { i -> val y = .16f + .125f * i; val ton = 1f - .4f * i; if (i % 2 == 0) Planche(0f, y, .66f, y + .075f, ton) else Planche(1f, y, .34f, y + .075f, ton) }
        // des clous en quinconce, du grave à gauche à l'aigu à droite
        TAMIS -> buildList { for (l in 0 until 7) { val n = if (l % 2 == 0) 7 else 6; for (c in 0 until n) { val x = if (l % 2 == 0) (c + .5f) / 7 else (c + 1f) / 7; add(Planche(x, .24f + .085f * l, x, .24f + .085f * l, 2 * x - 1)) } } }
        MOULIN -> List(5) { i -> val a = i * 6.2831855f / 5; Planche(.5f + .06f * cos(a), .5f + .06f * sin(a) / h, .5f + .40f * cos(a), .5f + .40f * sin(a) / h, -1f + .5f * i, true) }
    }
}

fun List<Planche>.enNombres() = FloatArray(6 * size) { val p = this[it / 6]; when (it % 6) { 0 -> p.x0; 1 -> p.y0; 2 -> p.x1; 3 -> p.y1; 4 -> p.ton; else -> if (p.tourne) 1f else 0f } }
fun List<Planche>.enTexte() = enNombres().joinToString(" ")
fun planchesDe(t: String?): List<Planche> = t.orEmpty().split(' ').mapNotNull { it.toFloatOrNull() }.chunked(6).filter { it.size == 6 }.map { (a, b, c, d, e) -> Planche(a, b, c, d, e) }.let { l -> val n = t.orEmpty().split(' ').mapNotNull { it.toFloatOrNull() }; l.mapIndexed { i, p -> p.copy(tourne = n[6 * i + 5] > .5f) } }
