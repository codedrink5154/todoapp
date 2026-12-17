package io.github.codedrink5154.todoapp.utils

import android.app.Activity
import android.view.WindowManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalView

/* 这个函数可以保持屏幕开启 */
// 原理：用LocalView获取View，然后转换成Activity，再获取Window，并使用addFlags()添加flag
@Composable
fun keepScreenOn() {
    val view = LocalView.current

    DisposableEffect(Unit) {
        val window = (view.context as Activity).window

        /* 进入组合时执行 */
        window.addFlags(
            WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
        )

        /* 退出组合时执行 */
        onDispose {
            window.clearFlags(
                WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
            )
        }
    }
}
