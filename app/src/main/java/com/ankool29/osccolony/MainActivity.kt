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
import com.ankool29.osccolony.modele.Reglage
import com.ankool29.osccolony.ui.Etat
import com.ankool29.osccolony.ui.Instrument

class MainActivity : ComponentActivity() {
    private lateinit var etat: Etat

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(androidx.activity.SystemBarStyle.dark(0), androidx.activity.SystemBarStyle.dark(0))
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        etat = Etat()
        charger()
        setContent { Instrument(etat) }
    }

    override fun onStart() {
        super.onStart()
        etat.sonPret = Moteur.demarrer()
    }

    override fun onStop() {
        Moteur.ordre(3)
        for (j in 0 until Moteur.DOIGTS) Moteur.doigt(j, 0, 0f, 0f, 0f)
        etat.tenir = false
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
        val o = ByteArray(r.size) { (r[it] * 127).toInt().coerceIn(-127, 127).toByte() }
        getSharedPreferences("colonie", Context.MODE_PRIVATE).edit().apply {
            putString("membrane", Base64.encodeToString(o, Base64.NO_WRAP))
            putInt("octave", etat.octave)
            Reglage.entries.forEach { putFloat(it.name, etat.valeurs[it.ordinal]) }
        }.apply()
    }

    private fun charger() {
        val p = getSharedPreferences("colonie", Context.MODE_PRIVATE)
        Reglage.entries.forEach { etat.regler(it, p.getFloat(it.name, it.depart)) }
        etat.octave = p.getInt("octave", 3).coerceIn(0, 7)
        val o = p.getString("membrane", null)?.let { runCatching { Base64.decode(it, Base64.NO_WRAP) }.getOrNull() } ?: return
        if (o.size == Moteur.COTE * Moteur.COTE) Moteur.chargerRepos(FloatArray(o.size) { o[it] / 127f })
    }
}
