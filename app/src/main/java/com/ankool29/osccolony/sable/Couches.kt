package com.ankool29.osccolony.sable

import android.content.Context
import androidx.compose.runtime.mutableStateListOf
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * Les trois sons du sable. Un seul exemplaire pour toute l'app, comme le moteur : quitter l'écran ne les perd pas.
 * Chacun est gardé dans un fichier, pour les retrouver au prochain lancement.
 */
object Couches {
    const val NB = 3
    const val CARILLON = "Carillon"
    /** Nom de chaque couche, null si elle est libre. */
    val noms = mutableStateListOf<String?>(CARILLON, null, null)
    private var pret = false
    private var dossier: File? = null

    /** Premier appel seulement : relit les sons du dernier lancement. Hors de l'interface. */
    @Synchronized fun preparer(c: Context) {
        if (pret) return
        pret = true
        val d = File(c.filesDir, "sable").apply { mkdirs() }
        dossier = d
        for (k in 0 until NB) {
            val f = File(d, "couche$k")
            if (!f.exists()) continue
            if (f.length() == 0L) { if (k == 0) { MoteurSable.charger(0, FloatArray(0), 48000); noms[0] = null }; continue }
            runCatching { lire(f) }.getOrNull()?.let { MoteurSable.charger(k, it.donnees, it.fs); noms[k] = it.nom }
        }
    }

    @Synchronized fun poser(k: Int, s: SonBrut) { MoteurSable.charger(k, s.donnees, s.fs); noms[k] = s.nom; dossier?.let { runCatching { ecrire(File(it, "couche$k"), s) } } }
    @Synchronized fun carillon(k: Int) { MoteurSable.carillon(k); noms[k] = CARILLON; dossier?.let { d -> runCatching { ecrire(File(d, "couche$k"), SonBrut(CARILLON, FloatArray(0), 0)) } } }
    @Synchronized fun retirer(k: Int) { MoteurSable.charger(k, FloatArray(0), 48000); noms[k] = null; dossier?.let { runCatching { File(it, "couche$k").writeBytes(ByteArray(0)) } } }

    fun ecrire(f: File, s: SonBrut) {
        val nom = s.nom.toByteArray(); val b = ByteBuffer.allocate(8 + nom.size + s.donnees.size * 2).order(ByteOrder.LITTLE_ENDIAN)
        b.putInt(s.fs).putInt(nom.size).put(nom); for (v in s.donnees) b.putShort((v.coerceIn(-1f, 1f) * 32767).toInt().toShort())
        val t = File(f.path + ".tmp"); t.writeBytes(b.array()); t.renameTo(f)
    }

    /** Fréquence nulle : le carillon, qui se recalcule. */
    fun lire(f: File): SonBrut? {
        val b = ByteBuffer.wrap(f.readBytes()).order(ByteOrder.LITTLE_ENDIAN); val fs = b.getInt(); val nom = ByteArray(b.getInt()).also { b.get(it) }.decodeToString()
        if (fs == 0) return null
        return SonBrut(nom, FloatArray(b.remaining() / 2) { b.getShort() / 32767f }, fs)
    }
}

/** Un son qui passe d'un instrument au sable. */
object Passerelle {
    @Volatile private var son: SonBrut? = null
    fun deposer(s: SonBrut) { son = s }
    @Synchronized fun prendre(): SonBrut? = son.also { son = null }
}
