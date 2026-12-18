package io.github.codedrink5154.todoapp.ui.components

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
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.codedrink5154.todoapp.data.local.entity.TaskEntity
import io.github.codedrink5154.todoapp.utils.toStringZHCNWithComparison
import io.github.codedrink5154.todoapp.viewmodel.TodoViewModel
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

@Composable
fun MediumTodoRow(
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
        Instant.ofEpochMilli(task.deadline).atZone(ZoneId.systemDefault())
            .toStringZHCNWithComparison()
    } else ""

    // 设置截止时间字符串:颜色
    val timeColor =
        if (selected) MaterialTheme.colorScheme.onTertiaryContainer else if (task.deadline != null && !task.done) {
            val deadlineDate =
                Instant.ofEpochMilli(task.deadline).atZone(ZoneId.systemDefault()).toLocalDate()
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

                        /* 标签行 */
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
                    /* 闹钟图标 */
                    AnimatedVisibility(
                        visible = !task.done && task.remind != null && task.deadline != null,
                        enter = expandHorizontally(
                            expandFrom = Alignment.End
                        ) + fadeIn(),
                        exit = shrinkHorizontally(
                            shrinkTowards = Alignment.End
                        ) + fadeOut()
                    ) {
                        Icon(
                            imageVector = Icons.Default.Alarm,
                            contentDescription = "表示该任务会在未来提醒",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    /* 置顶图标 */
                    AnimatedVisibility(
                        visible = task.pinned,
                        enter = expandHorizontally(
                            expandFrom = Alignment.End
                        ) + fadeIn(),
                        exit = shrinkHorizontally(
                            shrinkTowards = Alignment.End
                        ) + fadeOut()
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
                Column {
                    HorizontalDivider(
                        Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                        color = MaterialTheme.colorScheme.outlineVariant
                    )
                    Text(
                        text = task.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 4,
                        modifier = Modifier.padding(horizontal = 19.dp, vertical = 8.dp)
                            .animateContentSize(),
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}
