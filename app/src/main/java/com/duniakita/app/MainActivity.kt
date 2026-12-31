package com.duniakita.app

import android.os.Bundle
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.LaunchedEffect
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.GroupAdd
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Pets
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.viewinterop.AndroidView
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Ink = Color(0xFF202124)
private val Muted = Color(0xFF85868A)
private val Canvas = Color(0xFFF6F5F2)
private val SoftGray = Color(0xFFEAE9E5)
private val White = Color(0xFFFFFFFF)
private val Line = Color(0xFFE5E3DE)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { DuniaKitaApp() }
    }
}

@Composable
private fun DuniaKitaApp() {
    var displayName by rememberSaveable { mutableStateOf("") }
    var entered by rememberSaveable { mutableStateOf(false) }
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var inviteCode by rememberSaveable { mutableStateOf("") }
    var joinCode by rememberSaveable { mutableStateOf("") }
    var roomMessage by rememberSaveable { mutableStateOf("Belum ada ruang yang terhubung.") }
    val context = LocalContext.current
    var updateInfo by remember { mutableStateOf<UpdateInfo?>(null) }
    LaunchedEffect(Unit) { updateInfo = UpdateManager.checkForUpdate(context) }

    MaterialTheme(colorScheme = lightColorScheme(
        primary = Ink, background = Canvas, surface = White,
        onPrimary = White, onBackground = Ink, onSurface = Ink
    )) {
        if (!entered) {
            WelcomeScreen(
                name = displayName,
                onNameChange = { displayName = it },
                onContinue = { if (displayName.isNotBlank()) entered = true }
            )
        } else {
            Scaffold(
                containerColor = Canvas,
                bottomBar = {
                    NavigationBar(
                        modifier = Modifier.height(76.dp),
                        containerColor = White,
                        contentColor = Ink,
                        tonalElevation = 8.dp
                    ) {
                        val tabs = listOf("Beranda", "Peta", "Ruang", "Kenangan", "Lainnya")
                        val icons = listOf(
                            Icons.Outlined.Home, Icons.Outlined.Map, Icons.Outlined.Link,
                            Icons.Outlined.PhotoLibrary, Icons.Outlined.MoreHoriz
                        )
                        tabs.forEachIndexed { index, label ->
                            NavigationBarItem(
                                selected = selectedTab == index,
                                onClick = { selectedTab = index },
                                alwaysShowLabel = true,
                                icon = { Icon(icons[index], contentDescription = label, modifier = Modifier.size(21.dp)) },
                                label = { Text(label, fontSize = 10.sp, maxLines = 1) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Ink, selectedTextColor = Ink,
                                    indicatorColor = SoftGray, unselectedIconColor = Muted,
                                    unselectedTextColor = Muted
                                )
                            )
                        }
                    }
                }
            ) { padding ->
                when (selectedTab) {
                    0 -> HomeScreen(displayName, roomMessage, Modifier.padding(padding))
                    1 -> MapScreen(Modifier.padding(padding))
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
                    3 -> SimpleScreen("Kenangan", "Simpan foto dan cerita yang ingin kamu ingat.", Icons.Outlined.PhotoLibrary, Modifier.padding(padding))
                    else -> MoreScreen(Modifier.padding(padding))
                }
            }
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
private fun MapScreen(modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize().background(Canvas)) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp)) {
            Text("PETA BERSAMA", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.7.sp)
            Spacer(Modifier.height(5.dp))
            Text("Jelajahi dunia.", color = Ink, fontSize = 27.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text("Peta OpenStreetMap. Berbagi lokasi belum diaktifkan.", color = Muted, fontSize = 11.sp)
        }
        AndroidView(
            modifier = Modifier.fillMaxSize().padding(start = 12.dp, end = 12.dp, bottom = 12.dp).clip(RoundedCornerShape(22.dp)),
            factory = { context ->
                WebView(context).apply {
                    webViewClient = WebViewClient()
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    loadDataWithBaseURL(
                        "https://www.openstreetmap.org/",
                        """
                        <!doctype html><html><head>
                        <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0">
                        <link rel="stylesheet" href="https://unpkg.com/leaflet@1.9.4/dist/leaflet.css">
                        <script src="https://unpkg.com/leaflet@1.9.4/dist/leaflet.js"></script>
                        <style>html,body,#map{height:100%;width:100%;margin:0;background:#f2f1ed}.leaflet-control-attribution{font-size:9px}</style>
                        </head><body><div id="map"></div><script>
                        const map=L.map('map').setView([-2.5,118],5);
                        L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png',{
                          maxZoom:19, attribution:'&copy; OpenStreetMap contributors'
                        }).addTo(map);
                        </script></body></html>
                        """.trimIndent(),
                        "text/html",
                        "UTF-8",
                        null
                    )
                }
            }
        )
    }
}

