package com.ankool29.osccolony.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ankool29.osccolony.Moteur
import com.ankool29.osccolony.VueRec
import com.ankool29.osccolony.modele.Boite
import com.ankool29.osccolony.modele.Comportement
import com.ankool29.osccolony.modele.Groupe
import com.ankool29.osccolony.modele.Reglage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.random.Random

val Fond = Color(0xFF1B1228)
val Creux = Color(0xFF2A1D3B)
val Encre = Color(0xFFF3E3D3)
val Doux = Color(0xFFB9A3BF)
val Abricot = Color(0xFFF2A265)
val Luciole = Color(0xFFD8F26E)
val Rouge = Color(0xFFE0465A)

class Etat {
    val valeurs = mutableStateListOf<Float>().apply { addAll(Reglage.entries.map { it.depart }) }
    var geste by mutableIntStateOf(1)
    var octave by mutableIntStateOf(3)
    var onglet by mutableStateOf(Groupe.COLONIE)
    /** Passage en cours vers un comportement ; toucher un bouton rotatif l'interrompt. */
    var passage: Job? = null
    var photo by mutableStateOf<EtatPhoto?>(null)
    var nomSon by mutableStateOf<String?>(null)
    /** Petite annonce posée sur la membrane quelques secondes. */
    var annonce by mutableStateOf<String?>(null)
    /** Pédale du clavier MIDI, qui tient les notes sans changer le bouton. */
    var pedale = false
    fun majTenue() = Moteur.tenir(tenir || pedale)
    var tenir by mutableStateOf(false)
    var sonPret by mutableStateOf(true)
    fun regler(r: Reglage, x: Float) { valeurs[r.ordinal] = x.coerceIn(0f, 1f); Moteur.param(r.ordinal, valeurs[r.ordinal]) }
}

