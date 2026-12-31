package com.ankool29.osccolony

import com.ankool29.osccolony.jardin.*
import java.io.File
import org.junit.Assert.*
import org.junit.Test

class JardinTest {
    private val source = File("src/main/cpp/jardin.h").readText()
    @Test fun memesReglagesQueLeMoteur() {
        val c = Regex("""X\((\w+), ([\d.]+)f\)""").findAll(source).map { it.groupValues[1] to it.groupValues[2].toFloat() }.toList()
        assertEquals(c, ReglageJardin.entries.map { it.name to it.depart })
        assertEquals(Regex("""enum Espece \{ (.*), ESPECES""").find(source)!!.groupValues[1].split(", "), Espece.entries.map { it.name })
        assertTrue("PLANTES = $PLANTES, NOEUDS = $NOEUDS, CN = $CN, CP = $CP, CHUTES = $CHUTES" in source && "SOL = .14f" in source && "GAMMES = ${GAMMES.size};" in source)
        assertEquals(ReglageJardin.entries.toSet(), GroupeJardin.entries.flatMap { it.reglages }.toSet())
        assertEquals(12, NOTES.size)
    }
    @Test fun jardinGarde() {
        val v = FloatArray(VUE) { if (it % 3 == 0) -1f else if (it % 3 == 1) 0f else it * .37f }
        assertArrayEquals(v, vueDe(v.enTexte())!!, 0f); assertNull(vueDe(null)); assertNull(vueDe("1 2 3"))
    }
}
