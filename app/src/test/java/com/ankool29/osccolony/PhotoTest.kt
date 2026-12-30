package com.ankool29.osccolony

import com.ankool29.osccolony.modele.Atelier
import com.ankool29.osccolony.modele.Lecture
import com.ankool29.osccolony.modele.Photo
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random
import org.junit.Assert.assertTrue
import org.junit.Test

class PhotoTest {
    private val n = Atelier.FIN
    private fun photo(l: Int, h: Int, f: (Int, Int) -> Int) = Photo(IntArray(l * h) { f(it % l, it / l) }, l, h)
    private fun rvb(r: Int, v: Int, b: Int) = (255 shl 24) or (r.coerceIn(0, 255) shl 16) or (v.coerceIn(0, 255) shl 8) or b.coerceIn(0, 255)
    private fun gris(g: Int) = rvb(g, g, g)
    private fun tour(s: FloatArray, r: Double) = FloatArray(360) { val a = 2 * PI * it / 360; val x = ((.5 + r * cos(a)) * (n - 1)).toInt(); val y = ((.5 + r * sin(a)) * (n - 1)).toInt(); s[y * n + x] }
    private fun harmo(t: FloatArray, k: Int): Double { var c = 0.0; var s = 0.0; t.forEachIndexed { i, v -> c += v * cos(2 * PI * k * i / t.size); s += v * sin(2 * PI * k * i / t.size) }; return 2 * hypot(c, s) / t.size }
    private fun ressemble(a: FloatArray, b: FloatArray): Double { val ma = a.average(); val mb = b.average(); var s = 0.0; var x = 0.0; var y = 0.0; for (i in a.indices) { s += (a[i] - ma) * (b[i] - mb); x += (a[i] - ma) * (a[i] - ma); y += (b[i] - mb) * (b[i] - mb) }; return s / sqrt(x * y + 1e-12) }

    @Test fun reliefClairEnBosse() {
        val s = Atelier.lire(photo(400, 300) { x, _ -> if (x < 200) gris(220) else gris(30) }, Lecture.RELIEF).sculpture
        assertTrue(s[128 * n + 40] > .7f && s[128 * n + 215] < -.7f)
    }

    @Test fun horizonSuitLesCollines() {
        val al = Random(3)
        fun crete(x: Double) = 150 + 40 * sin(2 * PI * x) + 18 * sin(2 * PI * 3 * x + 1)
        val t = Atelier.lire(photo(384, 288) { x, y -> val b = al.nextInt(-12, 13); if (y < crete(x / 384.0)) rvb(130 + b, 180 + b, 235 + b) else rvb(60 + b, 90 + b, 40 + b) }, Lecture.HORIZON)
        assertTrue(t.trace.all { (x, y) -> abs(y * 288 - crete(x.toDouble())) < 5 })
        val voulu = FloatArray(360) { (-crete(it / 360.0)).toFloat() }
        assertTrue("forme", ressemble(tour(t.sculpture, .44), voulu) > .97)
    }

    @Test fun horizonEnPenteSeReferme() {
        val s = tour(Atelier.lire(photo(300, 300) { x, y -> if (y < 80 + x / 3) gris(230) else gris(40) }, Lecture.HORIZON).sculpture, .4)
        assertTrue(s.max() - s.min() < .9f)
    }

    @Test fun motifRetrouve() {
        for (per in listOf(23.5, 40.0)) for (vertical in listOf(false, true)) {
            val t = Atelier.lire(photo(384, 384) { x, y -> val u = if (vertical) y else x; val f = (u / per) % 1; gris(if (f < .25) 220 else 60) }, Lecture.MOTIF)
            assertTrue(t.texte, t.texte.contains("${Math.round(384 / per)} fois"))
            val c = tour(t.sculpture, .44); assertTrue("carré à 25 %", abs(harmo(c, 2) / harmo(c, 1) - .707) < .12)
        }
    }

    @Test fun briquesDecalees() {
        val t = Atelier.lire(photo(384, 256) { x, y -> val f = ((x + if (y / 32 % 2 == 0) 0 else 24) / 48.0) % 1; gris(if (f < .1 || y % 32 < 3) 210 else 90) }, Lecture.MOTIF)
        val c = tour(t.sculpture, .44); assertTrue(harmo(c, 1) > .1)
    }

    @Test fun couleursEnHarmoniques() {
        val rouge = tour(Atelier.lire(photo(100, 100) { _, _ -> rvb(220, 20, 20) }, Lecture.COULEURS).sculpture, .4)
        assertTrue((2..20).all { harmo(rouge, it) < .03 * harmo(rouge, 1) })
        val deux = tour(Atelier.lire(photo(100, 100) { x, _ -> if (x < 50) rvb(220, 20, 20) else rvb(20, 220, 20) }, Lecture.COULEURS).sculpture, .44)
        assertTrue("vert = 11e", harmo(deux, 11) > .2 * harmo(deux, 1) && harmo(deux, 6) < .05)
    }

    @Test fun jamaisDePlantage() {
        val al = Random(1)
        val cas = listOf(photo(300, 200) { _, _ -> gris(128) }, photo(200, 300) { _, _ -> gris(0) }, photo(256, 256) { _, _ -> al.nextInt() or (255 shl 24) }, photo(64, 512) { x, y -> gris(x * y % 256) }, photo(512, 40) { x, _ -> gris(x / 2) })
        for (p in cas) for (m in Lecture.entries) assertTrue(Atelier.lire(p, m).sculpture.all { it in -1f..1f })
    }

    /** Images qui ressemblent à de vraies photos : grandes taches douces, dégradés, grain, tous formats. */
    @Test fun photosOrdinaires() {
        val al = Random(9); var ratees = ""
        val tailles = listOf(384 to 512, 512 to 384, 288 to 512, 512 to 288, 236 to 512, 512 to 512, 512 to 32)
        repeat(60) { n ->
            val (l, h) = tailles[n % tailles.size]
            val t = List(1 + n % 7) { FloatArray(6) { al.nextFloat() } }; val grain = n % 4 * 6
            val p = photo(l, h) { x, y ->
                var a = 40f + 60f * y / h; var b = 90f
                for (q in t) { val dx = (x.toFloat() / l - q[0]) / (.05f + .5f * q[2]); val dy = (y.toFloat() / h - q[1]) / (.05f + .5f * q[3]); val g = kotlin.math.exp(-(dx * dx + dy * dy)); a += 150 * (q[4] - .4f) * g; b += 150 * (q[5] - .4f) * g }
                val d = if (grain == 0) 0 else al.nextInt(-grain, grain + 1); rvb(a.toInt() + d, b.toInt() + d, ((a + b) / 2).toInt() + d)
            }
            for (m in Lecture.entries) runCatching { assertTrue(Atelier.lire(p, m).sculpture.all { it in -1f..1f }) }.onFailure { ratees += "$m $l x $h : $it\n" }
        }
        assertTrue(ratees, ratees.isEmpty())
    }
}
