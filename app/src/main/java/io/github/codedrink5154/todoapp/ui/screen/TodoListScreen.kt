package io.github.codedrink5154.todoapp.ui.screen

import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Pin
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.DeleteForever
import androidx.compose.material.icons.outlined.RadioButtonChecked
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.SelectAll
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.codedrink5154.todoapp.data.local.DatabaseProvider
import io.github.codedrink5154.todoapp.data.local.entity.TaskEntity
import io.github.codedrink5154.todoapp.data.local.entity.UserEntity
import io.github.codedrink5154.todoapp.data.repository.TaskRepository
import io.github.codedrink5154.todoapp.ui.components.ExpandContainer
import io.github.codedrink5154.todoapp.ui.components.SearchFiled
import io.github.codedrink5154.todoapp.ui.components.SmallLabel
import io.github.codedrink5154.todoapp.utils.combineUtcDateAndLocalTime
import io.github.codedrink5154.todoapp.utils.instantToDateTime
import io.github.codedrink5154.todoapp.utils.longToInstant
import io.github.codedrink5154.todoapp.utils.toStringZHCN
import io.github.codedrink5154.todoapp.utils.toStringZHCNWithComparison
import io.github.codedrink5154.todoapp.viewmodel.AppViewModel
import io.github.codedrink5154.todoapp.viewmodel.Page
import io.github.codedrink5154.todoapp.viewmodel.TodoViewModel
import io.github.codedrink5154.todoapp.viewmodel.ViewModelFactory
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

