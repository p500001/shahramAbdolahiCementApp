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
fun OutgoingChannelsScreen(viewModel: ChannelsViewModel, onBack: () -> Unit) {
    val state by viewModel.state.collectAsState()
    LaunchedEffect(Unit) { viewModel.loadOutgoing() }

    var name by remember { mutableStateOf("") }
    var identifier by remember { mutableStateOf("") }
    var credentials by remember { mutableStateOf("") }
    var platform by remember { mutableStateOf(Platform.TELEGRAM) }
    var isActive by remember { mutableStateOf(true) }

    Scaffold(topBar = { AppTopBar("کانال‌های خروجی برند", onBack) }) { padding ->
        LazyColumn(Modifier.padding(padding).fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                Card {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("افزودن کانال خروجی", fontWeight = FontWeight.Bold)
                        OutlinedTextField(name, { name = it }, label = { Text("نام کانال") }, modifier = Modifier.fillMaxWidth())
                        PlatformSelector(platform, onSelected = { platform = it })
                        OutlinedTextField(identifier, { identifier = it }, label = { Text("شناسه کانال یا chat_id") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(credentials, { credentials = it }, label = { Text("توکن یا اطلاعات اتصال") }, modifier = Modifier.fillMaxWidth())
                        Row { Checkbox(isActive, { isActive = it }); Text("فعال") }
                        Button(
                            onClick = {
                                viewModel.addOutgoing(name, platform, credentials, identifier, isActive)
                                name = ""; identifier = ""; credentials = ""
                            },
                            enabled = name.isNotBlank() && identifier.isNotBlank(),
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("ثبت کانال خروجی") }
                    }
                }
            }
            item { ErrorText(state.error) }
            item { if (!state.message.isNullOrBlank()) Text(state.message!!, color = MaterialTheme.colorScheme.primary) }
            items(state.outgoingChannels) { channel ->
                Card {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(channel.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("پلتفرم: ${channel.platform.faName}")
                        Text("شناسه: ${channel.channelIdentifier}")
                        Text("وضعیت اتصال: ${channel.status.faName} | فعال: ${if (channel.isActive) "بله" else "خیر"}")
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { viewModel.testOutgoing(channel.id) }) { Text("تست اتصال") }
                            TextButton(onClick = { viewModel.deleteOutgoing(channel.id) }) { Text("حذف") }
                        }
                    }
                }
            }
        }
    }
}
