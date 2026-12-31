package com.ankool29.osccolony.jardin

import kotlin.math.pow
import kotlin.math.roundToInt

/** Même ordre et mêmes départs que jardin.h (vérifié par test). Ajouter seulement à la fin. */
enum class ReglageJardin(val nom: String, val depart: Float) {
    CROISSANCE("Croissance", .50f),
    VIE("Vie", .50f),
    RAMURE("Ramure", .50f),
    SEMIS("Semis", .50f),
    TEMPO("Tempo", .40f),
    GAMME("Gamme", .0f),
    TONIQUE("Tonique", .82f),
    ESPACE("Espace", .35f),
    VOLUME("Volume", .70f),
    ;

    fun lire(v: Float): String = when (this) {
        TEMPO -> "${(50 + 110 * v).roundToInt()}"
        VIE -> if (v > .98f) "Éternelle" else "${(14 * 2f.pow(4 * v)).roundToInt()} mesures"
        GAMME -> GAMMES[(v * (GAMMES.size - 1)).roundToInt()]
        TONIQUE -> NOTES[(v * 11).roundToInt()]
        else -> "${(v * 100).roundToInt()} %"
    }
}

/** Même ordre que GAMME_T dans jardin.h. */
val GAMMES = listOf("Mineure", "Majeure", "Dorienne", "Japonaise", "Par tons")
/** La tonique du moteur est un la, plus 0 à 11 demi-tons. */
val NOTES = listOf("La", "La♯", "Si", "Do", "Do♯", "Ré", "Ré♯", "Mi", "Fa", "Fa♯", "Sol", "Sol♯")

/** Même ordre que jardin.h. */
enum class Espece(val nom: String, val tige: Long, val fleur: Long) {
    FOUGERE("Fougère", 0xFF3E8E4E, 0xFFFFF1B8),
    BAMBOU("Bambou", 0xFF9BB04A, 0xFFFFD27A),
    ROSIER("Rosier", 0xFF5B6B3A, 0xFFF0476F),
    LIANE("Liane", 0xFF2C8A86, 0xFFFF9A4D),
    CACTUS("Cactus", 0xFF2F6E5B, 0xFFFFDE4A),
}

enum class GroupeJardin(val nom: String, val reglages: List<ReglageJardin>) {
    GRAINES("Graines", emptyList()),
    VIE("Vie", listOf(ReglageJardin.CROISSANCE, ReglageJardin.VIE, ReglageJardin.RAMURE, ReglageJardin.SEMIS)),
    MUSIQUE("Musique", listOf(ReglageJardin.TEMPO, ReglageJardin.GAMME, ReglageJardin.TONIQUE, ReglageJardin.ESPACE, ReglageJardin.VOLUME)),
}

// La vue du moteur, rangée comme dans jardin.h
const val PLANTES = 9
const val NOEUDS = 36
const val CN = 10
const val CP = 9
const val CHUTES = 8
const val VUE = PLANTES * NOEUDS * CN + PLANTES * CP + 3 + CHUTES * 3
const val SOL = .14f

/** Le jardin gardé en texte ; null si le texte est abîmé. */
fun vueDe(t: String?): FloatArray? = t?.split(' ')?.mapNotNull { it.toFloatOrNull()?.takeIf(Float::isFinite) }?.takeIf { it.size == VUE }?.toFloatArray()
fun FloatArray.enTexte(): String = joinToString(" ") { if (it == -1f) "-1" else if (it == 0f) "0" else it.toString() }
