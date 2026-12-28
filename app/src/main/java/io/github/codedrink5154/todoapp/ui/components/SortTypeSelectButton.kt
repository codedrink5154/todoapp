package io.github.codedrink5154.todoapp.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import io.github.codedrink5154.todoapp.utils.SortType

@Composable
fun SortTypeSelectButton(selected: SortType, onSelect: (SortType) -> Unit) {
    /* 展开状态 */
    var expanded by rememberSaveable { mutableStateOf(false) }
    /* 用Column防止遮挡 */
    Column {
        IconButton(
            onClick = { expanded = !expanded }
        ) {
            Icon(
                Icons.AutoMirrored.Filled.Sort,
                "切换排序选择器的展开状态",
                tint = if (expanded) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
            )
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            SortType.entries.forEach { entry ->
                val highlight = entry == selected
                DropdownMenuItem(
                    text = {
                        Text(
                            text = entry.description,
                            color = if (highlight) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
                        )
                    },
                    onClick = { onSelect(entry); expanded = false }
                )
            }
        }
    }
}
