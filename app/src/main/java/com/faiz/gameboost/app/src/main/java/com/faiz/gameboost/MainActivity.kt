package com.faiz.gameboost

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.StatFs
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import java.util.Locale

private val Bg = Color(0xFF090D0B)
private val Panel = Color(0xFF151D18)
private val Neon = Color(0xFF38F28B)
private val Muted = Color(0xFFA8B8AE)

data class GameApp(val label: String, val packageName: String)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { GameBoostScreen() }
    }
}

@Composable
fun GameBoostScreen() {
    val context = LocalContext.current
    var gamingMode by remember { mutableStateOf(false) }
    var refreshKey by remember { mutableIntStateOf(0) }
    var message by remember { mutableStateOf("Siap untuk bermain?") }

    val games = remember(refreshKey) {
        getLaunchableApps(context)
    }
    val memory = remember(refreshKey) {
        getMemoryInfo(context)
    }
    val storage = remember(refreshKey) {
        getStorageInfo()
    }

    SideEffect {
        val activity = context as? ComponentActivity
        if (gamingMode) {
            activity?.window?.addFlags(
                WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
            )
        } else {
            activity?.window?.clearFlags(
                WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
            )
        }
    }

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Neon,
            background = Bg,
            surface = Panel,
            onPrimary = Color.Black,
            onBackground = Color.White,
            onSurface = Color.White
        )
    ) {
        Scaffold(containerColor = Bg) { padding ->
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.SportsEsports,
                            null,
                            tint = Neon,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                "GAME BOOST",
                                color = Color.White,
                                fontSize = 25.sp,
                                fontWeight = FontWeight.Black
                            )
                            Text(
                                "PLAY SMART • PLAY BETTER",
                                color = Neon,
                                fontSize = 10.sp
                            )
                        }
                    }
                }

                item {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = Panel
                        ),
                        shape = RoundedCornerShape(22.dp)
                    ) {
                        Column(
                            Modifier.fillMaxWidth().padding(18.dp)
                        ) {
                            Text(
                                "GAMING MODE",
                                color = Muted,
                                fontSize = 12.sp
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        if (gamingMode) "Mode aktif"
                                        else "Mode nonaktif",
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        "Layar tetap menyala saat bermain",
                                        color = Muted,
                                        fontSize = 12.sp
                                    )
                                }
                                Switch(
                                    checked = gamingMode,
                                    onCheckedChange = {
                                        gamingMode = it
                                    }
                                )
                            }
                        }
                    }
                }

                item {
                    Text(
                        "DEVICE STATUS",
                        color = Neon,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        InfoCard("RAM TERSEDIA", memory, Modifier.weight(1f))
                        InfoCard("PENYIMPANAN", storage, Modifier.weight(1f))
                    }
                }

                item {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFF10271B)
                        ),
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Row(
                            Modifier.fillMaxWidth().padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.Bolt,
                                null,
                                tint = Neon,
                                modifier = Modifier.size(30.dp)
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text("QUICK REFRESH", fontWeight = FontWeight.Bold)
                                Text(
                                    "Perbarui informasi perangkat",
                                    color = Muted,
                                    fontSize = 11.sp
                                )
                            }
                            Button(
                                onClick = {
                                    refreshKey++
                                    message = "Informasi berhasil diperbarui"
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Neon
                                )
                            ) {
                                Text("REFRESH", color = Color.Black)
                            }
                        }
                    }
                }

                item {
                    Text(
                        "GAME LAUNCHER",
                        color = Neon,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "${games.size} aplikasi tersedia",
                        color = Muted,
                        fontSize = 12.sp
                    )
                }

                items(games, key = { it.packageName }) { game ->
                    Card(
                        modifier = Modifier.fillMaxWidth().clickable {
                            val launch = context.packageManager
                                .getLaunchIntentForPackage(game.packageName)
                            if (launch != null) {
                                context.startActivity(launch)
                            } else {
                                message = "Aplikasi tidak dapat dibuka"
                            }
                        },
                        colors = CardDefaults.cardColors(
                            containerColor = Panel
                        ),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Row(
                            Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.SportsEsports,
                                null,
                                tint = Neon
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(
                                game.label,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                Icons.Default.PlayArrow,
                                null,
                                tint = Neon
                            )
                        }
                    }
                }

                item {
                    Text(message, color = Muted, fontSize = 11.sp)
                    Text(
                        "Game Boost v1.0 • Made for Gamers",
                        color = Muted,
                        fontSize = 10.sp
                    )
                }
            }
        }
    }
}

@Composable
fun InfoCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Panel),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(Modifier.padding(14.dp)) {
            Text(title, color = Muted, fontSize = 10.sp)
            Spacer(Modifier.height(7.dp))
            Text(
                value,
                color = Neon,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

fun getMemoryInfo(context: Context): String {
    val manager = context.getSystemService(
        Context.ACTIVITY_SERVICE
    ) as ActivityManager

    val info = ActivityManager.MemoryInfo()
    manager.getMemoryInfo(info)

    return String.format(
        Locale.US,
        "%.1f GB",
        info.availMem / (1024.0 * 1024.0 * 1024.0)
    )
}

fun getStorageInfo(): String {
    return try {
        val stat = StatFs(
            android.os.Environment.getDataDirectory().path
        )
        String.format(
            Locale.US,
            "%.1f GB",
            stat.availableBytes / (1024.0 * 1024.0 * 1024.0)
        )
    } catch (_: Exception) {
        "Tidak tersedia"
    }
}

@Suppress("DEPRECATION")
fun getLaunchableApps(context: Context): List<GameApp> {
    val intent = Intent(Intent.ACTION_MAIN, null)
        .addCategory(Intent.CATEGORY_LAUNCHER)

    return context.packageManager
        .queryIntentActivities(intent, 0)
        .mapNotNull {
            val label = it.loadLabel(
                context.packageManager
            )?.toString()

            val pkg = it.activityInfo?.packageName

            if (label.isNullOrBlank() ||
                pkg.isNullOrBlank() ||
                pkg == context.packageName
            ) null else GameApp(label, pkg)
        }
        .distinctBy { it.packageName }
        .sortedBy { it.label.lowercase(Locale.getDefault()) }
}
