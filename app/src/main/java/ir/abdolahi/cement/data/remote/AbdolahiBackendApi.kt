package ir.abdolahi.cement.data.remote

import ir.abdolahi.cement.domain.model.*

interface AbdolahiBackendApi {
    suspend fun login(request: LoginRequest): AuthToken
    suspend fun getDashboard(): DashboardSummary

    suspend fun getCompetitorChannels(): List<CompetitorChannel>
    suspend fun createCompetitorChannel(request: SaveCompetitorChannelRequest): CompetitorChannel
    suspend fun updateCompetitorChannel(id: Long, request: SaveCompetitorChannelRequest): CompetitorChannel
    suspend fun deleteCompetitorChannel(id: Long)

    suspend fun getCompetitorPosts(): List<CompetitorPost>
    suspend fun createManualCompetitorPost(request: ManualCompetitorPostRequest): CompetitorPost
    suspend fun getCompetitorPost(id: Long): CompetitorPost

    suspend fun generateText(request: GenerateTextRequest): GeneratedPost
    suspend fun rewriteText(request: RewriteTextRequest): String
    suspend fun generateImage(request: GenerateImageRequest): String
    suspend fun editImage(request: EditImageRequest): String

    suspend fun getBrandSettings(): BrandSettings
    suspend fun updateBrandSettings(settings: BrandSettings): BrandSettings

    suspend fun getOutgoingChannels(): List<OutgoingChannel>
    suspend fun createOutgoingChannel(request: SaveOutgoingChannelRequest): OutgoingChannel
    suspend fun updateOutgoingChannel(id: Long, request: SaveOutgoingChannelRequest): OutgoingChannel
    suspend fun deleteOutgoingChannel(id: Long)
    suspend fun testOutgoingChannel(id: Long): ChannelConnectionStatus

    suspend fun savePost(post: GeneratedPost): GeneratedPost
    suspend fun getPosts(): List<GeneratedPost>
    suspend fun getPost(id: Long): GeneratedPost
    suspend fun publishPost(postId: Long, outgoingChannelIds: List<Long>): List<PublishLog>
    suspend fun retryPublish(postId: Long): List<PublishLog>
}

data class LoginRequest(val usernameOrPhone: String, val password: String)
data class SaveCompetitorChannelRequest(
    val name: String,
    val platform: Platform,
    val link: String,
    val description: String,
    val isActive: Boolean
)

data class ManualCompetitorPostRequest(
    val channelId: Long,
    val platform: Platform,
    val text: String,
    val imageUrl: String?
)

data class GenerateTextRequest(
    val competitorPostId: Long?,
    val originalText: String,
    val brandSettings: BrandSettings
)

data class RewriteTextRequest(
    val text: String,
    val mode: RewriteMode,
    val brandSettings: BrandSettings
)

data class GenerateImageRequest(val prompt: String, val postText: String)
data class EditImageRequest(val imageUrl: String, val editPrompt: String)

data class SaveOutgoingChannelRequest(
    val name: String,
    val platform: Platform,
    val credentials: String,
    val channelIdentifier: String,
    val isActive: Boolean
)

object ApiPaths {
    const val LOGIN = "POST /auth/login"
    const val DASHBOARD = "GET /dashboard"
    const val COMPETITOR_CHANNELS = "GET|POST /competitor-channels"
    const val COMPETITOR_CHANNEL_BY_ID = "PUT|DELETE /competitor-channels/{id}"
    const val COMPETITOR_POSTS = "GET /competitor-posts"
    const val MANUAL_COMPETITOR_POST = "POST /competitor-posts/manual"
    const val COMPETITOR_POST_BY_ID = "GET /competitor-posts/{id}"
    const val GENERATE_TEXT = "POST /ai/generate-text"
    const val REWRITE_TEXT = "POST /ai/rewrite-text"
    const val GENERATE_IMAGE = "POST /ai/generate-image"
    const val EDIT_IMAGE = "POST /ai/edit-image"
    const val BRAND_SETTINGS = "GET|PUT /brand-settings"
    const val OUTGOING_CHANNELS = "GET|POST /outgoing-channels"
    const val OUTGOING_CHANNEL_BY_ID = "PUT|DELETE /outgoing-channels/{id}"
    const val TEST_OUTGOING_CHANNEL = "POST /outgoing-channels/{id}/test"
    const val POSTS = "GET|POST /posts"
    const val POST_BY_ID = "GET|PUT /posts/{id}"
    const val PUBLISH = "POST /posts/{id}/publish"
    const val RETRY = "POST /posts/{id}/retry-publish"
}
