package com.ankool29.osccolony

import com.ankool29.osccolony.modele.Reglage
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Test

class ReglagesTest {
    @Test fun memesReglagesQueLeMoteur() {
        val c = Regex("""X\((\w+), ([\d.]+)f\)""").findAll(File("src/main/cpp/params.h").readText()).map { it.groupValues[1] to it.groupValues[2].toFloat() }.toList()
        assertEquals(c, Reglage.entries.map { it.name to it.depart })
    }
}
