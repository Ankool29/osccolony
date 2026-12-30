package com.ankool29.osccolony

import com.ankool29.osccolony.modele.Boite
import com.ankool29.osccolony.modele.CibleMidi
import com.ankool29.osccolony.modele.Midi
import com.ankool29.osccolony.modele.Reglage
import com.ankool29.osccolony.modele.Usine
import java.nio.file.Files
import kotlin.math.abs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SceneTest {
    @Test fun sonsGardesTelsQuels() {
        val d = Files.createTempDirectory("sons").toFile(); val b = Boite(d)
        assertEquals(8, Usine.sons.size)
        for ((nom, f) in Usine.sons) {
            val s = f(); assertTrue(nom, s.sculpture.size == 256 * 256 && s.sculpture.all { it in -1f..1f } && s.valeurs.size == Reglage.entries.size && s.valeurs.values.all { it in 0f..1f })
            b.garder(s); val r = b.ouvrir(nom)!!
            assertEquals(s.valeurs, r.valeurs); assertEquals(s.octave, r.octave); assertTrue(s.sculpture.indices.all { abs(s.sculpture[it] - r.sculpture[it]) < .005f })
        }
        assertEquals(Usine.sons.keys, b.noms().toSet())
        b.jeter("Marée"); assertEquals(7, b.noms().size); assertNull(b.ouvrir("Marée"))
        d.resolve("Casse.son").writeText("n'importe quoi"); assertNull(b.ouvrir("Casse"))
        b.garder(Usine.sons.getValue("Rosée")().let { com.ankool29.osccolony.modele.Son("a/b : été ?", it.valeurs, 2, it.sculpture) }); assertEquals(2, b.ouvrir("a/b : été ?")!!.octave)
    }

    @Test fun midi() {
        val j = ArrayList<String>()
        val m = Midi(object : CibleMidi {
            override fun note(n: Int, enfoncee: Boolean, force: Float) { j += if (enfoncee) "on $n ${Math.round(force * 127)}" else "off $n" }
            override fun molette(demiTons: Float) { j += "molette $demiTons" }
            override fun pedale(bas: Boolean) { j += "pedale $bas" }
            override fun modulation(x: Float) { j += "mod $x" }
            override fun pression(x: Float) { j += "pression $x" }
        })
        fun envoyer(vararg o: Int) { val b = ByteArray(o.size) { o[it].toByte() }; m.recevoir(b, 0, b.size) }
        envoyer(0x90, 60, 0xF8, 100, 64, 127, 60, 0); envoyer(0xE0, 127, 127); envoyer(0xB0, 1, 127, 64, 127); envoyer(0xD0, 127); m.toutLacher()
        assertEquals(listOf("on 60 100", "on 64 127", "off 60", "molette ${8191 / 8192f * 2}", "mod 1.0", "pedale true", "pression 1.0", "off 64", "molette 0.0", "pression 0.0", "pedale false"), j)
    }
}
