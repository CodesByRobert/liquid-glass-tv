package tv.liquidglass.launcher.dream

import android.service.dreams.DreamService
import androidx.compose.ui.platform.ComposeView
import tv.liquidglass.launcher.ui.LiquidTheme

class LiquidDreamService : DreamService() {
    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        isInteractive = false
        isFullscreen = true
        isScreenBright = false
        val view = ComposeView(this).apply {
            setContent { LiquidTheme { DreamGallery() } }
        }
        setContentView(view)
    }
}
