package com.ankool29.osccolony.jardin

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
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
import androidx.compose.ui.unit.dp
import com.ankool29.osccolony.VueRec
import com.ankool29.osccolony.ui.*
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/** Ce que fait le doigt ; les valeurs positives plantent l'espèce de ce numéro. */
private const val ARROSER = -1
private const val TAILLER = -2

class EtatJardin {
    val valeurs = mutableStateListOf<Float>().apply { addAll(ReglageJardin.entries.map { it.depart }) }
    var onglet by mutableStateOf(GroupeJardin.GRAINES)
    var joue by mutableStateOf(true)
    var fige by mutableStateOf(false)
    var outil by mutableIntStateOf(ARROSER)
    var sonPret by mutableStateOf(true)
    var annonce by mutableStateOf<String?>(null)
    var sx by mutableFloatStateOf(.72f)
    /** Hauteur du soleil : 0 la nuit, 1 en plein jour. */
    var sh by mutableFloatStateOf(.75f)
    fun regler(r: ReglageJardin, x: Float) { valeurs[r.ordinal] = x.coerceIn(0f, 1f); MoteurJardin.param(r.ordinal, valeurs[r.ordinal]) }
    fun eclairer(x: Float, h: Float) { sx = x.coerceIn(.06f, .94f); sh = h.coerceIn(0f, 1f); MoteurJardin.soleil(sx, sh) }
}

private val NUIT_HAUT = Color(0xFF232B5C)
private val NUIT_BAS = Color(0xFF5A5590)
private val JOUR_HAUT = Color(0xFF8CCBE8)
private val JOUR_BAS = Color(0xFFFFE6C4)
private val TERRE = Color(0xFF5B3527)
private val TERRE_BAS = Color(0xFF3B2019)
private val EAU = Color(0xFF7FD0FF)
private val TIGES = Espece.entries.map { Color(it.tige) }
private val FLEURS = Espece.entries.map { Color(it.fleur) }

