
package com.faiz.gameboost

import android.app.Activity
import android.content.pm.ActivityInfo
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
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
import kotlinx.coroutines.delay
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.ui.graphics.asImageBitmap
import android.provider.Settings
import android.net.Uri
import android.content.Intent

private val Bg = Color(0xFF07080C)
private val Panel = Color(0xFF141720)
private val Panel2 = Color(0xFF1C202B)
private val Red = Color(0xFFFF3038)
private val RedDark = Color(0xFF8D101C)
private val White = Color(0xFFF5F5F7)
private val Grey = Color(0xFF9298A6)

class MainActivity : ComponentActivity() {

    private val overlayRequestCode = 1001

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        requestedOrientation =
            ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE

        window.addFlags(
            WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
        )

        setContent {
            GameBoostV5()
        }

        if (Settings.canDrawOverlays(this)) {
            startFloatingPanel()
        } else {
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName")
            )
            startActivityForResult(intent, overlayRequestCode)
        }
    }

    private fun startFloatingPanel() {
        if (Settings.canDrawOverlays(this)) {
            startService(
                Intent(this, FloatingPanelService::class.java)
            )
        }
    }

    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == overlayRequestCode) {
            if (Settings.canDrawOverlays(this)) {
                startFloatingPanel()
            }
        }
    }
}

