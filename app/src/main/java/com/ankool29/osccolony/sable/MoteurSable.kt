package com.ankool29.osccolony.sable

import com.ankool29.osccolony.SourceRec

/** Pont vers sable.h. */
object MoteurSable : SourceRec {
    init { System.loadLibrary("osccolony") }

    const val GRAINS = 1400
    const val DOIGTS = 10

    external fun demarrer(): Boolean
    external fun arreter()
    external override fun frequence(): Int
    external fun param(numero: Int, valeur: Float)
    /** Son stéréo entrelacé dans une couche (0 à 2) ; un tableau vide la libère. */
    external fun charger(couche: Int, son: FloatArray, frequence: Int)
    external fun carillon(couche: Int)
    external fun aimanter(oui: Boolean)
    /** Les dix dernières secondes jouées. */
    external fun reprendre(): FloatArray
    external fun incliner(x: Float, y: Float)
    external fun boite(hauteur: Float)
    /** Six nombres par planche, voir [Planche]. */
    external fun decor(planches: FloatArray)
    /** Angle du moulin, en radians. */
    external fun angle(): Float
    external fun verser()
    external fun couler(oui: Boolean)
    external fun doigt(numero: Int, pose: Boolean, x: Float, y: Float)
    /** x, y, éclat par grain ; x négatif : pas encore versé. */
    external fun vue(cible: FloatArray)
    external override fun enregistrer(oui: Boolean)
    external override fun aDeborde(): Boolean
    external override fun lireEnregistrement(cible: FloatArray): Int
}
