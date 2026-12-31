package com.duniakita.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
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
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Pets
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Ink = Color(0xFF25262A)
private val Muted = Color(0xFF77797F)
private val Canvas = Color(0xFFF5F4F1)
private val SoftGray = Color(0xFFE8E7E3)
private val White = Color(0xFFFFFFFF)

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
                    NavigationBar(containerColor = White, contentColor = Ink) {
                        val tabs = listOf("Beranda", "Ruang", "Kenangan", "Pet", "Tanggal")
                        val icons = listOf(
                            Icons.Outlined.Home, Icons.Outlined.Link,
                            Icons.Outlined.PhotoLibrary, Icons.Outlined.Pets,
                            Icons.Outlined.CalendarMonth
                        )
                        tabs.forEachIndexed { index, label ->
                            NavigationBarItem(
                                selected = selectedTab == index,
                                onClick = { selectedTab = index },
                                icon = { Icon(icons[index], contentDescription = label) },
                                label = { Text(label, fontSize = 9.sp) },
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
                    1 -> PairScreen(
                        modifier = Modifier.padding(padding),
                        inviteCode = inviteCode,
                        joinCode = joinCode,
                        roomMessage = roomMessage,
                        onCreate = {
                            inviteCode = "DK-" + (100000..999999).random().toString()
                            roomMessage = "Kode ruang dibuat di perangkat ini. Backend belum aktif."
                        },
                        onJoinCodeChange = { joinCode = it.uppercase() },
                        onJoin = {
                            roomMessage = if (joinCode.isBlank()) {
                                "Masukkan kode undangan terlebih dahulu."
                            } else {
                                "Kode $joinCode dicatat sebagai demo. Koneksi antarperangkat belum aktif."
                            }
                        }
                    )
                    2 -> SimpleScreen("Kenangan", "Tempat menyimpan cerita dan foto berharga.", Icons.Outlined.PhotoLibrary, Modifier.padding(padding))
                    3 -> SimpleScreen("Teman kecil", "Rawat hewan virtual bersama-sama.", Icons.Outlined.Pets, Modifier.padding(padding))
                    else -> SimpleScreen("Tanggal spesial", "Catat hari penting dan buat pengingat.", Icons.Outlined.CalendarMonth, Modifier.padding(padding))
                }
            }
        }
    }
}

@Composable
private fun WelcomeScreen(name: String, onNameChange: (String) -> Unit, onContinue: () -> Unit) {
    Column(
        Modifier.fillMaxSize().background(Canvas).padding(26.dp),
        verticalArrangement = Arrangement.Center
    ) {
        ConnectionMark(Modifier.size(58.dp))
        Spacer(Modifier.height(28.dp))
        Text("SELAMAT DATANG", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.8.sp)
        Text("Dunia Kita", color = Ink, fontSize = 34.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text("Satu ruang kecil untuk cerita, momen, dan orang-orang yang berarti.", color = Muted, fontSize = 15.sp)
        Spacer(Modifier.height(30.dp))
        Text("Nama panggilan", color = Ink, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = name,
            onValueChange = onNameChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            placeholder = { Text("Masukkan nama kamu") },
            leadingIcon = { Icon(Icons.Outlined.PersonOutline, contentDescription = null) },
            shape = RoundedCornerShape(16.dp)
        )
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = onContinue,
            enabled = name.isNotBlank(),
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Ink)
        ) { Text("Masuk ke Dunia Kita") }
        Spacer(Modifier.height(14.dp))
        Text("Demo awal · Data belum disimpan ke akun online.", color = Muted, fontSize = 11.sp)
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
                    Text("RUANG KECIL KITA", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.5.sp)
                    Text("Halo, $name", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Ink)
                }
                ConnectionMark(Modifier.size(48.dp))
            }
        }
        item {
            Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Ink)) {
                Column(Modifier.fillMaxWidth().padding(20.dp)) {
                    Text("DUNIA KITA", color = Color(0xFFCACAC7), fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                    Spacer(Modifier.height(8.dp))
                    Text("Hal-hal kecil, jadi kenangan besar.", color = White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Text("Buat ruang privat untuk berbagi cerita dan aktivitas.", color = Color(0xFFE0E0DD), fontSize = 13.sp)
                }
            }
        }
        item {
            Text("Ruang bersama", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = Ink)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FeatureCard("Kenangan", "Foto & cerita", Icons.Outlined.PhotoLibrary, SoftGray, Modifier.weight(1f))
                FeatureCard("Pet virtual", "Rawat bersama", Icons.Outlined.Pets, Color(0xFFECEAE5), Modifier.weight(1f))
            }
        }
        item {
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = White)) {
                Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Lock, contentDescription = null, tint = Ink)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("Privasi ruang", fontWeight = FontWeight.SemiBold, color = Ink)
                        Text(roomMessage, color = Muted, fontSize = 12.sp)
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
    Column(
        modifier.fillMaxSize().background(Canvas).padding(22.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Ruang terhubung", color = Ink, fontSize = 27.sp, fontWeight = FontWeight.Bold)
        Text("Buat kode undangan atau masukkan kode dari orang yang ingin kamu ajak.", color = Muted)
        Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = White)) {
            Column(Modifier.fillMaxWidth().padding(18.dp)) {
                Icon(Icons.Outlined.GroupAdd, tint = Ink, contentDescription = null, modifier = Modifier.size(28.dp))
                Spacer(Modifier.height(10.dp))
                Text("Buat ruang baru", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text("Siapkan kode undangan untuk dibagikan.", color = Muted, fontSize = 13.sp)
                Spacer(Modifier.height(14.dp))
                Button(onClick = onCreate, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Ink)) {
                    Text("Buat kode undangan")
                }
                if (inviteCode.isNotBlank()) {
                    Spacer(Modifier.height(12.dp))
                    Surface(color = SoftGray, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                        Text(inviteCode, Modifier.padding(16.dp), color = Ink, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                    }
                    Text("Kode contoh lokal, belum dapat dipakai di perangkat lain.", color = Muted, fontSize = 11.sp)
                }
            }
        }
        Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = White)) {
            Column(Modifier.fillMaxWidth().padding(18.dp)) {
                Icon(Icons.Outlined.Link, tint = Ink, contentDescription = null, modifier = Modifier.size(28.dp))
                Spacer(Modifier.height(10.dp))
                Text("Gabung dengan kode", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    value = joinCode,
                    onValueChange = onJoinCodeChange,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    placeholder = { Text("Contoh: DK-123456") },
                    shape = RoundedCornerShape(14.dp),
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters)
                )
                Spacer(Modifier.height(10.dp))
                OutlinedButton(onClick = onJoin, modifier = Modifier.fillMaxWidth()) { Text("Gabung ruang") }
            }
        }
        Text(roomMessage, color = Muted, fontSize = 12.sp)
    }
}

@Composable
private fun ConnectionMark(modifier: Modifier = Modifier) {
    Box(modifier = modifier.clip(RoundedCornerShape(16.dp)).background(Ink), contentAlignment = Alignment.Center) {
        Icon(Icons.Outlined.Link, contentDescription = "Ikon koneksi Dunia Kita", tint = White, modifier = Modifier.size(25.dp))
    }
}

@Composable
private fun FeatureCard(title: String, subtitle: String, icon: ImageVector, color: Color, modifier: Modifier = Modifier) {
    Card(modifier = modifier, shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = color)) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Icon(icon, contentDescription = title, tint = Ink, modifier = Modifier.size(27.dp))
            Spacer(Modifier.height(12.dp))
            Text(title, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Ink)
            Text(subtitle, color = Muted, fontSize = 11.sp)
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