@Composable
fun GameBoostV5() {
    var page by remember { mutableIntStateOf(0) }
    var panelOpen by remember { mutableStateOf(false) }

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Red,
            background = Bg,
            surface = Panel
        )
    ) {
        Row(
            Modifier
                .fillMaxSize()
                .background(Bg)
        ) {
            V5Sidebar(page) {
                page = it
            }

            Box(
                Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                AnimatedContent(
                    targetState = page,
                    transitionSpec = {
                        fadeIn(tween(250)) togetherWith
                            fadeOut(tween(150))
                    },
                    label = "V5Pages"
                ) { currentn ->
                    when (current) {
                        0 -> V5Home()
                        1 -> V5GameSpace()
                        2 -> V5Performance()
                        3 -> V5MagicStudio()
                        else -> V5Settings()
                    }
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(18.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    if (panelOpen) {
                        Column(
                            modifier = Modifier
                                .clip(RoundedCornerShape(18.dp))
                                .background(Panel)
                                .border(
                                    1.dp,
                                    Red.copy(alpha = 0.7f),
                                    RoundedCornerShape(18.dp)
                                )
                                .padding(12.dp),
                            verticalArrangement =
                                Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                "GAMING PANEL",
                                color = Red,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black
                            )

                            Button(
                                onClick = {
                                    page = 1
                                    panelOpen = false
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Panel2
                                )
                            ) {
                                Icon(
                                    Icons.Default.SportsEsports,
                                    null
                                )
                                Text(" GAME SPACE")
                            }

                            Button(
                                onClick = {
                                    page = 2
                                    panelOpen = false
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Panel2
                                )
                            ) {
                                Icon(Icons.Default.Speed, null)
                                Text(" PERFORMANCE")
                            }

                            Button(
                                onClick = {
                                    page = 3
                                    panelOpen = false
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Panel2
                                )
                            ) {
                                Icon(
                                    Icons.Default.AutoAwesome,
                                    null
                                )
                                Text(" MAGIC STUDIO")
                            }
                        }

                        Spacer(Modifier.height(10.dp))
                    }

                    FloatingActionButton(
                        onClick = {
                            panelOpen = !panelOpen
                        },
                        containerColor = Red,
                        contentColor = White
                    ) {
                        Icon(
                            if (panelOpen)
                                Icons.Default.Close
                            else
                                Icons.Default.SportsEsports,
                            contentDescription = "Gaming Panel"
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun V5Sidebar(
    selected: Int,
    onSelect: (Int) -> Unit
) {
    Column(
        Modifier
            .width(88.dp)
            .fillMaxHeight()
            .background(Color(0xFF101219))
            .padding(vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(17.dp))
                .background(
                    Brush.linearGradient(
                        listOf(Red, RedDark)
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.Bolt,
                null,
                tint = White,
                modifier = Modifier.size(30.dp)
            )
        }

        Spacer(Modifier.height(25.dp))

        V5NavItem(
            selected == 0,
            "HOME",
            Icons.Default.Home
        ) { onSelect(0) }

        V5NavItem(
            selected == 1,
            "GAMES",
            Icons.Default.SportsEsports
        ) { onSelect(1) }

        V5NavItem(
            selected == 2,
            "BOOST",
            Icons.Default.Speed
        ) { onSelect(2) }

        V5NavItem(
            selected == 3,
            "MAGIC",
            Icons.Default.AutoAwesome
        ) { onSelect(3) }

        Spacer(Modifier.weight(1f))

        V5NavItem(
            selected == 4,
            "SETTING",
            Icons.Default.Settings
        ) { onSelect(4) }
    }
}

@Composable
fun V5NavItem(
    selected: Boolean,
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp)
            .clickable { onClick() }
            .padding(vertical = 9.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(15.dp))
                .background(
                    if (selected) Red.copy(alpha = 0.18f)
                    else Color.Transparent
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                icon,
                null,
                tint = if (selected) Red else Grey,
                modifier = Modifier.size(23.dp)
            )
        }

        Text(
            label,
            color = if (selected) Red else Grey,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun V5Home() {
    val infinite = rememberInfiniteTransition(
        label = "dashboardGlow"
    )

    val glow by infinite.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow"
    )

    Row(
        Modifier
            .fillMaxSize()
            .background(Bg)
            .padding(22.dp),
        horizontalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Column(
            Modifier
                .weight(1.5f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(15.dp)
        ) {
            Text(
                "GAME BOOST",
                color = White,
                fontSize = 27.sp,
                fontWeight = FontWeight.Black
            )

            Text(
                "ULTIMATE GAMING SYSTEM  •  V5",
                color = Red,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )

            Box(
                Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                Color(0xFF42131B),
                                Color(0xFF19151D),
                                Color(0xFF11131A)
                            )
                        )
                    )
                    .border(
                        1.dp,
                        Red.copy(alpha = glow),
                        RoundedCornerShape(24.dp)
                    )
                    .padding(22.dp)
            ) {
                Column(
                    Modifier.align(Alignment.CenterStart),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        "READY FOR BATTLE?",
                        color = White,
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Black
                    )

                    Text(
                        "Your gaming control center",
                        color = Grey,
                        fontSize = 12.sp
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Bolt,
                            null,
                            tint = Red,
                            modifier = Modifier.size(18.dp)
                        )

                        Text(
                            "  ULTIMATE MODE",
                            color = Red,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Icon(
                    Icons.Default.SportsEsports,
                    null,
                    tint = Red.copy(alpha = 0.20f),
                    modifier = Modifier
                        .size(125.dp)
                        .align(Alignment.CenterEnd)
                )
            }
        }

        Column(
            Modifier
                .weight(1f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            Text(
                "SYSTEM OVERVIEW",
                color = White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )

            V5OverviewCard(
                "MEMORY MONITOR",
                "Open Performance Center",
                Icons.Default.Memory
            )

            V5OverviewCard(
                "BATTERY MONITOR",
                "Device battery information",
                Icons.Default.BatteryChargingFull
            )

            V5OverviewCard(
                "STORAGE MONITOR",
                "Device storage information",
                Icons.Default.Storage
            )
        }
    }
}

@Composable
fun V5OverviewCard(
    title: String,
    description: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Row(
        Modifier
            .fillMaxWidth()
            .height(72.dp)
            .clip(RoundedCornerShape(17.dp))
            .background(Panel)
            .border(
                1.dp,
                Color(0xFF292D38),
                RoundedCornerShape(17.dp)
            )
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            icon,
            null,
            tint = Red,
            modifier = Modifier.size(30.dp)
        )

        Spacer(Modifier.width(13.dp))

        Column {
            Text(
                title,
                color = White,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                description,
                color = Grey,
                fontSize = 9.sp
            )
        }
    }
}


data class V5Game(
    val name: String,
    val packageName: String,
    val icon: android.graphics.drawable.Drawable
)

@Composable
fun V5GameSpace() {
    val context = LocalContext.current
    var search by remember { mutableStateOf("") }
    var games by remember { mutableStateOf(emptyList<V5Game>()) }

    LaunchedEffect(Unit) {
        games = loadV5Games(context)
    }

    val filtered = games.filter {
        it.name.contains(search, ignoreCase = true)
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(Bg)
            .padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    "GAME SPACE",
                    color = White,
                    fontSize = 27.sp,
                    fontWeight = FontWeight.Black
                )
                Text(
                    "ULTIMATE GAME LIBRARY",
                    color = Red,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Text(
                "${games.size} APPLICATIONS",
                color = Grey,
                fontSize = 11.sp
            )
        }

        Spacer(Modifier.height(14.dp))

        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text("Search applications...", color = Grey)
            },
            leadingIcon = {
                Icon(Icons.Default.Search, null, tint = Red)
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Red,
                unfocusedBorderColor = Panel2,
                focusedTextColor = White,
                unfocusedTextColor = White
            )
        )

        Spacer(Modifier.height(14.dp))

        if (filtered.isEmpty()) {
            Box(
                Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "No applications found",
                    color = Grey
                )
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(175.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(
                    filtered,
                    key = { it.packageName }
                ) { game ->
                    V5GameCard(game) {
                        context.packageManager
                            .getLaunchIntentForPackage(game.packageName)
                            ?.let { context.startActivity(it) }
                    }
                }
            }
        }
    }
}

@Composable
fun V5GameCard(
    game: V5Game,
    onPlay: () -> Unit
) {
    val iconBitmap = remember(game.packageName) {
        val bitmap = android.graphics.Bitmap.createBitmap(
            96,
            96,
            android.graphics.Bitmap.Config.ARGB_8888
        )
        val canvas = android.graphics.Canvas(bitmap)
        game.icon.setBounds(0, 0, 96, 96)
        game.icon.draw(canvas)
        bitmap.asImageBitmap()
    }

    Column(
        Modifier
            .clip(RoundedCornerShape(17.dp))
            .background(Panel)
            .border(
                1.dp,
                Panel2,
                RoundedCornerShape(17.dp)
            )
            .padding(13.dp),
        verticalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        androidx.compose.foundation.Image(
            bitmap = iconBitmap,
            contentDescription = game.name,
            modifier = Modifier.size(48.dp)
        )

        Text(
            game.name,
            color = White,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )

        Text(
            "Installed application",
            color = Grey,
            fontSize = 9.sp
        )

        Button(
            onClick = onPlay,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Red
            ),
            shape = RoundedCornerShape(11.dp)
        ) {
            Icon(Icons.Default.PlayArrow, null)
            Text(" PLAY")
        }
    }
}

