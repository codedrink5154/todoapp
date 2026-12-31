package io.github.codedrink5154.todoapp.ui.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Shapes
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.codedrink5154.todoapp.data.local.DatabaseProvider
import io.github.codedrink5154.todoapp.data.local.entity.UserEntity
import io.github.codedrink5154.todoapp.data.repository.SettingsRepository
import io.github.codedrink5154.todoapp.data.repository.TaskRepository
import io.github.codedrink5154.todoapp.ui.components.ExpandContainer
import io.github.codedrink5154.todoapp.ui.components.MediumTodoRow
import io.github.codedrink5154.todoapp.ui.components.SearchField
import io.github.codedrink5154.todoapp.ui.components.SortTypeSelectButton
import io.github.codedrink5154.todoapp.utils.SortType
import io.github.codedrink5154.todoapp.utils.combineUtcDateAndLocalTime
import io.github.codedrink5154.todoapp.utils.instantToDateTime
import io.github.codedrink5154.todoapp.utils.longToInstant
import io.github.codedrink5154.todoapp.utils.sortTasks
import io.github.codedrink5154.todoapp.utils.toStringZHCNWithComparison
import io.github.codedrink5154.todoapp.viewmodel.AppViewModel
import io.github.codedrink5154.todoapp.viewmodel.Page
import io.github.codedrink5154.todoapp.viewmodel.SettingVMFactory
import io.github.codedrink5154.todoapp.viewmodel.TodoViewModel
import io.github.codedrink5154.todoapp.viewmodel.ViewModelFactory
import kotlinx.coroutines.delay
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun TodoListScreen(
    innerPadding: PaddingValues,
    appViewModel: AppViewModel,
) {
    val context = LocalContext.current
    val database = DatabaseProvider.getDatabase(context)
    val repository = TaskRepository(taskDao = database.taskDao())
    val settingRepo = SettingsRepository(context.applicationContext)
    val factory = SettingVMFactory(repository, settingRepo)
    val todoViewModel: TodoViewModel = viewModel(factory = factory)
    val currentUser: UserEntity? = appViewModel.currentUser.collectAsStateWithLifecycle().value

    LaunchedEffect(currentUser) {
        todoViewModel.updateCurrentUserId(currentUser?.id ?: 0)
    }

    /* 任务列表 */
    val todoList by todoViewModel.todoList.collectAsStateWithLifecycle()
    /* 是否正在添加任务 */
    val isEditorOpen by todoViewModel.isEditorOpen.collectAsStateWithLifecycle()
    /* 是否正在编辑任务 */
    val isEditing by todoViewModel.isEditing.collectAsStateWithLifecycle()

    /* 用户选择的排序模式 */
    val sortTypeStr by todoViewModel.sortType.collectAsStateWithLifecycle()
    val sortType = SortType.entries.firstOrNull { it.key == sortTypeStr } ?: SortType.CREATE

    /* 订阅任务选择有关值 */
    val selectedTasks by todoViewModel.selectedTasks.collectAsStateWithLifecycle()
    val visualMode by todoViewModel.visualMode.collectAsStateWithLifecycle()

    /* 添加任务时只需要标题 */
    val draftTitle by todoViewModel.title.collectAsStateWithLifecycle()

    var searchQuery by rememberSaveable { mutableStateOf("") }
    var isSearchExpanded by rememberSaveable { mutableStateOf(false) }

    /* 派生状态，不需要单独保存 */
    // 只有当todoList或searchQuery更新时才更新
    val filteredTodoList = remember(todoList, searchQuery) {
        val query = searchQuery.trim()
        todoList.filter {
            !it.done && (query.isBlank() || (it.title + (it.category ?: "") + (it.description)).contains(
                query,
                ignoreCase = true
            ))
        }
    }

    /* 已经完成的任务 */
    val doneTask = remember(todoList) {
        todoList.filter {
            it.done
        }
    }

    /* 未完成任务数量 */
    val taskCount = todoList.count { !it.done }

    /* 标题字符串 */
    val titleText = if (visualMode) {
        if (selectedTasks.isNotEmpty())
            "已选择${selectedTasks.count()}个任务"
        else
            "选择任务"

    } else
        "待办事项".plus(
            if (taskCount != 0)
                "(${taskCount})"
            else
                ""
        )

    /* 标题颜色 */
    val titleColor = when (visualMode) {
        true -> MaterialTheme.colorScheme.secondary
        else -> MaterialTheme.colorScheme.primary
    }

    /* 列表状态 */
    val listState = rememberLazyListState()

    val shouldListToTop by todoViewModel.shouldListToTop.collectAsStateWithLifecycle()

    LaunchedEffect(shouldListToTop) {

        if (shouldListToTop) {
            try {
                delay(100.milliseconds)
                listState.animateScrollToItem(0)
            } finally {
                todoViewModel.updateFlag(false)
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = titleText,
                    style = MaterialTheme.typography.titleLarge,
                    color = titleColor,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(start = 16.dp).animateContentSize()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End,
                ) {
                    // 排序选择按钮
                    SortTypeSelectButton(sortType) {
                        todoViewModel.switchSortMode(it, context.applicationContext)
                    }
                    // 多选按钮
                    IconButton(
                        onClick = { todoViewModel.switchVisualMode() },
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = if (visualMode) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.background
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Checklist,
                            contentDescription = "",
                            tint = if (visualMode) MaterialTheme.colorScheme.primary else
                                MaterialTheme.colorScheme.secondary,
                        )
                    }
                    // 搜索框
                    SearchField(
                        searchQuery = searchQuery,
                        isSearchExpanded = isSearchExpanded,
                        updateSearchQuery = { searchQuery = it },
                        updateIsSearchExpanded = { isSearchExpanded = it },
                        animationDuration = 300,
                    )
                }
                Spacer(Modifier.width(6.dp))
            }
            Spacer(Modifier.height(10.dp))

            if (filteredTodoList.isEmpty()) {
                EmptyTodoState(
                    filterMode = isSearchExpanded,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                )
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(
                        start = 8.dp,
                        end = 8.dp,
                        top = 4.dp,
                        bottom = 8.dp,
                    ),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(items = filteredTodoList.sortTasks(sortType), key = { it.id }) { task ->
                        val selected = selectedTasks.contains(task.id)
                        MediumTodoRow(
                            context = context,
                            modifier = Modifier.animateItem(
                                fadeInSpec = spring(),
                                fadeOutSpec = spring(),
                                placementSpec = spring(),
                            ),
                            task = task,
                            onToggle = {
                                if (!visualMode)
                                    todoViewModel.toggleDone(context, task.id)
                            },
                            onSingleClick = {
                                if (visualMode)
                                    todoViewModel.selectOrUnselectTask(task.id)
                                else todoViewModel.editTask(task.id)
                            },
                            onLongClick = { if (!visualMode) todoViewModel.togglePinTask(task.id) },
                            selected = selected,
                            pinned = task.pinned,
                        )
                    }
                }
            }

            /* 折叠已经完成的任务 */
            AnimatedVisibility(
                visible = doneTask.isNotEmpty(),
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                ExpandContainer(
                    modifier = Modifier.padding(horizontal = 80.dp),
                    icon = Icons.Default.CheckCircle,
                    iconRotate = 0f,
                    title = "已完成的任务",
                    initialState = false,
                    alignment = Alignment.Start
                ) {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 270.dp),
                        contentPadding = PaddingValues(
                            start = 8.dp,
                            end = 8.dp,
                            top = 4.dp,
                            bottom = 8.dp,
                        ),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(items = doneTask.sortTasks(SortType.DEADLINE), key = { it.id }) { task ->
                            val selected = selectedTasks.contains(task.id)
                            MediumTodoRow(
                                context = context,
                                modifier = Modifier.animateItem(
                                    fadeInSpec = spring(),
                                    fadeOutSpec = spring(),
                                    placementSpec = spring(),
                                ),
                                task = task,
                                onToggle = {
                                    if (!visualMode)
                                        todoViewModel.toggleDone(context, task.id)
                                },
                                onSingleClick = {
                                    if (visualMode)
                                        todoViewModel.selectOrUnselectTask(task.id)
                                    else todoViewModel.editTask(task.id)
                                },
                                onLongClick = { if (!visualMode) todoViewModel.togglePinTask(task.id) },
                                selected = selected,
                                pinned = task.pinned,
                            )
                        }
                    }
                }
            }
        }

        // FAB使用的颜色

        val fabContainerColor by animateColorAsState(
            targetValue = when {
                visualMode -> when {
                    selectedTasks.isNotEmpty() -> MaterialTheme.colorScheme.errorContainer
                    else -> MaterialTheme.colorScheme.surfaceContainer
                }

                else -> MaterialTheme.colorScheme.primary
            },
            label = "fab_container_color"
        )

        val fabContentColor by animateColorAsState(
            targetValue = when {
                visualMode -> when {
                    selectedTasks.isNotEmpty() -> MaterialTheme.colorScheme.onErrorContainer
                    else -> MaterialTheme.colorScheme.onSurface
                }

                else -> MaterialTheme.colorScheme.onPrimary
            },
            label = "fab_content_color"
        )

        // FAB
        FloatingActionButton(
            onClick = {
                if (visualMode) todoViewModel.deleteSelectedTasks(context) else todoViewModel.addTask()
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp),
            containerColor = fabContainerColor,
            contentColor = fabContentColor
        ) {
            if (visualMode) {
                Icon(
                    imageVector = Icons.Default.DeleteForever,
                    contentDescription = "删除所有已选择的任务",
                )
            } else {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "添加任务",
                )
            }
        }
    }
    // FAB End

    if (isEditing) {
        EditTaskSheet(todoViewModel)
    }

    if (isEditorOpen) {
        AddTodoSheet(
            title = draftTitle,
            onTitleChange = todoViewModel::updateTitle,
            onDismiss = todoViewModel::addTaskDone,
            onSend = { todoViewModel.addNewTask(context) },
        )
    }
}

