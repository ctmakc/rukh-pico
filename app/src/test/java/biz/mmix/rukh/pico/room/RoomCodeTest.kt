package biz.mmix.rukh.pico.room

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RoomCodeTest {
    @Test
    fun normalizeKeepsLettersAndDigits() {
        assertEquals("AB2C", RoomCode.normalize(" ab-2c "))
        assertEquals("ABCDEF", RoomCode.normalize("abcdefgh"))
    }

    @Test
    fun typedLookAlikesMapToGeneratedLetters() {
        assertEquals("QJJJ", RoomCode.fromTyped("o1il"))
        assertEquals("Q2QJ", RoomCode.fromTyped("02oI"))
    }

    @Test
    fun validity() {
        assertTrue(RoomCode.isValid("AB2C"))
        assertFalse(RoomCode.isValid("AB2"))
        assertFalse(RoomCode.isValid("ab2c"))
    }

    @Test
    fun randomCodesUseTheSiteAlphabet() {
        val r = kotlin.random.Random(42)
        repeat(200) {
            val c = RoomCode.random(r)
            assertEquals(RoomCode.LENGTH, c.length)
            assertTrue(c.all { it in RoomCode.ALPHABET })
        }
    }

    @Test
    fun screenUrl() {
        assertEquals("https://rukh.mmix.biz/screen", RukhLinks.screen(null))
        assertEquals("https://rukh.mmix.biz/screen?room=AB2C", RukhLinks.screen("AB2C"))
    }
}