@Composable
fun V5Performance() {
    val context = LocalContext.current
    val activityManager =
        context.getSystemService(android.content.Context.ACTIVITY_SERVICE)
                as android.app.ActivityManager

    val memoryInfo = remember {
        android.app.ActivityManager.MemoryInfo()
    }

    var ramUsed by remember { mutableLongStateOf(0L) }
    var ramTotal by remember { mutableLongStateOf(0L) }

    var battery by remember { mutableIntStateOf(0) }
    var storageUsed by remember { mutableLongStateOf(0L) }
    var storageTotal by remember { mutableLongStateOf(0L) }

    LaunchedEffect(Unit) {
        while (true) {
            activityManager.getMemoryInfo(memoryInfo)
            ramTotal = memoryInfo.totalMem
            ramUsed = ramTotal - memoryInfo.availMem

            val batteryIntent = context.registerReceiver(
                null,
                android.content.IntentFilter(
                    android.content.Intent.ACTION_BATTERY_CHANGED
                )
            )

            battery = batteryIntent?.getIntExtra(
                android.os.BatteryManager.EXTRA_LEVEL,
                0
            ) ?: 0

            val stat = android.os.StatFs(
                android.os.Environment.getDataDirectory().path
            )

            storageTotal = stat.totalBytes
            storageUsed = storageTotal - stat.availableBytes

            delay(2000)
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(Bg)
            .padding(22.dp),
        verticalArrangement = Arrangement.spacedBy(15.dp)
    ) {
        Text(
            "PERFORMANCE CENTER",
            color = White,
            fontSize = 25.sp,
            fontWeight = FontWeight.Black
        )

        Text(
            "LIVE DEVICE MONITOR",
            color = Red,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold
        )

        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            V5MetricCard(
                "RAM USED",
                "${ramUsed / 1024 / 1024} MB",
                "OF ${ramTotal / 1024 / 1024} MB",
                Icons.Default.Memory,
                Modifier.weight(1f)
            )

            V5MetricCard(
                "BATTERY",
                "$battery%",
                "CURRENT LEVEL",
                Icons.Default.BatteryChargingFull,
                Modifier.weight(1f)
            )

            V5MetricCard(
                "STORAGE USED",
                "${storageUsed / 1024 / 1024 / 1024} GB",
                "OF ${storageTotal / 1024 / 1024 / 1024} GB",
                Icons.Default.Storage,
                Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(8.dp))

        Text(
            "MONITOR INFORMATION",
            color = White,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            "Data diperbarui otomatis setiap 2 detik. Angka RAM menunjukkan penggunaan memori perangkat, bukan peningkatan FPS.",
            color = Grey,
            fontSize = 11.sp
        )
    }
}

@Composable
fun V5MetricCard(
    title: String,
    value: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Column(
        modifier
            .height(155.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Panel)
            .border(1.dp, Panel2, RoundedCornerShape(18.dp))
            .padding(15.dp),
        verticalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        Icon(
            icon,
            null,
            tint = Red,
            modifier = Modifier.size(25.dp)
        )

        Text(
            title,
            color = Grey,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            value,
            color = White,
            fontSize = 21.sp,
            fontWeight = FontWeight.Black
        )

        Text(
            subtitle,
            color = Grey,
            fontSize = 9.sp
        )
    }
}


@Composable
fun V5MagicStudio() {
    var buttonSize by remember { mutableFloatStateOf(68f) }
    var transparency by remember { mutableFloatStateOf(0.85f) }
    var glowEnabled by remember { mutableStateOf(true) }
    var selectedColor by remember { mutableIntStateOf(0) }

    val colors = listOf(
        Color(0xFFFF3038),
        Color(0xFF2979FF),
        Color(0xFF00C853),
        Color(0xFFAB47BC)
    )

    val magicColor = colors[selectedColor]

    Column(
        Modifier
            .fillMaxSize()
            .background(Bg)
            .padding(22.dp),
        verticalArrangement = Arrangement.spacedBy(13.dp)
    ) {
        Text(
            "MAGIC BUTTON STUDIO",
            color = White,
            fontSize = 25.sp,
            fontWeight = FontWeight.Black
        )

        Text(
            "CUSTOMIZE YOUR GAMING CONTROL",
            color = Red,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold
        )

        Row(
            Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Column(
                Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Panel)
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    "BUTTON PREVIEW",
                    color = Grey,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(20.dp))

                Box(
                    Modifier
                        .size(buttonSize.dp)
                        .clip(CircleShape)
                        .background(
                            magicColor.copy(alpha = transparency)
                        )
                        .then(
                            if (glowEnabled) {
                                Modifier.border(
                                    3.dp,
                                    magicColor.copy(alpha = 0.65f),
                                    CircleShape
                                )
                            } else {
                                Modifier
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Bolt,
                        null,
                        tint = White,
                        modifier = Modifier.size(
                            (buttonSize * 0.48f).dp
                        )
                    )
                }

                Spacer(Modifier.height(14.dp))

                Text(
                    "MAGIC",
                    color = White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Column(
                Modifier
                    .weight(1.4f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    "BUTTON SIZE  •  ${buttonSize.toInt()} DP",
                    color = White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )

                Slider(
                    value = buttonSize,
                    onValueChange = { buttonSize = it },
                    valueRange = 48f..100f,
                    colors = SliderDefaults.colors(
                        thumbColor = Red,
                        activeTrackColor = Red
                    )
                )

                Text(
                    "TRANSPARENCY  •  ${(transparency * 100).toInt()}%",
                    color = White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )

                Slider(
                    value = transparency,
                    onValueChange = { transparency = it },
                    valueRange = 0.2f..1f,
                    colors = SliderDefaults.colors(
                        thumbColor = Red,
                        activeTrackColor = Red
                    )
                )

                Text(
                    "BUTTON COLOR",
                    color = White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    colors.forEachIndexed { index, color ->
                        Box(
                            Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(color)
                                .then(
                                    if (selectedColor == index) {
                                        Modifier.border(
                                            3.dp,
                                            White,
                                            CircleShape
                                        )
                                    } else {
                                        Modifier
                                    }
                                )
                                .clickable {
                                    selectedColor = index
                                }
                        )
                    }
                }

                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            "Glow Effect",
                            color = White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Button border effect",
                            color = Grey,
                            fontSize = 10.sp
                        )
                    }

                    Switch(
                        checked = glowEnabled,
                        onCheckedChange = { glowEnabled = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = White,
                            checkedTrackColor = Red
                        )
                    )
                }

                Button(
                    onClick = {
                        buttonSize = 68f
                        transparency = 0.85f
                        glowEnabled = true
                        selectedColor = 0
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Red
                    )
                ) {
                    Icon(Icons.Default.RestartAlt, null)
                    Text(" RESET DESIGN")
                }
            }
        }
    }
}


