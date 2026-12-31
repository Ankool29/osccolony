package com.ankool29.osccolony.lieu

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

/** Même ordre et mêmes départs que lieu.h (vérifié par test). Ajouter seulement à la fin. */
enum class ReglageLieu(val nom: String, val depart: Float) {
    ECHELLE("Échelle", .45f),
    DUREE("Durée", .50f),
    LUMIERE("Clarté", .60f),
    RESPIRE("Respire", .0f),
    INTERVALLE("Intervalle", 1.0f),
    DIRECT("Direct", .50f),
    HABITANT("Habitant", .60f),
    VOLUME("Volume", .70f),
    ;

    fun lire(v: Float): String = when (this) {
        ECHELLE -> (2 * 75f.pow(v)).let { if (it < 10) "${(it * 10).roundToInt() / 10f} m" else "${it.roundToInt()} m" }
        DUREE -> "${(2.5f * 160f.pow(v)).roundToInt() / 10f} s"
        INTERVALLE -> "${1 + (11 * v).roundToInt()} ½ tons"
        else -> "${(v * 100).roundToInt()} %"
    }
}

/** Même ordre que lieu.h. */
enum class Matiere(val nom: String, val couleur: Long, val dit: String) {
    PIERRE("Pierre", 0xFFEFE4D0, "Un mur ordinaire : il renvoie tout."),
    RIDEAU("Rideau", 0xFFC2577F, "Il étouffe le son."),
    MONTE("Monte", 0xFFFFC857, "Chaque écho en repart plus haut."),
    DESCEND("Descend", 0xFF57C4E5, "Chaque écho en repart plus bas."),
    ENVERS("Envers", 0xFFB59CFF, "Il renvoie le son à l'envers."),
    HARPE("Harpe", 0xFF8EE08A, "Il chante une note : plus le mur est court, plus elle est aiguë."),
    PORTE("Porte", 0xFFFF7D5C, "Le son entre par une porte et sort par l'autre. Seule, elle donne sur le vide."),
}

/** Même ordre que lieu.h. */
enum class Frappe(val nom: String) { CLAQUE("Claque"), GOUTTE("Goutte"), CLOCHE("Cloche"), MICRO("Micro") }

enum class GroupeLieu(val nom: String, val reglages: List<ReglageLieu>) {
    PIECES("Pièces", emptyList()),
    MURS("Murs", emptyList()),
    SONS("Sons", emptyList()),
    ESPACE("Espace", listOf(ReglageLieu.ECHELLE, ReglageLieu.DUREE, ReglageLieu.LUMIERE, ReglageLieu.RESPIRE, ReglageLieu.INTERVALLE)),
    MELANGE("Mélange", listOf(ReglageLieu.DIRECT, ReglageLieu.HABITANT, ReglageLieu.VOLUME)),
}

const val MURS = 10
const val VUE = 2 + 3 * MURS

class Coin(val x: Float, val y: Float, val mur: Matiere)

/** Une pièce toute faite ; y va de 0 à la hauteur de la vue, en largeurs. */
enum class Piece(val nom: String, val echelle: Float, val duree: Float) {
    CHAMBRE("Chambre", .40f, .42f), COULOIR("Couloir", .72f, .66f), ESCALIER("Escalier", .62f, .66f), ETOILE("Étoile", .55f, .62f), GROTTE("Grotte", .86f, .74f), HASARD("Hasard", -1f, -1f);

    fun coins(haut: Float, d: Random = Random): List<Coin> {
        val m = haut / 2; val p = Matiere.PIERRE
        fun tour(n: Int, r: (Int) -> Float, a0: Float = -PI.toFloat() / 2, mur: (Int) -> Matiere) = List(n) { val a = a0 + it * 2 * PI.toFloat() / n; Coin(.5f + r(it) * cos(a), m + r(it) * sin(a) * (haut / 1.05f).coerceIn(.8f, 1.35f), mur(it)) }
        return when (this) {
            CHAMBRE -> listOf(Coin(.14f, haut * .24f, p), Coin(.86f, haut * .24f, p), Coin(.86f, haut * .78f, p), Coin(.14f, haut * .78f, p))
            COULOIR -> listOf(Coin(.34f, haut * .12f, Matiere.PORTE), Coin(.66f, haut * .12f, p), Coin(.66f, haut * .92f, Matiere.PORTE), Coin(.34f, haut * .92f, p))
            ESCALIER -> tour(6, { .40f }) { if (it % 2 == 0) Matiere.MONTE else p }
            ETOILE -> tour(10, { if (it % 2 == 0) .43f else .22f }) { if (it % 2 == 0) Matiere.HARPE else p }
            GROTTE -> listOf(Coin(.22f, haut * .16f, p), Coin(.60f, haut * .10f, Matiere.DESCEND), Coin(.90f, haut * .30f, p), Coin(.74f, haut * .52f, Matiere.ENVERS), Coin(.92f, haut * .80f, p), Coin(.44f, haut * .93f, Matiere.DESCEND), Coin(.08f, haut * .72f, p), Coin(.24f, haut * .46f, p))
            HASARD -> { val n = 4 + d.nextInt(6); tour(n, { .20f + .24f * d.nextFloat() }, d.nextFloat() * 6) { if (d.nextFloat() < .4f) p else Matiere.entries[1 + d.nextInt(6)] } }
        }
    }
}

