package tv.liquidglass.launcher.dream

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.palette.graphics.Palette
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class ArtState(val bitmap: Bitmap?, val accent: Int, val dark: Boolean)

@Composable
fun DreamGallery() {
    var index by remember { mutableIntStateOf(0) }
    var clock by remember { mutableLongStateOf(System.currentTimeMillis()) }
    val painting = PaintingCatalog.all[index]
    val art by produceState<ArtState?>(initialValue = null, painting.url) {
        value = loadPainting(painting.url)
    }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1_000)
            clock = System.currentTimeMillis()
            if (clock % 1000L < 100L) { /* clock tick */ }
        }
    }
    LaunchedEffect(Unit) {
        while (true) { delay(18_000); index = (index + 1) % PaintingCatalog.all.size }
    }
    val accent = Color(art?.accent ?: 0xFF8294B5.toInt())
    val textColor = if (art?.dark == true) Color.White else Color(0xFF101522)
    Box(Modifier.fillMaxSize().background(Color.Black)) {
        Crossfade(targetState = art?.bitmap, animationSpec = tween(1800), label = "painting") { bitmap ->
            if (bitmap != null) Image(bitmap.asImageBitmap(), contentDescription = painting.title, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            else Box(Modifier.fillMaxSize().background(Brush.linearGradient(listOf(Color(0xFF101827), Color(0xFF29344A), Color(0xFF090D16)))))
        }
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = .28f), Color.Transparent, Color.Black.copy(alpha = .38f)))))
        val isLeft = (index % 2 == 0)
        Column(
            Modifier.align(if (isLeft) Alignment.BottomStart else Alignment.TopEnd)
                .padding(horizontal = 64.dp, vertical = 54.dp)
                .widthIn(max = 420.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(Brush.linearGradient(listOf(accent.copy(alpha = .42f), Color(0x55313A4B), Color(0x33232C3B))))
                .padding(horizontal = 30.dp, vertical = 22.dp),
            horizontalAlignment = if (isLeft) Alignment.Start else Alignment.End
        ) {
            Text(SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(clock)), color = textColor, fontSize = 64.sp, fontWeight = FontWeight.ExtraLight, letterSpacing = (-2).sp)
            Text(SimpleDateFormat("EEEE, d 'de' MMMM", Locale.getDefault()).format(Date(clock)).replaceFirstChar { it.uppercase() }, color = textColor.copy(alpha = .9f), fontSize = 18.sp)
            Spacer(Modifier.height(14.dp))
            Text(painting.title, color = textColor, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
            Text(painting.artist, color = textColor.copy(alpha = .78f), fontSize = 13.sp)
        }
    }
}

private suspend fun loadPainting(url: String): ArtState = withContext(Dispatchers.IO) {
    try {
        val fileName = url.substringAfterLast("/").substringBefore("?").replace(Regex("[^A-Za-z0-9._-]"), "_")
        val cacheDir = File(System.getProperty("java.io.tmpdir") ?: "/data/local/tmp", "liquid-art")
        // Use a persistent app cache directory supplied by the process working directory fallback.
        val target = File(File("/data/data/tv.liquidglass.launcher/cache"), fileName)
        if (!target.exists() || target.length() < 20_000) {
            target.parentFile?.mkdirs()
            val connection = (URL(url).openConnection() as HttpURLConnection).apply { connectTimeout = 15000; readTimeout = 25000; instanceFollowRedirects = true }
            connection.inputStream.use { input -> target.outputStream().use { output -> input.copyTo(output) } }
            connection.disconnect()
        }
        val bitmap = BitmapFactory.decodeFile(target.absolutePath) ?: return@withContext ArtState(null, 0xFF8294B5.toInt(), true)
        val palette = Palette.from(bitmap).maximumColorCount(12).generate()
        val swatch = palette.vibrantSwatch ?: palette.mutedSwatch ?: palette.dominantSwatch
        val color = swatch?.rgb ?: 0xFF8294B5.toInt()
        ArtState(bitmap, color, (swatch?.bodyTextColor ?: android.graphics.Color.WHITE) == android.graphics.Color.WHITE)
    } catch (_: Exception) {
        ArtState(null, 0xFF8294B5.toInt(), true)
    }
}
