package io.github.codedrink5154.todoapp.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.codedrink5154.todoapp.data.local.entity.TaskEntity
import io.github.codedrink5154.todoapp.data.repository.SettingsRepository
import io.github.codedrink5154.todoapp.data.repository.TaskRepository
import io.github.codedrink5154.todoapp.notification.NotificationHelper
import io.github.codedrink5154.todoapp.utils.NotificationPermission
import io.github.codedrink5154.todoapp.utils.syncAlarmWithTask
import io.github.codedrink5154.todoapp.widget.updateTodoWidget
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

/* 计时器的运行状态 */
enum class TimerStatus {
    STOP, // 没有运行
    RUNNING, // 正在运行
    PAUSE, // 暂停
}

/* 专注计时器的状态 */
data class FocusTimerState(
    val totalDuration: Long,
    val remainingTime: Long = 25 * 60 * 1000L,
    val status: TimerStatus = TimerStatus.STOP,
    val isWorking: Boolean = true, // 番茄钟状态， true为工作
)

class FocusViewModel(
    private val repo: TaskRepository,
    private val settingRepo: SettingsRepository
) : ViewModel() {

    companion object {
        const val DEFAULT_COUNTDOWN_MINUTES = 40
        const val MIN_COUNTDOWN_MINUTES = 1
        const val MAX_COUNTDOWN_MINUTES = 1440
    }

    /* 获取设置 */
    val hideGoal = settingRepo.getValue(SettingsRepository.KEY_HIDE_GOAL_IN_FOCUS, false).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = false
    )

    val expandTasks = settingRepo.getValue(SettingsRepository.KEY_EXPAND_TASKS_IN_FOCUS, false).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = false
    )

    /* 当前使用的用户ID */
    private var userId = MutableStateFlow(0)

    fun refreshUserId(value: Int) {
        userId.update { value }
    }

    /* 目标时间，单位分钟 */
    private var _targetTime = MutableStateFlow<Int>(25)
    val targetTime: StateFlow<Int> = _targetTime.asStateFlow()

    /* 用户自行设置的倒计时时间，仅用于倒计时 */
    private var _countdownTime = MutableStateFlow(40)
    val countdownTime: StateFlow<Int> = _countdownTime.asStateFlow()

    /* 倒计时编辑器的开启状态 */
    private var _countdownTimeEditing = MutableStateFlow(false)
    val countdownTimeEditing: StateFlow<Boolean> = _countdownTimeEditing.asStateFlow()

    /* 专注目标，保存输入框原文 */
    private var _focusGoal = MutableStateFlow("")
    val focusGoal: StateFlow<String> = _focusGoal.asStateFlow()

    fun updateFocusGoal(value: String) {
        _focusGoal.value = value
    }

    /* 置顶任务列表 */
    @OptIn(ExperimentalCoroutinesApi::class)
    val todoList: StateFlow<List<TaskEntity>> =
        userId.flatMapLatest { repo.getPinnedTasksByUserId(it) }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    /** 此方法从TodoViewModel复制 **/
    fun toggleDone(context: Context, id: Int) {
        val index = todoList.value.indexOfFirst { it.id == id }
        if (index < 0) return

        val task = todoList.value[index]
        val newTask = task.copy(
            done = !task.done,
            pinned = false
        )

        syncAlarmWithTask(context, newTask)

        viewModelScope.launch {
            repo.updateTask(newTask)
            updateTodoWidget(context)
        }
    }

    fun openEditor() {
        if (_focusTimerState.value.status != TimerStatus.STOP) return
        if (_selectedMode.value != 1) return
        _countdownTimeEditing.value = true
    }

    fun applyCountdownTime(minutes: Int) {
        if (_focusTimerState.value.status != TimerStatus.STOP) return
        if (_selectedMode.value != 1) return
        if (minutes !in MIN_COUNTDOWN_MINUTES..MAX_COUNTDOWN_MINUTES) return

        val duration = minutes * 60_000L
        _countdownTime.value = minutes
        _targetTime.value = minutes
        _focusTimerState.update {
            it.copy(
                remainingTime = duration,
                totalDuration = duration,
                status = TimerStatus.STOP,
                isWorking = true,
            )
        }
        _countdownTimeEditing.value = false
    }

    fun closeEditor() {
        _countdownTimeEditing.value = false
    }

    /* 计时器状态 */
    private var _focusTimerState = MutableStateFlow(FocusTimerState(_targetTime.value * 60 * 1000L))
    val focusTimerState: StateFlow<FocusTimerState> = _focusTimerState.asStateFlow()

    /* 支持的计时模式 */
    val modes = listOf("番茄钟", "倒计时")

    /* 当前选中的模式 */
    private var _selectedMode = MutableStateFlow<Int>(0)
    val selectedMode: StateFlow<Int> = _selectedMode.asStateFlow()

    /* 计时器Job */
    private var timerJob: Job? = null

    /* 倒计时结束的时间，单位毫秒，内容是时间戳 */
    private var endTimeMillis = 0L

    /* 更换计时器模式, 并且重新设置目标时间 */
    fun updateMode(newMode: Int) {
        if (_focusTimerState.value.status != TimerStatus.STOP) return
        _targetTime.update { if (newMode == 0) 25 else _countdownTime.value }
        _focusTimerState.update {
            it.copy(
                remainingTime = _targetTime.value * 60 * 1000L,
                totalDuration = _targetTime.value * 60 * 1000L,
                status = TimerStatus.STOP,
                isWorking = true,
            )
        }
        _selectedMode.update { newMode }
    }


    /* 开始计时器 */
    fun startFocusTimer(context: Context) {
        val state = _focusTimerState.value

        if (state.status == TimerStatus.RUNNING) return

        // 设定终止时间,必须先设置目标时间
        endTimeMillis = System.currentTimeMillis() + _focusTimerState.value.remainingTime

        // 更新计时器状态
        _focusTimerState.update {
            it.copy(status = TimerStatus.RUNNING)
        }

        // 取消可能正在运行的计时器
        timerJob?.cancel()

        // 创建协程环境并启动协程
        timerJob =
            viewModelScope.launch @androidx.annotation.RequiresPermission(android.Manifest.permission.POST_NOTIFICATIONS) {
                while (true) {
                    // 计算剩余时间
                    val remaining = (
                            endTimeMillis - System.currentTimeMillis()
                            ).coerceAtLeast(0L)

                    _focusTimerState.update {
                        it.copy(remainingTime = remaining)
                    }

                    // 截止时停止
                    if (remaining == 0L) {
                        if (_selectedMode.value == 1) {
                            // 倒计时模式
                            if (NotificationPermission.hasPermission(context))
                                NotificationHelper(context).showNotification(
                                    channelId = NotificationHelper.FOCUS_REMIND,
                                    id = 1,
                                    title = "计时器结束！",
                                    content = "想必你一定专心学习了很久",
                                    context = context,
                                )
                            // 如果是倒计时模式，就直接停止
                            _focusTimerState.update {
                                it.copy(
                                    remainingTime = it.totalDuration,
                                    status = TimerStatus.STOP,
                                )
                            }
                            break
                        } else {
                            // 如果是番茄钟模式，则需要更新目标时间
                            // 不退出协程，只更新计时状态
                            val nextIsWorking = !_focusTimerState.value.isWorking
                            val nextMinutes = if (nextIsWorking) 25 else 5
                            val nextDuration = nextMinutes * 60_000L

                            if (NotificationPermission.hasPermission(context))
                                NotificationHelper(context).showNotification(
                                    channelId = NotificationHelper.FOCUS_REMIND,
                                    id = 1,
                                    title = if (nextIsWorking) "要开始工作了！" else "休息时间到！",
                                    content = if (nextIsWorking) "请放下手机开始专注吧" else "养精蓄锐",
                                    context = context,
                                )

                            _targetTime.value = nextMinutes
                            endTimeMillis = System.currentTimeMillis() + nextDuration
                            _focusTimerState.update {
                                it.copy(
                                    isWorking = nextIsWorking,
                                    remainingTime = nextDuration,
                                    totalDuration = nextDuration,
                                    status = TimerStatus.RUNNING,
                                )
                            }
                        }
                    }

                    delay(250.milliseconds)
                }
            }
    }

    /* 暂停计时器 */
    fun pauseFocusTimer() {
        if (_focusTimerState.value.status != TimerStatus.RUNNING) return

        timerJob?.cancel()
        timerJob = null

        // 计算剩余时间
        val remaining = (
                endTimeMillis - System.currentTimeMillis()
                ).coerceAtLeast(0L)

        _focusTimerState.update {
            it.copy(
                remainingTime = remaining,
                status = TimerStatus.PAUSE,
            )
        }
    }

    /* 继续计时 */
    fun resumeFocusTimer(context: Context) {
        if (_focusTimerState.value.status != TimerStatus.PAUSE) return
        startFocusTimer(context)
    }

    /* 重置计时 */
    fun stopFocusTimer() {
        if (_focusTimerState.value.status == TimerStatus.STOP) return

        timerJob?.cancel()
        timerJob = null

        _focusTimerState.update {
            it.copy(
                remainingTime = it.totalDuration,
                status = TimerStatus.STOP,
            )
        }
    }
}
