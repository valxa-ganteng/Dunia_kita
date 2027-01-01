package com.duniakita.app

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.wifi.WifiManager
import android.telephony.TelephonyManager
import android.os.BatteryManager
import android.os.PowerManager
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material.icons.outlined.SignalCellularAlt
import androidx.compose.material.icons.outlined.SignalWifiOff
import androidx.compose.material.icons.outlined.BatteryChargingFull
import androidx.compose.material.icons.outlined.BatteryFull
import androidx.compose.material.icons.outlined.Smartphone
import android.content.Context
import android.app.Activity
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Code
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.ui.window.Dialog
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import androidx.compose.material.icons.outlined.GroupAdd
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Pets
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.SentimentVerySatisfied
import androidx.compose.material.icons.outlined.SentimentSatisfied
import androidx.compose.material.icons.outlined.SentimentNeutral
import androidx.compose.material.icons.outlined.SentimentDissatisfied
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.File
import java.io.FileOutputStream
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.launch
import androidx.activity.result.PickVisualMediaRequest
import androidx.compose.foundation.Image
import coil.ImageLoader
import coil.compose.AsyncImage
import coil.decode.GifDecoder
import coil.decode.ImageDecoderDecoder
import coil.request.ImageRequest
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.Offset
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.viewinterop.AndroidView
import android.webkit.WebView
import android.webkit.WebViewClient
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.app.NotificationChannel
import android.app.NotificationManager
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Ink = Color(0xFF202124)
private val Muted = Color(0xFF85868A)
private val Canvas = Color(0xFFF6F5F2)
private val SoftGray = Color(0xFFEAE9E5)
private val White = Color(0xFFFFFFFF)
private val Line = Color(0xFFE5E3DE)

private data class DeviceStatus(
    val networkTitle: String,
    val networkDetail: String,
    val isWifi: Boolean,
    val isCellular: Boolean,
    val hasNetwork: Boolean,
    val batteryDetail: String,
    val isCharging: Boolean,
    val isPlugged: Boolean,
    val screenOn: Boolean
)

@Suppress("DEPRECATION")
private fun readDeviceStatus(context: Context): DeviceStatus {
    val connectivity = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    val network = connectivity.activeNetwork
    val capabilities = network?.let { connectivity.getNetworkCapabilities(it) }
    val wifi = capabilities?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
    val cellular = capabilities?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true
    val hasInternet = capabilities?.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) == true

    val networkTitle: String
    val networkDetail: String
    when {
        wifi -> {
            networkTitle = "Wi-Fi"
            val locationGranted = ContextCompat.checkSelfPermission(
                context, Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
            val ssid = if (locationGranted) {
                try {
                    val manager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
                    manager.connectionInfo?.ssid
                        ?.removePrefix("\"")?.removeSuffix("\"")
                        ?.takeIf { it.isNotBlank() && it != "<unknown ssid>" && it != "0x" }
                } catch (_: Exception) { null }
            } else null
            networkDetail = listOfNotNull(
                ssid,
                if (hasInternet) "Terhubung" else "Tanpa internet"
            ).joinToString(" · ").ifBlank { "Nama jaringan tidak tersedia" }
        }
        cellular -> {
            networkTitle = "Data seluler"
            val operatorName = try {
                val telephony = context.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager
                telephony.networkOperatorName.trim().takeIf { it.isNotBlank() }
            } catch (_: Exception) { null }
            networkDetail = listOfNotNull(
                operatorName,
                if (hasInternet) "Terhubung" else "Tanpa internet"
            ).joinToString(" · ").ifBlank { "Jaringan seluler" }
        }
        capabilities != null -> {
            networkTitle = "Jaringan aktif"
            networkDetail = if (hasInternet) "Terhubung" else "Internet tidak tersedia"
        }
        else -> {
            networkTitle = "Offline"
            networkDetail = "Tidak ada koneksi"
        }
    }

    val batteryIntent = try {
        context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
    } catch (_: Exception) { null }
    val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
    val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
    val percent = if (level >= 0 && scale > 0) (level * 100 / scale).coerceIn(0, 100) else null
    val batteryState = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
    val pluggedType = batteryIntent?.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) ?: 0
    val plugged = pluggedType != 0
    val charging = batteryState == BatteryManager.BATTERY_STATUS_CHARGING
    val full = batteryState == BatteryManager.BATTERY_STATUS_FULL
    val batteryDetail = when {
        charging && percent != null -> "Mengisi daya · $percent%"
        charging -> "Mengisi daya"
        full && percent != null -> "Penuh · $percent%"
        full -> "Penuh"
        plugged && percent != null -> "Terhubung · $percent%"
        percent != null -> "$percent%"
        else -> "Tidak tersedia"
    }
    val power = context.getSystemService(Context.POWER_SERVICE) as PowerManager

    return DeviceStatus(
        networkTitle = networkTitle,
        networkDetail = networkDetail,
        isWifi = wifi,
        isCellular = cellular,
        hasNetwork = capabilities?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true,
        batteryDetail = batteryDetail,
        isCharging = charging,
        isPlugged = plugged,
        screenOn = power.isInteractive
    )
}

@Composable
private fun rememberDeviceStatus(context: Context): DeviceStatus {
    var status by remember(context) { mutableStateOf(readDeviceStatus(context)) }
    DisposableEffect(context) {
        val connectivity = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                val appContext = context ?: return
                val latest = readDeviceStatus(appContext)
                status = when (intent?.action) {
                    Intent.ACTION_SCREEN_ON -> latest.copy(screenOn = true)
                    Intent.ACTION_SCREEN_OFF -> latest.copy(screenOn = false)
                    else -> latest
                }
            }
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_BATTERY_CHANGED)
            addAction(Intent.ACTION_POWER_CONNECTED)
            addAction(Intent.ACTION_POWER_DISCONNECTED)
            addAction(Intent.ACTION_SCREEN_ON)
            addAction(Intent.ACTION_SCREEN_OFF)
        }
        var receiverRegistered = false
        try {
            ContextCompat.registerReceiver(
                context, receiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED
            )
            receiverRegistered = true
        } catch (_: Exception) { }

        val callback = object : ConnectivityManager.NetworkCallback() {
            private fun refresh() {
                context.mainExecutor.execute { status = readDeviceStatus(context) }
            }
            override fun onAvailable(network: Network) = refresh()
            override fun onLost(network: Network) = refresh()
            override fun onCapabilitiesChanged(network: Network, networkCapabilities: NetworkCapabilities) = refresh()
        }
        var callbackRegistered = false
        try {
            connectivity.registerDefaultNetworkCallback(callback)
            callbackRegistered = true
        } catch (_: Exception) { }

        status = readDeviceStatus(context)
        onDispose {
            if (receiverRegistered) {
                try { context.unregisterReceiver(receiver) } catch (_: Exception) { }
            }
            if (callbackRegistered) {
                try { connectivity.unregisterNetworkCallback(callback) } catch (_: Exception) { }
            }
        }
    }
    return status
}