@Composable
private fun MoreScreen(modifier: Modifier = Modifier) {
    Column(
        modifier.fillMaxSize().background(Canvas).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(13.dp)
    ) {
        Text("LAINNYA", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.7.sp)
        Text("Ruang kalian.", color = Ink, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Text("Fitur tambahan dikumpulkan di sini supaya navigasi utama tetap sederhana.", color = Muted, fontSize = 12.sp, lineHeight = 18.sp)
        FeatureCard("Teman kecil", "Rawat hewan virtual bersama", Icons.Outlined.Pets, SoftGray, Modifier.fillMaxWidth())
        FeatureCard("Tanggal spesial", "Simpan hari penting kalian", Icons.Outlined.CalendarMonth, Color(0xFFEDEBE7), Modifier.fillMaxWidth())
    }
}

@Composable
private fun WelcomeScreen(name: String, onNameChange: (String) -> Unit, onContinue: () -> Unit) {
    Column(
        Modifier.fillMaxSize().background(Canvas).padding(horizontal = 26.dp, vertical = 30.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            ConnectionMark(Modifier.size(42.dp))
            Spacer(Modifier.width(11.dp))
            Column {
                Text("DUNIA KITA", color = Ink, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.6.sp)
                Text("A little place for us", color = Muted, fontSize = 10.sp)
            }
        }
        Column {
            Text("YOUR SPACE.\nYOUR STORY.", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp, lineHeight = 18.sp)
            Spacer(Modifier.height(13.dp))
            Text("Dunia yang\nlebih dekat.", color = Ink, fontSize = 39.sp, lineHeight = 44.sp, fontWeight = FontWeight.Bold, letterSpacing = (-1).sp)
            Spacer(Modifier.height(13.dp))
            Text(
                "Simpan momen, berbagi cerita, dan bangun ruang privat bersama seseorang yang berarti.",
                color = Muted, fontSize = 14.sp, lineHeight = 22.sp
            )
            Spacer(Modifier.height(28.dp))
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = White),
                border = BorderStroke(1.dp, Line)
            ) {
                Column(Modifier.fillMaxWidth().padding(19.dp)) {
                    Text("Mulai dari sini", color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                    Spacer(Modifier.height(5.dp))
                    Text("Bagaimana kami memanggilmu?", color = Muted, fontSize = 12.sp)
                    Spacer(Modifier.height(13.dp))
                    OutlinedTextField(
                        value = name,
                        onValueChange = onNameChange,
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        placeholder = { Text("Nama panggilan") },
                        leadingIcon = { Icon(Icons.Outlined.PersonOutline, contentDescription = null, tint = Muted) },
                        shape = RoundedCornerShape(15.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Ink, unfocusedBorderColor = Line,
                            focusedLabelColor = Ink, cursorColor = Ink
                        )
                    )
                    Spacer(Modifier.height(13.dp))
                    Button(
                        onClick = onContinue,
                        enabled = name.isNotBlank(),
                        modifier = Modifier.fillMaxWidth().height(53.dp),
                        shape = RoundedCornerShape(15.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Ink)
                    ) {
                        Text("Lanjutkan", fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.width(9.dp))
                        Icon(Icons.Outlined.Link, contentDescription = null, modifier = Modifier.size(17.dp))
                    }
                }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.Lock, contentDescription = null, tint = Muted, modifier = Modifier.size(13.dp))
            Spacer(Modifier.width(7.dp))
            Text("Ruang personal dimulai dengan privasi.", color = Muted, fontSize = 10.sp)
            Spacer(Modifier.weight(1f))
            Text("VERSION 0.1", color = Muted, fontSize = 9.sp, letterSpacing = 1.sp)
        }
    }
}

