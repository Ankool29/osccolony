package com.ankool29.osccolony.biotope

import android.content.Context
import android.os.Build
import android.os.Bundle
import android.view.MotionEvent
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.ankool29.osccolony.Enregistreur
import com.ankool29.osccolony.allerAccueil
import com.ankool29.osccolony.sable.SonBrut
import com.ankool29.osccolony.sable.Sons
import com.ankool29.osccolony.versSable
import kotlin.concurrent.thread

class BiotopeActivity : ComponentActivity() {
    private lateinit var etat: EtatBiotope
    private lateinit var rec: Enregistreur

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(androidx.activity.SystemBarStyle.dark(0), androidx.activity.SystemBarStyle.dark(0))
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        val p = getSharedPreferences("biotope", Context.MODE_PRIVATE)
        etat = EtatBiotope()
        ReglageBiotope.entries.forEach { etat.regler(it, p.getFloat(it.name, it.depart)) }
        etat.fige = p.getBoolean("fige", false); MoteurBiotope.geler(etat.fige)
        MoteurBiotope.jouer(true)
        // le moteur vit autant que l'app : on ne relit l'étang qu'au premier passage
        if (!relu) { relu = true; vueDe(p.getString("vie", null))?.let { MoteurBiotope.restaurer(it) } }
        rec = Enregistreur(applicationContext, MoteurBiotope, "Biotope")
        rec.recuperer()
        setContent { EcranBiotope(etat, rec.vue, { allerAccueil() }) { envoyer() } }
    }

    private fun envoyer() {
        thread {
            val fs = MoteurBiotope.frequence()
            val s = runCatching { SonBrut("Biotope", Sons.rogner(MoteurBiotope.reprendre(), fs), fs) }.getOrNull()
            runOnUiThread { if (s == null) etat.annonce = "Laisse jouer quelques secondes, puis envoie." else versSable(s) }
        }
    }

    override fun onStart() { super.onStart(); etat.sonPret = MoteurBiotope.demarrer() }

    override fun onStop() {
        rec.arreter()
        MoteurBiotope.nourrir(false, 0f, 0f)
        val v = FloatArray(MoteurBiotope.VUE).also { MoteurBiotope.vue(it) }
        getSharedPreferences("biotope", Context.MODE_PRIVATE).edit().apply {
            ReglageBiotope.entries.forEach { putFloat(it.name, etat.valeurs[it.ordinal]) }
            putString("vie", v.enTexte()); putBoolean("fige", etat.fige)
        }.apply()
        MoteurBiotope.arreter()
        super.onStop()
    }

    override fun dispatchTouchEvent(e: MotionEvent): Boolean {
        if (e.actionMasked == MotionEvent.ACTION_DOWN && Build.VERSION.SDK_INT >= 30) window.decorView.requestUnbufferedDispatch(e)
        return super.dispatchTouchEvent(e)
    }

    private companion object { var relu = false }
}
