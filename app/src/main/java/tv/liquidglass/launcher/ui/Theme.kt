package tv.liquidglass.launcher.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val GlassColors = darkColorScheme(
    primary = Color(0xFFB8D9FF),
    secondary = Color(0xFFC7C6FF),
    background = Color(0xFF080D18),
    surface = Color(0xB51C2638),
    onPrimary = Color(0xFF07111F),
    onBackground = Color(0xFFF6F8FF),
    onSurface = Color(0xFFF6F8FF)
)

@Composable
fun LiquidTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = GlassColors, content = content)
}
