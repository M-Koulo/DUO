package com.mkoulo.duo

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import androidx.lifecycle.compose.LifecycleResumeEffect
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.delay

const val COPYRIGHT = "© 2026 MKOULO – Tous droits réservés.\nApplication développée et propriété de MKOULO.\nCréateur : Abdoul Magid."
fun dateFr(j: String): String = LocalDate.parse(j).format(DateTimeFormatter.ofPattern("EEEE d MMMM yyyy", Locale.FRANCE))

@Composable fun Logo(t: Dp) = Image(painterResource(R.drawable.logo), "Logo MKOULO", Modifier.size(t).clip(RoundedCornerShape(24.dp)))

@Composable fun Splash() = Box(Modifier.fillMaxSize().background(Color.White).safeDrawingPadding().padding(24.dp)) {
    Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
        Logo(260.dp); Text("MKOULO 5/90 DUO", color = Orange, fontSize = 24.sp, fontWeight = FontWeight.Bold)
    }
    Text(COPYRIGHT, Modifier.align(Alignment.BottomCenter), color = Color.Gray, fontSize = 11.sp, textAlign = TextAlign.Center)
}

@Composable fun Ligne(numeros: List<Int?>) = BoxWithConstraints(Modifier.fillMaxWidth()) {
    val t = minOf((maxWidth - 32.dp) / 5, 60.dp)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)) {
        numeros.forEach { n ->
            Box(Modifier.size(t).shadow(4.dp, CircleShape)
                .background(Brush.radialGradient(listOf(Color(0xFF2FBF6B), Vert, Color(0xFF065C2E))), CircleShape),
                Alignment.Center) {
                Text(n?.let { "%02d".format(it) } ?: "?", color = Color.White, fontWeight = FontWeight.Bold, fontSize = (t.value * .36f).sp)
            }
        }
    }
}

@Composable fun Carte(contenu: @Composable ColumnScope.() -> Unit) =
    ElevatedCard(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp), content = contenu)
    }

@Composable fun Page(contenu: @Composable ColumnScope.() -> Unit) = Column(
    Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
    Arrangement.spacedBy(14.dp), Alignment.CenterHorizontally, contenu)

@Composable fun App(vm: MainViewModel) {
    var onglet by rememberSaveable { mutableIntStateOf(0) }
    val tirages by vm.tirages.collectAsState()
    val menu = listOf("Accueil" to Icons.Filled.Home, "Historique" to Icons.Filled.DateRange,
        "Statistiques" to Icons.Filled.Star, "Paramètres" to Icons.Filled.Settings)
    Scaffold(bottomBar = {
        NavigationBar { menu.forEachIndexed { i, (nom, ic) ->
            NavigationBarItem(onglet == i, { onglet = i }, { Icon(ic, null) }, label = { Text(nom, maxLines = 1, fontSize = 11.sp) })
        } }
    }) { p ->
        Box(Modifier.padding(p)) {
            when (onglet) {
                0 -> Accueil(vm, tirages)
                1 -> Historique(tirages)
                2 -> Statistiques(tirages)
                else -> Parametres(vm)
            }
        }
    }
}

@Composable fun Accueil(vm: MainViewModel, tirages: List<Tirage>) {
    var jour by remember { mutableStateOf(LocalDate.now().toString()) }
    LifecycleResumeEffect(Unit) { jour = LocalDate.now().toString(); onPauseOrDispose {} }
    LaunchedEffect(Unit) { while (true) { delay(10_000); jour = LocalDate.now().toString() } }
    val t = tirages.firstOrNull { it.jour == jour }
    var anim by remember { mutableStateOf(false) }
    var defile by remember { mutableStateOf(List<Int?>(10) { null }) }
    LaunchedEffect(anim) {
        if (anim) { repeat(20) { defile = List(10) { (1..90).random() }; delay(80) }; vm.generer(); delay(150); anim = false }
    }
    val rebond by animateFloatAsState(if (anim) .92f else 1f, spring(Spring.DampingRatioHighBouncy), label = "rebond")
    Page {
        Logo(130.dp)
        Text(dateFr(jour))
        listOf(t?.ligne1, t?.ligne2).forEachIndexed { i, l ->
            Carte {
                Text("Ligne ${i + 1}", fontWeight = FontWeight.SemiBold)
                Box(Modifier.scale(rebond)) {
                    Ligne(if (anim) defile.subList(i * 5, i * 5 + 5) else l?.let { t!!.numeros(it) } ?: List(5) { null })
                }
            }
        }
        Button({ anim = true }, Modifier.fillMaxWidth().height(56.dp), enabled = t == null && !anim) {
            Text("GÉNÉRER MES 2 TIRAGES", fontWeight = FontWeight.Bold)
        }
        Text("Tirages aujourd'hui : ${if (t == null) 0 else 2} / 2", color = Vert)
        if (t != null) Text("Générés à ${t.heure}. Revenez demain.")
    }
}

