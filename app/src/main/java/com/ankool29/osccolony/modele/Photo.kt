package com.ankool29.osccolony.modele

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

/** Image ARGB, ligne par ligne. */
class Photo(val px: IntArray, val l: Int, val h: Int) {
    fun r(i: Int) = (px[i] shr 16) and 255
    fun v(i: Int) = (px[i] shr 8) and 255
    fun b(i: Int) = px[i] and 255
    val clarte by lazy { FloatArray(l * h) { (.299f * r(it) + .587f * v(it) + .114f * b(it)) / 255f } }
}

enum class Lecture(val nom: String) { RELIEF("Relief"), HORIZON("Horizon"), MOTIF("Motif"), COULEURS("Couleurs") }

/** Ce qu'on tire d'une photo : la sculpture, ce qu'on a repéré (points de 0 à 1 à tracer sur la photo) et une phrase. */
class Trouvaille(val sculpture: FloatArray, val trace: List<Pair<Float, Float>>, val texte: String)

/** Transforme une photo en sculpture FIN x FIN. Aucune dépendance Android : testable tel quel. */
object Atelier {
    const val FIN = 256
    private const val TOUR = 1024
    private const val HARMO = 120

    fun lire(p: Photo, mode: Lecture): Trouvaille = when (mode) {
        Lecture.RELIEF -> relief(p)
        Lecture.HORIZON -> horizon(p)
        Lecture.MOTIF -> motif(p)
        Lecture.COULEURS -> couleurs(p)
    }

    // ---- la photo entière devient le relief : clair = bosse, sombre = creux ----
    private fun relief(p: Photo): Trouvaille {
        val c = min(p.l, p.h); val x0 = (p.l - c) / 2; val y0 = (p.h - c) / 2
        val s = FloatArray(FIN * FIN)
        for (y in 0 until FIN) for (x in 0 until FIN) {
            // moyenne de la zone couverte par ce point
            val xa = x0 + x * c / FIN; val xb = max(xa + 1, x0 + (x + 1) * c / FIN); val ya = y0 + y * c / FIN; val yb = max(ya + 1, y0 + (y + 1) * c / FIN)
            var t = 0f
            for (j in ya until yb) for (i in xa until xb) t += p.clarte[j * p.l + i]
            s[y * FIN + x] = t / ((xb - xa) * (yb - ya))
        }
        val flou = flouter(flouter(s, FIN, FIN, 1), FIN, FIN, 1)
        val tri = flou.sortedArray(); val bas = tri[tri.size / 50]; val haut = tri[tri.size - 1 - tri.size / 50]
        val e = max(.08f, haut - bas); val m = (haut + bas) / 2
        for (i in flou.indices) flou[i] = ((flou[i] - m) / e * 1.8f).coerceIn(-1f, 1f)
        val cadre = listOf(x0 to y0, x0 + c to y0, x0 + c to y0 + c, x0 to y0 + c, x0 to y0).map { (x, y) -> x.toFloat() / p.l to y.toFloat() / p.h }
        return Trouvaille(flou, cadre, if (haut - bas < .08f) "Photo très unie : relief peu marqué" else "Clair : bosse. Sombre : creux")
    }

