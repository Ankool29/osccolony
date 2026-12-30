package com.ankool29.osccolony

/** Pont vers le moteur audio C++ (Oboe). */
object Moteur {
    init { System.loadLibrary("osccolony") }

    const val COTE = 64
    const val ESSAIM = 12
    const val POINTS = 10 * ESSAIM
    const val DOIGTS = 10

    external fun demarrer(): Boolean
    external fun arreter()
    external fun frequence(): Int
    external fun param(numero: Int, valeur: Float)
    external fun note(note: Int, enfoncee: Boolean): Boolean
    external fun tenir(oui: Boolean)
    /** 1 aplanir, 2 sculpture au hasard, 3 tout lâcher. */
    external fun ordre(numero: Int)
    /** mode : 0 levé, 1 pousser, 2 creuser, 3 bomber. */
    external fun doigt(numero: Int, mode: Int, x: Float, y: Float, force: Float)
    external fun vue(hauteurs: FloatArray, positions: FloatArray)
    external fun lireRepos(cible: FloatArray)
    external fun chargerRepos(source: FloatArray): Boolean

    /** Une note relâchée ne doit jamais se perdre : on insiste si la file est pleine. */
    fun jouer(n: Int, on: Boolean) {
        repeat(if (on) 1 else 40) { if (note(n, on)) return; Thread.sleep(1) }
    }
}
