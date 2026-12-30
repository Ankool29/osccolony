package com.ankool29.osccolony.gosier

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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ankool29.osccolony.VueRec
import com.ankool29.osccolony.ui.*
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.hypot
import kotlin.math.ln
import kotlin.math.sin
import kotlin.random.Random

class EtatGosier {
    val valeurs = mutableStateListOf<Float>().apply { addAll(ReglageGosier.entries.map { it.depart }) }
    var onglet by mutableStateOf(GroupeGosier.BOUCHES)
    var octave by mutableIntStateOf(2)
    var parle by mutableStateOf(false)
    /** La bouche reprend sa forme quand les doigts la quittent : pour articuler. */
    var ressort by mutableStateOf(false)
    var tenir by mutableStateOf(false)
    var pedale = false
    var sonPret by mutableStateOf(true)
    var annonce by mutableStateOf<String?>(null)
    var bouche by mutableStateOf<Bouche?>(null)
    val forme = FloatArray(ANNEAUX) { 1.5f }
    fun regler(r: ReglageGosier, x: Float) { valeurs[r.ordinal] = x.coerceIn(0f, 1f); MoteurGosier.param(r.ordinal, valeurs[r.ordinal]) }
    fun prendre(f: FloatArray) { f.copyInto(forme); MoteurGosier.sculpter(forme) }
    fun majTenue() = MoteurGosier.tenir(tenir || pedale)
}

private val DECOR = Color(0xFF4B1428)
private val PEAU = Color(0xFFF0906B)
private val OMBRE = Color(0xFFD9704F)
private val LEVRE = Color(0xFFC8344A)
private val LANGUE = Color(0xFFE86A80)
private val DEDANS = Color(0xFF2B0914)
private val AIR = Color(0xFFFFE9C9)

