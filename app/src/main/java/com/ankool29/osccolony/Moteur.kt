package com.ankool29.osccolony

/** Pont vers le moteur audio C++ (Oboe). */
object Moteur : SourceRec {
    init { System.loadLibrary("osccolony") }

    const val COTE = 256
    const val ESSAIM = 12
    const val POINTS = 10 * ESSAIM
    const val DOIGTS = 10

    external fun demarrer(): Boolean
    external fun arreter()
    external override fun frequence(): Int
    external fun param(numero: Int, valeur: Float)
    external fun note(note: Int, enfoncee: Boolean, force: Float): Boolean
    /** Les dix dernières secondes jouées. */
    external fun reprendre(): FloatArray
    external fun molette(demiTons: Float)
    external override fun enregistrer(oui: Boolean)
    external override fun aDeborde(): Boolean
    external override fun lireEnregistrement(cible: FloatArray): Int
    external fun tenir(oui: Boolean)
    /** 3 : tout lâcher. */
    external fun ordre(numero: Int)
    /** mode : 0 levé, 1 pousser, 2 creuser, 3 bomber. */
    external fun doigt(numero: Int, mode: Int, x: Float, y: Float, force: Float)
    external fun positions(cible: FloatArray)
    /** La membrane en image COTE x COTE. */
    external fun peindre(cible: IntArray)
    external fun hasard(cible: FloatArray, graine: Int)
    external fun lireRepos(cible: FloatArray)
    external fun chargerRepos(source: FloatArray): Boolean

    private val verrouNotes = Any()

    /** Écran et MIDI jouent depuis deux fils : un verrou entre eux, jamais avec le fil audio. Une note relâchée ne doit jamais se perdre : on insiste si la file est pleine. */
    fun jouer(n: Int, on: Boolean, force: Float = 1f) = synchronized(verrouNotes) {
        repeat(if (on) 1 else 40) { if (note(n, on, force)) return; Thread.sleep(1) }
    }

    /** Remplace la sculpture, en attendant si le moteur n'a pas encore pris la précédente. À appeler hors de l'interface. */
    @Synchronized fun sculpter(r: FloatArray) { repeat(60) { if (chargerRepos(r)) return; Thread.sleep(5) } }
}
