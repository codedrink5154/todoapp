package io.github.codedrink5154.todoapp.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

@Composable
fun ExpandContainer(
    modifier: Modifier,
    icon: ImageVector,
    iconRotate: Float,
    title: String,
    alignment: Alignment.Horizontal,
    initialState: Boolean,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = Modifier.wrapContentWidth().padding(horizontal = 6.dp),
        horizontalAlignment = alignment
    ) {
        var expanded by rememberSaveable { mutableStateOf(initialState) }
        LaunchedEffect(initialState) {
            expanded = initialState
        }

        val rotation by animateFloatAsState(
            targetValue = if (expanded) 90f else 0f
        )

        /* 可点击的标题栏 */
        Surface(
            modifier = modifier.clickable(
                interactionSource = null,
                indication = null
            ) {
                expanded = !expanded
            },
            shape = MaterialTheme.shapes.small,
        ) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp, horizontal = 12.dp)
            ) {

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        icon,
                        "",
                        Modifier.size(12.dp).rotate(iconRotate),
                        MaterialTheme.colorScheme.secondary,
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "展开",
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.rotate(rotation)
                )
            }
        }

        /* 要显示的组件 */
        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically(
                expandFrom = Alignment.Top
            ) + fadeIn(),
            exit = shrinkVertically(
                shrinkTowards = Alignment.Top
            ) + fadeOut()
        ) {
            /* 要显示的组件 */
            content()
        }
    }
}
