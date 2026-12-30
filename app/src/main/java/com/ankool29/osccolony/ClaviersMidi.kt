package com.ankool29.osccolony

import android.content.Context
import android.media.midi.MidiDevice
import android.media.midi.MidiDeviceInfo
import android.media.midi.MidiManager
import android.media.midi.MidiOutputPort
import android.media.midi.MidiReceiver
import android.os.Handler
import android.os.Looper
import com.ankool29.osccolony.modele.Midi

/** Écoute tout appareil MIDI branché en USB (ou déjà associé en Bluetooth), sans rien à régler. */
@Suppress("DEPRECATION")
class ClaviersMidi(contexte: Context, private val creer: () -> Midi, private val dire: (String) -> Unit) {
    private class Lien(val appareil: MidiDevice, val ports: List<MidiOutputPort>, val midis: List<Midi>)

    private val gestion = contexte.getSystemService(Context.MIDI_SERVICE) as MidiManager?
    private val fil = Handler(Looper.getMainLooper())
    private val liens = HashMap<Int, Lien>()
    private var ouvert = false

    private val guetteur = object : MidiManager.DeviceCallback() {
        override fun onDeviceAdded(i: MidiDeviceInfo) = relier(i)
        override fun onDeviceRemoved(i: MidiDeviceInfo) { liens.remove(i.id)?.let { fermer(it); dire("${nom(i)} débranché") } }
    }

    fun ouvrir() {
        val g = gestion ?: return
        if (ouvert) return
        ouvert = true
        g.registerDeviceCallback(guetteur, fil)
        g.devices.forEach(::relier)
    }

    fun fermer() {
        if (!ouvert) return
        ouvert = false
        gestion?.unregisterDeviceCallback(guetteur)
        liens.values.forEach(::fermer)
        liens.clear()
    }

    private fun nom(i: MidiDeviceInfo) = i.properties.getString(MidiDeviceInfo.PROPERTY_NAME) ?: "Clavier MIDI"

    private fun relier(i: MidiDeviceInfo) {
        if (i.outputPortCount == 0 || i.type == MidiDeviceInfo.TYPE_VIRTUAL || i.id in liens) return
        gestion?.openDevice(i, { d ->
            if (d == null) return@openDevice
            if (!ouvert || i.id in liens) { runCatching { d.close() }; return@openDevice }
            val midis = ArrayList<Midi>()
            val ports = (0 until i.outputPortCount).mapNotNull { p ->
                d.openOutputPort(p)?.also { port ->
                    val m = creer()
                    midis += m
                    port.connect(object : MidiReceiver() {
                        override fun onSend(b: ByteArray, debut: Int, n: Int, temps: Long) = synchronized(m) { m.recevoir(b, debut, n) }
                    })
                }
            }
            if (ports.isEmpty()) runCatching { d.close() }
            else {
                liens[i.id] = Lien(d, ports, midis)
                dire("${nom(i)} connecté")
            }
        }, fil)
    }

    private fun fermer(l: Lien) {
        l.ports.forEach { runCatching { it.close() } }
        l.midis.forEach { synchronized(it) { it.toutLacher() } }
        runCatching { l.appareil.close() }
    }
}
