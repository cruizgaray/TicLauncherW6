package com.ticwatch.w6launcher.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Bloodtype
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Contacts
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.HourglassBottom
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Mail
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Payment
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import kotlin.math.abs

data class MaterialBadgeStyle(
    val icon: ImageVector,
    val background: Color,
    val tint: Color = Color.White,
)

/**
 * Asigna iconos vectoriales Material Rounded y colores tonales vivos
 * estilo Material 3 / Wear OS 6 para apps comunes de Wear OS y Mobvoi/TicWatch.
 */
fun resolveMaterialBadge(packageName: String, label: String): MaterialBadgeStyle {
    val key = "${packageName.lowercase()} ${label.lowercase()}"
    return when {
        key.contains("gemini") || key.contains("bard") ->
            MaterialBadgeStyle(Icons.Rounded.AutoAwesome, Color(0xFF5A6CF3))
        key.contains("play") || key.contains("vending") || key.contains("store") || key.contains("tienda") ->
            MaterialBadgeStyle(Icons.Rounded.ShoppingBag, Color(0xFFFFFFFF), Color(0xFF1A73E8))
        key.contains("dialer") || key.contains("phone") || key.contains("telecom") || key.contains("teléfono") || key.contains("telefono") || key.contains("llamada") ->
            MaterialBadgeStyle(Icons.Rounded.Call, Color(0xFFFFFFFF), Color(0xFF1A73E8))
        key.contains("message") || key.contains("sms") || key.contains("mms") || key.contains("mensaje") || key.contains("whatsapp") || key.contains("telegram") ->
            MaterialBadgeStyle(Icons.Rounded.ChatBubble, Color(0xFF26C281))
        key.contains("mail") || key.contains("gmail") || key.contains("correo") ->
            MaterialBadgeStyle(Icons.Rounded.Mail, Color(0xFFEA4335))
        key.contains("contact") || key.contains("contacto") ->
            MaterialBadgeStyle(Icons.Rounded.Contacts, Color(0xFF4285F4))
        key.contains("calendar") || key.contains("calendario") || key.contains("agenda") ->
            MaterialBadgeStyle(Icons.Rounded.CalendarMonth, Color(0xFFFFFFFF), Color(0xFF1A73E8))
        key.contains("weather") || key.contains("tiempo") || key.contains("clima") ->
            MaterialBadgeStyle(Icons.Rounded.WbSunny, Color(0xFF4FC3F7), Color(0xFFFFD54F))
        key.contains("compass") || key.contains("brújula") || key.contains("brujula") ->
            MaterialBadgeStyle(Icons.Rounded.Explore, Color(0xFF263238), Color(0xFFFF5252))
        key.contains("map") || key.contains("mapa") || key.contains("gps") || key.contains("nav") ->
            MaterialBadgeStyle(Icons.Rounded.LocationOn, Color(0xFF34A853))
        key.contains("sleep") || key.contains("sueño") || key.contains("sueno") || key.contains("bedtime") ->
            MaterialBadgeStyle(Icons.Rounded.Bedtime, Color(0xFF6C5CE7))
        key.contains("spo2") || key.contains("oxygen") || key.contains("oxígen") || key.contains("oxigen") || key.contains("o2") ->
            MaterialBadgeStyle(Icons.Rounded.Bloodtype, Color(0xFFE91E63))
        key.contains("heart") || key.contains("pulso") || key.contains("cardiac") || key.contains("corazón") || key.contains("corazon") ->
            MaterialBadgeStyle(Icons.Rounded.Favorite, Color(0xFFEC407A))
        key.contains("exercise") || key.contains("workout") || key.contains("ejerc") || key.contains("run") || key.contains("fit") ->
            MaterialBadgeStyle(Icons.AutoMirrored.Rounded.DirectionsRun, Color(0xFF4ADE80), Color(0xFF0A2A16))
        key.contains("health") || key.contains("salud") || key.contains("ticcare") || key.contains("wellness") ->
            MaterialBadgeStyle(Icons.Rounded.HealthAndSafety, Color(0xFF10B981))
        key.contains("alarm") || key.contains("alarma") ->
            MaterialBadgeStyle(Icons.Rounded.Alarm, Color(0xFF1976D2))
        key.contains("stopwatch") || key.contains("cron") ->
            MaterialBadgeStyle(Icons.Rounded.Timer, Color(0xFF1E88E5))
        key.contains("timer") || key.contains("tempor") ->
            MaterialBadgeStyle(Icons.Rounded.HourglassBottom, Color(0xFF2979FF))
        key.contains("clock") || key.contains("reloj") || key.contains("deskclock") || key.contains("world") ->
            MaterialBadgeStyle(Icons.Rounded.Schedule, Color(0xFFECEFF1), Color(0xFF1565C0))
        key.contains("settings") || key.contains("ajuste") || key.contains("config") ->
            MaterialBadgeStyle(Icons.Rounded.Settings, Color(0xFF455A64))
        key.contains("wallet") || key.contains("pay") || key.contains("pago") || key.contains("cartera") ->
            MaterialBadgeStyle(Icons.Rounded.Payment, Color(0xFF00ACC1))
        key.contains("music") || key.contains("spotify") || key.contains("audio") || key.contains("música") || key.contains("musica") ->
            MaterialBadgeStyle(Icons.Rounded.MusicNote, Color(0xFF1DB954))
        key.contains("youtube") || key.contains("video") || key.contains("media") ->
            MaterialBadgeStyle(Icons.Rounded.PlayArrow, Color(0xFFFF0000))
        key.contains("calc") ->
            MaterialBadgeStyle(Icons.Rounded.Calculate, Color(0xFFFF8F00))
        key.contains("flash") || key.contains("torch") || key.contains("linterna") ->
            MaterialBadgeStyle(Icons.Rounded.FlashlightOn, Color(0xFFFBC02D), Color(0xFF263238))
        key.contains("camera") || key.contains("cámara") || key.contains("camara") ->
            MaterialBadgeStyle(Icons.Rounded.CameraAlt, Color(0xFF37474F))
        key.contains("record") || key.contains("voice") || key.contains("mic") || key.contains("voz") || key.contains("grabadora") ->
            MaterialBadgeStyle(Icons.Rounded.Mic, Color(0xFFF4511E))
        key.contains("browser") || key.contains("chrome") || key.contains("web") || key.contains("internet") ->
            MaterialBadgeStyle(Icons.Rounded.Language, Color(0xFF1E88E5))
        key.contains("battery") || key.contains("batería") || key.contains("bateria") || key.contains("essential") ->
            MaterialBadgeStyle(Icons.Rounded.BatteryChargingFull, Color(0xFF43A047))
        key.contains("notif") || key.contains("reminder") || key.contains("recordatorio") ->
            MaterialBadgeStyle(Icons.Rounded.Notifications, Color(0xFFFB8C00))
        else -> {
            val palette = listOf(
                Color(0xFF3B82F6),
                Color(0xFF8B5CF6),
                Color(0xFF06B6D4),
                Color(0xFF10B981),
                Color(0xFFF59E0B),
                Color(0xFFEF4444),
                Color(0xFFEC4899),
                Color(0xFF6366F1),
            )
            val color = palette[abs(packageName.hashCode()) % palette.size]
            MaterialBadgeStyle(Icons.Rounded.Apps, color)
        }
    }
}
