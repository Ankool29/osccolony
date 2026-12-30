package com.ankool29.osccolony.sable

import android.annotation.SuppressLint
import android.content.Context
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaRecorder
import android.net.Uri
import android.provider.OpenableColumns
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.max
import kotlin.math.min

/** Un son prêt à devenir sable : stéréo entrelacé. */
class SonBrut(val nom: String, val donnees: FloatArray, val fs: Int)

object Sons {
    const val MAX_S = 20

    /** Lit n'importe quel fichier audio que le téléphone sait décoder (WAV, MP3, M4A, OGG, FLAC...). */
    fun ouvrir(c: Context, u: Uri): SonBrut {
        val nom = c.contentResolver.query(u, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { if (it.moveToFirst()) it.getString(0) else null }?.substringBeforeLast('.') ?: "Son"
        val x = MediaExtractor()
        try {
            x.setDataSource(c, u, null)
            val piste = (0 until x.trackCount).first { x.getTrackFormat(it).getString(MediaFormat.KEY_MIME)!!.startsWith("audio/") }
            x.selectTrack(piste)
            val f = x.getTrackFormat(piste)
            val d = MediaCodec.createDecoderByType(f.getString(MediaFormat.KEY_MIME)!!)
            try {
                d.configure(f, null, null, 0); d.start()
                var fs = f.getInteger(MediaFormat.KEY_SAMPLE_RATE); var voies = f.getInteger(MediaFormat.KEY_CHANNEL_COUNT)
                var codage = if (f.containsKey(MediaFormat.KEY_PCM_ENCODING)) f.getInteger(MediaFormat.KEY_PCM_ENCODING) else AudioFormat.ENCODING_PCM_16BIT
                var sortie = FloatArray(fs * 4); var n = 0; var fini = false; val info = MediaCodec.BufferInfo(); var vide = 0
                while (n < fs * MAX_S * 2 && vide < 500) {
                    if (!fini) { val i = d.dequeueInputBuffer(10000); if (i >= 0) { val t = x.readSampleData(d.getInputBuffer(i)!!, 0); if (t < 0) { d.queueInputBuffer(i, 0, 0, 0, MediaCodec.BUFFER_FLAG_END_OF_STREAM); fini = true } else { d.queueInputBuffer(i, 0, t, x.sampleTime, 0); x.advance() } } }
                    val o = d.dequeueOutputBuffer(info, 10000)
                    if (o == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) { val g = d.outputFormat; fs = g.getInteger(MediaFormat.KEY_SAMPLE_RATE); voies = g.getInteger(MediaFormat.KEY_CHANNEL_COUNT); if (g.containsKey(MediaFormat.KEY_PCM_ENCODING)) codage = g.getInteger(MediaFormat.KEY_PCM_ENCODING) }
                    if (o < 0) { vide++; continue }
                    vide = 0
                    val b = d.getOutputBuffer(o)!!; b.position(info.offset); b.limit(info.offset + info.size)
                    val e = nombres(b.slice().order(ByteOrder.LITTLE_ENDIAN), codage); val trames = e.size / voies
                    if (n + 2 * trames > sortie.size) sortie = sortie.copyOf(max(sortie.size * 2, n + 2 * trames))
                    for (t in 0 until trames) { sortie[n++] = e[t * voies]; sortie[n++] = e[t * voies + min(1, voies - 1)] }
                    d.releaseOutputBuffer(o, false)
                    if (info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM != 0) break
                }
                return SonBrut(nom, rogner(sortie.copyOf(min(n, fs * MAX_S * 2)), fs), fs)
            } finally { runCatching { d.stop() }; d.release() }
        } finally { x.release() }
    }

    private fun nombres(b: ByteBuffer, codage: Int): FloatArray = when (codage) {
        AudioFormat.ENCODING_PCM_FLOAT -> FloatArray(b.remaining() / 4) { b.getFloat(it * 4) }
        AudioFormat.ENCODING_PCM_8BIT -> FloatArray(b.remaining()) { ((b.get(it).toInt() and 255) - 128) / 128f }
        AudioFormat.ENCODING_PCM_24BIT_PACKED -> FloatArray(b.remaining() / 3) { val i = it * 3; ((b.get(i).toInt() and 255) or ((b.get(i + 1).toInt() and 255) shl 8) or (b.get(i + 2).toInt() shl 16)) / 8388608f }
        AudioFormat.ENCODING_PCM_32BIT -> FloatArray(b.remaining() / 4) { b.getInt(it * 4) / 2147483648f }
        else -> FloatArray(b.remaining() / 2) { b.getShort(it * 2) / 32768f }
    }

    /** Enlève les silences du début et de la fin, qui feraient du sable muet. */
    fun rogner(s: FloatArray, fs: Int): FloatArray {
        val n = s.size / 2; var pic = 0f; for (v in s) pic = max(pic, kotlin.math.abs(v))
        require(n > fs / 20 && pic > .001f) { "silence" }
        val seuil = pic * .02f; fun fort(i: Int) = kotlin.math.abs(s[2 * i]) > seuil || kotlin.math.abs(s[2 * i + 1]) > seuil
        var a = 0; while (!fort(a)) a++; var b = n - 1; while (!fort(b)) b--
        a = max(0, a - fs / 200); b = min(n - 1, b + fs / 20)
        if (b - a < fs / 20) { a = max(0, min(a, n - fs / 20)); b = min(n - 1, a + fs / 20) }
        return s.copyOfRange(2 * a, 2 * (b + 1))
    }

    /** Enregistre au micro jusqu'à [encore] = faux ou 10 secondes. À appeler hors de l'interface, autorisation déjà donnée. */
    @SuppressLint("MissingPermission")
    fun micro(encore: () -> Boolean, temps: (Float) -> Unit): SonBrut {
        val fs = 48000; val t = AudioRecord.getMinBufferSize(fs, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT)
        val r = AudioRecord(MediaRecorder.AudioSource.VOICE_RECOGNITION, fs, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT, max(t, fs / 2))
        try {
            check(r.state == AudioRecord.STATE_INITIALIZED) { "micro" }
            r.startRecording(); val b = ShortArray(2400); val s = FloatArray(fs * 20); var n = 0
            // le tout début contient souvent le bruit du doigt sur l'écran
            var saut = fs / 10
            while (encore() && n < s.size) { val l = r.read(b, 0, b.size); check(l >= 0) { "micro" }; if (saut > 0) { saut -= l; continue }; for (i in 0 until min(l, (s.size - n) / 2)) { val v = b[i] / 32768f; s[n++] = v; s[n++] = v }; temps(n / 2f / fs) }
            return SonBrut("Micro", rogner(s.copyOf(n), fs), fs)
        } finally { runCatching { r.stop() }; r.release() }
    }
}
