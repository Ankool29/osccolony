package com.ankool29.osccolony.lieu

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.ankool29.osccolony.VueRec
import com.ankool29.osccolony.sable.SonBrut
import com.ankool29.osccolony.sable.Sons
import com.ankool29.osccolony.ui.*
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class EtatLieu {
    val valeurs = mutableStateListOf<Float>().apply { addAll(ReglageLieu.entries.map { it.depart }) }
    var onglet by mutableStateOf(GroupeLieu.PIECES)
    var coins by mutableStateOf<List<Coin>>(emptyList())
    var ox by mutableFloatStateOf(.36f)
    var oy by mutableFloatStateOf(.8f)
    var hx by mutableFloatStateOf(.62f)
    var hy by mutableFloatStateOf(.6f)
    /** 0 personne, 1 la voix de Gosier, 2 les rythmes de Biotope. */
    var habitant by mutableIntStateOf(0)
    var frappe by mutableStateOf(Frappe.CLAQUE)
    /** La matière que prend le mur qu'on touche. */
    var matiere by mutableStateOf(Matiere.MONTE)
    var fige by mutableStateOf(false)
    var sonPret by mutableStateOf(true)
    var annonce by mutableStateOf<String?>(null)
    var ecoute by mutableStateOf(false)
    var secondes by mutableFloatStateOf(0f)
    /** Un son du micro est prêt. */
    var prise by mutableStateOf(false)
    /** Première ouverture : la pièce attend de connaître la taille de l'écran. */
    var premiere = false
    var haut = 1.4f
    fun regler(r: ReglageLieu, x: Float) { valeurs[r.ordinal] = x.coerceIn(0f, 1f); MoteurLieu.param(r.ordinal, valeurs[r.ordinal]) }
    fun batir(c: List<Coin>) { coins = c; MoteurLieu.piece(FloatArray(2 * c.size) { if (it % 2 == 0) c[it / 2].x else c[it / 2].y }, IntArray(c.size) { c[it].mur.ordinal }) }
    fun ecouter(x: Float, y: Float) { ox = x; oy = y; MoteurLieu.oreille(x, y) }
    fun placer(x: Float, y: Float) { hx = x; hy = y; MoteurLieu.placer(x, y) }
    fun ouvrir(p: Piece) {
        batir(p.coins(haut)); if (p.echelle >= 0) { regler(ReglageLieu.ECHELLE, p.echelle); regler(ReglageLieu.DUREE, p.duree) }
        ecouter(.44f, haut * .68f); placer(.55f, haut * .40f)
    }
}

private val NUIT = Color(0xFF0E1840)
private val SOL = Color(0xFF24408E)
private val TETE = Color(0xFFFFE3BF)
private val TEINTES = Matiere.entries.map { Color(it.couleur) }

