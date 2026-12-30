package com.ankool29.osccolony.modele

/** Même ordre et mêmes départs que params.h (vérifié par test). Ajouter seulement à la fin. */
enum class Reglage(val nom: String, val depart: Float) {
    TENSION("Tension", .35f),
    RAPPEL("Rappel", .15f),
    AMORTI("Amorti", .30f),
    VENT("Vent", .0f),
    RAYON("Rayon", .60f),
    PETALES("Pétales", .0f),
    LARGEUR("Stéréo", .30f),
    ATTAQUE("Attaque", .15f),
    RELACHE("Relâche", .45f),
    VOLUME("Volume", .70f),
    NOMBRE("Nombre", .45f),
    DESACCORD("Désaccord", .35f),
    ATTIRANCE("Attirance", .50f),
    ERRANCE("Errance", .20f),
    CLANS("Clans", .0f),
    ;

    /** Ce qu'affiche le bouton pendant qu'on le tourne. */
    fun lire(v: Float): String = when (this) {
        NOMBRE -> "${1 + Math.round(v * 11)} voix"
        DESACCORD -> "± ${Math.round(70 * v * v)} cents"
        ATTIRANCE -> { val p = Math.round((2 * v - 1) * 100); if (p > 4) "Attire $p" else if (p < -4) "Repousse ${-p}" else "Libre" }
        CLANS -> (1 + Math.round(v * 3)).let { if (it == 1) "1 clan" else "$it clans" }
        else -> "${Math.round(v * 100)} %"
    }
}

/** Les réglages, rangés par onglet. */
enum class Groupe(val nom: String, val reglages: List<Reglage>) {
    COLONIE("Colonie", listOf(Reglage.NOMBRE, Reglage.DESACCORD, Reglage.ATTIRANCE, Reglage.ERRANCE, Reglage.CLANS)),
    MEMBRANE("Membrane", listOf(Reglage.TENSION, Reglage.RAPPEL, Reglage.AMORTI, Reglage.VENT)),
    SON("Son", listOf(Reglage.RAYON, Reglage.PETALES, Reglage.LARGEUR, Reglage.ATTAQUE, Reglage.RELACHE, Reglage.VOLUME)),
}
