package io.github.codedrink5154.todoapp.ui.screen

import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.staggeredgrid.LazyHorizontalStaggeredGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Start
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.ToggleOn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.ProgressIndicatorDefaults
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ExperimentalComposeApi
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.isTraceInProgress
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.codedrink5154.todoapp.data.local.DatabaseProvider
import io.github.codedrink5154.todoapp.data.local.entity.TaskEntity
import io.github.codedrink5154.todoapp.data.repository.TaskRepository
import io.github.codedrink5154.todoapp.ui.components.ExpandContainer
import io.github.codedrink5154.todoapp.ui.components.SmallLabel
import io.github.codedrink5154.todoapp.ui.components.SmallTodoRow
import io.github.codedrink5154.todoapp.utils.keepScreenOn
import io.github.codedrink5154.todoapp.viewmodel.FocusViewModel
import io.github.codedrink5154.todoapp.viewmodel.TimerStatus
import io.github.codedrink5154.todoapp.viewmodel.ViewModelFactory

@ExperimentalMaterial3Api
@Composable
fun FocusScreen(innerPadding: PaddingValues, userId: Int) {

    // 创建ViewModel
    val context = LocalContext.current
    val database = DatabaseProvider.getDatabase(context)
    val repository = TaskRepository(taskDao = database.taskDao())
    val factory = ViewModelFactory(repository)
    val viewModel: FocusViewModel = viewModel(factory = factory)

    // 创建ApplicationContext给计时器使用
    val appContext = context.applicationContext

    // 更新viewModel状态
    LaunchedEffect(userId) {
        viewModel.refreshUserId(userId)
    }

    // 收集状态流
    var focusTimeState = viewModel.focusTimerState.collectAsStateWithLifecycle().value
    val isTicking = focusTimeState.status
    val isWorking = focusTimeState.isWorking
    val selectedMode by viewModel.selectedMode.collectAsStateWithLifecycle()
    val modes = viewModel.modes
    val targetTime by viewModel.targetTime.collectAsStateWithLifecycle()
    val countdownTime by viewModel.countdownTime.collectAsStateWithLifecycle()
    val countdownTimeEditing by viewModel.countdownTimeEditing.collectAsStateWithLifecycle()
    val todoList by viewModel.todoList.collectAsStateWithLifecycle()
    val focusGoal by viewModel.focusGoal.collectAsStateWithLifecycle()
    val effectiveGoal = focusGoal.trim()

    /* 设置时分秒 */
    var hours: Long = 0
    var minutes = focusTimeState.remainingTime / 60_000
    if (minutes >= 60) {
        hours = minutes / 60
        minutes %= 60
    }
    val seconds = (focusTimeState.remainingTime % 60_000) / 1000

    /* 格式化需要显示的字符串 */
    var remainTimeStr =
        if (hours > 0) "%02d:%02d:%02d".format(hours, minutes, seconds) else "%02d:%02d".format(minutes, seconds)


    /* 是否显示倒计时编辑器 */
    if (countdownTimeEditing) CountdownTimeEditDialog(
        initialValue = countdownTime,
        onConfirm = { viewModel.applyCountdownTime(it) },
        onDismissRequest = { viewModel.closeEditor() },
    )

    /* 格言列表 */
    val says: List<String> = listOf(
        "You love life? Then do not squander time, for that’s the stuff life is made of.",
        "Procrastination is the thief of time.",
        "时间就像海绵里的水，只要愿挤，总还是有的。",
        "抛弃时间的人，时间也抛弃他。",
        "逝者如斯夫，不舍昼夜。",
        "在所有的批评家中，最伟大、最正确、最天才的是时间。"
    )

    /* 选中的格言 */
    var choosen by rememberSaveable { mutableStateOf("") }
    LaunchedEffect(isTicking) {
        choosen = says.random()
    }

    /* 保持屏幕常亮 */
    keepScreenOn()

    @Composable
    fun TimeControlButtonRow() {
        val controlIcon = if (isTicking == TimerStatus.RUNNING) Icons.Default.Pause else Icons.Default.PlayArrow
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            /* 设置按钮 */
            IconButton(
                onClick = { viewModel.openEditor() },
                enabled = selectedMode == 1 && isTicking == TimerStatus.STOP,
            ) {
                Icon(Icons.Default.Settings, "用于设置倒计时时长")
            }
            /* 终止专注按钮 */
            IconButton(
                onClick = { viewModel.stopFocusTimer() },
                modifier = Modifier.size(48.dp)
            ) {
                Icon(Icons.Default.Stop, "")
            }
            /* 开始与暂停按钮 */
            IconButton(
                onClick = {
                    when (isTicking) {
                        TimerStatus.STOP -> viewModel.startFocusTimer(appContext)
                        TimerStatus.PAUSE -> {
                            viewModel.resumeFocusTimer(appContext)
                        }

                        TimerStatus.RUNNING -> viewModel.pauseFocusTimer()
                    }
                },
                modifier = Modifier.size(48.dp)
            ) {
                Icon(controlIcon, "")
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .padding(horizontal = 28.dp)
            .padding(innerPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        /* 计时器 */
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            val indicate = when (selectedMode) {
                0 -> if (isWorking) "工作" else "休息"
                1 -> "工作"
                else -> "剩余"
            }

            /* 工作/休息 状态 */
            Text(
                text = indicate,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.secondary,
            )

            /* 专注目标 */
            AnimatedVisibility(
                visible = effectiveGoal.isNotEmpty(),
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Spacer(Modifier.height(6.dp))
                SmallLabel(
                    title = "#$effectiveGoal",
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                )
            }

            /* 剩余时间 */
            Text(
                text = remainTimeStr,
                color = MaterialTheme.colorScheme.primary,
                fontSize = 48.sp
            )
            /* 目标时间 */
            Text(
                text = "目标: $targetTime min",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.secondary,
            )
            Spacer(Modifier.height(15.dp))
            /* 计时器控制 */
            TimeControlButtonRow()
            /* 进度条 */
            LinearProgressIndicatorSample(viewModel)
        }

        /* 随机格言展示 */
        Text(
            modifier = Modifier.padding(vertical = 4.dp).animateContentSize(),
            text = choosen,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.secondary,
            textAlign = TextAlign.Center
        )
        /* 专注目标 */
        ExpandContainer(
            modifier = Modifier,
            icon = Icons.Default.Flag,
            iconRotate = 0f,
            title = "设置目标",
            alignment = Alignment.Start
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp)
            ) {
                TextField(
                    value = focusGoal,
                    onValueChange = viewModel::updateFocusGoal,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text(
                            text = "你的目标是？",
                            color = MaterialTheme.colorScheme.secondary,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    },
                    singleLine = true,
                    shape = MaterialTheme.shapes.large,
                    colors = TextFieldDefaults.colors(
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                    ),
                )
            }
        }

        /* 模式选择 */
        ExpandContainer(
            modifier = Modifier,
            icon = Icons.Default.ToggleOn,
            iconRotate = 0f,
            title = "切换模式",
            alignment = Alignment.CenterHorizontally
        ) {
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier.width(180.dp),
            ) {
                modes.forEachIndexed { index, label ->
                    SegmentedButton(
                        shape = SegmentedButtonDefaults.itemShape(
                            index = index,
                            count = modes.size
                        ),
                        label = { Text(label) },
                        selected = index == selectedMode,
                        onClick = { viewModel.updateMode(index) },
                        enabled = isTicking == TimerStatus.STOP
                    )
                }
            }
        }

        /* 置顶任务列表 */
        TaskListColumn(
            todoList = todoList,
            context = context,
            onToggle = { id -> viewModel.toggleDone(context, id) },
        )
    }
}

