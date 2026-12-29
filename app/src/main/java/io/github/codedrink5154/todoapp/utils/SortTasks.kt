package io.github.codedrink5154.todoapp.utils

import io.github.codedrink5154.todoapp.data.local.entity.TaskEntity

/* 定义排序类型 */
enum class SortType(val key: String, val description: String) {
    CREATE("create", "按创建时间排序"),
    DEADLINE("deadline", "按截止时间排序"),
    REMIND("remind", "按提醒时间排序")
}

/* 用于排序的函数 */
fun List<TaskEntity>.sortTasks(sortType: SortType): List<TaskEntity> {
    return when (sortType) {
        // 如果按照创建时间排序就直接返回
        SortType.CREATE -> this
        // 按截止时间排序考虑空值情况
        SortType.DEADLINE -> this.sortedBy { it.deadline ?: Long.MAX_VALUE }
        SortType.REMIND -> this.sortedBy { transformRemindTime(it.remind, it.deadline) ?: Long.MAX_VALUE }
    }
}