/** Distance d'un point au segment, et où il tombe dessus (0 à 1). */
fun versMur(px: Float, py: Float, ax: Float, ay: Float, bx: Float, by: Float): Pair<Float, Float> {
    val vx = bx - ax; val vy = by - ay; val u = (((px - ax) * vx + (py - ay) * vy) / (vx * vx + vy * vy + 1e-9f)).coerceIn(0f, 1f)
    return hypot(px - ax - u * vx, py - ay - u * vy) to u
}

fun List<Coin>.enTexte() = joinToString(";") { "${it.x},${it.y},${it.mur.name}" }
fun coinsDe(t: String?): List<Coin>? = t?.split(';')?.map { c ->
    val m = c.split(','); val x = m.getOrNull(0)?.toFloatOrNull(); val y = m.getOrNull(1)?.toFloatOrNull(); val q = Matiere.entries.find { it.name == m.getOrNull(2) }
    if (x == null || y == null || q == null || !x.isFinite() || !y.isFinite()) return null
    Coin(x, y, q)
}?.takeIf { it.size in 3..MURS }

/** Des grains de son qui rebondissent dans la pièce, pour voir ce qu'on entend. */
class Eclats(private val n: Int = 220) {
    val x = FloatArray(n); val y = FloatArray(n); val vx = FloatArray(n); val vy = FloatArray(n); val vie = FloatArray(n); val teinte = IntArray(n)
    val taille get() = n
    private var suivant = 0
    fun semer(px: Float, py: Float, combien: Int, force: Float, depart: Float) = repeat(combien) { k ->
        val i = suivant; suivant = (suivant + 1) % n; val a = depart + k * 2 * PI.toFloat() / combien
        x[i] = px; y[i] = py; vx[i] = cos(a) * VITESSE; vy[i] = sin(a) * VITESSE; vie[i] = force; teinte[i] = 0
    }
    /** [c] : x, y des coins ; [m] : matières. La vie baisse de [perte] par seconde. */
    fun avancer(dt: Float, c: FloatArray, m: IntArray, nb: Int, perte: Float) {
        for (i in 0 until n) {
            if (vie[i] <= 0) continue
            vie[i] -= perte * dt
            val nx = x[i] + vx[i] * dt; val ny = y[i] + vy[i] * dt
            var touche = -1; var ou = 2f; var long = 0f
            for (k in 0 until nb) { // le premier mur croisé
                val b = (k + 1) % nb; val ex = c[2 * b] - c[2 * k]; val ey = c[2 * b + 1] - c[2 * k + 1]; val dx = nx - x[i]; val dy = ny - y[i]
                val det = dx * ey - dy * ex; if (kotlin.math.abs(det) < 1e-9f) continue
                val t = ((c[2 * k] - x[i]) * ey - (c[2 * k + 1] - y[i]) * ex) / det; val s = ((c[2 * k] - x[i]) * dy - (c[2 * k + 1] - y[i]) * dx) / det
                if (t in 0f..1f && s in 0f..1f && t < ou) { ou = t; touche = k; long = s }
            }
            if (touche < 0) { x[i] = nx; y[i] = ny; if (nx < -.3f || nx > 1.3f || ny < -.3f || ny > 3f) vie[i] = 0f; continue }
            val b = (touche + 1) % nb; val ex = c[2 * b] - c[2 * touche]; val ey = c[2 * b + 1] - c[2 * touche + 1]; val l = hypot(ex, ey) + 1e-6f; val tx = ex / l; val ty = ey / l
            val le = vx[i] * tx + vy[i] * ty; val tr = -vx[i] * ty + vy[i] * tx // le long du mur, et en travers
            teinte[i] = m[touche]
            when (m[touche]) {
                Matiere.RIDEAU.ordinal -> vie[i] *= .35f
                Matiere.PORTE.ordinal -> {
                    var q = b; while (q != touche && m[q] != Matiere.PORTE.ordinal) q = (q + 1) % nb
                    if (q == touche) { vie[i] = 0f; continue }
                    val z = (q + 1) % nb; val fx = c[2 * z] - c[2 * q]; val fy = c[2 * z + 1] - c[2 * q + 1]; val f = hypot(fx, fy) + 1e-6f; val ux = fx / f; val uy = fy / f
                    // il ressort en face, vers l'intérieur
                    vx[i] = -le * ux + tr * uy; vy[i] = -le * uy - tr * ux
                    x[i] = c[2 * q] + (1 - long) * fx + vx[i] * .004f; y[i] = c[2 * q + 1] + (1 - long) * fy + vy[i] * .004f
                    continue
                }
            }
            if (m[touche] == Matiere.ENVERS.ordinal) { vx[i] = -vx[i]; vy[i] = -vy[i] } else { vx[i] = le * tx + tr * ty; vy[i] = le * ty - tr * tx }
        }
    }
    companion object { const val VITESSE = .75f }
}
