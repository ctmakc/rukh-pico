package biz.mmix.rukh.pico.content

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext

/** What the window shows: the room picker, or the battle screen of one room. */
sealed interface Stage {
    data object Pick : Stage

    /** [room] null = let the TV page make a new room. */
    data class Battle(val room: String?) : Stage
}

private const val PREFS = "rukh"
private const val LAST_ROOM = "lastRoom"

@Composable
fun RukhApp() {
    val prefs = LocalContext.current.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    var stage by remember { mutableStateOf<Stage>(Stage.Pick) }
    var lastRoom by remember { mutableStateOf(prefs.getString(LAST_ROOM, null)) }

    fun saveRoom(code: String) {
        lastRoom = code
        prefs.edit().putString(LAST_ROOM, code).apply()
    }

    when (val s = stage) {
        Stage.Pick ->
            JoinPage(
                lastRoom = lastRoom,
                onJoin = { code ->
                    saveRoom(code)
                    stage = Stage.Battle(code)
                },
                onNewRoom = { stage = Stage.Battle(null) },
            )
        is Stage.Battle ->
            BattlePanel(
                room = s.room,
                onRoomShown = ::saveRoom,
                onLeave = { stage = Stage.Pick },
            )
    }
}
