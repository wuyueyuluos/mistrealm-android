package com.mistrealm.app

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import android.widget.Toast

private data class WorldbookEntryUi(
    val id: Int,
    val name: String,
    val keywords: String,
    val content: String,
    val constant: Boolean = false,
    val enabled: Boolean = true,
    val position: String = "角色定义之后",
    val depth: String = "4",
    val order: String = "100",
    val recursive: Boolean = true,
    val preventFurther: Boolean = false
)

@Composable
internal fun WorldbookScreen() {
    val context = LocalContext.current
    var worldbooks by remember {
        mutableStateOf(listOf("默认世界书", "角色设定", "世界观补充"))
    }
    var selectedBook by remember { mutableStateOf("默认世界书") }
    var bookMenu by remember { mutableStateOf(false) }
    var globalEnabled by remember { mutableStateOf(false) }
    var activationExpanded by remember { mutableStateOf(false) }
    var activationRecursive by remember { mutableStateOf(true) }
    var search by remember { mutableStateOf("") }
    var sortMenu by remember { mutableStateOf(false) }
    var sortMode by remember { mutableStateOf("默认顺序") }
    var page by remember { mutableIntStateOf(1) }
    var pageSize by remember { mutableIntStateOf(20) }
    var pageSizeMenu by remember { mutableStateOf(false) }
    var expandedIds by remember { mutableStateOf(setOf<Int>()) }
    var advancedIds by remember { mutableStateOf(setOf<Int>()) }
    var entries by remember {
        mutableStateOf(
            listOf(
                WorldbookEntryUi(1, "世界观介绍", "世界观, 背景, 设定", "这个世界存在着魔法与科技并行发展的文明。不同地区拥有各自的历史、文化与规则。", constant = true, order = "100"),
                WorldbookEntryUi(2, "角色关系", "朋友, 家人, 关系", "记录角色之间已经建立的关系，以及这些关系随故事发展的变化。", order = "200"),
                WorldbookEntryUi(3, "地点：中央城区", "中央城区, 市中心", "城市中央区域十分繁华，商业街与公共交通在这里交汇。", order = "300"),
                WorldbookEntryUi(4, "特殊事件", "庆典, 节日, 活动", "记录当前时间线中正在发生或即将发生的重要事件。", order = "400"),
                WorldbookEntryUi(5, "角色背景补充", "过去, 经历, 回忆", "补充角色卡中没有展开的个人经历与背景信息。", order = "500"),
                WorldbookEntryUi(6, "隐藏设定", "秘密, 真相", "只有满足相应触发条件时才会注入的隐藏信息。", enabled = false, order = "600")
            )
        )
    }
    var movingEntry by remember { mutableStateOf<WorldbookEntryUi?>(null) }
    var moveTarget by remember { mutableStateOf<String?>(null) }
    var deleteEntry by remember { mutableStateOf<WorldbookEntryUi?>(null) }
    var showCreateBook by remember { mutableStateOf(false) }
    var newBookName by remember { mutableStateOf("") }
    var showCreateEntry by remember { mutableStateOf(false) }
    var newEntryName by remember { mutableStateOf("") }

    val filtered = remember(entries, search, sortMode) {
        val base = entries.filter { search.isBlank() || it.name.contains(search, true) || it.keywords.contains(search, true) }
        when (sortMode) {
            "标题 A-Z" -> base.sortedBy { it.name.lowercase() }
            "标题 Z-A" -> base.sortedByDescending { it.name.lowercase() }
            "深度升序" -> base.sortedBy { it.depth.toIntOrNull() ?: 0 }
            "深度降序" -> base.sortedByDescending { it.depth.toIntOrNull() ?: 0 }
            "顺序升序" -> base.sortedBy { it.order.toIntOrNull() ?: 0 }
            "顺序降序" -> base.sortedByDescending { it.order.toIntOrNull() ?: 0 }
            "UID升序" -> base.sortedBy { it.id }
            "UID降序" -> base.sortedByDescending { it.id }
            else -> base
        }
    }
    val pageCount = maxOf(1, (filtered.size + pageSize - 1) / pageSize)
    val safePage = page.coerceIn(1, pageCount)
    val pageEntries = filtered.drop((safePage - 1) * pageSize).take(pageSize)

    fun notice(message: String) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("世界书", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 1.dp
                ) {
                    Column(Modifier.padding(horizontal = 13.dp, vertical = 10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("设为全局有效", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                Text("在所有聊天中启用当前世界书", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                            }
                            Switch(checked = globalEnabled, onCheckedChange = { globalEnabled = it })
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 1.dp
                ) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("全局激活设置", fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                            Text("默认配置", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                            IconButton(onClick = { activationExpanded = !activationExpanded }, modifier = Modifier.size(30.dp)) {
                                Icon(if (activationExpanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore, contentDescription = "展开激活设置")
                            }
                        }
                        if (activationExpanded) {
                            Text("沿用酒馆常用默认值；暂未开放的字段会在兼容数据层保留。", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("递归扫描", modifier = Modifier.weight(1f), fontSize = 13.sp)
                                Switch(checked = activationRecursive, onCheckedChange = { activationRecursive = it })
                            }
                            CompactSettingRow("扫描深度", "2")
                            CompactSettingRow("上下文百分比", "100")
                            CompactSettingRow("Token 预算上限", "0")
                            CompactSettingRow("最小激活数", "0")
                            CompactSettingRow("最大递归深度", "0")
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 1.dp
                ) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("世界书", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            Spacer(Modifier.width(10.dp))
                            Box(Modifier.weight(1f)) {
                                OutlinedButton(onClick = { bookMenu = true }, modifier = Modifier.fillMaxWidth()) {
                                    Text(selectedBook, maxLines = 1)
                                    Icon(Icons.Outlined.ArrowDropDown, null)
                                }
                                DropdownMenu(expanded = bookMenu, onDismissRequest = { bookMenu = false }) {
                                    worldbooks.forEach { book ->
                                        DropdownMenuItem(
                                            text = { Text(book) },
                                            onClick = { selectedBook = book; bookMenu = false; page = 1 }
                                        )
                                    }
                                }
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            SmallActionButton("创建", Icons.Outlined.Add) { showCreateBook = true }
                            SmallActionButton("导入", Icons.Outlined.FileOpen) { notice("导入功能将在接入文件选择器后启用") }
                            SmallActionButton("导出", Icons.Outlined.FileDownload) { notice("导出功能将在接入酒馆数据格式后启用") }
                            SmallActionButton("重命名", Icons.Outlined.Edit) { showCreateBook = true; newBookName = selectedBook }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            SmallActionButton("增加条目", Icons.Outlined.NoteAdd) { showCreateEntry = true }
                            SmallActionButton("复制", Icons.Outlined.ContentCopy) {
                                val name = "$selectedBook 副本"
                                worldbooks = worldbooks + name
                                selectedBook = name
                            }
                            SmallActionButton("删除", Icons.Outlined.DeleteOutline) {
                                if (worldbooks.size > 1) {
                                    worldbooks = worldbooks - selectedBook
                                    selectedBook = worldbooks.first()
                                } else notice("至少保留一个世界书")
                            }
                            SmallActionButton("刷新", Icons.Outlined.Refresh) { notice("列表已刷新") }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                            OutlinedTextField(
                                value = search,
                                onValueChange = { search = it; page = 1 },
                                modifier = Modifier.weight(1f).heightIn(min = 42.dp),
                                placeholder = { Text("搜索条目", fontSize = 11.sp) },
                                leadingIcon = { Icon(Icons.Outlined.Search, null, modifier = Modifier.size(17.dp)) },
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodySmall,
                                shape = RoundedCornerShape(10.dp)
                            )
                            Box {
                                OutlinedButton(onClick = { sortMenu = true }, contentPadding = PaddingValues(horizontal = 7.dp, vertical = 5.dp), modifier = Modifier.height(42.dp)) {
                                    Icon(Icons.Outlined.Sort, null, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(3.dp))
                                    Text(sortMode, fontSize = 10.sp, maxLines = 1)
                                    Icon(Icons.Outlined.ArrowDropDown, null, modifier = Modifier.size(15.dp))
                                }
                                DropdownMenu(expanded = sortMenu, onDismissRequest = { sortMenu = false }) {
                                    listOf("优先级", "自定义", "标题 A-Z", "标题 Z-A", "深度升序", "深度降序", "顺序升序", "顺序降序", "UID升序", "UID降序").forEach { mode ->
                                        DropdownMenuItem(text = { Text(mode) }, onClick = { sortMode = mode; sortMenu = false; page = 1 })
                                    }
                                }
                            }
                        }
                        Text("${filtered.size} 条", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, modifier = Modifier.align(Alignment.End))
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("条目", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.weight(1f))
                    Text("第 $safePage / $pageCount 页", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                    Box {
                        TextButton(onClick = { pageSizeMenu = true }, contentPadding = PaddingValues(horizontal = 5.dp)) {
                            Text("每页 $pageSize 条", fontSize = 11.sp)
                            Icon(Icons.Outlined.ArrowDropDown, null, modifier = Modifier.size(16.dp))
                        }
                        DropdownMenu(expanded = pageSizeMenu, onDismissRequest = { pageSizeMenu = false }) {
                            listOf(10, 20, 25, 50, 100).forEach { count ->
                                DropdownMenuItem(text = { Text("$count 条") }, onClick = { pageSize = count; page = 1; pageSizeMenu = false })
                            }
                        }
                    }
                }
            }
        }

        if (pageEntries.isEmpty()) {
            item {
                Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surface, modifier = Modifier.fillMaxWidth()) {
                    Text(if (search.isBlank()) "这个世界书还没有条目" else "没有找到匹配的条目", Modifier.padding(20.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        } else {
            itemsIndexed(pageEntries, key = { _, entry -> entry.id }) { index, entry ->
                val expanded = entry.id in expandedIds
                WorldbookEntryCard(
                    entry = entry,
                    expanded = expanded,
                    advancedExpanded = entry.id in advancedIds,
                    manualSort = sortMode == "自定义",
                    onToggleExpanded = {
                        expandedIds = if (expanded) expandedIds - entry.id else expandedIds + entry.id
                    },
                    onUpdate = { changed -> entries = entries.map { if (it.id == entry.id) changed else it } },
                    onAdvanced = {
                        advancedIds = if (entry.id in advancedIds) advancedIds - entry.id else advancedIds + entry.id
                    },
                    onMove = { movingEntry = entry },
                    onCopy = {
                        val duplicate = entry.copy(id = (entries.maxOfOrNull { it.id } ?: 0) + 1, name = entry.name + " - 副本", order = ((entry.order.toIntOrNull() ?: 0) + 1).toString())
                        entries = entries.toMutableList().apply { add(index + 1, duplicate) }
                        notice("已在当前世界书复制条目")
                    },
                    onDelete = { deleteEntry = entry },
                    onMoveUp = {
                        val absolute = entries.indexOfFirst { it.id == entry.id }
                        if (index > 0 && absolute > 0) {
                            val list = entries.toMutableList()
                            val previousId = pageEntries[index - 1].id
                            val previousAbsolute = list.indexOfFirst { it.id == previousId }
                            val current = list.removeAt(absolute)
                            list.add(previousAbsolute, current)
                            entries = list
                        }
                    },
                    onMoveDown = {
                        val absolute = entries.indexOfFirst { it.id == entry.id }
                        if (index < pageEntries.lastIndex && absolute >= 0) {
                            val list = entries.toMutableList()
                            val nextAbsolute = list.indexOfFirst { it.id == pageEntries[index + 1].id }
                            val current = list.removeAt(absolute)
                            list.add(nextAbsolute, current)
                            entries = list
                        }
                    }
                )
            }
        }

        item {
            Row(
                Modifier.fillMaxWidth().padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = { page = 1 }, enabled = safePage > 1) { Text("首页") }
                IconButton(onClick = { page = (safePage - 1).coerceAtLeast(1) }, enabled = safePage > 1) { Icon(Icons.Outlined.ChevronLeft, "上一页") }
                Text("$safePage / $pageCount", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                IconButton(onClick = { page = (safePage + 1).coerceAtMost(pageCount) }, enabled = safePage < pageCount) { Icon(Icons.Outlined.ChevronRight, "下一页") }
                TextButton(onClick = { page = pageCount }, enabled = safePage < pageCount) { Text("末页") }
            }
        }
    }

    if (showCreateBook) {
        AlertDialog(
            onDismissRequest = { showCreateBook = false },
            title = { Text(if (newBookName.isBlank()) "创建世界书" else "重命名世界书") },
            text = {
                OutlinedTextField(
                    value = newBookName,
                    onValueChange = { newBookName = it },
                    singleLine = true,
                    label = { Text("世界书名称") }
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val name = newBookName.trim()
                    if (name.isNotEmpty()) {
                        if (worldbooks.contains(selectedBook) && newBookName.isNotBlank() && newBookName != selectedBook) {
                            if (worldbooks.contains(name)) worldbooks = worldbooks.map { if (it == selectedBook) name else it }
                            else if (worldbooks.size == 0) worldbooks = listOf(name)
                            else if (selectedBook in worldbooks && name != selectedBook) worldbooks = worldbooks.map { if (it == selectedBook) name else it }
                        } else if (name !in worldbooks) worldbooks = worldbooks + name
                        selectedBook = name
                    }
                    newBookName = ""
                    showCreateBook = false
                }) { Text("确定") }
            },
            dismissButton = { TextButton(onClick = { newBookName = ""; showCreateBook = false }) { Text("取消") } }
        )
    }

    if (showCreateEntry) {
        AlertDialog(
            onDismissRequest = { showCreateEntry = false },
            title = { Text("新增条目") },
            text = { OutlinedTextField(value = newEntryName, onValueChange = { newEntryName = it }, label = { Text("条目名称") }, singleLine = true) },
            confirmButton = {
                TextButton(onClick = {
                    if (newEntryName.isNotBlank()) {
                        entries = entries + WorldbookEntryUi((entries.maxOfOrNull { it.id } ?: 0) + 1, newEntryName.trim(), "", "", order = ((entries.size + 1) * 100).toString())
                        newEntryName = ""
                        showCreateEntry = false
                    }
                }) { Text("创建") }
            },
            dismissButton = { TextButton(onClick = { showCreateEntry = false; newEntryName = "" }) { Text("取消") } }
        )
    }

    deleteEntry?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteEntry = null },
            title = { Text("删除条目？") },
            text = { Text("确定删除「${target.name}」吗？此操作无法撤销。") },
            confirmButton = {
                TextButton(onClick = { entries = entries.filterNot { it.id == target.id }; expandedIds = expandedIds - target.id; deleteEntry = null }) {
                    Text("删除", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = { deleteEntry = null }) { Text("取消") } }
        )
    }

    movingEntry?.let { target ->
        AlertDialog(
            onDismissRequest = { movingEntry = null },
            title = { Text("复制到其他世界书") },
            text = {
                Column {
                    Text("选择目标世界书")
                    worldbooks.filter { it != selectedBook }.forEach { book ->
                        TextButton(onClick = { moveTarget = book }) {
                            Icon(if (moveTarget == book) Icons.Outlined.RadioButtonChecked else Icons.Outlined.RadioButtonUnchecked, null)
                            Spacer(Modifier.width(6.dp))
                            Text(book)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = moveTarget != null,
                    onClick = {
                        notice("已将「${target.name}」复制到 ${moveTarget}")
                        movingEntry = null
                        moveTarget = null
                    }
                ) { Text("复制") }
            },
            dismissButton = { TextButton(onClick = { movingEntry = null; moveTarget = null }) { Text("取消") } }
        )
    }
}

@Composable
private fun WorldbookEntryCard(
    entry: WorldbookEntryUi,
    expanded: Boolean,
    advancedExpanded: Boolean,
    manualSort: Boolean,
    onToggleExpanded: () -> Unit,
    onUpdate: (WorldbookEntryUi) -> Unit,
    onAdvanced: () -> Unit,
    onMove: () -> Unit,
    onCopy: () -> Unit,
    onDelete: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(15.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(horizontal = 11.dp, vertical = 9.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                BasicTextField(
                    value = entry.name,
                    onValueChange = { onUpdate(entry.copy(name = it)) },
                    modifier = Modifier.width(112.dp).clip(RoundedCornerShape(7.dp)).background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)).padding(horizontal = 6.dp, vertical = 7.dp),
                    singleLine = true,
                    textStyle = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                )
                Row(
                    Modifier.clip(RoundedCornerShape(9.dp)).background(
                        if (entry.constant) Color(0xFFE5E9FA) else Color(0xFFE1F2E8)
                    ).clickable { onUpdate(entry.copy(constant = !entry.constant)) }.padding(horizontal = 8.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(Modifier.size(7.dp).clip(RoundedCornerShape(50)).background(if (entry.constant) Color(0xFF536DB5) else Color(0xFF319866)))
                    Spacer(Modifier.width(5.dp))
                    Text(if (entry.constant) "常驻" else "关键词", color = if (entry.constant) Color(0xFF435B9D) else Color(0xFF24794F), fontSize = 11.sp, fontWeight = FontWeight.Medium)
                }
                Spacer(Modifier.width(4.dp))
                Switch(
                    checked = entry.enabled,
                    onCheckedChange = { onUpdate(entry.copy(enabled = it)) },
                    modifier = Modifier.height(30.dp).width(42.dp),
                    thumbContent = null
                )
                IconButton(onClick = onToggleExpanded, modifier = Modifier.size(28.dp)) {
                    Icon(if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore, if (expanded) "收起" else "展开", modifier = Modifier.size(19.dp))
                }
                IconButton(onClick = onMove, modifier = Modifier.size(30.dp)) { Icon(Icons.Outlined.DriveFileMove, "复制到其他世界书", modifier = Modifier.size(18.dp)) }
                IconButton(onClick = onCopy, modifier = Modifier.size(30.dp)) { Icon(Icons.Outlined.ContentCopy, "复制", modifier = Modifier.size(18.dp)) }
                IconButton(onClick = onDelete, modifier = Modifier.size(30.dp)) { Icon(Icons.Outlined.DeleteOutline, "删除", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp)) }
            }

            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                if (manualSort) {
                    var dragDistance by remember(entry.id) { mutableFloatStateOf(0f) }
                    Icon(Icons.Outlined.DragHandle, contentDescription = "长按拖动排序", tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(30.dp).padding(bottom = 4.dp).pointerInput(entry.id, manualSort) {
                            detectDragGesturesAfterLongPress(onDragEnd = { dragDistance = 0f }, onDragCancel = { dragDistance = 0f }, onDrag = { change, amount ->
                                change.consume(); dragDistance += amount.y; val threshold = 42.dp.toPx()
                                if (dragDistance > threshold) { onMoveDown(); dragDistance = 0f }
                                else if (dragDistance < -threshold) { onMoveUp(); dragDistance = 0f }
                            })
                        }
                }
                var positionMenu by remember(entry.id) { mutableStateOf(false) }
                Column(Modifier.weight(1.25f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("插入位置", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
                    Box {
                        OutlinedButton(onClick = { positionMenu = true }, contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp), modifier = Modifier.fillMaxWidth().height(34.dp)) {
                            Text(entry.position, fontSize = 10.sp, maxLines = 1)
                            Icon(Icons.Outlined.ArrowDropDown, null, modifier = Modifier.size(14.dp))
                        }
                        DropdownMenu(expanded = positionMenu, onDismissRequest = { positionMenu = false }) {
                            listOf("角色定义之前", "角色定义之后", "作者注释之前", "作者注释之后", "聊天记录顶部", "聊天记录底部").forEach { pos ->
                                DropdownMenuItem(text = { Text(pos, fontSize = 12.sp) }, onClick = { onUpdate(entry.copy(position = pos)); positionMenu = false })
                            }
                        }
                    }
                }
                CompactNumberField("深度", entry.depth, modifier = Modifier.weight(0.65f)) { onUpdate(entry.copy(depth = it)) }
                CompactNumberField("顺序", entry.order, modifier = Modifier.weight(0.75f)) { onUpdate(entry.copy(order = it)) }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Spacer(Modifier.weight(1f))
                if (manualSort) {
                    var dragDistance by remember(entry.id) { mutableFloatStateOf(0f) }
                    Icon(
                        Icons.Outlined.DragHandle,
                        contentDescription = "长按拖动排序",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .size(30.dp)
                            .pointerInput(entry.id, manualSort) {
                                detectDragGesturesAfterLongPress(
                                    onDragEnd = { dragDistance = 0f },
                                    onDragCancel = { dragDistance = 0f },
                                    onDrag = { change, amount ->
                                        change.consume()
                                        dragDistance += amount.y
                                        val threshold = 42.dp.toPx()
                                        if (dragDistance > threshold) {
                                            onMoveDown()
                                            dragDistance = 0f
                                        } else if (dragDistance < -threshold) {
                                            onMoveUp()
                                            dragDistance = 0f
                                        }
                                    }
                                )
                            }
                    )
                }
            }

            if (expanded) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                CompactLabeledField("关键词", entry.keywords, "多个关键词可用逗号分隔") { onUpdate(entry.copy(keywords = it)) }
                CompactLabeledField("条目内容", entry.content, "输入这条世界书的正文内容", minLines = 5) { onUpdate(entry.copy(content = it)) }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("高级设置", fontWeight = FontWeight.Medium, fontSize = 12.sp, modifier = Modifier.weight(1f))
                    IconButton(onClick = onAdvanced, modifier = Modifier.size(30.dp)) {
                        Icon(if (advancedExpanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore, "高级设置")
                    }
                }
                if (advancedExpanded) {
                    CompactSettingRow("递归扫描", if (entry.recursive) "开启" else "关闭")
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("递归扫描", modifier = Modifier.weight(1f), fontSize = 12.sp)
                        Switch(checked = entry.recursive, onCheckedChange = { onUpdate(entry.copy(recursive = it)) })
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("阻止进一步递归", modifier = Modifier.weight(1f), fontSize = 12.sp)
                        Switch(checked = entry.preventFurther, onCheckedChange = { onUpdate(entry.copy(preventFurther = it)) })
                    }
                    CompactSettingRow("其他兼容字段", "导入后保留原值")
                }
            }
        }
    }
}

@Composable
private fun RowScope.SmallActionButton(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier.height(34.dp).weight(1f),
        contentPadding = PaddingValues(horizontal = 3.dp, vertical = 3.dp),
        shape = RoundedCornerShape(9.dp)
    ) {
        Icon(icon, null, modifier = Modifier.size(14.dp))
        Spacer(Modifier.width(3.dp))
        Text(label, fontSize = 10.sp, maxLines = 1)
    }
}

@Composable
private fun CompactNumberField(label: String, value: String, modifier: Modifier = Modifier, onChange: (String) -> Unit) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
        BasicTextField(
            value = value,
            onValueChange = { if (it.all(Char::isDigit)) onChange(it) },
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(7.dp)).background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)).padding(horizontal = 6.dp, vertical = 8.dp),
            singleLine = true,
            textStyle = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurface)
        )
    }
}

@Composable
private fun CompactLabeledField(label: String, value: String, placeholder: String, minLines: Int = 1, onChange: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, fontSize = 11.sp, fontWeight = FontWeight.Medium)
        OutlinedTextField(
            value = value,
            onValueChange = onChange,
            modifier = Modifier.fillMaxWidth().heightIn(min = if (minLines > 1) 120.dp else 42.dp),
            placeholder = { Text(placeholder, fontSize = 11.sp) },
            textStyle = MaterialTheme.typography.bodySmall,
            minLines = minLines,
            shape = RoundedCornerShape(9.dp)
        )
    }
}

@Composable
private fun CompactSettingRow(label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(label, fontSize = 12.sp, modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, fontSize = 12.sp, fontWeight = FontWeight.Medium)
    }
}
