package com.ankool29.osccolony

import com.ankool29.osccolony.lieu.*
import java.io.File
import kotlin.random.Random
import org.junit.Assert.*
import org.junit.Test

class LieuTest {
    private val source = File("src/main/cpp/lieu.h").readText()
    @Test fun memesReglagesQueLeMoteur() {
        val c = Regex("""X\((\w+), ([\d.]+)f\)""").findAll(source).map { it.groupValues[1] to it.groupValues[2].toFloat() }.toList()
        assertEquals(c, ReglageLieu.entries.map { it.name to it.depart })
        assertEquals(Regex("""enum Matiere \{ (.*), MATIERES""").find(source)!!.groupValues[1].split(", "), Matiere.entries.map { it.name })
        assertEquals(Regex("""enum Frappe \{ (.*), FRAPPES""").find(source)!!.groupValues[1].split(", "), Frappe.entries.map { it.name })
        assertTrue("MURS = $MURS" in source && "VUE = 2 + 3 * MURS" in source)
        assertEquals(ReglageLieu.entries.toSet(), GroupeLieu.entries.flatMap { it.reglages }.toSet())
    }
    @Test fun lesPiecesTiennentDansLaVue() {
        for (p in Piece.entries) for (g in 0..40) for (h in listOf(1f, 1.3f, 1.7f)) { val l = p.coins(h, Random(g)); assertTrue("${p.nom} $h", l.size in 3..MURS && l.all { it.x in 0f..1f && it.y in 0f..h }); val r = coinsDe(l.enTexte())!!; assertEquals(l.enTexte(), r.enTexte()) }
        assertNull(coinsDe(null)); assertNull(coinsDe("")); assertNull(coinsDe("1,2,PIERRE")); assertNull(coinsDe("1,2,X;1,2,X;1,2,X")); assertNull(coinsDe("NaN,2,PIERRE;1,2,PIERRE;1,3,PIERRE"))
    }
    /** Le son dessiné reste dans la pièce, même par les portes. */
    @Test fun lesEclatsNeFuientPas() {
        for (p in listOf(Piece.CHAMBRE, Piece.COULOIR, Piece.ESCALIER)) {
            val l = p.coins(1.4f); val xy = FloatArray(2 * MURS); val m = IntArray(MURS); l.forEachIndexed { i, c -> xy[2 * i] = c.x; xy[2 * i + 1] = c.y; m[i] = c.mur.ordinal }
            val e = Eclats(); e.semer(.5f, .7f, 40, 1f, .3f); repeat(600) { e.avancer(.016f, xy, m, l.size, 0f) }
            val dedans = (0 until 40).count { i -> var c = false; for (a in l.indices) { val b = (a + 1) % l.size; if ((l[a].y > e.y[i]) != (l[b].y > e.y[i]) && e.x[i] < (l[b].x - l[a].x) * (e.y[i] - l[a].y) / (l[b].y - l[a].y) + l[a].x) c = !c }; c && e.vie[i] > 0 }
            assertTrue("${p.nom} : $dedans", dedans >= 38)
        }
    }
}
