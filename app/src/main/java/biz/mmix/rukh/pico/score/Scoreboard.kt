package biz.mmix.rukh.pico.score

import org.json.JSONException
import org.json.JSONObject

/** One dancer's lane, as the TV page shows it. */
data class Lane(
    val id: Int,
    val name: String,
    /** `#RRGGBB`, the dancer's tape colour. */
    val color: String,
    /** Points, or a word before the round: `READY`, `Step in`, `—`. */
    val points: String,
    /** `ON BEAT`, `EARLY`, `LATE`, `OUT OF FRAME`, or the place after the round. */
    val judge: String,
    val tier: String,
    /** 0..1 */
    val onBeat: Float,
    /** 0..1 */
    val match: Float,
    val empty: Boolean,
    val out: Boolean,
    val lead: Boolean,
)

/** The state of one battle: up to [MAX_LANES] dancers. */
data class Scoreboard(
    /** `lobby`, `count`, `play` or `results`. */
    val phase: String,
    val time: String,
    val move: String,
    val lanes: List<Lane>,
) {
    val isRound: Boolean get() = phase == "play" || phase == "count"

    companion object {
        const val MAX_LANES = 4

        /**
         * Parses the answer of `assets/scoreboard.js` as `WebView.evaluateJavascript` hands it over.
         * Returns null while the page is not ready or when the answer is not a scoreboard.
         */
        fun parse(raw: String?): Scoreboard? {
            if (raw.isNullOrBlank() || raw == "null") return null
            return try {
                val root = JSONObject(raw)
                val lanes = root.getJSONArray("lanes")
                Scoreboard(
                    phase = root.optString("phase", "lobby"),
                    time = root.optString("time"),
                    move = root.optString("move"),
                    lanes =
                        (0 until minOf(lanes.length(), MAX_LANES)).map { i ->
                            val o = lanes.getJSONObject(i)
                            Lane(
                                id = o.getInt("id"),
                                name = o.optString("name"),
                                color = o.optString("color"),
                                points = o.optString("points"),
                                judge = o.optString("judge"),
                                tier = o.optString("tier"),
                                onBeat = o.optDouble("onBeat", 0.0).toFloat().coerceIn(0f, 1f),
                                match = o.optDouble("match", 0.0).toFloat().coerceIn(0f, 1f),
                                empty = o.optBoolean("empty"),
                                out = o.optBoolean("out"),
                                lead = o.optBoolean("lead"),
                            )
                        },
                )
            } catch (e: JSONException) {
                null
            }
        }
    }
}
