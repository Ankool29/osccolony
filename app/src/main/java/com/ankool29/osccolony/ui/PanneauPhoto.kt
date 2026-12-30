package com.ankool29.osccolony.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.ankool29.osccolony.Moteur
import com.ankool29.osccolony.modele.Atelier
import com.ankool29.osccolony.modele.Lecture
import com.ankool29.osccolony.modele.Photo
import com.ankool29.osccolony.modele.Trouvaille
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Une photo en cours de lecture. La sculpture d'avant est gardée pour pouvoir annuler. */
class EtatPhoto(val avant: FloatArray) {
    var image by mutableStateOf<ImageBitmap?>(null)
    var photo: Photo? = null
    var mode by mutableStateOf(Lecture.RELIEF)
    var trouve by mutableStateOf<Trouvaille?>(null)
    var message by mutableStateOf("Une photo contrastée aux formes simples marche le mieux.")
    val deja = mutableMapOf<Lecture, Trouvaille>()
}

private fun ouvrir(c: Context, u: Uri): Bitmap =
    ImageDecoder.decodeBitmap(ImageDecoder.createSource(c.contentResolver, u)) { d, info, _ ->
        d.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
        val g = maxOf(info.size.width, info.size.height).toFloat(); val f = 512f / g
        d.setTargetSize(maxOf(32, (info.size.width * f).toInt()), maxOf(32, (info.size.height * f).toInt()))
    }

@Composable
fun PanneauPhoto(e: Etat, p: EtatPhoto, m: Modifier) {
    val contexte = LocalContext.current
    val portee = rememberCoroutineScope()
    fun lire(mode: Lecture) {
        val photo = p.photo ?: return
        p.mode = mode
        portee.launch {
            // une photo inattendue ne doit jamais fermer l'app
            val t = p.deja[mode] ?: withContext(Dispatchers.Default) { runCatching { Atelier.lire(photo, mode) }.getOrNull() }?.also { p.deja[mode] = it }
            if (t == null) { if (p.mode == mode) p.message = "${mode.nom} n'a rien donné sur cette photo. Essaie une autre lecture."; return@launch }
            if (p.mode != mode || e.photo !== p) return@launch // un autre mode a été choisi entre-temps
            p.trouve = t
            p.message = t.texte
            withContext(Dispatchers.Default) { Moteur.sculpter(t.sculpture) }
        }
    }
    fun recevoir(u: Uri?) {
        if (u == null) return
        portee.launch {
            p.message = "Lecture de la photo…"
            val b = withContext(Dispatchers.IO) { runCatching { ouvrir(contexte, u) }.getOrNull() }
            if (b == null) { p.message = "Cette photo ne s'ouvre pas. Essaies-en une autre."; return@launch }
            val px = IntArray(b.width * b.height); b.getPixels(px, 0, b.width, 0, 0, b.width, b.height)
            p.photo = Photo(px, b.width, b.height)
            p.deja.clear()
            p.trouve = null
            p.image = b.asImageBitmap()
            lire(p.mode)
        }
    }
    val fichier = remember { File(contexte.cacheDir, "photos").apply { mkdirs() }.resolve("prise.jpg") }
    val prise = remember { FileProvider.getUriForFile(contexte, contexte.packageName + ".photos", fichier) }
    val galerie = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { recevoir(it) }
    val appareil = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { if (it) recevoir(prise) }

    Row(m.clip(RoundedCornerShape(12.dp)).background(Creux).padding(8.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(Modifier.fillMaxHeight().aspectRatio(.85f).clip(RoundedCornerShape(8.dp)).background(Fond), contentAlignment = Alignment.Center) {
            val i = p.image
            if (i == null) Text("Photo", color = Doux, fontSize = 13.sp)
            else Box(if (i.width * 1f / i.height > .85f) Modifier.fillMaxWidth().aspectRatio(i.width * 1f / i.height) else Modifier.fillMaxHeight().aspectRatio(i.width * 1f / i.height)) {
                Image(i, "Photo choisie", Modifier.fillMaxSize(), contentScale = ContentScale.FillBounds)
                Canvas(Modifier.fillMaxSize()) {
                    val t = p.trouve?.trace ?: return@Canvas
                    if (t.isEmpty()) return@Canvas
                    val c = Path(); t.forEachIndexed { k, (x, y) -> if (k == 0) c.moveTo(x * size.width, y * size.height) else c.lineTo(x * size.width, y * size.height) }
                    drawPath(c, Fond, style = Stroke(4.dp.toPx())); drawPath(c, Luciole, style = Stroke(2.dp.toPx()))
                }
            }
        }
        Column(Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Petit("Appareil photo", false, Modifier.weight(1.3f), "Appareil photo", Fond) { runCatching { appareil.launch(prise) }.onFailure { p.message = "Aucun appareil photo disponible" } }
                Petit("Galerie", false, Modifier.weight(1f), "Galerie", Fond) { galerie.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }
            }
            Lecture.entries.chunked(2).forEach { rang ->
                Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    rang.forEach { l -> Petit(l.nom, p.image != null && p.mode == l, Modifier.weight(1f), l.nom, Fond, p.image != null) { lire(l) } }
                }
            }
            Text(p.message, color = Doux, fontSize = 12.sp, lineHeight = 15.sp, maxLines = 2, minLines = 2, overflow = TextOverflow.Ellipsis)
            Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Petit("Annuler", false, Modifier.weight(1f), "Annuler la photo", Fond) { val touche = p.trouve != null; e.photo = null; if (touche) portee.launch(Dispatchers.Default) { Moteur.sculpter(p.avant) } }
                Petit("Garder", p.trouve != null, Modifier.weight(1f), "Garder la photo", Fond, p.trouve != null) { e.photo = null }
            }
        }
    }
}