@Composable
fun V5Settings() {
    var keepScreenOn by remember { mutableStateOf(true) }
    var showGameInfo by remember { mutableStateOf(true) }
    var confirmLaunch by remember { mutableStateOf(false) }

    Column(
        Modifier
            .fillMaxSize()
            .background(Bg)
            .padding(22.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            "SYSTEM SETTINGS",
            color = White,
            fontSize = 25.sp,
            fontWeight = FontWeight.Black
        )

        Text(
            "CUSTOMIZE YOUR GAME BOOST",
            color = Red,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold
        )

        V5SettingSwitch(
            "Keep Screen Awake",
            "Mencegah layar mati saat aplikasi terbuka",
            keepScreenOn
        ) {
            keepScreenOn = it
        }

        V5SettingSwitch(
            "Show Game Information",
            "Menampilkan informasi aplikasi di Game Space",
            showGameInfo
        ) {
            showGameInfo = it
        }

        V5SettingSwitch(
            "Launch Confirmation",
            "Konfirmasi sebelum membuka aplikasi game",
            confirmLaunch
        ) {
            confirmLaunch = it
        }

        Spacer(Modifier.height(8.dp))

        Text(
            "ABOUT",
            color = White,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )

        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Panel)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                "GAME BOOST V5",
                color = Red,
                fontSize = 16.sp,
                fontWeight = FontWeight.Black
            )

            Text(
                "Ultimate Gaming Control Center",
                color = White,
                fontSize = 12.sp
            )

            Text(
                "Version 5.0",
                color = Grey,
                fontSize = 10.sp
            )

            Text(
                "Aplikasi ini menyediakan pemantauan perangkat dan pintasan gaming. Hasil performa game tetap bergantung pada perangkat dan sistem Android.",
                color = Grey,
                fontSize = 10.sp
            )
        }
    }

        val activity = contextActivity()

    LaunchedEffect(keepScreenOn) {
        activity?.window?.let { window ->
            if (keepScreenOn) {
                window.addFlags(
                    android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
                )
            } else {
                window.clearFlags(
                    android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
                )
            }
        }
    }
}

