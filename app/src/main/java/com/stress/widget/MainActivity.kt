package com.stress.widget

import android.content.ContentValues
import android.graphics.Bitmap\nimport android.graphics.Canvas as AndroidCanvas\nimport android.graphics.Paint as AndroidPaint\nimport android.graphics.LinearGradient as AndroidLinearGradient\nimport android.graphics.Shader as AndroidShader
import android.os.Bundle
import android.provider.MediaStore
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.compose.ui.window.Dialog
import org.json.JSONArray
import org.json.JSONObject
import kotlin.random.Random

private val Fondo = Color(0xFF090E1D)
private val Suave = Color(0xFFAAB5CF)
private val Morado = Color(0xFF9D8CFF)
private const val PREFS = "luma_datos"
data class Nota(val id: Long, val titulo: String, val cuerpo: String)
data class Tarea(val id: Long, val texto: String, val hecha: Boolean)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { LumaApp() }
    }
}

private fun leerNotas(c: android.content.Context): List<Nota> {
    val a = JSONArray(c.getSharedPreferences(PREFS, 0).getString("notas", "[]"))
    return (0 until a.length()).map { a.getJSONObject(it).let { o -> Nota(o.getLong("id"), o.getString("titulo"), o.getString("cuerpo")) } }
}
private fun guardarNotas(c: android.content.Context, ns: List<Nota>) {
    val a = JSONArray()
    ns.forEach { a.put(JSONObject().put("id", it.id).put("titulo", it.titulo).put("cuerpo", it.cuerpo)) }
    c.getSharedPreferences(PREFS, 0).edit().putString("notas", a.toString()).apply()
}
private fun leerTareas(c: android.content.Context): List<Tarea> {
    val a = JSONArray(c.getSharedPreferences(PREFS, 0).getString("tareas", "[]"))
    return (0 until a.length()).map { a.getJSONObject(it).let { o -> Tarea(o.getLong("id"), o.getString("texto"), o.getBoolean("hecha")) } }
}
private fun guardarTareas(c: android.content.Context, ts: List<Tarea>) {
    val a = JSONArray()
    ts.forEach { a.put(JSONObject().put("id", it.id).put("texto", it.texto).put("hecha", it.hecha)) }
    c.getSharedPreferences(PREFS, 0).edit().putString("tareas", a.toString()).apply()
}

@Composable
private fun LumaApp() {
    val c = LocalContext.current
    var pagina by remember { mutableIntStateOf(0) }
    var notas by remember { mutableStateOf(leerNotas(c)) }
    var tareas by remember { mutableStateOf(leerTareas(c)) }
    var colores by remember { mutableStateOf(listOf(0xFF9D8CFF.toInt(), 0xFF73DCE8.toInt(), 0xFFFF91B5.toInt(), 0xFFFFBE79.toInt())) }
    MaterialTheme(colorScheme = darkColorScheme(primary = Morado, background = Fondo, surface = Color(0xFF182039))) {
        Scaffold(containerColor = Color.Transparent, bottomBar = {
            NavigationBar(containerColor = Color(0xF012192D)) {
                val labels = listOf("Inicio", "Notas", "Tareas", "Colores", "Fondos")
                val icons = listOf(Icons.Default.Home, Icons.Default.EditNote, Icons.Default.CheckCircle, Icons.Default.Palette, Icons.Default.Wallpaper)
                labels.forEachIndexed { i, s -> NavigationBarItem(selected = pagina == i, onClick = { pagina = i }, icon = { Icon(icons[i], null) }, label = { Text(s, fontSize = 10.sp) }) }
            }
        }) { pad ->
            Box(Modifier.fillMaxSize().background(Brush.linearGradient(listOf(Color(0xFF1A2141), Fondo, Color(0xFF21172F))))) {
                when (pagina) {
                    0 -> Inicio(pad, notas.size, tareas.count { !it.hecha }) { pagina = it }
                    1 -> NotasUI(pad, notas) { notas = it; guardarNotas(c, it) }
                    2 -> TareasUI(pad, tareas) { tareas = it; guardarTareas(c, it) }
                    3 -> ColoresUI(pad, colores) { colores = it }
                    else -> FondosUI(pad, colores) { colores = it }
                }
            }
        }
    }
}

