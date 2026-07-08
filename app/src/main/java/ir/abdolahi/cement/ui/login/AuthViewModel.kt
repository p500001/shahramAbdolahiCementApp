package ir.abdolahi.cement.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ir.abdolahi.cement.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val usernameOrPhone: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val loggedIn: Boolean = false
)

class AuthViewModel(private val repository: AuthRepository) : ViewModel() {
    private val _state = MutableStateFlow(AuthUiState())
    val state: StateFlow<AuthUiState> = _state.asStateFlow()

    fun updateUsername(value: String) = _state.update { it.copy(usernameOrPhone = value, error = null) }
    fun updatePassword(value: String) = _state.update { it.copy(password = value, error = null) }

    fun login() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            runCatching { repository.login(_state.value.usernameOrPhone, _state.value.password) }
                .onSuccess { _state.update { it.copy(isLoading = false, loggedIn = true) } }
                .onFailure { e -> _state.update { it.copy(isLoading = false, error = e.message ?: "خطا در ورود") } }
        }
    }
}
