package com.mistrealm.app

import android.app.Activity
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.mistrealm.designsystem.MistRealmTheme

private enum class Destination(val title: String, val icon: ImageVector) {
    Presets("预设", Icons.Outlined.Tune),
    Api("API", Icons.Outlined.Hub),
    Worldbook("世界书", Icons.Outlined.AutoStories),
    Extensions("拓展", Icons.Outlined.Extension),
    Profile("用户", Icons.Outlined.PersonOutline),
    Characters("角色卡", Icons.Outlined.Face),
    Settings("设置", Icons.Outlined.Settings)
}

private data class DemoCharacter(
    val name: String,
    val subtitle: String,
    val symbol: String,
    val tint: Color
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MistRealmApp() }
    }
}

@Composable
private fun MistRealmApp() {
    var dark by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf<Destination?>(null) }
    var activeChat by remember { mutableStateOf<DemoCharacter?>(null) }
    var returnToChat by remember { mutableStateOf<DemoCharacter?>(null) }
    var lastBackPressed by remember { mutableLongStateOf(0L) }

    val context = LocalContext.current
    val activity = context as? Activity
    val view = LocalView.current

    MistRealmTheme(darkTheme = dark) {
        val colors = MaterialTheme.colorScheme

        SideEffect {
            activity?.window?.statusBarColor = colors.background.toArgb()
            activity?.window?.let { window ->
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !dark
            }
        }

        BackHandler {
            when {
                selected != null -> {
                    selected = null
                    activeChat = returnToChat
                    returnToChat = null
                }
                activeChat != null -> {
                    activeChat = null
                }
                else -> {
                    val now = System.currentTimeMillis()
                    if (now - lastBackPressed < 2000L) {
                        activity?.finish()
                    } else {
                        lastBackPressed = now
                        Toast.makeText(context, "再按一次返回键退出雾境", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }

        Surface(
            modifier = Modifier.fillMaxSize(),
            color = colors.background
        ) {
            Column(Modifier.fillMaxSize()) {
                NavigationRailRow(
                    selected = selected,
                    onSelect = { destination ->
                        if (selected == destination) {
                            selected = null
                            activeChat = returnToChat
                            returnToChat = null
                        } else {
                            if (selected == null && activeChat != null) {
                                returnToChat = activeChat
                            }
                            selected = destination
                            activeChat = null
                        }
                    }
                )

                Box(Modifier.weight(1f).fillMaxWidth()) {
                    when {
                        selected != null && selected == Destination.Settings ->
                            SettingsScreen(dark, onDarkChange = { dark = it })
                        selected == Destination.Worldbook ->
                            WorldbookScreen()
                        selected == Destination.Presets ->
                            PresetsScreen()
                        selected != null ->
                            ModulePlaceholder(selected!!)
                        activeChat != null ->
                            ChatScreen(activeChat!!, onBack = { activeChat = null })
                        else ->
                            HomeScreen(onOpen = { character ->
                                activeChat = character
                                selected = null
                                returnToChat = null
                            })
                    }
                }
            }
        }
    }
}

@Composable
private fun NavigationRailRow(
    selected: Destination?,
    onSelect: (Destination) -> Unit
) {
    Column(
        Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 5.dp)
                .height(60.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Destination.entries.forEach { item ->
                val active = selected == item
                Column(
                    Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(11.dp))
                        .background(
                            if (active) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.58f)
                            else Color.Transparent
                        )
                        .clickable { onSelect(item) }
                        .padding(vertical = 5.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        item.icon,
                        contentDescription = item.title,
                        tint = if (active) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(21.dp)
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        item.title,
                        fontSize = 10.sp,
                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (active) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                    if (active) {
                        Spacer(Modifier.height(2.dp))
                        Box(
                            Modifier
                                .width(14.dp)
                                .height(2.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary)
                        )
                    }
                }
            }
        }
        HorizontalDivider(
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
        )
    }
}

@Composable
private fun HomeScreen(onOpen: (DemoCharacter) -> Unit) {
    val characters = listOf(
        DemoCharacter("星野澪", "今天也想和你一起看星星。", "澪", Color(0xFFE8D9F1)),
        DemoCharacter("白雪", "窗外好像开始下雪了。", "雪", Color(0xFFDCE8F0)),
        DemoCharacter("雾岛遥", "那么，接下来要去哪里？", "遥", Color(0xFFE9E2D2))
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(11.dp)
    ) {
        item {
            Box(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                Color(0xFF625D80),
                                Color(0xFF9183A8),
                                Color(0xFFD3BFD5)
                            )
                        )
                    )
                    .padding(horizontal = 20.dp, vertical = 18.dp)
            ) {
                Column(Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(13.dp))
                                .background(Color.White.copy(alpha = 0.20f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("雾", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                "雾境",
                                color = Color.White,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                            Text(
                                "M I S T R E A L M",
                                color = Color.White.copy(alpha = 0.78f),
                                fontSize = 9.sp,
                                letterSpacing = 1.2.sp
                            )
                        }
                    }

                    Spacer(Modifier.height(22.dp))
                    Text(
                        "最近的故事",
                        color = Color.White.copy(alpha = 0.88f),
                        style = MaterialTheme.typography.labelLarge
                    )
                    Spacer(Modifier.height(5.dp))
                    Text(
                        "在雾中，遇见另一个世界",
                        color = Color.White,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "让每一次对话，都成为新的故事。",
                        color = Color.White.copy(alpha = 0.82f),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Icon(
                    Icons.Outlined.WbTwilight,
                    contentDescription = null,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(58.dp),
                    tint = Color.White.copy(alpha = 0.22f)
                )
            }

            Spacer(Modifier.height(8.dp))
            Text(
                "最近聊天",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
        }

        items(characters) { character ->
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpen(character) },
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp
            ) {
                Row(
                    Modifier.padding(13.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(17.dp))
                            .background(character.tint),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            character.symbol,
                            fontSize = 22.sp,
                            color = Color(0xFF5E526F),
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Spacer(Modifier.width(13.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            character.name,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            character.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                    Text(
                        "昨天",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            }
        }
    }
}

@Composable
private fun ChatScreen(character: DemoCharacter, onBack: () -> Unit) {
    var input by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) { Icon(Icons.Outlined.ArrowBack, "返回") }
            Box(
                Modifier.size(34.dp).clip(CircleShape).background(character.tint),
                contentAlignment = Alignment.Center
            ) {
                Text(character.symbol, color = Color(0xFF5E526F), fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(character.name, fontWeight = FontWeight.SemiBold)
                Text(
                    "正在故事中",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            IconButton(onClick = {}) { Icon(Icons.Outlined.MoreHoriz, "更多") }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
        Column(
            Modifier.weight(1f).fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.Bottom
        ) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
                shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomEnd = 18.dp)
            ) {
                Text(
                    "夜色渐深，远处的灯火在薄雾中若隐若现。\n\n${character.name}转过身，微笑着看向你。\n\n「你终于来了。今天想从哪里开始我们的故事？」",
                    Modifier.padding(15.dp),
                    style = MaterialTheme.typography.bodyLarge,
                    lineHeight = 25.sp
                )
            }
            Spacer(Modifier.height(14.dp))
            Text(
                "这是界面预览，正式版本将由消息渲染引擎呈现角色卡与自定义 CSS。",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.outline
            )
        }
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            OutlinedTextField(
                input,
                { input = it },
                Modifier.weight(1f),
                placeholder = { Text("写下你的回应……") },
                shape = RoundedCornerShape(20.dp),
                maxLines = 4
            )
            Spacer(Modifier.width(8.dp))
            FilledIconButton(onClick = { input = "" }, modifier = Modifier.size(50.dp)) {
                Icon(Icons.Outlined.Send, "发送")
            }
        }
    }
}

@Composable
private fun ModulePlaceholder(destination: Destination) {
    Column(
        Modifier.fillMaxSize().padding(22.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(destination.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(
            "这里将用于管理${destination.title}。当前为 Alpha 工程骨架，功能会按开发计划逐步接入。",
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 1.dp
        ) {
            Row(
                Modifier.fillMaxWidth().padding(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(destination.icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(30.dp))
                Spacer(Modifier.width(14.dp))
                Column {
                    Text("${destination.title}管理", fontWeight = FontWeight.SemiBold)
                    Text(
                        "数据模型与交互入口将在后续里程碑实现。",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsScreen(dark: Boolean, onDarkChange: (Boolean) -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(22.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("设置", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 1.dp
        ) {
            Row(
                Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Outlined.DarkMode, null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("夜间模式", fontWeight = FontWeight.SemiBold)
                    Text(
                        "切换雾境的整体显示主题",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(checked = dark, onCheckedChange = onDarkChange)
            }
        }
        Text(
            "版本 0.1.0-alpha01",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.outline
        )
    }
}
