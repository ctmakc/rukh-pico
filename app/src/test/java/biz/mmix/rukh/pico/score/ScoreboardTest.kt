package biz.mmix.rukh.pico.score

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ScoreboardTest {
    private fun lane(id: Int, extra: String = "") =
        """{"id":$id,"name":"D$id","color":"#ff0044","points":"120","judge":"ON BEAT"$extra}"""

    @Test
    fun parsesLaneAsThePageShowsIt() {
        val board = Scoreboard.parse(
            """{"phase":"play","time":"0:12","move":"Wave","lanes":[${lane(1, ""","onBeat":0.5,"match":7,"lead":true""")}]}""",
        )!!
        assertTrue(board.isRound)
        assertEquals("Wave", board.move)
        val first = board.lanes.single()
        assertEquals("D1", first.name)
        assertEquals("120", first.points)
        assertEquals("ON BEAT", first.judge)
        assertEquals(0.5f, first.onBeat, 0f)
        assertEquals(1f, first.match, 0f)
        assertTrue(first.lead)
        assertFalse(first.empty)
    }

    @Test
    fun keepsAtMostFourLanes() {
        val lanes = (1..6).joinToString(",") { lane(it) }
        val board = Scoreboard.parse("""{"phase":"lobby","lanes":[$lanes]}""")!!
        assertEquals(listOf(1, 2, 3, 4), board.lanes.map { it.id })
        assertFalse(board.isRound)
    }

    @Test
    fun pageNotReadyOrBrokenAnswerGivesNull() {
        listOf(null, "", "null", "undefined", "[]", """{"phase":"play"}""", """{"lanes":[{}]}""").forEach {
            assertNull(it, Scoreboard.parse(it))
        }
    }
}
