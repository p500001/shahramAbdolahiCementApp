package ir.abdolahi.cement.ui.wizard

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ir.abdolahi.cement.domain.model.GeneratedPostStatus
import ir.abdolahi.cement.domain.model.RewriteMode
import ir.abdolahi.cement.ui.common.*

@Composable
fun PostWizardScreen(
    competitorPostId: Long,
    viewModel: PostWizardViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    LaunchedEffect(competitorPostId) { viewModel.load(competitorPostId) }

    Scaffold(topBar = { AppTopBar("Wizard تولید و انتشار", onBack) }) { padding ->
        if (state.isLoading) {
            LoadingBox()
        } else {
            Column(
                Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                WizardHeader(state.step)
                ErrorText(state.error)
                if (state.isBusy) LinearProgressIndicator(Modifier.fillMaxWidth())
                when (state.step) {
                    WizardStep.SelectPost -> SelectPostStep(state, viewModel)
                    WizardStep.GenerateText -> GenerateTextStep(state, viewModel)
                    WizardStep.EditText -> EditTextStep(state, viewModel)
                    WizardStep.Image -> ImageStep(state, viewModel)
                    WizardStep.Preview -> PreviewStep(state, viewModel)
                    WizardStep.Publish -> PublishStep(state, viewModel)
                }
            }
        }
    }
}

@Composable
private fun WizardHeader(step: WizardStep) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("مرحله ${step.index} از 6: ${step.title}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        LinearProgressIndicator(progress = { step.index / 6f }, modifier = Modifier.fillMaxWidth())
    }
}

@Composable
private fun SelectPostStep(state: PostWizardUiState, viewModel: PostWizardViewModel) {
    val post = state.competitorPost ?: return
    WarningCard("محتوای رقیب فقط برای ایده‌گیری استفاده می‌شود. قبل از انتشار، متن را بررسی و تأیید کنید.")
    Card {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("منبع: ${post.channelName} | ${post.platform.faName}", fontWeight = FontWeight.Bold)
            Text(post.originalText)
            Text("تاریخ دریافت: ${post.receivedAt}")
            if (post.originalImageUrl != null) PlaceholderImageBox("تصویر رقیب: ${post.originalImageUrl}")
        }
    }
    Button(onClick = { viewModel.setStep(WizardStep.GenerateText) }, Modifier.fillMaxWidth()) { Text("مرحله بعد: تولید متن") }
}

@Composable
private fun GenerateTextStep(state: PostWizardUiState, viewModel: PostWizardViewModel) {
    Text("متن رقیب به بک‌اند ارسال می‌شود و بک‌اند با GPT یک متن اختصاصی برای عبدالهی سمنت می‌سازد.")
    OutlinedTextField(
        value = state.competitorPost?.originalText.orEmpty(),
        onValueChange = {},
        label = { Text("متن ورودی") },
        readOnly = true,
        modifier = Modifier.fillMaxWidth(),
        minLines = 5
    )
    Button(onClick = viewModel::generateText, enabled = !state.isBusy, modifier = Modifier.fillMaxWidth()) { Text("تولید متن با GPT") }
    OutlinedButton(onClick = { viewModel.setStep(WizardStep.SelectPost) }, Modifier.fillMaxWidth()) { Text("مرحله قبل") }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EditTextStep(state: PostWizardUiState, viewModel: PostWizardViewModel) {
    OutlinedTextField(
        value = state.editableText,
        onValueChange = viewModel::updateEditableText,
        label = { Text("متن نهایی قابل ویرایش؛ قیمت، شماره تماس، محصول و هشتگ‌ها را تغییر دهید") },
        modifier = Modifier.fillMaxWidth(),
        minLines = 12
    )
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        AssistChip(onClick = { viewModel.rewrite(RewriteMode.REGENERATE) }, label = { Text("تولید مجدد متن") })
        AssistChip(onClick = { viewModel.rewrite(RewriteMode.SHORTER) }, label = { Text("کوتاه‌تر کن") })
        AssistChip(onClick = { viewModel.rewrite(RewriteMode.FORMAL) }, label = { Text("رسمی‌تر کن") })
        AssistChip(onClick = { viewModel.rewrite(RewriteMode.SELLING) }, label = { Text("فروشنده‌تر کن") })
    }
    Button(onClick = viewModel::saveTextAndGoImage, Modifier.fillMaxWidth()) { Text("مرحله بعد: تصویر") }
    OutlinedButton(onClick = { viewModel.setStep(WizardStep.GenerateText) }, Modifier.fillMaxWidth()) { Text("مرحله قبل") }
}

