package biz.mmix.rukh.pico

import android.graphics.Color
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.platform.ComposeView
import biz.mmix.rukh.pico.content.ScorePanel
import biz.mmix.rukh.pico.score.Scoreboard

/** Draws the real [ScorePanel] in a plain Android window, for the Linux emulator check in CI. */
class ScorePanelPreviewActivity : AppCompatActivity() {
    val board = mutableStateOf<Scoreboard?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(
            ComposeView(this).apply {
                // No PicoTheme here (it needs the headset), so the text falls back to black: keep the page light.
                setBackgroundColor(Color.rgb(200, 203, 210))
                setContent { ScorePanel(board.value) }
            }
        )
    }
}
