package ir.abdolahi.cement.ui.channels

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ir.abdolahi.cement.domain.model.Platform
import ir.abdolahi.cement.ui.common.*

@Composable
fun CompetitorChannelsScreen(viewModel: ChannelsViewModel, onBack: () -> Unit) {
    val state by viewModel.state.collectAsState()
    LaunchedEffect(Unit) { viewModel.loadCompetitors() }

    var name by remember { mutableStateOf("") }
    var link by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var platform by remember { mutableStateOf(Platform.TELEGRAM) }
    var isActive by remember { mutableStateOf(true) }

    Scaffold(topBar = { AppTopBar("مدیریت کانال‌های رقیب", onBack) }) { padding ->
        LazyColumn(Modifier.padding(padding).fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                Card {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("افزودن کانال رقیب", fontWeight = FontWeight.Bold)
                        OutlinedTextField(name, { name = it }, label = { Text("نام کانال") }, modifier = Modifier.fillMaxWidth())
                        PlatformSelector(platform, onSelected = { platform = it })
                        OutlinedTextField(link, { link = it }, label = { Text("لینک یا شناسه کانال") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(description, { description = it }, label = { Text("توضیحات") }, modifier = Modifier.fillMaxWidth())
                        Row { Checkbox(isActive, { isActive = it }); Text("فعال") }
                        Button(
                            onClick = {
                                viewModel.addCompetitor(name, platform, link, description, isActive)
                                name = ""; link = ""; description = ""
                            },
                            enabled = name.isNotBlank() && link.isNotBlank(),
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("ثبت کانال رقیب") }
                    }
                }
            }
            item { ErrorText(state.error) }
            if (state.isLoading) item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
            items(state.competitorChannels) { channel ->
                Card {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(channel.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("پلتفرم: ${channel.platform.faName}")
                        Text("شناسه: ${channel.link}")
                        Text("وضعیت: ${channel.status.faName} | فعال: ${if (channel.isActive) "بله" else "خیر"}")
                        Text("آخرین دریافت محتوا: ${channel.lastFetchedAt ?: "ثبت نشده"}")
                        if (channel.description.isNotBlank()) Text(channel.description)
                        TextButton(onClick = { viewModel.deleteCompetitor(channel.id) }) { Text("حذف") }
                    }
                }
            }
        }
    }
}
