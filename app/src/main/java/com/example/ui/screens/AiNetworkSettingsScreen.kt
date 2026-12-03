package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.NetworkCheck
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Card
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
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.model.AiNetworkSettings
import com.example.model.AiProviderConfig
import com.example.model.AiProviderId
import com.example.model.IranRelayPreset
import com.example.viewmodel.AiTaskState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiNetworkSettingsScreen(
    settings: AiNetworkSettings,
    connectionTestState: AiTaskState<String>,
    onBack: () -> Unit,
    onSaveSettings: (AiNetworkSettings, () -> Unit, (String) -> Unit) -> Unit,
    onTestConnection: (AiProviderId, AiNetworkSettings) -> Unit
) {
    var iranBypassMode by remember(settings.iranBypassMode) { mutableStateOf(settings.iranBypassMode) }
    var universalRelayEnabled by remember(settings.universalIranRelayEnabled) {
        mutableStateOf(settings.universalIranRelayEnabled)
    }
    var universalRelayUrl by remember(settings.universalIranRelayUrl) {
        mutableStateOf(settings.universalIranRelayUrl)
    }
    var universalRelayKey by remember(settings.universalIranRelayKey) {
        mutableStateOf(settings.universalIranRelayKey)
    }
    var selectedChatProvider by remember(settings.selectedChatProvider) {
        mutableStateOf(settings.selectedChatProvider)
    }
    val providerDrafts = remember(settings) {
        mutableStateMapOf<AiProviderId, AiProviderConfig>().apply {
            AiProviderId.entries.forEach { pid ->
                put(pid, settings.configs[pid] ?: AiProviderConfig(pid))
            }
        }
    }
    var showKeys by remember { mutableStateOf(false) }
    var feedbackMessage by remember { mutableStateOf<String?>(null) }
    var isErrorFeedback by remember { mutableStateOf(false) }

    fun currentDraft(): AiNetworkSettings = AiNetworkSettings(
        iranBypassMode = iranBypassMode,
        universalIranRelayEnabled = universalRelayEnabled,
        universalIranRelayUrl = universalRelayUrl.trim(),
        universalIranRelayKey = universalRelayKey.trim(),
        selectedChatProvider = selectedChatProvider,
        configs = providerDrafts.toMap()
    )

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("ai_network_back_button")
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "بازگشت")
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "تنظیم اینترنت ایران و هوش مصنوعی‌های چندگانه",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "پشتیبانی از ChatGPT، Claude، DeepSeek، Grok، جمنای و درگاه‌های بدون فیلترشکن",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(
                onClick = { showKeys = !showKeys },
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    if (showKeys) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                    contentDescription = "نمایش یا مخفی‌سازی کلیدها"
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Security Guarantee Card
            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Shield, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "تمام کلیدهای API با استاندارد AES-256-GCM در AndroidKeyStore رمزنگاری می‌شوند و فقط ارتباط‌های امن HTTPS مجاز هستند.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }

            // 1. Iran Network Mode + Universal One-Key Iran Gateway
            item {
                ElevatedCard(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Public, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "۱. اتصال بدون فیلترشکن در اینترنت ایران",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "انتقال خودکار جمنای به درگاه ایران در زمان محدودیت شبکه",
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.weight(1f)
                            )
                            Switch(
                                checked = iranBypassMode,
                                onCheckedChange = { iranBypassMode = it },
                                modifier = Modifier.testTag("iran_bypass_switch")
                            )
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "درگاه یکپارچه ایران (یک کلید برای همه مدل‌ها)",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "با یک کلید از درگاه‌های ایرانی (AvalAI / GapGPT / MetisAI / Cloudflare) همزمان به ChatGPT، Claude، DeepSeek، Grok و Gemini متصل شوید.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = universalRelayEnabled,
                                onCheckedChange = { universalRelayEnabled = it },
                                modifier = Modifier.testTag("universal_iran_relay_switch")
                            )
                        }

                        if (universalRelayEnabled) {
                            Spacer(Modifier.height(10.dp))
                            Text("پیش‌تنظیم‌های آماده درگاه:", style = MaterialTheme.typography.labelLarge)
                            Spacer(Modifier.height(6.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                IranRelayPreset.entries.forEach { preset ->
                                    FilterChip(
                                        selected = universalRelayUrl.equals(preset.baseUrl, ignoreCase = true),
                                        onClick = { universalRelayUrl = preset.baseUrl },
                                        label = { Text(preset.titleFa) },
                                        modifier = Modifier.testTag("preset_${preset.id}")
                                    )
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(
                                value = universalRelayUrl,
                                onValueChange = { if (it.length <= 200) universalRelayUrl = it },
                                label = { Text("نشانی درگاه HTTPS (Base URL)") },
                                placeholder = { Text("https://api.avalai.ir/v1") },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("universal_relay_url_input")
                            )
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(
                                value = universalRelayKey,
                                onValueChange = { if (it.length <= 250) universalRelayKey = it },
                                label = { Text("کلید API درگاه یکپارچه") },
                                visualTransformation = if (showKeys) VisualTransformation.None else PasswordVisualTransformation(),
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("universal_relay_key_input")
                            )
                        }
                    }
                }
            }

            // 2. Individual Provider Configuration
            item {
                Text(
                    text = "۲. تنظیم اختصاصی هر هوش مصنوعی (اختیاری)",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "می‌توانید برای هر سرویس کلید یا نشانی پروکسی/مدل دلخواه را تنظیم و اتصال آن را آزمایش کنید.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            AiProviderId.entries.forEach { pid ->
                item(key = pid.id) {
                    val cfg = providerDrafts[pid] ?: AiProviderConfig(pid)
                    val isEffectiveReady = currentDraft().effectiveConfig(pid).isReady
                    ElevatedCard(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = pid.titleFa,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = pid.descriptionFa,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (isEffectiveReady) {
                                    Icon(
                                        Icons.Rounded.CheckCircle,
                                        contentDescription = "آماده",
                                        tint = MaterialTheme.colorScheme.tertiary
                                    )
                                }
                            }

                            if (pid.requiresApiKey) {
                                Spacer(Modifier.height(8.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    pid.suggestedModels.forEach { m ->
                                        FilterChip(
                                            selected = cfg.modelName == m,
                                            onClick = { providerDrafts[pid] = cfg.copy(modelName = m) },
                                            label = { Text(m) }
                                        )
                                    }
                                }
                                Spacer(Modifier.height(6.dp))
                                OutlinedTextField(
                                    value = cfg.modelName,
                                    onValueChange = { if (it.length <= 80) providerDrafts[pid] = cfg.copy(modelName = it) },
                                    label = { Text("نام مدل") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(Modifier.height(6.dp))
                                OutlinedTextField(
                                    value = cfg.baseUrl,
                                    onValueChange = { if (it.length <= 200) providerDrafts[pid] = cfg.copy(baseUrl = it) },
                                    label = { Text("نشانی HTTPS سرور یا پروکسی") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(Modifier.height(6.dp))
                                OutlinedTextField(
                                    value = cfg.apiKey,
                                    onValueChange = { if (it.length <= 250) providerDrafts[pid] = cfg.copy(apiKey = it) },
                                    label = {
                                        Text(
                                            if (universalRelayEnabled && universalRelayKey.isNotBlank()) {
                                                "کلید اختصاصی (خالی بگذارید تا از درگاه یکپارچه استفاده شود)"
                                            } else {
                                                "کلید API اختصاصی"
                                            }
                                        )
                                    },
                                    visualTransformation = if (showKeys) VisualTransformation.None else PasswordVisualTransformation(),
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("provider_key_${pid.id}")
                                )
                            }

                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = { onTestConnection(pid, currentDraft()) },
                                    enabled = connectionTestState !is AiTaskState.Loading,
                                    modifier = Modifier.testTag("test_conn_${pid.id}")
                                ) {
                                    if (connectionTestState is AiTaskState.Loading) {
                                        CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
                                    } else {
                                        Icon(Icons.Rounded.NetworkCheck, contentDescription = null, modifier = Modifier.size(16.dp))
                                    }
                                    Spacer(Modifier.width(6.dp))
                                    Text("تست اتصال زنده")
                                }
                                FilterChip(
                                    selected = selectedChatProvider == pid,
                                    onClick = { selectedChatProvider = pid },
                                    label = { Text("مدل پیش‌فرض گفتگو") }
                                )
                            }
                        }
                    }
                }
            }

            if (connectionTestState !is AiTaskState.Idle) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = when (connectionTestState) {
                                is AiTaskState.Error -> MaterialTheme.colorScheme.errorContainer
                                is AiTaskState.Success -> MaterialTheme.colorScheme.tertiaryContainer
                                else -> MaterialTheme.colorScheme.surfaceContainerHigh
                            }
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = when (connectionTestState) {
                                is AiTaskState.Loading -> "در حال بررسی اتصال شبکه..."
                                is AiTaskState.Success -> connectionTestState.data
                                is AiTaskState.Error -> connectionTestState.message
                                AiTaskState.Idle -> ""
                            },
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }

            if (!feedbackMessage.isNullOrBlank()) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (isErrorFeedback) {
                                MaterialTheme.colorScheme.errorContainer
                            } else {
                                MaterialTheme.colorScheme.primaryContainer
                            }
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = feedbackMessage.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }

            item {
                Button(
                    onClick = {
                        onSaveSettings(
                            currentDraft(),
                            {
                                isErrorFeedback = false
                                feedbackMessage = "تنظیمات شبکه ایران و هوش مصنوعی با رمزنگاری امن ذخیره شد."
                            },
                            { err ->
                                isErrorFeedback = true
                                feedbackMessage = err
                            }
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("save_ai_network_settings_button")
                ) {
                    Icon(Icons.Rounded.Save, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("ذخیره امن تنظیمات هوش مصنوعی و درگاه ایران")
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}
