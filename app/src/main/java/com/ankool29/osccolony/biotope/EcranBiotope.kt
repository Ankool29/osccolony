package com.ankool29.osccolony.biotope

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.ankool29.osccolony.VueRec
import com.ankool29.osccolony.ui.*
import kotlin.math.cos
import kotlin.math.sin

/** Ce que fait le doigt dans l'étang ; les valeurs positives posent l'espèce de ce numéro. */
private const val NOURRIR = -1
private const val RETIRER = -2

class EtatBiotope {
    val valeurs = mutableStateListOf<Float>().apply { addAll(ReglageBiotope.entries.map { it.depart }) }
    var onglet by mutableStateOf(GroupeBiotope.CREATURES)
    var joue by mutableStateOf(true)
    var fige by mutableStateOf(false)
    var outil by mutableIntStateOf(NOURRIR)
    var sonPret by mutableStateOf(true)
    var annonce by mutableStateOf<String?>(null)
    val vue = FloatArray(MoteurBiotope.VUE)
    var tic by mutableLongStateOf(0L)
    fun regler(r: ReglageBiotope, x: Float) { valeurs[r.ordinal] = x.coerceIn(0f, 1f); MoteurBiotope.param(r.ordinal, valeurs[r.ordinal]) }
}

private val EAU = Color(0xFF1C5553)
private val EAU_CLAIRE = Color(0xFF2B6F69)
private val NUIT = Color(0xFF0E2B30)
private val TEINTES = Espece.entries.map { Color(it.couleur) }

