package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.SettingsEthernet
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.AiNetworkSettings
import com.example.model.AiProviderId
import com.example.model.ChatMessage
import com.example.model.MultiAiCouncilState
import com.example.util.PersianTextNormalizer.fa

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiTutorScreen(
    messages: List<ChatMessage>,
    isLoading: Boolean,
    errorMessage: String?,
    isAudioPlaying: Boolean,
    activeAudioKey: String?,
    aiSettings: AiNetworkSettings,
    councilSelectedProviders: Set<AiProviderId>,
    councilState: MultiAiCouncilState,
    onSelectChatProvider: (AiProviderId) -> Unit,
    onSendMessage: (String) -> Unit,
    onResetChat: () -> Unit,
    onToggleTts: (String, String) -> Unit,
    onToggleCouncilProvider: (AiProviderId) -> Unit,
    onSelectAllReadyCouncilProviders: () -> Unit,
    onAskCouncil: (String) -> Unit,
    onClearCouncil: () -> Unit,
    onOpenNetworkSettings: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var input by remember { mutableStateOf("") }

    val suggestions = listOf(
        "تفاوت «را» مالکیت در مثنوی طوطی و بقال با «را» مفعول چیست؟",
        "آرایه‌های بیت «قضا گفت گیر و قدر گفت ده / فلک گفت احسنت و مه گفت زه» را کامل شرح بده.",
        "فرق ایهام و ایهام تناسب با مثال از فارسی دهم چیست؟",
        "چرا در نثر ناصرخسرو می‌نویسد «به درِ گرمابه شدیم»؟"
    )

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "استاد هوشمند پارسی‌بان",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "فعال: ${aiSettings.selectedChatProvider.shortNameFa} • ${aiSettings.readyProviderCount.fa()} هوش مصنوعی آماده",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(
                onClick = onOpenNetworkSettings,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("ai_tutor_network_settings")
            ) {
                Icon(Icons.Rounded.SettingsEthernet, contentDescription = "تنظیم اینترنت ایران و کلیدها")
            }
            if (selectedTab == 0) {
                IconButton(
                    onClick = onResetChat,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("chat_reset_button")
                ) {
                    Icon(Icons.Rounded.DeleteSweep, contentDescription = "شروع گفتگوی جدید")
                }
            }
        }

        PrimaryTabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                icon = { Icon(Icons.Rounded.SmartToy, contentDescription = null, modifier = Modifier.size(18.dp)) },
                text = { Text("گفتگوی تکی") },
                modifier = Modifier.testTag("ai_tab_chat")
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                icon = { Icon(Icons.Rounded.Hub, contentDescription = null, modifier = Modifier.size(18.dp)) },
                text = { Text("شورای چند AI (خلاصه جامع)") },
                modifier = Modifier.testTag("ai_tab_council")
            )
        }

        if (selectedTab == 1) {
            MultiAiCouncilPanel(
                aiSettings = aiSettings,
                selectedProviders = councilSelectedProviders,
                councilState = councilState,
                isAudioPlaying = isAudioPlaying,
                activeAudioKey = activeAudioKey,
                onToggleProvider = onToggleCouncilProvider,
                onSelectAllReady = onSelectAllReadyCouncilProviders,
                onAskCouncil = onAskCouncil,
                onClearCouncil = onClearCouncil,
                onOpenNetworkSettings = onOpenNetworkSettings,
                onToggleTts = onToggleTts
            )
            return
        }

        // Provider Switcher Bar for Single Chat
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(AiProviderId.entries) { pid ->
                val isReady = aiSettings.effectiveConfig(pid).isReady
                FilterChip(
                    selected = aiSettings.selectedChatProvider == pid,
                    onClick = {
                        if (isReady) onSelectChatProvider(pid) else onOpenNetworkSettings()
                    },
                    label = { Text(if (isReady) pid.shortNameFa else "${pid.shortNameFa} (تنظیم)") },
                    modifier = Modifier.testTag("chat_provider_${pid.id}")
                )
            }
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(suggestions) { s ->
                AssistChip(
                    onClick = { onSendMessage(s) },
                    label = { Text(s, maxLines = 1) }
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                val isPlayingThis = isAudioPlaying && activeAudioKey == msg.id
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = if (msg.isUser) Alignment.CenterStart else Alignment.CenterEnd
                ) {
                    Surface(
                        color = if (msg.isUser) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHigh
                        },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.widthIn(max = 520.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = msg.text,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (msg.isUser) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                }
                            )
                            if (!msg.isUser) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    IconButton(
                                        onClick = { onToggleTts(msg.id, msg.text) },
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Icon(
                                            if (isPlayingThis) Icons.Rounded.Stop else Icons.Rounded.GraphicEq,
                                            contentDescription = "پخش صوتی پاسخ",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (isLoading) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "${aiSettings.selectedChatProvider.shortNameFa} در حال پاسخگویی است...",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }

            if (!errorMessage.isNullOrBlank()) {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = errorMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            Spacer(Modifier.height(6.dp))
                            OutlinedButton(onClick = onOpenNetworkSettings) {
                                Text("تنظیم درگاه اینترنت ایران و کلیدها")
                            }
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = input,
                onValueChange = { if (it.length <= 1500) input = it },
                placeholder = { Text("سوال ادبی یا بیت خود را بنویسید...") },
                maxLines = 3,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("chat_input")
            )
            Spacer(Modifier.width(8.dp))
            FilledIconButton(
                onClick = {
                    val toSend = input
                    input = ""
                    onSendMessage(toSend)
                },
                enabled = input.isNotBlank() && !isLoading,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("chat_send_button")
            ) {
                Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "ارسال پیام")
            }
        }
    }
}
