package ir.abdolahi.cement.data.repository

import ir.abdolahi.cement.data.local.GeneratedPostDao
import ir.abdolahi.cement.data.local.asDomainFlow
import ir.abdolahi.cement.data.local.toDomain
import ir.abdolahi.cement.data.local.toEntity
import ir.abdolahi.cement.data.remote.*
import ir.abdolahi.cement.domain.model.*
import kotlinx.coroutines.flow.Flow

class ContentRepository(
    private val api: AbdolahiBackendApi,
    private val generatedPostDao: GeneratedPostDao
) {
    val localHistory: Flow<List<GeneratedPost>> = generatedPostDao.observeAll().asDomainFlow()

    suspend fun dashboard(): DashboardSummary = api.getDashboard()

    suspend fun competitorChannels(): List<CompetitorChannel> = api.getCompetitorChannels()
    suspend fun createCompetitorChannel(request: SaveCompetitorChannelRequest) = api.createCompetitorChannel(request)
    suspend fun deleteCompetitorChannel(id: Long) = api.deleteCompetitorChannel(id)

    suspend fun competitorPosts(): List<CompetitorPost> = api.getCompetitorPosts()
    suspend fun competitorPost(id: Long): CompetitorPost = api.getCompetitorPost(id)
    suspend fun createManualPost(request: ManualCompetitorPostRequest) = api.createManualCompetitorPost(request)

    suspend fun brandSettings(): BrandSettings = api.getBrandSettings()
    suspend fun updateBrandSettings(settings: BrandSettings) = api.updateBrandSettings(settings)

    suspend fun generateText(request: GenerateTextRequest): GeneratedPost {
        val post = api.generateText(request)
        generatedPostDao.upsert(post.toEntity())
        return post
    }

    suspend fun rewriteText(request: RewriteTextRequest): String = api.rewriteText(request)

    suspend fun generateImage(request: GenerateImageRequest): String = api.generateImage(request)
    suspend fun editImage(request: EditImageRequest): String = api.editImage(request)

    suspend fun saveGeneratedPost(post: GeneratedPost): GeneratedPost {
        val saved = api.savePost(post)
        generatedPostDao.upsert(saved.toEntity())
        return saved
    }

    suspend fun getGeneratedPost(id: Long): GeneratedPost? = generatedPostDao.getById(id)?.toDomain() ?: runCatching { api.getPost(id) }.getOrNull()

    suspend fun outgoingChannels(): List<OutgoingChannel> = api.getOutgoingChannels()
    suspend fun createOutgoingChannel(request: SaveOutgoingChannelRequest) = api.createOutgoingChannel(request)
    suspend fun deleteOutgoingChannel(id: Long) = api.deleteOutgoingChannel(id)
    suspend fun testOutgoingChannel(id: Long) = api.testOutgoingChannel(id)

    suspend fun publish(postId: Long, targets: List<Long>): List<PublishLog> = api.publishPost(postId, targets)
    suspend fun retryPublish(postId: Long): List<PublishLog> = api.retryPublish(postId)
}
