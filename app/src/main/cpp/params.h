#pragma once
// Réglages de 0 à 1. Même ordre et mêmes départs que modele/Reglages.kt (vérifié par test). Ajouter seulement à la fin.
#define COL_REGLAGES(X) \
    X(TENSION, .35f) \
    X(RAPPEL, .15f) \
    X(AMORTI, .30f) \
    X(VENT, .0f) \
    X(RAYON, .60f) \
    X(PETALES, .0f) \
    X(LARGEUR, .30f) \
    X(ATTAQUE, .15f) \
    X(RELACHE, .45f) \
    X(VOLUME, .70f) \
    X(NOMBRE, .45f) \
    X(DESACCORD, .35f) \
    X(ATTIRANCE, .50f) \
    X(ERRANCE, .20f) \
    X(CLANS, .0f) \
    X(EMPREINTE, .35f) \
    X(PENTE, .25f) \
    X(RONDE, .22f)
enum Reglage {
#define X(n, d) n,
    COL_REGLAGES(X)
#undef X
    NB_REGLAGES
};
