package com.ankool29.osccolony.modele

import java.io.File
import java.net.URLDecoder
import java.net.URLEncoder
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.roundToInt
import kotlin.math.sin

/** Un son complet : tous les réglages, l'octave et la sculpture. */
class Son(val nom: String, val valeurs: Map<Reglage, Float>, val octave: Int, val sculpture: FloatArray) {
    /** Une ligne d'en-tête par réglage, une ligne vide, puis la sculpture sur un octet par point. */
    fun ecrire(f: File) {
        val t = StringBuilder("OSC1\noctave=$octave\n"); valeurs.forEach { (r, v) -> t.append(r.name).append('=').append(v).append('\n') }; t.append('\n')
        val tmp = File(f.path + ".tmp")
        tmp.outputStream().use { s -> s.write(t.toString().toByteArray()); s.write(ByteArray(sculpture.size) { (sculpture[it] * 127).roundToInt().coerceIn(-127, 127).toByte() }); s.fd.sync() }
        if (!tmp.renameTo(f)) throw java.io.IOException("renommage impossible")
    }

    companion object {
        fun lire(f: File, nom: String): Son? {
            val o = f.readBytes(); val n = Atelier.FIN * Atelier.FIN; val fin = o.size - n
            if (fin < 6) return null
            val lignes = String(o, 0, fin).lines(); if (lignes[0] != "OSC1") return null
            val c = lignes.drop(1).filter { '=' in it }.associate { it.substringBefore('=') to it.substringAfter('=') }
            // un réglage ajouté depuis prend sa valeur de départ
            return Son(nom, Reglage.entries.associateWith { r -> c[r.name]?.toFloatOrNull()?.takeIf { it in 0f..1f } ?: r.depart }, (c["octave"]?.toIntOrNull() ?: 3).coerceIn(0, 7), FloatArray(n) { o[fin + it] / 127f })
        }
    }
}

/** Les sons de l'utilisateur, un fichier chacun. */
class Boite(private val dossier: File) {
    private fun fichier(nom: String) = File(dossier, URLEncoder.encode(nom, "UTF-8") + ".son")
    fun noms(): List<String> = dossier.listFiles { f -> f.name.endsWith(".son") }.orEmpty().map { URLDecoder.decode(it.name.removeSuffix(".son"), "UTF-8") }.sortedBy { it.lowercase() }
    fun garder(s: Son) { dossier.mkdirs(); s.ecrire(fichier(s.nom)) }
    fun ouvrir(nom: String): Son? = runCatching { Son.lire(fichier(nom), nom) }.getOrNull()
    fun jeter(nom: String) { fichier(nom).delete() }
}

/** Sons d'origine. */
object Usine {
    private fun son(nom: String, octave: Int, vararg v: Pair<Reglage, Float>, forme: () -> FloatArray): Pair<String, () -> Son> =
        nom to { Son(nom, Reglage.entries.associateWith { it.depart } + v, octave, forme()) }

    /** Bosses rondes : x, y, taille, hauteur. */
    private fun bosses(vararg b: FloatArray) = FloatArray(Atelier.FIN * Atelier.FIN) { i ->
        val x = (i % Atelier.FIN) / (Atelier.FIN - 1f); val y = (i / Atelier.FIN) / (Atelier.FIN - 1f)
        b.sumOf { (it[3] * exp(-((x - it[0]) * (x - it[0]) + (y - it[1]) * (y - it[1])) / (2 * it[2] * it[2]))).toDouble() }.toFloat().coerceIn(-1f, 1f)
    }
    private fun b(x: Float, y: Float, t: Float, h: Float) = floatArrayOf(x, y, t, h)
    private fun harmoniques(vararg h: Pair<Int, Float>) = Atelier.anneau(FloatArray(1024) { i -> h.sumOf { (k, a) -> a * sin(2 * PI * k * i / 1024) }.toFloat() }, 0f)

    val sons: Map<String, () -> Son> = linkedMapOf(
        son("Rosée", 3, Reglage.ATTAQUE to .62f, Reglage.RELACHE to .72f, Reglage.NOMBRE to .6f, Reglage.DESACCORD to .4f, Reglage.VENT to .3f, Reglage.LARGEUR to .7f) { bosses(b(.28f, .4f, .16f, .7f), b(.72f, .62f, .18f, -.6f), b(.6f, .2f, .1f, .4f)) },
        son("Flûte de glaise", 4, Reglage.NOMBRE to .1f, Reglage.DESACCORD to .2f, Reglage.VENT to .35f, Reglage.ATTAQUE to .42f, Reglage.EMPREINTE to .1f, Reglage.RAYON to .45f) { harmoniques(1 to 1f, 2 to .18f, 3 to .1f) },
        son("Orgue de sel", 3, Reglage.NOMBRE to .3f, Reglage.DESACCORD to .22f, Reglage.ATTIRANCE to .5f, Reglage.EMPREINTE to 0f, Reglage.PENTE to 0f, Reglage.RAYON to .9f, Reglage.RELACHE to .25f, Reglage.LARGEUR to .5f) { harmoniques(1 to .8f, 2 to .7f, 3 to .35f, 4 to .5f, 8 to .3f, 16 to .15f) },
        son("Basse de tourbe", 1, Reglage.NOMBRE to .2f, Reglage.DESACCORD to .25f, Reglage.ATTIRANCE to .62f, Reglage.ATTAQUE to .04f, Reglage.RELACHE to .3f, Reglage.RAYON to .55f, Reglage.EMPREINTE to .2f, Reglage.LARGEUR to .15f) { harmoniques(*Array(24) { (it + 1) to 1f / (it + 1) }) },
        son("Cloches noyées", 4, Reglage.ATTAQUE to 0f, Reglage.RELACHE to .8f, Reglage.TENSION to .8f, Reglage.AMORTI to .15f, Reglage.RAYON to .95f, Reglage.NOMBRE to .35f, Reglage.DESACCORD to .5f, Reglage.EMPREINTE to .5f) { harmoniques(1 to .5f, 3 to .5f, 7 to .45f, 11 to .3f, 17 to .2f) },
        son("Étourneaux", 3, *Comportement.ESSAIM.cible.map { (r, v) -> r to v }.toTypedArray(), Reglage.VENT to .5f, Reglage.PETALES to .4f, Reglage.LARGEUR to .8f, Reglage.ATTAQUE to .45f, Reglage.RELACHE to .6f) { bosses(b(.3f, .3f, .07f, .8f), b(.7f, .35f, .06f, -.8f), b(.35f, .7f, .06f, -.7f), b(.68f, .72f, .08f, .8f)) },
        son("Nid de guêpes", 2, *Comportement.PANIQUE.cible.map { (r, v) -> r to v }.toTypedArray(), Reglage.RAYON to .85f, Reglage.LARGEUR to 1f, Reglage.RELACHE to .4f) { harmoniques(*Array(40) { (it + 1) to 1f / (it + 1) }) },
        son("Marée", 2, Reglage.NOMBRE to 1f, Reglage.ATTIRANCE to .85f, Reglage.EMPREINTE to .85f, Reglage.PENTE to .3f, Reglage.RONDE to .32f, Reglage.TENSION to .2f, Reglage.ATTAQUE to .6f, Reglage.RELACHE to .75f, Reglage.LARGEUR to .6f) { FloatArray(Atelier.FIN * Atelier.FIN) },
    )
}
