
package com.faiz.gameboost

import android.app.Activity
import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.BatteryManager
import android.os.Bundle
import android.os.Environment
import android.os.StatFs
import android.provider.Settings
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.animation.core.*
import kotlinx.coroutines.delay

private val DarkBg = Color(0xFF08090D)
private val PanelBg = Color(0xFF171921)
private val NeonRed = Color(0xFFFF3038)
private val SoftRed = Color(0xFF8F2028)
private val WhiteText = Color(0xFFF5F5F5)
private val GreyText = Color(0xFF999DA8)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { GameBoostV3() }
    }
}

@Composable
fun GameBoostV3() {
    var selectedTab by remember { mutableIntStateOf(0) }
    var gamingMode by remember { mutableStateOf(false) }

    val activity = LocalContext.current as? Activity

    DisposableEffect(gamingMode) {
        if (gamingMode) {
            activity?.window?.addFlags(
                WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
            )
        } else {
            activity?.window?.clearFlags(
                WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
            )
        }
        onDispose {
            activity?.window?.clearFlags(
                WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
            )
        }
    }

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = NeonRed,
            background = DarkBg,
            surface = PanelBg
        )
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .background(DarkBg)
        ) {
            Box(Modifier.weight(1f)) {
                AnimatedContent(
                    targetState = selectedTab,
                    transitionSpec = {
                        fadeIn(tween(250)) togetherWith fadeOut(tween(150))
                    },
                    label = "navigation"
                ) { tab ->
                    when (tab) {
                        0 -> V3Home(gamingMode) { gamingMode = it }
                        1 -> V3Games()
                        2 -> V3Tools()
                        else -> V3Settings()
                    }
                }
            }

            NavigationBar(
                containerColor = Color(0xFF111217)
            ) {
                val labels = listOf("HOME", "GAMES", "TOOLS", "SETTINGS")
                val icons = listOf(
                    Icons.Default.Bolt,
                    Icons.Default.SportsEsports,
                    Icons.Default.Build,
                    Icons.Default.Settings
                )

                labels.forEachIndexed { index, label ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = { Icon(icons[index], null) },
                        label = { Text(label, fontSize = 9.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = NeonRed,
                            selectedTextColor = NeonRed,
                            indicatorColor = SoftRed.copy(alpha = 0.25f),
                            unselectedIconColor = GreyText,
                            unselectedTextColor = GreyText
                        )
                    )
                }
            }
        }
    }
}


