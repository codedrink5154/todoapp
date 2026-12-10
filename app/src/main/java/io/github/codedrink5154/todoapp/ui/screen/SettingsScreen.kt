package io.github.codedrink5154.todoapp.ui.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Colorize
import androidx.compose.material.icons.filled.Contrast
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.Shapes
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SettingScreen(innerPadding: PaddingValues) {
    var checked by rememberSaveable { mutableStateOf(true) }
    val themerChoices = listOf("跟随系统", "浅色", "深色")
    var selected by rememberSaveable { mutableStateOf(0) }

    Column(
        modifier = Modifier.padding(innerPadding).fillMaxSize()
    ) {
        Text(
            modifier = Modifier.padding(horizontal = 16.dp),
            text = "外观",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.secondary,
        )
        Card(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp).fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            )
        ) {
            SwitchRow(
                icon = Icons.Default.Colorize,
                title = "动态取色",
                description = "根据壁纸自动选取应用配色",
                checked = checked,
                updateSwitchState = { checked = it },
            )
            HorizontalDivider(Modifier.padding(horizontal = 6.dp).fillMaxWidth())
            SwitchRow(
                icon = Icons.Default.Contrast,
                title = "高对比度",
                description = "",
                checked = false,
                updateSwitchState = { checked = it },
            )
            HorizontalDivider(Modifier.padding(horizontal = 6.dp).fillMaxWidth())
            MultiChoiceRow(
                icon = Icons.Default.Palette,
                title = "深色模式",
                choices = themerChoices,
                selected = selected,
                updateSelected = { selected = it }
            )
        }
        Text(
            modifier = Modifier.padding(horizontal = 16.dp),
            text = "行为",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.secondary,
        )
        Card(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp).fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            )
        ) {
            SwitchRow(
                icon = Icons.Default.Key,
                title = "自动登录",
                description = "启动应用时无需密码直接登录当前账号",
                checked = true,
                updateSwitchState = { checked = it },
            )
            HorizontalDivider(Modifier.padding(horizontal = 6.dp).fillMaxWidth())
            SwitchRow(
                icon = Icons.Outlined.MenuBook,
                title = "显示任务描述",
                description = "在任务列表中显示描述信息",
                checked = true,
                updateSwitchState = {},
            )
            HorizontalDivider(Modifier.padding(horizontal = 6.dp).fillMaxWidth())
            SwitchRow(
                icon = Icons.Default.Code,
                title = "调试模式",
                description = "调整高级选项",
                checked = false,
                updateSwitchState = { checked = it },
            )
        }
    }

}

@Composable
fun SwitchRow(
    icon: ImageVector,
    title: String,
    description: String,
    checked: Boolean,
    updateSwitchState: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp).heightIn(min = 52.dp).fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = "",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(
                Modifier.width(8.dp)
            )
            Column(
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.Start,
            ) {
                // 条目名称
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                // 该条目的描述信息
                if (description.trim().isNotBlank())
                    Text(
                        text = description,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary,
                    )
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = { },
            enabled = true,
        )
    }
}

@Composable
fun MultiChoiceRow(
    icon: ImageVector,
    title: String,
    choices: List<String>,
    selected: Int,
    updateSelected: (Int) -> Unit,
) {
    var expanded by rememberSaveable { mutableStateOf(false) }

    Row(
        modifier = Modifier.heightIn(min = 52.dp).fillMaxWidth()
            .clickable { expanded = !expanded },
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = "",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(
                Modifier.width(8.dp)
            )
            Column(
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.Start,
            ) {
                // 条目名称
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                // 该条目的描述信息
                Text(
                    text = choices[selected],
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary,
                )
            }
        }
        Row {
            Icon(
                imageVector = if (expanded) Icons.Default.KeyboardArrowDown else Icons.Default.KeyboardArrowUp,
                contentDescription = if (expanded) "已展开" else "已关闭",
                tint = if (expanded) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
            )
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = !expanded },
            ) {
                choices.forEach { label ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                label,
                                color = if (selected == choices.indexOf(label)) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                            )
                        },
                        onClick = { updateSelected(choices.indexOf(label)); expanded = !expanded },
                    )
                    if (choices.indexOf(label) != choices.count() - 1)
                        HorizontalDivider(Modifier.fillMaxWidth().padding(horizontal = 4.dp))
                }

            }
            Spacer(Modifier.width(20.dp))
        }
    }
}
