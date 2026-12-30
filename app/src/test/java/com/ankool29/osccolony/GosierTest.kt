package com.ankool29.osccolony

import com.ankool29.osccolony.gosier.*
import java.io.File
import org.junit.Assert.*
import org.junit.Test

class GosierTest {
    private val source = File("src/main/cpp/gosier.h").readText()
    @Test fun memesReglagesQueLeMoteur() {
        val c = Regex("""X\((\w+), ([\d.]+)f\)""").findAll(source).map { it.groupValues[1] to it.groupValues[2].toFloat() }.toList()
        assertEquals(c, ReglageGosier.entries.map { it.name to it.depart })
        assertEquals(Regex("""enum Voyelle \{ (.*), VOYELLES""").find(source)!!.groupValues[1].split(", ").map { it.drop(2) }, Bouche.entries.map { it.name })
        assertTrue("ANNEAUX = $ANNEAUX" in source && "REPERES = $REPERES" in source && "ANNEAUX + 6" in source)
        assertEquals(ReglageGosier.entries.toSet(), GroupeGosier.entries.flatMap { it.reglages }.toSet())
    }
    /** Le doigt posé sur un point du dessin retrouve l'anneau et le diamètre dessinés là. */
    @Test fun leDoigtTombeJuste() {
        for ((w, h) in listOf(1000f to 1000f, 1360f to 1100f, 900f to 1500f)) { val p = Profil(w, h)
            for (i in 0 until ANNEAUX) for (d in listOf(0f, .5f, 1.5f, 3f)) { val x = p.x(i.toFloat(), d); val y = p.y(i.toFloat(), d); assertTrue("$i $d", x in 0f..w && y in 0f..h); assertEquals(i.toFloat(), p.anneau(x, y), .05f); assertEquals(d, p.ecart(x, y), .02f) } }
    }
    @Test fun pousserEstStable() {
        val f = FloatArray(ANNEAUX) { 1.5f }; pousser(f, 30f, .2f); val g = f.copyOf(); pousser(f, 30f, .2f)
        assertArrayEquals(g, f, 0f); assertEquals(.2f, f[30], 1e-6f); assertEquals(1.5f, f[20], 1e-6f); assertTrue((4 until ANNEAUX).all { kotlin.math.abs(f[it] - f[it - 1]) < .7f })
        pousser(f, 0f, 3f); assertEquals(1.5f, f[0], 0f)
        assertArrayEquals(f, formeDe(f.joinToString(" "))!!, 0f); assertNull(formeDe("1 2")); assertNull(formeDe(null))
    }
}