@Composable
fun V3Home(
    gamingMode: Boolean,
    onModeChange: (Boolean) -> Unit
) {
    val context = LocalContext.current
    var refresh by remember { mutableIntStateOf(0) }

    val ram = remember(refresh) { getRamInfo(context) }
    val storage = remember(refresh) { getStorageInfo() }
    val battery = remember(refresh) { getBatteryLevel(context) }

    val infinite = rememberInfiniteTransition(label = "neon")
    val glow by infinite.animateFloat(
        initialValue = 0.65f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow"
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "GAME BOOST",
                        color = WhiteText,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 2.sp
                    )
                    Text(
                        "V3 • ULTIMATE GAMING CENTER",
                        color = NeonRed,
                        fontSize = 10.sp,
                        letterSpacing = 1.5.sp
                    )
                }
                Icon(
                    Icons.Default.SportsEsports,
                    null,
                    tint = NeonRed,
                    modifier = Modifier.size(38.dp)
                )
            }
        }

        item {
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(25.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                Color(0xFF751B27),
                                Color(0xFF32131B),
                                PanelBg
                            )
                        )
                    )
                    .border(
                        1.dp,
                        NeonRed.copy(alpha = glow * 0.5f),
                        RoundedCornerShape(25.dp)
                    )
                    .padding(21.dp)
            ) {
                Text(
                    "ULTIMATE GAMING SYSTEM",
                    color = GreyText,
                    fontSize = 10.sp,
                    letterSpacing = 2.sp
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    "UNLEASH YOUR",
                    color = WhiteText,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "GAMING POWER",
                    color = NeonRed,
                    fontSize = 29.sp,
                    fontWeight = FontWeight.Black,
                    modifier = Modifier.alpha(glow)
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    "Your device. Your game. Your experience.",
                    color = WhiteText.copy(alpha = 0.75f),
                    fontSize = 11.sp
                )
            }
        }

        item {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "DEVICE MONITOR",
                    color = WhiteText,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                TextButton(onClick = { refresh++ }) {
                    Icon(Icons.Default.Refresh, null, tint = NeonRed)
                    Text("REFRESH", color = NeonRed)
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                V3MonitorCard(
                    "RAM",
                    ram,
                    Icons.Default.Memory,
                    Modifier.weight(1f)
                )
                V3MonitorCard(
                    "STORAGE",
                    storage,
                    Icons.Default.Storage,
                    Modifier.weight(1f)
                )
            }
        }

        item {
            V3MonitorCard(
                "BATTERY",
                "$battery%",
                Icons.Default.BatteryChargingFull,
                Modifier.fillMaxWidth()
            )
        }

        item {
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(PanelBg)
                    .padding(18.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Bolt, null, tint = NeonRed)
                    Spacer(Modifier.width(10.dp))
                    Text(
                        "GAMING MODE",
                        color = WhiteText,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = gamingMode,
                        onCheckedChange = onModeChange,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = NeonRed
                        )
                    )
                }
                Text(
                    if (gamingMode)
                        "ACTIVE • Layar tetap menyala"
                    else
                        "Siap mengaktifkan mode bermain",
                    color = GreyText,
                    fontSize = 11.sp
                )
            }
        }

        item {
            Text(
                "GAME BOOST V3 • ULTIMATE EDITION",
                color = GreyText,
                fontSize = 10.sp
            )
        }
    }
}

@Composable
fun V3MonitorCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Column(
        modifier
            .clip(RoundedCornerShape(19.dp))
            .background(PanelBg)
            .border(
                1.dp,
                NeonRed.copy(alpha = 0.18f),
                RoundedCornerShape(19.dp)
            )
            .padding(16.dp)
    ) {
        Icon(icon, null, tint = NeonRed, modifier = Modifier.size(25.dp))
        Spacer(Modifier.height(12.dp))
        Text(title, color = GreyText, fontSize = 11.sp)
        Text(
            value,
            color = WhiteText,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
    }
}


@Composable
fun V3Games() {
    val context = LocalContext.current
    val games = remember { getLaunchableApps(context) }
    var search by remember { mutableStateOf("") }

    val filteredGames = games.filter {
        it.name.contains(search, ignoreCase = true)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(13.dp)
    ) {
        item {
            Text(
                "GAME LAUNCHER",
                color = WhiteText,
                fontSize = 26.sp,
                fontWeight = FontWeight.Black
            )
            Text(
                "YOUR PERSONAL GAME LIBRARY",
                color = NeonRed,
                fontSize = 10.sp,
                letterSpacing = 2.sp
            )
        }

        item {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Cari aplikasi...") },
                leadingIcon = {
                    Icon(Icons.Default.Search, null, tint = NeonRed)
                },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = WhiteText,
                    unfocusedTextColor = WhiteText,
                    focusedBorderColor = NeonRed,
                    unfocusedBorderColor = GreyText,
                    cursorColor = NeonRed
                )
            )
        }

        item {
            Text(
                "${filteredGames.size} APLIKASI DITEMUKAN",
                color = GreyText,
                fontSize = 11.sp
            )
        }

        if (filteredGames.isEmpty()) {
            item {
                Text(
                    "Tidak ada aplikasi yang cocok.",
                    color = GreyText
                )
            }
        }

        items(filteredGames) { game ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(PanelBg)
                    .border(
                        1.dp,
                        NeonRed.copy(alpha = 0.2f),
                        RoundedCornerShape(18.dp)
                    )
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.SportsEsports,
                    null,
                    tint = NeonRed,
                    modifier = Modifier.size(30.dp)
                )
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        game.name,
                        color = WhiteText,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                    Text(
                        "Installed application",
                        color = GreyText,
                        fontSize = 10.sp
                    )
                }
                Button(
                    onClick = {
                        context.packageManager
                            .getLaunchIntentForPackage(game.packageName)
                            ?.let { context.startActivity(it) }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NeonRed
                    ),
                    contentPadding = PaddingValues(
                        horizontal = 13.dp,
                        vertical = 8.dp
                    )
                ) {
                    Text("PLAY", fontSize = 10.sp)
                }
            }
        }
    }
}


