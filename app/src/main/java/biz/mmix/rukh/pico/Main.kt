package biz.mmix.rukh.pico

import biz.mmix.rukh.pico.content.RukhApp
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.foundation.dsl.DefaultWindowContainer
import com.pico.spatial.ui.foundation.dsl.SpatialAppScope

/** One planar window container: the room picker, then the battle screen panel. */
fun mainApp(scope: SpatialAppScope) =
    with(scope) {
        DefaultWindowContainer {
            PicoTheme {
                RukhApp()
            }
        }
    }
