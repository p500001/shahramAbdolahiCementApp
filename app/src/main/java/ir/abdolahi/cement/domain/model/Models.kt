package ir.abdolahi.cement.domain.model

enum class Platform(val faName: String) {
    TELEGRAM("تلگرام"),
    BALE("بله"),
    WHATSAPP("واتساپ"),
    EITA("ایتا"),
    RUBIKA("روبیکا")
}

enum class CompetitorPostStatus(val faName: String) {
    NEW("جدید"),
    WAITING_CONVERSION("در انتظار تبدیل"),
    CONVERTED("تبدیل‌شده"),
    ARCHIVED("آرشیو")
}

enum class GeneratedPostStatus(val faName: String) {
    DRAFT_TEXT("آماده ویرایش متن"),
    IMAGE_READY("آماده تصویر"),
    READY_TO_PUBLISH("آماده انتشار"),
    PUBLISHING("در حال ارسال"),
    PUBLISHED("منتشر شد"),
    PUBLISH_ERROR("خطا در ارسال"),
    NEEDS_RECONNECT("نیازمند اتصال مجدد"),
    NEEDS_MANUAL_SEND("نیازمند ارسال دستی")
}

enum class ChannelConnectionStatus(val faName: String) {
    CONNECTED("متصل"),
    DISCONNECTED("قطع"),
    NEEDS_RECONNECT("نیازمند اتصال مجدد"),
    UNKNOWN("نامشخص")
}

enum class RewriteMode(val faName: String) {
    REGENERATE("تولید مجدد"),
    SHORTER("کوتاه‌تر کن"),
    FORMAL("رسمی‌تر کن"),
    SELLING("فروشنده‌تر کن")
}

data class AuthToken(val token: String)

data class DashboardSummary(
    val newCompetitorPosts: Int,
    val waitingConversion: Int,
    val readyTextEdit: Int,
    val readyImage: Int,
    val readyPublish: Int,
    val published: Int,
    val publishErrors: Int
)

data class CompetitorChannel(
    val id: Long,
    val name: String,
    val platform: Platform,
    val link: String,
    val description: String,
    val status: ChannelConnectionStatus,
    val lastFetchedAt: String?,
    val isActive: Boolean
)

data class CompetitorPost(
    val id: Long,
    val channelId: Long,
    val channelName: String,
    val platform: Platform,
    val originalText: String,
    val originalImageUrl: String?,
    val receivedAt: String,
    val status: CompetitorPostStatus
)

data class GeneratedPost(
    val id: Long,
    val competitorPostId: Long?,
    val originalText: String,
    val generatedText: String,
    val finalText: String,
    val imagePrompt: String,
    val generatedImageUrl: String?,
    val selectedImageUrl: String?,
    val status: GeneratedPostStatus,
    val createdAt: String,
    val updatedAt: String
)

data class OutgoingChannel(
    val id: Long,
    val name: String,
    val platform: Platform,
    val credentials: String,
    val channelIdentifier: String,
    val status: ChannelConnectionStatus,
    val isActive: Boolean
)

data class PublishLog(
    val id: Long,
    val postId: Long,
    val outgoingChannelId: Long,
    val platform: Platform,
    val status: GeneratedPostStatus,
    val errorMessage: String?,
    val publishedAt: String?
)

data class BrandSettings(
    val brandName: String = "عبدالهی سمنت",
    val phone: String = "",
    val address: String = "",
    val defaultFooter: String = "برای قیمت روز و ثبت سفارش پیام بدهید.",
    val defaultHashtags: String = "#عبدالهی_سمنت #سیمان #مصالح_ساختمانی #قیمت_روز_سیمان",
    val logoUrl: String? = null,
    val brandColor: String = "#4B3A2A",
    val tone: String = "فروشگاهی"
)

object Prompts {
    const val TEXT_PROMPT_TEMPLATE = """متن زیر از کانال رقیب آمده است. آن را کپی نکن. فقط موضوع، محصول، پیشنهاد فروش و اطلاعات مهم را استخراج کن و یک پست جدید برای برند "عبدالهی سمنت" بنویس.

قوانین:
1. نام برند خروجی حتماً "عبدالهی سمنت" باشد.
2. نام برند رقیب یا هر برند دیگر را حذف کن.
3. متن باید جدید، بازنویسی‌شده و غیرکپی باشد.
4. لحن متن باید حرفه‌ای، فروشگاهی و مناسب مصالح ساختمانی باشد.
5. اگر قیمت در متن وجود دارد، آن را حفظ کن ولی طوری بنویس که قابل ویرایش باشد.
6. متن باید کوتاه، واضح و مناسب انتشار در شبکه‌های اجتماعی باشد.
7. در پایان دعوت به اقدام بنویس.
8. چند هشتگ مرتبط اضافه کن.

متن ورودی:
[متن پست رقیب]

خروجی را فقط به شکل متن نهایی پست بده."""

    const val IMAGE_PROMPT = """یک تصویر تبلیغاتی حرفه‌ای برای برند "عبدالهی سمنت" بساز. موضوع تصویر فروش سیمان و مصالح ساختمانی است. تصویر باید حس اعتماد، کیفیت، پروژه ساختمانی و خرید عمده را منتقل کند. فضای تصویر صنعتی و ساختمانی باشد. از المان‌های کیسه سیمان، کارگاه ساختمانی، کامیون حمل مصالح و رنگ‌بندی رسمی استفاده شود. تصویر برای انتشار در شبکه‌های اجتماعی مناسب باشد. تصویر نباید شلوغ باشد و باید برای پست تبلیغاتی موبایل مناسب باشد."""
}
