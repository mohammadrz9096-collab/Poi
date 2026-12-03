package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SettingsEthernet
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.AiNetworkSettings
import com.example.model.AiProviderId
import com.example.model.CouncilItemStatus
import com.example.model.MultiAiCouncilState
import com.example.util.PersianTextNormalizer.fa

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MultiAiCouncilPanel(
    aiSettings: AiNetworkSettings,
    selectedProviders: Set<AiProviderId>,
    councilState: MultiAiCouncilState,
    isAudioPlaying: Boolean,
    activeAudioKey: String?,
    onToggleProvider: (AiProviderId) -> Unit,
    onSelectAllReady: () -> Unit,
    onAskCouncil: (String) -> Unit,
    onClearCouncil: () -> Unit,
    onOpenNetworkSettings: () -> Unit,
    onToggleTts: (String, String) -> Unit
) {
    var questionInput by remember { mutableStateOf(councilState.question) }
    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current

    val samplePrompts = listOf(
        "بیت «به نام کردگارِ هفت افلاک / که پیدا کرد آدم از کفی خاک» را از نظر آرایه‌ها، نهاد و مفعول و پیام فکری کامل تحلیل کن.",
        "تفاوت «را» مفعولی با «را» فک اضافه و «را» به معنای برای در اشعار حافظ و سعدی چیست؟",
        "تفاوت ایهام، ایهام تناسب و حسن تعلیل را با ۳ مثال امتحانی مقایسه کن.",
        "برای شب امتحان فارسی دهم، مهم‌ترین نکات تاریخ ادبیات قرن ۵ تا ۸ را خلاصه کن."
    )

    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ElevatedCard(
                colors = CardDefaults.elevatedCardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                ),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.Hub,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "شورای چند هوش مصنوعی (پرسش همزمان + جمع‌بندی جامع)",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "یک سوال بپرسید تا همزمان از Gemini، ChatGPT، Claude، DeepSeek و Grok استعلام گرفته شود و در پایان یک پاسخ کلّی، جامع و خلاصه تحویل بگیرید.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = onOpenNetworkSettings,
                            modifier = Modifier.testTag("council_open_network_settings")
                        ) {
                            Icon(Icons.Rounded.SettingsEthernet, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("تنظیم اینترنت ایران و کلیدها (${aiSettings.readyProviderCount.fa()} آماده)")
                        }
                        AssistChip(
                            onClick = onSelectAllReady,
                            label = { Text("انتخاب آماده‌ها") },
                            modifier = Modifier.testTag("council_select_ready")
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = "۱. انتخاب هوش مصنوعی‌های شرکت‌کننده (${selectedProviders.size.fa()} مورد):",
                style = MaterialTheme.typography.titleSmall
            )
            Spacer(Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                AiProviderId.entries.forEach { pid ->
                    val isSelected = pid in selectedProviders
                    val isReady = aiSettings.effectiveConfig(pid).isReady
                    FilterChip(
                        selected = isSelected,
                        onClick = { onToggleProvider(pid) },
                        label = {
                            Text(
                                if (isReady) "${pid.shortNameFa} ✓" else "${pid.shortNameFa} (نیازمند کلید)"
                            )
                        },
                        modifier = Modifier.testTag("council_provider_${pid.id}")
                    )
                }
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(samplePrompts) { sample ->
                    AssistChip(
                        onClick = { questionInput = sample },
                        label = { Text(sample.take(42) + "...", maxLines = 1) }
                    )
                }
            }
        }

        item {
            OutlinedTextField(
                value = questionInput,
                onValueChange = { if (it.length <= 1500) questionInput = it },
                label = { Text("۲. سوال یا متن خود را بنویسید (تا ۱۵۰۰ نویسه)") },
                placeholder = { Text("مثلاً: آرایه، معنی و نقش دستوری این بیت را توضیح بده...") },
                minLines = 3,
                maxLines = 6,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("council_question_input")
            )
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { onAskCouncil(questionInput) },
                    enabled = questionInput.isNotBlank() && !councilState.isRunning && selectedProviders.isNotEmpty(),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("council_run_button")
                ) {
                    if (councilState.isRunning) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.width(8.dp))
                        Text("در حال استعلام همزمان...")
                    } else {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("پرسش از ${selectedProviders.size.fa()} هوش مصنوعی")
                    }
                }
                if (councilState.responses.isNotEmpty()) {
                    OutlinedButton(
                        onClick = onClearCouncil,
                        modifier = Modifier.testTag("council_clear_button")
                    ) {
                        Icon(Icons.Rounded.Clear, contentDescription = "پاک کردن")
                    }
                }
            }
        }

        // Synthesized Final Comprehensive Summary Card
        if (councilState.isSynthesizing || !councilState.synthesizedSummary.isNullOrBlank() || !councilState.synthesisError.isNullOrBlank()) {
            item {
                ElevatedCard(
                    colors = CardDefaults.elevatedCardColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer
                    ),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("council_synthesized_card")
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(
                                    Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "جمع‌بندی کلّی، جامع و خلاصه نهایی",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                            }
                            if (!councilState.synthesizedSummary.isNullOrBlank()) {
                                val ttsKey = "council_summary"
                                val playing = isAudioPlaying && activeAudioKey == ttsKey
                                Row {
                                    IconButton(
                                        onClick = { clipboard.setText(AnnotatedString(councilState.synthesizedSummary)) },
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Icon(Icons.Rounded.ContentCopy, contentDescription = "کپی خلاصه")
                                    }
                                    IconButton(
                                        onClick = { onToggleTts(ttsKey, councilState.synthesizedSummary) },
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Icon(
                                            if (playing) Icons.Rounded.Stop else Icons.Rounded.GraphicEq,
                                            contentDescription = "پخش صوتی جمع‌بندی"
                                        )
                                    }
                                }
                            }
                        }

                        if (!councilState.synthesizerName.isNullOrBlank()) {
                            Text(
                                text = "تلفیق و داوری نهایی توسط: ${councilState.synthesizerName}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.8f)
                            )
                        }

                        Spacer(Modifier.height(8.dp))
                        if (councilState.isSynthesizing) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                Spacer(Modifier.width(8.dp))
                                Text("در حال تلفیق پاسخ‌ها و نوشتن خلاصه جامع...")
                            }
                        } else if (!councilState.synthesizedSummary.isNullOrBlank()) {
                            Text(
                                text = councilState.synthesizedSummary,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }
                        if (!councilState.synthesisError.isNullOrBlank()) {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = councilState.synthesisError,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }

        // Individual Model Responses
        if (councilState.responses.isNotEmpty()) {
            item {
                Text(
                    text = "پاسخ جداگانه هر هوش مصنوعی (${councilState.responses.size.fa()} مدل):",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        items(councilState.responses, key = { it.providerId.id }) { item ->
            ElevatedCard(
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("council_resp_${item.providerId.id}")
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.providerTitle,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = if (item.durationMs > 0) {
                                    "مدل: ${item.modelUsed} • ${(item.durationMs).toInt().fa()} میلی‌ثانیه"
                                } else {
                                    "مدل: ${item.modelUsed}"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        when (item.status) {
                            CouncilItemStatus.LOADING ->
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            CouncilItemStatus.SUCCESS ->
                                Icon(Icons.Rounded.CheckCircle, contentDescription = "موفق", tint = MaterialTheme.colorScheme.tertiary)
                            CouncilItemStatus.ERROR ->
                                Icon(Icons.Rounded.ErrorOutline, contentDescription = "خطا", tint = MaterialTheme.colorScheme.error)
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                    when (item.status) {
                        CouncilItemStatus.LOADING -> {
                            Text(
                                text = "در حال دریافت پاسخ از ${item.providerTitle}...",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        CouncilItemStatus.SUCCESS -> {
                            Text(
                                text = item.answerText,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                        CouncilItemStatus.ERROR -> {
                            Surface(
                                color = MaterialTheme.colorScheme.errorContainer,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        text = item.errorMessage ?: "خطا در دریافت پاسخ",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onErrorContainer
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    OutlinedButton(onClick = onOpenNetworkSettings) {
                                        Text("تنظیم درگاه ایران / کلید API")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