@Composable
private fun Tarjeta(modifier: Modifier = Modifier, contenido: @Composable ColumnScope.() -> Unit) {
    Column(modifier.clip(RoundedCornerShape(22.dp)).background(Brush.linearGradient(listOf(Color.White.copy(.12f), Color.White.copy(.045f))))
        .border(1.dp, Color.White.copy(.15f), RoundedCornerShape(22.dp)), content = contenido)
}
@Composable
private fun Cabecera(titulo: String, detalle: String, pad: PaddingValues) {
    Column(Modifier.fillMaxWidth().padding(pad).padding(horizontal = 20.dp, vertical = 18.dp)) {
        Text(detalle.uppercase(), color = Suave, fontSize = 10.sp, letterSpacing = 1.5.sp, fontWeight = FontWeight.Bold)
        Text(titulo, color = Color.White, fontSize = 29.sp, fontWeight = FontWeight.Bold)
    }
}
@Composable
private fun Inicio(pad: PaddingValues, n: Int, pendientes: Int, ir: (Int) -> Unit) {
    Column(Modifier.fillMaxSize().padding(pad).verticalScroll(rememberScrollState()).padding(20.dp)) {
        Text("TU ESPACIO CREATIVO", color = Suave, fontSize = 10.sp, letterSpacing = 1.6.sp)
        Text("¿Qué creamos hoy?", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(18.dp))
        Tarjeta(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(20.dp)) {
                Text("✦ LUMA STUDIO", color = Color(0xFF73DCE8), fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                Spacer(Modifier.height(10.dp))
                Text("Tus ideas, organizadas y con estilo.", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text("Herramientas sencillas que funcionan sin conexión.", color = Suave, fontSize = 13.sp)
                Spacer(Modifier.height(18.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Dato("Notas", n.toString(), Modifier.weight(1f))
                    Dato("Pendientes", pendientes.toString(), Modifier.weight(1f))
                }
            }
        }
        Spacer(Modifier.height(20.dp))
        Text("HERRAMIENTAS", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(10.dp))
        listOf("Notas" to "Escribe, edita y guarda ideas", "Tareas" to "Marca y organiza pendientes", "Colores" to "Genera paletas y copia códigos HEX", "Fondos" to "Crea y guarda fondos en Galería").forEachIndexed { i, item ->
            Tarjeta(Modifier.fillMaxWidth().clickable { ir(i + 1) }) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(listOf(Icons.Default.EditNote, Icons.Default.CheckCircle, Icons.Default.Palette, Icons.Default.Wallpaper)[i], null, tint = Morado)
                    Spacer(Modifier.width(13.dp))
                    Column(Modifier.weight(1f)) { Text(item.first, color = Color.White, fontWeight = FontWeight.SemiBold); Text(item.second, color = Suave, fontSize = 12.sp) }
                    Icon(Icons.Default.ChevronRight, null, tint = Suave)
                }
            }
            Spacer(Modifier.height(10.dp))
        }
    }
}
@Composable
private fun Dato(t: String, v: String, m: Modifier) {
    Column(m.clip(RoundedCornerShape(15.dp)).background(Color.White.copy(.08f)).padding(13.dp)) {
        Text(v, color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Text(t, color = Suave, fontSize = 12.sp)
    }
}
@Composable
private fun Vacio(t: String, d: String) {
    Column(Modifier.fillMaxWidth().padding(35.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(Icons.Default.Inbox, null, tint = Morado, modifier = Modifier.size(38.dp))
        Text(t, color = Color.White, fontWeight = FontWeight.Bold)
        Text(d, color = Suave, fontSize = 12.sp)
    }
}

@Composable
private fun NotasUI(pad: PaddingValues, notas: List<Nota>, guardar: (List<Nota>) -> Unit) {
    var dialogo by remember { mutableStateOf(false) }
    var actual by remember { mutableStateOf<Nota?>(null) }
    Column(Modifier.fillMaxSize().padding(pad)) {
        Cabecera("Mis notas", "TU LIBRETA DIGITAL", PaddingValues(0.dp))
        Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(notas.size.toString() + " notas guardadas en este teléfono", color = Suave, modifier = Modifier.weight(1f), fontSize = 12.sp)
            Button(onClick = { actual = null; dialogo = true }) { Icon(Icons.Default.Add, null); Text("Nueva") }
        }
        if (notas.isEmpty()) Vacio("Todavía no hay notas", "Pulsa Nueva para escribir tu primera idea.")
        else LazyColumn(contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(notas, key = { it.id }) { nota ->
                Tarjeta(Modifier.fillMaxWidth().clickable { actual = nota; dialogo = true }) {
                    Row(Modifier.padding(start = 15.dp, end = 5.dp, top = 10.dp, bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(nota.titulo.ifBlank { "Sin título" }, color = Color.White, fontWeight = FontWeight.Bold)
                            Text(nota.cuerpo, color = Suave, maxLines = 3, fontSize = 12.sp)
                        }
                        IconButton(onClick = { guardar(notas.filterNot { it.id == nota.id }) }) { Icon(Icons.Default.DeleteOutline, "Eliminar", tint = Color(0xFFFF8F9F)) }
                    }
                }
            }
        }
    }
    if (dialogo) Dialog(onDismissRequest = { dialogo = false }) {
        var titulo by remember(actual?.id) { mutableStateOf(actual?.titulo ?: "") }
        var cuerpo by remember(actual?.id) { mutableStateOf(actual?.cuerpo ?: "") }
        Surface(shape = RoundedCornerShape(24.dp), color = Color(0xFF1B2440)) {
            Column(Modifier.padding(20.dp)) {
                Text(if (actual == null) "Nueva nota" else "Editar nota", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(titulo, { titulo = it }, label = { Text("Título") }, singleLine = true)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(cuerpo, { cuerpo = it }, label = { Text("Contenido") }, minLines = 4)
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = { dialogo = false }) { Text("Cancelar") }
                    Button(onClick = {
                        if (titulo.isNotBlank() || cuerpo.isNotBlank()) {
                            val nuevo = Nota(actual?.id ?: System.currentTimeMillis(), titulo.trim(), cuerpo.trim())
                            guardar(if (actual == null) listOf(nuevo) + notas else notas.map { if (it.id == nuevo.id) nuevo else it })
                        }
                        dialogo = false
                    }) { Text("Guardar") }
                }
            }
        }
    }
}