@Composable
fun V3Tools() {
    val context = LocalContext.current

    var seconds by remember { mutableIntStateOf(0) }
    var running by remember { mutableStateOf(false) }

    LaunchedEffect(running) {
        while (running) {
            delay(1000)
            seconds++
        }
    }

    val hours = seconds / 3600
    val minutes = (seconds % 3600) / 60
    val remainingSeconds = seconds % 60

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                "GAMING TOOLS",
                color = WhiteText,
                fontSize = 26.sp,
                fontWeight = FontWeight.Black
            )
            Text(
                "ULTIMATE CONTROL CENTER",
                color = NeonRed,
                fontSize = 10.sp,
                letterSpacing = 2.sp
            )
        }

        item {
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                Color(0xFF641923),
                                PanelBg
                            )
                        )
                    )
                    .border(
                        1.dp,
                        NeonRed.copy(alpha = 0.35f),
                        RoundedCornerShape(22.dp)
                    )
                    .padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    Icons.Default.Timer,
                    null,
                    tint = NeonRed,
                    modifier = Modifier.size(35.dp)
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    "GAMING SESSION TIMER",
                    color = GreyText,
                    fontSize = 11.sp
                )
                Text(
                    String.format(
                        "%02d:%02d:%02d",
                        hours,
                        minutes,
                        remainingSeconds
                    ),
                    color = WhiteText,
                    fontSize = 35.sp,
                    fontWeight = FontWeight.Black
                )
                Spacer(Modifier.height(15.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { running = !running },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NeonRed
                        )
                    ) {
                        Text(if (running) "PAUSE" else "START")
                    }
                    OutlinedButton(
                        onClick = {
                            running = false
                            seconds = 0
                        }
                    ) {
                        Text("RESET", color = WhiteText)
                    }
                }
            }
        }

        item {
            Text(
                "QUICK SETTINGS",
                color = WhiteText,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }

        item {
            V3ToolButton(
                "DISPLAY SETTINGS",
                "Atur kecerahan dan tampilan layar",
                Icons.Default.Brightness6
            ) {
                context.startActivity(
                    Intent(Settings.ACTION_DISPLAY_SETTINGS)
                )
            }
        }

        item {
            V3ToolButton(
                "SOUND SETTINGS",
                "Atur volume dan suara perangkat",
                Icons.Default.VolumeUp
            ) {
                context.startActivity(
                    Intent(Settings.ACTION_SOUND_SETTINGS)
                )
            }
        }

        item {
            V3ToolButton(
                "DO NOT DISTURB",
                "Buka pengaturan jangan ganggu",
                Icons.Default.DoNotDisturbOn
            ) {
                context.startActivity(
                    Intent(Settings.ACTION_SOUND_SETTINGS)
                )
            }
        }

        item {
            V3ToolButton(
                "DEVICE SETTINGS",
                "Buka pengaturan utama Android",
                Icons.Default.Settings
            ) {
                context.startActivity(
                    Intent(Settings.ACTION_SETTINGS)
                )
            }
        }

        item {
            Text(
                "Beberapa pengaturan membutuhkan perubahan manual dari pengguna.",
                color = GreyText,
                fontSize = 10.sp
            )
        }
    }
}

@Composable
fun V3ToolButton(
    title: String,
    description: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(17.dp))
            .background(PanelBg)
            .border(
                1.dp,
                NeonRed.copy(alpha = 0.2f),
                RoundedCornerShape(17.dp)
            )
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            icon,
            null,
            tint = NeonRed,
            modifier = Modifier.size(27.dp)
        )
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(
                title,
                color = WhiteText,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )
            Text(
                description,
                color = GreyText,
                fontSize = 10.sp
            )
        }
        Icon(
            Icons.Default.ChevronRight,
            null,
            tint = NeonRed
        )
    }
}


