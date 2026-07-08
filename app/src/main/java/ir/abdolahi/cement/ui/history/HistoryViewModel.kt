package ir.abdolahi.cement.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ir.abdolahi.cement.data.repository.ContentRepository
import ir.abdolahi.cement.domain.model.GeneratedPost
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HistoryViewModel(repository: ContentRepository) : ViewModel() {
    private val _posts = MutableStateFlow<List<GeneratedPost>>(emptyList())
    val posts: StateFlow<List<GeneratedPost>> = _posts.asStateFlow()

    init {
        viewModelScope.launch {
            repository.localHistory.collect { _posts.value = it }
        }
    }
}
