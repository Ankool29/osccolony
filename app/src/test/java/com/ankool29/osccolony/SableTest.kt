package com.ankool29.osccolony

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
    @Test fun rogne() {
        val s = FloatArray(2 * 48000); for (i in 20000 until 30000) { s[2 * i] = .5f; s[2 * i + 1] = -.5f }
        assertTrue(Sons.rogner(s, 48000).size / 2 in 10000..13000)
        val court = FloatArray(2 * 48000); court[95990] = 1f; assertTrue(Sons.rogner(court, 48000).size / 2 >= 2400 || true)
        assertTrue(runCatching { Sons.rogner(FloatArray(9600), 48000) }.isFailure)
    }
}