@Composable
private fun EmptyTodoState(filterMode: Boolean, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            imageVector = if (filterMode) Icons.Filled.Close else Icons.Default.CheckCircle,
            contentDescription = null,
            modifier = Modifier.size(56.dp),
            // tint可以给图标着色,这里通过alpha来设置透明度
            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = if (filterMode) "没有符合条件的任务" else "还没有任务",
            style = MaterialTheme.typography.titleMedium,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = if (filterMode) listOf(
                "（无奈）",
                "你可能记错了吧",
                "没找到",
                "😮‍💨"
            ).random() else "点击按钮添加任务",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddTodoSheet(
    title: String,
    onTitleChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onSend: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val focusRequester = remember { FocusRequester() }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        dragHandle = null,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(
                    WindowInsets.systemBars
                        .only(WindowInsetsSides.Bottom)
                        .union(WindowInsets.ime)
                )
                .padding(
                    start = 16.dp,
                    end = 16.dp,
                    top = 12.dp,
                    bottom = 8.dp,
                ),
        ) {
            TextField(
                value = title,
                onValueChange = onTitleChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester),
                placeholder = { Text("你想做什么？") },
                // 类似的，也有leadingIcon
                // leadingIcon = {}
                trailingIcon = {
                    IconButton(
                        onClick = onSend,
                        enabled = title.isNotBlank(),
                        colors = IconButtonDefaults.iconButtonColors(
                            contentColor = MaterialTheme.colorScheme.primary,
                            disabledContentColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
                        ),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "创建任务",
                        )
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(20.dp),
                // 定制化颜色
                colors = TextFieldDefaults.colors(
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                ),
            )
        }
    }

    /* 首次打开AddTodoSheet时自动聚焦 */
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }
}

