package biz.mmix.rukh.pico.content

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import biz.mmix.rukh.pico.R
import biz.mmix.rukh.pico.room.RoomCode
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.design.TextField

/**
 * First window: join the room the phone camera already uses, or open a new one.
 * The TV page normally makes the code; here the headset takes the TV's place.
 */
@Composable
fun JoinPage(lastRoom: String?, onJoin: (String) -> Unit, onNewRoom: () -> Unit) {
    var typed by remember { mutableStateOf(lastRoom.orEmpty()) }
    val code = RoomCode.fromTyped(typed)
    val canJoin = RoomCode.isValid(code)

    Column(
        modifier = Modifier.fillMaxSize().padding(48.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(text = "RUKH", fontSize = 72.sp, fontWeight = FontWeight.Black)
        Text(
            text = stringResource(R.string.join_lead),
            fontSize = 22.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.width(720.dp),
        )
        TextField(
            value = typed,
            onValueChange = { typed = RoomCode.normalize(it) },
            modifier = Modifier.width(320.dp),
            placeholder = { Text(stringResource(R.string.room_code_hint)) },
            keyboardOptions =
                KeyboardOptions(
                    capitalization = KeyboardCapitalization.Characters,
                    imeAction = ImeAction.Go,
                ),
            keyboardActions = KeyboardActions(onGo = { if (canJoin) onJoin(code) }),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Button(onClick = { onJoin(code) }, enabled = canJoin) {
                Text(stringResource(R.string.join_room, if (canJoin) code else "····"))
            }
            Button(onClick = onNewRoom) { Text(stringResource(R.string.new_room)) }
        }
        Text(
            text = stringResource(R.string.join_hint),
            fontSize = 16.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.width(720.dp),
        )
    }
}
