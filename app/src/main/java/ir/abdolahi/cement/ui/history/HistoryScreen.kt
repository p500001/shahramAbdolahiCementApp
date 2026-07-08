package ir.abdolahi.cement.ui.history

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ir.abdolahi.cement.ui.common.*

@Composable
fun HistoryScreen(viewModel: HistoryViewModel, onBack: () -> Unit) {
    val posts by viewModel.posts.collectAsState()
    Scaffold(topBar = { AppTopBar("تاریخچه پست‌ها", onBack) }) { padding ->
        LazyColumn(Modifier.padding(padding).fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (posts.isEmpty()) item { Text("هنوز پستی ذخیره نشده است.") }
            items(posts) { post ->
                Card {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("پست #${post.id}", fontWeight = FontWeight.Bold)
                            StatusChip(post.status.faName)
                        }
                        Text("متن اصلی رقیب:", fontWeight = FontWeight.Bold)
                        Text(post.originalText, maxLines = 3, overflow = TextOverflow.Ellipsis)
                        Text("متن نهایی:", fontWeight = FontWeight.Bold)
                        Text(post.finalText, maxLines = 5, overflow = TextOverflow.Ellipsis)
                        Text("تصویر: ${post.selectedImageUrl ?: post.generatedImageUrl ?: "ندارد"}")
                        Text("ایجاد: ${post.createdAt} | به‌روزرسانی: ${post.updatedAt}")
                    }
                }
            }
        }
    }
}