@Composable
private fun TareasUI(pad: PaddingValues, tareas: List<Tarea>, guardar: (List<Tarea>) -> Unit) {
    var entrada by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().padding(pad)) {
        Cabecera("Mis tareas", "ORGANIZA TU DÍA", PaddingValues(0.dp))
        Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(entrada, { entrada = it }, modifier = Modifier.weight(1f), placeholder = { Text("Añadir una tarea…") }, singleLine = true)
            IconButton(onClick = { if (entrada.isNotBlank()) { guardar(listOf(Tarea(System.currentTimeMillis(), entrada.trim(), false)) + tareas); entrada = "" } }, enabled = entrada.isNotBlank()) {
                Icon(Icons.Default.AddCircle, "Añadir tarea", tint = Morado, modifier = Modifier.size(34.dp))
            }
        }
        Text(tareas.count { it.hecha }.toString() + " de " + tareas.size + " completadas", color = Suave, modifier = Modifier.padding(20.dp), fontSize = 12.sp)
        if (tareas.isEmpty()) Vacio("Todo despejado", "Añade una tarea arriba para empezar.")
        else LazyColumn(contentPadding = PaddingValues(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            items(tareas, key = { it.id }) { tarea ->
                Tarjeta(Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(tarea.hecha, { v -> guardar(tareas.map { if (it.id == tarea.id) it.copy(hecha = v) else it }) })
                        Text(tarea.texto, color = if (tarea.hecha) Suave else Color.White, modifier = Modifier.weight(1f))
                        IconButton(onClick = { guardar(tareas.filterNot { it.id == tarea.id }) }) { Icon(Icons.Default.DeleteOutline, "Eliminar", tint = Suave) }
                    }
                }
            }
        }
    }
}

