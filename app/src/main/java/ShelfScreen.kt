package io.github.aidem12.caratulas

import android.content.Context
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/** The faces the watch has inside, as it last told. */
object Shelf {
    var faces by mutableStateOf<List<Installed>?>(null)
        private set
    /** What is being done, and to which face (none: only reading the list). */
    var doing by mutableStateOf<Pair<String, String?>?>(null)
        private set
    var trouble by mutableStateOf<Pair<String, Need>?>(null)
        private set
    private var job: Job? = null

    fun stale() { faces = null }
    fun load(c: Context) = run(c, "Reading watch faces…", null) { it.installed() }
    fun show(c: Context, f: Installed) = run(c, "Applying to the watch…", f.id) { it.show(f) }
    fun remove(c: Context, f: Installed) = run(c, "Removing from watch…", f.id) { it.remove(f) }

    private fun run(c: Context, what: String, id: String?, work: (WatchLink) -> List<Installed>) {
        if (job?.isActive == true) return
        val app = c.applicationContext
        job = Studio.scope.launch {
            doing = what to id; trouble = null
            try { faces = Watch.visit(app, work) }
            catch (e: CancellationException) { throw e }
            catch (e: Watch.Stop) { trouble = e.message!! to e.need }
            catch (e: Refused) { trouble = e.message!! to Need.Retry }
            catch (e: Exception) { Log.w(Watch.TAG, "watch faces", e); trouble = "Connection to the watch was lost." to Need.Retry }
            finally { doing = null }
        }
    }
}

/** What is inside the watch: to put another one on or to make room. */
@Composable
fun ShelfScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var deleting by remember { mutableStateOf<Installed?>(null) }
    LaunchedEffect(Unit) { Shelf.load(context) }
    val doing = Shelf.doing
    val all = Shelf.faces
    Column(Modifier.fillMaxSize().statusBarsPadding().verticalScroll(rememberScrollState()).navigationBarsPadding().padding(bottom = 24.dp)) {
        BackRow("Faces", onBack = onBack)
        Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(Modifier.fillMaxWidth().padding(start = 4.dp).enter(0), verticalAlignment = Alignment.CenterVertically) {
                Text("On the watch", fontSize = 34.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
                Pill("Refresh", Icons.Refresh, busy = doing != null) { Shelf.load(context) }
            }
            Shelf.trouble?.let { (reason, need) -> Trouble(reason, need, onRetry = { Shelf.load(context) }) }
            if (all == null) { if (doing != null) Text(doing.first, color = Palette.Sub, fontSize = 15.sp, modifier = Modifier.padding(start = 4.dp)); return@Column }
            val (own, others) = all.partition { it.factory }.let { (a, b) -> b to a }
            Title("Downloaded (${own.size} of ${Watch.ROOM})")
            if (own.size >= Watch.ROOM) Note("The watch is full: it won't accept more until you delete one." + if (own.any { it.id == Watch.ID }) " Faces sent from this app always replace the same slot." else "")
            if (own.isEmpty()) Note("The watch only has its factory faces.")
            own.forEachIndexed { i, f -> Line(f, label(context, f, i), doing, true) { deleting = f } }
            if (own.size > 1) Text("The watch does not report names of faces downloaded with HONOR Health. To identify one, tap \"Apply\" and check the watch.", color = Palette.Sub, fontSize = 14.sp, lineHeight = 20.sp, modifier = Modifier.padding(horizontal = 4.dp))
            Title("Factory (${others.size})")
            others.forEachIndexed { i, f -> Line(f, "Factory ${i + 1}", doing, false) {} }
            Text("These come with the watch and cannot be deleted.", color = Palette.Sub, fontSize = 14.sp, modifier = Modifier.padding(horizontal = 4.dp))
        }
    }
    deleting?.let { f ->
        val name = label(context, f, all.orEmpty().filter { !it.factory }.indexOfFirst { it.id == f.id })
        Question("Delete \"$name\" from the watch?", if (f.id == Watch.ID) "Removed from the watch. The design is still saved in this app and can be sent again." else "Removed from the watch. This cannot be undone. To get it back you would need to download it again from HONOR Health.",
            "Delete", onDismiss = { deleting = null }) { deleting = null; Shelf.remove(context, f) }
    }
}

/** The one this app sends has a name; of the others the watch only tells a number. */
private fun label(c: Context, f: Installed, i: Int) =
    if (f.id == Watch.ID) c.getSharedPreferences("reloj", Context.MODE_PRIVATE).getString("nombre", null) ?: "This app's face" else "Downloaded ${i + 1}"

@Composable
private fun Title(text: String) = Text(text, fontSize = 19.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 4.dp, top = 10.dp))

@Composable
private fun Line(f: Installed, name: String, doing: Pair<String, String?>?, removable: Boolean, onDelete: () -> Unit) {
    val context = LocalContext.current
    val mine = doing?.second == f.id
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Palette.Surface).padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
        val face = if (f.id == Watch.ID) remember { context.getSharedPreferences("reloj", Context.MODE_PRIVATE).getString("cara", null) } else null
        val picture = face?.let { Studio.pictures[it] }
        if (picture != null) WatchPicture(picture, Modifier.size(48.dp, 55.dp), edge = 2f)
        else Box(Modifier.size(48.dp, 55.dp).clip(WatchShape).background(Palette.Fill), contentAlignment = Alignment.Center) { Icon(Icons.Watch, null, tint = Palette.Sub, modifier = Modifier.size(22.dp)) }
        Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
            Text(name, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
            Text(if (mine) doing!!.first else if (f.active) "Active now" else "N.º ${f.id}", color = if (f.active && !mine) Color(0xFF34C759) else Palette.Sub, fontSize = 14.sp)
        }
        if (!f.active) {
            Pill("Apply", null, busy = mine) { if (doing == null) Shelf.show(context, f) }
            if (removable) IconTap(Icons.Delete, "Delete $name", tint = if (doing == null) Palette.Accent else Palette.Dim) { if (doing == null) onDelete() }
        }
    }
}
