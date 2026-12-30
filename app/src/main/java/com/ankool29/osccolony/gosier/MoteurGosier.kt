package com.ankool29.osccolony.gosier

import com.ankool29.osccolony.SourceRec

/** Pont vers gosier.h. */
object MoteurGosier : SourceRec {
    init { System.loadLibrary("osccolony") }

    private val verrouNotes = Any()

    external fun demarrer(): Boolean
    external fun arreter()
    external override fun frequence(): Int
    external fun param(numero: Int, valeur: Float)
    private external fun note(n: Int, on: Boolean, force: Float): Boolean
    external fun molette(demiTons: Float)
    external fun tenir(oui: Boolean)
    /** Un doigt est dans la bouche : elle chante même sans touche. */
    external fun toucher(oui: Boolean)
    external fun parler(oui: Boolean)
    external fun langue()
    external fun silence()
    external fun sculpter(diametres: FloatArray)
    /** Des [REPERES] diamètres de contrôle aux [ANNEAUX] anneaux. */
    external fun former(reperes: FloatArray, cible: FloatArray)
    external fun voyelle(numero: Int, cible: FloatArray)
    /** Les diamètres, puis voile, intensité, bruit, anneau du bruit, hauteur en Hz, parole en cours. */
    external fun vue(cible: FloatArray)
    external fun reprendre(): FloatArray
    external override fun enregistrer(oui: Boolean)
    external override fun aDeborde(): Boolean
    external override fun lireEnregistrement(cible: FloatArray): Int

    /** Écran et MIDI jouent depuis deux fils. Une note relâchée ne doit jamais se perdre : on insiste si la file est pleine. */
    fun jouer(n: Int, on: Boolean, force: Float = .85f) = synchronized(verrouNotes) {
        repeat(if (on) 1 else 40) { if (note(n, on, force)) return; Thread.sleep(1) }
    }
}
