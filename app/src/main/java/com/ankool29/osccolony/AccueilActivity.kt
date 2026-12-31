package com.ankool29.osccolony

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ankool29.osccolony.biotope.BiotopeActivity
import com.ankool29.osccolony.forme.FormeActivity
import com.ankool29.osccolony.gosier.GosierActivity
import com.ankool29.osccolony.jardin.JardinActivity
import com.ankool29.osccolony.lieu.LieuActivity
import com.ankool29.osccolony.sable.SableActivity
import com.ankool29.osccolony.ui.Encre
import com.ankool29.osccolony.ui.Fond
import com.ankool29.osccolony.ui.Luciole
import kotlin.math.cos
import kotlin.math.sin

/** Retour direct à l'accueil, même si l'on vient d'un autre instrument. */
fun android.app.Activity.allerAccueil() { startActivity(Intent(this, AccueilActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)) }

/** Verse un son dans Sable et y va. */
fun android.app.Activity.versSable(s: com.ankool29.osccolony.sable.SonBrut) {
    com.ankool29.osccolony.sable.Passerelle.deposer(s)
    startActivity(Intent(this, SableActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP))
}

/** L'accueil : une porte par instrument. Un nouveau concept s'ajoute ici. */
class AccueilActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(androidx.activity.SystemBarStyle.dark(0), androidx.activity.SystemBarStyle.dark(0))
        fun aller(c: Class<*>) = startActivity(Intent(this, c))
        setContent {
            Column(Modifier.fillMaxSize().background(Fond).safeDrawingPadding().padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Atelier sonore", color = Encre, fontSize = 26.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(start = 4.dp, top = 4.dp))
                Porte("Sable", "Un son brisé en grains qui tombent et coulent", Color(0xFFE9A763), Color(0xFF2A1509), { sable() }) { aller(SableActivity::class.java) }
                Porte("Osc Colony", "Une membrane à sculpter, une colonie qui la chante", Color(0xFF6E3B86), Encre, { colonie() }) { aller(ColonieActivity::class.java) }
                Porte("Gosier", "Une bouche à sculpter, qui chante et qui parle", Color(0xFFC8344A), Encre, { gosier() }) { aller(GosierActivity::class.java) }
                Porte("Biotope", "Des rythmes vivants qui naissent, mangent et mutent", Color(0xFF2B6F69), Encre, { biotope() }) { aller(BiotopeActivity::class.java) }
                Porte("Jardin", "Des plantes dont la forme est la mélodie", Color(0xFF8CCB9B), Fond, { jardin() }) { aller(JardinActivity::class.java) }
                Porte("Lieu impossible", "Une pièce à dessiner, où l'écho triche", Color(0xFF2F55C8), Encre, { lieu() }) { aller(LieuActivity::class.java) }
                Porte("Forme et matière", "Dessine ou scanne un objet, frappe-le", Color(0xFFB9772F), Color(0xFF1D0F02), { forme() }) { aller(FormeActivity::class.java) }
            }
        }
    }
}