@Composable
fun Instrument(e: Etat, boite: Boite, rec: VueRec, versSable: () -> Unit, retour: () -> Unit) {
    val portee = rememberCoroutineScope()
    var sons by remember { mutableStateOf(false) }
    if (sons) FenetreSons(e, boite) { sons = false }
    fun sculpter(f: (Int) -> FloatArray) { portee.launch(Dispatchers.Default) { Moteur.sculpter(f(Moteur.COTE * Moteur.COTE)) } }
    Column(Modifier.fillMaxSize().background(Fond).safeDrawingPadding().padding(horizontal = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.fillMaxWidth().height(42.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Accueil(retour)
            Row(Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(10.dp)).background(Creux).clickable { sons = true }.padding(horizontal = 12.dp).semantics { contentDescription = "Sons" }, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Canvas(Modifier.size(18.dp, 14.dp)) { for (k in 0..2) { val y = size.height * (.1f + .4f * k); drawCircle(Abricot, 1.6.dp.toPx(), Offset(1.6.dp.toPx(), y)); drawLine(Encre, Offset(size.width * .32f, y), Offset(size.width, y), 1.8.dp.toPx(), StrokeCap.Round) } }
                Text(e.nomSon ?: "Sons", color = Encre, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
            }
            BoutonRec(rec)
        }
        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            VueMembrane(e, Modifier.aspectRatio(1f))
            Annonce(if (!e.sonPret) "Le son n'a pas démarré. Ferme puis relance l'app." else e.annonce, rec, { e.annonce = it })
        }
        Row(Modifier.fillMaxWidth().height(50.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Bouton("Pousser", Icone.POUSSER, e.geste == 1, Modifier.weight(1f)) { e.geste = 1 }
            Bouton("Creuser", Icone.CREUSER, e.geste == 2, Modifier.weight(1f)) { e.geste = 2 }
            Bouton("Bomber", Icone.BOMBER, e.geste == 3, Modifier.weight(1f)) { e.geste = 3 }
            Bouton("Aplanir", Icone.APLANIR, false, Modifier.weight(1f)) { sculpter { FloatArray(it) } }
            Bouton("Hasard", Icone.HASARD, false, Modifier.weight(1f)) { sculpter { n -> FloatArray(n).also { Moteur.hasard(it, Random.nextInt()) } } }
            Bouton("Photo", Icone.PHOTO, e.photo != null, Modifier.weight(1f)) { e.photo = if (e.photo == null) EtatPhoto(FloatArray(Moteur.COTE * Moteur.COTE).also(Moteur::lireRepos)) else null }
        }
        val photo = e.photo
        if (photo != null) PanneauPhoto(e, photo, Modifier.fillMaxWidth().height(186.dp)) else {
        Onglets(Groupe.entries.map { it.nom }, e.onglet.ordinal) { e.onglet = Groupe.entries[it] }
        Row(Modifier.fillMaxWidth()) { e.onglet.reglages.forEach { r -> key(r) { Rotatif(r.nom, e.valeurs[r.ordinal], r.depart, r == Reglage.ATTIRANCE, r::lire, Modifier.weight(1f), { e.passage?.cancel() }) { e.regler(r, it) } } }
            if (e.onglet == Groupe.ECHANGE) Comportement.entries.forEach { c -> BoutonComportement(c, e, Modifier.weight(1f)) }
        }
        }
        Row(Modifier.fillMaxWidth().height(40.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Petit("−", false, Modifier.width(42.dp), "Octave en dessous") { changerOctave(e, -1) }
            Text("Octave ${e.octave}", color = Encre, fontSize = 14.sp, maxLines = 1, textAlign = TextAlign.Center, modifier = Modifier.width(74.dp))
            Petit("+", false, Modifier.width(42.dp), "Octave au-dessus") { changerOctave(e, 1) }
            Spacer(Modifier.weight(1f))
            Petit("Vers Sable", false, Modifier.width(92.dp), "Vers Sable") { versSable() }
            Petit("Tenir", e.tenir, Modifier.width(66.dp), "Tenir les notes") { e.tenir = !e.tenir; e.majTenue() }
        }
        Clavier(e.octave, Modifier.fillMaxWidth().height(150.dp).padding(bottom = 6.dp)) { n, on -> Moteur.jouer(n, on) }
    }
}

private fun changerOctave(e: Etat, d: Int) { e.octave = (e.octave + d).coerceIn(0, 7) }

@Composable
internal fun Petit(t: String, actif: Boolean, m: Modifier, description: String, fond: Color = Creux, possible: Boolean = true, action: () -> Unit) =
    Box(m.fillMaxHeight().clip(RoundedCornerShape(10.dp)).background(if (actif) Luciole else fond).clickable(possible, onClick = action).semantics { contentDescription = description }, contentAlignment = Alignment.Center) {
        Text(t, color = (if (actif) Fond else Encre).copy(alpha = if (possible) 1f else .4f), fontSize = 14.sp, maxLines = 1, softWrap = false)
    }

private enum class Icone { POUSSER, CREUSER, BOMBER, APLANIR, HASARD, PHOTO }

@Composable
private fun Bouton(t: String, i: Icone, actif: Boolean, m: Modifier, action: () -> Unit) = Bouton(t, actif, m, { icone(i, it) }, action = action)

private fun DrawScope.icone(i: Icone, c: Color) {
    val w = size.width; val h = size.height; val s = Stroke(1.8.dp.toPx(), cap = StrokeCap.Round)
    fun vague(creux: Float) = Path().apply { moveTo(0f, h * .6f); cubicTo(w * .3f, h * .6f, w * .32f, h * (.6f + creux), w * .5f, h * (.6f + creux)); cubicTo(w * .68f, h * (.6f + creux), w * .7f, h * .6f, w, h * .6f) }
    when (i) {
        Icone.POUSSER -> { for (k in 0..2) drawArc(c, 200f, 140f, false, Offset(w * (.32f - .16f * k), h * (.55f - .17f * k)), Size(w * (.36f + .32f * k), h * (.5f + .34f * k)), style = s) }
        Icone.PHOTO -> { drawRoundRect(c, Offset(w * .08f, h * .22f), Size(w * .84f, h * .72f), androidx.compose.ui.geometry.CornerRadius(h * .16f), style = s); drawCircle(c, h * .2f, Offset(w * .5f, h * .58f), style = s); drawLine(c, Offset(w * .38f, h * .08f), Offset(w * .62f, h * .08f), s.width, StrokeCap.Round) }
        Icone.CREUSER -> drawPath(vague(.38f), c, style = s)
        Icone.BOMBER -> drawPath(vague(-.5f), c, style = s)
        Icone.APLANIR -> { drawLine(c, Offset(0f, h * .6f), Offset(w, h * .6f), s.width, StrokeCap.Round); drawLine(c, Offset(w * .3f, h * .25f), Offset(w * .7f, h * .25f), s.width * 1.8f, StrokeCap.Round) }
        Icone.HASARD -> { drawRoundRect(c, Offset(w * .5f - h * .45f, h * .05f), Size(h * .9f, h * .9f), androidx.compose.ui.geometry.CornerRadius(h * .2f), style = s); listOf(-.2f to -.2f, .2f to .2f, 0f to 0f).forEach { (x, y) -> drawCircle(c, h * .085f, Offset(w * .5f + h * x, h * (.5f + y))) } }
    }
}

@Composable
private fun BoutonComportement(c: Comportement, e: Etat, m: Modifier) {
    val portee = rememberCoroutineScope()
    Column(m.padding(horizontal = 2.dp).semantics { contentDescription = c.nom }.clip(RoundedCornerShape(10.dp)).background(Creux).clickable {
        e.passage?.cancel()
        e.passage = portee.launch {
            val depart = c.cible.keys.associateWith { e.valeurs[it.ordinal] }
            val t0 = withFrameNanos { it }
            while (true) {
                val x = ((withFrameNanos { it } - t0) / 1.5e9f).coerceAtMost(1f); val s = x * x * (3 - 2 * x)
                c.cible.forEach { (r, v) -> e.regler(r, depart.getValue(r) + s * (v - depart.getValue(r))) }
                if (x >= 1f) break
            }
        }
    }.padding(top = 6.dp, bottom = 4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Canvas(Modifier.size(34.dp)) {
            // les lucioles : regroupées, en nuage, éparpillées
            val points = when (c) {
                Comportement.CALME -> listOf(.42f to .5f, .55f to .42f, .54f to .58f)
                Comportement.ESSAIM -> listOf(.3f to .35f, .5f to .25f, .7f to .4f, .4f to .6f, .62f to .62f, .5f to .45f, .3f to .75f)
                Comportement.PANIQUE -> listOf(.08f to .15f, .5f to .05f, .92f to .2f, .05f to .6f, .95f to .65f, .3f to .95f, .75f to .92f)
            }
            points.forEach { (x, y) -> val p = Offset(x * size.width, y * size.height)
                if (c == Comportement.PANIQUE) drawLine(Abricot, center + (p - center) * .5f, center + (p - center) * .8f, 1.6.dp.toPx(), StrokeCap.Round)
                drawCircle(Luciole, 2.6.dp.toPx(), p) }
        }
        Text(c.nom, color = Encre, fontSize = 12.sp, maxLines = 1, softWrap = false, modifier = Modifier.padding(top = 4.dp))
    }
}
