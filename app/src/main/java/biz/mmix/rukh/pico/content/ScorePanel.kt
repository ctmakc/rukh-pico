package biz.mmix.rukh.pico.content

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import biz.mmix.rukh.pico.R
import biz.mmix.rukh.pico.score.Lane
import biz.mmix.rukh.pico.score.Scoreboard
import com.pico.spatial.ui.design.Text

/**
 * The native scoreboard, shown in its own window next to the battle screen: up to four dancers
 * with points, the last beat judgement and the two meters of the TV page.
 */
@Composable
fun ScorePanel(board: Scoreboard?) {
    Column(
        // Four lane cards can be taller than the side window, so the column scrolls.
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(text = stringResource(R.string.scoreboard), fontSize = 28.sp, fontWeight = FontWeight.Black)
        if (board == null) {
            Text(text = stringResource(R.string.scoreboard_waiting), fontSize = 18.sp)
            return@Column
        }
        if (board.isRound) {
            Text(text = "${board.time}  ·  ${board.move}", fontSize = 20.sp)
        }
        board.lanes.forEach { LaneCard(it) }
    }
}

@Composable
private fun LaneCard(lane: Lane) {
    val tape = tapeColor(lane.color)
    Row(modifier = Modifier.fillMaxWidth().height(132.dp)) {
        Box(modifier = Modifier.width(8.dp).fillMaxHeight().background(tape))
        Column(
            modifier = Modifier.weight(1f).padding(start = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (lane.lead) "★ ${lane.name}" else lane.name,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = tape,
                    modifier = Modifier.weight(1f),
                )
                Text(text = lane.tier, fontSize = 14.sp)
            }
            Text(text = lane.points, fontSize = 32.sp, fontWeight = FontWeight.Black)
            Text(text = lane.judge, fontSize = 18.sp)
            if (!lane.empty) {
                Meter(stringResource(R.string.meter_on_beat), lane.onBeat, tape)
                Meter(stringResource(R.string.meter_match), lane.match, tape)
            }
        }
    }
}

@Composable
private fun Meter(label: String, share: Float, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(text = label, fontSize = 12.sp, modifier = Modifier.width(72.dp))
        Box(modifier = Modifier.weight(1f).height(8.dp).background(Color(0x33FFFFFF))) {
            Box(modifier = Modifier.fillMaxWidth(share).fillMaxHeight().background(color))
        }
    }
}

private fun tapeColor(hex: String): Color =
    try {
        Color(android.graphics.Color.parseColor(hex))
    } catch (e: IllegalArgumentException) {
        Color.White
    }
