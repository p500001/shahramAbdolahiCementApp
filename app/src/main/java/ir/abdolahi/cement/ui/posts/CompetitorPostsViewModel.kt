package ir.abdolahi.cement.ui.posts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ir.abdolahi.cement.data.remote.ManualCompetitorPostRequest
import ir.abdolahi.cement.data.repository.ContentRepository
import ir.abdolahi.cement.domain.model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CompetitorPostsUiState(
    val isLoading: Boolean = true,
    val channels: List<CompetitorChannel> = emptyList(),
    val posts: List<CompetitorPost> = emptyList(),
    val error: String? = null,
    val createdPostId: Long? = null
)

class CompetitorPostsViewModel(private val repository: ContentRepository) : ViewModel() {
    private val _state = MutableStateFlow(CompetitorPostsUiState())
    val state: StateFlow<CompetitorPostsUiState> = _state.asStateFlow()

    init { refresh() }

    fun refresh() = viewModelScope.launch {
        _state.update { it.copy(isLoading = true, error = null, createdPostId = null) }
        runCatching { repository.competitorChannels() to repository.competitorPosts() }
            .onSuccess { (channels, posts) -> _state.update { it.copy(isLoading = false, channels = channels, posts = posts) } }
            .onFailure { e -> _state.update { it.copy(isLoading = false, error = e.message) } }
    }

    fun addManual(channelId: Long, platform: Platform, text: String, imageUrl: String?) = viewModelScope.launch {
        runCatching { repository.createManualPost(ManualCompetitorPostRequest(channelId, platform, text, imageUrl)) }
            .onSuccess { post -> _state.update { it.copy(createdPostId = post.id) }; refresh() }
            .onFailure { e -> _state.update { it.copy(error = e.message) } }
    }
}