@Composable
fun EcranJardin(e: EtatJardin, rec: VueRec, retour: () -> Unit, versSable: () -> Unit) {
    Column(Modifier.fillMaxSize().background(Fond).safeDrawingPadding().padding(horizontal = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.fillMaxWidth().padding(top = 2.dp).height(42.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Accueil(retour)
            Petit("Vers Sable", false, Modifier.weight(1f), "Vers Sable", action = versSable)
            BoutonRec(rec)
        }
        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.BottomCenter) {
            VueJardin(e, Modifier.fillMaxSize())
            Annonce(if (!e.sonPret) "Le son n'a pas démarré. Ferme puis relance l'app." else e.annonce, rec, { e.annonce = it })
        }
        Row(Modifier.fillMaxWidth().height(50.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Bouton(if (e.joue) "Pause" else "Jouer", !e.joue, Modifier.weight(1f), { icJouer(it, e.joue) }) { e.joue = !e.joue; MoteurJardin.jouer(e.joue) }
            Bouton("Figer", e.fige, Modifier.weight(1f), { icFiger(it) }) { e.fige = !e.fige; MoteurJardin.geler(e.fige); if (e.fige) e.annonce = "La mélodie reste telle quelle : plus rien ne pousse ni ne fane." }
            Bouton("Pluie", false, Modifier.weight(1f), { icPluie(it) }) { MoteurJardin.pluie(); e.annonce = "Tout le jardin est arrosé : ça va pousser vite." }
            Bouton("Autre jardin", false, Modifier.weight(1f), { icPousse(it) }) { MoteurJardin.renouveler() }
        }
        Onglets(GroupeJardin.entries.map { it.nom }, e.onglet.ordinal) { e.onglet = GroupeJardin.entries[it] }
        val bas = Modifier.fillMaxWidth().padding(bottom = 8.dp).height(62.dp)
        if (e.onglet == GroupeJardin.GRAINES) Row(bas, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Bouton("Arroser", e.outil == ARROSER, Modifier.weight(1f), { icGoutte(it) }, 11) { e.outil = ARROSER; e.annonce = "Garde le doigt sur une plante : elle pousse plus vite." }
            Espece.entries.forEach { s -> Bouton(s.nom, e.outil == s.ordinal, Modifier.weight(1f), { c -> icEspece(s, if (e.outil == s.ordinal) c else lerp(TIGES[s.ordinal], Color.White, .3f), if (e.outil == s.ordinal) c else FLEURS[s.ordinal]) }, 11) { e.outil = s.ordinal; e.annonce = "Touche le jardin pour planter là." } }
            Bouton("Tailler", e.outil == TAILLER, Modifier.weight(1f), { icCiseaux(it) }, 11) { e.outil = TAILLER; e.annonce = "Touche une branche pour la couper. Au ras du sol, tu arraches la plante." }
        }
        else Row(bas) { e.onglet.reglages.forEach { r -> key(r) { Rotatif(r.nom, e.valeurs[r.ordinal], r.depart, false, r::lire, Modifier.weight(1f)) { e.regler(r, it) } } } }
    }
}

private class Feuille(var x: Float, var y: Float, val espece: Int, val phase: Float)

@Composable
private fun VueJardin(e: EtatJardin, m: Modifier) {
    val v = remember { FloatArray(VUE) }
    val feuilles = remember { ArrayList<Feuille>() }
    val chutes = remember { intArrayOf(-1) }
    val fond = remember { Path() }
    var tic by remember { mutableLongStateOf(0L) }
    var avant by remember { mutableLongStateOf(0L) }
    var goutte by remember { mutableStateOf<Offset?>(null) }
    LaunchedEffect(Unit) { while (true) withFrameNanos { MoteurJardin.vue(v); avant = tic; tic = it } }
    // le soleil va du sol (nuit) presque jusqu'en haut
    fun hautSoleil(w: Float, h: Float) = (h - SOL * w) * (1 - .10f - .82f * e.sh)
    Canvas(m.clip(RoundedCornerShape(18.dp)).semantics { contentDescription = "Jardin" }.pointerInput(Unit) {
        val pres = 34.dp.toPx()
        awaitPointerEventScope {
            var soleil: PointerId? = null; var eau: PointerId? = null
            try {
                while (true) for (c in awaitPointerEvent().changes) {
                    val w = size.width.toFloat(); val h = size.height.toFloat(); val p = c.position; val x = (p.x / w).coerceIn(0f, 1f)
                    if (c.pressed && !c.previousPressed) {
                        if (soleil == null && hypot(p.x - e.sx * w, p.y - hautSoleil(w, h)) < pres) soleil = c.id
                        else if (e.outil == ARROSER) { if (eau == null) eau = c.id }
                        else if (e.outil == TAILLER) MoteurJardin.tailler(x, ((h - p.y) / w - SOL).coerceAtLeast(0f))
                        else if ((0 until PLANTES).all { v[PLANTES * NOEUDS * CN + it * CP] >= 0 }) e.annonce = "Le jardin est plein : arrache une plante avec Tailler."
                        else MoteurJardin.planter(e.outil, x)
                    }
                    if (c.id == soleil) { if (c.pressed) e.eclairer(x, (1 - .10f - p.y / (h - SOL * w)) / .82f) else soleil = null }
                    if (c.id == eau) { if (c.pressed) { goutte = p; MoteurJardin.arroser(true, x) } else { eau = null; goutte = null; MoteurJardin.arroser(false, x) } }
                    c.consume()
                }
            } finally { goutte = null; MoteurJardin.arroser(false, 0f) }
        }
    }) {
        val dt = ((tic - avant) / 1e9f).coerceIn(0f, .05f); val temps = tic / 1e9f
        val w = size.width; val h = size.height; val sol = h - SOL * w
        MoteurJardin.boite(h / w)
        val jour = e.sh; val a = PLANTES * NOEUDS * CN; val d = a + PLANTES * CP
        // le ciel
        drawRect(Brush.verticalGradient(listOf(lerp(NUIT_HAUT, JOUR_HAUT, jour), lerp(NUIT_BAS, JOUR_BAS, jour)), 0f, sol))
        val nuit = (1 - jour * 2.2f).coerceIn(0f, 1f)
        if (nuit > 0) for (k in 0..26) drawCircle(Color.White, (.8f + .8f * ((k * .37f) % 1f)).dp.toPx(), Offset(w * ((k * .618034f) % 1f), sol * .8f * ((k * .7548777f) % 1f)), alpha = nuit * (.5f + .4f * sin(temps * 1.3f + k)))
        val s = Offset(e.sx * w, hautSoleil(w, h)); val astre = lerp(Color(0xFFEDEBFF), Color(0xFFFFC23D), (jour * 2.5f).coerceIn(0f, 1f))
        drawCircle(astre, w * .115f, s, alpha = .22f); drawCircle(astre, w * .062f, s)
        // une colline au loin, puis la terre
        fond.rewind(); fond.moveTo(0f, sol); for (k in 0..20) fond.lineTo(w * k / 20, sol - w * (.05f + .035f * sin(k * .5f + .6f))); fond.lineTo(w, sol); fond.close()
        drawPath(fond, lerp(Color(0xFF3A4070), Color(0xFFB9D3A0), jour))
        drawRect(Brush.verticalGradient(listOf(TERRE, TERRE_BAS), sol, h), Offset(0f, sol), Size(w, h - sol))
        val pos = v[d]
        for (k in 0 until PLANTES) {
            val q = a + k * CP; val esp = v[q].toInt(); if (v[q] < 0 || esp > 4) continue
            val eau = v[q + 2]; val fane = v[q + 8] > .5f
            // terre humide et racines
            drawOval(EAU, Offset(v[q + 1] * w - w * .06f, sol + w * .018f), Size(w * .12f, w * .022f), alpha = ((eau - .25f) * .55f).coerceIn(0f, .6f))
            for (r in -1..1) drawLine(lerp(TERRE, JOUR_BAS, .35f), Offset(v[q + 1] * w, sol), Offset((v[q + 1] + r * .026f) * w, sol + w * (.045f - .012f * r * r)), 1.8.dp.toPx(), StrokeCap.Round)
            val sec = Color(0xFFA9793F); val tige = lerp(if (fane) lerp(TIGES[esp], sec, .7f) else TIGES[esp], NUIT_HAUT, .28f * (1 - jour)); val fleur = if (fane) lerp(FLEURS[esp], sec, .5f) else FLEURS[esp]
            fun x(i: Int) = v[(k * NOEUDS + i) * CN + 1] * w
            fun y(i: Int) = sol - v[(k * NOEUDS + i) * CN + 2] * w
            val gros = when (esp) { 4 -> .052f; 1 -> .020f; else -> .011f } * w
            for (i in 1 until NOEUDS) { // les tiges d'abord
                val o = (k * NOEUDS + i) * CN; if (v[o] < 0) break
                val pere = v[o + 3].toInt().coerceIn(0, i - 1); val pousse = v[o + 4]
                if (v[o].toInt() != 1) drawLine(tige, Offset(x(pere), y(pere)), Offset(x(i), y(i)), (gros * (1 - .018f * v[o + 6].coerceAtMost(25f)) * (.4f + .6f * pousse)).coerceAtLeast(2.dp.toPx()), StrokeCap.Round)
            }
            for (i in 1 until NOEUDS) {
                val o = (k * NOEUDS + i) * CN; if (v[o] < 0) break
                val pere = v[o + 3].toInt().coerceIn(0, i - 1); val c = Offset(x(i), y(i)); val de = Offset(x(pere), y(pere)); val ec = v[o + 5]; val pousse = v[o + 4]
                when (v[o].toInt()) {
                    1 -> feuille(de, c, lerp(lerp(tige, Color.White, .12f), Color.White, ec * .75f), if (esp == 0) .34f else .24f)
                    2 -> fleur(c, w * (if (esp == 2) .034f else .027f) * pousse * (1 + .35f * ec), lerp(fleur, Color.White, ec * .6f), if (esp == 0) 3 else 5 + esp % 3, i * .7f)
                    else -> if (esp == 1) drawLine(lerp(tige, NUIT_HAUT, .35f), c - Offset(gros * .62f, 0f), c + Offset(gros * .62f, 0f), 2.dp.toPx(), StrokeCap.Round)
                        else if (esp == 4) for (z in -1..1) drawCircle(JOUR_BAS, 1.dp.toPx(), c + Offset(z * gros * .28f, z * z * gros * .2f), alpha = .8f)
                }
                if (ec > .04f) drawCircle(Color.White, w * (.012f + .034f * (1 - ec)), c, alpha = ec * .8f, style = Stroke(1.6.dp.toPx()))
                // la sève : elle repart de la racine à chaque période
                val per = v[q + 4].coerceAtLeast(1f); val cumul = v[o + 6]; val long = v[o + 8].coerceAtLeast(1f); val phase = pos - v[q + 3]
                if (phase > 0 && e.joue) { val dans = ((phase - (cumul - long)) % per + per) % per; if (dans < long && phase >= cumul - long) drawCircle(Color(0xFFFFF6C9), w * .0085f, de + (c - de) * (dans / long)) }
            }
            if (v[(k * NOEUDS + 1) * CN] < 0) drawOval(Color(0xFFE9C48C), Offset(v[q + 1] * w - w * .014f, sol - w * .010f), Size(w * .028f, w * .020f)) // une graine
        }
        // les feuilles qui tombent
        val nb = v[d + 1].toInt(); if (chutes[0] < 0 || nb - chutes[0] > CHUTES) chutes[0] = nb
        while (chutes[0] < nb) { val o = d + 3 + (chutes[0] % CHUTES) * 3; feuilles.add(Feuille(v[o] * w, sol - v[o + 1] * w, v[o + 2].toInt().coerceIn(0, 4), chutes[0] * 1.7f)); chutes[0]++ }
        for (f in feuilles) { f.y += dt * w * .22f; f.x += dt * w * .10f * sin(temps * 3 + f.phase); val g = Offset(cos(temps * 2.4f + f.phase), .5f * sin(temps * 2.4f + f.phase)) * (w * .018f); feuille(Offset(f.x, f.y) - g, Offset(f.x, f.y) + g, lerp(FLEURS[f.espece], Color(0xFFC97B34), .5f), .34f) }
        feuilles.removeAll { it.y > sol + w * .02f }
        // l'eau : sous le doigt, ou partout
        goutte?.let { p -> for (k in 0..13) { val q = (k * .618034f + temps * 1.4f) % 1f; drawLine(EAU, p + Offset(w * .10f * (((k * .7548777f) % 1f) * 2 - 1), q * (sol - p.y).coerceAtLeast(w * .1f)), p + Offset(w * .10f * (((k * .7548777f) % 1f) * 2 - 1), q * (sol - p.y).coerceAtLeast(w * .1f) + w * .022f), 2.dp.toPx(), StrokeCap.Round, alpha = .9f) } }
        val pluie = v[d + 2]
        if (pluie > .03f) for (k in 0..59) { val q = (k * .618034f + temps * 1.1f) % 1f; val x = w * ((k * .7548777f) % 1f); drawLine(EAU, Offset(x, q * sol), Offset(x - w * .006f, q * sol + w * .035f), 1.6.dp.toPx(), StrokeCap.Round, alpha = pluie.coerceAtMost(.85f)) }
    }
}

private fun DrawScope.feuille(a: Offset, b: Offset, c: Color, large: Float) {
    val d = b - a; val n = Offset(-d.y, d.x) * large; val m = a + d * .45f
    drawPath(Path().apply { moveTo(a.x, a.y); quadraticTo(m.x + n.x, m.y + n.y, b.x, b.y); quadraticTo(m.x - n.x, m.y - n.y, a.x, a.y); close() }, c)
}
private fun DrawScope.fleur(o: Offset, r: Float, c: Color, petales: Int, tour: Float) {
    for (k in 0 until petales) { val a = tour + k * 6.2832f / petales; drawCircle(c, r * .52f, o + Offset(cos(a), sin(a)) * (r * .55f)) }
    drawCircle(Color(0xFFFFF3CF), r * .34f, o)
}

private fun DrawScope.icEspece(s: Espece, c: Color, f: Color) {
    val w = size.width; val h = size.height; val e = 2.dp.toPx(); fun p(x: Float, y: Float) = Offset(w / 2 + (x - .5f) * h, h * y)
    when (s) {
        Espece.FOUGERE -> { drawLine(c, p(.5f, 1f), p(.5f, .1f), e, StrokeCap.Round); for (k in 0..2) for (z in listOf(-1f, 1f)) feuille(p(.5f, .85f - .27f * k), p(.5f + z * (.46f - .10f * k), .62f - .27f * k), c, .34f) }
        Espece.BAMBOU -> for ((x, y) in listOf(.34f to .15f, .66f to 0f)) { drawLine(c, p(x, 1f), p(x, y), e * 1.7f, StrokeCap.Butt); for (k in 1..2) drawLine(Color.Black, p(x - .09f, y + (1 - y) * k / 3f), p(x + .09f, y + (1 - y) * k / 3f), 1.dp.toPx(), alpha = .5f) }
        Espece.ROSIER -> { drawLine(c, p(.5f, 1f), p(.5f, .45f), e, StrokeCap.Round); feuille(p(.5f, .85f), p(.85f, .62f), c, .34f); fleur(p(.5f, .28f), h * .28f, f, 5, .3f) }
        Espece.LIANE -> { drawPath(Path().apply { val a = p(.3f, 1f); val b = p(1.0f, .75f); val d = p(0f, .4f); val z = p(.68f, .1f); moveTo(a.x, a.y); cubicTo(b.x, b.y, d.x, d.y, z.x, z.y) }, c, style = Stroke(e, cap = StrokeCap.Round)); drawCircle(f, h * .13f, p(.7f, .12f)) }
        Espece.CACTUS -> { drawLine(c, p(.5f, .92f), p(.5f, .16f), e * 3f, StrokeCap.Round); for (z in listOf(-1f, 1f)) { val y = if (z < 0) .62f else .5f; drawLine(c, p(.5f, y), p(.5f + z * .36f, y), e * 1.7f, StrokeCap.Round); drawLine(c, p(.5f + z * .36f, y), p(.5f + z * .36f, y - .24f), e * 1.7f, StrokeCap.Round) } }
    }
}
private fun DrawScope.icJouer(c: Color, joue: Boolean) { val w = size.width; val h = size.height; if (joue) for (x in listOf(.36f, .56f)) drawRoundRect(c, Offset(w * x, h * .08f), Size(w * .1f, h * .84f), androidx.compose.ui.geometry.CornerRadius(w * .03f)) else drawPath(Path().apply { moveTo(w * .34f, h * .04f); lineTo(w * .74f, h * .5f); lineTo(w * .34f, h * .96f); close() }, c) }
private fun DrawScope.icFiger(c: Color) { val r = size.height * .48f; for (k in 0..2) { val a = k * 1.0472f + .5236f; val d = Offset(cos(a) * r, sin(a) * r); drawLine(c, center - d, center + d, 1.8.dp.toPx(), StrokeCap.Round); for (s in listOf(-1f, 1f)) drawCircle(c, 1.7.dp.toPx(), center + d * s) } }
private fun DrawScope.icPluie(c: Color) { val w = size.width; val h = size.height; for ((x, r) in listOf(.34f to .17f, .5f to .24f, .67f to .17f)) drawCircle(c, h * r, Offset(w * x, h * .30f)); for (x in listOf(.34f, .5f, .66f)) drawLine(c, Offset(w * x, h * .70f), Offset(w * (x - .04f), h * .98f), 1.8.dp.toPx(), StrokeCap.Round) }
private fun DrawScope.icPousse(c: Color) { val w = size.width; val h = size.height; drawLine(c, Offset(w * .5f, h), Offset(w * .5f, h * .45f), 1.8.dp.toPx(), StrokeCap.Round); feuille(Offset(w * .5f, h * .5f), Offset(w * .18f, h * .08f), c, .32f); feuille(Offset(w * .5f, h * .62f), Offset(w * .82f, h * .26f), c, .32f) }
private fun DrawScope.icGoutte(c: Color) { val w = size.width; val h = size.height; drawPath(Path().apply { moveTo(w * .5f, 0f); cubicTo(w * .56f, h * .35f, w * .74f, h * .5f, w * .74f, h * .68f); cubicTo(w * .74f, h * 1.1f, w * .26f, h * 1.1f, w * .26f, h * .68f); cubicTo(w * .26f, h * .5f, w * .44f, h * .35f, w * .5f, 0f); close() }, c, style = Stroke(1.8.dp.toPx())) }
private fun DrawScope.icCiseaux(c: Color) { val w = size.width; val h = size.height; val e = 1.8.dp.toPx(); for (s in listOf(-1f, 1f)) { drawLine(c, Offset(w * (.5f + s * .22f), h * .02f), Offset(w * (.5f - s * .15f), h * .66f), e, StrokeCap.Round); drawCircle(c, h * .15f, Offset(w * (.5f + s * .20f), h * .82f), style = Stroke(e)) } }
