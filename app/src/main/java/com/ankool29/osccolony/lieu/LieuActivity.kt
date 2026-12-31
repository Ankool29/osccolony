package com.ankool29.osccolony.lieu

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
import com.ankool29.osccolony.biotope.MoteurBiotope
import com.ankool29.osccolony.biotope.ReglageBiotope
import com.ankool29.osccolony.biotope.vueDe
import com.ankool29.osccolony.gosier.MoteurGosier
import com.ankool29.osccolony.gosier.ReglageGosier
import com.ankool29.osccolony.gosier.formeDe
import com.ankool29.osccolony.sable.Couches
import com.ankool29.osccolony.sable.SonBrut
import com.ankool29.osccolony.sable.Sons
import com.ankool29.osccolony.versSable
import java.io.File
import kotlin.concurrent.thread

class LieuActivity : ComponentActivity() {
    private lateinit var etat: EtatLieu
    private lateinit var rec: Enregistreur

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(androidx.activity.SystemBarStyle.dark(0), androidx.activity.SystemBarStyle.dark(0))
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        val p = getSharedPreferences("lieu", Context.MODE_PRIVATE)
        etat = EtatLieu()
        ReglageLieu.entries.forEach { etat.regler(it, p.getFloat(it.name, it.depart)) }
        val c = coinsDe(p.getString("coins", null))
        if (c != null) {
            etat.batir(c)
            etat.ecouter(p.getFloat("ox", .36f), p.getFloat("oy", .8f)); etat.placer(p.getFloat("hx", .62f), p.getFloat("hy", .6f))
        } else { etat.premiere = true; etat.annonce = "Touche le sol pour frapper dans les mains. La tête, c'est toi : déplace-la." }
        etat.frappe = Frappe.entries.getOrElse(p.getInt("frappe", 0)) { Frappe.CLAQUE }
        MoteurLieu.figer(false)
        rec = Enregistreur(applicationContext, MoteurLieu, "Lieu impossible")
        rec.recuperer()
        thread { runCatching { Couches.lire(File(filesDir, "lieu-micro")) }.getOrNull().let { s -> if (s != null) { charger(s); runOnUiThread { etat.prise = true } } else runOnUiThread { if (etat.frappe == Frappe.MICRO) etat.frappe = Frappe.CLAQUE } } }
        setContent { EcranLieu(etat, rec.vue, { allerAccueil() }, ::loger, { s -> charger(s); runCatching { Couches.ecrire(File(filesDir, "lieu-micro"), s) } }) { envoyer() } }
    }

    private fun charger(s: SonBrut) = MoteurLieu.charger(FloatArray(s.donnees.size / 2) { (s.donnees[2 * it] + s.donnees[2 * it + 1]) / 2 }, s.fs)

    /** L'instrument arrive tel que tu l'as laissé, sans son propre écho : c'est la pièce qui résonne. */
    private fun loger(h: Int) {
        if (h == 1) {
            val p = getSharedPreferences("gosier", Context.MODE_PRIVATE)
            ReglageGosier.entries.forEach { MoteurGosier.param(it.ordinal, if (it == ReglageGosier.ESPACE) 0f else p.getFloat(it.name, it.depart)) }
            formeDe(p.getString("forme", null))?.let { MoteurGosier.sculpter(it) }
        }
        if (h == 2) {
            val p = getSharedPreferences("biotope", Context.MODE_PRIVATE)
            ReglageBiotope.entries.forEach { MoteurBiotope.param(it.ordinal, if (it == ReglageBiotope.ESPACE) 0f else p.getFloat(it.name, it.depart)) }
            if (etat.habitant != 2) vueDe(p.getString("vie", null))?.let { MoteurBiotope.restaurer(it) }
            MoteurBiotope.geler(p.getBoolean("fige", false)); MoteurBiotope.jouer(true)
        }
        MoteurGosier.parler(h == 1)
        MoteurLieu.habitant(h)
        etat.habitant = h
    }

    private fun envoyer() {
        thread {
            val fs = MoteurLieu.frequence()
            val s = runCatching { SonBrut("Lieu", Sons.rogner(MoteurLieu.reprendre(), fs), fs) }.getOrNull()
            runOnUiThread { if (s == null) etat.annonce = "Fais du bruit d'abord : j'enverrai les dix dernières secondes." else versSable(s) }
        }
    }

    override fun onStart() { super.onStart(); etat.sonPret = MoteurLieu.demarrer(); if (etat.habitant != 0) { MoteurGosier.parler(etat.habitant == 1); MoteurLieu.habitant(etat.habitant) } }

    override fun onStop() {
        etat.ecoute = false
        rec.arreter()
        getSharedPreferences("lieu", Context.MODE_PRIVATE).edit().apply {
            ReglageLieu.entries.forEach { putFloat(it.name, etat.valeurs[it.ordinal]) }
            if (etat.coins.isNotEmpty()) putString("coins", etat.coins.enTexte())
            putFloat("ox", etat.ox); putFloat("oy", etat.oy); putFloat("hx", etat.hx); putFloat("hy", etat.hy); putInt("frappe", etat.frappe.ordinal)
        }.apply()
        MoteurLieu.habitant(0)
        MoteurLieu.arreter()
        MoteurGosier.parler(false); MoteurGosier.silence()
        super.onStop()
    }

    override fun dispatchTouchEvent(e: MotionEvent): Boolean {
        if (e.actionMasked == MotionEvent.ACTION_DOWN && Build.VERSION.SDK_INT >= 30) window.decorView.requestUnbufferedDispatch(e)
        return super.dispatchTouchEvent(e)
    }
}
