package biz.mmix.rukh.pico.platform

import android.app.Application
import com.pico.spatial.ui.foundation.dsl.launch
import biz.mmix.rukh.pico.mainApp

class SpatialApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        launch(::mainApp)
    }
}
