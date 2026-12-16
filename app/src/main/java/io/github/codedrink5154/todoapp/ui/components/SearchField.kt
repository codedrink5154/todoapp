package io.github.codedrink5154.todoapp.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.FilterAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/* 过滤搜索组件 */
// 弹出式，切换按钮在右侧
@Composable
fun SearchFiled(
    isSearchExpanded: Boolean,
    searchQuery: String,
    updateSearchQuery: (String) -> Unit,
    updateIsSearchExpanded: (Boolean) -> Unit,
    animationDuration: Int,
) {
    val focusRequester = remember { FocusRequester() }

    Row(
        modifier = Modifier.wrapContentWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.End,
    ) {
        // 可见性容器，根据visible的值决定是否显示内容
        AnimatedVisibility(
            visible = isSearchExpanded,
            enter = expandHorizontally(
                expandFrom = Alignment.Start,
                animationSpec = tween(durationMillis = animationDuration)
            ) + fadeIn(
                animationSpec = tween(durationMillis = animationDuration)
            ),
            exit = shrinkHorizontally(
                shrinkTowards = Alignment.Start,
                animationSpec = tween(durationMillis = animationDuration)
            ) + fadeOut(
                animationSpec = tween(durationMillis = animationDuration)
            )
        ) {
            TextField(
                value = searchQuery,
                onValueChange = { updateSearchQuery(it) },
                modifier = Modifier.width(110.dp).height(48.dp).focusRequester(focusRequester),
                textStyle = TextStyle(
                    fontSize = 14.sp,
                    platformStyle = PlatformTextStyle(
                        includeFontPadding = false
                    )
                ),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.background,
                    unfocusedContainerColor = MaterialTheme.colorScheme.background,
                ),
                singleLine = true,
            )

            // 获得焦点
            LaunchedEffect(Unit) {
                focusRequester.requestFocus()
            }
        }

        // 搜索 / 关闭按钮
        IconButton(
            onClick = {
                updateIsSearchExpanded(!isSearchExpanded)
                updateSearchQuery("")
            }
        ) {
            Icon(
                imageVector = if (isSearchExpanded) {
                    Icons.Default.Close
                } else {
                    Icons.Outlined.FilterAlt
                },
                contentDescription = "根据任务内容过滤",
                tint = MaterialTheme.colorScheme.secondary,
            )
        }
    }
}