@Composable
fun EcranGosier(e: EtatGosier, rec: VueRec, retour: () -> Unit, versSable: () -> Unit) {
    Column(Modifier.fillMaxSize().background(Fond).safeDrawingPadding().padding(horizontal = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.fillMaxWidth().padding(top = 2.dp).height(42.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Accueil(retour)
            Petit("−", false, Modifier.width(40.dp), "Octave en dessous") { e.octave = (e.octave - 1).coerceAtLeast(0) }
            Text("Octave ${e.octave}", color = Encre, fontSize = 14.sp, maxLines = 1, softWrap = false, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
            Petit("+", false, Modifier.width(40.dp), "Octave au-dessus") { e.octave = (e.octave + 1).coerceAtMost(7) }
            BoutonRec(rec)
        }
        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.BottomCenter) {
            Visage(e, Modifier.fillMaxSize())
            Annonce(if (!e.sonPret) "Le son n'a pas démarré. Ferme puis relance l'app." else e.annonce, rec, { e.annonce = it })
        }
        Row(Modifier.fillMaxWidth().height(50.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Bouton("Parler", e.parle, Modifier.weight(1f), { icParler(it) }) { e.parle = !e.parle; MoteurGosier.parler(e.parle); if (e.parle) e.annonce = "Elle parle une langue inventée, avec la bouche que tu lui as faite." }
            Bouton("Ressort", e.ressort, Modifier.weight(1f), { icRessort(it) }) { e.ressort = !e.ressort; if (e.ressort) e.annonce = "La bouche reprend sa forme quand tu la lâches : ferme les lèvres pour dire « ma »." }
            Bouton("Hasard", false, Modifier.weight(1f), { icDe(it) }) {
                val f = FloatArray(ANNEAUX); MoteurGosier.former(FloatArray(REPERES) { exp(ln(.45f) + Random.nextFloat() * (ln(3.1f) - ln(.45f))) }, f); e.bouche = null; e.prendre(f)
            }
            Bouton("Tenir", e.tenir, Modifier.weight(1f), { icTenir(it) }) { e.tenir = !e.tenir; e.majTenue(); if (e.tenir) e.annonce = "Les notes restent. Retouche une touche pour l'arrêter." }
            Bouton("Vers Sable", false, Modifier.weight(1f), { icVersSable(it) }, 11, versSable)
        }
        Onglets(GroupeGosier.entries.map { it.nom }, e.onglet.ordinal) { e.onglet = GroupeGosier.entries[it] }
        if (e.onglet == GroupeGosier.BOUCHES) Row(Modifier.fillMaxWidth().height(58.dp), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            Bouche.entries.forEach { b -> Bouton(b.nom, e.bouche == b, Modifier.weight(1f), { icBouche(b, it) }, 13) { val f = FloatArray(ANNEAUX); MoteurGosier.voyelle(b.ordinal, f); e.prendre(f); e.bouche = b } }
        }
        else Row(Modifier.fillMaxWidth().height(58.dp)) {
            e.onglet.reglages.forEach { r -> key(r) { Rotatif(r.nom, e.valeurs[r.ordinal], r.depart, r == ReglageGosier.TAILLE, r::lire, Modifier.weight(1f)) { e.regler(r, it) } } }
            if (e.onglet == GroupeGosier.PAROLE) Bouton("Autre langue", false, Modifier.weight(1.1f), { icParler(it) }, 11) { MoteurGosier.langue(); if (!e.parle) { e.parle = true; MoteurGosier.parler(true) } }
        }
        Clavier(e.octave, Modifier.fillMaxWidth().height(124.dp).padding(bottom = 6.dp)) { n, on -> MoteurGosier.jouer(n, on) }
    }
}

private const val BULLES = 46

@Composable
private fun Visage(e: EtatGosier, m: Modifier) {
    val v = remember { FloatArray(VUE) }
    val air = remember { FloatArray(BULLES) { it * 54f / BULLES } }
    var tic by remember { mutableLongStateOf(0L) }
    var avant by remember { mutableLongStateOf(0L) }
    var doigt by remember { mutableStateOf<Offset?>(null) }
    // l'œil s'ouvre avec la voix
    val oeil = remember { floatArrayOf(0f) }
    LaunchedEffect(Unit) { while (true) withFrameNanos { MoteurGosier.vue(v); avant = tic; tic = it } }
    Canvas(m.clip(RoundedCornerShape(18.dp)).background(DECOR).semantics { contentDescription = "Bouche" }.pointerInput(Unit) {
        awaitPointerEventScope {
            val dedans = HashSet<PointerId>()
            var repos: FloatArray? = null
            try {
                while (true) for (c in awaitPointerEvent().changes) {
                    val p = Profil(size.width.toFloat(), size.height.toFloat())
                    if (c.pressed) {
                        if (!c.previousPressed) { if (dedans.isEmpty()) { repos = e.forme.copyOf(); MoteurGosier.toucher(true) }; dedans.add(c.id) }
                        if (c.id in dedans) {
                            doigt = c.position
                            pousser(e.forme, p.anneau(c.position.x, c.position.y), (p.ecart(c.position.x, c.position.y) * 1.08f - .18f).coerceIn(-.3f, DMAX))
                            MoteurGosier.sculpter(e.forme); if (!e.ressort) e.bouche = null
                        }
                    } else if (dedans.remove(c.id) && dedans.isEmpty()) { doigt = null; MoteurGosier.toucher(false); if (e.ressort) repos?.let(e::prendre) }
                    c.consume()
                }
            } finally { doigt = null; MoteurGosier.toucher(false) }
        }
    }) {
        val dt = ((tic - avant) / 1e9f).coerceIn(0f, .05f); val temps = tic / 1e9f
        val p = Profil(size.width, size.height); val r = p.r
        fun pt(x: Float, y: Float) = Offset(p.cx + x * r, p.cy + y * r)
        val force = v[ANNEAUX + 1]; val bruit = v[ANNEAUX + 2]
        val ouvert = v[ANNEAUX - 1].coerceIn(0f, DMAX) / 3.5f; var moyen = 0f; for (i in 33 until ANNEAUX) moyen += v[i].coerceAtLeast(0f) / 11 / 3.5f
        val bas = -1f + ouvert; val menton = -1f + moyen
        // la tête ; la mâchoire descend avec la langue
        val tete = Path().apply {
            fun a(x: Float, y: Float) = pt(x, y).let { moveTo(it.x, it.y) }
            fun l(x: Float, y: Float) = pt(x, y).let { lineTo(it.x, it.y) }
            fun c(a: Float, b: Float, c: Float, d: Float, x: Float, y: Float) { val q = pt(a, b); val s = pt(c, d); val t = pt(x, y); cubicTo(q.x, q.y, s.x, s.y, t.x, t.y) }
            a(-2.4f, 3f); l(-2.4f, .4f); c(-2.3f, -.1f, -1.95f, -.5f, -1.9f, -1.3f); c(-1.85f, -2.3f, -1.1f, -2.75f, -.2f, -2.75f); c(.65f, -2.75f, .98f, -2.3f, .98f, -1.86f)
            c(.98f, -1.72f, 1.02f, -1.66f, 1.12f, -1.55f); c(1.3f, -1.38f, 1.42f, -1.3f, 1.36f, -1.2f); c(1.3f, -1.12f, 1.12f, -1.16f, 1.06f, -1.08f); l(1.04f, -1f); l(.97f, -1f)
            l(.97f, bas); l(1.0f, bas); c(1.02f, bas + .22f, .92f, menton + .30f, 1.0f, menton + .48f); c(1.02f, menton + .72f, .72f, menton + .82f, .45f, menton + .84f); c(.25f, .25f + moyen * .4f, .1f, .3f, .08f, .6f); l(.08f, 3f); close()
        }
        drawPath(tete, PEAU)
        // oreille et joue
        drawCircle(OMBRE, r * .17f, pt(-1.32f, -1.42f)); drawCircle(OMBRE, r * .16f, pt(.52f, -1.32f), alpha = .55f)
        // le nez, derrière le palais : il s'ouvre avec le voile
        val nez = Path().apply { val a = Offset(p.x(16.5f, .2f), p.y(16.5f, .2f)); val b = pt(-.35f, -1.38f); val c = pt(.75f, -1.22f); val d = pt(1.2f, -1.2f); moveTo(a.x, a.y); cubicTo(b.x, b.y, c.x, c.y, d.x, d.y) }
        drawPath(nez, DEDANS, alpha = .22f + (v[ANNEAUX] * 1.8f).coerceAtMost(.78f), style = Stroke(r * (.03f + .22f * v[ANNEAUX]), cap = StrokeCap.Round))
        // le conduit
        val creux = Path(); val langue = Path()
        for (i in 0 until ANNEAUX) { val x = p.x(i.toFloat(), 0f); val y = p.y(i.toFloat(), 0f); if (i == 0) creux.moveTo(x, y) else creux.lineTo(x, y) }
        creux.lineTo(p.cx + r * 1.06f, p.cy - r); creux.lineTo(p.cx + r * 1.02f, p.cy + r * bas)
        for (i in ANNEAUX - 1 downTo 0) { val d = v[i].coerceIn(0f, DMAX); creux.lineTo(p.x(i.toFloat(), d), p.y(i.toFloat(), d)) }
        creux.close()
        drawPath(creux, lerp(DEDANS, Color(0xFF7D2032), (force * .8f).coerceIn(0f, 1f)))
        for (i in 9..39) { val d = v[i].coerceIn(0f, DMAX) + .16f; val x = p.x(i.toFloat(), d); val y = p.y(i.toFloat(), d); if (i == 9) langue.moveTo(x, y) else langue.lineTo(x, y) }
        drawPath(langue, LANGUE, style = Stroke(r * .10f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        // les cordes vocales
        val bat = if (force > .02f) .5f + .5f * sin(temps * 46f) else .2f
        for (s in listOf(-1f, 1f)) { val c = Offset(p.x(1f, .3f), p.y(1f, .3f)); drawLine(AIR, c + Offset(s * p.u * .42f, r * .06f), c + Offset(s * p.u * (.05f + .16f * bat), -r * .01f), 2.6.dp.toPx(), StrokeCap.Round) }
        // les lèvres
        drawLine(LEVRE, pt(.93f, -1.035f), pt(1.07f, -1.03f), r * .13f, StrokeCap.Round)
        drawLine(LEVRE, pt(.91f, bas + .05f), pt(1.03f, bas + .05f), r * .13f, StrokeCap.Round)
        // l'air : lent dans les poches, vif dans les passages étroits, arrêté par une fermeture
        for (k in 0 until BULLES) {
            var s = air[k]; val ici = s.toInt().coerceIn(0, ANNEAUX - 1); val d = v[ici]
            if (force > .02f && (s >= ANNEAUX - 1 || v[(ici + 1).coerceAtMost(ANNEAUX - 1)] > .02f)) s += dt * (if (s < ANNEAUX) 14f + 34f / (d + .45f) else 26f) * (.5f + force) * (.65f + .7f * ((k * .7548777f) % 1f))
            if (s > 54f) s = Random.nextFloat() * 6
            air[k] = s
            val h = (k * .618034f) % 1f; val a = (force * 1.4f).coerceAtMost(1f) * if (s > 43f) 1 - (s - 43f) / 11f else .9f
            if (a > .02f) { val c = if (s <= 43f) { val e2 = d.coerceAtLeast(0f) * (.15f + .7f * h); Offset(p.x(s, e2), p.y(s, e2)) } else pt(1.02f + (s - 43f) * .035f, -1f + ouvert * (.15f + .7f * h) + (h - .5f) * (s - 43f) * .035f); drawCircle(AIR, r * .014f, c, alpha = a) }
        }
        if (bruit > .03f) { val s = v[ANNEAUX + 3]; for (k in 0..13) { val q = s - 1 + Random.nextFloat() * 4; val i = q.toInt().coerceIn(0, ANNEAUX - 1); val d = v[i].coerceAtLeast(.1f) * Random.nextFloat(); drawCircle(Color.White, r * .017f, Offset(p.x(q, d), p.y(q, d)), alpha = bruit.coerceAtMost(1f)) } }
        // l'œil : grand chez les petits, il regarde ton doigt, et dort quand rien ne sonne
        oeil[0] += (dt * 9).coerceAtMost(1f) * ((if (force > .02f || doigt != null) 1f else 0f) - oeil[0])
        val ro = r * (.27f - .14f * e.valeurs[ReglageGosier.TAILLE.ordinal]); val co = pt(.50f, -1.74f); val cligne = if (temps % 4.3f < .12f) 0f else oeil[0]
        if (cligne > .15f) { drawOval(Color(0xFFFFF6EA), co - Offset(ro, ro * cligne), Size(2 * ro, 2 * ro * cligne)); val vers = (doigt ?: pt(1.6f, -1.2f)) - co; val n = hypot(vers.x, vers.y).coerceAtLeast(1f); drawCircle(DEDANS, ro * .5f * cligne, co + vers / n * ro * .42f * cligne) }
        else drawArc(DEDANS, 20f, 140f, false, co - Offset(ro, ro), Size(2 * ro, 1.5f * ro), style = Stroke(2.6.dp.toPx(), cap = StrokeCap.Round))
        val haut = if (force > .02f) ((ln(v[ANNEAUX + 4].coerceIn(50f, 1600f) / 130f) / ln(2f)) * .07f).coerceIn(-.08f, .22f) else 0f
        drawLine(DEDANS, co + Offset(-ro * 1.05f, -ro * 1.2f - haut * r * .6f), co + Offset(ro * 1.05f, -ro * 1.35f - haut * r), 3.4.dp.toPx(), StrokeCap.Round)
    }
}

/** Petite bouche de face, arrondie comme la voyelle. */
private fun DrawScope.icBouche(b: Bouche, c: Color) {
    val w = size.width; val h = size.height; val s = Stroke(2.dp.toPx())
    val (l, t) = when (b) { Bouche.A -> .62f to .95f; Bouche.E -> .82f to .60f; Bouche.I -> .95f to .30f; Bouche.O -> .42f to .72f; Bouche.OU -> .24f to .38f; Bouche.TUYAU -> 0f to 0f }
    if (b == Bouche.TUYAU) { drawLine(c, Offset(w * .1f, h * .25f), Offset(w * .9f, h * .25f), 2.dp.toPx(), StrokeCap.Round); drawLine(c, Offset(w * .1f, h * .75f), Offset(w * .9f, h * .75f), 2.dp.toPx(), StrokeCap.Round) }
    else drawOval(c, Offset(w * (1 - l) / 2, h * (1 - t) / 2), Size(w * l, h * t), style = s)
}
private fun DrawScope.icParler(c: Color) { val w = size.width; val h = size.height; val s = Stroke(1.8.dp.toPx(), join = StrokeJoin.Round); drawPath(Path().apply { moveTo(w * .14f, h * .04f); lineTo(w * .86f, h * .04f); lineTo(w * .86f, h * .72f); lineTo(w * .48f, h * .72f); lineTo(w * .30f, h * .98f); lineTo(w * .30f, h * .72f); lineTo(w * .14f, h * .72f); close() }, c, style = s); for (x in listOf(.34f, .5f, .66f)) drawCircle(c, h * .06f, Offset(w * x, h * .38f)) }
private fun DrawScope.icRessort(c: Color) { val w = size.width; val h = size.height; drawPath(Path().apply { moveTo(w * .04f, h * .5f); for (k in 0..6) lineTo(w * (.18f + .1067f * k), if (k % 2 == 0) h * .1f else h * .9f); lineTo(w * .96f, h * .5f) }, c, style = Stroke(1.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)) }
private fun DrawScope.icDe(c: Color) { val h = size.height; val o = Offset(size.width / 2 - h / 2, 0f); drawRoundRect(c, o, Size(h, h), androidx.compose.ui.geometry.CornerRadius(h * .2f), style = Stroke(1.8.dp.toPx())); for ((x, y) in listOf(.3f to .3f, .5f to .5f, .7f to .7f)) drawCircle(c, h * .08f, o + Offset(h * x, h * y)) }
private fun DrawScope.icTenir(c: Color) { val w = size.width; val h = size.height; val e = 1.8.dp.toPx(); drawLine(c, Offset(w * .12f, h * .85f), Offset(w * .88f, h * .85f), e, StrokeCap.Round); drawLine(c, Offset(w * .5f, h * .05f), Offset(w * .5f, h * .6f), e, StrokeCap.Round); drawLine(c, Offset(w * .36f, h * .38f), Offset(w * .5f, h * .6f), e, StrokeCap.Round); drawLine(c, Offset(w * .64f, h * .38f), Offset(w * .5f, h * .6f), e, StrokeCap.Round) }
private fun DrawScope.icVersSable(c: Color) { val w = size.width; val h = size.height; for ((x, y) in listOf(.5f to .06f, .44f to .3f, .56f to .48f)) drawCircle(c, h * .08f, Offset(w * x, h * y)); drawPath(Path().apply { moveTo(w * .1f, h * .98f); quadraticTo(w * .5f, h * .38f, w * .9f, h * .98f) }, c, style = Stroke(1.8.dp.toPx(), cap = StrokeCap.Round)) }