@Composable
fun EcranBiotope(e: EtatBiotope, rec: VueRec, retour: () -> Unit, versSable: () -> Unit) {
    LaunchedEffect(Unit) { while (true) withFrameNanos { MoteurBiotope.vue(e.vue); e.tic = it } }
    Column(Modifier.fillMaxSize().background(Fond).safeDrawingPadding().padding(horizontal = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.fillMaxWidth().padding(top = 2.dp).height(42.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Accueil(retour)
            Petit("Vers Sable", false, Modifier.weight(1f), "Vers Sable", action = versSable)
            BoutonRec(rec)
        }
        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.BottomCenter) {
            Etang(e, Modifier.fillMaxSize())
            Annonce(if (!e.sonPret) "Le son n'a pas démarré. Ferme puis relance l'app." else e.annonce, rec, { e.annonce = it })
        }
        Partition(e, Modifier.fillMaxWidth().height(58.dp))
        Row(Modifier.fillMaxWidth().height(50.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Bouton(if (e.joue) "Pause" else "Jouer", !e.joue, Modifier.weight(1f), { icJouer(it, e.joue) }) { e.joue = !e.joue; MoteurBiotope.jouer(e.joue) }
            Bouton("Figer", e.fige, Modifier.weight(1f), { icFiger(it) }) { e.fige = !e.fige; MoteurBiotope.geler(e.fige); if (e.fige) e.annonce = "Le rythme reste tel quel, plus rien ne naît ni ne meurt." }
            Bouton("Orage", false, Modifier.weight(1f), { icOrage(it) }) { MoteurBiotope.orage() }
            Bouton("Renaître", false, Modifier.weight(1f), { icRenaitre(it) }) { MoteurBiotope.renaitre() }
        }
        Onglets(GroupeBiotope.entries.map { it.nom }, e.onglet.ordinal) { e.onglet = GroupeBiotope.entries[it] }
        if (e.onglet == GroupeBiotope.CREATURES) Row(Modifier.fillMaxWidth().padding(bottom = 8.dp).height(62.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Bouton("Nourrir", e.outil == NOURRIR, Modifier.weight(1f), { icNourrir(it) }, 11) { e.outil = NOURRIR; e.annonce = "Garde le doigt posé : elles viennent manger." }
            Espece.entries.forEach { s -> Bouton(s.nom, e.outil == s.ordinal, Modifier.weight(1f), { c -> val actif = e.outil == s.ordinal; translate(size.width / 2, size.height / 2) { corps(s.ordinal, size.height * .42f, 0f, if (s == Espece.RODEUR) 0f else -.6f, if (actif) c else TEINTES[s.ordinal], if (actif) Abricot else Creux) } }, 11) { e.outil = s.ordinal; e.annonce = "Touche l'étang pour y poser un ${s.nom.lowercase()}." } }
            Bouton("Retirer", e.outil == RETIRER, Modifier.weight(1f), { icRetirer(it) }, 11) { e.outil = RETIRER; e.annonce = "Touche une créature pour la retirer." }
        }
        else Row(Modifier.fillMaxWidth().padding(bottom = 8.dp).height(62.dp)) {
            e.onglet.reglages.forEach { r -> key(r) { Rotatif(r.nom, e.valeurs[r.ordinal], r.depart, false, r::lire, Modifier.weight(1f)) { e.regler(r, it) } } }
        }
    }
}

/** Une créature qui vient de disparaître : elle se défait en bulles. */
private class Bulles(val x: Float, val y: Float, val espece: Int, val debut: Long)

@Composable
private fun Etang(e: EtatBiotope, m: Modifier) {
    val avant = remember { FloatArray(MoteurBiotope.VUE) { -1f } }
    val bulles = remember { ArrayList<Bulles>() }
    var doigt by remember { mutableStateOf<Offset?>(null) }
    Canvas(m.clip(RoundedCornerShape(18.dp)).background(EAU).semantics { contentDescription = "Étang" }.pointerInput(Unit) {
        awaitPointerEventScope {
            var suivi: PointerId? = null
            try {
                while (true) for (c in awaitPointerEvent().changes) {
                    val x = (c.position.x / size.width).coerceIn(0f, 1f); val y = (c.position.y / size.height).coerceIn(0f, 1f)
                    if (c.pressed && !c.previousPressed) when (e.outil) {
                        NOURRIR -> if (suivi == null) suivi = c.id
                        RETIRER -> MoteurBiotope.retirer(x, y)
                        else -> if ((0 until MoteurBiotope.MAX).all { e.vue[it * MoteurBiotope.CHAMPS] >= 0 }) e.annonce = "L'étang est plein : retire une créature." else MoteurBiotope.poser(e.outil, x, y)
                    }
                    if (c.id == suivi) { if (c.pressed) { doigt = c.position; MoteurBiotope.nourrir(true, x, y) } else { suivi = null; doigt = null; MoteurBiotope.nourrir(false, x, y) } }
                    c.consume()
                }
            } finally { doigt = null; MoteurBiotope.nourrir(false, 0f, 0f) }
        }
    }) {
        val t = e.tic; val v = e.vue; val n = MoteurBiotope.CHAMPS
        val w = size.width; val h = size.height; val u = minOf(w, h * .8f)
        MoteurBiotope.boite(h / w)
        // fonds plus clairs, comme des hauts-fonds
        drawCircle(EAU_CLAIRE, u * .42f, Offset(w * .22f, h * .24f), alpha = .55f); drawCircle(EAU_CLAIRE, u * .55f, Offset(w * .84f, h * .78f), alpha = .45f)
        doigt?.let { p -> val s = t / 1e9f; for (k in 0..11) { val a = k * 2.4f + s * .8f; val r = u * (.02f + .055f * ((k * .618f + s * .25f) % 1f)); drawCircle(Color(0xFFFFE9B0), u * .008f, p + Offset(cos(a) * r, sin(a) * r)) } }
        for (i in 0 until MoteurBiotope.MAX) {
            val o = i * n
            val parti = avant[o] >= 0 && (v[o] != avant[o] || kotlin.math.abs(v[o + 1] - avant[o + 1]) + kotlin.math.abs(v[o + 2] - avant[o + 2]) > .15f)
            if (parti) bulles.add(Bulles(avant[o + 1], avant[o + 2], avant[o].toInt(), t))
        }
        v.copyInto(avant)
        bulles.removeAll { t - it.debut > 900_000_000L }
        for (b in bulles) { val q = (t - b.debut) / 9e8f; for (k in 0..6) { val a = k * .8976f; val r = u * (.02f + .07f * q); drawCircle(TEINTES[b.espece], u * .013f * (1 - q), Offset(b.x * w + cos(a) * r, b.y * h + sin(a) * r - u * .06f * q)) } }
        val pas = v[MoteurBiotope.MAX * n].toInt()
        for (i in 0 until MoteurBiotope.MAX) {
            val o = i * n; val s = v[o].toInt(); if (v[o] < 0 || s > 4) continue
            val eclat = v[o + 6]; val c = TEINTES[s]
            val r = u * TAILLES[s] * (.72f + .28f * (v[o + 5] / 1.6f).coerceIn(0f, 1.2f)) * (1 + .22f * eclat)
            val p = Offset(v[o + 1] * w, v[o + 2] * h)
            // l'onde du coup, puis ses 16 pas en collier : pleins là où elle frappe
            if (eclat > .03f) drawCircle(c, r * (1.7f + 2.2f * (1 - eclat)), p, alpha = eclat * .8f, style = Stroke(2.dp.toPx() * (.5f + eclat)))
            val motif = v[o + 4].toInt()
            val rc = r * 1.35f + 5.dp.toPx()
            for (k in 0 until 16) { val a = k * .3926991f - 1.5707963f; val q = p + Offset(cos(a) * rc, sin(a) * rc); val plein = motif shr k and 1 == 1; if (plein) drawCircle(if (k == pas) Color.White else c, (if (k == pas) 3.4f else 2.3f).dp.toPx(), q) else if (k == pas) drawCircle(c, 1.3.dp.toPx(), q, alpha = .8f) }
            translate(p.x, p.y) { corps(s, r, eclat, v[o + 3], lerp(c, Color.White, eclat * .5f), NUIT) }
        }
        val eclair = v[MoteurBiotope.MAX * n + 2]
        if (eclair > .02f) drawRect(Color.White, alpha = (eclair * .7f).coerceAtMost(.7f))
    }
}

private val TAILLES = floatArrayOf(.052f, .040f, .024f, .032f, .040f)

/** Le corps d'une espèce, centré sur l'origine, tourné vers [cap]. */
private fun DrawScope.corps(espece: Int, r: Float, eclat: Float, cap: Float, c: Color, oeil: Color) {
    val dx = cos(cap); val dy = sin(cap)
    fun p(a: Float, b: Float) = Offset(r * (a * dx - b * dy), r * (a * dy + b * dx))
    val trait = r * .16f
    when (espece) {
        0 -> { drawCircle(c, r, Offset.Zero); drawCircle(oeil, r * (.62f + .2f * eclat), Offset.Zero, alpha = .35f, style = Stroke(trait)); for (s in listOf(-.36f, .36f)) drawCircle(oeil, r * .13f, p(.5f, s)) }
        1 -> { // deux valves, ouvertes quand elle claque
            val a = Math.toDegrees(cap.toDouble()).toFloat(); val g = 8f + 34f * eclat
            drawArc(c, a + g, 180f - g, true, Offset(-r, -r), Size(2 * r, 2 * r)); drawArc(c, a + 180f, 180f - g, true, Offset(-r, -r), Size(2 * r, 2 * r))
            for (s in listOf(-.52f, .52f)) drawCircle(oeil, r * .14f, p(.05f, s))
        }
        2 -> { // petit corps et antennes
            for (s in listOf(-1f, 1f)) { drawLine(c, p(.6f, .3f * s), p(1.7f, (.8f + .5f * eclat) * s), trait, StrokeCap.Round); drawLine(c, p(-.2f, .5f * s), p(-.9f, 1.25f * s), trait, StrokeCap.Round) }
            drawCircle(c, r * .8f, Offset.Zero); drawCircle(c, r * .55f, p(-.8f, 0f)); drawCircle(oeil, r * .18f, p(.35f, 0f))
        }
        3 -> { // un bec qui pique
            val l = 1.5f + .7f * eclat
            drawPath(Path().apply { p(l, 0f).let { moveTo(it.x, it.y) }; p(-.6f, .95f).let { lineTo(it.x, it.y) }; p(-.25f, 0f).let { lineTo(it.x, it.y) }; p(-.6f, -.95f).let { lineTo(it.x, it.y) }; close() }, c)
            drawCircle(oeil, r * .15f, p(.35f, 0f))
        }
        else -> { // long, il ondule
            var q = p(.6f, 0f)
            for (k in 1..7) { val z = p(.6f - .42f * k, .32f * sin(k * 1.1f + eclat * 5f)); drawLine(c, q, z, r * (1.0f - .12f * k), StrokeCap.Round); q = z }
            drawCircle(c, r * .62f, p(.6f, 0f)); for (s in listOf(-.3f, .3f)) drawCircle(oeil, r * .12f, p(.85f, s))
        }
    }
}

/** Le rythme que chantent toutes les créatures : une ligne par espèce, 16 pas. */
@Composable
private fun Partition(e: EtatBiotope, m: Modifier) = Canvas(m.clip(RoundedCornerShape(12.dp)).background(NUIT).semantics { contentDescription = "Partition" }) {
    e.tic
    val v = e.vue; val n = MoteurBiotope.CHAMPS; val b = 7.dp.toPx(); val lx = (size.width - 2 * b) / 16; val ly = (size.height - 2 * b) / 5; val pas = v[MoteurBiotope.MAX * n].toInt()
    for (k in 0 until 16) {
        if (k == pas) drawRoundRect(EAU_CLAIRE, Offset(b + k * lx, b * .5f), Size(lx, size.height - b), CornerRadius(5.dp.toPx()))
        for (s in 0 until 5) {
            var nb = 0
            for (i in 0 until MoteurBiotope.MAX) if (v[i * n].toInt() == s && v[i * n] >= 0 && v[i * n + 4].toInt() shr k and 1 == 1) nb++
            val c = Offset(b + (k + .5f) * lx, b + (s + .5f) * ly)
            if (nb == 0) drawCircle(EAU_CLAIRE, (if (k % 4 == 0) 1.8f else 1.1f).dp.toPx(), c)
            else drawRoundRect(if (k == pas && e.joue) Color.White else TEINTES[s], c - Offset(lx * .36f, ly * .36f), Size(lx * .72f, ly * .72f), CornerRadius(ly * .3f), alpha = if (nb == 1) .85f else 1f)
        }
    }
}

private fun DrawScope.icJouer(c: Color, joue: Boolean) { val w = size.width; val h = size.height; if (joue) for (x in listOf(.36f, .56f)) drawRoundRect(c, Offset(w * x, h * .08f), Size(w * .1f, h * .84f), CornerRadius(w * .03f)) else drawPath(Path().apply { moveTo(w * .34f, h * .04f); lineTo(w * .74f, h * .5f); lineTo(w * .34f, h * .96f); close() }, c) }
private fun DrawScope.icFiger(c: Color) { val r = size.height * .48f; for (k in 0..2) { val a = k * 1.0472f + .5236f; val d = Offset(cos(a) * r, sin(a) * r); drawLine(c, center - d, center + d, 1.8.dp.toPx(), StrokeCap.Round); for (s in listOf(-1f, 1f)) drawCircle(c, 1.7.dp.toPx(), center + d * s) } }
private fun DrawScope.icOrage(c: Color) { val w = size.width; val h = size.height; drawPath(Path().apply { moveTo(w * .58f, 0f); lineTo(w * .32f, h * .56f); lineTo(w * .5f, h * .56f); lineTo(w * .42f, h); lineTo(w * .7f, h * .38f); lineTo(w * .52f, h * .38f); close() }, c) }
private fun DrawScope.icRenaitre(c: Color) { val w = size.width; val h = size.height; val s = Stroke(1.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round); drawPath(Path().apply { moveTo(w * .5f, h); lineTo(w * .5f, h * .42f); moveTo(w * .5f, h * .55f); quadraticTo(w * .18f, h * .55f, w * .2f, h * .1f); quadraticTo(w * .48f, h * .12f, w * .5f, h * .55f); moveTo(w * .5f, h * .7f); quadraticTo(w * .78f, h * .7f, w * .8f, h * .32f); quadraticTo(w * .54f, h * .32f, w * .5f, h * .7f) }, c, style = s) }
private fun DrawScope.icNourrir(c: Color) { val w = size.width; val h = size.height; for ((x, y) in listOf(.3f to .3f, .5f to .12f, .7f to .34f, .4f to .62f, .62f to .72f, .5f to .42f)) drawCircle(c, h * .1f, Offset(w * x, h * y)) }
private fun DrawScope.icRetirer(c: Color) { val e = 1.8.dp.toPx(); val r = size.height * .32f; drawLine(c, center + Offset(-r, -r), center + Offset(r, r), e, StrokeCap.Round); drawLine(c, center + Offset(r, -r), center + Offset(-r, r), e, StrokeCap.Round) }
