package com.ankool29.osccolony.sable

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.os.Bundle
import android.view.MotionEvent
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.ankool29.osccolony.Enregistreur
import com.ankool29.osccolony.allerAccueil

class SableActivity : ComponentActivity(), SensorEventListener {
    private lateinit var etat: EtatSable
    private lateinit var rec: Enregistreur
    private val capteurs by lazy { getSystemService(Context.SENSOR_SERVICE) as SensorManager }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(androidx.activity.SystemBarStyle.dark(0), androidx.activity.SystemBarStyle.dark(0))
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        val p = getSharedPreferences("sable", Context.MODE_PRIVATE)
        etat = EtatSable()
        ReglageSable.entries.forEach { etat.regler(it, p.getFloat(it.name, it.depart)) }
        etat.couler = p.getBoolean("couler", false); MoteurSable.couler(etat.couler)
        etat.incliner = p.getBoolean("incliner", true) && capteurs.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) != null
        etat.decorer(planchesDe(p.getString("decor", null)))
        rec = Enregistreur(applicationContext, MoteurSable, "Sable")
        rec.recuperer()
        MoteurSable.aimanter(false)
        // la liste observée par l'écran naît ici, sur le fil de l'interface : créée par un autre fil pendant le premier dessin, elle fait planter Compose
        Couches.noms.size
        setContent { EcranSable(etat, rec.vue) { allerAccueil() } }
    }

    /** Relit les couches, puis verse le son venu d'un autre instrument : dans une couche libre s'il y en a une. */
    override fun onResume() {
        super.onResume()
        kotlin.concurrent.thread {
            Couches.preparer(applicationContext)
            val s = Passerelle.prendre() ?: return@thread
            runOnUiThread {
                val k = Couches.noms.indexOfFirst { it == null }.takeIf { it >= 0 } ?: etat.couche
                etat.couche = k; etat.onglet = GroupeSable.SONS
                kotlin.concurrent.thread { Couches.poser(k, s) }
                etat.annonce = "${s.nom} versé dans la couche ${k + 1}"
            }
        }
    }

    override fun onStart() {
        super.onStart()
        etat.sonPret = MoteurSable.demarrer()
        capteurs.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)?.let { capteurs.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME) }
    }

    override fun onStop() {
        capteurs.unregisterListener(this)
        etat.ecoute = false
        rec.arreter()
        for (j in 0 until MoteurSable.DOIGTS) MoteurSable.doigt(j, false, 0f, 0f)
        getSharedPreferences("sable", Context.MODE_PRIVATE).edit().apply {
            ReglageSable.entries.forEach { putFloat(it.name, etat.valeurs[it.ordinal]) }
            putString("decor", etat.planches.enTexte()); putBoolean("couler", etat.couler); putBoolean("incliner", etat.incliner)
        }.apply()
        MoteurSable.arreter()
        super.onStop()
    }

    /** Secouer compte aussi : l'accéléromètre donne la pesanteur et les gestes ensemble. */
    override fun onSensorChanged(e: SensorEvent) {
        if (etat.incliner) { val g = SensorManager.GRAVITY_EARTH; MoteurSable.incliner((-e.values[0] / g).coerceIn(-3f, 3f), (e.values[1] / g).coerceIn(-3f, 3f)) }
        else MoteurSable.incliner(0f, 1f)
    }
    override fun onAccuracyChanged(s: Sensor?, a: Int) {}

    override fun dispatchTouchEvent(e: MotionEvent): Boolean {
        if (e.actionMasked == MotionEvent.ACTION_DOWN && Build.VERSION.SDK_INT >= 30) window.decorView.requestUnbufferedDispatch(e)
        return super.dispatchTouchEvent(e)
    }
}