@Composable
fun contextActivity(): android.app.Activity? {
    val context = LocalContext.current
    var current = context

    while (current is android.content.ContextWrapper) {
        if (current is android.app.Activity) return current
        current = current.baseContext
    }

    return current as? android.app.Activity
}

@Composable
fun V5SettingSwitch(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Panel)
            .padding(15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                title,
                color = White,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(4.dp))

            Text(
                description,
                color = Grey,
                fontSize = 10.sp
            )
        }

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = White,
                checkedTrackColor = Red
            )
        )
    }
}

fun loadV5Games(
    context: android.content.Context
): List<V5Game> {
    val packageManager = context.packageManager

    val launcherIntent = android.content.Intent(
        android.content.Intent.ACTION_MAIN
    ).addCategory(
        android.content.Intent.CATEGORY_LAUNCHER
    )

    return packageManager
        .queryIntentActivities(launcherIntent, 0)
        .mapNotNull { result ->
            val appInfo = result.activityInfo
            val packageName = appInfo.packageName

            if (packageName == context.packageName) {
                null
            } else {
                V5Game(
                    name = result.loadLabel(packageManager).toString(),
                    packageName = packageName,
                    icon = result.loadIcon(packageManager)
                )
            }
        }
        .distinctBy { it.packageName }
        .sortedBy { it.name.lowercase() }
}
