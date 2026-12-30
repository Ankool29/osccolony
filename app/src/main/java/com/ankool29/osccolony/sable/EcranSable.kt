package com.ankool29.osccolony.sable

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Paint
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.ankool29.osccolony.VueRec
import com.ankool29.osccolony.ui.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class Outil(val nom: String) { REMUER("Remuer"), TRACER("Tracer"), GOMMER("Gommer") }
private const val MAX_TRACEES = 60

class EtatSable {
    val valeurs = mutableStateListOf<Float>().apply { addAll(ReglageSable.entries.map { it.depart }) }
    var onglet by mutableStateOf(GroupeSable.GRAIN)
    var couler by mutableStateOf(false)
    var incliner by mutableStateOf(true)
    var sonPret by mutableStateOf(true)
    var annonce by mutableStateOf<String?>(null)
    /** Le micro écoute, et depuis combien de secondes. */
    var ecoute by mutableStateOf(false)
    var secondes by mutableFloatStateOf(0f)
    var nom by mutableStateOf("Carillon")
    var outil by mutableStateOf(Outil.REMUER)
    var planches by mutableStateOf<List<Planche>>(emptyList())
    /** Hauteur de la boîte, en largeurs. */
    var hauteur = 1.4f
    fun decorer(l: List<Planche>) { planches = l; MoteurSable.decor(l.enNombres()) }
    fun regler(r: ReglageSable, x: Float) { valeurs[r.ordinal] = x.coerceIn(0f, 1f); MoteurSable.param(r.ordinal, valeurs[r.ordinal]) }
}

/** La couleur dit d'où vient le grain : du début du son (ocre) à la fin (bleu nuit clair). */
private val COULEURS = listOf(0xFFF6D28B, 0xFFF2B36B, 0xFFEB8E60, 0xFFDD6C68, 0xFFC2587F, 0xFF9C5597, 0xFF7560A8, 0xFF5A74B4, 0xFF5690BC, 0xFF6BB0C2).map { Color(it) }

