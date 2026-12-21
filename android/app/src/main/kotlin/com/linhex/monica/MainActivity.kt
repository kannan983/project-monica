package com.linhex.monica

import android.app.ActivityManager
import android.content.SharedPreferences
import android.graphics.BitmapFactory
import android.os.Build
import android.os.Bundle
import android.os.SystemClock
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.*
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.io.File
import java.net.NetworkInterface
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        MonicaService.start(this)
        @Suppress("DEPRECATION") // adb push wallpapers to /sdcard/Monica/wallpapers
        val wallDir = File(android.os.Environment.getExternalStorageDirectory(), "Monica/wallpapers")
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(primary = Accent)) {
                Home(wallDir, getSharedPreferences("monica", MODE_PRIVATE))
            }
        }
    }
}

private val Accent = Color(0xFF9AD0FF)
private const val PANEL_TIMEOUT_MS = 15_000L
private val INTERVALS_MIN = listOf(1, 5, 15, 60)
private val TextShadow = Shadow(Color.Black.copy(alpha = .6f), blurRadius = 24f)

@Composable
fun Home(wallDir: File?, prefs: SharedPreferences) {
    var now by remember { mutableStateOf(LocalDateTime.now()) }
    LaunchedEffect(Unit) { while (true) { now = LocalDateTime.now(); delay(1000) } }

    // wallpaper settings (persisted)
    val files = remember(wallDir) {
        wallDir?.listFiles { f -> f.extension.lowercase() in setOf("jpg", "jpeg", "png", "webp") }?.toList()?.shuffled().orEmpty()
    }
    var rotate by remember { mutableStateOf(prefs.getBoolean("wall_rotate", true)) }
    var intervalMin by remember { mutableIntStateOf(prefs.getInt("wall_interval", 1)) }
    var index by remember { mutableIntStateOf(files.indexOfFirst { it.name == prefs.getString("wall_fixed", null) }.coerceAtLeast(0)) }
    fun save() = prefs.edit().putBoolean("wall_rotate", rotate).putInt("wall_interval", intervalMin)
        .putString("wall_fixed", files.getOrNull(index)?.name).apply()
    LaunchedEffect(files, rotate, intervalMin) {
        while (rotate && files.size > 1) { delay(intervalMin * 60_000L); index = (index + 1) % files.size }
    }
    val wall = WallControls(
        mode = if (rotate) "Rotate" else "Fixed",
        interval = "$intervalMin min",
        current = files.getOrNull(index)?.nameWithoutExtension ?: "none",
        toggleMode = { rotate = !rotate; save() },
        cycleInterval = { intervalMin = INTERVALS_MIN[(INTERVALS_MIN.indexOf(intervalMin) + 1) % INTERVALS_MIN.size]; save() },
        next = { if (files.isNotEmpty()) { index = (index + 1) % files.size; save() } },
    )

    var panelOpen by remember { mutableStateOf(false) }
    var lastKey by remember { mutableLongStateOf(0L) }
    LaunchedEffect(panelOpen, lastKey) {
        if (panelOpen) { delay(PANEL_TIMEOUT_MS); panelOpen = false }
    }
    BackHandler { panelOpen = false } // launcher: Back never leaves home

    val rootFocus = remember { FocusRequester() }
    LaunchedEffect(panelOpen) { if (!panelOpen) rootFocus.requestFocus() }

    Box(
        Modifier.fillMaxSize().background(Color.Black)
            .focusRequester(rootFocus).focusable()
            .onPreviewKeyEvent {
                if (it.type == KeyEventType.KeyDown) {
                    lastKey = SystemClock.uptimeMillis()
                    if (!panelOpen && it.key != Key.Back) { panelOpen = true; return@onPreviewKeyEvent true }
                }
                false
            }
    ) {
        Wallpaper(files.getOrNull(index))
        // bottom scrim so text stays readable on bright wallpapers
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(
            0f to Color.Transparent, .55f to Color.Transparent, 1f to Color.Black.copy(alpha = .75f))))

        AnimatedVisibility(
            visible = !panelOpen,
            modifier = Modifier.align(Alignment.BottomStart).padding(start = 56.dp, bottom = 40.dp),
            enter = fadeIn(tween(600)) + slideInVertically(tween(600)) { it / 4 },
            exit = fadeOut(tween(300)),
        ) { Ambient(now) }

        var dancing by remember { mutableStateOf(false) }
        LaunchedEffect(dancing) { if (dancing) { delay(4000); dancing = false } }
        Brand(Modifier.align(Alignment.TopStart).padding(start = 56.dp, top = 24.dp), dancing)

        AnimatedVisibility(
            visible = panelOpen,
            modifier = Modifier.align(Alignment.BottomCenter),
            enter = slideInVertically(tween(500, easing = FastOutSlowInEasing)) { it } + fadeIn(tween(400)),
            exit = slideOutVertically(tween(400)) { it } + fadeOut(tween(300)),
        ) { Panel(now, wall, onDance = { dancing = true }) }
    }
}

