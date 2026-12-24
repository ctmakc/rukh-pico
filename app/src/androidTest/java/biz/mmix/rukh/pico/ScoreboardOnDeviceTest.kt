package biz.mmix.rukh.pico

import android.webkit.WebView
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import biz.mmix.rukh.pico.score.Scoreboard
import biz.mmix.rukh.pico.web.createBattleWebView
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/** The live TV page in the app's own WebView, read by the script that feeds the native scoreboard. */
@RunWith(AndroidJUnit4::class)
class ScoreboardOnDeviceTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()

    @Test
    fun demoRoundReachesTheScoreboard() {
        val context = instrumentation.targetContext
        val script = context.assets.open("scoreboard.js").bufferedReader().readText()
        lateinit var web: WebView
        instrumentation.runOnMainSync {
            web = createBattleWebView(context) {}
            web.layout(0, 0, 1600, 960)
            web.loadUrl("https://rukh.mmix.biz/screen?demo=2")
        }
        var board: Scoreboard? = null
        val end = System.currentTimeMillis() + 60_000
        while (System.currentTimeMillis() < end && board?.lanes?.count { !it.empty } != 2) {
            Thread.sleep(1_000)
            val answered = CountDownLatch(1)
            instrumentation.runOnMainSync {
                web.evaluateJavascript(script) {
                    board = Scoreboard.parse(it)
                    answered.countDown()
                }
            }
            assertTrue("the page answers the script", answered.await(10, TimeUnit.SECONDS))
        }
        val shown = board
        assertNotNull("the page gives a scoreboard", shown)
        assertEquals("two demo dancers", 2, shown!!.lanes.count { !it.empty })
        assertTrue("every dancer has a name", shown.lanes.filter { !it.empty }.all { it.name.isNotBlank() })
    }
}
