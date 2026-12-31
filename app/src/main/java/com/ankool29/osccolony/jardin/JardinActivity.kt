package com.ankool29.osccolony.jardin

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

class JardinActivity : ComponentActivity() {
    private lateinit var etat: EtatJardin
    private lateinit var rec: Enregistreur

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(androidx.activity.SystemBarStyle.dark(0), androidx.activity.SystemBarStyle.dark(0))
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        val p = getSharedPreferences("jardin", Context.MODE_PRIVATE)
        etat = EtatJardin()
        ReglageJardin.entries.forEach { etat.regler(it, p.getFloat(it.name, it.depart)) }
        etat.fige = p.getBoolean("fige", false); MoteurJardin.geler(etat.fige)
        etat.eclairer(p.getFloat("sx", .72f), p.getFloat("sh", .75f))
        MoteurJardin.jouer(true)
        val vie = p.getString("vie", null)
        if (vie == null) etat.annonce = "La sève monte et chaque feuille atteinte joue sa note. Déplace le soleil : les tiges le suivent."
        // le moteur vit autant que l'app : on ne relit le jardin qu'au premier passage
        if (!relu) { relu = true; vueDe(vie)?.let { MoteurJardin.restaurer(it) } }
        rec = Enregistreur(applicationContext, MoteurJardin, "Jardin")
        rec.recuperer()
        setContent { EcranJardin(etat, rec.vue, { allerAccueil() }) { envoyer() } }
    }

    private fun envoyer() {
        thread {
            val fs = MoteurJardin.frequence()
            val s = runCatching { SonBrut("Jardin", Sons.rogner(MoteurJardin.reprendre(), fs), fs) }.getOrNull()
            runOnUiThread { if (s == null) etat.annonce = "Laisse chanter quelques secondes, puis envoie." else versSable(s) }
        }
    }

    override fun onStart() { super.onStart(); etat.sonPret = MoteurJardin.demarrer() }

    override fun onStop() {
        rec.arreter()
        MoteurJardin.arroser(false, 0f)
        val v = FloatArray(VUE).also { MoteurJardin.vue(it) }
        getSharedPreferences("jardin", Context.MODE_PRIVATE).edit().apply {
            ReglageJardin.entries.forEach { putFloat(it.name, etat.valeurs[it.ordinal]) }
            putString("vie", v.enTexte()); putBoolean("fige", etat.fige); putFloat("sx", etat.sx); putFloat("sh", etat.sh)
        }.apply()
        MoteurJardin.arreter()
        super.onStop()
    }

    override fun dispatchTouchEvent(e: MotionEvent): Boolean {
        if (e.actionMasked == MotionEvent.ACTION_DOWN && Build.VERSION.SDK_INT >= 30) window.decorView.requestUnbufferedDispatch(e)
        return super.dispatchTouchEvent(e)
    }

    private companion object { var relu = false }
}
