package ir.abdolahi.cement.ui.channels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ir.abdolahi.cement.data.remote.SaveCompetitorChannelRequest
import ir.abdolahi.cement.data.remote.SaveOutgoingChannelRequest
import ir.abdolahi.cement.data.repository.ContentRepository
import ir.abdolahi.cement.domain.model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ChannelsUiState(
    val isLoading: Boolean = true,
    val competitorChannels: List<CompetitorChannel> = emptyList(),
    val outgoingChannels: List<OutgoingChannel> = emptyList(),
    val error: String? = null,
    val message: String? = null
)

class ChannelsViewModel(private val repository: ContentRepository) : ViewModel() {
    private val _state = MutableStateFlow(ChannelsUiState())
    val state: StateFlow<ChannelsUiState> = _state.asStateFlow()

    fun loadCompetitors() = viewModelScope.launch {
        _state.update { it.copy(isLoading = true, error = null, message = null) }
        runCatching { repository.competitorChannels() }
            .onSuccess { list -> _state.update { it.copy(isLoading = false, competitorChannels = list) } }
            .onFailure { e -> _state.update { it.copy(isLoading = false, error = e.message) } }
    }

    fun loadOutgoing() = viewModelScope.launch {
        _state.update { it.copy(isLoading = true, error = null, message = null) }
        runCatching { repository.outgoingChannels() }
            .onSuccess { list -> _state.update { it.copy(isLoading = false, outgoingChannels = list) } }
            .onFailure { e -> _state.update { it.copy(isLoading = false, error = e.message) } }
    }

    fun addCompetitor(name: String, platform: Platform, link: String, description: String, isActive: Boolean) = viewModelScope.launch {
        runCatching { repository.createCompetitorChannel(SaveCompetitorChannelRequest(name, platform, link, description, isActive)) }
            .onSuccess { loadCompetitors() }
            .onFailure { e -> _state.update { it.copy(error = e.message) } }
    }

    fun deleteCompetitor(id: Long) = viewModelScope.launch {
        runCatching { repository.deleteCompetitorChannel(id) }
            .onSuccess { loadCompetitors() }
            .onFailure { e -> _state.update { it.copy(error = e.message) } }
    }

    fun addOutgoing(name: String, platform: Platform, credentials: String, channelIdentifier: String, isActive: Boolean) = viewModelScope.launch {
        runCatching { repository.createOutgoingChannel(SaveOutgoingChannelRequest(name, platform, credentials, channelIdentifier, isActive)) }
            .onSuccess { loadOutgoing() }
            .onFailure { e -> _state.update { it.copy(error = e.message) } }
    }

    fun deleteOutgoing(id: Long) = viewModelScope.launch {
        runCatching { repository.deleteOutgoingChannel(id) }
            .onSuccess { loadOutgoing() }
            .onFailure { e -> _state.update { it.copy(error = e.message) } }
    }

    fun testOutgoing(id: Long) = viewModelScope.launch {
        runCatching { repository.testOutgoingChannel(id) }
            .onSuccess { status -> _state.update { it.copy(message = "نتیجه تست اتصال: ${status.faName}") }; loadOutgoing() }
            .onFailure { e -> _state.update { it.copy(error = e.message) } }
    }
}