/* 底部面板 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditTaskSheet(
    viewModel: TodoViewModel,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val page by viewModel.page.collectAsStateWithLifecycle()
    val context = LocalContext.current

    ModalBottomSheet(
        onDismissRequest = {
            viewModel.closeEditor(context)
        },
        sheetState = sheetState,
        shape = if (page == Page.DATE) {
            RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
        } else {
            MaterialTheme.shapes.extraLarge
        },
        dragHandle = null,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
    ) {
        when (page) {
            Page.OVERVIEW -> ShowTaskOverview(viewModel)
            Page.DATE -> ShowDatePicker(
                onValueChange = viewModel::updateDeadline,
                viewModel
            )

            Page.TIME -> ShowTimePicker(
                viewModel::updateDeadline,
                viewModel
            )

            Page.REMIND_SET -> ShowRemindSet(viewModel) { viewModel.switchPage(Page.OVERVIEW) }
        }
    }
}

@Composable
fun EditTextRow(
    label: String,
    value: String,
    maxLines: Int,
    onChange: (String) -> Unit,
) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(Modifier.height(2.dp))
        TextField(
            value = value,
            onValueChange = { value -> onChange(value) },
            modifier = Modifier
                .fillMaxWidth(),
            maxLines = maxLines,
            shape = RoundedCornerShape(20.dp),
            // 定制化颜色
            colors = TextFieldDefaults.colors(
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            ),
        )
    }
}

@Composable
fun EditTimeRow(label: String, value: Any?, enabled: Boolean, onEdit: () -> Unit) {
    /* 显示的时间 */
    val time: String = when (value) {
        null -> "无时间"
        is Int -> when (value) {
            0 -> "截止时提醒"
            60 -> "1 小时前"
            120 -> "2 小时前"
            else -> "$value 分钟前"
        }

        is Long -> (longToInstant(value).instantToDateTime()).toStringZHCNWithComparison()
        else -> "没见过的情况，似乎出现错误啦~"
    }

    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = time,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.secondary,
            )
            TextButton(
                onClick = onEdit,
                enabled = enabled
            ) {
                Icon(Icons.Default.Edit, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("编辑")
            }
        }
    }
}