@Composable
private fun HomeScreen(name: String, roomMessage: String, modifier: Modifier = Modifier) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("YOUR PRIVATE CORNER", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.5.sp)
                    Text("Halo, $name", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Ink)
                }
                ConnectionMark(Modifier.size(44.dp))
            }
        }
        item {
            Card(shape = RoundedCornerShape(25.dp), colors = CardDefaults.cardColors(containerColor = Ink)) {
                Column(Modifier.fillMaxWidth().padding(21.dp)) {
                    Text("DUNIA KITA  /  01", color = Color(0xFFB9BAB8), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                    Spacer(Modifier.height(12.dp))
                    Text("Hal kecil yang\nberarti besar.", color = White, fontSize = 27.sp, lineHeight = 32.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(10.dp))
                    Text("Sebuah tempat untuk menyimpan cerita kalian.", color = Color(0xFFD5D5D2), fontSize = 12.sp)
                }
            }
        }
        item {
            Text("Jelajahi ruang", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Ink)
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(11.dp)) {
                FeatureCard("Kenangan", "Foto & cerita", Icons.Outlined.PhotoLibrary, SoftGray, Modifier.weight(1f))
                FeatureCard("Teman kecil", "Rawat bersama", Icons.Outlined.Pets, Color(0xFFEDEBE7), Modifier.weight(1f))
            }
        }
        item {
            Card(shape = RoundedCornerShape(19.dp), colors = CardDefaults.cardColors(containerColor = White), border = BorderStroke(1.dp, Line)) {
                Row(Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Lock, contentDescription = null, tint = Ink)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("Status ruang", fontWeight = FontWeight.SemiBold, color = Ink, fontSize = 13.sp)
                        Text(roomMessage, color = Muted, fontSize = 11.sp, lineHeight = 16.sp)
                    }
                }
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
    LazyColumn(
        modifier = modifier.fillMaxSize().background(Canvas),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 25.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(15.dp)
    ) {
        item {
            Text("RUANG BERSAMA", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.8.sp)
            Spacer(Modifier.height(7.dp))
            Text("Dua sisi,\nsatu ruang.", color = Ink, fontSize = 32.sp, lineHeight = 37.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(7.dp))
            Text("Hubungkan ruang privat kalian lewat undangan.", color = Muted, fontSize = 13.sp)
        }
        item {
            Card(shape = RoundedCornerShape(25.dp), colors = CardDefaults.cardColors(containerColor = Ink)) {
                Column(Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("PRIVATE CONNECTION", color = Color(0xFFBFC0BD), fontSize = 9.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(19.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                        RoomAvatar("A")
                        Spacer(Modifier.width(12.dp))
                        Box(Modifier.width(54.dp).height(1.dp).background(Color(0xFF77797B)))
                        Box(Modifier.offset(x = (-27).dp).size(25.dp).clip(CircleShape).background(Color(0xFF3A3B3E)), contentAlignment = Alignment.Center) {
                            Icon(Icons.Outlined.Link, contentDescription = null, tint = White, modifier = Modifier.size(14.dp))
                        }
                        Spacer(Modifier.width((-15).dp))
                        RoomAvatar("B")
                    }
                    Spacer(Modifier.height(15.dp))
                    Text("A space made for two", color = White, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(5.dp))
                    Text("Undangan hanya dibagikan oleh pemilik ruang.", color = Color(0xFFBFC0BD), fontSize = 11.sp)
                }
            }
        }
        item {
            Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = White), border = BorderStroke(1.dp, Line)) {
                Column(Modifier.fillMaxWidth().padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(38.dp).clip(RoundedCornerShape(12.dp)).background(SoftGray), contentAlignment = Alignment.Center) {
                            Icon(Icons.Outlined.GroupAdd, contentDescription = null, tint = Ink)
                        }
                        Spacer(Modifier.width(11.dp))
                        Column {
                            Text("Buat undangan", color = Ink, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Text("Mulai ruang baru dan undang seseorang.", color = Muted, fontSize = 11.sp)
                        }
                    }
                    Spacer(Modifier.height(15.dp))
                    Button(onClick = onCreate, modifier = Modifier.fillMaxWidth().height(48.dp), shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(containerColor = Ink)) {
                        Text(if (inviteCode.isBlank()) "Buat kode undangan" else "Buat kode baru", fontWeight = FontWeight.SemiBold)
                    }
                    if (inviteCode.isNotBlank()) {
                        Spacer(Modifier.height(13.dp))
                        Surface(color = Canvas, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(14.dp)) {
                                Text("KODE UNDANGAN", color = Muted, fontSize = 9.sp, letterSpacing = 1.4.sp, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(5.dp))
                                Text(inviteCode, color = Ink, fontSize = 25.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                                Text("Kode demo lokal · belum bisa digunakan lintas perangkat.", color = Muted, fontSize = 10.sp)
                            }
                        }
                    }
                }
            }
        }
        item {
            Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = White), border = BorderStroke(1.dp, Line)) {
                Column(Modifier.fillMaxWidth().padding(18.dp)) {
                    Text("Punya kode undangan?", color = Ink, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Spacer(Modifier.height(5.dp))
                    Text("Masukkan kode yang kamu terima untuk bergabung.", color = Muted, fontSize = 11.sp)
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = joinCode,
                        onValueChange = onJoinCodeChange,
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        placeholder = { Text("DK-000000") },
                        leadingIcon = { Icon(Icons.Outlined.Link, contentDescription = null, tint = Muted) },
                        shape = RoundedCornerShape(14.dp),
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Ink, unfocusedBorderColor = Line, cursorColor = Ink)
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(onClick = onJoin, modifier = Modifier.fillMaxWidth().height(47.dp), shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, Ink)) {
                        Text("Gabung ruang", color = Ink, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
        item {
            Row(verticalAlignment = Alignment.Top) {
                Icon(Icons.Outlined.Lock, contentDescription = null, tint = Muted, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(8.dp))
                Text("$roomMessage\nVersi ini masih demo lokal; belum ada akun, validasi undangan, atau sinkronisasi online.", color = Muted, fontSize = 10.sp, lineHeight = 15.sp)
            }
        }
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
private fun FeatureCard(title: String, subtitle: String, icon: ImageVector, color: Color, modifier: Modifier = Modifier) {
    Card(modifier = modifier, shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = color)) {
        Column(Modifier.fillMaxWidth().padding(15.dp)) {
            Icon(icon, contentDescription = title, tint = Ink, modifier = Modifier.size(25.dp))
            Spacer(Modifier.height(12.dp))
            Text(title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Ink)
            Text(subtitle, color = Muted, fontSize = 10.sp)
        }
    }
}

@Composable
private fun SimpleScreen(title: String, description: String, icon: ImageVector, modifier: Modifier = Modifier) {
    Column(
        modifier.fillMaxSize().background(Canvas).padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, contentDescription = null, tint = Ink, modifier = Modifier.size(42.dp))
        Spacer(Modifier.height(16.dp))
        Text(title, fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Ink)
        Spacer(Modifier.height(10.dp))
        Text(description, color = Muted)
        Spacer(Modifier.height(18.dp))
        Surface(shape = RoundedCornerShape(50), color = SoftGray) {
            Text("Segera hadir", Modifier.padding(horizontal = 18.dp, vertical = 9.dp), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Ink)
        }
    }
}
}{update.versionName} sudah tersedia. Perbarui aplikasi untuk mendapatkan versi terbaru.") },
                confirmButton = {
                    TextButton(onClick = { UpdateManager.downloadAndInstall(context, update.downloadUrl) }) { Text("Perbarui sekarang") }
                },
                dismissButton = { TextButton(onClick = { updateInfo = null }) { Text("Nanti") } }
            )
        }
    }
}