@Composable
private fun ColoresUI(pad: PaddingValues, colores: List<Int>, cambiar: (List<Int>) -> Unit) {
    val context = LocalContext.current
    var mensaje by remember { mutableStateOf("Toca un código HEX para copiarlo.") }
    Column(Modifier.fillMaxSize().padding(pad).verticalScroll(rememberScrollState()).padding(20.dp)) {
        Text("ESTUDIO DE COLOR", color = Suave, fontSize = 10.sp, letterSpacing = 1.5.sp)
        Text("Paleta de colores", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(18.dp))
        Tarjeta(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(15.dp)) {
                Row(Modifier.fillMaxWidth().height(130.dp).clip(RoundedCornerShape(16.dp))) {
                    colores.forEach { Box(Modifier.weight(1f).fillMaxHeight().background(Color(it))) }
                }
                Spacer(Modifier.height(12.dp))
                colores.forEach { color ->
                    val hex = String.format("#%06X", 0xFFFFFF and color)
                    Row(Modifier.fillMaxWidth().clickable {
                        val cm = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                        cm.setPrimaryClip(android.content.ClipData.newPlainText("Color", hex))
                        mensaje = hex + " copiado al portapapeles."
                    }.padding(vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(24.dp).clip(CircleShape).background(Color(color)))
                        Spacer(Modifier.width(12.dp)); Text(hex, color = Color.White, modifier = Modifier.weight(1f))
                        Icon(Icons.Default.ContentCopy, null, tint = Suave, modifier = Modifier.size(17.dp))
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Button(onClick = { cambiar(List(4) { Random.nextInt(0xFF000000.toInt(), 0xFFFFFFFF.toInt()) }) }, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.Shuffle, null); Spacer(Modifier.width(8.dp)); Text("Generar nueva paleta")
        }
        Text(mensaje, color = Color(0xFF73DCE8), fontSize = 12.sp, modifier = Modifier.padding(top = 10.dp))
    }
}

@Composable
private fun FondosUI(pad: PaddingValues, colores: List<Int>, cambiar: (List<Int>) -> Unit) {
    val context = LocalContext.current
    var estado by remember { mutableStateOf("Crea un degradado y guárdalo en tu galería.") }
    Column(Modifier.fillMaxSize().padding(pad).verticalScroll(rememberScrollState()).padding(20.dp)) {
        Text("PERSONALIZA TU TELÉFONO", color = Suave, fontSize = 10.sp, letterSpacing = 1.5.sp)
        Text("Creador de fondos", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(18.dp))
        Box(Modifier.fillMaxWidth().height(370.dp).clip(RoundedCornerShape(27.dp)).background(Brush.linearGradient(colores.map { Color(it) })), Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("LUMA", color = Color.White, fontSize = 36.sp, fontWeight = FontWeight.Bold, letterSpacing = 7.sp)
                Text("TU ESTILO, TU ESPACIO", color = Color.White, fontSize = 10.sp, letterSpacing = 2.sp)
            }
        }
        Spacer(Modifier.height(14.dp))
        Button(onClick = { cambiar(List(4) { Random.nextInt(0xFF000000.toInt(), 0xFFFFFFFF.toInt()) }) }, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.Shuffle, null); Spacer(Modifier.width(8.dp)); Text("Cambiar degradado")
        }
        Button(onClick = {
            try {
                val bitmap = Bitmap.createBitmap(1080, 2400, Bitmap.Config.ARGB_8888)
                val canvas = android.graphics.Canvas(bitmap)
                val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG)
                paint.shader = android.graphics.LinearGradient(0f, 0f, 1080f, 2400f, colores.toIntArray(), null, android.graphics.Shader.TileMode.CLAMP)
                canvas.drawRect(0f, 0f, 1080f, 2400f, paint)
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, "Luma_Fondo_" + System.currentTimeMillis() + ".png")
                    put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                    put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/LumaStudio")
                }
                val uri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                if (uri != null) {
                    context.contentResolver.openOutputStream(uri)?.use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
                    estado = "¡Guardado! Busca Pictures/LumaStudio en tu galería."
                } else estado = "No se pudo guardar. Inténtalo de nuevo."
                bitmap.recycle()
            } catch (e: Exception) { estado = "Error al guardar: " + (e.localizedMessage ?: "desconocido") }
        }, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.SaveAlt, null); Spacer(Modifier.width(8.dp)); Text("Guardar en la galería")
        }
        Text(estado, color = Color(0xFF73DCE8), fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp))
    }
}
