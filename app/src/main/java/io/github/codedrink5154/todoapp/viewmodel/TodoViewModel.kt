package io.github.codedrink5154.todoapp.viewmodel

import android.content.Context
import android.util.Log
import android.widget.Toast
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.codedrink5154.todoapp.data.local.entity.TaskEntity
import io.github.codedrink5154.todoapp.data.repository.SettingsRepository
import io.github.codedrink5154.todoapp.data.repository.TaskRepository
import io.github.codedrink5154.todoapp.utils.SortType
import io.github.codedrink5154.todoapp.utils.cancelNotificationAlarm
import io.github.codedrink5154.todoapp.utils.syncAlarmWithTask
import io.github.codedrink5154.todoapp.widget.updateTodoWidget
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class Page {
    OVERVIEW,
    DATE,
    TIME,
    REMIND_SET,
}

class TodoViewModel(
    private val repository: TaskRepository,
    private val settingsRepo: SettingsRepository
) : ViewModel() {

    /* 当前正在使用的用户Id */
    private var _currentUserId = MutableStateFlow(0)

    /* 更新用户Id */
    fun updateCurrentUserId(userId: Int) {
        _currentUserId.value = userId
        Log.d("TodoViewModel", "更新了当前用户Id: $userId")
    }

    /* 用户选择的排序模式 */
    val sortType = settingsRepo.getValue(SettingsRepository.KEY_SORT_TYPE, SortType.CREATE.key).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SortType.CREATE.key
    )

    /* 更新排序模式 */
    fun switchSortMode(value: SortType, context: Context) {
        val key = value.key
        viewModelScope.launch {
            val res = settingsRepo.setValue(SettingsRepository.KEY_SORT_TYPE, key)
            if (!res) Toast.makeText(context, "设置失败", Toast.LENGTH_SHORT).show()
        }
        updateFlag(true)
    }

    /* 标记列表是否需要回滚到最上方 */
    // 真 - 回到上方; 假 - 无视
    private var _shouldListToTop = MutableStateFlow(false)
    val shouldListToTop = _shouldListToTop.asStateFlow()

    /* 更新标记 */
    fun updateFlag(value: Boolean) {
        _shouldListToTop.update { value }
    }

    /* 当前是否处于多选模式 */
    private var _visualMode = MutableStateFlow(false)
    val visualMode = _visualMode.asStateFlow()

    /* 被选中的任务 */
    private var _selectedTasks = MutableStateFlow<List<Int>>(emptyList())
    val selectedTasks = _selectedTasks.asStateFlow()

    /* 切换VisualMode */
    fun switchVisualMode() {
        _selectedTasks.update { emptyList() }
        _visualMode.update { !it }
    }

    /* 切换任务的置顶状态 */
    fun togglePinTask(id: Int) {
        val index = todoList.value.indexOfFirst { it.id == id }
        if (index < 0) return

        val task = todoList.value[index]
        val newTask = task.copy(pinned = !task.pinned)

        viewModelScope.launch {
            repository.updateTask(newTask)
        }
    }

    /* 切换任务的选中状态 */
    fun selectOrUnselectTask(id: Int) {
        if (selectedTasks.value.contains(id)) {
            _selectedTasks.update { it.minus(id) }
        } else {
            _selectedTasks.update { it.plus(id) }
        }
    }

    /* 删除所有选中的任务 */
    fun deleteSelectedTasks(context: Context) {
        _selectedTasks.value.forEach {
            removeTask(context, id = it)
        }
        _selectedTasks.update { emptyList() }
        _visualMode.update { false }
    }

    /* 编辑器是否开启 */
    private val _isEditorOpen = MutableStateFlow(false)
    val isEditorOpen: StateFlow<Boolean> = _isEditorOpen.asStateFlow()

    /* 正在编辑的任务ID */
    private val _id = MutableStateFlow<Int?>(null)
    val id: StateFlow<Int?> = _id.asStateFlow()

    /* 详细编辑 */
    private val _isEditing = MutableStateFlow(false)
    val isEditing: StateFlow<Boolean> = _isEditing.asStateFlow()

    /* 详细编辑时，正在进行的页面 */
    private val _page = MutableStateFlow(Page.OVERVIEW)
    val page: StateFlow<Page> = _page.asStateFlow()

    /* 切换页面 */
    fun switchPage(value: Page) {
        _page.value = value
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    var todoList: StateFlow<List<TaskEntity>> = _currentUserId.flatMapLatest { id ->
        repository.getTaskByUserId(id)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    /* 编辑任务时，任务的标题 */
    private val _title = MutableStateFlow("")
    val title: StateFlow<String> = _title.asStateFlow()

    /* 编辑任务时，任务的描述 */
    private val _description = MutableStateFlow("")
    val description: StateFlow<String> = _description.asStateFlow()

    /* 编辑任务时，任务的截止时间 */
    private val _deadline = MutableStateFlow<Long?>(null)
    val deadline: StateFlow<Long?> = _deadline.asStateFlow()

    /* 编辑任务时，任务的分类 */
    private val _category = MutableStateFlow<String?>(null)
    val category: StateFlow<String?> = _category.asStateFlow()

    /* 编辑任务时，任务的提醒时间 */
    /* 注意这里使用分钟为单位，在写入数据库, 创建通知前要转换 */
    private val _remind = MutableStateFlow<Int?>(null)
    val remind: StateFlow<Int?> = _remind.asStateFlow()

    /* 用户是否已显式选择过提醒设置 */
    private var _remindSet = false

    /* 创建一个新任务，将其加入到列表中 */
    /* 该函数仅能被任务编辑器调用 */
    fun addNewTask(context: Context) {
        val title = _title.value.trim()
        if (title.isEmpty()) return

        val newTask = TaskEntity(
            id = 0,
            ownerId = _currentUserId.value,
            title = title,
            category = _category.value,
            description = _description.value,
            deadline = _deadline.value,
            remind = _remind.value,
            done = false,
            createdAt = System.currentTimeMillis(),
        )

        viewModelScope.launch {
            repository.createNewTask(newTask)
            updateTodoWidget(context)
        }

        if (title.isNotEmpty()) {
            updateFlag(true)
        }

        addTaskDone()
    }

    /* 调整某个任务的完成/未完成状态 */
    fun toggleDone(context: Context, id: Int) {
        val index = todoList.value.indexOfFirst { it.id == id }
        if (index < 0) return

        val task = todoList.value[index] // 需要修改状态的任务
        val newTask = task.copy(
            done = !task.done,
            pinned = false
        )

        syncAlarmWithTask(context, newTask)

        viewModelScope.launch {
            repository.updateTask(newTask)
            updateTodoWidget(context)
        }
    }

    /* 重置编辑器的临时状态 */
    private fun clearForm() {
        _page.value = Page.OVERVIEW
        _title.value = ""
        _description.value = ""
        _deadline.value = null
        _category.value = null
        _remind.value = null
        _remindSet = false
    }

    /* 添加任务 */
    fun addTask() {
        clearForm()
        _isEditorOpen.value = true
    }

    fun addTaskDone() {
        clearForm()
        _isEditorOpen.value = false
    }

    fun editTask(id: Int) {
        _id.value = id // 更新id
        clearForm()
        val index = todoList.value.indexOfFirst { it.id == id }
        if (index < 0) return
        _title.value = todoList.value[index].title
        _description.value = todoList.value[index].description
        _category.value = todoList.value[index].category
        _deadline.value = todoList.value[index].deadline
        _remind.value = todoList.value[index].remind
        _remindSet = todoList.value[index].deadline != null || todoList.value[index].remind != null
        openEditor()
    }

    // 将编辑器中的内容同步到列表中
    fun syncToList(context: Context): TaskEntity? {
        val index = todoList.value.indexOfFirst { it.id == _id.value }
        if (index < 0) return null
        val draftTitle = _title.value.trim() // 取得新标题
        val oldTitle = todoList.value[index].title // 备份旧标题
        // 创建新任务对象
        val newTask = todoList.value[index].copy(
            title = if (draftTitle.isBlank()) oldTitle else _title.value, // 如果新标题为空，就使用旧标题
            description = _description.value,
            category = _category.value,
            deadline = _deadline.value,
            remind = _remind.value,
        )
        // 写入数据库
        viewModelScope.launch {
            repository.updateTask(newTask)
            updateTodoWidget(context)
        }
        return newTask
    }

    /* 编辑任务 */
    fun openEditor() {
        _isEditing.value = true
    }

    /* 关闭任务编辑器 */
    fun closeEditor(context: Context) {
        val newTask = syncToList(context)
        // 使用作用域函数(let)简化语法
        newTask?.let {
            syncAlarmWithTask(context, it)
        }
        clearForm()
        _isEditing.value = false
    }

    /* 移除某个任务 */
    fun removeTask(
        context: Context,
        id: Int
    ) {
        // 删除任务时，先取消定时通知
        val task = todoList.value.firstOrNull { it.id == id }
        task?.let {
            cancelNotificationAlarm(context, it)
        }
        viewModelScope.launch {
            repository.deleteTask(task)
            updateTodoWidget(context)
        }
    }

    /* 更新编辑器状态 */
    fun updateTitle(value: String) {
        _title.value = value
    }

    fun updateDescription(value: String) {
        _description.value = value
    }

    fun updateDeadline(value: Long?) {
        // 先保存检查结果，再修改_deadline.value
        val wasNull = _deadline.value == null
        _deadline.value = value
        if (value == null) {
            _remind.value = null
        } else if (wasNull && !_remindSet) {
            _remind.value = 0
        }
    }

    fun updateCategory(value: String?) {
        _category.value = value
    }

    fun updateRemind(value: Int?) {
        if (_deadline.value == null) return
        _remindSet = true
        _remind.value = value
    }
}
