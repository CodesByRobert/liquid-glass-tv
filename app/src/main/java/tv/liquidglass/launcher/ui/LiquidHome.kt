package tv.liquidglass.launcher.ui

import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.Image
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class TvApp(val label: String, val packageName: String, val icon: Drawable)

@Composable
fun LiquidHome(onSettings: () -> Unit) {
    val context = LocalContext.current
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var apps by remember { mutableStateOf(emptyList<TvApp>()) }
    LaunchedEffect(Unit) {
        apps = installedApps(context)
        while (true) { delay(30_000); now = System.currentTimeMillis(); apps = installedApps(context) }
    }
    val connected = remember(now) { isWifiConnected(context) }
    Box(
        Modifier.fillMaxSize().background(Brush.linearGradient(listOf(Color(0xFF111C32), Color(0xFF080C16), Color(0xFF1C2038))))
            .padding(horizontal = 54.dp, vertical = 30.dp)
    ) {
        Column(Modifier.fillMaxSize()) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("LIQUID GLASS", color = Color.White.copy(alpha = .72f), fontSize = 13.sp, letterSpacing = 3.sp, fontWeight = FontWeight.SemiBold)
                    Text("Tus aplicaciones", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Light)
                }
                Text(if (connected) "◉  Wi-Fi conectado" else "○  Sin Wi-Fi", color = Color.White.copy(alpha = .78f), fontSize = 15.sp)
                Spacer(Modifier.width(24.dp))
                Text(SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(now)), color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Light)
            }
            Spacer(Modifier.height(28.dp))
            if (apps.isEmpty()) {
                Text("No se encontraron aplicaciones compatibles.", color = Color.White.copy(alpha = .8f), fontSize = 18.sp)
            } else {
                LazyVerticalGrid(columns = GridCells.Adaptive(minSize = 150.dp), modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(18.dp), verticalArrangement = Arrangement.spacedBy(18.dp), contentPadding = PaddingValues(bottom = 20.dp)) {
                    items(apps, key = { it.packageName }) { app ->
                        AppTile(app) {
                            val launch = if (Build.VERSION.SDK_INT >= 21) context.packageManager.getLeanbackLaunchIntentForPackage(app.packageName) else null
                            (launch ?: context.packageManager.getLaunchIntentForPackage(app.packageName))?.let { context.startActivity(it) }
                        }
                    }
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                GlassButton("⚙  Ajustes", onClick = onSettings)
            }
        }
    }
}

@Composable
private fun AppTile(app: TvApp, onClick: () -> Unit) {
    var focused by remember { mutableStateOf(false) }
    Column(
        Modifier.fillMaxWidth().height(132.dp).clip(RoundedCornerShape(24.dp))
            .background(if (focused) Color(0xD9475B78) else Color(0x71313D54), RoundedCornerShape(24.dp))
            .border(if (focused) 2.dp else 1.dp, if (focused) Color.White.copy(alpha = .9f) else Color.White.copy(alpha = .16f), RoundedCornerShape(24.dp))
            .onFocusChanged { focused = it.isFocused }.clickable(onClick = onClick).focusable().padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center
    ) {
        val bmp = remember(app.icon) { drawableBitmap(app.icon) }
        Image(bitmap = bmp.asImageBitmap(), contentDescription = app.label, modifier = Modifier.size(54.dp), contentScale = ContentScale.Fit)
        Spacer(Modifier.height(10.dp))
        Text(app.label, color = Color.White, fontSize = 15.sp, maxLines = 1)
    }
}

@Composable
private fun GlassButton(label: String, onClick: () -> Unit) {
    var focused by remember { mutableStateOf(false) }
    Box(Modifier.clip(RoundedCornerShape(18.dp)).background(Color(0x803A4962)).border(if (focused) 2.dp else 1.dp, Color.White.copy(alpha = if (focused) .9f else .22f), RoundedCornerShape(18.dp)).onFocusChanged { focused = it.isFocused }.clickable(onClick = onClick).focusable().padding(horizontal = 24.dp, vertical = 14.dp)) {
        Text(label, color = Color.White, fontSize = 16.sp)
    }
}

private fun installedApps(context: Context): List<TvApp> {
    val pm = context.packageManager
    val found = linkedMapOf<String, TvApp>()
    val categories = listOf(Intent.CATEGORY_LEANBACK_LAUNCHER, Intent.CATEGORY_LAUNCHER)
    categories.forEach { category ->
        val intent = Intent(Intent.ACTION_MAIN).addCategory(category)
        @Suppress("DEPRECATION")
        val matches = pm.queryIntentActivities(intent, PackageManager.MATCH_ALL)
        matches.forEach { info ->
            val pkg = info.activityInfo.packageName
            if (pkg != context.packageName && !found.containsKey(pkg)) {
                found[pkg] = TvApp(info.loadLabel(pm).toString(), pkg, info.loadIcon(pm))
            }
        }
    }
    return found.values.sortedBy { it.label.lowercase(Locale.getDefault()) }
}

private fun isWifiConnected(context: Context): Boolean {
    val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    val network = cm.activeNetwork ?: return false
    val caps = cm.getNetworkCapabilities(network) ?: return false
    return caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
}

private fun drawableBitmap(drawable: Drawable): Bitmap {
    val width = 128; val height = 128
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    drawable.setBounds(0, 0, width, height)
    drawable.draw(canvas)
    return bitmap
}
