package ir.abdolahi.cement.data.remote

import ir.abdolahi.cement.domain.model.*
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

class MockBackendApi : AbdolahiBackendApi {
    private var channelId = 10L
    private var competitorPostId = 100L
    private var generatedPostId = 1000L
    private var outgoingId = 200L
    private var logId = 5000L

    private val competitorChannels = mutableListOf(
        CompetitorChannel(1, "بازار سیمان شرق", Platform.TELEGRAM, "@cement_market", "نمونه کانال رقیب", ChannelConnectionStatus.CONNECTED, now(), true),
        CompetitorChannel(2, "پخش مصالح شهر", Platform.EITA, "eitaa.com/cement", "کانال نمونه برای تست", ChannelConnectionStatus.UNKNOWN, null, true)
    )

    private val competitorPosts = mutableListOf(
        CompetitorPost(
            id = 1,
            channelId = 1,
            channelName = "بازار سیمان شرق",
            platform = Platform.TELEGRAM,
            originalText = "فروش ویژه سیمان تیپ ۲ پاکتی؛ قیمت هر کیسه ۱۲۰,۰۰۰ تومان. ارسال فوری برای پروژه‌های ساختمانی. تماس با فروشنده.",
            originalImageUrl = null,
            receivedAt = now(),
            status = CompetitorPostStatus.NEW
        ),
        CompetitorPost(
            id = 2,
            channelId = 2,
            channelName = "پخش مصالح شهر",
            platform = Platform.EITA,
            originalText = "سیمان فله و پاکتی موجود شد. خرید عمده با قیمت همکاری. تحویل در محل پروژه.",
            originalImageUrl = null,
            receivedAt = now(),
            status = CompetitorPostStatus.NEW
        )
    )

    private val generatedPosts = mutableListOf<GeneratedPost>()
    private val outgoingChannels = mutableListOf(
        OutgoingChannel(1, "کانال اصلی تلگرام عبدالهی سمنت", Platform.TELEGRAM, "BOT_TOKEN_HERE", "@abdolahicement", ChannelConnectionStatus.CONNECTED, true),
        OutgoingChannel(2, "واتساپ فروش", Platform.WHATSAPP, "WHATSAPP_CLOUD_TOKEN", "+989120000000", ChannelConnectionStatus.NEEDS_RECONNECT, false)
    )
    private val publishLogs = mutableListOf<PublishLog>()
    private var brandSettings = BrandSettings(
        phone = "09120000000",
        address = "تهران، بازار مصالح ساختمانی",
        defaultFooter = "برای قیمت روز، موجودی و ثبت سفارش با عبدالهی سمنت تماس بگیرید.",
        defaultHashtags = "#عبدالهی_سمنت #سیمان #مصالح #ساختمان #قیمت_سیمان",
        tone = "فروشگاهی"
    )

    override suspend fun login(request: LoginRequest): AuthToken {
        delay(350)
        require(request.usernameOrPhone.isNotBlank()) { "شماره موبایل یا نام کاربری را وارد کنید." }
        require(request.password.isNotBlank()) { "رمز عبور را وارد کنید." }
        return AuthToken("mock-token-${request.usernameOrPhone}-${System.currentTimeMillis()}")
    }

    override suspend fun getDashboard(): DashboardSummary {
        delay(150)
        return DashboardSummary(
            newCompetitorPosts = competitorPosts.count { it.status == CompetitorPostStatus.NEW },
            waitingConversion = competitorPosts.count { it.status == CompetitorPostStatus.WAITING_CONVERSION },
            readyTextEdit = generatedPosts.count { it.status == GeneratedPostStatus.DRAFT_TEXT },
            readyImage = generatedPosts.count { it.status == GeneratedPostStatus.IMAGE_READY },
            readyPublish = generatedPosts.count { it.status == GeneratedPostStatus.READY_TO_PUBLISH },
            published = generatedPosts.count { it.status == GeneratedPostStatus.PUBLISHED },
            publishErrors = publishLogs.count { it.status == GeneratedPostStatus.PUBLISH_ERROR }
        )
    }

    override suspend fun getCompetitorChannels(): List<CompetitorChannel> = competitorChannels.also { delay(100) }

    override suspend fun createCompetitorChannel(request: SaveCompetitorChannelRequest): CompetitorChannel {
        delay(200)
        val channel = CompetitorChannel(++channelId, request.name, request.platform, request.link, request.description, ChannelConnectionStatus.UNKNOWN, null, request.isActive)
        competitorChannels += channel
        return channel
    }