@Composable
fun V3Settings() {
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                "SETTINGS",
                color = WhiteText,
                fontSize = 27.sp,
                fontWeight = FontWeight.Black
            )
            Text(
                "GAME BOOST CONFIGURATION",
                color = NeonRed,
                fontSize = 10.sp,
                letterSpacing = 2.sp
            )
        }

        item {
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFF641923), PanelBg)
                        )
                    )
                    .padding(22.dp)
            ) {
                Text(
                    "GAME BOOST",
                    color = WhiteText,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Black
                )
                Text(
                    "ULTIMATE GAMING EDITION",
                    color = NeonRed,
                    fontSize = 11.sp
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    "VERSION 3.0",
                    color = GreyText,
                    fontSize = 12.sp
                )
            }
        }

        item {
            Text(
                "GENERAL SETTINGS",
                color = WhiteText,
                fontWeight = FontWeight.Bold
            )
        }

        item {
            V3ToolButton(
                "ANDROID SETTINGS",
                "Pengaturan utama perangkat",
                Icons.Default.Settings
            ) {
                context.startActivity(
                    Intent(Settings.ACTION_SETTINGS)
                )
            }
        }

        item {
            V3ToolButton(
                "DISPLAY SETTINGS",
                "Pengaturan tampilan dan layar",
                Icons.Default.Bolt
            ) {
                context.startActivity(
                    Intent(Settings.ACTION_DISPLAY_SETTINGS)
                )
            }
        }

        item {
            V3ToolButton(
                "APPLICATION SETTINGS",
                "Kelola aplikasi di perangkat",
                Icons.Default.Build
            ) {
                context.startActivity(
                    Intent(Settings.ACTION_APPLICATION_SETTINGS)
                )
            }
        }

        item {
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(PanelBg)
                    .padding(17.dp)
            ) {
                Text(
                    "ABOUT GAME BOOST",
                    color = NeonRed,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "Game Boost adalah aplikasi pendamping gaming " +
                    "untuk membantu mengakses game, memantau " +
                    "informasi perangkat, dan mengatur beberapa " +
                    "fitur saat bermain.",
                    color = GreyText,
                    fontSize = 12.sp
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    "Designed for Android gaming.",
                    color = WhiteText,
                    fontSize = 10.sp
                )
            }
        }
    }
}

data class GameItem(
    val name: String,
    val packageName: String
)

fun getRamInfo(context: Context): String {
    val manager = context.getSystemService(
        Context.ACTIVITY_SERVICE
    ) as ActivityManager

    val info = ActivityManager.MemoryInfo()
    manager.getMemoryInfo(info)

    val total = info.totalMem / (1024 * 1024)
    val available = info.availMem / (1024 * 1024)
    val used = total - available

    return "$used / $total MB"
}

fun getStorageInfo(): String {
    val stat = StatFs(Environment.getDataDirectory().path)

    val total = stat.totalBytes / (1024 * 1024 * 1024)
    val free = stat.availableBytes / (1024 * 1024 * 1024)

    return "${total - free} / $total GB"
}

fun getBatteryLevel(context: Context): Int {
    val manager = context.getSystemService(
        Context.BATTERY_SERVICE
    ) as BatteryManager

    val level = manager.getIntProperty(
        BatteryManager.BATTERY_PROPERTY_CAPACITY
    )

    return if (level in 0..100) level else 0
}

fun getLaunchableApps(context: Context): List<GameItem> {
    val intent = Intent(Intent.ACTION_MAIN).apply {
        addCategory(Intent.CATEGORY_LAUNCHER)
    }

    return context.packageManager
        .queryIntentActivities(intent, PackageManager.MATCH_ALL)
        .map {
            GameItem(
                it.loadLabel(context.packageManager).toString(),
                it.activityInfo.packageName
            )
        }
        .distinctBy { it.packageName }
        .sortedBy { it.name.lowercase() }
}
