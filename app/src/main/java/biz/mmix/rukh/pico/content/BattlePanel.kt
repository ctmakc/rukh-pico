package biz.mmix.rukh.pico.content

import android.webkit.WebView
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import biz.mmix.rukh.pico.R
import biz.mmix.rukh.pico.room.RukhLinks
import biz.mmix.rukh.pico.score.Scoreboard
import biz.mmix.rukh.pico.web.ScreenKey
import biz.mmix.rukh.pico.web.createBattleWebView
import biz.mmix.rukh.pico.web.press
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.design.windows.Subwindow
import com.pico.spatial.ui.design.windows.SubwindowPlacement
import kotlinx.coroutines.delay

private const val SCORE_POLL_MS = 250L

/**
 * The battle screen as a panel in the room: a control row on top, the RUKH TV page below
 * (reference dance, the live camera with skeletons, up to 4 dancers' scores, the beat ruler).
 */
@Composable
fun BattlePanel(room: String?, onRoomShown: (String) -> Unit, onLeave: () -> Unit) {
    var web by remember { mutableStateOf<WebView?>(null) }
    var shown by remember { mutableStateOf(room) }
    var board by remember { mutableStateOf<Scoreboard?>(null) }
    val context = LocalContext.current
    val scoreScript = remember { context.assets.open("scoreboard.js").bufferedReader().use { it.readText() } }

    LaunchedEffect(web) {
        val page = web ?: return@LaunchedEffect
        while (true) {
            page.evaluateJavascript(scoreScript) { raw -> board = Scoreboard.parse(raw) }
            delay(SCORE_POLL_MS)
        }
    }

    // A second window at the side of the battle screen.
    Subwindow(placement = SubwindowPlacement.Right, focusable = false) { ScorePanel(board) }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = shown?.let { stringResource(R.string.room_label, it) } ?: "RUKH",
                fontSize = 20.sp,
                modifier = Modifier.weight(1f),
            )
            Button(onClick = { web?.press(ScreenKey.PrevDance) }) { Text("▲") }
            Button(onClick = { web?.press(ScreenKey.NextDance) }) { Text("▼") }
            Button(onClick = { web?.press(ScreenKey.StartOrNext) }) {
                Text(stringResource(R.string.start_next))
            }
            Button(onClick = { web?.press(ScreenKey.EndRound) }) {
                Text(stringResource(R.string.end_round))
            }
            Button(onClick = { web?.press(ScreenKey.SoundCheck) }) {
                Text(stringResource(R.string.sound_check))
            }
            Button(onClick = { web?.press(ScreenKey.Mute) }) { Text(stringResource(R.string.mute)) }
            Button(onClick = onLeave) { Text(stringResource(R.string.change_room)) }
        }
        AndroidView(
            modifier = Modifier.fillMaxWidth().weight(1f),
            factory = { ctx ->
                createBattleWebView(ctx) { code ->
                    shown = code
                    onRoomShown(code)
                }
                    .also {
                        web = it
                        it.loadUrl(RukhLinks.screen(room))
                    }
            },
            onRelease = { it.destroy() },
        )
    }
}