    override suspend fun updateCompetitorChannel(id: Long, request: SaveCompetitorChannelRequest): CompetitorChannel {
        delay(200)
        val index = competitorChannels.indexOfFirst { it.id == id }
        require(index >= 0) { "کانال پیدا نشد." }
        val updated = competitorChannels[index].copy(
            name = request.name,
            platform = request.platform,
            link = request.link,
            description = request.description,
            isActive = request.isActive
        )
        competitorChannels[index] = updated
        return updated
    }

    override suspend fun deleteCompetitorChannel(id: Long) {
        delay(150)
        competitorChannels.removeAll { it.id == id }
    }

    override suspend fun getCompetitorPosts(): List<CompetitorPost> = competitorPosts.sortedByDescending { it.id }.also { delay(120) }

    override suspend fun createManualCompetitorPost(request: ManualCompetitorPostRequest): CompetitorPost {
        delay(200)
        val channel = competitorChannels.firstOrNull { it.id == request.channelId }
        val post = CompetitorPost(
            id = ++competitorPostId,
            channelId = request.channelId,
            channelName = channel?.name ?: "ورود دستی",
            platform = request.platform,
            originalText = request.text,
            originalImageUrl = request.imageUrl,
            receivedAt = now(),
            status = CompetitorPostStatus.NEW
        )
        competitorPosts += post
        return post
    }

    override suspend fun getCompetitorPost(id: Long): CompetitorPost {
        delay(120)
        return competitorPosts.first { it.id == id }
    }

    override suspend fun generateText(request: GenerateTextRequest): GeneratedPost {
        delay(500)
        val text = buildBrandPost(request.originalText, request.brandSettings)
        val post = GeneratedPost(
            id = ++generatedPostId,
            competitorPostId = request.competitorPostId,
            originalText = request.originalText,
            generatedText = text,
            finalText = text,
            imagePrompt = Prompts.IMAGE_PROMPT,
            generatedImageUrl = null,
            selectedImageUrl = null,
            status = GeneratedPostStatus.DRAFT_TEXT,
            createdAt = now(),
            updatedAt = now()
        )
        generatedPosts += post
        return post
    }

    override suspend fun rewriteText(request: RewriteTextRequest): String {
        delay(450)
        val footer = request.brandSettings.defaultFooter
        val hashtags = request.brandSettings.defaultHashtags
        return when (request.mode) {
            RewriteMode.REGENERATE -> buildBrandPost(request.text, request.brandSettings)
            RewriteMode.SHORTER -> "عبدالهی سمنت\nسیمان و مصالح ساختمانی با قیمت روز و امکان خرید عمده.\n$footer\n$hashtags"
            RewriteMode.FORMAL -> request.text.replace("خرید", "ثبت سفارش").replace("پیام بدهید", "با واحد فروش هماهنگ فرمایید")
            RewriteMode.SELLING -> request.text + "\n\n✅ موجودی آماده ارسال\n✅ مناسب پروژه و خرید عمده\n✅ مشاوره سریع قبل از سفارش"
        }
    }

    override suspend fun generateImage(request: GenerateImageRequest): String {
        delay(650)
        return "mock-ai-image://${Random.nextInt(1000, 9999)}?prompt=${request.prompt.take(40)}"
    }

    override suspend fun editImage(request: EditImageRequest): String {
        delay(550)
        return request.imageUrl + "&edited=true"
    }

    override suspend fun getBrandSettings(): BrandSettings = brandSettings.also { delay(100) }

    override suspend fun updateBrandSettings(settings: BrandSettings): BrandSettings {
        delay(180)
        brandSettings = settings.copy(brandName = "عبدالهی سمنت")
        return brandSettings
    }

    override suspend fun getOutgoingChannels(): List<OutgoingChannel> = outgoingChannels.sortedByDescending { it.id }.also { delay(120) }

    override suspend fun createOutgoingChannel(request: SaveOutgoingChannelRequest): OutgoingChannel {
        delay(220)
        val channel = OutgoingChannel(++outgoingId, request.name, request.platform, request.credentials, request.channelIdentifier, ChannelConnectionStatus.UNKNOWN, request.isActive)
        outgoingChannels += channel
        return channel
    }

    override suspend fun updateOutgoingChannel(id: Long, request: SaveOutgoingChannelRequest): OutgoingChannel {
        delay(220)
        val index = outgoingChannels.indexOfFirst { it.id == id }
        require(index >= 0) { "کانال خروجی پیدا نشد." }
        val updated = outgoingChannels[index].copy(
            name = request.name,
            platform = request.platform,
            credentials = request.credentials,
            channelIdentifier = request.channelIdentifier,
            isActive = request.isActive
        )
        outgoingChannels[index] = updated
        return updated
    }

