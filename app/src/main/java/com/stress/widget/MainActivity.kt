package com.stress.widget

import android.os.Bundle
import android.content.Context
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.random.Random

private val Bg = Color(0xFF07111F)
private val Panel = Color(0xCC17263B)
private val Mint = Color(0xFF65F0B5)
private val Muted = Color(0xFF9AABC2)
private val White = Color(0xFFF3F7FF)

private data class Cell(val x: Int, val y: Int)
private data class GameMode(val id: String, val title: String, val subtitle: String, val icon: String)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(7,17,31)
        window.navigationBarColor = android.graphics.Color.rgb(7,17,31)
        setContent { MaterialTheme(colorScheme = darkColorScheme(primary = Mint, background = Bg, surface = Panel)) { SnakeRushApp() } }
    }
}

@Composable
private fun SnakeRushApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("snake_rush", Context.MODE_PRIVATE) }
    val modes = remember { listOf(
        GameMode("classic","Cổ điển","Đụng tường là thua","🐍"),
        GameMode("zen","Thư giãn","Không áp lực va chạm tường","🌿"),
        GameMode("time","Chạy đua","Ghi điểm trong 60 giây","⏱"),
        GameMode("maze","Mê cung","Né các chướng ngại vật","🧱"),
        GameMode("portal","Xuyên tường","Đi xuyên qua mép bản đồ","🌀"),
        GameMode("survival","Sinh tồn","Tốc độ tăng theo điểm","🔥")
    ) }
    var page by remember { mutableStateOf("home") }
    var mode by remember { mutableStateOf(modes[0]) }
    var difficulty by remember { mutableStateOf(prefs.getString("difficulty","Bình thường") ?: "Bình thường") }
    var graphics by remember { mutableStateOf(prefs.getString("graphics","Cao") ?: "Cao") }
    var theme by remember { mutableStateOf(prefs.getString("theme","Neon xanh") ?: "Neon xanh") }
    var boardSize by remember { mutableIntStateOf(prefs.getInt("size",20)) }
    var swipeControl by remember { mutableStateOf(prefs.getBoolean("swipe",true)) }
    var sound by remember { mutableStateOf(prefs.getBoolean("sound",true)) }
    var vibration by remember { mutableStateOf(prefs.getBoolean("vibration",false)) }
    var showGrid by remember { mutableStateOf(prefs.getBoolean("grid",true)) }
    var particles by remember { mutableStateOf(prefs.getBoolean("particles",true)) }
    var score by remember { mutableIntStateOf(0) }
    var best by remember { mutableIntStateOf(prefs.getInt("best_"+mode.id,0)) }
    var totalFood by remember { mutableIntStateOf(prefs.getInt("food",0)) }
    var games by remember { mutableIntStateOf(prefs.getInt("games",0)) }
    var running by remember { mutableStateOf(false) }
    var paused by remember { mutableStateOf(false) }
    var gameOver by remember { mutableStateOf(false) }
    var direction by remember { mutableStateOf(Cell(1,0)) }
    var nextDirection by remember { mutableStateOf(Cell(1,0)) }
    var snake by remember { mutableStateOf(listOf(Cell(boardSize/2,boardSize/2),Cell(boardSize/2-1,boardSize/2),Cell(boardSize/2-2,boardSize/2))) }
    var food by remember { mutableStateOf(Cell(boardSize/2+3,boardSize/2)) }
    var obstacles by remember { mutableStateOf(emptyList<Cell>()) }
    var seconds by remember { mutableIntStateOf(0) }

    fun saveSettings() {
        prefs.edit().putString("difficulty",difficulty).putString("graphics",graphics).putString("theme",theme)
            .putInt("size",boardSize).putBoolean("swipe",swipeControl).putBoolean("sound",sound)
            .putBoolean("vibration",vibration).putBoolean("grid",showGrid).putBoolean("particles",particles).apply()
    }
    fun startGame() {
        score=0; seconds=0; direction=Cell(1,0); nextDirection=Cell(1,0)
        snake=listOf(Cell(boardSize/2,boardSize/2),Cell(boardSize/2-1,boardSize/2),Cell(boardSize/2-2,boardSize/2))
        obstacles=if(mode.id=="maze") (0 until boardSize).map { Cell(Random.nextInt(boardSize),Random.nextInt(boardSize)) }
            .filter { it.x !in (boardSize/2-3)..(boardSize/2+3) && it.y !in (boardSize/2-3)..(boardSize/2+3) }.distinct() else emptyList()
        fun newFood(): Cell { var p:Cell; do { p=Cell(Random.nextInt(boardSize),Random.nextInt(boardSize)) } while(p in snake || p in obstacles); return p }
        food=newFood(); running=true; paused=false; gameOver=false
        games++; prefs.edit().putInt("games",games).apply()
    }
    fun turn(d: Cell) { if (d.x != -direction.x || d.y != -direction.y) nextDirection=d }
    fun moveTick() {
        direction=nextDirection
        var head=Cell(snake.first().x+direction.x,snake.first().y+direction.y)
        if(mode.id=="portal" || mode.id=="zen") head=Cell((head.x+boardSize)%boardSize,(head.y+boardSize)%boardSize)
        else if(head.x !in 0 until boardSize || head.y !in 0 until boardSize) { running=false; gameOver=true; return }
        val ate=head==food
        if(head in obstacles || snake.dropLast(if(ate) 0 else 1).contains(head)) { running=false; gameOver=true; return }
        snake=listOf(head)+if(ate) snake else snake.dropLast(1)
        if(ate) {
            score++; totalFood++
            if(score>best) { best=score; prefs.edit().putInt("best_"+mode.id,best).apply() }
            prefs.edit().putInt("food",totalFood).apply()
            var p:Cell; do { p=Cell(Random.nextInt(boardSize),Random.nextInt(boardSize)) } while(p in snake || p in obstacles)
            food=p
            if(vibration) { @Suppress("DEPRECATION") (context.getSystemService(Context.VIBRATOR_SERVICE) as? android.os.Vibrator)?.vibrate(25) }
        }
        if(score>=boardSize*boardSize/2) { running=false; gameOver=true }
    }

    LaunchedEffect(running,paused,mode.id,difficulty,boardSize) {
        while(running && !paused) {
            val base=when(difficulty) { "Chậm"->190L; "Nhanh"->95L; "Rất nhanh"->62L; else->135L }
            val wait=if(mode.id=="survival") (base-score*3L).coerceAtLeast(42L) else base
            delay(wait); moveTick()
        }
    }

    LaunchedEffect(running,paused,mode.id) {\n        while(running && !paused) { delay(1000); seconds++; if(mode.id==\"time\" && seconds>=60) { running=false; gameOver=true } }\n    }\n\n    @Composable fun GlassCard(content: @Composable ColumnScope.() -> Unit) {
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(Brush.linearGradient(listOf(Color(0xDD1B3048),Color(0xCC101C2E)))).border(1.dp,Color(0x553C5976),RoundedCornerShape(24.dp)).padding(16.dp),content=content)
    }
    @Composable fun ActionButton(text:String,onClick:()->Unit,primary:Boolean=true,modifier:Modifier=Modifier) {
        androidx.compose.material3.Button(onClick=onClick,modifier=modifier.height(48.dp),colors=ButtonDefaults.buttonColors(containerColor=if(primary) Mint else Color(0xFF25384F),contentColor=if(primary) Color(0xFF06251A) else White),shape=RoundedCornerShape(15.dp)) { Text(text,fontWeight=FontWeight.Bold) }
    }
    @Composable fun SettingChoice(label:String, value:String, options:List<String>, onChange:(String)->Unit) {
        var expanded by remember { mutableStateOf(false) }
        Row(Modifier.fillMaxWidth().padding(vertical=8.dp),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically) {
            Text(label,color=White,fontSize=14.sp)
            Box {
                TextButton(onClick={expanded=true}) { Text(value,color=Mint) }
                DropdownMenu(expanded=expanded,onDismissRequest={expanded=false}) { options.forEach { option -> DropdownMenuItem(text={Text(option)},onClick={onChange(option);expanded=false}) } }
            }
        }
    }
    @Composable fun ToggleSetting(label:String, checked:Boolean, onChange:(Boolean)->Unit) {
        Row(Modifier.fillMaxWidth().padding(vertical=5.dp),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically) {
            Text(label,color=White,fontSize=14.sp); Switch(checked=checked,onCheckedChange=onChange)
        }
    }

    Column(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF10243A),Bg))).verticalScroll(rememberScrollState()).padding(18.dp)) {
        Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.SpaceBetween,modifier=Modifier.fillMaxWidth()) {
            Row(verticalAlignment=Alignment.CenterVertically) {
                Box(Modifier.size(48.dp).clip(RoundedCornerShape(16.dp)).background(Brush.linearGradient(listOf(Mint,Color(0xFF19A98B)))),contentAlignment=Alignment.Center) { Text("🐍",fontSize=27.sp) }
                Spacer(Modifier.width(12.dp)); Column { Text("SNAKE RUSH",fontWeight=FontWeight.Black,fontSize=21.sp,color=White); Text("RẮN SĂN MỒI · ARCADE",fontSize=10.sp,color=Muted,letterSpacing=1.5.sp) }
            }
            TextButton(onClick={page=if(page=="settings") "home" else "settings"}) { Text(if(page=="settings") "Đóng" else "⚙ Cài đặt",color=Mint) }
        }
        Spacer(Modifier.height(20.dp))
        when(page) {
            "settings" -> {
                GlassCard {
                    Text("⚙ CÀI ĐẶT TRÒ CHƠI",fontWeight=FontWeight.Bold,color=White,fontSize=18.sp)
                    Spacer(Modifier.height(10.dp))
                    SettingChoice("Độ khó",difficulty,listOf("Chậm","Bình thường","Nhanh","Rất nhanh")){difficulty=it;saveSettings()}
                    SettingChoice("Đồ họa",graphics,listOf("Cao","Vừa","Tiết kiệm")){graphics=it;saveSettings()}
                    SettingChoice("Giao diện",theme,listOf("Neon xanh","Rừng xanh","Hoàng hôn","Đơn sắc")){theme=it;saveSettings()}
                    SettingChoice("Kích thước bàn", "${boardSize} × ${boardSize}",listOf("16 × 16","20 × 20","24 × 24","28 × 28")){boardSize=it.substringBefore(" ").toInt();saveSettings()}
                    Divider(color=Color(0x334B6078),modifier=Modifier.padding(vertical=8.dp))
                    ToggleSetting("Điều khiển bằng vuốt",swipeControl){swipeControl=it;saveSettings()}
                    ToggleSetting("Hiển thị lưới",showGrid){showGrid=it;saveSettings()}
                    ToggleSetting("Hiệu ứng đồ họa",particles){particles=it;saveSettings()}
                    ToggleSetting("Âm thanh",sound){sound=it;saveSettings()}
                    ToggleSetting("Rung khi ăn mồi",vibration){vibration=it;saveSettings()}
                    ActionButton("Khôi phục mặc định",{difficulty="Bình thường";graphics="Cao";theme="Neon xanh";boardSize=20;swipeControl=true;showGrid=true;particles=true;sound=true;vibration=false;saveSettings()},false,Modifier.fillMaxWidth())
                }
            }
            "game" -> {
                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) {
                    Column { Text(mode.title,color=White,fontWeight=FontWeight.Bold,fontSize=18.sp);Text("ĐIỂM  $score     KỶ LỤC  $best",color=Muted,fontSize=12.sp) }
                    Text("⏱ ${if(mode.id=="time") (60-seconds).coerceAtLeast(0) else seconds}s",color=Mint,fontWeight=FontWeight.Bold)
                }
                Spacer(Modifier.height(12.dp))
                GlassCard {
                    val snakeColor=when(theme){"Rừng xanh"->Color(0xFFA8DC69);"Hoàng hôn"->Color(0xFFFF9A72);"Đơn sắc"->Color(0xFFD7E0E8);else->Mint}
                    val foodColor=when(theme){"Rừng xanh"->Color(0xFFFFBD59);"Hoàng hôn"->Color(0xFFFFE36B);else->Color(0xFFFF637E)}
                    var dragX by remember { mutableFloatStateOf(0f) }; var dragY by remember { mutableFloatStateOf(0f) }
                    Canvas(Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(16.dp)).background(Color(0xFF071522)).pointerInput(swipeControl) {
                        detectDragGestures(onDragStart={dragX=0f;dragY=0f},onDragEnd={if(swipeControl && maxOf(abs(dragX),abs(dragY))>12f){if(abs(dragX)>abs(dragY))turn(Cell(if(dragX>0)1 else -1,0)) else turn(Cell(0,if(dragY>0)1 else -1))}}){change,amount->dragX+=amount.x;dragY+=amount.y;change.consume()}
                    }) {
                        val cell=size.width/boardSize
                        if(showGrid) for(i in 0..boardSize) { drawLine(Color(0xFF183047),Offset(i*cell,0f),Offset(i*cell,size.height),1f);drawLine(Color(0xFF183047),Offset(0f,i*cell),Offset(size.width,i*cell),1f) }
                        obstacles.forEach { drawRoundRect(Color(0xFF63758A),Offset(it.x*cell+2,it.y*cell+2),Size(cell-4,cell-4),androidx.compose.ui.geometry.CornerRadius(5f)) }
                        drawCircle(foodColor,cell*.34f,Offset((food.x+.5f)*cell,(food.y+.5f)*cell))
                        snake.forEachIndexed { index,c -> drawRoundRect(if(index==0) Color(0xFFDBFFF0) else snakeColor,Offset(c.x*cell+2,c.y*cell+2),Size(cell-4,cell-4),androidx.compose.ui.geometry.CornerRadius(cell*.22f)) }
                    }
                    if(!running) {
                        Spacer(Modifier.height(12.dp))
                        Text(if(gameOver) "Ván chơi kết thúc · $score điểm" else "Sẵn sàng bắt đầu?",color=White,fontWeight=FontWeight.Bold,fontSize=18.sp)
                        ActionButton(if(gameOver) "Chơi lại" else "▶ Bắt đầu",{startGame()},true,Modifier.fillMaxWidth())
                    } else {
                        Spacer(Modifier.height(10.dp))
                        ActionButton(if(paused) "▶ Tiếp tục" else "Ⅱ Tạm dừng",{paused=!paused},false,Modifier.fillMaxWidth())
                    }
                }
                Spacer(Modifier.height(12.dp))
                if(!swipeControl) {
                    Column(horizontalAlignment=Alignment.CenterHorizontally,modifier=Modifier.fillMaxWidth()) {
                        ActionButton("▲",{turn(Cell(0,-1))},false)
                        Row(horizontalArrangement=Arrangement.spacedBy(12.dp)) { ActionButton("◀",{turn(Cell(-1,0))},false);ActionButton("▼",{turn(Cell(0,1))},false);ActionButton("▶",{turn(Cell(1,0))},false) }
                    }
                } else Text("Vuốt trên bàn chơi để đổi hướng · Không vuốt ngược chiều",color=Muted,fontSize=12.sp)
                ActionButton("← Về màn hình chính",{running=false;page="home"},false,Modifier.fillMaxWidth())
            }
            else -> {
                GlassCard {
                    Text("SẴN SÀNG CHƯA?",color=Mint,fontWeight=FontWeight.Bold,fontSize=12.sp,letterSpacing=2.sp)
                    Text("Nuốt mồi,\nné va chạm.",color=White,fontWeight=FontWeight.Black,fontSize=34.sp,lineHeight=39.sp)
                    Text("Một trò rắn săn mồi nhỏ gọn với nhiều thử thách.",color=Muted,fontSize=14.sp)
                    Spacer(Modifier.height(12.dp))
                    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                        StatBox("KỶ LỤC",best.toString(),Modifier.weight(1f))
                        StatBox("TỔNG MỒI",totalFood.toString(),Modifier.weight(1f))
                        StatBox("SỐ VÁN",games.toString(),Modifier.weight(1f))
                    }
                }
                Spacer(Modifier.height(18.dp))
                Text("CHỌN CHẾ ĐỘ",color=White,fontWeight=FontWeight.Bold,fontSize=16.sp)
                Spacer(Modifier.height(10.dp))
                LazyVerticalGrid(columns=GridCells.Fixed(2),modifier=Modifier.fillMaxWidth().height(260.dp),horizontalArrangement=Arrangement.spacedBy(9.dp),verticalArrangement=Arrangement.spacedBy(9.dp),userScrollEnabled=false) {
                    items(modes) { item ->
                        val selected=mode.id==item.id
                        androidx.compose.material3.Surface(onClick={mode=item;best=prefs.getInt("best_"+mode.id,0)},shape=RoundedCornerShape(18.dp),color=if(selected) Color(0xFF1B4A42) else Panel,border=androidx.compose.foundation.BorderStroke(1.dp,if(selected) Mint else Color(0x334B6078))) {
                            Column(Modifier.padding(12.dp)) { Text(item.icon,fontSize=25.sp);Text(item.title,color=White,fontWeight=FontWeight.Bold,fontSize=14.sp);Text(item.subtitle,color=Muted,fontSize=10.sp,lineHeight=13.sp) }
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
                ActionButton("▶  CHƠI NGAY",{page="game";startGame()},true,Modifier.fillMaxWidth())
                Spacer(Modifier.height(10.dp))
                Text("Thiết kế cho Android · Hoạt động ngoại tuyến",color=Muted,fontSize=11.sp,modifier=Modifier.align(Alignment.CenterHorizontally))
            }
        }
        Spacer(Modifier.height(22.dp))
    }
}

@Composable
private fun StatBox(label:String,value:String,modifier:Modifier=Modifier) {
    Column(modifier.clip(RoundedCornerShape(14.dp)).background(Color(0xFF0A1929)).padding(11.dp)) {
        Text(label,color=Muted,fontSize=9.sp,fontWeight=FontWeight.Bold)
        Text(value,color=White,fontSize=20.sp,fontWeight=FontWeight.Black)
    }
}

private fun Modifier.heightHack(): Modifier = this.height(48.dp)