@Composable
fun EcranSable(e: EtatSable, rec: VueRec, retour: () -> Unit) {
    val contexte = LocalContext.current
    val portee = rememberCoroutineScope()
    fun charger(f: suspend () -> SonBrut) = portee.launch {
        val s = withContext(Dispatchers.IO) { runCatching { f() } }
        s.onSuccess { b -> withContext(Dispatchers.Default) { MoteurSable.charger(b.donnees, b.fs) }; e.nom = b.nom; e.annonce = "${b.nom} : ${b.donnees.size / 2 / b.fs} s de sable" }
            .onFailure { e.annonce = when (it.message) { "silence" -> "Rien entendu : le son est trop faible ou trop court."; "micro" -> "Le micro n'est pas disponible."; else -> "Ce fichier ne se lit pas." } }
    }
    fun ecouter() {
        e.ecoute = true; e.secondes = 0f
        charger { try { Sons.micro({ e.ecoute }) { e.secondes = it } } finally { e.ecoute = false } }
    }
    val autorise = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { if (it) ecouter() else e.annonce = "Sans le micro, tu peux toujours ouvrir un fichier." }
    val fichier = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { u: Uri? -> if (u != null) { e.annonce = "Lecture du son…"; charger { Sons.ouvrir(contexte, u) } } }

    Column(Modifier.fillMaxSize().background(Fond).safeDrawingPadding().padding(horizontal = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.fillMaxWidth().padding(top = 2.dp).height(42.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Accueil(retour)
            Petit(if (e.ecoute) "Arrêter %.0f s".format(e.secondes) else "Micro", e.ecoute, Modifier.weight(1f), "Micro") {
                if (e.ecoute) e.ecoute = false
                else if (contexte.checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) ecouter() else autorise.launch(Manifest.permission.RECORD_AUDIO)
            }
            Petit("Ouvrir", false, Modifier.weight(1f), "Ouvrir un son") { if (!e.ecoute) fichier.launch("audio/*") }
            BoutonRec(rec)
        }
        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.BottomCenter) {
            VueSable(e, Modifier.fillMaxSize())
            Annonce(if (!e.sonPret) "Le son n'a pas démarré. Ferme puis relance l'app." else e.annonce, rec, { e.annonce = it })
        }
        Row(Modifier.fillMaxWidth().height(50.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Bouton("Verser", false, Modifier.weight(1f), { icVerser(it) }) { MoteurSable.verser() }
            Bouton("Couler", e.couler, Modifier.weight(1f), { icCouler(it) }) { e.couler = !e.couler; MoteurSable.couler(e.couler) }
            Bouton("Incliner", e.incliner, Modifier.weight(1f), { icIncliner(it) }) { e.incliner = !e.incliner; if (!e.incliner) MoteurSable.incliner(0f, 1f) }
            Bouton("Carillon", false, Modifier.weight(1f), { icCloche(it) }) { portee.launch(Dispatchers.Default) { MoteurSable.carillon() }; e.nom = "Carillon" }
        }
        Onglets(GroupeSable.entries.map { it.nom }, e.onglet.ordinal) { e.onglet = GroupeSable.entries[it] }
        if (e.onglet == GroupeSable.DECOR) Row(Modifier.fillMaxWidth().padding(bottom = 8.dp).height(62.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Outil.entries.forEach { o -> Bouton(o.nom, e.outil == o, Modifier.weight(1f), { icOutil(o, it) }, 11) { e.outil = o } }
            Spacer(Modifier.width(4.dp))
            Decor.entries.forEach { d -> Bouton(d.nom, false, Modifier.weight(1f), { icDecor(d, it) }, 11) { e.decorer(d.planches(e.hauteur)); e.outil = Outil.REMUER } }
            Bouton("Vider", false, Modifier.weight(1f), { icVide(it) }, 11) { e.decorer(emptyList()) }
        }
        else Row(Modifier.fillMaxWidth().padding(bottom = 8.dp).height(62.dp)) {
            e.onglet.reglages.forEach { r -> key(r) { Rotatif(r.nom, e.valeurs[r.ordinal], r.depart, r == ReglageSable.HAUTEUR, r::lire, Modifier.weight(1f)) { e.regler(r, it) } } }
        }
    }
}

@Composable
private fun VueSable(e: EtatSable, m: Modifier) {
    val v = remember { FloatArray(3 * MoteurSable.GRAINS) }
    val lots = remember { Array(COULEURS.size) { FloatArray(2 * MoteurSable.GRAINS) } }
    val nb = remember { IntArray(COULEURS.size) }
    val vifs = remember { FloatArray(2 * MoteurSable.GRAINS) }
    val pinceau = remember { Paint(Paint.ANTI_ALIAS_FLAG).apply { strokeCap = Paint.Cap.ROUND } }
    var trait by remember { mutableStateOf<Planche?>(null) }
    var tic by remember { mutableLongStateOf(0L) }
    LaunchedEffect(Unit) { while (true) withFrameNanos { MoteurSable.vue(v); tic = it } }
    Canvas(m.clip(RoundedCornerShape(18.dp)).background(Creux).semantics { contentDescription = "Boîte à sable" }.pointerInput(Unit) {
        awaitPointerEventScope {
            val places = arrayOfNulls<PointerId>(MoteurSable.DOIGTS)
            try {
                while (true) for (c in awaitPointerEvent().changes) {
                    var j = places.indexOf(c.id)
                    if (!c.pressed) { if (j >= 0) { if (j == 0) { trait?.let { t -> if (kotlin.math.hypot(t.x1 - t.x0, (t.y1 - t.y0) * e.hauteur) > .04f) { if (e.planches.size < MAX_TRACEES) e.decorer(e.planches + t) else e.annonce = "Le décor est plein : gomme quelques planches." } }; trait = null };  MoteurSable.doigt(j, false, 0f, 0f); places[j] = null }; continue }
                    if (j < 0) { if (c.previousPressed) continue; j = places.indexOf(null); if (j < 0) continue; places[j] = c.id }
                    val x = (c.position.x / size.width).coerceIn(0f, 1f); val y = (c.position.y / size.height).coerceIn(0f, 1f)
                    when (e.outil) {
                        Outil.REMUER -> MoteurSable.doigt(j, true, x, y)
                        // un seul doigt trace : le premier posé
                        Outil.TRACER -> if (j == 0) { val o = trait; trait = if (o == null || !c.previousPressed) Planche(x, y, x, y, 1f) else Planche.tracee(o.x0, o.y0, x, y, e.hauteur) }
                        Outil.GOMMER -> { val reste = e.planches.filter { it.tourne || it.distance(x, y, e.hauteur) > .045f }; if (reste.size != e.planches.size) e.decorer(reste) else if (!c.previousPressed && e.planches.any { it.tourne } && kotlin.math.hypot(x - .5f, (y - .5f) * e.hauteur) < .42f) e.decorer(e.planches.filter { !it.tourne }) }
                    }
                    c.consume()
                }
            } finally { for (j in places.indices) MoteurSable.doigt(j, false, 0f, 0f) }
        }
    }) {
        tic
        e.hauteur = size.height / size.width
        MoteurSable.boite(e.hauteur)
        nb.fill(0); var nv = 0; val quantite = 100 + (e.valeurs[ReglageSable.NOMBRE.ordinal] * 1300).toInt()
        for (i in 0 until MoteurSable.GRAINS) {
            val x = v[3 * i]; if (x < 0) continue
            val c = (i * COULEURS.size / quantite).coerceAtMost(COULEURS.size - 1); val o = nb[c]
            lots[c][o] = x * size.width; lots[c][o + 1] = v[3 * i + 1] * size.height; nb[c] = o + 2
            if (v[3 * i + 2] > .15f) { vifs[nv++] = x * size.width; vifs[nv++] = v[3 * i + 1] * size.height }
        }
        val d = .0225f * size.width
        if (e.couler) drawLine(Fond, Offset(size.width * .45f, size.height), Offset(size.width * .55f, size.height), 6.dp.toPx(), StrokeCap.Round)
        val angle = MoteurSable.angle()
        for (p in e.planches) planche(p, angle, 1f)
        trait?.let { planche(it, 0f, .6f) }
        drawIntoCanvas { t ->
            for (c in COULEURS.indices) { pinceau.color = COULEURS[c].toArgb(); pinceau.strokeWidth = d; t.nativeCanvas.drawPoints(lots[c], 0, nb[c], pinceau) }
            pinceau.color = 0x55FFFFFF; pinceau.strokeWidth = d * 2.1f; t.nativeCanvas.drawPoints(vifs, 0, nv, pinceau)
            pinceau.color = 0xFFFFFFFF.toInt(); pinceau.strokeWidth = d; t.nativeCanvas.drawPoints(vifs, 0, nv, pinceau)
        }
    }
}

/** Du bleu (grave) au vert vif (aigu), pour lire la mélodie du décor. */
private fun DrawScope.planche(p: Planche, angle: Float, alpha: Float) {
    var a = Offset(p.x0 * size.width, p.y0 * size.height); var b = Offset(p.x1 * size.width, p.y1 * size.height)
    if (p.tourne) { val c = kotlin.math.cos(angle); val s = kotlin.math.sin(angle); fun t(o: Offset): Offset { val d = o - center; return center + Offset(d.x * c - d.y * s, d.x * s + d.y * c) }; a = t(a); b = t(b) }
    drawLine(androidx.compose.ui.graphics.lerp(Color(0xFF7FA6E8), Luciole, (p.ton + 1) / 2), a, b, .014f * size.width, StrokeCap.Round, alpha = alpha)
}

private fun DrawScope.icVerser(c: Color) { val w = size.width; val h = size.height; for ((x, y) in listOf(.5f to .08f, .42f to .32f, .58f to .4f, .5f to .62f)) drawCircle(c, h * .08f, Offset(w * x, h * y)); drawArc(c, 180f, 180f, false, Offset(w * .15f, h * .72f), Size(w * .7f, h * .5f), style = Stroke(1.8.dp.toPx(), cap = StrokeCap.Round)) }
private fun DrawScope.icCouler(c: Color) { val w = size.width; val h = size.height; val s = Stroke(1.8.dp.toPx(), cap = StrokeCap.Round); drawPath(androidx.compose.ui.graphics.Path().apply { moveTo(w * .28f, 0f); lineTo(w * .72f, 0f); lineTo(w * .28f, h); lineTo(w * .72f, h); close() }, c, style = s) }
private fun DrawScope.icIncliner(c: Color) { val w = size.width; val h = size.height; rotate(-22f) { drawRoundRect(c, Offset(w * .33f, h * .02f), Size(w * .34f, h * .96f), androidx.compose.ui.geometry.CornerRadius(h * .14f), style = Stroke(1.8.dp.toPx())) } }
private fun DrawScope.rotate(a: Float, f: DrawScope.() -> Unit) { drawContext.canvas.save(); drawContext.transform.rotate(a, center); f(); drawContext.canvas.restore() }
private fun DrawScope.icCloche(c: Color) { val w = size.width; val h = size.height; drawPath(androidx.compose.ui.graphics.Path().apply { moveTo(w * .24f, h * .78f); quadraticTo(w * .34f, h * .7f, w * .35f, h * .4f); quadraticTo(w * .37f, h * .05f, w * .5f, h * .05f); quadraticTo(w * .63f, h * .05f, w * .65f, h * .4f); quadraticTo(w * .66f, h * .7f, w * .76f, h * .78f); close() }, c, style = Stroke(1.8.dp.toPx())); drawCircle(c, h * .09f, Offset(w * .5f, h * .93f)) }

private fun DrawScope.icOutil(o: Outil, c: Color) {
    val w = size.width; val h = size.height; val e = 1.8.dp.toPx()
    when (o) {
        Outil.REMUER -> { drawCircle(c, h * .2f, Offset(w * .5f, h * .5f), style = Stroke(e)); for (k in 0..5) { val a = k * 1.0472f; drawCircle(c, h * .07f, Offset(w * .5f + h * .42f * kotlin.math.cos(a), h * .5f + h * .42f * kotlin.math.sin(a))) } }
        Outil.TRACER -> { drawLine(c, Offset(w * .15f, h * .85f), Offset(w * .85f, h * .3f), e * 1.4f, StrokeCap.Round); drawCircle(c, h * .13f, Offset(w * .85f, h * .3f)) }
        Outil.GOMMER -> { drawLine(c, Offset(w * .1f, h * .9f), Offset(w * .9f, h * .9f), e, StrokeCap.Round); rotate(-30f) { drawRoundRect(c, Offset(w * .3f, h * .18f), Size(w * .44f, h * .42f), androidx.compose.ui.geometry.CornerRadius(h * .1f), style = Stroke(e)) } }
    }
}
private fun DrawScope.icDecor(d: Decor, c: Color) {
    val w = size.width; val h = size.height; val e = 1.8.dp.toPx(); fun l(x: Float, y: Float, u: Float, v: Float) = drawLine(c, Offset(w * x, h * y), Offset(w * u, h * v), e, StrokeCap.Round)
    when (d) {
        Decor.SABLIER -> { l(.2f, 0f, .45f, .5f); l(.8f, 0f, .55f, .5f); l(.45f, .5f, .2f, 1f); l(.55f, .5f, .8f, 1f) }
        Decor.MARCHES -> { l(.15f, .05f, .65f, .2f); l(.85f, .4f, .35f, .55f); l(.15f, .75f, .65f, .9f) }
        Decor.TAMIS -> for (y in 0..2) for (x in 0..(3 - y % 2)) drawCircle(c, h * .08f, Offset(w * (.2f + .2f * x + .1f * (y % 2)), h * (.15f + .35f * y)))
        Decor.MOULIN -> for (k in 0..4) { val a = k * 1.25664f - 1.57f; drawLine(c, Offset(w * .5f + h * .1f * kotlin.math.cos(a), h * .5f + h * .1f * kotlin.math.sin(a)), Offset(w * .5f + h * .5f * kotlin.math.cos(a), h * .5f + h * .5f * kotlin.math.sin(a)), e, StrokeCap.Round) }
    }
}
private fun DrawScope.icVide(c: Color) = drawRoundRect(c, Offset(size.width * .22f, size.height * .06f), Size(size.width * .56f, size.height * .88f), androidx.compose.ui.geometry.CornerRadius(size.height * .15f), style = Stroke(1.8.dp.toPx()))
