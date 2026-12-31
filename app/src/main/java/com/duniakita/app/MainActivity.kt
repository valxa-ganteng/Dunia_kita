package com.duniakita.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Ink = Color(0xFF24252B)
private val Muted = Color(0xFF777985)
private val Canvas = Color(0xFFF6F5F2)
private val Lilac = Color(0xFFE9E4F5)
private val Peach = Color(0xFFF8E8DE)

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
        surface = Color.White,
        onPrimary = Color.White,
        onBackground = Ink,
        onSurface = Ink
    )) {
        Scaffold(
            containerColor = Canvas,
            bottomBar = {
                NavigationBar(containerColor = Color.White) {
                    val tabs = listOf("Beranda", "Kenangan", "Pet", "Tanggal")
                    val icons = listOf(
                        Icons.Rounded.Home,
                        Icons.Rounded.PhotoLibrary,
                        Icons.Rounded.Pets,
                        Icons.Rounded.CalendarMonth
                    )
                    tabs.forEachIndexed { index, label ->
                        NavigationBarItem(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            icon = { androidx.compose.material3.Icon(icons[index], contentDescription = label) },
                            label = { Text(label, fontSize = 10.sp) }
                        )
                    }
                }
            }
        ) { padding ->
            when (selectedTab) {
                0 -> HomeScreen(Modifier.padding(padding))
                1 -> SimpleScreen("Kenangan", "Tempat menyimpan cerita dan foto berharga.")
                2 -> SimpleScreen("Teman kecil", "Rawat hewan virtual bersama-sama.")
                else -> SimpleScreen("Tanggal spesial", "Catat hari penting dan buat pengingat.")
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
                Box(
                    modifier = Modifier.size(46.dp).clip(CircleShape).background(Lilac),
                    contentAlignment = Alignment.Center
                ) { Text("DK", fontWeight = FontWeight.Bold, color = Ink) }
            }
        }
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Ink)
            ) {
                Column(Modifier.fillMaxWidth().padding(20.dp)) {
                    Text("SELAMAT DATANG", color = Color(0xFFC9C5D3), fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
                    Spacer(Modifier.height(8.dp))
                    Text("Hal-hal kecil, jadi kenangan besar.", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Text("Buat ruang bersama untuk cerita, momen, dan aktivitas seru.", color = Color(0xFFE0DEE5), fontSize = 13.sp)
                }
            }
        }
        item {
            Text("Ruang bersama", fontSize = 19.sp, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FeatureCard("Kenangan", "Foto & cerita", "📷", Lilac, Modifier.weight(1f))
                FeatureCard("Pet virtual", "Rawat bersama", "🐣", Peach, Modifier.weight(1f))
            }
        }
        item {
            Text("Momen terbaru", fontSize = 19.sp, fontWeight = FontWeight.Bold)
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(36.dp).clip(CircleShape).background(Peach), contentAlignment = Alignment.Center) {
                            Text("♡", fontSize = 20.sp)
                        }
                        Column(Modifier.padding(start = 10.dp)) {
                            Text("Ruang Kita", fontWeight = FontWeight.SemiBold)
                            Text("Contoh aktivitas · Baru saja", color = Muted, fontSize = 11.sp)
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Text("Setiap perjalanan dimulai dari satu cerita. Yuk, buat kenangan pertama di sini.", color = Ink, fontSize = 14.sp)
                }
            }
        }
        item {
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Lilac)) {
                Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    androidx.compose.material3.Icon(Icons.Rounded.Favorite, contentDescription = null, tint = Ink)
                    Text("  Ruang ini milik orang-orang yang kamu undang.", color = Ink, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}

@Composable
private fun FeatureCard(title: String, subtitle: String, emoji: String, color: Color, modifier: Modifier = Modifier) {
    Card(modifier = modifier, shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = color)) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Text(emoji, fontSize = 25.sp)
            Spacer(Modifier.height(12.dp))
            Text(title, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Text(subtitle, color = Muted, fontSize = 11.sp)
        }
    }
}

@Composable
private fun SimpleScreen(title: String, description: String) {
    Column(
        Modifier.fillMaxSize().background(Canvas).padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(title, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(10.dp))
        Text(description, color = Muted)
        Spacer(Modifier.height(18.dp))
        Surface(shape = RoundedCornerShape(50), color = Lilac) {
            Text("Segera hadir", Modifier.padding(horizontal = 18.dp, vertical = 9.dp), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}