    // ---- la ligne qui sépare le mieux le haut du bas, colonne par colonne ----
    private fun horizon(p: Photo): Trouvaille {
        val l = p.l; val h = p.h; val d = max(2, h / 60)
        // différence de couleur entre juste au-dessus et juste au-dessous
        val cumul = Array(3) { FloatArray(l * (h + 1)) }
        for (x in 0 until l) for (y in 0 until h) { val i = y * l + x; for (k in 0..2) cumul[k][(y + 1) * l + x] = cumul[k][i] + when (k) { 0 -> p.r(i); 1 -> p.v(i); else -> p.b(i) } }
        fun bord(x: Int, y: Int): Float { var s = 0f; for (c in cumul) s += abs(2 * c[y * l + x] - c[(y - d) * l + x] - c[(y + d) * l + x]) / d; return s / 765f }
        val pas = 6; val cout = FloatArray(l * h) { 1e9f }; val vient = IntArray(l * h)
        for (y in d until h - d) cout[y * l] = -bord(0, y)
        for (x in 1 until l) for (y in d until h - d) {
            var best = 1e9f; var by = y
            for (q in max(d, y - pas)..min(h - d - 1, y + pas)) { val c = cout[q * l + x - 1] + .012f * abs(q - y); if (c < best) { best = c; by = q } }
            cout[y * l + x] = best - bord(x, y); vient[y * l + x] = by
        }
        val ligne = IntArray(l); ligne[l - 1] = (d until h - d).minByOrNull { cout[it * l + l - 1] }!!
        for (x in l - 1 downTo 1) ligne[x - 1] = vient[ligne[x] * l + x]
        val haut = FloatArray(l) { (h / 2f - ligne[it]) / h }
        // les deux bouts se rejoignent : on retire la pente qui les sépare
        val n = max(1, l / 40); val a = haut.take(n).average().toFloat(); val b = haut.takeLast(n).average().toFloat()
        val tour = FloatArray(TOUR) { val x = it * (l - 1f) / TOUR; val i = x.toInt(); val f = x - i; haut[i] + f * (haut[min(l - 1, i + 1)] - haut[i]) - a - (b - a) * it / TOUR }
        val net = (0 until l).map { bord(it, ligne[it]) }.average()
        val plat = (tour.max() - tour.min()) < .025f
        return Trouvaille(anneau(tour, if (plat) .025f else 0f), (0 until l step 2).map { it.toFloat() / l to ligne[it].toFloat() / h },
            when { plat -> "Horizon presque plat : son très doux"; net < .08 -> "Ligne peu nette : j'ai suivi le bord le plus marqué"; else -> "Horizon trouvé" })
    }

    // ---- le motif qui se répète : sa taille, puis son cycle moyen ----
    private fun motif(p: Photo): Trouvaille {
        val (px, sx) = periode(p, false); val (py, sy) = periode(p, true)
        val vertical = sy > sx; val per = if (vertical) py else px; val score = max(sx, sy)
        val long = if (vertical) p.h else p.l; val large = if (vertical) p.l else p.h
        fun en(u: Int, w: Int) = if (vertical) p.clarte[u * p.l + w] else p.clarte[w * p.l + u]
        val cases = 128
        fun plier(w: Int): FloatArray? {
            val s = FloatArray(cases); val q = FloatArray(cases)
            for (u in 0 until long) { val f = u / per * cases; val g = (f % cases); val i = g.toInt() % cases; val t = g - i; s[i] += (1 - t) * en(u, w); q[i] += 1 - t; s[(i + 1) % cases] += t * en(u, w); q[(i + 1) % cases] += t }
            if (q.all { it < 1e-3f }) return null
            // cases sans mesure (petits motifs) : on relie les voisines
            for (i in 0 until cases) if (q[i] > 1e-3f) s[i] /= q[i]
            for (i in 0 until cases) if (q[i] <= 1e-3f) { var a = i; while (q[(a + cases) % cases] <= 1e-3f) a--; var b = i; while (q[b % cases] <= 1e-3f) b++; val f = (i - a).toFloat() / (b - a); s[i] = s[(a + cases) % cases] * (1 - f) + s[b % cases] * f }
            val m = s.average().toFloat(); for (i in 0 until cases) s[i] -= m
            return s
        }
        val rangs = (0 until large step max(1, large / 96)).mapNotNull(::plier)
        // les rangées décalées (briques, écailles) sont recalées avant la moyenne
        var modele = rangs.maxByOrNull { r -> r.sumOf { (it * it).toDouble() } }!!
        repeat(3) {
            val somme = FloatArray(cases)
            for (r in rangs) {
                var best = -1e9f; var bd = 0
                for (dec in 0 until cases) { var s = 0f; for (i in 0 until cases) s += modele[i] * r[(i + dec) % cases]; if (s > best) { best = s; bd = dec } }
                for (i in 0 until cases) somme[i] += r[(i + bd) % cases]
            }
            for (i in 0 until cases) somme[i] /= rangs.size
            modele = somme
        }
        val tour = FloatArray(TOUR) { val x = it * cases.toFloat() / TOUR; val i = x.toInt(); val f = x - i; modele[i] * (1 - f) + modele[(i + 1) % cases] * f }
        val a = .5f - per / long / 2; val b = .5f + per / long / 2
        val trace = if (vertical) listOf(.02f to a, .98f to a, .98f to b, .02f to b, .02f to a) else listOf(a to .02f, b to .02f, b to .98f, a to .98f, a to .02f)
        val fois = Math.round(long / per)
        return Trouvaille(anneau(tour, .02f), trace, if (score < .25f) "Pas de motif net : essaie une photo plus régulière" else "Motif répété environ $fois fois")
    }

