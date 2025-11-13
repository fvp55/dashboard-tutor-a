package com.example.plataforma_final.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.plataforma_final.data.UserRepository
import com.example.plataforma_final.domain.model.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale

enum class UserRole(val query: String, val displayName: String) {
    TUTOR("tutor", "Tutores"),
    ALUMNO("alumno", "Alumnos");

    companion object {
        fun fromQuery(query: String): UserRole? =
            entries.firstOrNull { it.query.lowercase(Locale.ROOT) == query.lowercase(Locale.ROOT) }
    }
}

data class TutoriaUiState(
    val currentRole: UserRole = UserRole.TUTOR,
    val isLoading: Boolean = false,
    val users: List<User> = emptyList(),
    val errorMessage: String? = null
)

class TutoriaViewModel(
    private val repository: UserRepository = UserRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(TutoriaUiState())
    val uiState: StateFlow<TutoriaUiState> = _uiState

    init {
        loadUsers(UserRole.TUTOR)
    }

    fun onRoleSelected(role: UserRole) {
        if (_uiState.value.currentRole == role) return
        _uiState.update { it.copy(currentRole = role) }
        loadUsers(role)
    }

    fun retry() {
        loadUsers(_uiState.value.currentRole)
    }

    private fun loadUsers(role: UserRole) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.fetchUsers(role.query)
            result.onSuccess { users ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        users = users,
                        errorMessage = null
                    )
                }
            }.onFailure { throwable ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        users = emptyList(),
                        errorMessage = throwable.localizedMessage ?: "Error desconocido"
                    )
                }
            }
        }
    }
}