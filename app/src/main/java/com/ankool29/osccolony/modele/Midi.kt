package com.ankool29.osccolony.modele

/** Ce qu'un clavier MIDI peut faire à l'instrument. Appelé depuis le fil MIDI. */
interface CibleMidi {
    fun note(n: Int, enfoncee: Boolean, force: Float)
    fun molette(demiTons: Float)
    fun pedale(bas: Boolean)
    /** Molette de modulation, 0 à 1. */
    fun modulation(x: Float)
    /** Pression sur les touches après la frappe, 0 à 1. */
    fun pression(x: Float)
}

/** Décode un flux MIDI, tous canaux confondus. Un par appareil : il retient les notes à relâcher si l'appareil part. */
class Midi(private val cible: CibleMidi) {
    private val tenues = HashSet<Int>()
    private var statut = 0
    private var premier = -1
    private var pedaleBas = false
    private var appuye = false

    fun recevoir(b: ByteArray, debut: Int, n: Int) { for (i in debut until debut + n) octet(b[i].toInt() and 255) }

    private fun octet(x: Int) {
        when {
            x >= 0xF8 -> return // horloge et autres messages temps réel : ils peuvent couper un message en deux
            x >= 0xF0 -> { statut = 0; premier = -1 } // SysEx : ses données sont ignorées
            x >= 0x80 -> { statut = x; premier = -1 }
            statut == 0 -> {}
            statut and 0xF0 == 0xC0 -> {} // changement de programme : sans usage ici
            statut and 0xF0 == 0xD0 -> appuyer(x)
            premier < 0 -> premier = x
            else -> { message(statut and 0xF0, premier, x); premier = -1 }
        }
    }

    private fun message(type: Int, a: Int, b: Int) {
        when (type) {
            0x90 -> if (b > 0) { if (tenues.add(a)) cible.note(a, true, b / 127f) } else lacher(a)
            0x80 -> lacher(a)
            0xE0 -> cible.molette(((b shl 7 or a) - 8192) / 8192f * 2f) // 2 demi-tons
            0xB0 -> when (a) {
                1 -> cible.modulation(b / 127f)
                64 -> { pedaleBas = b >= 64; cible.pedale(pedaleBas) }
                120, 123 -> toutLacher()
            }
        }
    }

    private fun appuyer(x: Int) { appuye = x > 0; cible.pression(x / 127f) }
    private fun lacher(n: Int) { if (tenues.remove(n)) cible.note(n, false, 0f) }

    fun toutLacher() {
        tenues.toList().forEach(::lacher)
        cible.molette(0f)
        if (appuye) appuyer(0)
        if (pedaleBas) { pedaleBas = false; cible.pedale(false) }
    }
}
