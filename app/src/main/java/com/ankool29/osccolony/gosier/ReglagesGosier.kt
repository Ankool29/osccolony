package com.ankool29.osccolony.gosier

import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

/** Même ordre et mêmes départs que gosier.h (vérifié par test). Ajouter seulement à la fin. */
enum class ReglageGosier(val nom: String, val depart: Float) {
    TENSION("Tension", .55f),
    SOUFFLE("Souffle", .25f),
    RAUQUE("Rauque", .0f),
    VIBRATO("Vibrato", .30f),
    GLISSE("Glissé", .30f),
    TAILLE("Taille", .50f),
    RESONANCE("Résonance", .30f),
    NEZ("Nez", .0f),
    FOULE("Foule", .0f),
    ESPACE("Espace", .25f),
    VOLUME("Volume", .70f),
    DEBIT("Débit", .45f),
    ARTICULE("Articule", .60f),
    MELODIE("Mélodie", .40f),
    ;

    fun lire(v: Float): String = when (this) {
        TAILLE -> (17 * Math.pow(2.0, 3.0 * (v - .5))).roundToInt().let { "$it cm" }
        else -> "${(v * 100).roundToInt()} %"
    }
}

/** Même ordre que gosier.h. */
enum class Bouche(val nom: String) { A("A"), E("É"), I("I"), O("O"), OU("OU"), TUYAU("Tuyau") }

enum class GroupeGosier(val nom: String, val reglages: List<ReglageGosier>) {
    BOUCHES("Bouches", emptyList()),
    VOIX("Voix", listOf(ReglageGosier.TENSION, ReglageGosier.SOUFFLE, ReglageGosier.RAUQUE, ReglageGosier.VIBRATO, ReglageGosier.GLISSE)),
    CORPS("Corps", listOf(ReglageGosier.TAILLE, ReglageGosier.RESONANCE, ReglageGosier.NEZ, ReglageGosier.FOULE, ReglageGosier.ESPACE, ReglageGosier.VOLUME)),
    PAROLE("Parole", listOf(ReglageGosier.DEBIT, ReglageGosier.ARTICULE, ReglageGosier.MELODIE)),
}

const val ANNEAUX = 44
const val REPERES = 7
const val VUE = ANNEAUX + 6
const val DMAX = 3.2f

/**
 * Le dessin du conduit : il monte dans la gorge, tourne au fond du palais et file vers les lèvres, à droite.
 * La paroi du dehors (nuque et palais) est fixe ; celle du dedans (langue) s'en écarte du diamètre de l'anneau.
 */
class Profil(largeur: Float, hauteur: Float) {
    val r = minOf(largeur / 3.15f, hauteur / 2.8f)
    val cx = 1.45f * r + (largeur - 3.15f * r) / 2
    val cy = hauteur - .75f * r - (hauteur - 2.8f * r) * .3f
    /** Pixels par unité de diamètre. */
    val u = r / 3.5f

    /** Point à la distance [ecart] (en diamètres) de la paroi fixe, à l'anneau [s] : x, y. */
    fun x(s: Float, ecart: Float): Float { val l = s / (ANNEAUX - 1) * LONG; val e = ecart * u; return if (l < GORGE) cx - r + e else if (l < GORGE + ARC) cx - (r - e) * cos(l - GORGE) else cx + (l - GORGE - ARC) * r }
    fun y(s: Float, ecart: Float): Float { val l = s / (ANNEAUX - 1) * LONG; val e = ecart * u; return if (l < GORGE) cy + (GORGE - l) * r else if (l < GORGE + ARC) cy - (r - e) * sin(l - GORGE) else cy - r + e }

    /** Anneau sous un point, et sa distance à la paroi fixe. */
    fun anneau(px: Float, py: Float): Float { val l = if (px >= cx) GORGE + ARC + (px - cx) / r else if (py >= cy) GORGE - (py - cy) / r else GORGE + atan2(cy - py, cx - px); return (l / LONG * (ANNEAUX - 1)).coerceIn(0f, ANNEAUX - 1f) }
    fun ecart(px: Float, py: Float): Float = (if (px >= cx) py - (cy - r) else if (py >= cy) px - (cx - r) else r - hypot(px - cx, py - cy)) / u

    private companion object { const val GORGE = .6f; const val ARC = (PI / 2).toFloat(); const val LONG = GORGE + ARC + 1f }
}

/** Amène l'anneau [s] au diamètre [d] ; les voisins suivent juste assez pour que la paroi reste lisse. Refaire le même geste ne change rien. */
fun pousser(forme: FloatArray, s: Float, d: Float) {
    for (i in 3 until ANNEAUX) { val e = i - s; val jeu = .07f * e * e; forme[i] = forme[i].coerceIn(d - jeu, d + jeu).coerceIn(-.3f, DMAX) }
}

fun formeDe(t: String?): FloatArray? = t?.split(' ')?.mapNotNull { it.toFloatOrNull()?.takeIf(Float::isFinite) }?.takeIf { it.size == ANNEAUX }?.toFloatArray()