@Composable
private fun ColumnScope.Porte(nom: String, texte: String, fond: Color, encre: Color, dessin: DrawScope.() -> Unit, action: () -> Unit) =
    Box(Modifier.weight(1f).fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(fond).clickable(onClick = action).semantics { contentDescription = nom }) {
        // le dessin reste sous le texte, calé en bas à droite
        Canvas(Modifier.fillMaxSize()) { if (nom == "Sable") dessin() else scale(.70f, .70f, Offset(size.width, size.height)) { dessin() } }
        Column(Modifier.align(Alignment.TopStart).padding(horizontal = 16.dp, vertical = 10.dp)) {
            Text(nom, color = encre, fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
            Text(texte, color = encre, fontSize = 13.sp)
        }
    }

private fun DrawScope.sable() {
    val c = listOf(0xFFF6D28B, 0xFFC2587F, 0xFF7560A8, 0xFFFBE7BC, 0xFFDD6C68).map { Color(it) }; val r = size.height * .034f
    for (i in 0 until 170) { val u = ((i * .618034f) % 1f); val x = u * size.width; val pente = size.height * (.18f + .16f * sin(u * 3.4f + .4f)); val y = size.height - ((i * .7548777f) % 1f) * pente; drawCircle(c[i % 5], r, Offset(x, y)) }
    for (i in 0..8) drawCircle(c[(i * 3) % 5], r, Offset(size.width * (.80f + .018f * sin(i * 2.3f)), size.height * (.06f + .062f * i)))
}
private fun DrawScope.colonie() {
    val o = Offset(size.width * .73f, size.height * 1.02f)
    drawCircle(Color(0xFFC75F76), size.height * .34f, Offset(size.width * .52f, size.height * .95f), alpha = .8f); drawCircle(Color(0xFF231A4A), size.height * .30f, Offset(size.width * .93f, size.height * .62f), alpha = .8f)
    val r = size.height * .55f; drawCircle(Luciole, r, o, style = Stroke(2.dp.toPx()))
    for (a in listOf(3.35f, 3.6f, 3.72f, 4.4f, 4.95f, 5.1f, 5.7f)) { val p = o + Offset(cos(a) * r, sin(a) * r); drawCircle(Luciole, 11.dp.toPx(), p, alpha = .3f); drawCircle(Color.White, 4.dp.toPx(), p) }
}
private fun DrawScope.gosier() {
    val w = size.width; val h = size.height; val o = Offset(w * .78f, h * .71f); val l = Size(w * .34f, h * .44f)
    drawOval(Color(0xFFF0906B), o - Offset(l.width / 2, l.height / 2), l); val d = Size(l.width * .74f, l.height * .62f)
    drawOval(Color(0xFF2B0914), o - Offset(d.width / 2, d.height / 2), d); drawOval(Color(0xFFE86A80), o + Offset(-d.width * .28f, d.height * .10f), Size(d.width * .56f, d.height * .36f))
    for (k in 1..3) drawArc(Encre, 150f, 60f, false, o - Offset(l.width * (.5f + .13f * k), l.height * (.5f + .13f * k)), Size(l.width * (1 + .26f * k), l.height * (1 + .26f * k)), alpha = 1f / k, style = Stroke(2.dp.toPx()))
}
private fun DrawScope.biotope() {
    val c = listOf(0xFFF27F5E, 0xFFF7D062, 0xFFC9F2C0, 0xFF93CDF8, 0xFFE07DB8).map { Color(it) }; val h = size.height
    for ((i, q) in listOf(Triple(.78f, .70f, .16f), Triple(.55f, .80f, .11f), Triple(.62f, .54f, .06f), Triple(.94f, .56f, .07f), Triple(.34f, .84f, .07f)).withIndex()) {
        val o = Offset(size.width * q.first, h * q.second); val r = h * q.third
        drawCircle(c[i], r, o); val m = intArrayOf(0x2511, 0x1010, 0x5455, 0x4908, 0x2448)[i]
        for (k in 0 until 16) if (m shr k and 1 == 1) { val a = k * .3927f - 1.5708f; drawCircle(c[i], 2.6.dp.toPx(), o + Offset(cos(a), sin(a)) * (r * 1.4f + 3.dp.toPx())) }
    }
}
private fun DrawScope.jardin() {
    val w = size.width; val h = size.height; val t = Color(0xFF2F6E45); val e = 3.4.dp.toPx(); val rond = androidx.compose.ui.graphics.StrokeCap.Round
    drawCircle(Color(0xFFFFE08A), h * .16f, Offset(w * .60f, h * .42f))
    for ((q, c) in listOf(Triple(.70f, .62f, -.10f) to 0xFFF0476F, Triple(.82f, .30f, .06f) to 0xFFFFF1B8, Triple(.93f, .52f, -.05f) to 0xFFFF9A4D)) {
        val (x, y, p) = q; val a = Offset(w * x, h); val b = Offset(w * x + h * p, h * y); drawLine(t, a, b, e, rond)
        for (k in 1..2) { val m = a + (b - a) * (k * .32f); val z = m + Offset(h * (if (k == 1) .20f else -.18f), -h * .14f); drawLine(t, m, z, e, rond); drawCircle(Color(0xFF4E9A5B), h * .055f, z) }
        for (k in 0..4) drawCircle(Color(c), h * .055f, b + Offset(cos(k * 1.2566f), sin(k * 1.2566f)) * (h * .06f)); drawCircle(Color(0xFFFFFFFF), h * .035f, b)
    }
}
private fun DrawScope.lieu() {
    val w = size.width; val h = size.height; val o = Offset(w * .78f, h * .66f); val c = listOf(0xFFEFE4D0, 0xFFFFC857, 0xFFFF7D5C, 0xFF8EE08A).map { Color(it) }
    // une pièce dans une pièce dans une pièce
    for (k in 0..3) { val a0 = .35f * k + .5f; val r = h * (.40f - .09f * k); val p = List(5) { val a = a0 + it * 1.25664f; o + Offset(cos(a) * r * 1.5f, sin(a) * r) }
        drawPath(Path().apply { p.forEachIndexed { i, q -> if (i == 0) moveTo(q.x, q.y) else lineTo(q.x, q.y) }; close() }, if (k % 2 == 0) Color(0xFF0E1840) else Color(0xFF24408E)); for (i in 0..4) drawLine(c[(i * i + k) % 4], p[i], p[(i + 1) % 5], 2.4.dp.toPx(), androidx.compose.ui.graphics.StrokeCap.Round) }
}
private fun DrawScope.forme() {
    val w = size.width; val h = size.height
    fun objet(dy: Float) = Path().apply { moveTo(w * .42f, h * .74f + dy); cubicTo(w * .55f, h * .42f + dy, w * .66f, h * .36f + dy, w * .78f, h * .40f + dy); cubicTo(w * .98f, h * .46f + dy, w * .98f, h * .92f + dy, w * .78f, h * .96f + dy); cubicTo(w * .62f, h * .99f + dy, w * .55f, h * .84f + dy, w * .42f, h * .74f + dy); close() }
    drawPath(objet(h * .155f), Color(0xFF7D4B13)); drawPath(objet(h * .12f), Color(0xFFF7CF85))
    for (k in 1..3) drawCircle(Color(0xFF1D0F02), h * .07f * k, Offset(w * .78f, h * .78f), alpha = 1f / k, style = Stroke(2.dp.toPx()))
}
