package biz.mmix.rukh.pico.room

/**
 * Room codes of the RUKH web app (rukh.mmix.biz).
 *
 * The TV page (`/screen`) makes 4-character codes from [ALPHABET], which has no I, L, O, 0 or 1.
 * The phone camera (`/cam`) joins the same room by typing the code. The rules here mirror
 * `normCode()` and `makeCode()` in the web app (`public/js/link.js`, `public/js/common.js`).
 */
object RoomCode {
    const val ALPHABET = "ABCDEFGHJKMNPQRSTUVWXYZ23456789"
    const val LENGTH = 4

    /** Upper-cases, drops everything except A–Z and 0–9, keeps at most 6 characters (as the site). */
    fun normalize(raw: String): String =
        raw.uppercase().filter { it in 'A'..'Z' || it in '0'..'9' }.take(6)

    /** A code the TV page accepts: 4–6 letters or digits after [normalize]. */
    fun isValid(code: String): Boolean = normalize(code).let { it.length in LENGTH..6 && it == code }

    /**
     * Letters people type for a character the site never generates, with the likely intent.
     * `O`/`0` → `Q`, `I`/`1`/`L` → `J`. Only the first choice is used here; the site itself
     * also tries the other look-alikes when a phone joins.
     */
    private val LOOK_ALIKE = mapOf('O' to 'Q', '0' to 'Q', 'I' to 'J', '1' to 'J', 'L' to 'J')

    /** Normalizes and replaces characters that cannot appear in a generated code. */
    fun fromTyped(raw: String): String = normalize(raw).map { LOOK_ALIKE[it] ?: it }.joinToString("")

    /** Random code in the same alphabet the TV page uses. */
    fun random(random: kotlin.random.Random = kotlin.random.Random.Default): String =
        (1..LENGTH).map { ALPHABET[random.nextInt(ALPHABET.length)] }.joinToString("")
}
