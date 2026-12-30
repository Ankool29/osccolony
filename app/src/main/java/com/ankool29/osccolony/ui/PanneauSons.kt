package com.ankool29.osccolony.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.ankool29.osccolony.Moteur
import com.ankool29.osccolony.modele.Boite
import com.ankool29.osccolony.modele.Reglage
import com.ankool29.osccolony.modele.Son
import com.ankool29.osccolony.modele.Usine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Choisir, mémoriser ou jeter un son. Les notes tenues continuent : on compare à l'oreille. */
@Composable
fun FenetreSons(e: Etat, boite: Boite, fermer: () -> Unit) {
    val portee = rememberCoroutineScope()
    var miens by remember { mutableStateOf(boite.noms()) }
    var nom by remember { mutableStateOf("") }
    var aJeter by remember { mutableStateOf<String?>(null) }
    var souci by remember { mutableStateOf<String?>(null) }
    fun jouer(f: () -> Son?) {
        aJeter = null
        portee.launch {
            val s = withContext(Dispatchers.Default) { f() }
            if (s == null) { souci = "Ce son ne se lit plus."; return@launch }
            e.passage?.cancel()
            s.valeurs.forEach { (r, v) -> e.regler(r, v) }
            e.octave = s.octave
            e.nomSon = s.nom
            withContext(Dispatchers.Default) { Moteur.sculpter(s.sculpture) }
        }
    }
    Dialog(fermer, DialogProperties(usePlatformDefaultWidth = false)) {
        val clavier = androidx.compose.ui.platform.LocalFocusManager.current // à demander ici : la fenêtre a le sien
        Column(Modifier.fillMaxWidth(.94f).fillMaxHeight(.82f).clip(RoundedCornerShape(18.dp)).background(Fond).padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(Modifier.height(48.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BasicTextField(nom, { nom = it.take(28).replace("\n", ""); souci = null }, Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(10.dp)).background(Creux).semantics { contentDescription = "Nom du son" },
                    textStyle = TextStyle(Encre, 16.sp), singleLine = true, cursorBrush = SolidColor(Luciole), keyboardOptions = KeyboardOptions(KeyboardCapitalization.Sentences, imeAction = androidx.compose.ui.text.input.ImeAction.Done), keyboardActions = androidx.compose.foundation.text.KeyboardActions { clavier.clearFocus() },
                    decorationBox = { champ -> Box(Modifier.padding(horizontal = 12.dp), Alignment.CenterStart) { if (nom.isEmpty()) Text("Nom du son actuel", color = Doux, fontSize = 16.sp, maxLines = 1); champ() } })
                val n = nom.trim()
                Petit(if (n in miens) "Remplacer" else "Mémoriser", n.isNotEmpty(), Modifier.width(112.dp), "Mémoriser", Creux, n.isNotEmpty()) {
                    clavier.clearFocus() // referme le clavier, qui cacherait la liste
                    portee.launch {
                        val valeurs = Reglage.entries.associateWith { e.valeurs[it.ordinal] }; val octave = e.octave
                        val ok = withContext(Dispatchers.IO) { runCatching { boite.garder(Son(n, valeurs, octave, FloatArray(Moteur.COTE * Moteur.COTE).also(Moteur::lireRepos))) }.isSuccess }
                        if (ok) { e.nomSon = n; nom = ""; miens = boite.noms(); souci = null } else souci = "Le son n'a pas pu être écrit. Libère de la place."
                    }
                }
            }
            souci?.let { Text(it, color = Abricot, fontSize = 13.sp) }
            LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                item { Text("Mes sons", color = Doux, fontSize = 14.sp) }
                if (miens.isEmpty()) item { Text("Aucun pour l'instant. Donne un nom au son actuel pour le garder.", color = Doux, fontSize = 14.sp, modifier = Modifier.padding(vertical = 6.dp)) }
                items(miens, key = { "m$it" }) { s ->
                    Row(Modifier.height(48.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        LigneSon(s, e.nomSon == s, Modifier.weight(1f)) { jouer { boite.ouvrir(s) } }
                        Petit(if (aJeter == s) "Sûr ?" else "Jeter", aJeter == s, Modifier.width(72.dp), "Jeter $s") { if (aJeter == s) { boite.jeter(s); miens = boite.noms(); aJeter = null } else aJeter = s }
                    }
                }
                item { Text("Sons d'origine", color = Doux, fontSize = 14.sp, modifier = Modifier.padding(top = 8.dp)) }
                items(Usine.sons.keys.toList(), key = { "u$it" }) { s -> LigneSon(s, e.nomSon == s, Modifier.fillMaxWidth().height(48.dp)) { jouer { Usine.sons.getValue(s)() } } }
            }
            Row(Modifier.height(46.dp)) { Petit("Fermer", false, Modifier.fillMaxWidth(), "Fermer", action = fermer) }
        }
    }
}

@Composable
private fun LigneSon(nom: String, actif: Boolean, m: Modifier, action: () -> Unit) =
    Box(m.fillMaxHeight().clip(RoundedCornerShape(10.dp)).background(if (actif) Abricot else Creux).clickable(onClick = action).padding(horizontal = 14.dp), contentAlignment = Alignment.CenterStart) {
        Text(nom, color = if (actif) Fond else Encre, fontSize = 16.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
