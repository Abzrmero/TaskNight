package com.example.tasknight.presentation.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tasknight.domain.models.Task
import com.example.tasknight.domain.repository.AuthRepository
import com.example.tasknight.domain.repository.TaskRepository
import com.example.tasknight.domain.models.User
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.coroutineScope
import com.example.tasknight.domain.models.currentStreak
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import javax.inject.Inject

data class DashboardState(
    val userName: String = "User",
    val isGuest: Boolean = false,
    val streakCount: Int = 0,
    val todayProgress: Float = 0f,
    val todayTasksDone: Int = 0,
    val todayTasksTotal: Int = 0,
    val tomorrowTasksTotal: Int = 0,
    val weeklyCompletionRate: Float = 0f,
    val lifetimeCompletedTasks: Int = 0,
    val hasAnyTasks: Boolean = false,
    val isLoading: Boolean = false
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val taskRepository: TaskRepository
) : ViewModel() {

    private val _state = MutableStateFlow(DashboardState())
    private var currentUserId: String? = null
    val state: StateFlow<DashboardState> = _state

    init {
        observeData()
    }

    private fun observeData() {
        viewModelScope.launch {
            authRepository.getCurrentUser().collectLatest { user ->
                if (currentUserId != user?.id) {
                    currentUserId = user?.id
                    _state.value = DashboardState()
                }
                if (user == null) {
                    _state.update { DashboardState() }
                    return@collectLatest
                }

                _state.update {
                    it.copy(
                        userName = user.displayName?.split(" ")?.firstOrNull() ?: "User",
                        isGuest = user.isGuest
                    )
                }

                val userId = user.id
                val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)


                coroutineScope {
                    launch {
                        val todayStr = dateFormat.format(Calendar.getInstance().time)
                        taskRepository.getTasksForDate(userId, todayStr).collectLatest { tasks ->
                            val total = tasks.size
                            val done = tasks.count { it.isCompleted }
                            val progress = if (total > 0) done.toFloat() / total else 0f

                            _state.update {
                                it.copy(
                                    todayTasksTotal = total,
                                    todayTasksDone = done,
                                    todayProgress = progress
                                )
                            }
                        }
                    }


                    launch {
                        val tomorrow = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, 1) }.time
                        val tomorrowStr = dateFormat.format(tomorrow)
                        taskRepository.getTasksForDate(userId, tomorrowStr).collectLatest { tasks ->
                            _state.update {
                                it.copy(tomorrowTasksTotal = tasks.size)
                            }
                        }
                    }


                    launch {
                        taskRepository.getAllTasks(userId).collectLatest { allTasks ->
                            val lifetimeDone = allTasks.count { it.isCompleted }

                            val last7Days = (0..6).map { i ->
                                val cal = Calendar.getInstance()
                                cal.add(Calendar.DAY_OF_YEAR, -i)
                                dateFormat.format(cal.time)
                            }

                            val weeklyTasks = allTasks.filter { it.targetDate in last7Days }
                            val weeklyTotal = weeklyTasks.size
                            val weeklyDone = weeklyTasks.count { it.isCompleted }
                            val weeklyRate = if (weeklyTotal > 0) weeklyDone.toFloat() / weeklyTotal else 0f

                            val completeDates = allTasks.groupBy { it.targetDate }
                                .filterValues { tasks -> tasks.isNotEmpty() && tasks.all { it.isCompleted } }
                                .keys.mapNotNull { date -> runCatching { LocalDate.parse(date) }.getOrNull() }.toSet()
                            val streak = currentStreak(completeDates)

                            _state.update {
                                it.copy(
                                    lifetimeCompletedTasks = lifetimeDone,
                                    weeklyCompletionRate = weeklyRate,
                                    streakCount = streak,
                                    hasAnyTasks = allTasks.isNotEmpty()
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    fun logout(onLogoutComplete: () -> Unit) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            authRepository.signOut()
            _state.update { it.copy(isLoading = false) }
            onLogoutComplete()
        }
    }

    fun fullLogout(onLogoutComplete: () -> Unit) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            authRepository.fullLogout()
            _state.update { it.copy(isLoading = false) }
            onLogoutComplete()
        }
    }
}
