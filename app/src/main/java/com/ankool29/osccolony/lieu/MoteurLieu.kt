package com.ankool29.osccolony.lieu

import com.ankool29.osccolony.SourceRec

/** Pont vers lieu.h. */
object MoteurLieu : SourceRec {
    init { System.loadLibrary("osccolony") }

    external fun demarrer(): Boolean
    external fun arreter()
    external override fun frequence(): Int
    external fun param(numero: Int, valeur: Float)
    /** Coins x, y (largeur 1) et la matière du mur qui part de chacun. */
    external fun piece(coins: FloatArray, matieres: IntArray)
    external fun oreille(x: Float, y: Float)
    external fun placer(x: Float, y: Float)
    /** 0 personne, 1 la voix de Gosier, 2 les rythmes de Biotope. */
    external fun habitant(qui: Int)
    external fun frapper(sorte: Int, x: Float, y: Float)
    external fun figer(oui: Boolean)
    external fun taire()
    external fun charger(mono: FloatArray, frequence: Int)
    /** Nombre de murs, niveau de l'habitant, puis x, y, niveau par mur. */
    external fun vue(cible: FloatArray)
    external fun reprendre(): FloatArray
    external override fun enregistrer(oui: Boolean)
    external override fun aDeborde(): Boolean
    external override fun lireEnregistrement(cible: FloatArray): Int
}
