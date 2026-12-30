package com.ankool29.osccolony.modele

import java.io.File
import java.io.OutputStream
import java.io.RandomAccessFile
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.channels.FileChannel
import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/** Convertit un enregistrement brut (float stéréo entrelacé) en WAV stéréo 24 bits à 44,1 kHz, lisible par la MPC. */
object Wav {
    const val FS = 44100

    fun convertir(brut: File, fs: Int, sortie: OutputStream) {
        RandomAccessFile(brut, "r").use { f ->
            val entree = f.channel.map(FileChannel.MapMode.READ_ONLY, 0, f.length() / 8 * 8).order(ByteOrder.LITTLE_ENDIAN).asFloatBuffer()
            val n = entree.limit() / 2
            val total = (n.toLong() * FS / fs).toInt()
            val s = sortie.buffered(1 shl 16)
            s.write(entete(total))
            // Rééchantillonnage : sinus cardinal fenêtré, une table par phase
            val d = pgcd(FS, fs)
            val haut = FS / d
            val bas = fs / d
            val coupe = min(1.0, FS.toDouble() / fs) * 0.97
            val demi = if (fs == FS) 0 else ceil(32 / coupe).toInt()
            val tables = if (fs == FS) emptyArray() else Array(haut) { p ->
                val t = DoubleArray(2 * demi) { k ->
                    val x = k - demi + 1 - p.toDouble() / haut
                    val sinc = if (x == 0.0) coupe else sin(PI * coupe * x) / (PI * x)
                    val w = x / demi
                    sinc * (0.42 + 0.5 * cos(PI * w) + 0.08 * cos(2 * PI * w))
                }
                val somme = t.sum()
                DoubleArray(t.size) { t[it] / somme }
            }
            val fondu = min(FS / 200, total / 2) // 5 ms au début et à la fin : pas de clic
            val trame = ByteArray(6)
            for (i in 0 until total) {
                var g = 0.0
                var d = 0.0
                if (fs == FS) {
                    g = entree.get(2 * i).toDouble()
                    d = entree.get(2 * i + 1).toDouble()
                } else {
                    val pos = i.toLong() * bas
                    val i0 = (pos / haut).toInt()
                    val t = tables[(pos % haut).toInt()]
                    for (k in t.indices) {
                        val j = i0 + k - demi + 1
                        if (j in 0 until n) {
                            g += t[k] * entree.get(2 * j)
                            d += t[k] * entree.get(2 * j + 1)
                        }
                    }
                }
                var a = 1.0
                if (i < fondu) a *= i.toDouble() / fondu
                if (total - 1 - i < fondu) a *= (total - 1 - i).toDouble() / fondu
                for (c in 0..1) {
                    val v = (((if (c == 0) g else d) * a).coerceIn(-1.0, 1.0) * 8388607).toInt()
                    trame[3 * c] = v.toByte()
                    trame[3 * c + 1] = (v shr 8).toByte()
                    trame[3 * c + 2] = (v shr 16).toByte()
                }
                s.write(trame)
            }
            s.flush()
        }
    }

    private fun entete(trames: Int): ByteArray {
        val octets = trames * 6
        return ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN)
            .put("RIFF".toByteArray()).putInt(36 + octets).put("WAVEfmt ".toByteArray()).putInt(16)
            .putShort(1).putShort(2).putInt(FS).putInt(FS * 6).putShort(6).putShort(24)
            .put("data".toByteArray()).putInt(octets).array()
    }

    private tailrec fun pgcd(a: Int, b: Int): Int = if (b == 0) a else pgcd(b, a % b)
}
