package com.example.tasknight.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tasknight.data.preferences.PreferencesManager
import com.example.tasknight.domain.repository.AuthRepository
import com.example.tasknight.domain.repository.TaskRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException
import javax.inject.Inject

data class SettingsState(
    val userName: String = "Guest User",
    val email: String? = null,
    val isGuest: Boolean = true,
    val isDarkMode: Boolean = true,
    val daysLogged: Int = 0,
    val tasksDone: Int = 0,
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val preferencesManager: PreferencesManager,
    private val authRepository: AuthRepository,
    private val taskRepository: TaskRepository
) : ViewModel() {

    private val _state = MutableStateFlow(SettingsState())
    val state: StateFlow<SettingsState> = _state

    init {
        loadUserData()
    }

    private fun loadUserData() {
        viewModelScope.launch {
            authRepository?.getCurrentUser()?.collectLatest { user ->
                if (user != null) {
                    _state.update { it.copy(
                        userName = user.displayName ?: "User",
                        email = user.email,
                        isGuest = user.isGuest
                    ) }
                    loadStats(user.id)
                } else {
                    _state.update { it.copy(userName = "Guest User", email = null, isGuest = true, daysLogged = 0, tasksDone = 0) }
                }
            }
        }

        viewModelScope.launch {
            preferencesManager.isDarkMode().collect { isDark ->
                _state.update { it.copy(isDarkMode = isDark) }
            }
        }
    }

    private suspend fun loadStats(userId: String) {
        taskRepository.getAllTasks(userId).collectLatest { tasks ->
            val totalDone = tasks.count { it.isCompleted }
            val daysLogged = tasks.groupBy { it.targetDate }.size
            _state.update {
                it.copy(
                    daysLogged = daysLogged,
                    tasksDone = totalDone
                )
            }
        }
    }

    fun updateUserName(newName: String) {
        viewModelScope.launch {
            val user = authRepository?.getCurrentUser()?.first() ?: return@launch
            authRepository.updateUserName(user.id, newName)
        }
    }

    fun toggleDarkMode(isDark: Boolean) {
        viewModelScope.launch {
            preferencesManager.setDarkMode(isDark)
            val user = authRepository?.getCurrentUser()?.first()
            if (user != null && !user.isGuest) {
                authRepository.updateUserDarkMode(user.id, isDark)
            }
            _state.update { it.copy(isDarkMode = isDark) }
        }
    }

    fun clearError() {
        _state.update { it.copy(error = null) }
    }

    fun clearAllData(onComplete: () -> Unit) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            try {
                val userId = authRepository.getCurrentUser().first()?.id
                    ?: error("No signed-in user")
                taskRepository.clearAllUserData(userId)
                onComplete()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update { it.copy(error = "Data could not be cleared completely. Please try again.") }
            } finally {
                _state.update { it.copy(isLoading = false) }
            }
        }
    }

    fun deleteAccount(onComplete: () -> Unit) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            try {
                val userId = authRepository.getCurrentUser().first()?.id
                    ?: error("No signed-in user")
                taskRepository.clearAllUserData(userId)
                authRepository.deleteAccount()
                onComplete()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update { it.copy(error = "Account deletion could not finish. Sign in again and retry if required.") }
            } finally {
                _state.update { it.copy(isLoading = false) }
            }
        }
    }

    fun logout(onComplete: () -> Unit) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            authRepository?.signOut()
            _state.update { it.copy(isLoading = false) }
            onComplete()
        }
    }
}