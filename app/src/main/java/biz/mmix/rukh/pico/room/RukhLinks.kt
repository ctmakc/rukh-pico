package biz.mmix.rukh.pico.room

/** Addresses of the RUKH web app. The battle logic (scoring, beat, rooms) runs there. */
object RukhLinks {
    const val ORIGIN = "https://rukh.mmix.biz"

    /** TV screen of a battle. Without a code the page makes a new room by itself. */
    fun screen(room: String?): String =
        if (room.isNullOrEmpty()) "$ORIGIN/screen" else "$ORIGIN/screen?room=$room"

    /** What the phone camera opens; shown to the players as text. */
    fun cam(room: String): String = "$ORIGIN/cam?room=$room"
}
