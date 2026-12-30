package com.ankool29.osccolony.sable

/** Même ordre et mêmes départs que sable.h (vérifié par test). Ajouter seulement à la fin. */
enum class ReglageSable(val nom: String, val depart: Float) {
    TAILLE("Taille", .40f),
    HAUTEUR("Hauteur", .50f),
    DOUCEUR("Douceur", .25f),
    DENSITE("Densité", .50f),
    NOMBRE("Quantité", .60f),
    GRAVITE("Gravité", .50f),
    REBOND("Rebond", .45f),
    ESPACE("Espace", .35f),
    VOLUME("Volume", .70f),
    ACCORD("Accord", .50f),
    VENT("Vent", .0f),
    ;

    fun lire(v: Float): String = when (this) {
        TAILLE -> "${Math.round(12 * Math.pow(50.0, v.toDouble()))} ms"
        HAUTEUR -> Math.round((v - .5f) * 48).let { if (it == 0) "Normale" else if (it > 0) "+$it" else "−${-it}" }
        NOMBRE -> "${100 + (v * 1300).toInt()}"
        ACCORD -> Math.round(24 * v).let { if (it == 0) "Aucun" else "± $it" }
        else -> "${Math.round(v * 100)} %"
    }
}

enum class GroupeSable(val nom: String, val reglages: List<ReglageSable>) {
    SONS("Sons", emptyList()),
    GRAIN("Grain", listOf(ReglageSable.TAILLE, ReglageSable.HAUTEUR, ReglageSable.DOUCEUR, ReglageSable.DENSITE, ReglageSable.NOMBRE)),
    MONDE("Monde", listOf(ReglageSable.GRAVITE, ReglageSable.VENT, ReglageSable.REBOND, ReglageSable.ESPACE, ReglageSable.VOLUME, ReglageSable.ACCORD)),
    DECOR("Décor", emptyList()),
}
