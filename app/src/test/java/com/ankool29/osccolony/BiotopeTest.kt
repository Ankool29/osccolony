package com.ankool29.osccolony

import com.ankool29.osccolony.biotope.*
import java.io.File
import org.junit.Assert.*
import org.junit.Test

class BiotopeTest {
    private val source = File("src/main/cpp/biotope.h").readText()
    @Test fun memesReglagesQueLeMoteur() {
        val c = Regex("""X\((\w+), ([\d.]+)f\)""").findAll(source).map { it.groupValues[1] to it.groupValues[2].toFloat() }.toList()
        assertEquals(c, ReglageBiotope.entries.map { it.name to it.depart })
    }
    @Test fun memesEspeces() = assertEquals(Regex("""enum Espece \{ (.*), ESPECES""").find(source)!!.groupValues[1].split(", "), Espece.entries.map { it.name })
    @Test fun etangGarde() {
        val v = FloatArray(MAX_VUE) { it * .37f - 1 }
        assertArrayEquals(v, vueDe(v.enTexte())!!, 0f)
        assertNull(vueDe(null)); assertNull(vueDe("1 2 3")); assertNull(vueDe(v.enTexte().replaceFirst("-1.0", "NaN")))
    }
}