    /** Taille du motif en points et netteté (0 à 1), par autocorrélation. */
    private fun periode(p: Photo, vertical: Boolean): Pair<Float, Float> {
        val long = if (vertical) p.h else p.l; val large = if (vertical) p.l else p.h
        val maxi = long / 2; val somme = DoubleArray(maxi + 2); var energie = 0.0
        val u = FloatArray(long)
        for (w in 0 until large step max(1, large / 96)) {
            for (i in 0 until long) u[i] = if (vertical) p.clarte[i * p.l + w] else p.clarte[w * p.l + i]
            // on retire l'éclairage général, plus lent que le motif
            val c = FloatArray(long + 1); for (i in 0 until long) c[i + 1] = c[i] + u[i]
            val g = long / 5; val z = FloatArray(long) { val a = max(0, it - g); val b = min(long, it + g + 1); u[it] - (c[b] - c[a]) / (b - a) }
            for (t in 0..maxi + 1) { var s = 0.0; for (i in 0 until long - t) s += z[i] * z[i + t]; somme[t] += s / (long - t) }
            energie += z.sumOf { (it * it).toDouble() } / long
        }
        if (energie < 1e-5) return long / 4f to 0f
        for (t in somme.indices) somme[t] /= energie
        var t = 1; while (t < maxi && somme[t] > 0) t++  // sort du pic central
        val pics = (max(5, t)..maxi).filter { somme[it] > somme[it - 1] && somme[it] >= somme[it + 1] }
        val top = pics.maxOfOrNull { somme[it] } ?: return long / 4f to 0f
        if (top <= 0) return pics.first { somme[it] == top }.toFloat() to 0f // rien ne se répète : fréquent sur une photo ordinaire
        // le premier pic presque aussi haut que le meilleur : le motif, pas deux motifs
        val k = pics.first { somme[it] >= .8 * top }
        val den = somme[k - 1] - 2 * somme[k] + somme[k + 1]; val f = if (abs(den) > 1e-9) .5 * (somme[k - 1] - somme[k + 1]) / den else 0.0
        return (k + f).toFloat() to top.toFloat().coerceIn(0f, 1f)
    }