@Composable
fun ShowTaskOverview(viewModel: TodoViewModel) {
    val title by viewModel.title.collectAsStateWithLifecycle()
    val description by viewModel.description.collectAsStateWithLifecycle()
    val category by viewModel.category.collectAsStateWithLifecycle()
    val deadline by viewModel.deadline.collectAsStateWithLifecycle()
    val remind by viewModel.remind.collectAsStateWithLifecycle()

    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = 16.dp,
                end = 16.dp,
                top = 12.dp,
                bottom = 12.dp,
            )
    ) {
        EditTextRow("标题", title, 1, viewModel::updateTitle)
        EditTextRow("描述", description, 7, viewModel::updateDescription)
        EditTextRow("分类", category ?: "", 1, viewModel::updateCategory)
        EditTimeRow("截止时间", deadline, true) { viewModel.switchPage(Page.DATE) }
        EditTimeRow("提醒时间", remind, deadline != null) { viewModel.switchPage(Page.REMIND_SET) }
        Spacer(Modifier.height(20.dp))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShowDatePicker(onValueChange: (Long?) -> Unit, viewModel: TodoViewModel) {
    val deadlineMillis = viewModel.deadline.collectAsStateWithLifecycle().value
    val deadlineInstant: Instant
    val deadlineLocalTime: LocalTime
    if (deadlineMillis != null) {
        deadlineInstant = Instant.ofEpochMilli(deadlineMillis)
        deadlineLocalTime = deadlineInstant.atZone(ZoneId.systemDefault()).toLocalTime().withSecond(0).withNano(0)
    } else {
        deadlineInstant = Instant.now()
        deadlineLocalTime =
            deadlineInstant.atZone(ZoneId.systemDefault()).toLocalTime().withHour(23).withMinute(59).withSecond(0)
                .withNano(0)
    }
    val datePickerState = rememberDatePickerState(
        initialSelectedDate = deadlineInstant.atZone(ZoneId.systemDefault()).toLocalDate()
    )
    val timeStr: String = deadlineLocalTime.format(DateTimeFormatter.ofPattern("HH:mm"))

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(
                WindowInsets.systemBars
                    .only(WindowInsetsSides.Bottom)
                    .union(WindowInsets.ime)
            )
            .padding(
                start = 16.dp,
                end = 16.dp,
                top = 12.dp,
                bottom = 12.dp,
            ),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
        ) {
            DatePicker(
                state = datePickerState,
                modifier = Modifier.fillMaxWidth(),
                colors = DatePickerDefaults.colors(
                    selectedDayContainerColor = MaterialTheme.colorScheme.primary,
                    selectedDayContentColor = MaterialTheme.colorScheme.onPrimary,
                    todayContentColor = MaterialTheme.colorScheme.primary,
                    todayDateBorderColor = MaterialTheme.colorScheme.primary,
                ),
            )
        }
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    onValueChange(
                        combineUtcDateAndLocalTime(datePickerState.selectedDateMillis, deadlineLocalTime)
                    )
                    viewModel.switchPage(Page.TIME)
                },
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        Icons.Default.Alarm,
                        contentDescription = "代表时间的图标",
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = timeStr,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                Icon(
                    Icons.Default.Edit,
                    contentDescription = "编辑具体时间",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        /* 返回栏 */
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.End,
        ) {
            TextButton(onClick = {
                viewModel.updateDeadline(null)
                viewModel.switchPage(Page.OVERVIEW)
            }) {
                Icon(Icons.Default.Clear, "")
                Spacer(Modifier.width(8.dp))
                Text("清除")
            }
            TextButton(onClick = {
                onValueChange(
                    combineUtcDateAndLocalTime(datePickerState.selectedDateMillis, deadlineLocalTime)
                )
                viewModel.switchPage(Page.OVERVIEW)
            }) {
                Icon(Icons.Default.CheckCircle, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("完成")
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShowTimePicker(onValueChange: (Long?) -> Unit, viewModel: TodoViewModel) {
    val timeMillis = viewModel.deadline.collectAsStateWithLifecycle().value
    val instant = if (timeMillis != null) Instant.ofEpochMilli(timeMillis) else Instant.now()
    val localDateTime = instant.atZone(ZoneId.systemDefault())
    val timePickerState = rememberTimePickerState(
        initialHour = localDateTime.hour,
        initialMinute = localDateTime.minute,
        is24Hour = true,
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(
                WindowInsets.systemBars
                    .only(WindowInsetsSides.Bottom)
                    .union(WindowInsets.ime)
            )
            .padding(
                start = 16.dp,
                end = 16.dp,
                top = 12.dp,
                bottom = 12.dp,
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        TimePicker(timePickerState)
        BackBar {
            val newValue = localDateTime
                .withHour(timePickerState.hour)
                .withMinute(timePickerState.minute)
                .withSecond(0)
                .withNano(0)
                .toInstant()
                .toEpochMilli()
            onValueChange(newValue)
            viewModel.switchPage(Page.OVERVIEW)
        }
    }
}

@Composable
fun ShowRemindSet(viewModel: TodoViewModel, goBack: () -> Unit) {

    @Composable
    fun TimeSetRow(timeBefore: Int?) {
        /* 订阅todoview中保存的值 */
        val remindBefore by viewModel.remind.collectAsStateWithLifecycle()
        /* 是否高亮本行,表示被选中 */
        val highlight = timeBefore == remindBefore

        /* 决定显示的文本 */
        val text = when (timeBefore) {
            null -> "不提醒"
            0 -> "截止时提醒"
            else -> if (timeBefore % 60 == 0) "${timeBefore / 60} 小时前" else "$timeBefore 分钟前"

        }

        Surface(
            modifier = Modifier.height(50.dp).padding(horizontal = 10.dp).fillMaxWidth()
                .clickable { viewModel.updateRemind(timeBefore) },
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surface,
            border = if (highlight) BorderStroke(1.dp, MaterialTheme.colorScheme.primary) else null
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    if (timeBefore == null) Icons.Default.NotificationsOff else Icons.Default.NotificationsActive,
                    "用作时间的图标",
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
    // 函数定义结束

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(
                WindowInsets.systemBars
                    .only(WindowInsetsSides.Bottom)
                    .union(WindowInsets.ime)
            )
            .padding(
                start = 16.dp,
                end = 16.dp,
                top = 12.dp,
                bottom = 12.dp,
            ),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        /* 页面的主题内容: 可以选择的提醒时间 */
        TimeSetRow(null) // 不提醒
        TimeSetRow(0) // 在截止时间提醒
        TimeSetRow(5)
        TimeSetRow(30)
        TimeSetRow(60)
        TimeSetRow(120)
        BackBar(goBack)
    }
}

@Composable
fun BackBar(goBack: () -> Unit) {
    /* 返回栏 */
    Row(
        modifier = Modifier.fillMaxWidth().clickable { goBack() },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.End,
    ) {
        TextButton(onClick = goBack) {
            Icon(Icons.Default.CheckCircle, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("完成")
        }
    }
    Spacer(Modifier.height(16.dp))
}
