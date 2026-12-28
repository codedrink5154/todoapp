package io.github.codedrink5154.todoapp.ui.screen

import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Colorize
import androidx.compose.material.icons.filled.Contrast
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Details
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Task
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.codedrink5154.todoapp.data.repository.SettingsRepository
import io.github.codedrink5154.todoapp.viewmodel.DarkMode
import io.github.codedrink5154.todoapp.viewmodel.SettingsViewModel
import io.github.codedrink5154.todoapp.viewmodel.ViewModelFactory

@Composable
fun SettingScreen(innerPadding: PaddingValues) {
    /* 创建viewModel */
    val context = LocalContext.current
    val repository = SettingsRepository(context)
    val factory = ViewModelFactory(repository)
    val viewModel: SettingsViewModel = viewModel(factory = factory)

    /* 订阅ViewModel状态 */
    val enableDynamicColor: Boolean by viewModel.enableDynamicColor.collectAsStateWithLifecycle()
    val darkMode: DarkMode by viewModel.darkMode.collectAsStateWithLifecycle()
    val amoledMode: Boolean by viewModel.amoledMode.collectAsStateWithLifecycle()
    val hideGoal: Boolean by viewModel.hideGoal.collectAsStateWithLifecycle()
    val expandTasks by viewModel.expandTasks.collectAsStateWithLifecycle()
    val enableAutoLogin by viewModel.enableAutoLogin.collectAsStateWithLifecycle()
    val enableTaskDescription by viewModel.enableTaskDescription.collectAsStateWithLifecycle()
    val enablePermissionRequest by viewModel.enablePermissionRequest.collectAsStateWithLifecycle()

    /* 支持的主题选择和当前选择的主题（下标） */
    val themeChoices: List<DarkMode> = listOf(DarkMode.FOLLOW_SYSTEM, DarkMode.LIGHT, DarkMode.DARK)
    val selected = themeChoices.indexOf(darkMode)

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
                checked = enableDynamicColor,
                updateSwitchState = {
                    viewModel.setValue(
                        SettingsRepository.KEY_DYNAMIC_COLOR,
                        !enableDynamicColor,
                        context.applicationContext
                    )
                },
                enabled = true
            )
            HorizontalDivider(Modifier.padding(horizontal = 6.dp).fillMaxWidth())
            MultiChoiceRow(
                icon = Icons.Default.LightMode,
                title = "深色模式",
                choices = themeChoices.map { DarkMode.getKey(it) },
                selected = selected,
                updateSelected = { viewModel.setDarkMode(context.applicationContext, themeChoices[it]) }
            )
            HorizontalDivider(Modifier.padding(horizontal = 6.dp).fillMaxWidth())
            SwitchRow(
                icon = Icons.Default.DarkMode,
                title = "OLED模式",
                description = "在深色模式下使用纯黑背景",
                checked = amoledMode,
                updateSwitchState = {
                    viewModel.setValue(
                        SettingsRepository.KEY_AMOLED_MODE,
                        !amoledMode,
                        context.applicationContext
                    )
                },
                enabled = true
            )
        }
        Text(
            modifier = Modifier.padding(horizontal = 16.dp),
            text = "专注",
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
                icon = Icons.Default.VisibilityOff,
                title = "隐藏目标",
                description = "不再显示目标",
                checked = hideGoal,
                updateSwitchState = {
                    viewModel.setValue(
                        SettingsRepository.KEY_HIDE_GOAL_IN_FOCUS,
                        !hideGoal,
                        context.applicationContext
                    )
                },
                enabled = true
            )
            HorizontalDivider(Modifier.padding(horizontal = 6.dp).fillMaxWidth())
            SwitchRow(
                icon = Icons.Default.Details,
                title = "自动展开置顶任务",
                description = "如果有置顶任务的话",
                checked = expandTasks,
                updateSwitchState = {
                    viewModel.setValue(
                        SettingsRepository.KEY_EXPAND_TASKS_IN_FOCUS,
                        !expandTasks,
                        context.applicationContext
                    )
                },
                enabled = true
            )

        }
        /*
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
                description = "启动App时以当前账号自动登录",
                checked = enableAutoLogin,
                updateSwitchState = { viewModel.updateAutoLogin() },
                enabled = false
            )
            HorizontalDivider(Modifier.padding(horizontal = 6.dp).fillMaxWidth())
            SwitchRow(
                icon = Icons.AutoMirrored.Outlined.MenuBook,
                title = "显示任务描述",
                description = "在任务列表中显示描述信息",
                checked = enableTaskDescription,
                updateSwitchState = { viewModel.updateTaskDescription() },
                enabled = false
            )
            HorizontalDivider(Modifier.padding(horizontal = 6.dp).fillMaxWidth())
            SwitchRow(
                icon = Icons.Outlined.Lock,
                title = "权限请求弹窗",
                description = "打开App时的权限请求弹窗",
                checked = enablePermissionRequest,
                updateSwitchState = { viewModel.updatePermissionRequest() },
                enabled = false
            )
        }
        */
    }

}

@Composable
fun SwitchRow(
    icon: ImageVector,
    title: String,
    description: String,
    checked: Boolean,
    updateSwitchState: () -> Unit,
    enabled: Boolean,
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
            onCheckedChange = { updateSwitchState() },
            enabled = enabled,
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

            val iconRotation by animateFloatAsState(
                targetValue = if (expanded) 90f else 0f,
                label = "icon_rotation"
            )

            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = if (expanded) "已展开" else "已关闭",
                tint = if (expanded) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                modifier = Modifier.rotate(iconRotation)
            )
            Spacer(Modifier.width(20.dp))
        }
    }
}
