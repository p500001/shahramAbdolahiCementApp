package ir.abdolahi.cement.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ir.abdolahi.cement.data.repository.ContentRepository
import ir.abdolahi.cement.domain.model.BrandSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BrandSettingsUiState(
    val isLoading: Boolean = true,
    val settings: BrandSettings = BrandSettings(),
    val error: String? = null,
    val message: String? = null
)

class BrandSettingsViewModel(private val repository: ContentRepository) : ViewModel() {
    private val _state = MutableStateFlow(BrandSettingsUiState())
    val state: StateFlow<BrandSettingsUiState> = _state.asStateFlow()

    init { load() }

    fun load() = viewModelScope.launch {
        _state.update { it.copy(isLoading = true, error = null, message = null) }
        runCatching { repository.brandSettings() }
            .onSuccess { settings -> _state.update { it.copy(isLoading = false, settings = settings) } }
            .onFailure { e -> _state.update { it.copy(isLoading = false, error = e.message) } }
    }

    fun update(settings: BrandSettings) = _state.update { it.copy(settings = settings) }

    fun save() = viewModelScope.launch {
        runCatching { repository.updateBrandSettings(_state.value.settings) }
            .onSuccess { saved -> _state.update { it.copy(settings = saved, message = "تنظیمات برند ذخیره شد.") } }
            .onFailure { e -> _state.update { it.copy(error = e.message) } }
    }
}
