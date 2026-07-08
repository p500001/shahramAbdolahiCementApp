package ir.abdolahi.cement.ui.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ir.abdolahi.cement.ui.common.*

@Composable
fun BrandSettingsScreen(viewModel: BrandSettingsViewModel, onBack: () -> Unit) {
    val state by viewModel.state.collectAsState()
    Scaffold(topBar = { AppTopBar("تنظیمات برند", onBack) }) { padding ->
        if (state.isLoading) LoadingBox() else {
            Column(Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                ErrorText(state.error)
                if (!state.message.isNullOrBlank()) Text(state.message!!, color = MaterialTheme.colorScheme.primary)
                val s = state.settings
                OutlinedTextField(s.brandName, { }, label = { Text("نام برند") }, readOnly = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(s.phone, { viewModel.update(s.copy(phone = it)) }, label = { Text("شماره تماس") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(s.address, { viewModel.update(s.copy(address = it)) }, label = { Text("آدرس") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(s.defaultFooter, { viewModel.update(s.copy(defaultFooter = it)) }, label = { Text("متن ثابت انتهای پست") }, modifier = Modifier.fillMaxWidth(), minLines = 3)
                OutlinedTextField(s.defaultHashtags, { viewModel.update(s.copy(defaultHashtags = it)) }, label = { Text("هشتگ‌های ثابت") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                OutlinedTextField(s.logoUrl.orEmpty(), { viewModel.update(s.copy(logoUrl = it.ifBlank { null })) }, label = { Text("لوگو / آدرس فایل") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(s.brandColor, { viewModel.update(s.copy(brandColor = it)) }, label = { Text("رنگ برند") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(s.tone, { viewModel.update(s.copy(tone = it)) }, label = { Text("لحن پیش‌فرض: رسمی، فروشگاهی، صمیمی، کوتاه، تبلیغاتی") }, modifier = Modifier.fillMaxWidth())
                Button(onClick = viewModel::save, Modifier.fillMaxWidth()) { Text("ذخیره تنظیمات برند") }
            }
        }
    }
}
