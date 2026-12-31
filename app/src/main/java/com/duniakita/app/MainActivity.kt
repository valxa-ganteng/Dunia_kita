package com.duniakita.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Pets
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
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
    var selectedTab by remember { mutableIntStateOf(0) }
    MaterialTheme(colorScheme = lightColorScheme(
        primary = Ink,
        background = Canvas,
        surface = White,
        onPrimary = White,
        onBackground = Ink,
        onSurface = Ink
    )) {
        Scaffold(
            containerColor = Canvas,
            bottomBar = {
                NavigationBar(containerColor = White, contentColor = Ink) {
                    val tabs = listOf("Beranda", "Kenangan", "Pet", "Tanggal")
                    val icons = listOf(
                        Icons.Outlined.Home,
                        Icons.Outlined.PhotoLibrary,
                        Icons.Outlined.Pets,
                        Icons.Outlined.CalendarMonth
                    )
                    tabs.forEachIndexed { index, label ->
                        NavigationBarItem(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            icon = { Icon(icons[index], contentDescription = label) },
                            label = { Text(label, fontSize = 10.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Ink,
                                selectedTextColor = Ink,
                                indicatorColor = SoftGray,
                                unselectedIconColor = Muted,
                                unselectedTextColor = Muted
                            )
                        )
                    }
                }
            }
        ) { padding ->
            when (selectedTab) {
                0 -> HomeScreen(Modifier.padding(padding))
                1 -> SimpleScreen("Kenangan", "Tempat menyimpan cerita dan foto berharga.", Icons.Outlined.PhotoLibrary)
                2 -> SimpleScreen("Teman kecil", "Rawat hewan virtual bersama-sama.", Icons.Outlined.Pets)
                else -> SimpleScreen("Tanggal spesial", "Catat hari penting dan buat pengingat.", Icons.Outlined.CalendarMonth)
            }
        }
    }
}

@Composable
private fun HomeScreen(modifier: Modifier = Modifier) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("RUANG KECIL KITA", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.5.sp)
                    Text("Dunia Kita", fontSize = 29.sp, fontWeight = FontWeight.Bold, color = Ink)
                }
                ConnectionMark(Modifier.size(48.dp))
            }
        }
        item {
            Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Ink)) {
                Column(Modifier.fillMaxWidth().padding(20.dp)) {
                    Text("RUANG TERHUBUNG", color = Color(0xFFCACAC7), fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                    Spacer(Modifier.height(8.dp))
                    Text("Hal-hal kecil, jadi kenangan besar.", color = White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Text("Ruang privat untuk berbagi cerita, momen, dan aktivitas bersama.", color = Color(0xFFE0E0DD), fontSize = 13.sp)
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
            Text("Momen terbaru", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = Ink)
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = White)) {
                Column(Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(38.dp).clip(CircleShape).background(SoftGray), contentAlignment = Alignment.Center) {
                            Icon(Icons.Outlined.Share, contentDescription = null, tint = Ink, modifier = Modifier.size(19.dp))
                        }
                        Column(Modifier.padding(start = 10.dp)) {
                            Text("Ruang Kita", fontWeight = FontWeight.SemiBold, color = Ink)
                            Text("Contoh aktivitas · Baru saja", color = Muted, fontSize = 11.sp)
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Text("Setiap perjalanan dimulai dari satu cerita. Yuk, buat kenangan pertama di sini.", color = Ink, fontSize = 14.sp)
                }
            }
        }
        item {
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = SoftGray)) {
                Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Share, contentDescription = "Koneksi", tint = Ink)
                    Text("  Ruang ini hanya untuk orang yang kamu undang.", color = Ink, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}

@Composable
private fun ConnectionMark(modifier: Modifier = Modifier) {
    Box(modifier = modifier.clip(RoundedCornerShape(16.dp)).background(Ink), contentAlignment = Alignment.Center) {
        Icon(Icons.Outlined.Share, contentDescription = "Ikon koneksi Dunia Kita", tint = White, modifier = Modifier.size(25.dp))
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
private fun SimpleScreen(title: String, description: String, icon: ImageVector) {
    Column(
        Modifier.fillMaxSize().background(Canvas).padding(24.dp),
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