/** 进度条 **/
@ExperimentalMaterial3Api
@Composable
fun LinearProgressIndicatorSample(viewModel: FocusViewModel) {
    var state = viewModel.focusTimerState.collectAsStateWithLifecycle().value
    var remainingTime = state.remainingTime
    var totalTitme = if (state.totalDuration != 0L) state.totalDuration else 1
    val animatedProgress by animateFloatAsState(
        (1 - remainingTime / totalTitme.toFloat()),
        animationSpec = ProgressIndicatorDefaults.ProgressAnimationSpec,
    )

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        LinearProgressIndicator(progress = { animatedProgress })
    }
}

/* 用于设置倒计时时间的对话框 */
@Composable
fun CountdownTimeEditDialog(
    initialValue: Int,
    onConfirm: (Int) -> Unit,
    onDismissRequest: () -> Unit,
) {
    var text by rememberSaveable { mutableStateOf(initialValue.toString()) }

    val minutes = text.toIntOrNull()
    val error = when {
        text.isBlank() -> "请输入分钟数"
        minutes == null -> "请输入有效数字"
        minutes < FocusViewModel.MIN_COUNTDOWN_MINUTES ->
            "不能少于 ${FocusViewModel.MIN_COUNTDOWN_MINUTES} 分钟"

        minutes > FocusViewModel.MAX_COUNTDOWN_MINUTES ->
            "不能超过 ${FocusViewModel.MAX_COUNTDOWN_MINUTES} 分钟"

        else -> null
    }
    Dialog(
        onDismissRequest = onDismissRequest
    ) {
        Card(
            modifier = Modifier.wrapContentSize(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            )
        ) {
            Column(
                modifier = Modifier.padding(top = 8.dp, bottom = 12.dp, start = 16.dp, end = 16.dp).wrapContentSize(),
            ) {
                Text(
                    text = "设定倒计时时长",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "单位：分钟",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary,
                )
                Spacer(Modifier.height(12.dp))
                TextField(
                    value = text,
                    onValueChange = { input ->
                        text = input.filter { it.isDigit() }
                    },
                    isError = error != null,
                    supportingText = {
                        if (error != null) {
                            Text(error)
                        }
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                    ),
                    singleLine = true,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TextButton(
                        onClick = {
                            text = FocusViewModel.DEFAULT_COUNTDOWN_MINUTES.toString()
                        },
                    ) {
                        Text("重置为默认值")
                    }

                    Spacer(Modifier.weight(1f))

                    TextButton(onClick = onDismissRequest) {
                        Text("取消")
                    }
                    TextButton(
                        onClick = { minutes?.let(onConfirm) },
                        enabled = minutes != null && error == null,
                    ) {
                        Text("确定")
                    }
                }
            }
        }
    }
}

@Composable
fun TaskListColumn(
    todoList: List<TaskEntity>,
    context: Context,
    onToggle: (Int) -> Unit,
) {
    if (todoList.isNotEmpty())
        ExpandContainer(
            modifier = Modifier,
            icon = Icons.Default.PushPin,
            iconRotate = 45f,
            title = "置顶任务",
            alignment = Alignment.Start
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxWidth().heightIn(max = 180.dp),
                verticalArrangement = Arrangement.Bottom,
            ) {
                items(items = todoList, key = { it.id }) { task ->
                    SmallTodoRow(
                        modifier = Modifier.animateItem(
                            fadeInSpec = spring(),
                            fadeOutSpec = spring(),
                            placementSpec = spring(),
                        ),
                        context = context,
                        task = task,
                        onToggle = onToggle
                    )
                }
            }
        }
}
