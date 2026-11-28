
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
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Storage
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
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween

private val DarkBg = Color(0xFF090A0D)
private val PanelBg = Color(0xFF17191F)
private val NeonRed = Color(0xFFFF3030)
private val SoftRed = Color(0xFF8F2028)
private val WhiteText = Color(0xFFF5F5F5)
private val GreyText = Color(0xFF999DA8)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { GameBoostApp() }
    }
}

@Composable
fun GameBoostApp() {
    var gamingMode by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableIntStateOf(0) }
    var refreshKey by remember { mutableIntStateOf(0) }

    val activity = LocalContext.current as? Activity

    DisposableEffect(gamingMode) {
        if (gamingMode) {
            activity?.window?.addFlags(
                android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
            )
        } else {
            activity?.window?.clearFlags(
                android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
            )
        }
        onDispose {
            activity?.window?.clearFlags(
                android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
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
            modifier = Modifier
                .fillMaxSize()
                .background(DarkBg)
        ) {
            AnimatedVisibility(
                visible = true,
                enter = fadeIn() + slideInVertically()
            ) {
                if (selectedTab == 0) {
                    DashboardScreen(
                        gamingMode,
                        { gamingMode = it },
                        refreshKey,
                        { refreshKey++ },
                        { selectedTab = 1 }
                    )
                } else {
                    GamesScreen()
                }
            }

            Spacer(Modifier.weight(1f))

            NavigationBar(containerColor = Color(0xFF111217)) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = {
                        Icon(Icons.Default.Bolt, null)
                    },
                    label = { Text("HOME") },
                    colors = navColors()
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = {
                        Icon(Icons.Default.SportsEsports, null)
                    },
                    label = { Text("GAMES") },
                    colors = navColors()
                )
            }
        }
    }
}

@Composable
fun navColors() = NavigationBarItemDefaults.colors(
    selectedIconColor = NeonRed,
    selectedTextColor = NeonRed,
    indicatorColor = SoftRed.copy(alpha = 0.25f),
    unselectedIconColor = GreyText,
    unselectedTextColor = GreyText
)

@Composable
fun DashboardScreen(
    gamingMode: Boolean,
    onModeChange: (Boolean) -> Unit,
    refreshKey: Int,
    onRefresh: () -> Unit,
    onOpenGames: () -> Unit
) {
    val context = LocalContext.current
    val ram = remember(refreshKey) { getRamInfo(context) }
    val storage = remember(refreshKey) { getStorageInfo() }
    val battery = remember(refreshKey) { getBatteryLevel(context) }

    val transition = rememberInfiniteTransition(label = "glow")
    val glow by transition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1300),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow"
    )

    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(17.dp)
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
                        fontSize = 25.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 2.sp
                    )
                    Text(
                        "ULTIMATE GAMING CENTER",
                        color = NeonRed,
                        fontSize = 10.sp,
                        letterSpacing = 2.sp
                    )
                }
                Icon(
                    Icons.Default.SportsEsports,
                    null,
                    tint = NeonRed,
                    modifier = Modifier.size(35.dp)
                )
            }
        }

        item {
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                Color(0xFF50151D),
                                Color(0xFF201116),
                                PanelBg
                            )
                        )
                    )
                    .padding(20.dp)
            ) {
                Text(
                    "GAMING EXPERIENCE",
                    color = GreyText,
                    fontSize = 11.sp,
                    letterSpacing = 2.sp
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    "UNLEASH YOUR",
                    color = WhiteText,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "GAMING POWER",
                    color = NeonRed,
                    fontSize = 27.sp,
                    fontWeight = FontWeight.Black,
                    modifier = Modifier.alpha(glow)
                )
                Spacer(Modifier.height(15.dp))
                Button(
                    onClick = onOpenGames,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NeonRed
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.SportsEsports, null)
                    Spacer(Modifier.width(8.dp))
                    Text("OPEN GAME LAUNCHER")
                }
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
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                TextButton(onClick = onRefresh) {
                    Icon(Icons.Default.Refresh, null, tint = NeonRed)
                    Text("Refresh", color = NeonRed)
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MonitorCard(
                    "RAM",
                    ram,
                    { Icon(Icons.Default.Memory, null, tint = NeonRed) },
                    Modifier.weight(1f)
                )
                MonitorCard(
                    "STORAGE",
                    storage,
                    { Icon(Icons.Default.Storage, null, tint = NeonRed) },
                    Modifier.weight(1f)
                )
            }
        }

        item {
            MonitorCard(
                "BATTERY",
                "$battery%",
                { Icon(Icons.Default.BatteryChargingFull, null, tint = NeonRed) },
                Modifier.fillMaxWidth()
            )
        }

        item {
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(PanelBg)
                    .padding(17.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Bolt, null, tint = NeonRed)
                    Spacer(Modifier.width(9.dp))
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
                        "Aktif: layar akan tetap menyala."
                    else
                        "Menjaga layar tetap menyala saat bermain.",
                    color = GreyText,
                    fontSize = 12.sp
                )
            }
        }

        item {
            Text(
                "GAME BOOST V2 • GAMING EDITION",
                color = GreyText,
                fontSize = 10.sp
            )
        }
    }
}

@Composable
fun MonitorCard(
    title: String,
    value: String,
    icon: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier
            .clip(RoundedCornerShape(18.dp))
            .background(PanelBg)
            .padding(16.dp)
    ) {
        icon()
        Spacer(Modifier.height(12.dp))
        Text(title, color = GreyText, fontSize = 11.sp)
        Text(
            value,
            color = WhiteText,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun GamesScreen() {
    val context = LocalContext.current
    val games = remember { getLaunchableApps(context) }

    Column(
        Modifier
            .fillMaxSize()
            .padding(18.dp)
    ) {
        Text(
            "GAME LIBRARY",
            color = WhiteText,
            fontSize = 25.sp,
            fontWeight = FontWeight.Black
        )
        Text(
            "Pilih aplikasi untuk dibuka",
            color = GreyText,
            fontSize = 12.sp
        )
        Spacer(Modifier.height(18.dp))

        if (games.isEmpty()) {
            Text("Belum ada aplikasi ditemukan.", color = GreyText)
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(games) { game ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(15.dp))
                            .background(PanelBg)
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.SportsEsports,
                            null,
                            tint = NeonRed,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            game.name,
                            color = WhiteText,
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = {
                                context.packageManager
                                    .getLaunchIntentForPackage(game.packageName)
                                    ?.let { context.startActivity(it) }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NeonRed
                            )
                        ) {
                            Text("LAUNCH", fontSize = 11.sp)
                        }
                    }
                }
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