@Composable
private fun MapScreen(modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize().background(Canvas)) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp)) {
            Text("PETA BERSAMA", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.7.sp)
            Spacer(Modifier.height(5.dp))
            Text("Jelajahi dunia.", color = Ink, fontSize = 27.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text("Peta OpenStreetMap. Berbagi lokasi belum diaktifkan.", color = Muted, fontSize = 11.sp)
        }
        AndroidView(
            modifier = Modifier.fillMaxSize().padding(start = 12.dp, end = 12.dp, bottom = 12.dp).clip(RoundedCornerShape(22.dp)),
            factory = { context ->
                WebView(context).apply {
                    webViewClient = WebViewClient()
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    loadDataWithBaseURL(
                        "https://www.openstreetmap.org/",
                        """
                        <!doctype html><html><head>
                        <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0">
                        <link rel="stylesheet" href="https://unpkg.com/leaflet@1.9.4/dist/leaflet.css">
                        <script src="https://unpkg.com/leaflet@1.9.4/dist/leaflet.js"></script>
                        <style>html,body,#map{height:100%;width:100%;margin:0;background:#f2f1ed}.leaflet-control-attribution{font-size:9px}</style>
                        </head><body><div id="map"></div><script>
                        const map=L.map('map').setView([-2.5,118],5);
                        L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png',{
                          maxZoom:19, attribution:'&copy; OpenStreetMap contributors'
                        }).addTo(map);
                        </script></body></html>
                        """.trimIndent(),
                        "text/html",
                        "UTF-8",
                        null
                    )
                }
            }
        )
    }
}

