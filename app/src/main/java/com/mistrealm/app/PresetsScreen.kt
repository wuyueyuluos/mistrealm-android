package com.mistrealm.app

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class PresetItemUi(val name: String, val enabled: Boolean = true, val text: String = "")

@Composable
internal fun PresetsScreen() {
    val context = LocalContext.current
    var presets by remember { mutableStateOf(listOf("梦境思客V5-1030-exp", "默认预设")) }
    var selectedPreset by remember { mutableStateOf(presets.first()) }
    var presetMenu by remember { mutableStateOf(false) }
    var contextLength by remember { mutableStateOf("2000000") }
    var maxReply by remember { mutableStateOf("30000") }
    var temperature by remember { mutableFloatStateOf(1f) }
    var frequency by remember { mutableFloatStateOf(0f) }
    var presence by remember { mutableFloatStateOf(0f) }
    var topP by remember { mutableFloatStateOf(0.95f) }
    var items by remember { mutableStateOf(listOf(
        PresetItemUi("Gemini随机开头", false),
        PresetItemUi("梦境思客Gemini", false),
        PresetItemUi("梦境思客", true, "核心指令"),
        PresetItemUi("变量初始化", true),
        PresetItemUi("schema初始化-thinking", true),
        PresetItemUi("schema初始化", false),
        PresetItemUi("===预设定=== ", false),
        PresetItemUi("MIVU强制 - 按格式打开", false)
    )) }
    var editingIndex by remember { mutableIntStateOf(-1) }
    var editText by remember { mutableStateOf("") }
    var editName by remember { mutableStateOf("") }
    var actionIndex by remember { mutableIntStateOf(-1) }
    var actionMenu by remember { mutableStateOf(false) }

    fun toast(msg: String) = Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(14.dp, 14.dp, 14.dp, 28.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Text("预设", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.weight(1f)) {
                            OutlinedButton(onClick = { presetMenu = true }, modifier = Modifier.fillMaxWidth()) {
                                Text(selectedPreset, Modifier.weight(1f), maxLines = 1)
                                Icon(Icons.Outlined.ArrowDropDown, null)
                            }
                            DropdownMenu(expanded = presetMenu, onDismissRequest = { presetMenu = false }) {
                                presets.forEach { name -> DropdownMenuItem(text = { Text(name) }, onClick = { selectedPreset = name; presetMenu = false }) }
                            }
                        }
                        IconButton(onClick = { toast("导入预设：文件选择功能待接入") }) { Icon(Icons.Outlined.FileOpen, "导入") }
                        IconButton(onClick = { toast("导出功能待接入") }) { Icon(Icons.Outlined.FileDownload, "导出") }
                        IconButton(onClick = { if (presets.size > 1) { presets = presets.filterNot { it == selectedPreset }; selectedPreset = presets.first() } else toast("至少保留一个预设") }) { Icon(Icons.Outlined.DeleteOutline, "删除") }
                        IconButton(onClick = { toast("预设已保存") }) { Icon(Icons.Outlined.Save, "保存") }
                    }
                }
            }
        }
        item {
            Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
                    PresetNumericSetting("上下文长度 (Token)", contextLength, { contextLength = it })
                    PresetNumericSetting("最大回复长度 (Token)", maxReply, { maxReply = it })
                    PresetSliderSetting("温度", temperature, 0f, 2f, { temperature = it }, "%.2f".format(temperature))
                    PresetSliderSetting("频率惩罚", frequency, -2f, 2f, { frequency = it }, "%.2f".format(frequency))
                    PresetSliderSetting("存在惩罚", presence, -2f, 2f, { presence = it }, "%.2f".format(presence))
                    PresetSliderSetting("Top P", topP, 0f, 1f, { topP = it }, "%.2f".format(topP))
                }
            }
        }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("预设条目", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.weight(1f))
                TextButton(onClick = { items = items + PresetItemUi("新条目") }) { Icon(Icons.Outlined.Add, null); Text("添加") }
            }
        }
        itemsIndexed(items, key = { index, it -> "$index-${it.name}" }) { index, entry ->
            Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box {
                        IconButton(onClick = { actionIndex = index; actionMenu = true }, modifier = Modifier.size(34.dp)) { Icon(Icons.Outlined.Reorder, "排序", tint = MaterialTheme.colorScheme.primary) }
                        DropdownMenu(expanded = actionMenu && actionIndex == index, onDismissRequest = { actionMenu = false }) {
                            DropdownMenuItem(text = { Text("上移") }, onClick = { if (index > 0) { val list = items.toMutableList(); val e=list.removeAt(index); list.add(index-1,e); items=list }; actionMenu=false })
                            DropdownMenuItem(text = { Text("下移") }, onClick = { if (index < items.lastIndex) { val list=items.toMutableList(); val e=list.removeAt(index); list.add(index+1,e); items=list }; actionMenu=false })
                            DropdownMenuItem(text = { Text("移到顶部") }, onClick = { val list=items.toMutableList(); val e=list.removeAt(index); list.add(0,e); items=list; actionMenu=false })
                            DropdownMenuItem(text = { Text("移到底部") }, onClick = { val list=items.toMutableList(); val e=list.removeAt(index); list.add(e); items=list; actionMenu=false })
                        }
                    }
                    Text(entry.name, modifier = Modifier.weight(1f), fontSize = 14.sp, maxLines = 2)
                    IconButton(onClick = { editingIndex=index; editName=entry.name; editText=entry.text }) { Icon(Icons.Outlined.Edit, "编辑", modifier = Modifier.size(20.dp)) }
                    Switch(checked = entry.enabled, onCheckedChange = { checked -> items=items.toMutableList().also { it[index]=entry.copy(enabled=checked) } }, modifier = Modifier.width(48.dp))
                }
            }
        }
    }
    if (editingIndex >= 0) {
        AlertDialog(onDismissRequest = { editingIndex=-1 }, title = { Text("编辑预设条目") },
            text = { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(editName, { editName=it }, label={Text("名称")}, singleLine=true)
                OutlinedTextField(editText, { editText=it }, label={Text("内容")}, minLines=4)
            } },
            confirmButton = { TextButton(onClick = { items=items.toMutableList().also { it[editingIndex]=it[editingIndex].copy(name=editName,text=editText) }; editingIndex=-1 }) { Text("保存") } },
            dismissButton = { TextButton(onClick = { editingIndex=-1 }) { Text("取消") } })
    }
}

@Composable
private fun PresetNumericSetting(label: String, value: String, onChange: (String)->Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, fontSize=13.sp, fontWeight=FontWeight.Medium)
        OutlinedTextField(value, onChange, modifier=Modifier.fillMaxWidth(), singleLine=true, textStyle=MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun PresetSliderSetting(label: String, value: Float, min: Float, max: Float, onChange: (Float)->Unit, display: String) {
    Column(verticalArrangement=Arrangement.spacedBy(2.dp)) {
        Text(label, fontSize=13.sp, fontWeight=FontWeight.Medium)
        Row(verticalAlignment=Alignment.CenterVertically) {
            Slider(value=value, onValueChange=onChange, valueRange=min..max, modifier=Modifier.weight(1f))
            Spacer(Modifier.width(8.dp))
            Surface(color=MaterialTheme.colorScheme.surfaceVariant, shape=RoundedCornerShape(9.dp), modifier=Modifier.width(70.dp)) {
                Text(display, modifier=Modifier.padding(9.dp), textAlign=androidx.compose.ui.text.style.TextAlign.Center, fontSize=13.sp)
            }
        }
    }
}
