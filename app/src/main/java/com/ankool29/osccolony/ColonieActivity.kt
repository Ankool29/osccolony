package com.ankool29.osccolony

import android.content.Context
import android.os.Build
import android.os.Bundle
import android.util.Base64
import android.view.MotionEvent
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.ankool29.osccolony.modele.Boite
import com.ankool29.osccolony.modele.CibleMidi
import com.ankool29.osccolony.modele.Midi
import com.ankool29.osccolony.modele.Reglage
import com.ankool29.osccolony.sable.SonBrut
import com.ankool29.osccolony.sable.Sons
import com.ankool29.osccolony.ui.Etat
import com.ankool29.osccolony.ui.Instrument
import java.io.File
import kotlin.math.roundToInt

class ColonieActivity : ComponentActivity() {
    private lateinit var etat: Etat
    private lateinit var rec: Enregistreur
    private lateinit var midi: ClaviersMidi

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(androidx.activity.SystemBarStyle.dark(0), androidx.activity.SystemBarStyle.dark(0))
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        etat = Etat()
        charger()
        rec = Enregistreur(applicationContext, Moteur, "Osc Colony")
        rec.recuperer()
        midi = ClaviersMidi(this, { Midi(cible) }) { etat.annonce = it }
        val boite = Boite(File(filesDir, "sons"))
        setContent { Instrument(etat, boite, rec.vue, {
            // les dix dernières secondes jouées : rien à enregistrer d'avance
            kotlin.concurrent.thread {
                val fs = Moteur.frequence()
                val s = runCatching { SonBrut(etat.nomSon ?: "Colony", Sons.rogner(Moteur.reprendre(), fs), fs) }.getOrNull()
                runOnUiThread { if (s != null) versSable(s) else etat.annonce = "Joue d'abord quelque chose : j'enverrai les dix dernières secondes." }
            }
        }) { allerAccueil() } }
    }

    /** Le clavier MIDI : notes et force, molette, pédale ; la modulation souffle le vent, la pression enfonce la membrane. */
    private val cible = object : CibleMidi {
        override fun note(n: Int, enfoncee: Boolean, force: Float) = Moteur.jouer(n, enfoncee, force)
        override fun molette(demiTons: Float) = Moteur.molette(demiTons)
        override fun pedale(bas: Boolean) = runOnUiThread { etat.pedale = bas; etat.majTenue() }
        override fun modulation(x: Float) = runOnUiThread { etat.regler(Reglage.VENT, x) }
        override fun pression(x: Float) = Moteur.doigt(Moteur.DOIGTS - 1, if (x > .02f) 1 else 0, .5f, .45f - .40f * etat.valeurs[Reglage.RAYON.ordinal], x)
    }

    override fun onStart() {
        super.onStart()
        etat.sonPret = Moteur.demarrer()
        midi.ouvrir()
    }

    override fun onStop() {
        midi.fermer()
        rec.arreter()
        Moteur.ordre(3)
        for (j in 0 until Moteur.DOIGTS) Moteur.doigt(j, 0, 0f, 0f, 0f)
        etat.tenir = false
        etat.pedale = false
        Moteur.tenir(false)
        sauver()
        Moteur.arreter()
        super.onStop()
    }

    /** Le toucher arrive sans attendre l'image suivante : moins de retard au doigt et au stylet. */
    override fun dispatchTouchEvent(e: MotionEvent): Boolean {
        if (e.actionMasked == MotionEvent.ACTION_DOWN && Build.VERSION.SDK_INT >= 30) window.decorView.requestUnbufferedDispatch(e)
        return super.dispatchTouchEvent(e)
    }

    private fun sauver() {
        val r = FloatArray(Moteur.COTE * Moteur.COTE).also(Moteur::lireRepos)
        // écrit à côté puis renomme : une coupure ne laisse jamais un fichier à moitié écrit
        runCatching {
            val f = File(filesDir, "membrane.tmp")
            f.writeBytes(ByteArray(r.size) { (r[it] * 127).roundToInt().coerceIn(-127, 127).toByte() })
            f.renameTo(File(filesDir, "membrane.bin"))
        }
        getSharedPreferences("colonie", Context.MODE_PRIVATE).edit().apply {
            remove("membrane")
            putString("son", etat.nomSon)
            putInt("octave", etat.octave)
            Reglage.entries.forEach { putFloat(it.name, etat.valeurs[it.ordinal]) }
        }.apply()
    }

    private fun charger() {
        val p = getSharedPreferences("colonie", Context.MODE_PRIVATE)
        Reglage.entries.forEach { etat.regler(it, p.getFloat(it.name, it.depart)) }
        etat.nomSon = p.getString("son", null)
        etat.octave = p.getInt("octave", 3).coerceIn(0, 7)
        val o = runCatching { File(filesDir, "membrane.bin").readBytes() }.getOrNull()
        if (o != null && o.size == Moteur.COTE * Moteur.COTE) { Moteur.sculpter(FloatArray(o.size) { o[it] / 127f }); return }
        // sculpture d'une version précédente, en 64 x 64 : on l'agrandit
        val a = p.getString("membrane", null)?.let { runCatching { Base64.decode(it, Base64.NO_WRAP) }.getOrNull() } ?: return
        if (a.size != 64 * 64) return
        Moteur.sculpter(FloatArray(Moteur.COTE * Moteur.COTE) {
            val x = (it % Moteur.COTE) * 63f / (Moteur.COTE - 1); val y = (it / Moteur.COTE) * 63f / (Moteur.COTE - 1); val i = minOf(62, x.toInt()); val j = minOf(62, y.toInt())
            val h = a[j * 64 + i] * (1 - x + i) + a[j * 64 + i + 1] * (x - i); val b = a[j * 64 + 64 + i] * (1 - x + i) + a[j * 64 + 65 + i] * (x - i)
            (h * (1 - y + j) + b * (y - j)) / 127f
        })
    }
}
