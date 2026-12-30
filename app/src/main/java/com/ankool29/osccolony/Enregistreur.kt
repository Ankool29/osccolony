package com.ankool29.osccolony

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.ankool29.osccolony.modele.Wav
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.concurrent.thread

/** Ce que l'écran montre de l'enregistrement. */
class VueRec {
    var enCours by mutableStateOf(false)
    var secondes by mutableIntStateOf(0)
    var message by mutableStateOf<String?>(null)
    var peutEnvoyer by mutableStateOf(false)
    var basculer: () -> Unit = {}
    var envoyer: () -> Unit = {}
}

/** Un moteur dont on peut enregistrer la sortie. */
interface SourceRec {
    fun frequence(): Int
    fun enregistrer(oui: Boolean)
    fun aDeborde(): Boolean
    fun lireEnregistrement(cible: FloatArray): Int
}

/** Enregistre la sortie dans le cache, puis la convertit en WAV dans Musique, dossier de l'instrument. */
class Enregistreur(private val contexte: Context, private val moteur: SourceRec, private val nomInstrument: String) {
    private val cle = nomInstrument.filter { it.isLetter() }
    val vue = VueRec().also {
        it.basculer = { if (it.enCours) arreter() else demarrer() }
        it.envoyer = ::envoyer
    }
    private val principal = Handler(Looper.getMainLooper())
    private var uri: Uri? = null

    @Volatile private var actif = false

    private fun demarrer() {
        if (occupe) return
        val fs = moteur.frequence()
        if (fs <= 0) {
            vue.message = "Le son n'est pas démarré : enregistrement impossible"
            return
        }
        occupe = true
        actif = true
        vue.secondes = 0
        vue.message = null
        vue.peutEnvoyer = false
        vue.enCours = true
        moteur.enregistrer(true)
        thread(name = "enregistrement") {
            val brut = File(contexte.cacheDir, "rec${cle}_$fs.f32")
            var trames = 0L
            var erreur: String? = null
            try {
                brut.outputStream().use { s ->
                    val t = FloatArray(4096)
                    val b = ByteBuffer.allocate(4 * t.size).order(ByteOrder.LITTLE_ENDIAN)
                    while (true) {
                        val fini = !actif
                        while (true) {
                            val n = moteur.lireEnregistrement(t)
                            if (n == 0) break
                            b.clear()
                            for (i in 0 until n) b.putFloat(t[i])
                            s.write(b.array(), 0, 4 * n)
                            trames += n / 2
                        }
                        if (fini) break
                        if (moteur.aDeborde()) erreur = "Le téléphone n'a pas suivi : enregistrement arrêté"
                        // Casque branché en route : la fréquence peut changer
                        val f = moteur.frequence()
                        if (erreur != null || trames >= 20L * 60 * fs || (f != 0 && f != fs)) break
                        val sec = (trames / fs).toInt()
                        principal.post { vue.secondes = sec }
                        Thread.sleep(50)
                    }
                }
            } catch (e: Exception) {
                erreur = "Écriture impossible (place libre ?)"
            }
            moteur.enregistrer(false)
            actif = false
            principal.post { vue.enCours = false }
            finir(brut, fs, erreur)
        }
    }

    fun arreter() {
        actif = false
    }

    /** App fermée pendant un enregistrement : on sauve ce qui était déjà écrit. */
    fun recuperer() {
        if (occupe) return
        val brut = contexte.cacheDir.listFiles { f -> f.name.matches(Regex("rec${cle}_\\d+\\.f32")) }?.firstOrNull() ?: return
        val fs = brut.name.removePrefix("rec${cle}_").removeSuffix(".f32").toInt()
        occupe = true
        thread { finir(brut, fs, null) }
    }

    private fun finir(brut: File, fs: Int, erreur: String?) {
        if (brut.length() < fs / 5 * 8L) { // moins de 0,2 s : fausse manœuvre
            brut.delete()
            occupe = false
            if (erreur != null) principal.post { vue.message = erreur }
            return
        }
        principal.post { vue.message = "Conversion en WAV…" }
        val nom = "$nomInstrument " + SimpleDateFormat("yyyy-MM-dd HH'h'mm'm'ss", Locale.FRANCE).format(Date()) + ".wav"
        val r = contexte.contentResolver
        var cible: Uri? = null
        try {
            cible = r.insert(
                MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY),
                ContentValues().apply {
                    put(MediaStore.Audio.Media.DISPLAY_NAME, nom)
                    put(MediaStore.Audio.Media.MIME_TYPE, "audio/x-wav")
                    put(MediaStore.Audio.Media.RELATIVE_PATH, Environment.DIRECTORY_MUSIC + "/$nomInstrument")
                    put(MediaStore.Audio.Media.IS_PENDING, 1)
                },
            )!!
            r.openOutputStream(cible)!!.use { Wav.convertir(brut, fs, it) }
            r.update(cible, ContentValues().apply { put(MediaStore.Audio.Media.IS_PENDING, 0) }, null, null)
            brut.delete()
            val u = cible
            principal.post {
                uri = u
                vue.peutEnvoyer = true
                vue.message = (if (erreur != null) "$erreur. Gardé : " else "") + "Musique / $nomInstrument / $nom"
            }
        } catch (e: Exception) {
            // Le brut reste dans le cache : nouvel essai au prochain lancement
            cible?.let { runCatching { r.delete(it, null, null) } }
            principal.post { vue.message = "Le WAV n'a pas pu être écrit. Libère de la place puis relance l'app : l'enregistrement est gardé." }
        }
        occupe = false
    }

    private fun envoyer() {
        val u = uri ?: return
        val i = Intent(Intent.ACTION_SEND).setType("audio/x-wav").putExtra(Intent.EXTRA_STREAM, u).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        i.clipData = android.content.ClipData.newRawUri("", u)
        contexte.startActivity(Intent.createChooser(i, null).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION))
    }

    companion object {
        /** Un seul enregistrement ou une seule conversion à la fois, même si l'écran est recréé. */
        @Volatile private var occupe = false
    }
}