    override suspend fun deleteOutgoingChannel(id: Long) {
        delay(150)
        outgoingChannels.removeAll { it.id == id }
    }

    override suspend fun testOutgoingChannel(id: Long): ChannelConnectionStatus {
        delay(300)
        val index = outgoingChannels.indexOfFirst { it.id == id }
        require(index >= 0) { "کانال پیدا نشد." }
        val status = if (outgoingChannels[index].credentials.isBlank()) ChannelConnectionStatus.NEEDS_RECONNECT else ChannelConnectionStatus.CONNECTED
        outgoingChannels[index] = outgoingChannels[index].copy(status = status)
        return status
    }

    override suspend fun savePost(post: GeneratedPost): GeneratedPost {
        delay(120)
        val normalized = post.copy(updatedAt = now())
        val index = generatedPosts.indexOfFirst { it.id == post.id }
        if (index >= 0) generatedPosts[index] = normalized else generatedPosts += normalized
        return normalized
    }

    override suspend fun getPosts(): List<GeneratedPost> = generatedPosts.sortedByDescending { it.id }.also { delay(120) }

    override suspend fun getPost(id: Long): GeneratedPost {
        delay(100)
        return generatedPosts.first { it.id == id }
    }

    override suspend fun publishPost(postId: Long, outgoingChannelIds: List<Long>): List<PublishLog> {
        delay(600)
        val results = outgoingChannelIds.map { channelId ->
            val channel = outgoingChannels.first { it.id == channelId }
            val status = when {
                !channel.isActive -> GeneratedPostStatus.NEEDS_MANUAL_SEND
                channel.status == ChannelConnectionStatus.NEEDS_RECONNECT -> GeneratedPostStatus.NEEDS_RECONNECT
                channel.credentials.isBlank() -> GeneratedPostStatus.PUBLISH_ERROR
                else -> GeneratedPostStatus.PUBLISHED
            }
            PublishLog(
                id = ++logId,
                postId = postId,
                outgoingChannelId = channelId,
                platform = channel.platform,
                status = status,
                errorMessage = if (status == GeneratedPostStatus.PUBLISHED) null else "اتصال ${channel.platform.faName} نیاز به بررسی دارد.",
                publishedAt = if (status == GeneratedPostStatus.PUBLISHED) now() else null
            )
        }
        publishLogs += results
        val finalStatus = if (results.all { it.status == GeneratedPostStatus.PUBLISHED }) GeneratedPostStatus.PUBLISHED else GeneratedPostStatus.PUBLISH_ERROR
        generatedPosts.indexOfFirst { it.id == postId }.takeIf { it >= 0 }?.let { index ->
            generatedPosts[index] = generatedPosts[index].copy(status = finalStatus, updatedAt = now())
        }
        return results
    }

    override suspend fun retryPublish(postId: Long): List<PublishLog> {
        val targets = publishLogs.filter { it.postId == postId && it.status != GeneratedPostStatus.PUBLISHED }.map { it.outgoingChannelId }.distinct()
        return publishPost(postId, targets)
    }

    private fun buildBrandPost(input: String, settings: BrandSettings): String {
        val cleaned = input
            .replace(Regex("(?i)(رقیب|فروشنده|بازار سیمان شرق|پخش مصالح شهر)"), "")
            .replace("  ", " ")
        val price = Regex("[۰-۹0-9][۰-۹0-9,٬٫.\\s]*(تومان|ریال)?").find(cleaned)?.value?.trim()
        val priceLine = if (price.isNullOrBlank()) "قیمت: قابل استعلام و ویرایش" else "قیمت پیشنهادی: $price — قابل ویرایش"
        val product = when {
            cleaned.contains("فله") -> "سیمان فله و مصالح ساختمانی"
            cleaned.contains("پاکتی") -> "سیمان پاکتی"
            else -> "سیمان و مصالح ساختمانی"
        }
        return """
            عبدالهی سمنت

            $product با کیفیت مطمئن و شرایط مناسب برای پروژه‌های ساختمانی و خرید عمده آماده تأمین است.

            $priceLine
            ارسال و هماهنگی سفارش بر اساس موجودی روز انجام می‌شود.

            ${settings.defaultFooter}
            تماس: ${settings.phone.ifBlank { "[شماره تماس را وارد کنید]" }}

            ${settings.defaultHashtags}
        """.trimIndent()
    }

    private fun now(): String = SimpleDateFormat("yyyy/MM/dd HH:mm", Locale("fa", "IR")).format(Date())
}
