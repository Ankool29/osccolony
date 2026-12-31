package com.ankool29.osccolony.jardin

import com.ankool29.osccolony.SourceRec

/** Pont vers jardin.h. */
object MoteurJardin : SourceRec {
    init { System.loadLibrary("osccolony") }

    external fun demarrer(): Boolean
    external fun arreter()
    external override fun frequence(): Int
    external fun param(numero: Int, valeur: Float)
    external fun jouer(oui: Boolean)
    /** Les plantes chantent toujours, mais ne changent plus. */
    external fun geler(oui: Boolean)
    external fun planter(espece: Int, x: Float)
    /** y : hauteur au-dessus du sol, en largeurs de vue. */
    external fun tailler(x: Float, y: Float)
    external fun pluie()
    external fun renouveler()
    external fun arroser(oui: Boolean, x: Float)
    /** Hauteur de 0 (nuit) à 1 (plein jour). */
    external fun soleil(x: Float, hauteur: Float)
    external fun boite(hauteur: Float)
    external fun tailleVue(): Int
    /** Voir jardin.h : nœuds, plantes, position de la sève, chutes. */
    external fun vue(cible: FloatArray)
    external fun restaurer(vue: FloatArray)
    external fun reprendre(): FloatArray
    external override fun enregistrer(oui: Boolean)
    external override fun aDeborde(): Boolean
    external override fun lireEnregistrement(cible: FloatArray): Int
}
