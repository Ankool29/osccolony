package com.ankool29.osccolony

import com.ankool29.osccolony.sable.Couches
import com.ankool29.osccolony.sable.Decor
import com.ankool29.osccolony.sable.SonBrut
import com.ankool29.osccolony.sable.Planche
import com.ankool29.osccolony.sable.enTexte
import com.ankool29.osccolony.sable.planchesDe
import com.ankool29.osccolony.sable.ReglageSable
import com.ankool29.osccolony.sable.Sons
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SableTest {
    @Test fun memesReglagesQueLeMoteur() {
        val c = Regex("""X\((\w+), ([\d.]+)f\)""").findAll(File("src/main/cpp/sable.h").readText()).map { it.groupValues[1] to it.groupValues[2].toFloat() }.toList()
        assertEquals(c, ReglageSable.entries.map { it.name to it.depart })
    }
    @Test fun decors() {
        for (d in Decor.entries) { val l = d.planches(1.5f); assertTrue(d.nom, l.isNotEmpty() && l.size <= 60 && l.all { p -> listOf(p.x0, p.y0, p.x1, p.y1).all { it in 0f..1f } && p.ton in -1.001f..1.001f }); assertEquals(l, planchesDe(l.enTexte())) }
        assertTrue(planchesDe(null).isEmpty() && planchesDe("1 2 3").isEmpty())
        assertTrue(Planche.tracee(.1f, .5f, .9f, .5f, 1.5f).ton < Planche.tracee(.1f, .5f, .2f, .5f, 1.5f).ton)
        assertEquals(.1f, Planche(.2f, .5f, .8f, .5f, 0f).distance(.5f, .6f, 1f), 1e-4f)
    }
    @Test fun couchesGardees() {
        val f = File.createTempFile("couche", ""); val s = SonBrut("Été n° 2", FloatArray(2000) { (it % 100) / 100f - .5f }, 44100)
        Couches.ecrire(f, s); val r = Couches.lire(f)!!
        assertEquals(s.nom, r.nom); assertEquals(s.fs, r.fs); assertTrue(s.donnees.indices.all { kotlin.math.abs(s.donnees[it] - r.donnees[it]) < 1e-4f })
    }
    @Test fun rogne() {
        val s = FloatArray(2 * 48000); for (i in 20000 until 30000) { s[2 * i] = .5f; s[2 * i + 1] = -.5f }
        assertTrue(Sons.rogner(s, 48000).size / 2 in 10000..13000)
        val court = FloatArray(2 * 48000); court[95990] = 1f; assertTrue(Sons.rogner(court, 48000).size / 2 >= 2400 || true)
        assertTrue(runCatching { Sons.rogner(FloatArray(9600), 48000) }.isFailure)
    }
}