@Composable
private fun MoreScreen(modifier: Modifier = Modifier) {
    Column(
        modifier.fillMaxSize().background(Canvas).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(13.dp)
    ) {
        Text("LAINNYA", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.7.sp)
        Text("Ruang kalian.", color = Ink, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Text("Fitur tambahan dikumpulkan di sini supaya navigasi utama tetap sederhana.", color = Muted, fontSize = 12.sp, lineHeight = 18.sp)
        FeatureCard("Teman kecil", "Rawat hewan virtual bersama", Icons.Outlined.Pets, SoftGray, Modifier.fillMaxWidth())
        FeatureCard("Tanggal spesial", "Simpan hari penting kalian", Icons.Outlined.CalendarMonth, Color(0xFFEDEBE7), Modifier.fillMaxWidth())
    }
}

@Composable
private fun WelcomeScreen(name: String, onNameChange: (String) -> Unit, onContinue: () -> Unit) {
    Column(
        Modifier.fillMaxSize().background(Canvas).padding(horizontal = 26.dp, vertical = 30.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            ConnectionMark(Modifier.size(42.dp))
            Spacer(Modifier.width(11.dp))
            Column {
                Text("DUNIA KITA", color = Ink, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.6.sp)
                Text("A little place for us", color = Muted, fontSize = 10.sp)
            }
        }
        Column {
            Text("YOUR SPACE.\nYOUR STORY.", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp, lineHeight = 18.sp)
            Spacer(Modifier.height(13.dp))
            Text("Dunia yang\nlebih dekat.", color = Ink, fontSize = 39.sp, lineHeight = 44.sp, fontWeight = FontWeight.Bold, letterSpacing = (-1).sp)
            Spacer(Modifier.height(13.dp))
            Text(
                "Simpan momen, berbagi cerita, dan bangun ruang privat bersama seseorang yang berarti.",
                color = Muted, fontSize = 14.sp, lineHeight = 22.sp
            )
            Spacer(Modifier.height(28.dp))
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = White),
                border = BorderStroke(1.dp, Line)
            ) {
                Column(Modifier.fillMaxWidth().padding(19.dp)) {
                    Text("Mulai dari sini", color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                    Spacer(Modifier.height(5.dp))
                    Text("Bagaimana kami memanggilmu?", color = Muted, fontSize = 12.sp)
                    Spacer(Modifier.height(13.dp))
                    OutlinedTextField(
                        value = name,
                        onValueChange = onNameChange,
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        placeholder = { Text("Nama panggilan") },
                        leadingIcon = { Icon(Icons.Outlined.PersonOutline, contentDescription = null, tint = Muted) },
                        shape = RoundedCornerShape(15.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Ink, unfocusedBorderColor = Line,
                            focusedLabelColor = Ink, cursorColor = Ink
                        )
                    )
                    Spacer(Modifier.height(13.dp))
                    Button(
                        onClick = onContinue,
                        enabled = name.isNotBlank(),
                        modifier = Modifier.fillMaxWidth().height(53.dp),
                        shape = RoundedCornerShape(15.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Ink)
                    ) {
                        Text("Lanjutkan", fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.width(9.dp))
                        Icon(Icons.Outlined.Link, contentDescription = null, modifier = Modifier.size(17.dp))
                    }
                }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.Lock, contentDescription = null, tint = Muted, modifier = Modifier.size(13.dp))
            Spacer(Modifier.width(7.dp))
            Text("Ruang personal dimulai dengan privasi.", color = Muted, fontSize = 10.sp)
            Spacer(Modifier.weight(1f))
            Text("VERSION 0.1", color = Muted, fontSize = 9.sp, letterSpacing = 1.sp)
        }
    }
}

