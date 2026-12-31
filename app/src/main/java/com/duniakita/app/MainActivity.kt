package com.duniakita.app

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.compose.runtime.LaunchedEffect
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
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
import androidx.compose.material.icons.outlined.MyLocation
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
    var displayName by rememberSaveable { mutableStateOf("") }
    var entered by rememberSaveable { mutableStateOf(false) }
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var inviteCode by rememberSaveable { mutableStateOf("") }
    var joinCode by rememberSaveable { mutableStateOf("") }
    var roomMessage by rememberSaveable { mutableStateOf("Belum ada ruang yang terhubung.") }
    val context = LocalContext.current
    var deviceLocation by remember { mutableStateOf<Location?>(null) }
    var locationMessage by rememberSaveable { mutableStateOf("Lokasi belum diaktifkan.") }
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
                    "Lokasi perangkat tampil di peta ini saja."
                } else {
                    "Lokasi belum ditemukan. Aktifkan GPS dan coba lagi."
                }
            }
        } else {
            locationMessage = "Izin lokasi tidak diberikan. Peta tetap bisa digunakan."
        }
    }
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
                        modifier = Modifier.fillMaxWidth(),
                        windowInsets = NavigationBarDefaults.windowInsets,
                        containerColor = White,
                        contentColor = Ink,
                        tonalElevation = 3.dp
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
                                icon = { Icon(icons[index], contentDescription = label, modifier = Modifier.size(23.dp)) },
                                label = { Text(label, fontSize = 10.sp, maxLines = 1, fontWeight = if (selectedTab == index) FontWeight.SemiBold else FontWeight.Normal) },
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
private fun MapScreen(
    modifier: Modifier = Modifier,
    location: Location?,
    locationMessage: String,
    onRequestLocation: () -> Unit
) {
    Column(modifier.fillMaxSize().background(Canvas).padding(top = 10.dp)) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text("PETA BERSAMA", color = Muted, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                Text("Jelajahi dunia.", color = Ink, fontSize = 23.sp, fontWeight = FontWeight.Bold)
            }
            OutlinedButton(
                onClick = onRequestLocation,
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 9.dp),
                border = BorderStroke(1.dp, Line)
            ) {
                Icon(Icons.Outlined.MyLocation, contentDescription = null, modifier = Modifier.size(17.dp), tint = Ink)
                Spacer(Modifier.width(6.dp))
                Text("Lokasi saya", color = Ink, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            }
        }
        Text(
            locationMessage,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 2.dp),
            color = Muted,
            fontSize = 10.sp,
            maxLines = 1
        )
        AndroidView(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(start = 14.dp, end = 14.dp, top = 8.dp, bottom = 12.dp)
                .clip(RoundedCornerShape(22.dp)),
            factory = { context ->
                WebView(context).apply {
                    setBackgroundColor(android.graphics.Color.rgb(242, 241, 237))
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    settings.loadsImagesAutomatically = true
                    settings.useWideViewPort = true
                    settings.loadWithOverviewMode = true
                    settings.setSupportZoom(true)
                    settings.builtInZoomControls = true
                    settings.displayZoomControls = false
                    webViewClient = object : WebViewClient() {
                        override fun onPageFinished(view: WebView, url: String) {
                            super.onPageFinished(view, url)
                            view.postDelayed({
                                view.evaluateJavascript(
                                    "if(window.dkMap){window.dkMap.invalidateSize();}",
                                    null
                                )
                            }, 300)
                        }
                    }
                    loadDataWithBaseURL(
                        "https://www.openstreetmap.org/",
                        """
                        <!doctype html>
                        <html>
                        <head>
                          <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no">
                          <link rel="stylesheet" href="https://unpkg.com/leaflet@1.9.4/dist/leaflet.css">
                          <script src="https://unpkg.com/leaflet@1.9.4/dist/leaflet.js"></script>
                          <style>
                            *{box-sizing:border-box}
                            html,body,#map{height:100%;width:100%;margin:0;padding:0;background:#f2f1ed}
                            body{overflow:hidden;font-family:Arial,sans-serif}
                            .leaflet-control-attribution{font-size:9px}
                            #map-state{position:absolute;z-index:1000;left:16px;right:16px;bottom:18px;
                              display:none;padding:12px 14px;border:1px solid #e5e3de;border-radius:14px;
                              background:rgba(255,255,255,.97);color:#202124;font-size:11px;line-height:16px;
                              box-shadow:0 5px 22px rgba(0,0,0,.10)}
                            #map-state.show{display:block}
                          </style>
                        </head>
                        <body>
                          <div id="map"></div>
                          <div id="map-state">Peta sedang dimuat. Periksa koneksi internet bila terlalu lama.</div>
                          <script>
                            const stateBox=document.getElementById('map-state');
                            function showMapError(message){
                              stateBox.textContent=message;
                              stateBox.classList.add('show');
                            }
                            const mapLoadTimeout=setTimeout(()=>{
                              if(!window.dkMap || !window.dkTilesReady){
                                showMapError('Peta belum selesai dimuat. Periksa koneksi internet perangkat.');
                              }
                            },12000);
                            if(window.L){
                              try{
                                window.dkMap=L.map('map',{zoomControl:true}).setView([-2.5,118],5);
                                const tiles=L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png',{
                                  maxZoom:19,
                                  attribution:'&copy; OpenStreetMap contributors'
                                });
                                tiles.on('load',()=>{
                                  window.dkTilesReady=true;
                                  clearTimeout(mapLoadTimeout);
                                  stateBox.classList.remove('show');
                                });
                                tiles.on('tileerror',()=>{
                                  if(!window.dkTilesReady){
                                    showMapError('Koneksi peta terganggu. Periksa internet lalu coba lagi.');
                                  }
                                });
                                tiles.addTo(window.dkMap);
                                window.dkSetUserLocation=function(lat,lon){
                                  const point=[lat,lon];
                                  if(window.dkUserMarker){window.dkUserMarker.setLatLng(point);}
                                  else{window.dkUserMarker=L.marker(point).addTo(window.dkMap).bindPopup('Lokasi perangkat ini');}
                                  window.dkMap.setView(point,15);
                                };
                                setTimeout(()=>window.dkMap.invalidateSize(),250);
                                window.addEventListener('resize',()=>window.dkMap.invalidateSize());
                              }catch(error){
                                clearTimeout(mapLoadTimeout);
                                showMapError('Peta mengalami kendala. Coba kembali setelah koneksi stabil.');
                              }
                            }else{
                              clearTimeout(mapLoadTimeout);
                              showMapError('Komponen peta gagal dimuat. Periksa koneksi internet lalu coba lagi.');
                            }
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
                    webView.evaluateJavascript(
                        "(function applyLocation(tries){if(window.dkSetUserLocation){window.dkSetUserLocation($latitude,$longitude);}else if(tries>0){setTimeout(function(){applyLocation(tries-1);},500);}})(20);",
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
        modifier.fillMaxSize().background(Canvas).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("LAINNYA", color = Muted, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.6.sp)
        Text("Ruang kalian.", color = Ink, fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Text("Fitur tambahan dirancang ringkas supaya semua menu terlihat sekaligus.", color = Muted, fontSize = 11.sp, lineHeight = 16.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            FeatureCard("Teman kecil", "Segera hadir", Icons.Outlined.Pets, SoftGray, Modifier.weight(1f))
            FeatureCard("Tanggal spesial", "Segera hadir", Icons.Outlined.CalendarMonth, Color(0xFFEDEBE7), Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            FeatureCard("Kenangan", "Album privat", Icons.Outlined.PhotoLibrary, Color(0xFFEDEBE7), Modifier.weight(1f))
            FeatureCard("Ruang", "Undangan demo", Icons.Outlined.GroupAdd, SoftGray, Modifier.weight(1f))
        }
        Spacer(Modifier.weight(1f))
        Surface(color = White, shape = RoundedCornerShape(17.dp), border = BorderStroke(1.dp, Line)) {
            Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Lock, contentDescription = null, tint = Ink, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(10.dp))
                Text("Privasi: lokasi hanya tampil di perangkat ini saat diminta.", color = Muted, fontSize = 10.sp, lineHeight = 15.sp)
            }
        }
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
    Column(
        modifier = modifier.fillMaxSize().background(Canvas).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(13.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("RUANG PERSONAL", color = Muted, fontSize = 9.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.5.sp)
                Text("Halo, $name", fontSize = 25.sp, fontWeight = FontWeight.Bold, color = Ink, maxLines = 1)
            }
            ConnectionMark(Modifier.size(40.dp))
        }
        Card(shape = RoundedCornerShape(23.dp), colors = CardDefaults.cardColors(containerColor = Ink)) {
            Column(Modifier.fillMaxWidth().padding(18.dp)) {
                Text("DUNIA KITA  /  01", color = Color(0xFFB9BAB8), fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                Spacer(Modifier.height(9.dp))
                Text("Hal kecil yang berarti besar.", color = White, fontSize = 22.sp, lineHeight = 27.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Text("Ruang ringkas untuk momen dan cerita kalian.", color = Color(0xFFD5D5D2), fontSize = 11.sp)
            }
        }
        Text("AKSES CEPAT", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Muted, letterSpacing = 1.4.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            FeatureCard("Kenangan", "Foto & cerita", Icons.Outlined.PhotoLibrary, SoftGray, Modifier.weight(1f))
            FeatureCard("Teman kecil", "Segera hadir", Icons.Outlined.Pets, Color(0xFFEDEBE7), Modifier.weight(1f))
        }
        Spacer(Modifier.weight(1f))
        Surface(shape = RoundedCornerShape(17.dp), color = White, border = BorderStroke(1.dp, Line)) {
            Row(Modifier.fillMaxWidth().padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Lock, contentDescription = null, tint = Ink, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(10.dp))
                Column {
                    Text("Status ruang", fontWeight = FontWeight.SemiBold, color = Ink, fontSize = 12.sp)
                    Text(roomMessage, color = Muted, fontSize = 10.sp, lineHeight = 14.sp, maxLines = 2)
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
    Column(
        modifier = modifier.fillMaxSize().background(Canvas).padding(horizontal = 17.dp, vertical = 13.dp),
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
        Spacer(Modifier.weight(1f))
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
        modifier.fillMaxSize().background(Canvas).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("KOLEKSI PRIBADI", color = Muted, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
        Text(title, fontSize = 25.sp, fontWeight = FontWeight.Bold, color = Ink)
        Text(description, color = Muted, fontSize = 11.sp, lineHeight = 16.sp)
        Spacer(Modifier.weight(1f))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(23.dp),
            colors = CardDefaults.cardColors(containerColor = White),
            border = BorderStroke(1.dp, Line)
        ) {
            Column(
                Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    Modifier.size(58.dp).clip(RoundedCornerShape(19.dp)).background(SoftGray),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = Ink, modifier = Modifier.size(27.dp))
                }
                Spacer(Modifier.height(13.dp))
                Text("Belum ada kenangan", color = Ink, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Text(
                    "Album foto dan cerita privat sedang disiapkan. Belum ada data yang disimpan di versi ini.",
                    color = Muted, fontSize = 11.sp, lineHeight = 16.sp
                )
                Spacer(Modifier.height(13.dp))
                Surface(shape = RoundedCornerShape(50), color = SoftGray) {
                    Text("SEGERA HADIR", Modifier.padding(horizontal = 14.dp, vertical = 8.dp), fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp, color = Ink)
                }
            }
        }
        Spacer(Modifier.weight(1f))
        Surface(shape = RoundedCornerShape(16.dp), color = Color(0xFFEDEBE7)) {
            Row(Modifier.fillMaxWidth().padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Lock, contentDescription = null, tint = Ink, modifier = Modifier.size(17.dp))
                Spacer(Modifier.width(9.dp))
                Text("Album dirancang privat, bukan galeri publik.", color = Ink, fontSize = 10.sp)
            }
        }
    }
}