    // ---- chaque teinte dose une harmonique, du rouge (grave) au violet (aigu) ----
    private fun couleurs(p: Photo): Trouvaille {
        val nh = 24; val part = FloatArray(nh + 1); val haut = FloatArray(nh + 1); var gris = 0f
        for (y in 0 until p.h) for (x in 0 until p.l) {
            val i = y * p.l + x; val r = p.r(i); val v = p.v(i); val b = p.b(i); val mx = max(r, max(v, b)); val mn = min(r, min(v, b)); val d = mx - mn
            val vif = if (mx == 0) 0f else d.toFloat() / mx * mx / 255f
            gris += (1 - vif) * mx / 255f
            if (d < 12) continue
            var t = when (mx) { r -> ((v - b).toFloat() / d + 6) % 6; v -> (b - r).toFloat() / d + 2; else -> (r - v).toFloat() / d + 4 } * 60
            if (t > 330) t = 0f // rose et rouge : même grave
            val k = 1 + (min(t, 285f) / 285f * (nh - 1) + .5f).toInt()
            part[k] += vif; haut[k] += vif * y / p.h
        }
        val total = (part.sum() + .15f * gris).coerceAtLeast(1e-6f)
        val amp = FloatArray(nh + 1); amp[1] = sqrt((part[1] + .15f * gris) / total)
        for (k in 2..nh) amp[k] = sqrt(part[k] / total) / k.toFloat().pow(.35f)
        // la hauteur moyenne de la teinte dans la photo décale son harmonique : deux photos aux mêmes couleurs diffèrent
        val ph = FloatArray(nh + 1) { if (part[it] > 0) haut[it] / part[it] * 6.2831855f else 0f }
        val tour = FloatArray(TOUR) { i -> var s = 0f; for (k in 1..nh) if (amp[k] > .01f) s += amp[k] * sin(6.2831855f * k * i / TOUR + ph[k]); s }
        val nb = (1..nh).count { sqrt(part[it] / total) > .12f }
        return Trouvaille(anneau(tour, 0f), emptyList(), when { part.sum() / total < .1f -> "Photo presque grise : son pur"; nb <= 1 -> "Une teinte dominante"; else -> "$nb teintes, $nb harmoniques" })
    }

    /**
     * Pose un cycle tout autour du centre. Au bord il garde tous ses détails, vers le centre il s'adoucit :
     * le bouton Rayon devient ainsi un réglage de brillance.
     */
    internal fun anneau(tour: FloatArray, plancher: Float): FloatArray {
        val c = FloatArray(HARMO + 1); val s = FloatArray(HARMO + 1)
        for (k in 1..HARMO) { for (i in tour.indices) { val a = 2 * PI * k * i / TOUR; c[k] += (tour[i] * cos(a)).toFloat(); s[k] += (tour[i] * sin(a)).toFloat() }; c[k] *= 2f / TOUR; s[k] *= 2f / TOUR }
        val rayons = 40; val crete = max(plancher, max(1e-5f, tour.max() - tour.average().toFloat()).coerceAtLeast(tour.average().toFloat() - tour.min()))
        val cosinus = FloatArray(TOUR) { cos(2 * PI * it / TOUR).toFloat() }
        val nappes = Array(rayons) { q ->
            val coupe = 3f * (HARMO / 3f).pow(q / (rayons - 1f)); val u = FloatArray(TOUR)
            for (k in 1..HARMO) { val g = exp(-(k / coupe).pow(2)) * .9f / crete; if (g * hypot(c[k], s[k]) < 1e-5f) continue; for (i in 0 until TOUR) u[i] += g * (c[k] * cosinus[k * i and TOUR - 1] + s[k] * cosinus[(k * i - TOUR / 4) and TOUR - 1]) }
            u
        }
        return FloatArray(FIN * FIN) { i ->
            val x = (i % FIN) / (FIN - 1f) - .5f; val y = (i / FIN) / (FIN - 1f) - .5f; val r = hypot(x, y)
            val a = ((atan2(y, x) / (2 * PI).toFloat() + 1) % 1f) * TOUR; val ia = a.toInt() and TOUR - 1; val fa = a - a.toInt()
            val q = ((r - .05f) / .40f).coerceIn(0f, 1f) * (rayons - 1); val iq = min(rayons - 2, q.toInt()); val fq = q - iq
            fun n(j: Int) = nappes[j][ia] * (1 - fa) + nappes[j][ia + 1 and TOUR - 1] * fa
            ((n(iq) * (1 - fq) + n(iq + 1) * fq) * min(1f, r / .04f)).coerceIn(-1f, 1f)
        }
    }

    private fun flouter(s: FloatArray, l: Int, h: Int, r: Int): FloatArray {
        val o = FloatArray(s.size)
        for (y in 0 until h) for (x in 0 until l) { var t = 0f; var n = 0; for (j in max(0, y - r)..min(h - 1, y + r)) for (i in max(0, x - r)..min(l - 1, x + r)) { t += s[j * l + i]; n++ }; o[y * l + x] = t / n }
        return o
    }
}