@Composable
private fun HomeScreen(name: String, roomMessage: String, modifier: Modifier = Modifier) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("YOUR PRIVATE CORNER", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.5.sp)
                    Text("Halo, $name", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Ink)
                }
                ConnectionMark(Modifier.size(44.dp))
            }
        }
        item {
            Card(shape = RoundedCornerShape(25.dp), colors = CardDefaults.cardColors(containerColor = Ink)) {
                Column(Modifier.fillMaxWidth().padding(21.dp)) {
                    Text("DUNIA KITA  /  01", color = Color(0xFFB9BAB8), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                    Spacer(Modifier.height(12.dp))
                    Text("Hal kecil yang\nberarti besar.", color = White, fontSize = 27.sp, lineHeight = 32.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(10.dp))
                    Text("Sebuah tempat untuk menyimpan cerita kalian.", color = Color(0xFFD5D5D2), fontSize = 12.sp)
                }
            }
        }
        item {
            Text("Jelajahi ruang", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Ink)
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(11.dp)) {
                FeatureCard("Kenangan", "Foto & cerita", Icons.Outlined.PhotoLibrary, SoftGray, Modifier.weight(1f))
                FeatureCard("Teman kecil", "Rawat bersama", Icons.Outlined.Pets, Color(0xFFEDEBE7), Modifier.weight(1f))
            }
        }
        item {
            Card(shape = RoundedCornerShape(19.dp), colors = CardDefaults.cardColors(containerColor = White), border = BorderStroke(1.dp, Line)) {
                Row(Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Lock, contentDescription = null, tint = Ink)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("Status ruang", fontWeight = FontWeight.SemiBold, color = Ink, fontSize = 13.sp)
                        Text(roomMessage, color = Muted, fontSize = 11.sp, lineHeight = 16.sp)
                    }
                }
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
    LazyColumn(
        modifier = modifier.fillMaxSize().background(Canvas),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 25.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(15.dp)
    ) {
        item {
            Text("RUANG BERSAMA", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.8.sp)
            Spacer(Modifier.height(7.dp))
            Text("Dua sisi,\nsatu ruang.", color = Ink, fontSize = 32.sp, lineHeight = 37.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(7.dp))
            Text("Hubungkan ruang privat kalian lewat undangan.", color = Muted, fontSize = 13.sp)
        }
        item {
            Card(shape = RoundedCornerShape(25.dp), colors = CardDefaults.cardColors(containerColor = Ink)) {
                Column(Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("PRIVATE CONNECTION", color = Color(0xFFBFC0BD), fontSize = 9.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(19.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                        RoomAvatar("A")
                        Spacer(Modifier.width(12.dp))
                        Box(Modifier.width(54.dp).height(1.dp).background(Color(0xFF77797B)))
                        Box(Modifier.offset(x = (-27).dp).size(25.dp).clip(CircleShape).background(Color(0xFF3A3B3E)), contentAlignment = Alignment.Center) {
                            Icon(Icons.Outlined.Link, contentDescription = null, tint = White, modifier = Modifier.size(14.dp))
                        }
                        Spacer(Modifier.width((-15).dp))
                        RoomAvatar("B")
                    }
                    Spacer(Modifier.height(15.dp))
                    Text("A space made for two", color = White, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(5.dp))
                    Text("Undangan hanya dibagikan oleh pemilik ruang.", color = Color(0xFFBFC0BD), fontSize = 11.sp)
                }
            }
        }
        item {
            Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = White), border = BorderStroke(1.dp, Line)) {
                Column(Modifier.fillMaxWidth().padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(38.dp).clip(RoundedCornerShape(12.dp)).background(SoftGray), contentAlignment = Alignment.Center) {
                            Icon(Icons.Outlined.GroupAdd, contentDescription = null, tint = Ink)
                        }
                        Spacer(Modifier.width(11.dp))
                        Column {
                            Text("Buat undangan", color = Ink, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Text("Mulai ruang baru dan undang seseorang.", color = Muted, fontSize = 11.sp)
                        }
                    }
                    Spacer(Modifier.height(15.dp))
                    Button(onClick = onCreate, modifier = Modifier.fillMaxWidth().height(48.dp), shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(containerColor = Ink)) {
                        Text(if (inviteCode.isBlank()) "Buat kode undangan" else "Buat kode baru", fontWeight = FontWeight.SemiBold)
                    }
                    if (inviteCode.isNotBlank()) {
                        Spacer(Modifier.height(13.dp))
                        Surface(color = Canvas, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(14.dp)) {
                                Text("KODE UNDANGAN", color = Muted, fontSize = 9.sp, letterSpacing = 1.4.sp, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(5.dp))
                                Text(inviteCode, color = Ink, fontSize = 25.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                                Text("Kode demo lokal · belum bisa digunakan lintas perangkat.", color = Muted, fontSize = 10.sp)
                            }
                        }
                    }
                }
            }
        }
        item {
            Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = White), border = BorderStroke(1.dp, Line)) {
                Column(Modifier.fillMaxWidth().padding(18.dp)) {
                    Text("Punya kode undangan?", color = Ink, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Spacer(Modifier.height(5.dp))
                    Text("Masukkan kode yang kamu terima untuk bergabung.", color = Muted, fontSize = 11.sp)
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = joinCode,
                        onValueChange = onJoinCodeChange,
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        placeholder = { Text("DK-000000") },
                        leadingIcon = { Icon(Icons.Outlined.Link, contentDescription = null, tint = Muted) },
                        shape = RoundedCornerShape(14.dp),
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Ink, unfocusedBorderColor = Line, cursorColor = Ink)
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(onClick = onJoin, modifier = Modifier.fillMaxWidth().height(47.dp), shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, Ink)) {
                        Text("Gabung ruang", color = Ink, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
        item {
            Row(verticalAlignment = Alignment.Top) {
                Icon(Icons.Outlined.Lock, contentDescription = null, tint = Muted, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(8.dp))
                Text("$roomMessage\nVersi ini masih demo lokal; belum ada akun, validasi undangan, atau sinkronisasi online.", color = Muted, fontSize = 10.sp, lineHeight = 15.sp)
            }
        }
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
private fun FeatureCard(title: String, subtitle: String, icon: ImageVector, color: Color, modifier: Modifier = Modifier) {
    Card(modifier = modifier, shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = color)) {
        Column(Modifier.fillMaxWidth().padding(15.dp)) {
            Icon(icon, contentDescription = title, tint = Ink, modifier = Modifier.size(25.dp))
            Spacer(Modifier.height(12.dp))
            Text(title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Ink)
            Text(subtitle, color = Muted, fontSize = 10.sp)
        }
    }
}

@Composable
private fun SimpleScreen(title: String, description: String, icon: ImageVector, modifier: Modifier = Modifier) {
    Column(
        modifier.fillMaxSize().background(Canvas).padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, contentDescription = null, tint = Ink, modifier = Modifier.size(42.dp))
        Spacer(Modifier.height(16.dp))
        Text(title, fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Ink)
        Spacer(Modifier.height(10.dp))
        Text(description, color = Muted)
        Spacer(Modifier.height(18.dp))
        Surface(shape = RoundedCornerShape(50), color = SoftGray) {
            Text("Segera hadir", Modifier.padding(horizontal = 18.dp, vertical = 9.dp), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Ink)
        }
    }
}
