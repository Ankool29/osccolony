package com.ankool29.osccolony.biotope

import com.ankool29.osccolony.SourceRec

/** Pont vers biotope.h. */
object MoteurBiotope : SourceRec {
    init { System.loadLibrary("osccolony") }

    const val MAX = 20
    const val CHAMPS = 10
    const val VUE = MAX * CHAMPS + 3

    external fun demarrer(): Boolean
    external fun arreter()
    external override fun frequence(): Int
    external fun param(numero: Int, valeur: Float)
    external fun jouer(oui: Boolean)
    /** Le rythme tourne toujours, la vie s'arrête. */
    external fun geler(oui: Boolean)
    external fun orage()
    external fun renaitre()
    external fun poser(espece: Int, x: Float, y: Float)
    external fun retirer(x: Float, y: Float)
    external fun nourrir(oui: Boolean, x: Float, y: Float)
    external fun boite(hauteur: Float)
    /** Par créature : espèce (-1 : place vide), x, y, cap, motif, énergie, éclat, hauteur, durée, timbre. Puis pas, mesure, éclair. */
    external fun vue(cible: FloatArray)
    external fun restaurer(vue: FloatArray)
    external fun reprendre(): FloatArray
    external override fun enregistrer(oui: Boolean)
    external override fun aDeborde(): Boolean
    external override fun lireEnregistrement(cible: FloatArray): Int
}
