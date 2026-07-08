package ir.abdolahi.cement.ui.posts

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.abdolahi.cement.domain.model.Platform
import ir.abdolahi.cement.ui.common.*

@Composable
fun CompetitorPostsScreen(
    viewModel: CompetitorPostsViewModel,
    onBack: () -> Unit,
    onConvert: (Long) -> Unit
) {
    val state by viewModel.state.collectAsState()
    var manualText by remember { mutableStateOf("") }
    var imageUrl by remember { mutableStateOf("") }
    var platform by remember { mutableStateOf(Platform.TELEGRAM) }

    LaunchedEffect(state.createdPostId) {
        state.createdPostId?.let(onConvert)
    }

    Scaffold(topBar = { AppTopBar("پست‌های رقیب", onBack) }) { padding ->
        LazyColumn(Modifier.padding(padding).fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                WarningCard("محتوای رقیب فقط برای ایده‌گیری استفاده می‌شود. قبل از انتشار، متن را بررسی و تأیید کنید.")
            }
            item {
                Card {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("ورود دستی پست رقیب", fontWeight = FontWeight.Bold)
                        PlatformSelector(platform, onSelected = { platform = it })
                        OutlinedTextField(manualText, { manualText = it }, label = { Text("متن پست رقیب") }, modifier = Modifier.fillMaxWidth(), minLines = 4)
                        OutlinedTextField(imageUrl, { imageUrl = it }, label = { Text("آدرس تصویر، اختیاری") }, modifier = Modifier.fillMaxWidth())
                        val channelId = state.channels.firstOrNull()?.id ?: 1L
                        Button(onClick = { viewModel.addManual(channelId, platform, manualText, imageUrl.ifBlank { null }) }, enabled = manualText.isNotBlank(), modifier = Modifier.fillMaxWidth()) {
                            Text("ثبت و تبدیل به پست عبدالهی سمنت")
                        }
                    }
                }
            }
            item { ErrorText(state.error) }
            if (state.isLoading) item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
            items(state.posts) { post ->
                Card {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(post.channelName, fontWeight = FontWeight.Bold)
                            StatusChip(post.platform.faName)
                        }
                        Text(post.originalText, maxLines = 5, overflow = TextOverflow.Ellipsis)
                        if (post.originalImageUrl != null) PlaceholderImageBox("تصویر پست رقیب: ${post.originalImageUrl}")
                        Text("تاریخ دریافت: ${post.receivedAt}")
                        Button(onClick = { onConvert(post.id) }, modifier = Modifier.fillMaxWidth()) { Text("تبدیل به پست عبدالهی سمنت") }
                    }
                }
            }
        }
    }
}