@Composable
private fun ImageStep(state: PostWizardUiState, viewModel: PostWizardViewModel) {
    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        viewModel.selectGalleryImage(uri?.toString())
    }
    var editPrompt by remember { mutableStateOf("نور تصویر را بهتر کن و فضای صنعتی را واضح‌تر نشان بده") }

    OutlinedTextField(
        value = state.imagePrompt,
        onValueChange = viewModel::updateImagePrompt,
        label = { Text("پرامپت تصویر") },
        modifier = Modifier.fillMaxWidth(),
        minLines = 6
    )
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(onClick = viewModel::generateImage, enabled = !state.isBusy) { Text("تولید تصویر با AI") }
        OutlinedButton(onClick = { imagePicker.launch("image/*") }) { Text("انتخاب از گالری") }
    }
    OutlinedTextField(editPrompt, { editPrompt = it }, label = { Text("دستور ویرایش تصویر با AI") }, modifier = Modifier.fillMaxWidth())
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(onClick = { viewModel.editImage(editPrompt) }, enabled = state.finalImageUrl != null) { Text("ویرایش تصویر") }
        TextButton(onClick = viewModel::removeImage, enabled = state.finalImageUrl != null) { Text("حذف تصویر") }
    }
    PlaceholderImageBox(state.finalImageUrl ?: "هنوز تصویر انتخاب یا تولید نشده است.")
    Button(onClick = viewModel::goPreview, Modifier.fillMaxWidth()) { Text("مرحله بعد: پیش‌نمایش") }
    OutlinedButton(onClick = { viewModel.setStep(WizardStep.EditText) }, Modifier.fillMaxWidth()) { Text("مرحله قبل") }
}

@Composable
private fun PreviewStep(state: PostWizardUiState, viewModel: PostWizardViewModel) {
    Card {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("پیش‌نمایش پست نهایی", fontWeight = FontWeight.Bold)
            Text("برند: عبدالهی سمنت")
            Text(state.editableText)
            PlaceholderImageBox(state.finalImageUrl ?: "بدون تصویر")
        }
    }
    SectionTitle("مقصدهای انتشار")
    state.outgoingChannels.forEach { channel ->
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Column {
                Text(channel.name, fontWeight = FontWeight.Bold)
                Text("${channel.platform.faName} | ${channel.status.faName}")
            }
            Checkbox(checked = channel.id in state.selectedOutgoingIds, onCheckedChange = { viewModel.toggleOutgoing(channel.id) })
        }
    }
    Button(onClick = viewModel::publish, Modifier.fillMaxWidth()) { Text("انتشار") }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(onClick = { viewModel.setStep(WizardStep.EditText) }, modifier = Modifier.weight(1f)) { Text("ویرایش متن") }
        OutlinedButton(onClick = { viewModel.setStep(WizardStep.Image) }, modifier = Modifier.weight(1f)) { Text("ویرایش تصویر") }
    }
}

@Composable
private fun PublishStep(state: PostWizardUiState, viewModel: PostWizardViewModel) {
    Text("وضعیت انتشار برای هر مقصد:", fontWeight = FontWeight.Bold)
    if (state.isBusy) Text("در حال ارسال هم‌زمان...")
    state.publishLogs.forEach { log ->
        Card {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("${log.platform.faName}: ${log.status.faName}", fontWeight = FontWeight.Bold)
                if (!log.errorMessage.isNullOrBlank()) Text(log.errorMessage, color = MaterialTheme.colorScheme.error)
                if (!log.publishedAt.isNullOrBlank()) Text("زمان انتشار: ${log.publishedAt}")
            }
        }
    }
    if (state.publishLogs.isNotEmpty() && state.publishLogs.any { it.status != GeneratedPostStatus.PUBLISHED }) {
        OutlinedButton(onClick = viewModel::publish, Modifier.fillMaxWidth()) { Text("تلاش مجدد برای انتشار") }
    }
    OutlinedButton(onClick = { viewModel.setStep(WizardStep.Preview) }, Modifier.fillMaxWidth()) { Text("بازگشت به پیش‌نمایش") }
}