class WallControls(
    val mode: String, val interval: String, val current: String,
    val toggleMode: () -> Unit, val cycleInterval: () -> Unit, val next: () -> Unit,
)

@Composable
private fun Wallpaper(file: File?) {
    val zoom by rememberInfiniteTransition(label = "kenburns").animateFloat(
        1f, 1.08f, infiniteRepeatable(tween(40_000, easing = LinearEasing), RepeatMode.Reverse), label = "zoom")

    Crossfade(file, animationSpec = tween(2500), label = "wall") { file ->
        val bmp by produceState<ImageBitmap?>(null, file) {
            value = file?.let { withContext(Dispatchers.IO) { BitmapFactory.decodeFile(it.path)?.asImageBitmap() } }
        }
        bmp?.let {
            Image(it, null, contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize().graphicsLayer { scaleX = zoom; scaleY = zoom })
        } ?: Box(Modifier.fillMaxSize().background(Brush.linearGradient(listOf(Color(0xFF0B1220), Color(0xFF0E2A33)))))
    }
}

const val BRAND_SHORT = "M.O.N.I.C.A" // tight spaces
const val BRAND_FULL = "Modular Open Node for Integrated Control & Automation"

/** Short wordmark + full name with the acronym initials highlighted. */
@Composable
private fun Brand(modifier: Modifier, dancing: Boolean) {
    Column(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(BRAND_SHORT, style = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.SemiBold,
                letterSpacing = 4.sp, color = Accent, shadow = TextShadow))
            // Easter egg: Monica dance step (Coolie). Triggered from the Device tile.
            AnimatedVisibility(dancing, enter = fadeIn() + scaleIn(), exit = fadeOut() + scaleOut()) {
                val sway by rememberInfiniteTransition(label = "dance").animateFloat(
                    -15f, 15f, infiniteRepeatable(tween(350), RepeatMode.Reverse), label = "sway")
                Text("💃", fontSize = 22.sp, modifier = Modifier.padding(start = 8.dp).graphicsLayer { rotationZ = sway })
            }
        }
        val initials = setOf("Modular", "Open", "Node", "Integrated", "Control", "Automation")
        Text(buildAnnotatedString {
            BRAND_FULL.split(" ").forEachIndexed { i, word ->
                if (i > 0) append(" ")
                if (word in initials) {
                    withStyle(SpanStyle(color = Accent, fontWeight = FontWeight.Bold)) { append(word.first()) }
                    append(word.drop(1))
                } else append(word)
            }
        }, style = TextStyle(fontSize = 13.sp, letterSpacing = 1.sp, color = Color.White.copy(alpha = .75f), shadow = TextShadow))
    }
}

@Composable
private fun Ambient(now: LocalDateTime) {
    Column {
        Text(now.format(DateTimeFormatter.ofPattern("HH:mm")),
            style = TextStyle(fontSize = 96.sp, fontWeight = FontWeight.Thin, color = Color.White, shadow = TextShadow))
        Text(now.format(DateTimeFormatter.ofPattern("EEEE, d MMMM")),
            style = TextStyle(fontSize = 20.sp, color = Color.White.copy(alpha = .85f), shadow = TextShadow))
        Spacer(Modifier.height(10.dp))
        Text(ipAddress() ?: "offline",
            style = TextStyle(fontSize = 12.sp, letterSpacing = 3.sp, color = Color.White.copy(alpha = .55f), shadow = TextShadow))
    }
}