@Composable
@ExperimentalMaterial3Api
fun TodoListScreen(
    innerPadding: PaddingValues,
    appViewModel: AppViewModel,
) {
    val context = LocalContext.current
    val database = DatabaseProvider.getDatabase(context)
    val repository = TaskRepository(taskDao = database.taskDao())
    val factory = ViewModelFactory(repository)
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

    val taskCount = todoList.count { !it.done }

    /* 标题字符串 */
    val titleText = when {
        visualMode -> when {
            selectedTasks.isNotEmpty() -> "已选择${selectedTasks.count()}个任务"
            else -> "选择任务"
        }

        else -> "待办事项".plus(if (taskCount != 0) "(${taskCount})" else "")
    }

    /* 标题颜色 */
    val titleColor = when {
        visualMode -> MaterialTheme.colorScheme.secondary
        else -> MaterialTheme.colorScheme.primary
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
                    modifier = Modifier.padding(horizontal = 16.dp).animateContentSize()
                )
                Spacer(Modifier.width(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End,
                ) {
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
                    SearchFiled(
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
                    items(items = filteredTodoList, key = { it.id }) { task ->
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
                            onLongClick = { todoViewModel.togglePinTask(task.id) },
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
                        items(items = doneTask, key = { it.id }) { task ->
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
                                onLongClick = { todoViewModel.togglePinTask(task.id) },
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
            onSend = todoViewModel::addNewTask,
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

@Composable
private fun MediumTodoRow(
    context: Context,
    task: TaskEntity,
    modifier: Modifier,
    onToggle: () -> Unit,
    onSingleClick: () -> Unit,
    onLongClick: () -> Unit,
    viewModel: TodoViewModel = viewModel(),
    selected: Boolean,
    pinned: Boolean,
) {
    // 设置截止时间字符串:文本
    val deadlineString = if (task.deadline != null) {
        Instant.ofEpochMilli(task.deadline).atZone(ZoneId.systemDefault()).toStringZHCNWithComparison()
    } else ""

    // 设置截止时间字符串:颜色
    val timeColor =
        if (selected) MaterialTheme.colorScheme.onTertiaryContainer else if (task.deadline != null && !task.done) {
            val deadlineDate = Instant.ofEpochMilli(task.deadline).atZone(ZoneId.systemDefault()).toLocalDate()
            val nowDate = LocalDate.now()
            if (deadlineDate.year == nowDate.year && deadlineDate.dayOfYear - nowDate.dayOfYear <= 3) MaterialTheme.colorScheme.onErrorContainer
            else MaterialTheme.colorScheme.onTertiaryContainer
        } else MaterialTheme.colorScheme.onTertiaryContainer

    /* 时间标签背景颜色 */
    val timeContainerColor = if (selected) MaterialTheme.colorScheme.tertiaryContainer
    else if (timeColor == MaterialTheme.colorScheme.onErrorContainer) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.tertiaryContainer

    val surfaceColor by animateColorAsState(
        targetValue = when {
            selected -> MaterialTheme.colorScheme.primaryContainer
            pinned -> MaterialTheme.colorScheme.surfaceContainerHigh
            else -> MaterialTheme.colorScheme.surfaceContainerLow
        }
    )

    Surface(
        modifier = modifier.fillMaxWidth().combinedClickable(
            onClick = onSingleClick,
            onClickLabel = "单次点击编辑任务",
            onLongClick = onLongClick,
            onLongClickLabel = "长按设置置顶"
        ),
        shape = MaterialTheme.shapes.large,
        color = surfaceColor,
        border = if (selected) BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        ) else null

    ) {
        Column(
            horizontalAlignment = Alignment.Start,
        ) {
            Row(
                modifier = Modifier
                    .wrapContentHeight()
                    .heightIn(min = 50.dp)
                    .fillMaxWidth()
                    .padding(start = 12.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Start,
                ) {
                    IconToggleButton(
                        checked = task.done,
                        onCheckedChange = { onToggle() },
                        modifier = Modifier.size(28.dp),
                    ) {
                        Icon(
                            imageVector = if (task.done) {
                                Icons.Outlined.CheckCircle
                            } else {
                                Icons.Outlined.RadioButtonUnchecked
                            },
                            contentDescription = if (task.done) "标记为未完成" else "标记为完成",
                            tint = if (task.done) {
                                MaterialTheme.colorScheme.onSurface
                            } else {
                                MaterialTheme.colorScheme.secondary
                            },
                            modifier = Modifier.size(23.dp),
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Column(
                        modifier = Modifier.fillMaxHeight(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.Start,
                    ) {
                        // 任务标题
                        Text(
                            text = task.title,
                            modifier = Modifier.animateContentSize(),
                            fontWeight = if (task.done)
                                FontWeight.Light else FontWeight.Medium,
                            style = MaterialTheme.typography.bodyLarge,
                            textDecoration = if (task.done) {
                                TextDecoration.LineThrough
                            } else {
                                TextDecoration.None
                            },
                            color = if (task.done) {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )

                        AnimatedVisibility(
                            visible = deadlineString.isNotBlank() || task.category != null,
                            enter = expandVertically(
                                expandFrom = Alignment.Top
                            ) + fadeIn(),
                            exit = shrinkVertically(
                                shrinkTowards = Alignment.Top
                            ) + fadeOut()
                        ) {
                            if (deadlineString.isNotBlank() || task.category != null) {
                                Spacer(Modifier.height(2.dp))
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    // 显示分类
                                    AnimatedVisibility(
                                        visible = !task.category.isNullOrBlank(),
                                        enter = expandHorizontally(expandFrom = Alignment.Start),
                                        exit = shrinkHorizontally(shrinkTowards = Alignment.Start)
                                    ) {
                                        SmallLabel(
                                            title = "#".plus(task.category),
                                            contentColor = if (selected) MaterialTheme.colorScheme.onTertiaryContainer else
                                                MaterialTheme.colorScheme.onPrimaryContainer,
                                            containerColor = if (selected) MaterialTheme.colorScheme.tertiaryContainer else
                                                MaterialTheme.colorScheme.primaryContainer,
                                        )
                                    }

                                    // 显示截止时间
                                    AnimatedVisibility(
                                        visible = deadlineString.isNotBlank(),
                                        enter = expandHorizontally(expandFrom = Alignment.Start),
                                        exit = shrinkHorizontally(shrinkTowards = Alignment.Start)
                                    ) {
                                        SmallLabel(
                                            title = deadlineString,
                                            contentColor = timeColor,
                                            containerColor = timeContainerColor,
                                        )
                                    }

                                    // 显示提醒时间
                                    AnimatedVisibility(
                                        visible = deadlineString.isNotBlank() && task.remind != null,
                                        enter = expandHorizontally(expandFrom = Alignment.Start),
                                        exit = shrinkHorizontally(shrinkTowards = Alignment.Start)
                                    ) {
                                        if (task.remind != null) {
                                            val text = when {
                                                task.remind == 0
                                                    -> "截止时提醒"

                                                task.remind % 60 == 0
                                                    -> (task.remind / 60).toString().plus("h")

                                                else -> task.remind.toString().plus("m")
                                            }

                                            SmallLabel(
                                                title = text,
                                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                Row(
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(end = 8.dp),
                ) {
                    AnimatedVisibility(
                        visible = !task.done && task.remind != null,
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        Icon(
                            imageVector = Icons.Default.Alarm,
                            contentDescription = "表示该任务会在未来提醒",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    AnimatedVisibility(
                        visible = task.pinned,
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        Icon(
                            imageVector = Icons.Default.PushPin,
                            contentDescription = "该任务被置顶了",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(start = 8.dp).size(20.dp)
                        )
                    }
                }
            }
            // 任务描述
            AnimatedVisibility(
                /// TODO: 在这里做一个开关，根据用户的设置来确定是否显示
                visible = !task.done && task.description.trim().isNotBlank() && !selected,
                enter = expandVertically(
                    expandFrom = Alignment.Top,
                    animationSpec = spring(),
                ) + fadeIn(spring()),
                exit = shrinkVertically(
                    shrinkTowards = Alignment.Top,
                    animationSpec = spring(),
                ) + fadeOut(spring())
            ) {
                HorizontalDivider(
                    Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                    color = MaterialTheme.colorScheme.outlineVariant
                )
                Text(
                    text = task.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 4,
                    modifier = Modifier.padding(horizontal = 19.dp, vertical = 10.dp).animateContentSize(),
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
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
            )

            Page.TIME -> ShowTimePicker(viewModel::updateDeadline)
            Page.REMIND_SET -> ShowRemindSet({ viewModel.switchPage(Page.OVERVIEW) })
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
fun EditTimeRow(label: String, value: Any?, onEdit: () -> Unit) {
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
            TextButton(onClick = onEdit) {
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
            )
    ) {
        EditTextRow("标题", title, 1, viewModel::updateTitle)
        EditTextRow("描述", description, 7, viewModel::updateDescription)
        EditTextRow("分类", category ?: "", 1, viewModel::updateCategory)
        EditTimeRow("截止时间", deadline) { viewModel.switchPage(Page.DATE) }
        EditTimeRow("提醒时间", remind) { viewModel.switchPage(Page.REMIND_SET) }
        Spacer(Modifier.height(20.dp))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShowDatePicker(onValueChange: (Long?) -> Unit, viewModel: TodoViewModel = viewModel()) {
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
fun ShowTimePicker(onValueChange: (Long?) -> Unit, viewModel: TodoViewModel = viewModel()) {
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
fun ShowRemindSet(goBack: () -> Unit, viewModel: TodoViewModel = viewModel()) {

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
            60 -> "1 小时前"
            120 -> "2 小时前"
            1440 -> "一天前"
            else -> "$timeBefore 分钟前提醒"
        }

        Surface(
            modifier = Modifier.height(60.dp).padding(horizontal = 10.dp).fillMaxWidth()
                .clickable { viewModel.updateRemind(timeBefore) },
            shape = RoundedCornerShape(20),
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
                    "用作时间的图标"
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
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        /* 页面的主题内容: 可以选择的提醒时间 */
        TimeSetRow(null) // 不提醒
        TimeSetRow(0) // 在截止时间提醒
        TimeSetRow(5)
        TimeSetRow(15)
        TimeSetRow(60)
        TimeSetRow(120)
        Spacer(Modifier.height(2.dp))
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
