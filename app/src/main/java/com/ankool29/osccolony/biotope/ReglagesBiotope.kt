package com.ankool29.osccolony.biotope

/** Même ordre et mêmes départs que biotope.h (vérifié par test). Ajouter seulement à la fin. */
enum class ReglageBiotope(val nom: String, val depart: Float) {
    FERTILITE("Fertilité", .50f),
    EVOLUTION("Évolution", .50f),
    MUTATION("Mutation", .35f),
    INSTINCT("Instinct", .65f),
    TEMPO("Tempo", .42f),
    SWING("Swing", .20f),
    ESPACE("Espace", .25f),
    VOLUME("Volume", .70f),
    ;

    fun lire(v: Float): String = when (this) {
        TEMPO -> "${Math.round(60 + 130 * v)}"
        EVOLUTION -> when { v < .02f -> "Arrêtée"; v < .25f -> "8 mesures"; v < .5f -> "4 mesures"; v < .75f -> "2 mesures"; else -> "1 mesure" }
        else -> "${Math.round(v * 100)} %"
    }
}

/** Même ordre que biotope.h. */
enum class Espece(val nom: String, val couleur: Long) {
    TAMBOUR("Tambour", 0xFFF27F5E),
    CLAQUEUR("Claqueur", 0xFFF7D062),
    GRILLON("Grillon", 0xFFC9F2C0),
    PIC("Pic", 0xFF93CDF8),
    RODEUR("Rôdeur", 0xFFE07DB8),
}

enum class GroupeBiotope(val nom: String, val reglages: List<ReglageBiotope>) {
    CREATURES("Créatures", emptyList()),
    VIE("Vie", listOf(ReglageBiotope.FERTILITE, ReglageBiotope.EVOLUTION, ReglageBiotope.MUTATION, ReglageBiotope.INSTINCT)),
    SON("Son", listOf(ReglageBiotope.TEMPO, ReglageBiotope.SWING, ReglageBiotope.ESPACE, ReglageBiotope.VOLUME)),
}

/** Le biotope gardé en texte ; null si le texte est abîmé. */
fun vueDe(t: String?): FloatArray? = t?.split(' ')?.mapNotNull { it.toFloatOrNull()?.takeIf(Float::isFinite) }?.takeIf { it.size == MAX_VUE }?.toFloatArray()
fun FloatArray.enTexte(): String = joinToString(" ")
const val MAX_VUE = 20 * 10 + 3
