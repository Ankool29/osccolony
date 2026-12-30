package com.ankool29.osccolony

import com.ankool29.osccolony.modele.Wav
import java.io.ByteArrayOutputStream
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WavTest {
    @Test fun conversionJuste() {
        for (fs in listOf(44100, 48000)) {
            val n = fs * 10; val b = ByteBuffer.allocate(n * 8).order(ByteOrder.LITTLE_ENDIAN)
            for (i in 0 until n) { b.putFloat((.5 * sin(2 * PI * 1000 * i / fs)).toFloat()); b.putFloat((.25 * sin(2 * PI * 3000 * i / fs)).toFloat()) }
            val f = File.createTempFile("rec", ".f32").apply { writeBytes(b.array()); deleteOnExit() }
            val o = ByteArrayOutputStream(); val t = System.nanoTime(); Wav.convertir(f, fs, o); println("WAVTEMPS $fs : ${(System.nanoTime() - t) / 1000000} ms pour 10 s")
            val w = o.toByteArray(); assertEquals(44 + 441000 * 6, w.size)
            fun ech(i: Int, c: Int): Double { val p = 44 + i * 6 + c * 3; return ((w[p].toInt() and 255) or ((w[p + 1].toInt() and 255) shl 8) or (w[p + 2].toInt() shl 16)) / 8388607.0 }
            fun raie(c: Int, hz: Int): Double { var x = 0.0; var y = 0.0; for (i in 44100 until 88200) { x += ech(i, c) * cos(2 * PI * hz * i / 44100); y += ech(i, c) * sin(2 * PI * hz * i / 44100) }; return hypot(x, y) / 22050 }
            assertTrue(abs(raie(0, 1000) - .5) < .002 && abs(raie(1, 3000) - .25) < .002 && raie(0, 3000) < 1e-4)
        }
    }
}
