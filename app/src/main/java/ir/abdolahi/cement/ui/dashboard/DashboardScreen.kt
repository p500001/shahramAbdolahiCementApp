package ir.abdolahi.cement.ui.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ir.abdolahi.cement.ui.common.*

@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel,
    onCompetitorChannels: () -> Unit,
    onCompetitorPosts: () -> Unit,
    onOutgoingChannels: () -> Unit,
    onHistory: () -> Unit,
    onSettings: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    Scaffold(topBar = { AppTopBar("داشبورد عبدالهی سمنت") }) { padding ->
        if (state.isLoading) {
            LoadingBox()
        } else {
            LazyColumn(
                modifier = Modifier.padding(padding).fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item { ErrorText(state.error) }
                val summary = state.summary
                if (summary != null) {
                    item { StatCard("پست‌های جدید دریافت‌شده از کانال‌های رقیب", summary.newCompetitorPosts) }
                    item { StatCard("پست‌های در انتظار تبدیل", summary.waitingConversion) }
                    item { StatCard("پست‌های آماده ویرایش", summary.readyTextEdit) }
                    item { StatCard("پست‌های آماده تصویر", summary.readyImage) }
                    item { StatCard("پست‌های آماده انتشار", summary.readyPublish) }
                    item { StatCard("پست‌های منتشرشده", summary.published) }
                    item { StatCard("خطاهای انتشار", summary.publishErrors) }
                }
                item { SectionTitle("عملیات سریع") }
                item { Button(onClick = onCompetitorPosts, Modifier.fillMaxWidth()) { Text("پست‌های رقیب و Wizard تولید محتوا") } }
                item { OutlinedButton(onClick = onCompetitorChannels, Modifier.fillMaxWidth()) { Text("مدیریت کانال‌های رقیب") } }
                item { OutlinedButton(onClick = onOutgoingChannels, Modifier.fillMaxWidth()) { Text("مدیریت کانال‌های خروجی برند") } }
                item { OutlinedButton(onClick = onHistory, Modifier.fillMaxWidth()) { Text("تاریخچه پست‌ها") } }
                item { OutlinedButton(onClick = onSettings, Modifier.fillMaxWidth()) { Text("تنظیمات برند") } }
            }
        }
    }
}
