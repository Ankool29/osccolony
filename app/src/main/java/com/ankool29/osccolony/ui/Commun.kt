package com.ankool29.osccolony.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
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
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ankool29.osccolony.VueRec
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.delay

// Pièces communes à tous les instruments

/** Petite maison : retour à l'accueil. */
@Composable
fun Accueil(retour: () -> Unit) = Box(Modifier.size(42.dp).clip(RoundedCornerShape(10.dp)).background(Creux).clickable(onClick = retour).semantics { contentDescription = "Accueil" }, contentAlignment = Alignment.Center) {
    Canvas(Modifier.size(20.dp)) {
        val w = size.width; val h = size.height; val s = Stroke(1.9.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        drawPath(Path().apply { moveTo(w * .04f, h * .5f); lineTo(w * .5f, h * .08f); lineTo(w * .96f, h * .5f) }, Encre, style = s)
        drawPath(Path().apply { moveTo(w * .18f, h * .42f); lineTo(w * .18f, h * .94f); lineTo(w * .82f, h * .94f); lineTo(w * .82f, h * .42f) }, Encre, style = s)
    }
}

@Composable
fun BoutonRec(rec: VueRec) = Row(Modifier.width(124.dp).fillMaxHeight().clip(RoundedCornerShape(10.dp)).background(if (rec.enCours) Rouge else Creux).clickable { rec.basculer() }.semantics { contentDescription = "Enregistrer" }, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)) {
    Canvas(Modifier.size(13.dp)) { if (rec.enCours) drawRect(Encre) else drawCircle(Rouge) }
    Text(if (rec.enCours) "%d:%02d".format(rec.secondes / 60, rec.secondes % 60) else "Enregistrer", color = Encre, fontSize = 14.sp, maxLines = 1)
}

/** Message posé quelques secondes sur l'instrument. */
@Composable
fun BoxScope.Annonce(texte: String?, rec: VueRec, dire: (String?) -> Unit) {
    LaunchedEffect(rec.message) { if (rec.message != null) dire(rec.message) }
    LaunchedEffect(texte) { if (texte != null) { delay(if (rec.peutEnvoyer && texte == rec.message) 12000 else 5000); dire(null) } }
    if (texte != null) Row(Modifier.align(Alignment.BottomCenter).padding(10.dp).clip(RoundedCornerShape(12.dp)).background(Fond.copy(alpha = .92f)).padding(start = 14.dp, end = 8.dp).heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(texte, color = Encre, fontSize = 13.sp, lineHeight = 17.sp, maxLines = 3, modifier = Modifier.weight(1f, fill = false).padding(vertical = 8.dp))
        if (rec.peutEnvoyer && texte == rec.message) Box(Modifier.height(36.dp)) { Petit("Envoyer", true, Modifier.width(84.dp), "Envoyer le WAV") { rec.envoyer() } }
    }
}

@Composable
fun Onglets(noms: List<String>, choisi: Int, choisir: (Int) -> Unit) = Row(Modifier.fillMaxWidth().height(36.dp).clip(RoundedCornerShape(10.dp)).background(Creux).padding(3.dp)) {
    noms.forEachIndexed { i, n ->
        Box(Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(8.dp)).background(if (i == choisi) Encre else Creux).clickable { choisir(i) }, contentAlignment = Alignment.Center) { Text(n, color = if (i == choisi) Fond else Doux, fontSize = 14.sp, maxLines = 1) }
    }
}

@Composable
fun Bouton(t: String, actif: Boolean, m: Modifier, icone: DrawScope.(Color) -> Unit, police: Int = 12, action: () -> Unit) {
    val c = if (actif) Fond else Encre
    Column(m.fillMaxHeight().clip(RoundedCornerShape(10.dp)).background(if (actif) Abricot else Creux).clickable(onClick = action), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Canvas(Modifier.size(26.dp, 18.dp)) { icone(c) }
        Text(t, color = c, fontSize = police.sp, maxLines = 1, softWrap = false, letterSpacing = 0.sp)
    }
}

/** Glisser vers le haut ou le bas pour régler, toucher deux fois pour revenir au départ. */
@Composable
fun Rotatif(nom: String, v: Float, depart: Float, milieu: Boolean, lire: (Float) -> String, m: Modifier, debut: () -> Unit = {}, regler: (Float) -> Unit) {
    var tourne by remember { mutableStateOf(false) }
    val valeur by rememberUpdatedState(v)
    val action by rememberUpdatedState(regler)
    Column(m.semantics { contentDescription = nom }
        .pointerInput(nom) { detectTapGestures(onDoubleTap = { debut(); action(depart) }) }
        .pointerInput(nom) { detectVerticalDragGestures({ debut(); tourne = true }, { tourne = false }, { tourne = false }) { c, d -> c.consume(); action((valeur - d / 190.dp.toPx()).coerceIn(0f, 1f)) } }, horizontalAlignment = Alignment.CenterHorizontally) {
        Canvas(Modifier.size(44.dp)) {
            val b = 4.dp.toPx(); val o = Offset(b, b); val t = Size(size.width - 2 * b, size.height - 2 * b)
            drawCircle(Creux, size.minDimension / 2 - b * 1.9f)
            drawArc(Creux, 135f, 270f, false, o, t, style = Stroke(b, cap = StrokeCap.Round))
            if (milieu || v > .004f) drawArc(if (milieu && v > .52f) Luciole else Abricot, if (milieu) 270f else 135f, 270f * (if (milieu) v - .5f else v), false, o, t, style = Stroke(b, cap = StrokeCap.Round))
            val a = Math.toRadians(135.0 + 270 * v); val ray = size.minDimension / 2 - b * 2.6f
            drawLine(Encre, center + Offset((cos(a) * ray * .45f).toFloat(), (sin(a) * ray * .45f).toFloat()), center + Offset((cos(a) * ray).toFloat(), (sin(a) * ray).toFloat()), 2.4.dp.toPx(), StrokeCap.Round)
        }
        Text(if (tourne) lire(v) else nom, color = if (tourne) Encre else Doux, fontSize = 12.sp, maxLines = 1, softWrap = false)
    }
}
