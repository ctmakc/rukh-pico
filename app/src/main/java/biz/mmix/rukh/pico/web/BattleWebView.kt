package biz.mmix.rukh.pico.web

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import biz.mmix.rukh.pico.room.RoomCode
import biz.mmix.rukh.pico.room.RukhLinks

/**
 * The RUKH TV page in a WebView.
 *
 * The page receives the phone camera over WebRTC (or a websocket relay), scores the dancers and
 * plays the music, so the WebView needs JavaScript, DOM storage and autoplay. It never asks for
 * the camera or microphone of the headset.
 */
@SuppressLint("SetJavaScriptEnabled")
fun createBattleWebView(context: Context, onRoomShown: (String) -> Unit): WebView =
    WebView(context).apply {
        setBackgroundColor(Color.rgb(20, 21, 25))
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true
        settings.mediaPlaybackRequiresUserGesture = false
        settings.useWideViewPort = true
        settings.loadWithOverviewMode = true
        webChromeClient = WebChromeClient()
        webViewClient =
            object : WebViewClient() {
                // Stay on the RUKH site inside the panel; other links are ignored.
                override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest) =
                    request.url.host != android.net.Uri.parse(RukhLinks.ORIGIN).host

                override fun onPageFinished(view: WebView, url: String) {
                    // The page shows the room code it joined (or made) in #roomCode.
                    view.evaluateJavascript(
                        "(function(){var e=document.getElementById('roomCode');return e?e.textContent:''})()"
                    ) { raw ->
                        val code = RoomCode.normalize(raw.trim('"'))
                        if (RoomCode.isValid(code)) onRoomShown(code)
                    }
                }
            }
    }

/**
 * Keys the TV page listens to (see "Keys on the TV" in the RUKH README). The headset has no
 * keyboard, so the native buttons above the panel send the same keys to the page.
 */
enum class ScreenKey(val key: String) {
    StartOrNext("Enter"),
    EndRound("Escape"),
    PrevDance("ArrowUp"),
    NextDance("ArrowDown"),
    SoundCheck("t"),
    Mute("m"),
    Mirror("f"),
}

fun WebView.press(key: ScreenKey) {
    evaluateJavascript(
        "window.dispatchEvent(new KeyboardEvent('keydown',{key:'${key.key}',bubbles:true}));",
        null,
    )
}