@Composable
fun EcranLieu(e: EtatLieu, rec: VueRec, retour: () -> Unit, loger: (Int) -> Unit, garder: (SonBrut) -> Unit, versSable: () -> Unit) {
    val contexte = LocalContext.current; val portee = rememberCoroutineScope()
    fun ecouter() {
        e.ecoute = true; e.secondes = 0f; e.annonce = "Parle, tape, chante… puis touche Arrêter."
        portee.launch {
            val s = withContext(Dispatchers.IO) { runCatching { Sons.micro({ e.ecoute }) { e.secondes = it }.also(garder) } }
            e.ecoute = false
            s.onSuccess { e.prise = true; e.frappe = Frappe.MICRO; e.annonce = "Touche le sol pour jeter ce son dans la pièce." }.onFailure { e.annonce = if (it.message == "silence") "Rien à prendre : le son est trop faible ou trop court." else "Le micro n'est pas disponible." }
        }
    }
    val autorise = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { if (it) ecouter() else e.annonce = "Sans le micro, il reste la claque, la goutte et la cloche." }
    fun micro() { if (e.ecoute) e.ecoute = false else if (e.prise && e.frappe != Frappe.MICRO) { e.frappe = Frappe.MICRO; e.annonce = "Ton dernier son. Touche encore Micro pour en prendre un autre." } else if (contexte.checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) ecouter() else autorise.launch(Manifest.permission.RECORD_AUDIO) }

    Column(Modifier.fillMaxSize().background(Fond).safeDrawingPadding().padding(horizontal = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.fillMaxWidth().padding(top = 2.dp).height(42.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Accueil(retour)
            Petit("Vers Sable", false, Modifier.weight(1f), "Vers Sable", action = versSable)
            BoutonRec(rec)
        }
        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.BottomCenter) {
            VuePiece(e, Modifier.fillMaxSize())
            Annonce(if (!e.sonPret) "Le son n'a pas démarré. Ferme puis relance l'app." else e.annonce, rec, { e.annonce = it })
        }
        Row(Modifier.fillMaxWidth().height(50.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Bouton("Figer l'écho", e.fige, Modifier.weight(1f), { icFiger(it) }) { e.fige = !e.fige; MoteurLieu.figer(e.fige); if (e.fige) e.annonce = "Ce qui résonne dure toujours. Touche encore pour relâcher." }
            Bouton("Voix", e.habitant == 1, Modifier.weight(1f), { icVoix(it) }) { loger(if (e.habitant == 1) 0 else 1); if (e.habitant == 1) e.annonce = "Ton Gosier parle dans la pièce. Déplace-le du doigt." }
            Bouton("Rythme", e.habitant == 2, Modifier.weight(1f), { icRythme(it) }) { loger(if (e.habitant == 2) 0 else 2); if (e.habitant == 2) e.annonce = "Ton Biotope joue dans la pièce. Déplace-le du doigt." }
            Bouton("Silence", false, Modifier.weight(1f), { icSilence(it) }) { if (e.habitant != 0) loger(0); e.fige = false; MoteurLieu.figer(false); MoteurLieu.taire() }
        }
        Onglets(GroupeLieu.entries.map { it.nom }, e.onglet.ordinal) { e.onglet = GroupeLieu.entries[it] }
        val bas = Modifier.fillMaxWidth().padding(bottom = 8.dp).height(62.dp)
        when (e.onglet) {
            GroupeLieu.PIECES -> Row(bas, horizontalArrangement = Arrangement.spacedBy(5.dp)) { Piece.entries.forEach { p -> Bouton(p.nom, false, Modifier.weight(1f), { icPiece(p, it) }, 11) { e.ouvrir(p); e.annonce = "Tire un coin pour l'étirer, tire un mur pour créer un coin." } } }
            GroupeLieu.MURS -> Row(bas, horizontalArrangement = Arrangement.spacedBy(4.dp)) { Matiere.entries.forEach { m -> Bouton(m.nom, e.matiere == m, Modifier.weight(1f), { c -> icMur(m, if (e.matiere == m) c else TEINTES[m.ordinal]) }, 11) { e.matiere = m; e.annonce = "${m.dit} Touche un mur pour le changer." } } }
            GroupeLieu.SONS -> Row(bas, horizontalArrangement = Arrangement.spacedBy(5.dp)) { Frappe.entries.forEach { f -> Bouton(if (f == Frappe.MICRO && e.ecoute) "Arrêter %.0f s".format(e.secondes) else f.nom, if (f == Frappe.MICRO) e.ecoute || e.frappe == f else e.frappe == f, Modifier.weight(1f), { icFrappe(f, it) }) { if (f == Frappe.MICRO) micro() else { e.frappe = f; if (f != Frappe.CLAQUE) e.annonce = "Grave à gauche, aigu à droite." } } } }
            else -> Row(bas) { e.onglet.reglages.forEach { r -> key(r) { Rotatif(r.nom, e.valeurs[r.ordinal], r.depart, false, r::lire, Modifier.weight(1f)) { e.regler(r, it) } } } }
        }
    }
}

/** Ce que tient un doigt : l'oreille, l'habitant, un coin, ou un mur pas encore tiré. */
private class Prise(val quoi: Char, var coin: Int = -1, val depart: Offset = Offset.Zero)

@Composable
private fun VuePiece(e: EtatLieu, m: Modifier) {
    val v = remember { FloatArray(VUE) }
    val xy = remember { FloatArray(2 * MURS) }
    val mat = remember { IntArray(MURS) }
    val eclats = remember { Eclats() }
    var tic by remember { mutableLongStateOf(0L) }
    var avant by remember { mutableLongStateOf(0L) }
    val pouls = remember { floatArrayOf(0f, 0f, 0f) } // niveau lent, attente, angle
    LaunchedEffect(Unit) { while (true) withFrameNanos { MoteurLieu.vue(v); avant = tic; tic = it } }
    Canvas(m.clip(RoundedCornerShape(18.dp)).background(NUIT).semantics { contentDescription = "Pièce" }.pointerInput(Unit) {
        val pres = 27.dp.toPx(); val presMur = 17.dp.toPx(); val bouge = 9.dp.toPx()
        awaitPointerEventScope {
            val prises = HashMap<PointerId, Prise>()
            while (true) for (c in awaitPointerEvent().changes) {
                val w = size.width.toFloat(); val p = c.position; val x = (p.x / w).coerceIn(.02f, .98f); val y = (p.y / w).coerceIn(.02f, e.haut - .02f)
                fun loin(a: Float, b: Float) = hypot(p.x - a * w, p.y - b * w)
                val n = e.coins.size
                if (c.pressed && !c.previousPressed) {
                    // les coins affichés peuvent respirer : on vise ce que l'œil voit
                    fun cx(i: Int) = if (v[0].toInt() == n) v[2 + 3 * i] else e.coins[i].x
                    fun cy(i: Int) = if (v[0].toInt() == n) v[3 + 3 * i] else e.coins[i].y
                    val coin = (0 until n).minByOrNull { loin(cx(it), cy(it)) }
                    val mur = (0 until n).map { it to versMur(p.x, p.y, cx(it) * w, cy(it) * w, cx((it + 1) % n) * w, cy((it + 1) % n) * w).first }.minByOrNull { it.second }
                    if (loin(e.ox, e.oy) < pres) prises[c.id] = Prise('o')
                    else if (e.habitant != 0 && loin(e.hx, e.hy) < pres) prises[c.id] = Prise('h')
                    else if (coin != null && loin(cx(coin), cy(coin)) < pres) prises[c.id] = Prise('c', coin)
                    else if (mur != null && mur.second < presMur) prises[c.id] = Prise('m', mur.first, p)
                    else { MoteurLieu.frapper(e.frappe.ordinal, x, y); eclats.semer(x, y, 40, 1f, x * 7) }
                } else if (c.pressed) prises[c.id]?.let { q ->
                    if (q.quoi == 'o') e.ecouter(x, y) else if (q.quoi == 'h') e.placer(x, y)
                    else if (q.coin < n && (q.quoi == 'c' || (p - q.depart).getDistance() > bouge)) {
                        val l = e.coins.toMutableList()
                        if (q.quoi == 'c') { l[q.coin] = Coin(x, y, l[q.coin].mur); e.batir(l) }
                        else if (n < MURS) { l.add(q.coin + 1, Coin(x, y, l[q.coin].mur)); e.batir(l); prises.clear(); prises[c.id] = Prise('c', q.coin + 1) }
                        else { e.annonce = "Dix murs au plus. Pose un coin sur son voisin pour l'enlever."; prises.remove(c.id) }
                    }
                } else prises.remove(c.id)?.let { q ->
                    if (q.coin in 0 until n && q.quoi == 'm') { // touché sans tirer : il change de matière
                        val l = e.coins.toMutableList(); val k = l[q.coin]; val neuf = if (k.mur == e.matiere) Matiere.PIERRE else e.matiere
                        l[q.coin] = Coin(k.x, k.y, neuf); e.batir(l)
                        if (neuf == Matiere.PORTE && l.count { it.mur == Matiere.PORTE } == 1) e.annonce = "Une porte seule donne sur le vide. Fais-en une deuxième."
                    } else if (q.coin in 0 until n && q.quoi == 'c' && n > 3) {
                        val k = e.coins[q.coin]; val voisins = listOf(e.coins[(q.coin + 1) % n], e.coins[(q.coin + n - 1) % n])
                        if (voisins.any { hypot(it.x - k.x, it.y - k.y) * w < pres }) { val l = e.coins.toMutableList(); l.removeAt(q.coin); prises.clear(); e.batir(l) }
                    }
                }
                c.consume()
            }
        }
    }) {
        val dt = ((tic - avant) / 1e9f).coerceIn(0f, .05f); val w = size.width
        e.haut = size.height / w
        if (e.premiere) { e.premiere = false; e.ouvrir(Piece.CHAMBRE) }
        val n = e.coins.size; if (n < 3) return@Canvas
        val vrai = v[0].toInt() == n
        for (i in 0 until n) { xy[2 * i] = if (vrai) v[2 + 3 * i] else e.coins[i].x; xy[2 * i + 1] = if (vrai) v[3 + 3 * i] else e.coins[i].y; mat[i] = e.coins[i].mur.ordinal }
        // le sol
        val sol = Path().apply { for (i in 0 until n) if (i == 0) moveTo(xy[0] * w, xy[1] * w) else lineTo(xy[2 * i] * w, xy[2 * i + 1] * w); close() }
        drawPath(sol, SOL)
        // les murs, dressés vers le haut : ceux du fond d'abord
        val dresse = .085f * w
        for (i in (0 until n).sortedBy { xy[2 * it + 1] + xy[2 * ((it + 1) % n) + 1] }) {
            val b = (i + 1) % n; val a = Offset(xy[2 * i] * w, xy[2 * i + 1] * w); val z = Offset(xy[2 * b] * w, xy[2 * b + 1] * w)
            val son = if (vrai) sqrt((v[4 + 3 * i] * 2.2f).coerceIn(0f, 1f)) else 0f; val c = TEINTES[mat[i]]
            val pan = Path().apply { moveTo(a.x, a.y); lineTo(z.x, z.y); lineTo(z.x, z.y - dresse); lineTo(a.x, a.y - dresse); close() }
            if (mat[i] == Matiere.PORTE.ordinal) { drawPath(pan, NUIT, alpha = .75f); drawPath(pan, c, alpha = .15f + .6f * son) } else drawPath(pan, lerp(lerp(c, NUIT, .55f), c, son), alpha = .82f)
            drawLine(c, a - Offset(0f, dresse), z - Offset(0f, dresse), 1.4.dp.toPx(), StrokeCap.Round, alpha = .8f)
            drawLine(lerp(c, Color.White, son), a, z, (3f + 4f * son).dp.toPx(), StrokeCap.Round)
        }
        for (i in 0 until n) { val o = Offset(xy[2 * i] * w, xy[2 * i + 1] * w); drawCircle(NUIT, 7.dp.toPx(), o); drawCircle(Color.White, 4.5.dp.toPx(), o) }
        // le son qui court
        val t60 = .25f * 160f.pow(e.valeurs[ReglageLieu.DUREE.ordinal])
        val niv = v[1]; pouls[1] -= dt
        if (e.habitant != 0 && niv > .004f && niv > pouls[0] * 1.12f && pouls[1] <= 0) { pouls[1] = .14f; pouls[2] += .7f; eclats.semer(e.hx, e.hy, 9, .8f, pouls[2]) }
        pouls[0] += (dt * 5).coerceAtMost(1f) * (niv - pouls[0])
        eclats.avancer(dt, xy, mat, n, if (e.fige) 0f else 1.6f / t60.coerceIn(.8f, 9f))
        for (i in 0 until eclats.taille) { val vie = eclats.vie[i]; if (vie <= 0) continue; val o = Offset(eclats.x[i] * w, eclats.y[i] * w); drawLine(TEINTES[eclats.teinte[i]], o, o - Offset(eclats.vx[i], eclats.vy[i]) * (.035f * w), 2.2.dp.toPx(), StrokeCap.Round, alpha = vie.coerceIn(0f, 1f)) }
        if (e.habitant != 0) habitant(e.habitant, Offset(e.hx * w, e.hy * w), 15.dp.toPx() * (1 + 1.5f * niv.coerceAtMost(.25f)))
        tete(Offset(e.ox * w, e.oy * w), 13.dp.toPx())
    }
}

/** Toi, vu d'en haut : deux oreilles et un nez. */
private fun DrawScope.tete(o: Offset, r: Float) {
    drawCircle(NUIT, r * 1.55f, o, alpha = .45f)
    for (s in listOf(-1f, 1f)) drawOval(Color(0xFFE79A72), o + Offset(s * r * .98f - r * .24f, -r * .36f), Size(r * .48f, r * .72f))
    drawPath(Path().apply { moveTo(o.x - r * .26f, o.y - r * .85f); lineTo(o.x, o.y - r * 1.38f); lineTo(o.x + r * .26f, o.y - r * .85f); close() }, TETE)
    drawCircle(TETE, r, o); drawArc(Color(0xFF6B3A2A), 0f, 180f, true, o - Offset(r, r), Size(2 * r, 2 * r))
}
private fun DrawScope.habitant(h: Int, o: Offset, r: Float) {
    drawCircle(NUIT, r * 1.3f, o, alpha = .45f)
    if (h == 1) { drawCircle(Color(0xFFF0906B), r, o); drawOval(Color(0xFFC8344A), o - Offset(r * .66f, r * .40f), Size(r * 1.32f, r * .92f)); drawOval(Color(0xFF2B0914), o - Offset(r * .44f, r * .20f), Size(r * .88f, r * .52f)) }
    else { drawCircle(Color(0xFF2B6F69), r, o); for ((k, c) in listOf(0xFFF27F5E, 0xFFF7D062, 0xFFC9F2C0, 0xFF93CDF8, 0xFFE07DB8).withIndex()) { val a = k * 1.2566f - 1.57f; drawCircle(Color(c), r * .20f, o + Offset(cos(a), sin(a)) * (r * .58f)) } }
}

private fun DrawScope.icPiece(p: Piece, c: Color) {
    val h = size.height; val s = Stroke(1.8.dp.toPx(), join = StrokeJoin.Round)
    if (p == Piece.HASARD) { val o = Offset(size.width / 2 - h / 2, 0f); drawRoundRect(c, o, Size(h, h), CornerRadius(h * .2f), style = s); for ((x, y) in listOf(.3f to .3f, .5f to .5f, .7f to .7f)) drawCircle(c, h * .08f, o + Offset(h * x, h * y)); return }
    val l = p.coins(1f); val dx = size.width / 2 - h / 2
    drawPath(Path().apply { l.forEachIndexed { i, k -> if (i == 0) moveTo(dx + k.x * h, k.y * h) else lineTo(dx + k.x * h, k.y * h) }; close() }, c, style = s)
}
private fun DrawScope.icMur(m: Matiere, c: Color) {
    val w = size.width; val h = size.height; val e = 1.8.dp.toPx(); fun l(x: Float, y: Float, u: Float, v: Float) = drawLine(c, Offset(w * x, h * y), Offset(w * u, h * v), e, StrokeCap.Round)
    when (m) {
        Matiere.PIERRE -> { drawRoundRect(c, Offset(w * .14f, h * .1f), Size(w * .72f, h * .8f), CornerRadius(h * .08f), style = Stroke(e)); l(.14f, .5f, .86f, .5f); l(.5f, .1f, .5f, .5f); l(.34f, .5f, .34f, .9f); l(.68f, .5f, .68f, .9f) }
        Matiere.RIDEAU -> { l(.12f, .06f, .88f, .06f); for (k in 0..4) { val x = .18f + .16f * k; drawPath(Path().apply { moveTo(w * x, h * .1f); quadraticTo(w * (x + .07f), h * .5f, w * x, h * .95f) }, c, style = Stroke(e, cap = StrokeCap.Round)) } }
        Matiere.MONTE, Matiere.DESCEND -> {
            val s = if (m == Matiere.MONTE) 1f else -1f
            val y = { v: Float -> .5f - s * (v - .5f) }
            drawPath(Path().apply { moveTo(w * .12f, h * y(.05f)); for (k in 0..2) { lineTo(w * (.12f + .25f * k), h * y(.05f + .30f * (k + 1))); lineTo(w * (.12f + .25f * (k + 1)), h * y(.05f + .30f * (k + 1))) } }, c, style = Stroke(e, cap = StrokeCap.Round, join = StrokeJoin.Round)) }
        Matiere.ENVERS -> { drawPath(Path().apply { moveTo(w * .86f, h * .85f); cubicTo(w * .95f, h * .1f, w * .5f, h * .1f, w * .16f, h * .45f) }, c, style = Stroke(e, cap = StrokeCap.Round)); l(.16f, .45f, .22f, .08f); l(.16f, .45f, .44f, .58f) }
        Matiere.HARPE -> { l(.16f, .95f, .16f, .05f); l(.16f, .05f, .86f, .55f); l(.16f, .95f, .86f, .55f); for (k in 1..3) l(.16f + .15f * k, .05f + .107f * k, .16f + .15f * k, .95f - .086f * k) }
        Matiere.PORTE -> { drawPath(Path().apply { moveTo(w * .26f, h * .97f); lineTo(w * .26f, h * .42f); cubicTo(w * .26f, -h * .1f, w * .74f, -h * .1f, w * .74f, h * .42f); lineTo(w * .74f, h * .97f); close() }, c, style = Stroke(e, join = StrokeJoin.Round)); drawCircle(c, h * .07f, Offset(w * .63f, h * .58f)) }
    }
}
private fun DrawScope.icFrappe(f: Frappe, c: Color) {
    val w = size.width; val h = size.height; val e = 1.8.dp.toPx(); fun l(x: Float, y: Float, u: Float, v: Float) = drawLine(c, Offset(w * x, h * y), Offset(w * u, h * v), e, StrokeCap.Round)
    when (f) {
        Frappe.CLAQUE -> { drawRoundRect(c, Offset(w * .36f, h * .35f), Size(w * .13f, h * .6f), CornerRadius(h * .15f)); drawRoundRect(c, Offset(w * .52f, h * .35f), Size(w * .13f, h * .6f), CornerRadius(h * .15f)); l(.5f, 0f, .5f, .18f); l(.24f, .08f, .32f, .24f); l(.76f, .08f, .68f, .24f) }
        Frappe.GOUTTE -> drawPath(Path().apply { moveTo(w * .5f, 0f); cubicTo(w * .56f, h * .35f, w * .72f, h * .5f, w * .72f, h * .68f); cubicTo(w * .72f, h * 1.1f, w * .28f, h * 1.1f, w * .28f, h * .68f); cubicTo(w * .28f, h * .5f, w * .44f, h * .35f, w * .5f, 0f); close() }, c, style = Stroke(e))
        Frappe.CLOCHE -> { drawPath(Path().apply { moveTo(w * .24f, h * .78f); quadraticTo(w * .34f, h * .7f, w * .35f, h * .4f); quadraticTo(w * .37f, h * .05f, w * .5f, h * .05f); quadraticTo(w * .63f, h * .05f, w * .65f, h * .4f); quadraticTo(w * .66f, h * .7f, w * .76f, h * .78f); close() }, c, style = Stroke(e)); drawCircle(c, h * .09f, Offset(w * .5f, h * .93f)) }
        Frappe.MICRO -> { drawRoundRect(c, Offset(w * .39f, 0f), Size(w * .22f, h * .58f), CornerRadius(w * .11f)); drawArc(c, 0f, 180f, false, Offset(w * .27f, h * .12f), Size(w * .46f, h * .66f), style = Stroke(e, cap = StrokeCap.Round)); l(.5f, .78f, .5f, .98f) }
    }
}
private fun DrawScope.icFiger(c: Color) { val r = size.height * .48f; for (k in 0..2) { val a = k * 1.0472f + .5236f; val d = Offset(cos(a) * r, sin(a) * r); drawLine(c, center - d, center + d, 1.8.dp.toPx(), StrokeCap.Round); for (s in listOf(-1f, 1f)) drawCircle(c, 1.7.dp.toPx(), center + d * s) } }
private fun DrawScope.icVoix(c: Color) { val w = size.width; val h = size.height; drawOval(c, Offset(w * .12f, h * .12f), Size(w * .76f, h * .76f), style = Stroke(1.8.dp.toPx())); drawOval(c, Offset(w * .32f, h * .36f), Size(w * .36f, h * .28f)) }
private fun DrawScope.icRythme(c: Color) { val w = size.width; val h = size.height; for ((k, y) in listOf(0b1001 to .15f, 0b0100 to .5f, 0b1011 to .85f)) for (i in 0..3) { val o = Offset(w * (.17f + .22f * i), h * y); if (k shr (3 - i) and 1 == 1) drawCircle(c, h * .12f, o) else drawCircle(c, h * .045f, o) } }
private fun DrawScope.icSilence(c: Color) { val w = size.width; val h = size.height; val e = 1.8.dp.toPx(); drawPath(Path().apply { moveTo(w * .12f, h * .34f); lineTo(w * .28f, h * .34f); lineTo(w * .48f, h * .08f); lineTo(w * .48f, h * .92f); lineTo(w * .28f, h * .66f); lineTo(w * .12f, h * .66f); close() }, c, style = Stroke(e, join = StrokeJoin.Round)); drawLine(c, Offset(w * .64f, h * .32f), Offset(w * .88f, h * .68f), e, StrokeCap.Round); drawLine(c, Offset(w * .88f, h * .32f), Offset(w * .64f, h * .68f), e, StrokeCap.Round) }
