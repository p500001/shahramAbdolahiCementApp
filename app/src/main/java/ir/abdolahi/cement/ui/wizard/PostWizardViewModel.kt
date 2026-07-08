package ir.abdolahi.cement.ui.wizard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ir.abdolahi.cement.data.remote.*
import ir.abdolahi.cement.data.repository.ContentRepository
import ir.abdolahi.cement.domain.model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed class WizardStep(val index: Int, val title: String) {
    data object SelectPost : WizardStep(1, "انتخاب پست رقیب")
    data object GenerateText : WizardStep(2, "تولید متن")
    data object EditText : WizardStep(3, "ویرایش متن و قیمت")
    data object Image : WizardStep(4, "تصویر")
    data object Preview : WizardStep(5, "پیش‌نمایش")
    data object Publish : WizardStep(6, "انتشار")
}

data class PostWizardUiState(
    val isLoading: Boolean = true,
    val isBusy: Boolean = false,
    val error: String? = null,
    val step: WizardStep = WizardStep.SelectPost,
    val competitorPost: CompetitorPost? = null,
    val brandSettings: BrandSettings = BrandSettings(),
    val generatedPost: GeneratedPost? = null,
    val editableText: String = "",
    val imagePrompt: String = Prompts.IMAGE_PROMPT,
    val finalImageUrl: String? = null,
    val outgoingChannels: List<OutgoingChannel> = emptyList(),
    val selectedOutgoingIds: Set<Long> = emptySet(),
    val publishLogs: List<PublishLog> = emptyList()
)

class PostWizardViewModel(private val repository: ContentRepository) : ViewModel() {
    private val _state = MutableStateFlow(PostWizardUiState())
    val state: StateFlow<PostWizardUiState> = _state.asStateFlow()

    fun load(competitorPostId: Long) = viewModelScope.launch {
        _state.update { it.copy(isLoading = true, error = null) }
        runCatching {
            val post = repository.competitorPost(competitorPostId)
            val settings = repository.brandSettings()
            val outgoing = repository.outgoingChannels()
            Triple(post, settings, outgoing)
        }.onSuccess { (post, settings, outgoing) ->
            _state.update { it.copy(isLoading = false, competitorPost = post, brandSettings = settings, outgoingChannels = outgoing, selectedOutgoingIds = outgoing.filter { ch -> ch.isActive }.map { ch -> ch.id }.toSet()) }
        }.onFailure { e ->
            _state.update { it.copy(isLoading = false, error = e.message) }
        }
    }

    fun generateText() = viewModelScope.launch {
        val current = _state.value
        val competitor = current.competitorPost ?: return@launch
        _state.update { it.copy(isBusy = true, error = null) }
        runCatching { repository.generateText(GenerateTextRequest(competitor.id, competitor.originalText, current.brandSettings)) }
            .onSuccess { post -> _state.update { it.copy(isBusy = false, generatedPost = post, editableText = post.finalText, imagePrompt = post.imagePrompt, step = WizardStep.EditText) } }
            .onFailure { e -> _state.update { it.copy(isBusy = false, error = e.message) } }
    }

    fun setStep(step: WizardStep) = _state.update { it.copy(step = step) }
    fun updateEditableText(value: String) = _state.update { it.copy(editableText = value) }
    fun updateImagePrompt(value: String) = _state.update { it.copy(imagePrompt = value) }

    fun rewrite(mode: RewriteMode) = viewModelScope.launch {
        val current = _state.value
        _state.update { it.copy(isBusy = true, error = null) }
        runCatching { repository.rewriteText(RewriteTextRequest(current.editableText, mode, current.brandSettings)) }
            .onSuccess { text -> _state.update { it.copy(isBusy = false, editableText = text) } }
            .onFailure { e -> _state.update { it.copy(isBusy = false, error = e.message) } }
    }

    fun saveTextAndGoImage() = viewModelScope.launch {
        val post = _state.value.generatedPost ?: return@launch
        val updated = post.copy(finalText = _state.value.editableText, status = GeneratedPostStatus.IMAGE_READY)
        repository.saveGeneratedPost(updated)
        _state.update { it.copy(generatedPost = updated, step = WizardStep.Image) }
    }

    fun generateImage() = viewModelScope.launch {
        val current = _state.value
        _state.update { it.copy(isBusy = true, error = null) }
        runCatching { repository.generateImage(GenerateImageRequest(current.imagePrompt, current.editableText)) }
            .onSuccess { url ->
                val post = current.generatedPost?.copy(generatedImageUrl = url, selectedImageUrl = url, imagePrompt = current.imagePrompt, status = GeneratedPostStatus.READY_TO_PUBLISH)
                if (post != null) repository.saveGeneratedPost(post)
                _state.update { it.copy(isBusy = false, generatedPost = post, finalImageUrl = url) }
            }
            .onFailure { e -> _state.update { it.copy(isBusy = false, error = e.message) } }
    }

    fun editImage(editPrompt: String) = viewModelScope.launch {
        val currentImage = _state.value.finalImageUrl ?: return@launch
        _state.update { it.copy(isBusy = true, error = null) }
        runCatching { repository.editImage(EditImageRequest(currentImage, editPrompt)) }
            .onSuccess { edited -> _state.update { it.copy(isBusy = false, finalImageUrl = edited) } }
            .onFailure { e -> _state.update { it.copy(isBusy = false, error = e.message) } }
    }

    fun selectGalleryImage(uri: String?) {
        val post = _state.value.generatedPost
        val updated = post?.copy(selectedImageUrl = uri, status = GeneratedPostStatus.READY_TO_PUBLISH)
        _state.update { it.copy(generatedPost = updated, finalImageUrl = uri) }
        if (updated != null) viewModelScope.launch { repository.saveGeneratedPost(updated) }
    }

    fun removeImage() = selectGalleryImage(null)

    fun goPreview() = viewModelScope.launch {
        val post = _state.value.generatedPost ?: return@launch
        val updated = post.copy(finalText = _state.value.editableText, imagePrompt = _state.value.imagePrompt, selectedImageUrl = _state.value.finalImageUrl, status = GeneratedPostStatus.READY_TO_PUBLISH)
        repository.saveGeneratedPost(updated)
        _state.update { it.copy(generatedPost = updated, step = WizardStep.Preview) }
    }

    fun toggleOutgoing(id: Long) = _state.update { state ->
        val next = if (id in state.selectedOutgoingIds) state.selectedOutgoingIds - id else state.selectedOutgoingIds + id
        state.copy(selectedOutgoingIds = next)
    }

    fun publish() = viewModelScope.launch {
        val post = _state.value.generatedPost ?: return@launch
        val targets = _state.value.selectedOutgoingIds.toList()
        if (targets.isEmpty()) {
            _state.update { it.copy(error = "حداقل یک مقصد انتشار انتخاب کنید.") }
            return@launch
        }
        _state.update { it.copy(isBusy = true, error = null, step = WizardStep.Publish) }
        runCatching { repository.publish(post.id, targets) }
            .onSuccess { logs -> _state.update { it.copy(isBusy = false, publishLogs = logs) } }
            .onFailure { e -> _state.update { it.copy(isBusy = false, error = e.message) } }
    }
}