@Composable
private fun DeviceStatusPanel(status: DeviceStatus, modifier: Modifier = Modifier) {
    val pulse = rememberInfiniteTransition(label = "chargePulse")
    val chargeAlpha by pulse.animateFloat(
        initialValue = 0.68f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "chargeAlpha"
    )
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = White,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, Line),
        shadowElevation = 1.dp
    ) {
        Column(
            Modifier.padding(horizontal = 13.dp, vertical = 11.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("STATUS PERANGKAT", color = Muted, fontSize = 8.sp,
                    fontWeight = FontWeight.Bold, letterSpacing = 1.25.sp)
                Spacer(Modifier.weight(1f))
                Box(Modifier.size(6.dp).clip(CircleShape)
                    .background(if (status.hasNetwork) Color(0xFF398A68) else Muted))
                Spacer(Modifier.width(5.dp))
                Text(if (status.hasNetwork) "TERHUBUNG" else "OFFLINE",
                    color = Muted, fontSize = 8.sp, fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.35.sp)
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Row(Modifier.weight(1.25f), verticalAlignment = Alignment.CenterVertically) {
                    StatusIconTile(
                        icon = when {
                            status.isWifi -> Icons.Outlined.Wifi
                            status.isCellular -> Icons.Outlined.SignalCellularAlt
                            else -> Icons.Outlined.SignalWifiOff
                        },
                        tint = if (status.hasNetwork) Ink else Muted
                    )
                    Spacer(Modifier.width(8.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(status.networkTitle, color = Ink, fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold, maxLines = 1)
                        Text(status.networkDetail, color = Muted, fontSize = 8.sp, maxLines = 1)
                    }
                }
                Box(Modifier.width(1.dp).height(30.dp).background(Line))
                Row(Modifier.weight(1f).padding(horizontal = 9.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    StatusIconTile(
                        icon = if (status.isCharging) Icons.Outlined.BatteryChargingFull else Icons.Outlined.BatteryFull,
                        tint = if (status.isCharging) Color(0xFF278653) else Muted,
                        background = if (status.isCharging) Color(0xFFEAF4EE) else Canvas,
                        alpha = if (status.isCharging) chargeAlpha else 1f
                    )
                    Spacer(Modifier.width(7.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("Baterai", color = Ink, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                        Text(status.batteryDetail, color = if (status.isCharging) Color(0xFF278653) else Muted,
                            fontSize = 8.sp, maxLines = 1)
                    }
                }
                Box(Modifier.width(1.dp).height(30.dp).background(Line))
                Row(Modifier.weight(0.78f).padding(start = 9.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    StatusIconTile(icon = Icons.Outlined.Smartphone,
                        tint = if (status.screenOn) Ink else Muted,
                        background = if (status.screenOn) Canvas else SoftGray)
                    Spacer(Modifier.width(7.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("Layar", color = Ink, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                        Text(if (status.screenOn) "Aktif" else "Mati",
                            color = if (status.screenOn) Ink else Muted, fontSize = 8.sp, maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusIconTile(
    icon: ImageVector,
    tint: Color,
    background: Color = Canvas,
    alpha: Float = 1f
) {
    Surface(
        shape = RoundedCornerShape(11.dp),
        color = background,
        modifier = Modifier.size(34.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = tint,
                modifier = Modifier.size(17.dp).graphicsLayer(alpha = alpha))
        }
    }
}


private const val BACKGROUND_STYLE_PREF = "background_style"

private fun fetchOpenMeteoRain(latitude: Double, longitude: Double): Boolean {
    val url = URL("https://api.open-meteo.com/v1/forecast?latitude=$latitude&longitude=$longitude&current=precipitation,rain,showers,weather_code&timezone=auto")
    val connection = (url.openConnection() as HttpURLConnection).apply {
        connectTimeout = 8000
        readTimeout = 8000
        requestMethod = "GET"
    }
    return try {
        val body = connection.inputStream.bufferedReader().use { it.readText() }
        val current = JSONObject(body).optJSONObject("current") ?: return false
        current.optDouble("precipitation", 0.0) > 0.05 ||
            current.optDouble("rain", 0.0) > 0.05 ||
            current.optDouble("showers", 0.0) > 0.05 ||
            current.optInt("weather_code", 0) in 51..99
    } catch (_: Exception) {
        false
    } finally {
        connection.disconnect()
    }
}

@Composable
private fun AnimatedAppBackground(style: String, automaticRain: Boolean) {
    val transition = rememberInfiniteTransition(label = "appBackgroundMotion")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(7200, easing = androidx.compose.animation.core.LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "backgroundPhase"
    )
    val rainEnabled = style == "RAIN_3D" || (style == "AUTO_RAIN" && automaticRain)

    androidx.compose.foundation.Canvas(Modifier.fillMaxSize()) {
        // Soft ambient highlights keep the background visible without competing with content.
        val ambient = listOf(
            Offset(size.width * (0.14f + phase * 0.05f), size.height * 0.18f),
            Offset(size.width * (0.86f - phase * 0.04f), size.height * 0.48f),
            Offset(size.width * 0.48f, size.height * (0.82f - phase * 0.03f))
        )
        ambient.forEachIndexed { index, center ->
            val radius = size.width * (if (index == 1) 0.62f else 0.52f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF9BA6B0).copy(alpha = 0.12f),
                        Color(0xFFB7BEC5).copy(alpha = 0.055f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = radius
                ),
                radius = radius,
                center = center
            )
        }

        when (style) {
            "RAY" -> repeat(8) { index ->
                val x = size.width * (0.04f + index * 0.145f)
                val drift = phase * size.width * 0.10f
                drawLine(
                    color = Color(0xFF89939D).copy(alpha = 0.105f),
                    start = Offset(x + drift, 0f),
                    end = Offset(x - size.height * 0.20f + drift, size.height),
                    strokeWidth = size.width * 0.035f
                )
            }

            "BOKEH" -> repeat(18) { index ->
                val x = size.width * (((index * 37) % 97) / 100f)
                val baseY = size.height * (((index * 53) % 93) / 100f)
                val y = (baseY + phase * size.height * (if (index % 2 == 0) 0.035f else -0.025f) + size.height) % size.height
                val radius = size.width * (0.025f + (index % 4) * 0.008f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF87939E).copy(alpha = 0.17f),
                            Color(0xFF9BA5AE).copy(alpha = 0.07f),
                            Color.Transparent
                        ),
                        center = Offset(x, y),
                        radius = radius * 2.8f
                    ),
                    radius = radius * 2.8f,
                    center = Offset(x, y)
                )
            }
        }

        if (rainEnabled) {
            repeat(78) { index ->
                val x = size.width * (((index * 29) % 101) / 100f)
                val baseY = size.height * (((index * 47) % 103) / 100f)
                val travel = (phase * size.height * 1.9f + index * 31f) % (size.height + 80f)
                val y = (baseY + travel) % (size.height + 80f) - 40f
                val depth = 0.65f + (index % 5) * 0.12f
                drawLine(
                    color = Color(0xFF718392).copy(alpha = 0.20f * depth),
                    start = Offset(x, y),
                    end = Offset(x - 4.5f * depth, y + 24f * depth),
                    strokeWidth = 1.0f + depth * 0.45f
                )
            }
            repeat(12) { index ->
                val x = size.width * (((index * 17) % 91 + 5) / 100f)
                val y = size.height * (((index * 31) % 89 + 5) / 100f)
                drawCircle(
                    color = Color(0xFF8796A4).copy(alpha = 0.085f),
                    radius = 3.5f + (index % 3),
                    center = Offset(x, y)
                )
            }
        }
    }
}

private data class MemoryEntry(
    val uri: String,
    val story: String,
    val date: String
)

private data class SpecialDateEntry(val title: String, val dateMillis: Long)

private const val SPECIAL_DATES_PREFS = "dunia_kita_special_dates"
private const val SPECIAL_DATES_KEY = "saved_dates"

private fun loadSpecialDates(context: Context): List<SpecialDateEntry> = try {
    val raw = context.getSharedPreferences(SPECIAL_DATES_PREFS, Context.MODE_PRIVATE)
        .getString(SPECIAL_DATES_KEY, "[]") ?: "[]"
    val array = JSONArray(raw)
    List(array.length()) { index ->
        val item = array.getJSONObject(index)
        SpecialDateEntry(item.optString("title"), item.optLong("dateMillis"))
    }.filter { it.title.isNotBlank() && it.dateMillis > 0L }
} catch (_: Exception) {
    emptyList()
}

private fun persistSpecialDates(context: Context, items: List<SpecialDateEntry>) {
    val array = JSONArray()
    items.forEach { item ->
        array.put(JSONObject().put("title", item.title).put("dateMillis", item.dateMillis))
    }
    context.getSharedPreferences(SPECIAL_DATES_PREFS, Context.MODE_PRIVATE)
        .edit().putString(SPECIAL_DATES_KEY, array.toString()).apply()
}

private fun formatSpecialDate(dateMillis: Long): String =
    SimpleDateFormat("d MMM yyyy", Locale.forLanguageTag("id-ID")).format(Date(dateMillis))

private fun daysUntilNextSpecialDate(dateMillis: Long): Long {
    // Compare calendar dates, not elapsed milliseconds, to avoid timezone/DST rounding.
    val today = java.util.Calendar.getInstance().apply {
        set(java.util.Calendar.HOUR_OF_DAY, 0)
        set(java.util.Calendar.MINUTE, 0)
        set(java.util.Calendar.SECOND, 0)
        set(java.util.Calendar.MILLISECOND, 0)
    }
    val source = java.util.Calendar.getInstance().apply { timeInMillis = dateMillis }
    val next = (today.clone() as java.util.Calendar).apply {
        set(java.util.Calendar.MONTH, source.get(java.util.Calendar.MONTH))
        set(java.util.Calendar.DAY_OF_MONTH, 1)
        set(
            java.util.Calendar.DAY_OF_MONTH,
            minOf(source.get(java.util.Calendar.DAY_OF_MONTH), getActualMaximum(java.util.Calendar.DAY_OF_MONTH))
        )
    }
    if (next.before(today)) next.add(java.util.Calendar.YEAR, 1)

    fun dayNumber(calendar: java.util.Calendar): Long {
        val utc = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC"))
        utc.clear()
        utc.set(
            calendar.get(java.util.Calendar.YEAR),
            calendar.get(java.util.Calendar.MONTH),
            calendar.get(java.util.Calendar.DAY_OF_MONTH)
        )
        return utc.timeInMillis / 86_400_000L
    }
    return (dayNumber(next) - dayNumber(today)).coerceAtLeast(0L)
}

private const val MEMORY_PREFS = "dunia_kita_memories"
private const val MEMORY_KEY = "saved_items"

private const val PROFILE_PREFS = "dunia_kita_profile"
private const val PROFILE_NAME_KEY = "display_name"
private const val PROFILE_BIO_KEY = "bio"
private const val PROFILE_AVATAR_KEY = "avatar_path"

private const val NOTIFICATION_CHANNEL_ID = "dunia_kita_updates"

private fun ensureNotificationChannel(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val channel = NotificationChannel(
            NOTIFICATION_CHANNEL_ID,
            "Pembaruan Dunia Kita",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Pemberitahuan penting dari aplikasi Dunia Kita."
        }
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.createNotificationChannel(channel)
    }
}

private fun copyProfileImageToApp(context: Context, uri: Uri): String? {
    return try {
        val mime = context.contentResolver.getType(uri).orEmpty()
        val extension = when {
            mime.equals("image/gif", ignoreCase = true) -> "gif"
            mime.contains("png", ignoreCase = true) -> "png"
            mime.contains("webp", ignoreCase = true) -> "webp"
            else -> "jpg"
        }
        val destination = File(context.filesDir, "profile_avatar_${System.currentTimeMillis()}.$extension")
        val input = context.contentResolver.openInputStream(uri) ?: return null
        input.use { source ->
            FileOutputStream(destination).use { output -> source.copyTo(output) }
        }
        destination.absolutePath
    } catch (_: Exception) {
        null
    }
}

@Composable
private fun ProfileAvatar(
    path: String,
    modifier: Modifier = Modifier,
    imageLoader: ImageLoader
) {
    val context = LocalContext.current
    Box(
        modifier.clip(CircleShape).background(SoftGray),
        contentAlignment = Alignment.Center
    ) {
        if (path.isNotBlank() && File(path).exists()) {
            AsyncImage(
                model = ImageRequest.Builder(context).data(File(path)).crossfade(true).build(),
                imageLoader = imageLoader,
                contentDescription = "Foto profil",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            Icon(
                Icons.Outlined.PersonOutline,
                contentDescription = null,
                tint = Muted,
                modifier = Modifier.size(27.dp)
            )
        }
    }
}


private fun currentMemoryDate(): String =
    SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date())

private fun loadSavedMemories(context: Context): List<MemoryEntry> {
    return try {
        val raw = context.getSharedPreferences(MEMORY_PREFS, Context.MODE_PRIVATE)
            .getString(MEMORY_KEY, "[]") ?: "[]"
        val array = JSONArray(raw)
        List(array.length()) { index ->
            val item = array.getJSONObject(index)
            MemoryEntry(
                uri = item.optString("uri"),
                story = item.optString("story"),
                date = item.optString("date")
            )
        }.filter { it.uri.isNotBlank() }
    } catch (_: Exception) {
        emptyList()
    }
}

private fun persistMemories(context: Context, items: List<MemoryEntry>) {
    val array = JSONArray()
    items.forEach { item ->
        array.put(
            JSONObject()
                .put("uri", item.uri)
                .put("story", item.story)
                .put("date", item.date)
        )
    }
    context.getSharedPreferences(MEMORY_PREFS, Context.MODE_PRIVATE)
        .edit()
        .putString(MEMORY_KEY, array.toString())
        .apply()
}

private fun decodeMemoryPreview(context: Context, uriText: String): Bitmap? {
    return try {
        val uri = Uri.parse(uriText)
        val resolver = context.contentResolver
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
        var sample = 1
        while (bounds.outWidth / sample > 640 || bounds.outHeight / sample > 640) {
            sample *= 2
        }
        val options = BitmapFactory.Options().apply { inSampleSize = sample }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
    } catch (_: Exception) {
        null
    }
}


private const val GIPHY_API_KEY = "jthHwQca4loB6LXTXuWTbeGgCfXXLWKR"

private data class GiphyGif(val title: String, val previewUrl: String, val originalUrl: String)

private suspend fun searchGiphy(query: String): List<GiphyGif> = withContext(Dispatchers.IO) {
    val encoded = URLEncoder.encode(query, "UTF-8")
    val url = URL("https://api.giphy.com/v1/gifs/search?api_key=$GIPHY_API_KEY&q=$encoded&limit=24&rating=pg-13")
    val connection = (url.openConnection() as HttpURLConnection).apply {
        connectTimeout = 12000
        readTimeout = 15000
        requestMethod = "GET"
    }
    try {
        val response = connection.inputStream.bufferedReader().use { it.readText() }
        val data = JSONObject(response).optJSONArray("data") ?: JSONArray()
        List(data.length()) { index ->
            val item = data.getJSONObject(index)
            val images = item.optJSONObject("images") ?: JSONObject()
            val preview = images.optJSONObject("fixed_width")?.optString("url").orEmpty()
            val original = images.optJSONObject("original")?.optString("url").orEmpty()
            GiphyGif(item.optString("title", "GIF"), preview, original)
        }.filter { it.previewUrl.isNotBlank() && it.originalUrl.isNotBlank() }
    } finally {
        connection.disconnect()
    }
}

private suspend fun saveRemoteGif(context: Context, url: String): String? = withContext(Dispatchers.IO) {
    try {
        val connection = (URL(url).openConnection() as HttpURLConnection).apply {
            connectTimeout = 12000
            readTimeout = 20000
        }
        try {
            val destination = File(context.filesDir, "profile_giphy_${System.currentTimeMillis()}.gif")
            connection.inputStream.use { input ->
                FileOutputStream(destination).use { output -> input.copyTo(output) }
            }
            destination.absolutePath
        } finally {
            connection.disconnect()
        }
    } catch (_: Exception) {
        null
    }
}

@Composable
private fun GiphyPickerDialog(
    imageLoader: ImageLoader,
    onDismiss: () -> Unit,
    onSelect: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var query by rememberSaveable { mutableStateOf("cute") }
    var results by remember { mutableStateOf<List<GiphyGif>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("Cari GIF untuk foto profil.") }

    LaunchedEffect(Unit) {
        loading = true
        try {
            results = searchGiphy(query)
            message = if (results.isEmpty()) "GIF tidak ditemukan." else ""
        } catch (_: Exception) {
            message = "Gagal memuat GIF. Periksa koneksi internet."
        } finally {
            loading = false
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = White,
            modifier = Modifier.fillMaxWidth().heightIn(max = 620.dp)
        ) {
            Column(Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("GIF dari GIPHY", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text("Pilih animasi untuk foto profil.", color = Muted, fontSize = 10.sp)
                    }
                    TextButton(onClick = onDismiss) { Text("Tutup", color = Muted) }
                }
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        placeholder = { Text("Cari GIF…") },
                        shape = RoundedCornerShape(13.dp)
                    )
                    Spacer(Modifier.width(7.dp))
                    Button(
                        onClick = {
                            scope.launch {
                                loading = true
                                try {
                                    results = searchGiphy(query.trim().ifBlank { "cute" })
                                    message = if (results.isEmpty()) "GIF tidak ditemukan." else ""
                                } catch (_: Exception) {
                                    message = "Gagal memuat GIF. Periksa koneksi internet."
                                } finally {
                                    loading = false
                                }
                            }
                        },
                        enabled = !loading,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Ink)
                    ) { Text("Cari") }
                }
                Spacer(Modifier.height(10.dp))
                if (loading) {
                    Box(Modifier.fillMaxWidth().height(90.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Ink, modifier = Modifier.size(25.dp), strokeWidth = 2.dp)
                    }
                } else if (results.isEmpty()) {
                    Text(message, color = Muted, fontSize = 11.sp, modifier = Modifier.padding(vertical = 22.dp))
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f, fill = false).heightIn(max = 430.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(results) { gif ->
                            Row(
                                Modifier.fillMaxWidth()
                                    .clip(RoundedCornerShape(13.dp))
                                    .background(Color.Transparent)
                                    .clickable {
                                        scope.launch {
                                            loading = true
                                            val saved = saveRemoteGif(context, gif.originalUrl)
                                            loading = false
                                            if (saved != null) onSelect(saved)
                                            else message = "GIF gagal disimpan. Coba lagi."
                                        }
                                    }
                                    .padding(7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AsyncImage(
                                    model = gif.previewUrl,
                                    imageLoader = imageLoader,
                                    contentDescription = gif.title,
                                    modifier = Modifier.size(74.dp).clip(RoundedCornerShape(9.dp)),
                                    contentScale = ContentScale.Crop
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(gif.title.ifBlank { "GIF dari GIPHY" }, color = Ink, fontSize = 11.sp, maxLines = 2)
                                Spacer(Modifier.weight(1f))
                                Icon(Icons.Outlined.AddPhotoAlternate, contentDescription = "Pilih GIF", tint = Muted)
                            }
                        }
                    }
                }
                Text("Powered by GIPHY", color = Muted, fontSize = 9.sp, modifier = Modifier.align(Alignment.End).padding(top = 8.dp))
            }
        }
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Draw the Compose root behind Android's own status/navigation bars.
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.statusBarColor = android.graphics.Color.TRANSPARENT
        window.navigationBarColor = android.graphics.Color.TRANSPARENT
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isStatusBarContrastEnforced = false
            window.isNavigationBarContrastEnforced = false
            window.navigationBarDividerColor = android.graphics.Color.TRANSPARENT
        }
        setContent { DuniaKitaApp() }
    }
}

@Suppress("MissingPermission")
private fun loadDeviceLocation(context: Context, onResult: (Location?) -> Unit) {
    val manager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    val providers = listOf(
        LocationManager.NETWORK_PROVIDER,
        LocationManager.GPS_PROVIDER
    ).filter { provider ->
        try { manager.isProviderEnabled(provider) } catch (_: Exception) { false }
    }

    if (providers.isEmpty()) {
        onResult(null)
        return
    }

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        var pending = providers.size
        var bestLocation: Location? = null
        providers.forEach { provider ->
            try {
                manager.getCurrentLocation(
                    provider,
                    null,
                    ContextCompat.getMainExecutor(context)
                ) { found ->
                    if (found != null && (bestLocation == null || found.accuracy < bestLocation!!.accuracy)) {
                        bestLocation = found
                    }
                    pending -= 1
                    if (pending == 0) onResult(bestLocation)
                }
            } catch (_: SecurityException) {
                pending -= 1
                if (pending == 0) onResult(bestLocation)
            } catch (_: IllegalArgumentException) {
                pending -= 1
                if (pending == 0) onResult(bestLocation)
            }
        }
    } else {
        val lastKnown = providers.mapNotNull { provider ->
            try { manager.getLastKnownLocation(provider) } catch (_: SecurityException) { null }
        }.maxByOrNull { it.time }
        onResult(lastKnown)
    }
}

@Composable
private fun DuniaKitaApp() {
    val context = LocalContext.current
    val profilePrefs = remember(context) { context.getSharedPreferences(PROFILE_PREFS, Context.MODE_PRIVATE) }
    var displayName by rememberSaveable { mutableStateOf(profilePrefs.getString(PROFILE_NAME_KEY, "") ?: "") }
    var entered by rememberSaveable { mutableStateOf(profilePrefs.getBoolean("has_entered", false)) }
    var profileBio by rememberSaveable { mutableStateOf(profilePrefs.getString(PROFILE_BIO_KEY, "") ?: "") }
    var dailyNote by rememberSaveable { mutableStateOf(profilePrefs.getString("daily_note", "") ?: "") }
    val todayMoodKey = remember { SimpleDateFormat("yyyyMMdd", Locale.US).format(Date()) }
    var dailyMoodDate by rememberSaveable { mutableStateOf(profilePrefs.getString("daily_mood_date", "") ?: "") }
    var dailyMood by rememberSaveable {
        mutableStateOf(
            if (dailyMoodDate == todayMoodKey) profilePrefs.getString("daily_mood", "") ?: "" else ""
        )
    }
    LaunchedEffect(todayMoodKey) {
        if (dailyMoodDate != todayMoodKey) {
            dailyMoodDate = todayMoodKey
            dailyMood = ""
            profilePrefs.edit().putString("daily_mood_date", todayMoodKey).putString("daily_mood", "").apply()
        }
    }
    val todayTaskKey = remember { SimpleDateFormat("yyyyMMdd", Locale.US).format(Date()) }
    var dailyTaskDate by rememberSaveable { mutableStateOf(profilePrefs.getString("daily_task_date", "") ?: "") }
    var dailyTaskMask by rememberSaveable {
        mutableIntStateOf(if (dailyTaskDate == todayTaskKey) profilePrefs.getInt("daily_task_mask", 0) else 0)
    }
    LaunchedEffect(todayTaskKey) {
        if (dailyTaskDate != todayTaskKey) {
            dailyTaskDate = todayTaskKey
            dailyTaskMask = 0
            profilePrefs.edit().putString("daily_task_date", todayTaskKey).putInt("daily_task_mask", 0).apply()
        }
    }
    var profileImagePath by rememberSaveable { mutableStateOf(profilePrefs.getString(PROFILE_AVATAR_KEY, "") ?: "") }
    var showProfileEditor by rememberSaveable { mutableStateOf(false) }
    var showGiphyPicker by rememberSaveable { mutableStateOf(false) }
    var editingName by rememberSaveable { mutableStateOf("") }
    var editingBio by rememberSaveable { mutableStateOf("") }
    var draftProfileImagePath by rememberSaveable { mutableStateOf("") }
    val profileImageLoader = remember(context) {
        ImageLoader.Builder(context)
            .components {
                add(ImageDecoderDecoder.Factory())
                add(GifDecoder.Factory())
            }
            .build()
    }
    val coroutineScope = rememberCoroutineScope()
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    BackHandler(enabled = entered && selectedTab != 0) {
        selectedTab = 0
    }
    var backgroundStyle by rememberSaveable { mutableStateOf(profilePrefs.getString(BACKGROUND_STYLE_PREF, "BOKEH") ?: "BOKEH") }
    var automaticRain by remember { mutableStateOf(false) }
    var weatherStatus by remember { mutableStateOf("Menunggu lokasi untuk cuaca lokal.") }
    var inviteCode by rememberSaveable { mutableStateOf("") }
    var joinCode by rememberSaveable { mutableStateOf("") }
    var roomMessage by rememberSaveable { mutableStateOf("Belum ada ruang yang terhubung.") }
    var deviceLocation by remember { mutableStateOf<Location?>(null) }
    var locationMessage by rememberSaveable { mutableStateOf("Lokasi belum diaktifkan.") }
    var savedMemories by remember { mutableStateOf(loadSavedMemories(context)) }
    var specialDates by remember { mutableStateOf(loadSpecialDates(context)) }
    var specialDateRemindersEnabled by remember { mutableStateOf(SpecialDateReminderScheduler.isEnabled(context)) }
    var showSpecialDates by rememberSaveable { mutableStateOf(false) }
    var draftPhotoUris by remember { mutableStateOf<List<String>>(emptyList()) }
    var memoryStory by rememberSaveable { mutableStateOf("") }
    var memoryDate by rememberSaveable { mutableStateOf(currentMemoryDate()) }
    val memoryPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(4)
    ) { selected ->
        draftPhotoUris = selected.take(4).map { uri ->
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: SecurityException) {
                // Some photo picker implementations manage URI access internally.
            }
            uri.toString()
        }
    }

    val profilePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { selected ->
        selected?.let { uri ->
            coroutineScope.launch {
                val copiedPath = withContext(Dispatchers.IO) {
                    copyProfileImageToApp(context, uri)
                }
                if (copiedPath != null) {
                    if (draftProfileImagePath.isNotBlank() && draftProfileImagePath != profileImagePath) {
                        File(draftProfileImagePath).delete()
                    }
                    draftProfileImagePath = copiedPath
                }
            }
        }
    }
    val locationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            locationMessage = "Sedang mencari lokasi perangkat…"
            loadDeviceLocation(context) { found ->
                deviceLocation = found
                locationMessage = if (found != null) {
                    "Lokasi perangkat siap ditampilkan di peta."
                } else {
                    "Izin aktif, tetapi posisi belum ditemukan. Pastikan GPS menyala."
                }
            }
        } else {
            locationMessage = "Izin lokasi tidak diberikan. Peta tetap bisa digunakan."
        }
    }
    val specialDateReminderPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        specialDateRemindersEnabled = granted
        SpecialDateReminderScheduler.setEnabled(context, granted)
    }
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { _ ->
        val fineGranted = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarseGranted = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        if (fineGranted || coarseGranted) {
            locationMessage = "Sedang mencari lokasi perangkat…"
            loadDeviceLocation(context) { found ->
                deviceLocation = found
                locationMessage = if (found != null) {
                    "Lokasi perangkat siap ditampilkan di peta."
                } else {
                    "Izin aktif, tetapi posisi belum ditemukan. Pastikan GPS menyala."
                }
            }
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }
    LaunchedEffect(entered) {
        if (entered) {
            ensureNotificationChannel(context)
            SpecialDateReminderScheduler.schedule(context)
            val permissionPrefs = context.getSharedPreferences("dunia_kita_permissions", Context.MODE_PRIVATE)
            if (!permissionPrefs.getBoolean("first_run_permission_flow_done", false)) {
                permissionPrefs.edit().putBoolean("first_run_permission_flow_done", true).apply()
                val notificationGranted = Build.VERSION.SDK_INT < 33 ||
                    ContextCompat.checkSelfPermission(
                        context, Manifest.permission.POST_NOTIFICATIONS
                    ) == PackageManager.PERMISSION_GRANTED
                if (Build.VERSION.SDK_INT >= 33 && !notificationGranted) {
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    val fineGranted = ContextCompat.checkSelfPermission(
                        context, Manifest.permission.ACCESS_FINE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED
                    val coarseGranted = ContextCompat.checkSelfPermission(
                        context, Manifest.permission.ACCESS_COARSE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED
                    if (fineGranted || coarseGranted) {
                        locationMessage = "Sedang mencari lokasi perangkat…"
                        loadDeviceLocation(context) { found ->
                            deviceLocation = found
                            locationMessage = if (found != null) {
                                "Lokasi perangkat siap ditampilkan di peta."
                            } else {
                                "Izin aktif, tetapi posisi belum ditemukan. Pastikan GPS menyala."
                            }
                        }
                    } else {
                        locationPermissionLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            )
                        )
                    }
                }
            } else {
                val fineGranted = ContextCompat.checkSelfPermission(
                    context, Manifest.permission.ACCESS_FINE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
                val coarseGranted = ContextCompat.checkSelfPermission(
                    context, Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
                if (fineGranted || coarseGranted) {
                    loadDeviceLocation(context) { found ->
                        deviceLocation = found
                        locationMessage = if (found != null) {
                            "Lokasi perangkat siap ditampilkan di peta."
                        } else {
                            "Lokasi belum ditemukan. Pastikan GPS menyala."
                        }
                    }
                }
            }
        }
    }

    LaunchedEffect(backgroundStyle, deviceLocation?.latitude, deviceLocation?.longitude) {
        if (backgroundStyle == "AUTO_RAIN") {
            val currentLocation = deviceLocation
            if (currentLocation == null) {
                automaticRain = false
                weatherStatus = "Izinkan lokasi agar hujan mengikuti cuaca sekitar."
            } else {
                weatherStatus = "Memeriksa cuaca dari Open-Meteo…"
                val raining = withContext(Dispatchers.IO) {
                    fetchOpenMeteoRain(currentLocation.latitude, currentLocation.longitude)
                }
                automaticRain = raining
                weatherStatus = if (raining) "Cuaca sekitar terdeteksi hujan." else "Tidak terdeteksi hujan saat ini."
            }
        } else {
            automaticRain = false
            weatherStatus = "Efek latar dipilih manual."
        }
    }

    var updateInfo by remember { mutableStateOf<UpdateInfo?>(null) }
    LaunchedEffect(Unit) { updateInfo = UpdateManager.checkForUpdate(context) }


    val hostView = androidx.compose.ui.platform.LocalView.current
    SideEffect {
        val window = (hostView.context as? Activity)?.window
        if (window != null) {
            // Transparent system bars let the animated canvas continue underneath them.
            window.statusBarColor = android.graphics.Color.TRANSPARENT
            window.navigationBarColor = android.graphics.Color.TRANSPARENT
            androidx.core.view.WindowInsetsControllerCompat(window, window.decorView).apply {
                isAppearanceLightStatusBars = true
                isAppearanceLightNavigationBars = true
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                window.isStatusBarContrastEnforced = false
                window.isNavigationBarContrastEnforced = false
                window.navigationBarDividerColor = android.graphics.Color.TRANSPARENT
            }
        }
    }

    MaterialTheme(colorScheme = lightColorScheme(
        primary = Ink, background = Canvas, surface = White,
        onPrimary = White, onBackground = Ink, onSurface = Ink
    )) {
        if (!entered) {
            WelcomeScreen(
                name = displayName,
                onNameChange = { displayName = it },
                onContinue = {
                    if (displayName.isNotBlank()) {
                        displayName = displayName.trim()
                        profilePrefs.edit()
                            .putString(PROFILE_NAME_KEY, displayName)
                            .putBoolean("has_entered", true)
                            .apply()
                        entered = true
                    }
                }
            )
        } else {
            Box(Modifier.fillMaxSize().background(Canvas)) {
                AnimatedAppBackground(backgroundStyle, automaticRain)
                Scaffold(
                containerColor = Color.Transparent,
                bottomBar = {
                    Column(Modifier.fillMaxWidth()) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = Color(0xFDFCFBFA),
                            contentColor = Ink,
                            shape = RoundedCornerShape(topStart = 21.dp, topEnd = 21.dp),
                            border = BorderStroke(1.dp, Line),
                            shadowElevation = 7.dp
                        ) {
                            val tabs = listOf("Beranda", "Peta", "Ruang", "Kenangan", "Lainnya")
                            val icons = listOf(
                                Icons.Outlined.Home,
                                Icons.Outlined.Map,
                                Icons.Outlined.Link,
                                Icons.Outlined.PhotoLibrary,
                                Icons.Outlined.MoreHoriz
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(66.dp)
                                    .padding(horizontal = 5.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                tabs.forEachIndexed { index, label ->
                                    val selected = selectedTab == index
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight()
                                            .clip(RoundedCornerShape(13.dp))
                                            .selectable(
                                                selected = selected,
                                                onClick = { selectedTab = index },
                                                role = Role.Tab
                                            )
                                            .padding(vertical = 2.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .width(43.dp)
                                                .height(31.dp)
                                                .clip(RoundedCornerShape(11.dp))
                                                .background(
                                                    if (selected) Color(0xFFE7E9EC)
                                                    else Color.Transparent
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = icons[index],
                                                contentDescription = label,
                                                tint = if (selected) Ink else Muted,
                                                modifier = Modifier.size(21.dp)
                                            )
                                        }
                                        Spacer(Modifier.height(2.dp))
                                        Text(
                                            text = label,
                                            color = if (selected) Ink else Muted,
                                            fontSize = 10.sp,
                                            maxLines = 1,
                                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                            letterSpacing = 0.sp
                                        )
                                    }
                                }
                            }
                        }
                        // Leave Android's own Back/Home/Recents controls native and visible.
                        Spacer(Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars))
                    }
                }
            ) { padding ->
                when (selectedTab) {
                    0 -> HomeScreen(
                        name = displayName,
                        roomMessage = roomMessage,
                        avatarPath = profileImagePath,
                        imageLoader = profileImageLoader,
                        dailyMood = dailyMood,
                        onDailyMoodChange = { mood ->
                            dailyMood = mood
                            dailyMoodDate = todayMoodKey
                            profilePrefs.edit().putString("daily_mood_date", todayMoodKey).putString("daily_mood", mood).apply()
                        },
                        onOpenTab = { selectedTab = it },
                        modifier = Modifier.padding(padding)
                    )
                    1 -> MapScreen(
                        modifier = Modifier.padding(padding),
                        location = deviceLocation,
                        locationMessage = locationMessage,
                        onRequestLocation = {
                            val fineGranted = ContextCompat.checkSelfPermission(
                                context, Manifest.permission.ACCESS_FINE_LOCATION
                            ) == PackageManager.PERMISSION_GRANTED
                            val coarseGranted = ContextCompat.checkSelfPermission(
                                context, Manifest.permission.ACCESS_COARSE_LOCATION
                            ) == PackageManager.PERMISSION_GRANTED
                            if (fineGranted || coarseGranted) {
                                locationMessage = "Sedang mencari lokasi perangkat…"
                                loadDeviceLocation(context) { found ->
                                    deviceLocation = found
                                    locationMessage = if (found != null) {
                                        "Lokasi perangkat tampil di peta ini saja."
                                    } else {
                                        "Lokasi belum ditemukan. Aktifkan GPS dan coba lagi."
                                    }
                                }
                            } else {
                                locationPermissionLauncher.launch(
                                    arrayOf(
                                        Manifest.permission.ACCESS_FINE_LOCATION,
                                        Manifest.permission.ACCESS_COARSE_LOCATION
                                    )
                                )
                            }
                        }
                    )
                    2 -> PairScreen(
                        modifier = Modifier.padding(padding),
                        inviteCode = inviteCode,
                        joinCode = joinCode,
                        roomMessage = roomMessage,
                        onCreate = {
                            inviteCode = "DK-" + (100000..999999).random().toString()
                            roomMessage = "Kode undangan dibuat di perangkat ini. Sinkronisasi online belum aktif."
                        },
                        onJoinCodeChange = { joinCode = it.uppercase() },
                        onJoin = {
                            roomMessage = if (joinCode.isBlank()) {
                                "Masukkan kode undangan terlebih dahulu."
                            } else {
                                "Kode $joinCode dimasukkan. Koneksi antarperangkat belum tersedia di versi demo."
                            }
                        }
                    )
                    3 -> MemoriesScreen(
                        modifier = Modifier.padding(padding),
                        draftUris = draftPhotoUris,
                        savedItems = savedMemories,
                        story = memoryStory,
                        date = memoryDate,
                        onStoryChange = { memoryStory = it },
                        onDateChange = { memoryDate = it },
                        onChoosePhotos = {
                            memoryPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        onRemoveDraft = { uri -> draftPhotoUris = draftPhotoUris.filterNot { it == uri } },
                        onSave = {
                            val newItems = draftPhotoUris.map { uri ->
                                MemoryEntry(uri, memoryStory.trim(), memoryDate.trim().ifBlank { currentMemoryDate() })
                            }
                            if (newItems.isNotEmpty()) {
                                savedMemories = newItems + savedMemories
                                persistMemories(context, savedMemories)
                                draftPhotoUris = emptyList()
                                memoryStory = ""
                                memoryDate = currentMemoryDate()
                            }
                        },
                        onDeleteSaved = { item ->
                            savedMemories = savedMemories.filterNot { it == item }
                            persistMemories(context, savedMemories)
                        }
                    )
                    else -> MoreScreen(
                        modifier = Modifier.padding(padding),
                        name = displayName,
                        bio = profileBio,
                        avatarPath = profileImagePath,
                        imageLoader = profileImageLoader,
                        specialDateCount = specialDates.size,
                        backgroundStyle = backgroundStyle,
                        weatherStatus = weatherStatus,
                        dailyNote = dailyNote,
                        dailyTaskMask = dailyTaskMask,
                        onDailyTaskMaskChange = { mask ->
                            dailyTaskMask = mask
                            dailyTaskDate = todayTaskKey
                            profilePrefs.edit().putString("daily_task_date", todayTaskKey).putInt("daily_task_mask", mask).apply()
                        },
                        onDailyNoteChange = { note ->
                            dailyNote = note
                            profilePrefs.edit().putString("daily_note", note).apply()
                        },
                        onBackgroundStyleChange = { style ->
                            backgroundStyle = style
                            profilePrefs.edit().putString(BACKGROUND_STYLE_PREF, style).apply()
                        },
                        onOpenSpecialDates = { showSpecialDates = true },
                        onOpenMemories = { selectedTab = 3 },
                        onOpenRoom = { selectedTab = 2 },
                        onEditProfile = {
                            editingName = displayName
                            editingBio = profileBio
                            draftProfileImagePath = profileImagePath
                            showProfileEditor = true
                        }
                    )
                }
            }
            }
        }
        if (showProfileEditor) {
            AlertDialog(
                onDismissRequest = {
                    if (draftProfileImagePath.isNotBlank() && draftProfileImagePath != profileImagePath) {
                        File(draftProfileImagePath).delete()
                    }
                    showProfileEditor = false
                },
                title = { Text("Edit profil", color = Ink, fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ProfileAvatar(
                                path = draftProfileImagePath,
                                modifier = Modifier.size(64.dp),
                                imageLoader = profileImageLoader
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text("Foto profil", color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                Text("Foto biasa atau GIF animasi dari galeri.", color = Muted, fontSize = 10.sp, lineHeight = 14.sp)
                                TextButton(
                                    onClick = {
                                        profilePicker.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                    contentPadding = PaddingValues(0.dp)
                                ) {
                                    Text("Pilih dari galeri", color = Ink, fontSize = 11.sp)
                                }
                                TextButton(
                                    onClick = { showGiphyPicker = true },
                                    contentPadding = PaddingValues(0.dp)
                                ) {
                                    Text("Cari GIF GIPHY", color = Ink, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                        OutlinedTextField(
                            value = editingName,
                            onValueChange = { editingName = it },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            label = { Text("Nama") },
                            shape = RoundedCornerShape(13.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Ink,
                                unfocusedBorderColor = Line,
                                cursorColor = Ink
                            )
                        )
                        OutlinedTextField(
                            value = editingBio,
                            onValueChange = { editingBio = it.take(90) },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 2,
                            maxLines = 3,
                            label = { Text("Bio singkat") },
                            placeholder = { Text("Tulis sesuatu tentangmu…") },
                            shape = RoundedCornerShape(13.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Ink,
                                unfocusedBorderColor = Line,
                                cursorColor = Ink
                            )
                        )
                    }
                },
                confirmButton = {
                    TextButton(
                        enabled = editingName.isNotBlank(),
                        onClick = {
                            displayName = editingName.trim()
                            profileBio = editingBio.trim()
                            if (profileImagePath.isNotBlank() && profileImagePath != draftProfileImagePath) {
                                File(profileImagePath).delete()
                            }
                            profileImagePath = draftProfileImagePath
                            profilePrefs.edit()
                                .putString(PROFILE_NAME_KEY, displayName)
                                .putString(PROFILE_BIO_KEY, profileBio)
                                .putString(PROFILE_AVATAR_KEY, profileImagePath)
                                .apply()
                            showProfileEditor = false
                        }
                    ) { Text("Simpan", color = Ink) }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            if (draftProfileImagePath.isNotBlank() && draftProfileImagePath != profileImagePath) {
                                File(draftProfileImagePath).delete()
                            }
                            showProfileEditor = false
                        }
                    ) { Text("Batal", color = Muted) }
                },
                containerColor = White
            )
        }
        if (showGiphyPicker) {
            GiphyPickerDialog(
                imageLoader = profileImageLoader,
                onDismiss = { showGiphyPicker = false },
                onSelect = { path ->
                    if (draftProfileImagePath.isNotBlank() && draftProfileImagePath != profileImagePath) {
                        File(draftProfileImagePath).delete()
                    }
                    draftProfileImagePath = path
                    showGiphyPicker = false
                }
            )
        }
        if (showSpecialDates) {
            SpecialDatesDialog(
                items = specialDates,
                onDismiss = { showSpecialDates = false },
                remindersEnabled = specialDateRemindersEnabled,
                onRemindersChange = { enabled ->
                    val notificationGranted = Build.VERSION.SDK_INT < 33 ||
                        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
                    if (enabled && !notificationGranted) {
                        specialDateReminderPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        specialDateRemindersEnabled = enabled
                        SpecialDateReminderScheduler.setEnabled(context, enabled)
                    }
                },
                onAdd = { entry ->
                    specialDates = (specialDates + entry).sortedBy { daysUntilNextSpecialDate(it.dateMillis) }
                    persistSpecialDates(context, specialDates)
                    SpecialDateReminderScheduler.schedule(context)
                },
                onDelete = { entry ->
                    specialDates = specialDates.filterNot { it == entry }
                    persistSpecialDates(context, specialDates)
                    SpecialDateReminderScheduler.schedule(context)
                }
            )
        }
        updateInfo?.let { update ->
            AlertDialog(
                onDismissRequest = { updateInfo = null },
                title = { Text("Pembaruan tersedia") },
                text = { Text("Dunia Kita " + update.versionName + " sudah tersedia. Perbarui aplikasi untuk mendapatkan versi terbaru.") },
                confirmButton = {
                    TextButton(onClick = { UpdateManager.downloadAndInstall(context, update.downloadUrl) }) { Text("Perbarui sekarang") }
                },
                dismissButton = { TextButton(onClick = { updateInfo = null }) { Text("Nanti") } }
            )
        }
    }
}

@Composable
private fun MapScreen(
    modifier: Modifier = Modifier,
    location: Location?,
    locationMessage: String,
    onRequestLocation: () -> Unit
) {
    val context = LocalContext.current
    val deviceStatus = rememberDeviceStatus(context)
    var appliedLocationKey by remember { mutableStateOf<String?>(null) }

    Column(modifier.fillMaxSize().background(Color.Transparent).padding(top = 8.dp)) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 17.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    "PETA BERSAMA",
                    color = Muted,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.4.sp
                )
                Text("Jelajahi dunia.", color = Ink, fontSize = 23.sp, fontWeight = FontWeight.Bold)
            }
            OutlinedButton(
                onClick = onRequestLocation,
                shape = RoundedCornerShape(13.dp),
                contentPadding = PaddingValues(horizontal = 11.dp, vertical = 8.dp),
                border = BorderStroke(1.dp, Line)
            ) {
                Icon(
                    Icons.Outlined.MyLocation,
                    contentDescription = null,
                    modifier = Modifier.size(17.dp),
                    tint = Ink
                )
                Spacer(Modifier.width(6.dp))
                Text("Lokasi saya", color = Ink, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        Text(
            locationMessage,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 19.dp, vertical = 2.dp),
            color = Muted,
            fontSize = 10.sp,
            maxLines = 2
        )

        DeviceStatusPanel(
            status = deviceStatus,
            modifier = Modifier.padding(horizontal = 13.dp, vertical = 6.dp)
        )

        AndroidView(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(start = 13.dp, end = 13.dp, top = 7.dp, bottom = 10.dp)
                .clip(RoundedCornerShape(20.dp)),
            factory = { viewContext ->
                WebView(viewContext).apply {
                    setBackgroundColor(android.graphics.Color.rgb(239, 240, 241))
                    isVerticalScrollBarEnabled = false
                    isHorizontalScrollBarEnabled = false
                    overScrollMode = android.view.View.OVER_SCROLL_NEVER
                    settings.apply {
                        javaScriptEnabled = true
                        domStorageEnabled = true
                        loadsImagesAutomatically = true
                        blockNetworkImage = false
                        allowContentAccess = true
                        useWideViewPort = true
                        loadWithOverviewMode = true
                        setSupportZoom(true)
                        builtInZoomControls = true
                        displayZoomControls = false
                        cacheMode = WebSettings.LOAD_DEFAULT
                        userAgentString = "$userAgentString DuniaKita/1.0"
                        mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                    }
                    webChromeClient = WebChromeClient()
                    webViewClient = object : WebViewClient() {
                        override fun onPageFinished(view: WebView, url: String) {
                            super.onPageFinished(view, url)
                            view.postDelayed({
                                view.evaluateJavascript(
                                    "if(window.dkResize){window.dkResize();}",
                                    null
                                )
                            }, 250)
                        }

                        override fun onReceivedError(
                            view: WebView,
                            request: android.webkit.WebResourceRequest,
                            error: android.webkit.WebResourceError
                        ) {
                            super.onReceivedError(view, request, error)
                            val mapHost = request.url.host.orEmpty()
                            if (!request.isForMainFrame &&
                                (mapHost.contains("openstreetmap.org") ||
                                    mapHost.contains("jsdelivr.net"))
                            ) {
                                view.post {
                                    view.evaluateJavascript(
                                        "if(window.dkShowMapError){window.dkShowMapError();}",
                                        null
                                    )
                                }
                            }
                            if (request.isForMainFrame) {
                                view.loadDataWithBaseURL(
                                    "https://www.openstreetmap.org/",
                                    """
                                    <!doctype html><html lang="id"><head>
                                    <meta name="viewport" content="width=device-width, initial-scale=1">
                                    <style>
                                      html,body{margin:0;width:100%;height:100%;background:#f1f2f3}
                                      body{display:flex;align-items:center;justify-content:center;padding:24px;
                                      box-sizing:border-box;color:#202124;font:14px Arial,sans-serif;text-align:center}
                                      button{margin-top:12px;padding:11px 16px;border:0;border-radius:12px;
                                      background:#202124;color:white;font-weight:600}
                                    </style></head><body><div>
                                      <strong>Halaman peta terganggu</strong>
                                      <p>Periksa koneksi internet, lalu muat ulang peta.</p>
                                      <button onclick="location.reload()">Coba lagi</button>
                                    </div></body></html>
                                    """.trimIndent(),
                                    "text/html",
                                    "UTF-8",
                                    null
                                )
                            }
                        }
                        override fun onReceivedHttpError(
                            view: WebView,
                            request: android.webkit.WebResourceRequest,
                            errorResponse: android.webkit.WebResourceResponse
                        ) {
                            super.onReceivedHttpError(view, request, errorResponse)
                            val mapHost = request.url.host.orEmpty()
                            if ((mapHost.contains("openstreetmap.org") ||
                                    mapHost.contains("jsdelivr.net")) &&
                                errorResponse.statusCode >= 400
                            ) {
                                view.post {
                                    view.evaluateJavascript(
                                        "if(window.dkShowMapError){window.dkShowMapError();}",
                                        null
                                    )
                                }
                            }
                        }
                    }

                    val initialMapUrl =
                        "https://www.openstreetmap.org/export/embed.html?bbox=107.55%2C-6.96%2C107.69%2C-6.86&layer=mapnik"
                    loadDataWithBaseURL(
                        null,
                        """
                        <!doctype html>
                        <html lang="id">
                        <head>
                          <meta charset="utf-8">
                          <meta name="viewport" content="width=device-width, initial-scale=1, maximum-scale=1">
                          <style>
                            *{box-sizing:border-box}
                            html,body{width:100%;height:100%;margin:0;padding:0;overflow:hidden;background:#edf0f2}
                            #map,#map-fallback{position:absolute;inset:0;width:100%;height:100%;border:0}
                            #map{z-index:1}
                            #map-fallback{display:none;z-index:1;background:#edf0f2}
                            #map-message{position:absolute;z-index:1000;left:14px;right:14px;bottom:14px;
                              display:flex;align-items:center;gap:10px;padding:12px 13px;border-radius:14px;
                              background:rgba(255,255,255,.97);border:1px solid #e4e6e8;
                              color:#30343a;font:12px Arial,sans-serif;box-shadow:0 4px 18px rgba(20,24,28,.10)}
                            #map-message[hidden]{display:none}
                            #retry{margin-left:auto;border:0;border-radius:10px;padding:9px 11px;
                              background:#202124;color:#fff;font-size:11px;font-weight:600;white-space:nowrap}
                            .leaflet-control-attribution{font-size:10px!important}
                            .dk-user-dot{width:18px;height:18px;border:3px solid #fff;border-radius:50%;
                              background:#2879e8;box-shadow:0 1px 7px rgba(0,0,0,.35)}
                          </style>
                        </head>
                        <body>
                          <div id="map" aria-label="Peta interaktif OpenStreetMap"></div>
                          <iframe id="map-fallback" title="Peta OpenStreetMap cadangan"
                            src="$initialMapUrl" loading="eager" allowfullscreen></iframe>
                          <div id="map-message">
                            <span id="map-message-text">Memuat peta…</span>
                            <button id="retry" onclick="retryMap()">Coba lagi</button>
                          </div>
                          <script>
                            const mapElement=document.getElementById('map');
                            const fallbackFrame=document.getElementById('map-fallback');
                            const message=document.getElementById('map-message');
                            const messageText=document.getElementById('map-message-text');
                            let map=null;
                            let tiles=null;
                            let userMarker=null;
                            let accuracyCircle=null;
                            let loadedTiles=0;
                            let loadingTimer=null;
                            let pendingLocation=null;

                            function showMessage(text){
                              messageText.textContent=text;
                              message.hidden=false;
                            }
                            function hideMessage(){
                              if(loadingTimer) clearTimeout(loadingTimer);
                              message.hidden=true;
                            }
                            function useFallback(reason){
                              mapElement.style.display='none';
                              fallbackFrame.style.display='block';
                              showMessage(reason || 'Menampilkan peta OpenStreetMap cadangan.');
                            }
                            fallbackFrame.addEventListener('load',()=>{
                              if(fallbackFrame.style.display==='block'){
                                showMessage('Peta cadangan siap. © OpenStreetMap contributors');
                                setTimeout(()=>{message.hidden=true;},2400);
                              }
                            });

                            function updateFallbackLocation(lat,lon){
                              const dLat=0.045;
                              const dLon=0.055;
                              const bounds=[lon-dLon,lat-dLat,lon+dLon,lat+dLat].join('%2C');
                              fallbackFrame.src='https://www.openstreetmap.org/export/embed.html?bbox='+
                                bounds+'&layer=mapnik&marker='+encodeURIComponent(lat+','+lon);
                            }
                            function setUserLocation(lat,lon){
                              const latitude=Number(lat);
                              const longitude=Number(lon);
                              if(!Number.isFinite(latitude)||!Number.isFinite(longitude)) return;
                              pendingLocation=[latitude,longitude];
                              if(!map){
                                updateFallbackLocation(latitude,longitude);
                                return;
                              }
                              const point=[latitude,longitude];
                              if(!userMarker){
                                userMarker=L.marker(point,{
                                  title:'Lokasi perangkat',
                                  keyboard:false,
                                  icon:L.divIcon({
                                    className:'',
                                    html:'<div class="dk-user-dot"></div>',
                                    iconSize:[18,18],
                                    iconAnchor:[9,9]
                                  })
                                }).addTo(map).bindPopup('Lokasi perangkat');
                                accuracyCircle=L.circle(point,{
                                  radius:35,
                                  color:'#2879e8',
                                  weight:1,
                                  opacity:.5,
                                  fillColor:'#2879e8',
                                  fillOpacity:.08
                                }).addTo(map);
                              }else{
                                userMarker.setLatLng(point);
                                accuracyCircle.setLatLng(point);
                              }
                              map.setView(point,16,{animate:true});
                              userMarker.openPopup();
                            }

                            window.dkSetUserLocation=setUserLocation;
                            window.dkShowMapError=function(){
                              if(loadedTiles===0) showMessage('Peta belum berhasil dimuat. Periksa koneksi lalu coba lagi.');
                            };
                            window.dkResize=function(){
                              if(map) setTimeout(()=>map.invalidateSize(),100);
                            };
                            function retryMap(){
                              if(map&&tiles){
                                loadedTiles=0;
                                showMessage('Memuat ulang peta…');
                                tiles.redraw();
                                loadingTimer=setTimeout(()=>{
                                  if(loadedTiles===0) showMessage('Peta belum merespons. Periksa koneksi internet.');
                                },16000);
                              }else{
                                window.location.reload();
                              }
                            }

                            const css=document.createElement('link');
                            css.rel='stylesheet';
                            css.href='https://cdn.jsdelivr.net/npm/leaflet@1.9.4/dist/leaflet.css';
                            css.onerror=()=>useFallback('Peta interaktif tidak tersedia. Menampilkan peta cadangan.');
                            document.head.appendChild(css);
                            const script=document.createElement('script');
                            script.src='https://cdn.jsdelivr.net/npm/leaflet@1.9.4/dist/leaflet.js';
                            script.onerror=()=>useFallback('Peta interaktif tidak tersedia. Menampilkan peta cadangan.');
                            script.onload=()=>{
                              if(!window.L){useFallback('Komponen peta gagal dimuat.');return;}
                              try{
                                map=L.map('map',{
                                  zoomControl:false,
                                  attributionControl:true,
                                  preferCanvas:true
                                }).setView([-6.9175,107.6191],12);
                                L.control.zoom({position:'bottomright'}).addTo(map);
                                tiles=L.tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png',{
                                  maxZoom:19,
                                  attribution:'&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors',
                                  updateWhenIdle:true,
                                  keepBuffer:2
                                }).addTo(map);
                                tiles.on('tileload',()=>{
                                  loadedTiles+=1;
                                  hideMessage();
                                });
                                tiles.on('tileerror',()=>{
                                  if(loadedTiles===0) showMessage('Sebagian peta belum termuat. Periksa koneksi internet.');
                                });
                                loadingTimer=setTimeout(()=>{
                                  if(loadedTiles===0) showMessage('Peta belum merespons. Coba muat ulang.');
                                },18000);
                                setTimeout(()=>map.invalidateSize(),250);
                                if(pendingLocation) setUserLocation(pendingLocation[0],pendingLocation[1]);
                                if(window.dkPendingLocation) setUserLocation(window.dkPendingLocation[0],window.dkPendingLocation[1]);
                              }catch(error){
                                useFallback('Peta interaktif mengalami gangguan. Menampilkan peta cadangan.');
                              }
                            };
                            document.head.appendChild(script);
                            if(window.dkPendingLocation) pendingLocation=window.dkPendingLocation;
                          </script>
                        </body>
                        </html>
                        """.trimIndent(),
                        "text/html",
                        "UTF-8",
                        null
                    )
                }
            },
            update = { webView ->
                location?.let { current ->
                    val latitude = current.latitude
                    val longitude = current.longitude
                    val key = "$latitude,$longitude"
                    if (key != appliedLocationKey) {
                        appliedLocationKey = key
                        webView.evaluateJavascript(
                            "window.dkPendingLocation=[$latitude,$longitude];" +
                                "if(window.dkSetUserLocation){window.dkSetUserLocation($latitude,$longitude);}",
                            null
                        )
                    }
                }
            }
        )
    }
}

@Composable
private fun MoreScreen(
    modifier: Modifier = Modifier,
    name: String,
    bio: String,
    avatarPath: String,
    imageLoader: ImageLoader,
    specialDateCount: Int,
    backgroundStyle: String,
    weatherStatus: String,
    dailyNote: String,
    dailyTaskMask: Int,
    onDailyTaskMaskChange: (Int) -> Unit,
    onDailyNoteChange: (String) -> Unit,
    onBackgroundStyleChange: (String) -> Unit,
    onOpenSpecialDates: () -> Unit,
    onOpenMemories: () -> Unit,
    onOpenRoom: () -> Unit,
    onEditProfile: () -> Unit
) {
    Column(
        modifier.fillMaxSize().background(Color.Transparent)
            .verticalScroll(rememberScrollState())
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(11.dp)
    ) {
        var showDailyNote by rememberSaveable { mutableStateOf(false) }
        var draftDailyNote by rememberSaveable { mutableStateOf(dailyNote) }
        Text("AKUN & APLIKASI", color = Muted, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.6.sp)
        Text("Profil & lainnya.", color = Ink, fontSize = 25.sp, fontWeight = FontWeight.Bold)

        Surface(
            color = White,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, Line)
        ) {
            Row(
                Modifier.fillMaxWidth().padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ProfileAvatar(
                    path = avatarPath,
                    modifier = Modifier.size(58.dp),
                    imageLoader = imageLoader
                )
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(name.ifBlank { "Pengguna Dunia Kita" }, color = Ink, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    Text(bio.ifBlank { "Tambahkan bio singkat." }, color = Muted, fontSize = 10.sp, maxLines = 2, lineHeight = 14.sp)
                }
                TextButton(onClick = onEditProfile, contentPadding = PaddingValues(horizontal = 8.dp)) {
                    Text("Edit", color = Ink, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }


        Surface(
            color = White, shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, Line)
        ) {
            Column(Modifier.fillMaxWidth().padding(13.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Latar aplikasi", color = Ink, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text("Efek bergerak halus · tersimpan otomatis", color = Muted, fontSize = 9.sp)
                    }
                    Text("VISUAL", color = Muted, fontSize = 8.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                }
                val backgroundOptions = listOf(
                    "RAY" to "Ray", "BOKEH" to "Bokeh",
                    "AUTO_RAIN" to "Hujan otomatis", "RAIN_3D" to "Hujan 3D"
                )
                backgroundOptions.chunked(2).forEach { rowOptions ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        rowOptions.forEach { option ->
                            val selected = backgroundStyle == option.first
                            Surface(
                                modifier = Modifier.weight(1f).clickable { onBackgroundStyleChange(option.first) },
                                color = if (selected) Color(0xFFE9E8E4) else Color(0xFFF8F7F5),
                                shape = RoundedCornerShape(11.dp),
                                border = BorderStroke(1.dp, if (selected) Ink else Line)
                            ) {
                                Text(
                                    (if (selected) "✓  " else "") + option.second,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                    color = Ink, fontSize = 10.sp,
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
                if (backgroundStyle == "AUTO_RAIN") {
                    Text(weatherStatus, color = Muted, fontSize = 9.sp, lineHeight = 13.sp)
                }
            }
        }

        Text("MENU", color = Muted, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            FeatureCard(
                "Catatan pribadi",
                if (dailyNote.isBlank()) "Tulis hal penting hari ini" else dailyNote,
                Icons.Outlined.CalendarMonth,
                SoftGray,
                Modifier.weight(1f),
                onClick = { draftDailyNote = dailyNote; showDailyNote = true }
            )
            FeatureCard(
                "Tanggal spesial",
                if (specialDateCount == 0) "Buat hitung mundur" else "$specialDateCount momen tersimpan",
                Icons.Outlined.CalendarMonth,
                Color(0xFFEDEBE7),
                Modifier.weight(1f),
                onClick = onOpenSpecialDates
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            FeatureCard("Kenangan", "Album privat", Icons.Outlined.PhotoLibrary, Color(0xFFEDEBE7), Modifier.weight(1f), onClick = onOpenMemories)
            FeatureCard("Ruang", "Buka ruang bersama", Icons.Outlined.GroupAdd, SoftGray, Modifier.weight(1f), onClick = onOpenRoom)
        }
        Surface(
            color = White,
            shape = RoundedCornerShape(17.dp),
            border = BorderStroke(1.dp, Line)
        ) {
            Row(Modifier.fillMaxWidth().padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Code, contentDescription = null, tint = Ink, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(10.dp))
                Column {
                    Text("Developer", color = Ink, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    Text("Dunia Kita · Pengembangan aplikasi", color = Muted, fontSize = 10.sp)
                }
                Spacer(Modifier.weight(1f))
                Text("APP", color = Muted, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            }
        }
        Spacer(Modifier.height(3.dp))
        Surface(color = White, shape = RoundedCornerShape(17.dp), border = BorderStroke(1.dp, Line)) {
            Row(Modifier.fillMaxWidth().padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Lock, contentDescription = null, tint = Ink, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(10.dp))
                Text("Profil dan foto tersimpan di perangkat ini. Belum dibagikan secara online.", color = Muted, fontSize = 10.sp, lineHeight = 15.sp)
            }
        }
        if (showDailyNote) {
            AlertDialog(
                onDismissRequest = { showDailyNote = false },
                title = { Text("Catatan pribadi", color = Ink, fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        Text("Simpan pengingat atau hal yang ingin kamu ingat. Catatan hanya tersimpan di perangkat ini.", color = Muted, fontSize = 11.sp, lineHeight = 16.sp)
                        OutlinedTextField(
                            value = draftDailyNote,
                            onValueChange = { if (it.length <= 500) draftDailyNote = it },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 3,
                            maxLines = 5,
                            placeholder = { Text("Tulis catatan…") },
                            shape = RoundedCornerShape(13.dp)
                        )
                        Text("${draftDailyNote.length}/500", color = Muted, fontSize = 9.sp, modifier = Modifier.align(Alignment.End))
                        Divider(color = Line)
                        val dailyTasks = listOf("Rapikan ruang", "Selesaikan satu prioritas", "Siapkan keperluan besok")
                        val completedTasks = dailyTasks.indices.count { dailyTaskMask and (1 shl it) != 0 }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Agenda hari ini", color = Ink, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            Text("$completedTasks dari ${dailyTasks.size} selesai", color = Muted, fontSize = 9.sp)
                        }
                        dailyTasks.forEachIndexed { index, task ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(
                                    checked = dailyTaskMask and (1 shl index) != 0,
                                    onCheckedChange = { checked ->
                                        val nextMask = if (checked) dailyTaskMask or (1 shl index) else dailyTaskMask and (1 shl index).inv()
                                        onDailyTaskMaskChange(nextMask)
                                    }
                                )
                                Text(task, color = Ink, fontSize = 11.sp)
                            }
                        }
                        TextButton(onClick = { onDailyTaskMaskChange(0) }, contentPadding = PaddingValues(0.dp)) {
                            Text("Reset agenda", color = Muted, fontSize = 10.sp)
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { onDailyNoteChange(draftDailyNote.trim()); showDailyNote = false }) {
                        Text("Simpan", color = Ink, fontWeight = FontWeight.SemiBold)
                    }
                },
                dismissButton = {
                    Row {
                        if (dailyNote.isNotBlank()) {
                            TextButton(onClick = { onDailyNoteChange(""); draftDailyNote = ""; showDailyNote = false }) {
                                Text("Hapus", color = Muted)
                            }
                        }
                        TextButton(onClick = { showDailyNote = false }) { Text("Batal", color = Muted) }
                    }
                },
                shape = RoundedCornerShape(22.dp),
                containerColor = White
            )
        }
    }
}
@Composable
private fun SpecialDatesDialog(
    items: List<SpecialDateEntry>,
    onDismiss: () -> Unit,
    remindersEnabled: Boolean,
    onRemindersChange: (Boolean) -> Unit,
    onAdd: (SpecialDateEntry) -> Unit,
    onDelete: (SpecialDateEntry) -> Unit
) {
    val context = LocalContext.current
    var title by rememberSaveable { mutableStateOf("") }
    var selectedDate by rememberSaveable { mutableStateOf<Long?>(null) }
    var message by rememberSaveable { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.fillMaxWidth().heightIn(max = 680.dp),
            shape = RoundedCornerShape(22.dp),
            color = White
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(17.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Tanggal spesial", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text("Simpan momen yang ingin kalian ingat.", color = Muted, fontSize = 10.sp)
                    }
                    TextButton(onClick = onDismiss) { Text("Tutup", color = Muted) }
                }
                Row(
                    modifier = Modifier.fillMaxWidth()
                        .clip(RoundedCornerShape(13.dp))
                        .background(Canvas)
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("Pengingat otomatis", color = Ink, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        Text("Sekitar 09.00, sehari sebelum dan hari-H", color = Muted, fontSize = 9.sp)
                    }
                    Switch(
                        checked = remindersEnabled,
                        onCheckedChange = onRemindersChange,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = White,
                            checkedTrackColor = Ink,
                            uncheckedThumbColor = White,
                            uncheckedTrackColor = Muted.copy(alpha = 0.45f)
                        )
                    )
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it.take(40) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("Nama momen") },
                    placeholder = { Text("Contoh: Hari jadi") },
                    shape = RoundedCornerShape(13.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Ink,
                        unfocusedBorderColor = Line,
                        cursorColor = Ink
                    )
                )
                OutlinedButton(
                    onClick = {
                        val initial = java.util.Calendar.getInstance()
                        android.app.DatePickerDialog(
                            context,
                            { _, year, month, day ->
                                selectedDate = java.util.Calendar.getInstance().apply {
                                    clear()
                                    set(java.util.Calendar.YEAR, year)
                                    set(java.util.Calendar.MONTH, month)
                                    set(java.util.Calendar.DAY_OF_MONTH, day)
                                }.timeInMillis
                                message = ""
                            },
                            initial.get(java.util.Calendar.YEAR),
                            initial.get(java.util.Calendar.MONTH),
                            initial.get(java.util.Calendar.DAY_OF_MONTH)
                        ).show()
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(13.dp),
                    border = BorderStroke(1.dp, Line)
                ) {
                    Icon(Icons.Outlined.CalendarMonth, contentDescription = null, tint = Ink, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(selectedDate?.let { formatSpecialDate(it) } ?: "Pilih tanggal", color = Ink, fontSize = 11.sp)
                }
                Button(
                    onClick = {
                        val date = selectedDate
                        if (title.isBlank() || date == null) {
                            message = "Isi nama momen dan pilih tanggal."
                        } else {
                            onAdd(SpecialDateEntry(title.trim(), date))
                            title = ""
                            selectedDate = null
                            message = "Tanggal berhasil disimpan di perangkat ini."
                        }
                    },
                    enabled = title.isNotBlank() && selectedDate != null,
                    modifier = Modifier.fillMaxWidth().height(44.dp),
                    shape = RoundedCornerShape(13.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Ink,
                        disabledContainerColor = SoftGray,
                        disabledContentColor = Muted
                    )
                ) {
                    Text("Simpan tanggal", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
                if (message.isNotBlank()) Text(message, color = Muted, fontSize = 10.sp)
                Divider(color = Line)
                Text("MOMEN TERSIMPAN", color = Muted, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                if (items.isEmpty()) {
                    Text(
                        "Belum ada tanggal. Tambahkan hari penting agar hitung mundurnya muncul di sini.",
                        color = Muted,
                        fontSize = 11.sp,
                        lineHeight = 16.sp,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth().heightIn(max = 260.dp),
                        verticalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        items(items.sortedBy { daysUntilNextSpecialDate(it.dateMillis) }) { item ->
                            val days = daysUntilNextSpecialDate(item.dateMillis)
                            Surface(
                                color = Canvas,
                                shape = RoundedCornerShape(13.dp),
                                border = BorderStroke(1.dp, Line)
                            ) {
                                Row(
                                    Modifier.fillMaxWidth().padding(horizontal = 11.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(item.title, color = Ink, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                                        Text(
                                            formatSpecialDate(item.dateMillis),
                                            color = Muted,
                                            fontSize = 11.sp,
                                            maxLines = 1
                                        )
                                        Text(
                                            when (days) {
                                                0L -> "Hari ini"
                                                1L -> "Besok"
                                                else -> "$days hari lagi"
                                            },
                                            color = Ink,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                    IconButton(onClick = { onDelete(item) }, modifier = Modifier.size(34.dp)) {
                                        Icon(Icons.Outlined.DeleteOutline, contentDescription = "Hapus tanggal", tint = Muted, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }
                Text(
                    "Disimpan secara lokal di perangkat ini, belum tersinkron ke perangkat lain.",
                    color = Muted,
                    fontSize = 9.sp,
                    lineHeight = 13.sp
                )
            }
        }
    }
}

@Composable
private fun WelcomeScreen(name: String, onNameChange: (String) -> Unit, onContinue: () -> Unit) {
    BoxWithConstraints(
        modifier = Modifier.fillMaxSize().background(Canvas)
    ) {
        val compact = maxHeight < 690.dp
        val horizontalPadding = if (maxWidth < 360.dp) 20.dp else 25.dp
        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .padding(horizontal = horizontalPadding, vertical = if (compact) 18.dp else 25.dp),
            verticalArrangement = Arrangement.spacedBy(if (compact) 10.dp else 14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ConnectionMark(Modifier.size(39.dp))
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(
                        "DUNIA KITA",
                        color = Ink,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp
                    )
                    Text("Ruang untuk cerita kalian", color = Muted, fontSize = 10.sp)
                }
            }

            Spacer(Modifier.weight(1f))

            Column(verticalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 11.dp)) {
                Text(
                    "RUANG PRIVAT, CERITA BERSAMA",
                    color = Muted,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.35.sp
                )
                Text(
                    "Lebih dekat,\nsetiap hari.",
                    color = Ink,
                    fontSize = if (compact) 34.sp else 39.sp,
                    lineHeight = if (compact) 39.sp else 44.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-1.1).sp
                )
                Text(
                    "Simpan momen dan cerita bersama dalam satu ruang yang terasa milik kalian.",
                    color = Muted,
                    fontSize = 12.sp,
                    lineHeight = 18.sp
                )

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = White,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, Line)
                ) {
                    Column(
                        modifier = Modifier.padding(if (compact) 15.dp else 17.dp),
                        verticalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        Text(
                            "Mulai dengan nama panggilan",
                            color = Ink,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        OutlinedTextField(
                            value = name,
                            onValueChange = onNameChange,
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            placeholder = { Text("Nama panggilan", fontSize = 12.sp) },
                            leadingIcon = {
                                Icon(
                                    Icons.Outlined.PersonOutline,
                                    contentDescription = null,
                                    tint = Muted,
                                    modifier = Modifier.size(19.dp)
                                )
                            },
                            shape = RoundedCornerShape(13.dp),
                            textStyle = LocalTextStyle.current.copy(fontSize = 13.sp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Ink,
                                unfocusedBorderColor = Line,
                                focusedLabelColor = Ink,
                                cursorColor = Ink
                            )
                        )
                        Button(
                            onClick = onContinue,
                            enabled = name.isNotBlank(),
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            shape = RoundedCornerShape(13.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Ink,
                                disabledContainerColor = SoftGray,
                                disabledContentColor = Muted
                            )
                        ) {
                            Text("Masuk ke Dunia Kita", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                            Spacer(Modifier.width(8.dp))
                            Icon(Icons.Outlined.Link, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }

            Spacer(Modifier.weight(1f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Outlined.Lock, contentDescription = null, tint = Muted, modifier = Modifier.size(13.dp))
                Spacer(Modifier.width(7.dp))
                Text(
                    "Profil awal tersimpan di perangkat ini.",
                    color = Muted,
                    fontSize = 9.sp
                )
            }
        }
    }
}

@Composable
private fun HomeScreen(
    name: String,
    roomMessage: String,
    avatarPath: String,
    imageLoader: ImageLoader,
    dailyMood: String,
    onDailyMoodChange: (String) -> Unit,
    onOpenTab: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize().background(Color.Transparent)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 17.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    "RUANG PRIBADI",
                    color = Muted,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.4.sp
                )
                Text(
                    "Halo, ${name.ifBlank { "teman" }}",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Ink,
                    maxLines = 1
                )
            }
            ProfileAvatar(
                path = avatarPath,
                modifier = Modifier.size(44.dp),
                imageLoader = imageLoader
            )
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = Ink)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 19.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    "DUNIA KITA",
                    color = Color(0xFFBFC0BE),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.6.sp
                )
                Text(
                    "Hal sederhana yang ingin diingat.",
                    color = White,
                    fontSize = 21.sp,
                    lineHeight = 27.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    "Satu tempat untuk momen dan cerita kalian.",
                    color = Color(0xFFD5D5D2),
                    fontSize = 11.sp,
                    lineHeight = 16.sp
                )
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = White,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, Line)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(13.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("CHECK-IN HARIAN", color = Muted, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                        Text("Hari ini terasa bagaimana?", color = Ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Text(
                        if (dailyMood.isBlank()) "Belum diisi" else "Tersimpan",
                        color = Muted,
                        fontSize = 9.sp
                    )
                }
                val moods = listOf(
                    "Senang" to Icons.Outlined.SentimentVerySatisfied,
                    "Tenang" to Icons.Outlined.SentimentSatisfied,
                    "Biasa" to Icons.Outlined.SentimentNeutral,
                    "Lelah" to Icons.Outlined.SentimentDissatisfied
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    moods.forEach { (label, icon) ->
                        val selected = dailyMood == label
                        Surface(
                            modifier = Modifier.weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onDailyMoodChange(if (selected) "" else label) },
                            color = if (selected) Color(0xFFE8EAED) else Color(0xFFF7F7F5),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, if (selected) Ink else Line)
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 9.dp, horizontal = 2.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(icon, contentDescription = label, tint = Ink, modifier = Modifier.size(19.dp))
                                Text(label, color = Ink, fontSize = 9.sp, maxLines = 1,
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal)
                            }
                        }
                    }
                }
                Text(
                    "Check-in hanya tersimpan di perangkat ini.",
                    color = Muted,
                    fontSize = 9.sp
                )
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "AKSES CEPAT",
                color = Muted,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.4.sp
            )
            Spacer(Modifier.weight(1f))
            Text("Pilih ruang", color = Muted, fontSize = 9.sp)
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                modifier = Modifier.weight(1f).height(116.dp).clickable { onOpenTab(3) },
                shape = RoundedCornerShape(18.dp),
                color = White,
                border = BorderStroke(1.dp, Line)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(14.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Icon(Icons.Outlined.PhotoLibrary, contentDescription = null, tint = Ink, modifier = Modifier.size(22.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("Kenangan", color = Ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Text("Foto dan cerita", color = Muted, fontSize = 10.sp)
                    }
                }
            }
            Surface(
                modifier = Modifier.weight(1f).height(116.dp).clickable { onOpenTab(1) },
                shape = RoundedCornerShape(18.dp),
                color = White,
                border = BorderStroke(1.dp, Line)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(14.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Icon(Icons.Outlined.Map, contentDescription = null, tint = Ink, modifier = Modifier.size(22.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("Peta", color = Ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Text("Lokasi dan tempat", color = Muted, fontSize = 10.sp)
                    }
                }
            }
        }

        Spacer(Modifier.height(3.dp))

        Surface(
            modifier = Modifier.fillMaxWidth().clickable { onOpenTab(2) },
            shape = RoundedCornerShape(17.dp),
            color = White,
            border = BorderStroke(1.dp, Line)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 13.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Outlined.Link, contentDescription = null, tint = Ink, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("Ruang bersama", fontWeight = FontWeight.SemiBold, color = Ink, fontSize = 11.sp)
                    Text(
                        roomMessage,
                        color = Muted,
                        fontSize = 9.sp,
                        lineHeight = 13.sp,
                        maxLines = 2
                    )
                }
                Text("BUKA", color = Muted, fontSize = 8.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            }
        }
    }
}

@Composable
private fun PairScreen(
    modifier: Modifier = Modifier,
    inviteCode: String,
    joinCode: String,
    roomMessage: String,
    onCreate: () -> Unit,
    onJoinCodeChange: (String) -> Unit,
    onJoin: () -> Unit
) {
    Column(
        modifier = modifier.fillMaxSize().background(Color.Transparent)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 17.dp, vertical = 13.dp),
        verticalArrangement = Arrangement.spacedBy(11.dp)
    ) {
        Text("RUANG BERSAMA", color = Muted, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.6.sp)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Dua sisi, satu ruang.", color = Ink, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                Text("Hubungkan ruang privat lewat undangan.", color = Muted, fontSize = 11.sp)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                RoomAvatar("A")
                Spacer(Modifier.width(5.dp))
                Icon(Icons.Outlined.Link, contentDescription = null, tint = Muted, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(5.dp))
                RoomAvatar("B")
            }
        }
        Card(shape = RoundedCornerShape(19.dp), colors = CardDefaults.cardColors(containerColor = White), border = BorderStroke(1.dp, Line)) {
            Column(Modifier.fillMaxWidth().padding(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.GroupAdd, contentDescription = null, tint = Ink, modifier = Modifier.size(19.dp))
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text("Buat undangan", color = Ink, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text("Kode ini masih demo di perangkat ini.", color = Muted, fontSize = 10.sp)
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Button(
                        onClick = onCreate,
                        modifier = Modifier.weight(1f).height(43.dp),
                        shape = RoundedCornerShape(13.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Ink)
                    ) {
                        Text(if (inviteCode.isBlank()) "Buat kode" else "Kode baru", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                    if (inviteCode.isNotBlank()) {
                        Spacer(Modifier.width(10.dp))
                        Surface(color = Canvas, shape = RoundedCornerShape(12.dp)) {
                            Text(inviteCode, Modifier.padding(horizontal = 12.dp, vertical = 11.dp), color = Ink, fontSize = 14.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                        }
                    }
                }
            }
        }
        Card(shape = RoundedCornerShape(19.dp), colors = CardDefaults.cardColors(containerColor = White), border = BorderStroke(1.dp, Line)) {
            Column(Modifier.fillMaxWidth().padding(14.dp)) {
                Text("Gabung dengan kode", color = Ink, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = joinCode,
                        onValueChange = onJoinCodeChange,
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        placeholder = { Text("DK-000000", fontSize = 12.sp) },
                        shape = RoundedCornerShape(13.dp),
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Ink, unfocusedBorderColor = Line, cursorColor = Ink)
                    )
                    Button(
                        onClick = onJoin,
                        modifier = Modifier.height(54.dp),
                        shape = RoundedCornerShape(13.dp),
                        contentPadding = PaddingValues(horizontal = 13.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Ink)
                    ) {
                        Text("Gabung", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
        Spacer(Modifier.height(3.dp))
        Text(
            "$roomMessage  •  Belum ada sinkronisasi online.",
            color = Muted, fontSize = 9.sp, lineHeight = 13.sp, maxLines = 2
        )
    }
}
@Composable
private fun RoomAvatar(letter: String) {
    Box(Modifier.size(48.dp).clip(CircleShape).background(Color(0xFF414246)), contentAlignment = Alignment.Center) {
        Text(letter, color = White, fontWeight = FontWeight.SemiBold, fontSize = 17.sp)
    }
}

@Composable
private fun ConnectionMark(modifier: Modifier = Modifier) {
    Box(modifier = modifier.clip(RoundedCornerShape(15.dp)).background(Ink), contentAlignment = Alignment.Center) {
        Icon(Icons.Outlined.Link, contentDescription = "Ikon koneksi Dunia Kita", tint = White, modifier = Modifier.size(23.dp))
    }
}

@Composable
private fun FeatureCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    Card(
        modifier = modifier.then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = color)
    ) {
        Column(Modifier.fillMaxWidth().padding(15.dp)) {
            Icon(icon, contentDescription = title, tint = Ink, modifier = Modifier.size(25.dp))
            Spacer(Modifier.height(12.dp))
            Text(title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Ink)
            Text(subtitle, color = Muted, fontSize = 10.sp)
        }
    }
}

@Composable
private fun MemoriesScreen(
    modifier: Modifier = Modifier,
    draftUris: List<String>,
    savedItems: List<MemoryEntry>,
    story: String,
    date: String,
    onStoryChange: (String) -> Unit,
    onDateChange: (String) -> Unit,
    onChoosePhotos: () -> Unit,
    onRemoveDraft: (String) -> Unit,
    onSave: () -> Unit,
    onDeleteSaved: (MemoryEntry) -> Unit
) {
    var memoryQuery by rememberSaveable { mutableStateOf("") }
    val hasDraft = draftUris.isNotEmpty()
    val filteredSavedItems = savedItems.filter { item ->
        memoryQuery.isBlank() ||
            item.story.contains(memoryQuery, ignoreCase = true) ||
            item.date.contains(memoryQuery, ignoreCase = true)
    }
    val previewItems = if (hasDraft) {
        draftUris.take(4).map { MemoryEntry(it, story, date) }
    } else {
        filteredSavedItems.take(4)
    }

    Column(
        modifier.fillMaxSize().background(Color.Transparent).padding(horizontal = 15.dp, vertical = 9.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("KOLEKSI PRIBADI", color = Muted, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                Text("Kenangan", color = Ink, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            }
            Surface(color = White, shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, Line)) {
                Text(
                    "${savedItems.size} tersimpan",
                    Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    color = Muted,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        if (savedItems.size > 4 && !hasDraft) {
            OutlinedTextField(
                value = memoryQuery,
                onValueChange = { memoryQuery = it.take(60) },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                singleLine = true,
                placeholder = { Text("Cari cerita atau tanggal…", fontSize = 11.sp) },
                shape = RoundedCornerShape(13.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Ink,
                    unfocusedBorderColor = Line,
                    cursorColor = Ink
                ),
                textStyle = LocalTextStyle.current.copy(fontSize = 11.sp)
            )
        }

        OutlinedTextField(
            value = story,
            onValueChange = onStoryChange,
            modifier = Modifier.fillMaxWidth().height(58.dp),
            singleLine = true,
            placeholder = { Text("Tulis cerita singkat…", fontSize = 12.sp) },
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Ink,
                unfocusedBorderColor = Line,
                cursorColor = Ink
            ),
            textStyle = LocalTextStyle.current.copy(fontSize = 12.sp)
        )

        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = date,
                onValueChange = onDateChange,
                modifier = Modifier.weight(1f).height(54.dp),
                singleLine = true,
                label = { Text("Tanggal", fontSize = 10.sp) },
                shape = RoundedCornerShape(13.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Ink,
                    unfocusedBorderColor = Line,
                    cursorColor = Ink
                ),
                textStyle = LocalTextStyle.current.copy(fontSize = 11.sp)
            )
            OutlinedButton(
                onClick = onChoosePhotos,
                modifier = Modifier.height(52.dp),
                shape = RoundedCornerShape(13.dp),
                contentPadding = PaddingValues(horizontal = 11.dp),
                border = BorderStroke(1.dp, Line)
            ) {
                Icon(Icons.Outlined.AddPhotoAlternate, contentDescription = null, tint = Ink, modifier = Modifier.size(17.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (hasDraft) "${draftUris.size}/4 foto" else "Pilih foto", color = Ink, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        Button(
            onClick = onSave,
            enabled = hasDraft,
            modifier = Modifier.fillMaxWidth().height(43.dp),
            shape = RoundedCornerShape(13.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Ink,
                disabledContainerColor = SoftGray,
                disabledContentColor = Muted
            )
        ) {
            Text(if (hasDraft) "Simpan kenangan" else "Pilih foto untuk mulai", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                if (hasDraft) "PRATINJAU FOTO" else if (memoryQuery.isNotBlank()) "HASIL PENCARIAN" else "TERBARU",
                color = Muted,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.4.sp
            )
            Spacer(Modifier.weight(1f))
            if (hasDraft) {
                Text("Belum disimpan", color = Muted, fontSize = 9.sp)
            } else if (savedItems.isNotEmpty()) {
                Text(
                    if (memoryQuery.isNotBlank()) "${filteredSavedItems.size} cocok" else "Pilih foto untuk album baru",
                    color = Muted,
                    fontSize = 9.sp
                )
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth().weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            repeat(2) { rowIndex ->
                Row(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    repeat(2) { columnIndex ->
                        val index = rowIndex * 2 + columnIndex
                        if (index < previewItems.size) {
                            val item = previewItems[index]
                            MemoryPhotoCard(
                                item = item,
                                modifier = Modifier.weight(1f).fillMaxHeight(),
                                onDelete = {
                                    if (hasDraft) onRemoveDraft(item.uri) else onDeleteSaved(item)
                                }
                            )
                        } else {
                            MemoryEmptySlot(
                                modifier = Modifier.weight(1f).fillMaxHeight(),
                                title = if (previewItems.isEmpty() && memoryQuery.isNotBlank()) "Tidak ditemukan" else if (previewItems.isEmpty()) "Ruang foto" else "Tambah foto",
                                subtitle = if (previewItems.isEmpty() && memoryQuery.isNotBlank()) "Coba kata lain" else if (previewItems.isEmpty()) "Pilih hingga 4 foto" else "Slot kosong"
                            )
                        }
                    }
                }
            }
        }

        Text(
            "Foto dan cerita disimpan di perangkat ini.",
            modifier = Modifier.fillMaxWidth(),
            color = Muted,
            fontSize = 9.sp,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun MemoryPhotoCard(
    item: MemoryEntry,
    modifier: Modifier = Modifier,
    onDelete: () -> Unit
) {
    val context = LocalContext.current
    var bitmap by remember(item.uri) { mutableStateOf<Bitmap?>(null) }
    LaunchedEffect(item.uri) {
        bitmap = withContext(Dispatchers.IO) {
            decodeMemoryPreview(context, item.uri)
        }
    }
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(17.dp),
        colors = CardDefaults.cardColors(containerColor = SoftGray),
        border = BorderStroke(1.dp, Line)
    ) {
        Box(Modifier.fillMaxSize()) {
            if (bitmap != null) {
                Image(
                    bitmap = bitmap!!.asImageBitmap(),
                    contentDescription = "Foto kenangan",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Box(
                    Modifier.fillMaxSize().background(SoftGray),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Outlined.PhotoLibrary, contentDescription = null, tint = Muted, modifier = Modifier.size(25.dp))
                }
            }
            Box(
                Modifier.align(Alignment.BottomStart).fillMaxWidth()
                    .background(Color(0xB8202124)).padding(horizontal = 9.dp, vertical = 7.dp)
            ) {
                Column {
                    Text(
                        item.date.ifBlank { "Tanpa tanggal" },
                        color = White,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                    if (item.story.isNotBlank()) {
                        Text(
                            item.story,
                            color = Color(0xFFEAE9E5),
                            fontSize = 9.sp,
                            maxLines = 1
                        )
                    }
                }
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier.align(Alignment.TopEnd).padding(3.dp).size(31.dp)
                    .clip(CircleShape).background(Color(0xB8202124))
            ) {
                Icon(Icons.Outlined.DeleteOutline, contentDescription = "Hapus foto", tint = White, modifier = Modifier.size(17.dp))
            }
        }
    }
}

@Composable
private fun MemoryEmptySlot(
    modifier: Modifier = Modifier,
    title: String,
    subtitle: String
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(17.dp),
        colors = CardDefaults.cardColors(containerColor = White),
        border = BorderStroke(1.dp, Line)
    ) {
        Column(
            Modifier.fillMaxSize().padding(8.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Outlined.PhotoLibrary, contentDescription = null, tint = Muted, modifier = Modifier.size(21.dp))
            Spacer(Modifier.height(5.dp))
            Text(title, color = Ink, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = Muted, fontSize = 9.sp)
        }
    }
}

