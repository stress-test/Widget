package com.stress.widget

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*

private val Night = Color(0xFF0A0F20)
private val Soft = Color(0xFFAAB4CE)
private val Purple = Color(0xFF9C8BFF)
private val Aqua = Color(0xFF71DCE7)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { LumaApp() }
    }
}

@Composable
private fun LumaApp() {
    var page by remember { mutableIntStateOf(0) }
    MaterialTheme(colorScheme = darkColorScheme(primary = Purple, background = Night, surface = Color(0xFF171E33))) {
        Box(Modifier.fillMaxSize().background(Brush.linearGradient(listOf(Color(0xFF182044), Night, Color(0xFF201633))))) {
            Box(Modifier.align(Alignment.TopEnd).offset(90.dp, (-80).dp).size(260.dp).blur(90.dp).background(Purple.copy(.22f), CircleShape))
            Box(Modifier.align(Alignment.BottomStart).offset((-90).dp, 90.dp).size(260.dp).blur(90.dp).background(Aqua.copy(.16f), CircleShape))
            Scaffold(containerColor = Color.Transparent, bottomBar = {
                NavigationBar(containerColor = Color(0xDD11182B)) {
                    val labels = listOf("Home", "Studio", "Explore", "Profile")
                    val icons = listOf(Icons.Default.Home, Icons.Default.AutoAwesome, Icons.Default.Explore, Icons.Default.Person)
                    labels.forEachIndexed { index, label ->
                        NavigationBarItem(selected = page == index, onClick = { page = index },
                            icon = { Icon(icons[index], contentDescription = label) }, label = { Text(label) })
                    }
                }
            }) { pad ->
                when (page) {
                    0 -> HomePage(pad) { page = 1 }
                    1 -> StudioPage(pad)
                    2 -> ExplorePage(pad)
                    else -> ProfilePage(pad)
                }
            }
        }
    }
}

@Composable
private fun Glass(modifier: Modifier = Modifier, highlighted: Boolean = false, content: @Composable ColumnScope.() -> Unit) {
    val colors = if (highlighted) listOf(Color(0x886C65B8), Color(0x55304C68)) else listOf(Color.White.copy(.12f), Color.White.copy(.045f))
    Column(modifier.clip(RoundedCornerShape(24.dp)).background(Brush.linearGradient(colors))
        .border(1.dp, Brush.linearGradient(listOf(Color.White.copy(.28f), Color.White.copy(.05f))), RoundedCornerShape(24.dp)), content = content)
}

@Composable
private fun Heading(kicker: String, title: String) {
    Text(kicker.uppercase(), color = Soft, fontSize = 10.sp, letterSpacing = 1.5.sp, fontWeight = FontWeight.SemiBold)
    Text(title, color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold)
}

