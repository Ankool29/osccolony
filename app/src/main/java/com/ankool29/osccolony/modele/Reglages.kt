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
}
