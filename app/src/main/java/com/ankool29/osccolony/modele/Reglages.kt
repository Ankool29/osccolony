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
    EMPREINTE("Empreinte", .35f),
    PENTE("Pente", .25f),
    RONDE("Ronde", .22f),
    ;

    /** Ce qu'affiche le bouton pendant qu'on le tourne. */
    fun lire(v: Float): String = when (this) {
        NOMBRE -> "${1 + Math.round(v * 11)} voix"
        DESACCORD -> "± ${Math.round(70 * v * v)} cents"
        ATTIRANCE -> { val p = Math.round((2 * v - 1) * 100); if (p > 4) "Attire $p" else if (p < -4) "Repousse ${-p}" else "Libre" }
        CLANS -> (1 + Math.round(v * 3)).let { if (it == 1) "1 clan" else "$it clans" }
        RONDE -> if (v < .02f) "Arrêtée" else String.format(java.util.Locale.FRANCE, "%.1f tr/s", 2 * v * v)
        else -> "${Math.round(v * 100)} %"
    }
}

/** Les réglages, rangés par onglet. */
enum class Groupe(val nom: String, val reglages: List<Reglage>) {
    COLONIE("Colonie", listOf(Reglage.NOMBRE, Reglage.DESACCORD, Reglage.ATTIRANCE, Reglage.ERRANCE, Reglage.CLANS)),
    ECHANGE("Échange", listOf(Reglage.EMPREINTE, Reglage.PENTE, Reglage.RONDE)),
    MEMBRANE("Membrane", listOf(Reglage.TENSION, Reglage.RAPPEL, Reglage.AMORTI, Reglage.VENT)),
    SON("Son", listOf(Reglage.RAYON, Reglage.PETALES, Reglage.LARGEUR, Reglage.ATTAQUE, Reglage.RELACHE, Reglage.VOLUME)),
}

/** Des façons de vivre pour la colonie : un appui y mène en douceur, les boutons tournent tout seuls. */
enum class Comportement(val nom: String, val cible: Map<Reglage, Float>) {
    CALME("Calme", humeur(.35f, .20f, .72f, .10f, .30f, .40f, .12f)),
    ESSAIM("Essaim", humeur(.80f, .55f, .55f, .50f, .50f, .12f, .30f)),
    PANIQUE("Panique", humeur(1f, .90f, .20f, .95f, .85f, .10f, .70f)),
}

private fun humeur(nombre: Float, desaccord: Float, attirance: Float, errance: Float, empreinte: Float, pente: Float, ronde: Float) = mapOf(
    Reglage.NOMBRE to nombre, Reglage.DESACCORD to desaccord, Reglage.ATTIRANCE to attirance, Reglage.ERRANCE to errance,
    Reglage.EMPREINTE to empreinte, Reglage.PENTE to pente, Reglage.RONDE to ronde,
)
