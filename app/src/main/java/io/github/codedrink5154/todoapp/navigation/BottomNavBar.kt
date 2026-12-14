package io.github.codedrink5154.todoapp.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavKey
import androidx.compose.material3.Icon
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.outlined.List
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp


@Composable
fun BottomNavBar(currentTab: NavKey) {
    NavigationBar {
        NavigationBarItem(
            selected = currentTab == TodoList,
            onClick = { BackStack.switchTab(TodoList) },
            label = { AnimatedLabel("待办", currentTab == TodoList) },
            icon = {
                Icon(
                    if (currentTab == TodoList) Icons.AutoMirrored.Filled.List else Icons.AutoMirrored.Outlined.List,
                    contentDescription = "待办"
                )
            },
        )
        NavigationBarItem(
            selected = currentTab == Focus,
            onClick = { BackStack.switchTab(Focus) },
            label = { AnimatedLabel("专注", currentTab == Focus) },
            icon = {
                Icon(
                    if (currentTab == Focus) Icons.Default.Timer else Icons.Outlined.Timer,
                    contentDescription = "专注"
                )
            },
        )
        NavigationBarItem(
            selected = currentTab == UserPage,
            onClick = { BackStack.switchTab(UserPage) },
            label = { AnimatedLabel("我的", currentTab == UserPage) },
            icon = {
                Icon(
                    if (currentTab == UserPage) Icons.Default.AccountCircle else Icons.Outlined.AccountCircle,
                    contentDescription = "我的"
                )
            },
        )
    }
}

@Composable
fun AnimatedLabel(label: String, selected: Boolean) {
    val animationDuration = 260
    AnimatedVisibility(
        visible = selected,
        enter = expandVertically(
            expandFrom = Alignment.Top,
            animationSpec = tween(animationDuration)
        ) + fadeIn(tween(animationDuration)),
        exit = shrinkVertically(
            shrinkTowards = Alignment.Top,
            animationSpec = tween(animationDuration)
        ) + fadeOut(tween(animationDuration)),
    ) {
        Text(
            text = label,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp
        )
    }
}