@Composable
private fun HomePage(pad: PaddingValues, openStudio: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(pad).verticalScroll(rememberScrollState()).padding(21.dp)) {
        Heading("Your creative space", "Make it beautiful.")
        Spacer(Modifier.height(20.dp))
        Glass(Modifier.fillMaxWidth(), true) {
            Column(Modifier.padding(20.dp)) {
                Text("✦  LUMA STUDIO", color = Color.White.copy(.8f), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(22.dp))
                Text("A little space for\nbig ideas.", color = Color.White, fontSize = 29.sp, lineHeight = 35.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Text("Create, customize and make your phone feel like yours.", color = Color.White.copy(.75f), fontSize = 13.sp)
                Spacer(Modifier.height(18.dp))
                Button(onClick = openStudio, colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Night)) {
                    Text("Open creative studio"); Spacer(Modifier.width(8.dp)); Icon(Icons.Default.ArrowForward, null)
                }
            }
        }
        Spacer(Modifier.height(25.dp))
        Text("Your toolkit", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
        val tools = listOf(
            Triple("Widget maker", "Design your home screen", Icons.Default.Widgets),
            Triple("Wallpaper lab", "Find a fresh look", Icons.Default.Wallpaper),
            Triple("Color palette", "Capture a mood", Icons.Default.Palette),
            Triple("Quick notes", "Save little ideas", Icons.Default.EditNote)
        )
        tools.chunked(2).forEach { pair ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                pair.forEach { item ->
                    Glass(Modifier.weight(1f)) {
                        Column(Modifier.padding(15.dp)) {
                            Icon(item.third, null, tint = Purple, modifier = Modifier.size(27.dp))
                            Spacer(Modifier.height(13.dp))
                            Text(item.first, color = Color.White, fontWeight = FontWeight.SemiBold)
                            Text(item.second, color = Soft, fontSize = 11.sp)
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun StudioPage(pad: PaddingValues) {
    var selected by remember { mutableIntStateOf(0) }
    val accents = listOf(Purple, Aqua, Color(0xFFFF94B8), Color(0xFFFFBD78), Color(0xFF8DD9A5))
    Column(Modifier.fillMaxSize().padding(pad).verticalScroll(rememberScrollState()).padding(21.dp)) {
        Heading("Customize your look", "Studio")
        Spacer(Modifier.height(20.dp))
        Glass(Modifier.fillMaxWidth(), true) {
            Column(Modifier.padding(17.dp)) {
                Text("LIVE PREVIEW", color = Soft, fontSize = 10.sp, letterSpacing = 1.4.sp)
                Spacer(Modifier.height(15.dp))
                Box(Modifier.fillMaxWidth().height(190.dp).clip(RoundedCornerShape(20.dp))
                    .background(Brush.linearGradient(listOf(accents[selected], Color(0xFF273454), Night))), Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.AutoAwesome, null, tint = Color.White, modifier = Modifier.size(35.dp))
                        Text("Good things take time.", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text("YOUR SPACE • YOUR STYLE", color = Color.White.copy(.75f), fontSize = 9.sp)
                    }
                }
                Spacer(Modifier.height(17.dp))
                Text("Choose an accent", color = Color.White, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(13.dp)) {
                    accents.forEachIndexed { i, color ->
                        Box(Modifier.size(35.dp).clip(CircleShape).background(color)
                            .border(if (selected == i) 3.dp else 0.dp, Color.White, CircleShape)
                            .clickable { selected = i })
                    }
                }
            }
        }
        Spacer(Modifier.height(20.dp))
        listOf("Gradient composer" to Icons.Default.Gradient, "Typography pairing" to Icons.Default.TextFields,
            "Widget layouts" to Icons.Default.DashboardCustomize, "Icon collection" to Icons.Default.Apps).forEach { item ->
            Glass(Modifier.fillMaxWidth()) {
                Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(item.second, null, tint = Purple); Spacer(Modifier.width(13.dp))
                    Text(item.first, color = Color.White, modifier = Modifier.weight(1f))
                    Icon(Icons.Default.ChevronRight, null, tint = Soft)
                }
            }
            Spacer(Modifier.height(10.dp))
        }
    }
}

@Composable
private fun ExplorePage(pad: PaddingValues) {
    var search by remember { mutableStateOf("") }
    val collections = listOf("Dreamy gradients", "Minimal widgets", "Neon nights", "Soft pastel", "Monochrome", "Glass icons")
    Column(Modifier.fillMaxSize().padding(pad).padding(21.dp)) {
        Heading("Find your inspiration", "Explore")
        Spacer(Modifier.height(15.dp))
        OutlinedTextField(value = search, onValueChange = { search = it }, modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Search collections…", color = Soft) }, leadingIcon = { Icon(Icons.Default.Search, null) },
            shape = RoundedCornerShape(17.dp), singleLine = true)
        Spacer(Modifier.height(14.dp))
        LazyVerticalGrid(columns = GridCells.Fixed(2), verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(bottom = 20.dp)) {
            items(collections.filter { it.contains(search, true) }) { title ->
                val tint = when (title) {
                    "Dreamy gradients" -> Purple
                    "Minimal widgets" -> Aqua
                    "Neon nights" -> Color(0xFFFF83C5)
                    "Soft pastel" -> Color(0xFFFFBE79)
                    "Monochrome" -> Color.LightGray
                    else -> Color(0xFF91D8A8)
                }
                Glass(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Box(Modifier.fillMaxWidth().height(105.dp).clip(RoundedCornerShape(15.dp))
                            .background(Brush.linearGradient(listOf(tint, Color(0xFF202B49), Night))))
                        Spacer(Modifier.height(10.dp))
                        Text(title, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        Text("Curated collection", color = Soft, fontSize = 10.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfilePage(pad: PaddingValues) {
    Column(Modifier.fillMaxSize().padding(pad).verticalScroll(rememberScrollState()).padding(21.dp)) {
        Heading("Your account", "Profile")
        Spacer(Modifier.height(20.dp))
        Glass(Modifier.fillMaxWidth(), true) {
            Column(Modifier.fillMaxWidth().padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.size(72.dp).clip(CircleShape).background(Brush.linearGradient(listOf(Purple, Aqua))), Alignment.Center) {
                    Icon(Icons.Default.Person, null, tint = Color.White, modifier = Modifier.size(36.dp))
                }
                Spacer(Modifier.height(12.dp))
                Text("Creative explorer", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text("Your personal design space", color = Soft, fontSize = 12.sp)
            }
        }
        Spacer(Modifier.height(16.dp))
        listOf("Appearance" to Icons.Default.DarkMode, "Notifications" to Icons.Default.Notifications,
            "Privacy & security" to Icons.Default.Security, "About Luma Studio" to Icons.Default.Info).forEach { item ->
            Glass(Modifier.fillMaxWidth()) {
                Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(item.second, null, tint = Purple); Spacer(Modifier.width(13.dp))
                    Text(item.first, color = Color.White, modifier = Modifier.weight(1f))
                    Icon(Icons.Default.ChevronRight, null, tint = Soft)
                }
            }
            Spacer(Modifier.height(9.dp))
        }
        Text("Luma Studio • Version 1.0.0", color = Soft, fontSize = 11.sp)
    }
}