@Composable
private fun Panel(now: LocalDateTime, wall: WallControls, onDance: () -> Unit) {
    val first = remember { FocusRequester() }
    val appsFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) { runCatching { first.requestFocus() } }
    Column(
        Modifier.fillMaxWidth()
            .background(Color(0xCC0A0F18), RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
            .padding(horizontal = 48.dp, vertical = 20.dp)
    ) {
        Section("Apps")
        AppsRow(appsFocus)
        Spacer(Modifier.height(12.dp))
        Section("System")
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Tile("Network", ipAddress() ?: "offline", "Ethernet / Wi-Fi", Modifier.focusRequester(first))
            Tile("Device", Build.MODEL, "Android ${Build.VERSION.RELEASE}", onClick = onDance)
            Tile("Uptime", uptime(now), "since last boot")
            Tile("Memory", memoryText(), "available")
        }
        Spacer(Modifier.height(12.dp))
        Section("Modules")
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Tile("Room Hub", "—", "BLE sensors · soon")
            Tile("Molink", "—", "laptop link · soon")
            Tile("Network", "—", "WoL · ad block · soon")
            Tile("Alarm", "—", "light · sound · soon")
            Tile("Brain", "—", "on-box LLM · soon")
        }
        Spacer(Modifier.height(12.dp))
        Section("Settings")
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Tile("Wallpaper", wall.mode, "OK to switch rotate / fixed", onClick = wall.toggleMode)
            Tile("Interval", wall.interval, "OK to change", onClick = wall.cycleInterval)
            Tile("Next", "›", wall.current, onClick = wall.next)
        }
    }
}

@Composable
private fun Section(title: String) =
    Text(title.uppercase(), fontSize = 11.sp, letterSpacing = 3.sp, color = Color.White.copy(alpha = .5f),
        modifier = Modifier.padding(bottom = 10.dp))

@Composable
private fun RowScope.Tile(title: String, value: String, sub: String, modifier: Modifier = Modifier, onClick: () -> Unit = {}) {
    Card(
        onClick = onClick,
        modifier = modifier.weight(1f).height(72.dp),
        colors = CardDefaults.colors(containerColor = Color.White.copy(alpha = .06f), focusedContainerColor = Color.White.copy(alpha = .16f)),
        border = CardDefaults.border(focusedBorder = Border(BorderStroke(2.dp, Accent))),
        scale = CardDefaults.scale(focusedScale = 1.04f),
    ) {
        Column(Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
            Text(title, fontSize = 12.sp, color = Accent)
            Spacer(Modifier.height(2.dp))
            Text(value, fontSize = 18.sp, color = Color.White, fontWeight = FontWeight.Medium, maxLines = 1)
            Text(sub, fontSize = 11.sp, color = Color.White.copy(alpha = .55f), maxLines = 1)
        }
    }
}

private fun ipAddress(): String? = (NetworkInterface.getNetworkInterfaces()?.toList() ?: emptyList())
    .filter { it.isUp && !it.isLoopback }
    .flatMap { it.inetAddresses.toList() }
    .firstOrNull { !it.isLoopbackAddress && it.address.size == 4 }?.hostAddress

private fun uptime(@Suppress("UNUSED_PARAMETER") tick: LocalDateTime): String {
    val m = SystemClock.elapsedRealtime() / 60000
    return if (m < 60) "${m}m" else "${m / 60}h ${m % 60}m"
}

@Composable
private fun memoryText(): String {
    val ctx = LocalContext.current
    val mi = ActivityManager.MemoryInfo().also { ctx.getSystemService(ActivityManager::class.java).getMemoryInfo(it) }
    return "%.1f / %.1f GB".format(mi.availMem / 1e9, mi.totalMem / 1e9)
}