@Composable fun Historique(tirages: List<Tirage>) {
    if (tirages.isEmpty()) Page { Text("Aucun tirage. Générez le premier depuis l'accueil.") }
    else LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        items(tirages, key = { it.jour }) { t ->
            Carte { Text("${dateFr(t.jour)} à ${t.heure}"); Ligne(t.numeros(t.ligne1)); Ligne(t.numeros(t.ligne2)) }
        }
    }
}

@Composable fun Statistiques(tirages: List<Tirage>) {
    val compte = tirages.flatMap { it.numeros(it.ligne1) + it.numeros(it.ligne2) }.groupingBy { it }.eachCount()
    val tri = (1..90).map { it to (compte[it] ?: 0) }.sortedByDescending { it.second }
    val max = maxOf(1, tri.first().second)
    var tout by rememberSaveable { mutableStateOf(false) }
    Page {
        Text("Ces statistiques décrivent le passé. Elles ne permettent pas de prédire les prochains résultats.")
        if (tirages.isEmpty()) Text("Générez un tirage pour voir les fréquences.") else {
            listOf("Les plus générés" to tri.take(10), "Les moins générés" to tri.takeLast(10).reversed()).plus(
                if (tout) listOf("Tous les numéros" to tri.sortedBy { it.first }) else emptyList()
            ).forEach { (titre, liste) ->
                Carte {
                    Text(titre, fontWeight = FontWeight.Bold)
                    liste.forEach { (n, f) ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("%02d".format(n), Modifier.width(32.dp))
                            LinearProgressIndicator({ f.toFloat() / max }, Modifier.weight(1f).height(8.dp), color = Vert)
                            Text("$f", Modifier.width(36.dp), textAlign = TextAlign.End)
                        }
                    }
                }
            }
            TextButton({ tout = !tout }) { Text(if (tout) "Masquer la liste complète" else "Voir les 90 numéros") }
        }
    }
}

@Composable fun Parametres(vm: MainViewModel) {
    val sombre by vm.sombre.collectAsState()
    Page {
        Carte { Row(verticalAlignment = Alignment.CenterVertically) { Text("Mode sombre", Modifier.weight(1f)); Switch(sombre, vm::theme) } }
        listOf(
            "À propos" to "MKOULO 5/90 DUO génère chaque jour deux combinaisons de 5 numéros parmi 90. Ce n'est pas un jeu d'argent et aucun gain n'est promis.\n\n$COPYRIGHT",
            "Politique de confidentialité" to "L'application fonctionne hors ligne. Elle ne collecte ni ne transmet aucune donnée personnelle. L'historique reste sur votre téléphone et disparaît à la désinstallation.",
            "Conditions d'utilisation" to "Usage personnel uniquement. Les numéros sont aléatoires, sans garantie de résultat. L'éditeur n'est pas responsable des mises ou pertes liées à leur utilisation.",
            "Propriété intellectuelle" to "Éditeur : MKOULO. Toute reproduction ou redistribution non autorisée du code ou des éléments graphiques est interdite."
        ).forEach { (titre, texte) -> Carte { Text(titre, fontWeight = FontWeight.Bold); Text(texte) } }
        Text("Version ${"1.0.0"}")
        Text(COPYRIGHT, fontSize = 12.sp, textAlign = TextAlign.Center)
    }
}
