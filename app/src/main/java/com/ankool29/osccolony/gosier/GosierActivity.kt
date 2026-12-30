package com.ankool29.osccolony.gosier

import android.content.Context
import android.os.Build
import android.os.Bundle
import android.view.MotionEvent
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.ankool29.osccolony.ClaviersMidi
import com.ankool29.osccolony.Enregistreur
import com.ankool29.osccolony.allerAccueil
import com.ankool29.osccolony.modele.CibleMidi
import com.ankool29.osccolony.modele.Midi
import com.ankool29.osccolony.sable.SonBrut
import com.ankool29.osccolony.sable.Sons
import com.ankool29.osccolony.versSable
import kotlin.concurrent.thread

class GosierActivity : ComponentActivity() {
    private lateinit var etat: EtatGosier
    private lateinit var rec: Enregistreur
    private lateinit var midi: ClaviersMidi

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(androidx.activity.SystemBarStyle.dark(0), androidx.activity.SystemBarStyle.dark(0))
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        val p = getSharedPreferences("gosier", Context.MODE_PRIVATE)
        etat = EtatGosier()
        ReglageGosier.entries.forEach { etat.regler(it, p.getFloat(it.name, it.depart)) }
        etat.octave = p.getInt("octave", 2).coerceIn(0, 7)
        etat.ressort = p.getBoolean("ressort", false)
        val f = formeDe(p.getString("forme", null))
        etat.prendre(f ?: FloatArray(ANNEAUX).also { MoteurGosier.voyelle(0, it) })
        if (f == null) etat.annonce = "Pose un doigt dans la bouche : elle chante. Glisse pour la sculpter."
        rec = Enregistreur(applicationContext, MoteurGosier, "Gosier")
        rec.recuperer()
        midi = ClaviersMidi(this, { Midi(cible) }) { etat.annonce = it }
        setContent { EcranGosier(etat, rec.vue, { allerAccueil() }) { envoyer() } }
    }

    /** Le clavier MIDI : notes et force, molette, pédale ; la modulation ouvre le nez, la pression rend la voix rauque. */
    private val cible = object : CibleMidi {
        override fun note(n: Int, enfoncee: Boolean, force: Float) = MoteurGosier.jouer(n, enfoncee, force)
        override fun molette(demiTons: Float) = MoteurGosier.molette(demiTons)
        override fun pedale(bas: Boolean) = runOnUiThread { etat.pedale = bas; etat.majTenue() }
        override fun modulation(x: Float) = runOnUiThread { etat.regler(ReglageGosier.NEZ, x) }
        override fun pression(x: Float) = runOnUiThread { etat.regler(ReglageGosier.RAUQUE, x) }
    }

    private fun envoyer() {
        thread {
            val fs = MoteurGosier.frequence()
            val s = runCatching { SonBrut("Gosier", Sons.rogner(MoteurGosier.reprendre(), fs), fs) }.getOrNull()
            runOnUiThread { if (s == null) etat.annonce = "Fais chanter la bouche d'abord : j'enverrai les dix dernières secondes." else versSable(s) }
        }
    }

    override fun onStart() { super.onStart(); etat.sonPret = MoteurGosier.demarrer(); midi.ouvrir() }

    override fun onStop() {
        midi.fermer()
        rec.arreter()
        MoteurGosier.silence(); MoteurGosier.toucher(false); MoteurGosier.parler(false)
        etat.parle = false; etat.tenir = false; etat.pedale = false; etat.majTenue()
        getSharedPreferences("gosier", Context.MODE_PRIVATE).edit().apply {
            ReglageGosier.entries.forEach { putFloat(it.name, etat.valeurs[it.ordinal]) }
            putString("forme", etat.forme.joinToString(" ")); putInt("octave", etat.octave); putBoolean("ressort", etat.ressort)
        }.apply()
        MoteurGosier.arreter()
        super.onStop()
    }

    override fun dispatchTouchEvent(e: MotionEvent): Boolean {
        if (e.actionMasked == MotionEvent.ACTION_DOWN && Build.VERSION.SDK_INT >= 30) window.decorView.requestUnbufferedDispatch(e)
        return super.dispatchTouchEvent(e)
    }
}
