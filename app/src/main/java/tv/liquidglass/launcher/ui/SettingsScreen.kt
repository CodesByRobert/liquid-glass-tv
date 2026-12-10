package tv.liquidglass.launcher.ui

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SettingsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var message by remember { mutableStateOf("El launcher y el salvapantallas de fábrica permanecen instalados.") }
    Box(Modifier.fillMaxSize().background(Color(0xFF0A1020)).padding(60.dp), contentAlignment = Alignment.Center) {
        Column(Modifier.widthIn(max = 780.dp), horizontalAlignment = Alignment.Start) {
            Text("Ajustes de Liquid Glass", color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Light)
            Spacer(Modifier.height(12.dp))
            Text("Elige qué función quieres activar. Puedes volver al launcher original desde los ajustes del sistema.", color = Color.White.copy(alpha = .7f), fontSize = 17.sp)
            Spacer(Modifier.height(32.dp))
            SettingOption("Usar como pantalla de inicio", "Abre los ajustes del sistema para elegir el launcher predeterminado.") {
                launchSystemSetting(context, Settings.ACTION_HOME_SETTINGS) { message = it }
            }
            Spacer(Modifier.height(16.dp))
            SettingOption("Elegir Liquid Dreams", "Abre la configuración del salvapantallas del sistema.") {
                launchSystemSetting(context, Settings.ACTION_DREAM_SETTINGS) { message = it }
            }
            Spacer(Modifier.height(24.dp))
            Text(message, color = Color(0xFFB9D6FF), fontSize = 14.sp)
            Spacer(Modifier.height(26.dp))
            SettingOption("Volver", "Regresar a la pantalla principal.") { onBack() }
        }
    }
}

private fun launchSystemSetting(context: android.content.Context, action: String, report: (String) -> Unit) {
    try {
        context.startActivity(Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    } catch (_: Exception) {
        report("Este firmware no expone ese menú. Consulta el apartado de respaldo del README.")
    }
}

@Composable
private fun SettingOption(title: String, subtitle: String, onClick: () -> Unit) {
    var focused by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(if (focused) Color(0xFF354967) else Color(0xFF1B2639)).border(if (focused) 2.dp else 1.dp, Color.White.copy(alpha = .2f), RoundedCornerShape(20.dp)).onFocusChanged { focused = it.isFocused }.clickable(onClick = onClick).focusable().padding(20.dp)) {
        Text(title, color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(5.dp))
        Text(subtitle, color = Color.White.copy(alpha = .68f), fontSize = 14.sp)
    }
}
