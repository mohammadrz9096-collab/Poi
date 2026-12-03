package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.FontDownload
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SettingsEthernet
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.data.UserPreferencesState
import com.example.ui.theme.AppFontOption
import com.example.ui.theme.AppThemeOption
import com.example.util.PersianTextNormalizer.fa

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsAndSecurityScreen(
    prefs: UserPreferencesState,
    pinError: String?,
    onBack: () -> Unit,
    onSelectTheme: (AppThemeOption) -> Unit,
    onSelectFont: (AppFontOption) -> Unit,
    onSetFontScale: (Float) -> Unit,
    onResetFontScale: () -> Unit,
    onSetupPin: (String, Boolean) -> Unit,
    onDisablePinWithVerification: (String, () -> Unit) -> Unit,
    onClearPinError: () -> Unit,
    onUpdateLockScope: (Boolean) -> Unit,
    onLockNow: () -> Unit,
    onSimulateTamperDebug: () -> Unit,
    onOpenAiNetworkSettings: () -> Unit
) {
    var pinInput by remember { mutableStateOf("") }
    var lockExamOnlyToggle by remember(prefs.lockExamOnly) { mutableStateOf(prefs.lockExamOnly) }
    var showDisablePinDialog by remember { mutableStateOf(false) }
    var verifyCurrentPinInput by remember { mutableStateOf("") }

    if (showDisablePinDialog) {
        AlertDialog(
            onDismissRequest = {
                showDisablePinDialog = false
                verifyCurrentPinInput = ""
                onClearPinError()
            },
            title = { Text("تأیید هویت برای حذف قفل") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("برای غیرفعال‌سازی قفل پین، رمز عددی فعلی را وارد کنید:")
                    OutlinedTextField(
                        value = verifyCurrentPinInput,
                        onValueChange = { if (it.length <= 8 && it.all(Char::isDigit)) verifyCurrentPinInput = it },
                        label = { Text("رمز عددی فعلی") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("disable_pin_verify_input")
                    )
                    if (!pinError.isNullOrBlank()) {
                        Text(
                            text = pinError,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDisablePinWithVerification(verifyCurrentPinInput) {
                            showDisablePinDialog = false
                            verifyCurrentPinInput = ""
                        }
                    },
                    enabled = verifyCurrentPinInput.length >= 4,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.testTag("confirm_disable_pin_button")
                ) {
                    Text("تأیید و حذف قفل")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDisablePinDialog = false
                        verifyCurrentPinInput = ""
                        onClearPinError()
                    }
                ) {
                    Text("انصراف")
                }
            }
        )
    }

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
                    .testTag("settings_back_button")
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "بازگشت")
            }
            Text(
                text = "تم‌ها، قلم و امنیت برنامه",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. 14 Distinct Literary Themes
            item {
                ElevatedCard(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "۱. انتخاب تم نمایش (۱۴ تم ادبی متمایز)",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "تم پیش‌فرض برنامه «قهوه‌ای تیره» است و در لحظه می‌توانید از میان ۱۴ تم تاریک و روشن ادبی انتخاب کنید.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(10.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AppThemeOption.entries.forEach { option ->
                                val selected = prefs.themeOption == option
                                Surface(
                                    color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth(0.48f)
                                        .border(
                                            width = if (selected) 2.dp else 1.dp,
                                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                            shape = RoundedCornerShape(14.dp)
                                        )
                                        .testTag("theme_option_${option.id}")
                                        .clickable { onSelectTheme(option) }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(CircleShape)
                                                .background(option.previewBackground)
                                                .border(2.dp, option.previewPrimary, CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (selected) {
                                                Icon(
                                                    Icons.Rounded.Check,
                                                    contentDescription = "فعال",
                                                    tint = option.previewPrimary,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                        Spacer(Modifier.width(8.dp))
                                        Column {
                                            Text(
                                                text = option.titleFa,
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = option.subtitleFa,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 2. 6 Bundled Persian Font Families + Global Font Size
            item {
                ElevatedCard(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.FontDownload, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "۲. قلم فارسی و اندازه خط (${(prefs.fontScale * 100).toInt().fa()}٪)",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            AppFontOption.entries.forEach { fontOpt ->
                                FilterChip(
                                    selected = prefs.fontOption == fontOpt,
                                    onClick = { onSelectFont(fontOpt) },
                                    label = { Text("${fontOpt.titleFa} • ${fontOpt.subtitleFa}") },
                                    modifier = Modifier.testTag("font_option_${fontOpt.id}")
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("مقیاس متن:", style = MaterialTheme.typography.labelLarge)
                            OutlinedButton(
                                onClick = onResetFontScale,
                                modifier = Modifier.testTag("reset_font_scale")
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("بازنشانی")
                            }
                        }
                        Slider(
                            value = prefs.fontScale,
                            onValueChange = onSetFontScale,
                            valueRange = 0.85f..1.45f,
                            modifier = Modifier.testTag("settings_font_slider")
                        )
                        Text(
                            text = "پیش‌نمایش زنده: «به نام کردگارِ هفت افلاک / که پیدا کرد آدم از کفی خاک»",
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }

            // 3. PIN Lock & Security Controls
            item {
                ElevatedCard(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "۳. قفل امنیتی برنامه و بخش آزمون (PIN)",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = if (prefs.pinEnabled) {
                                "وضعیت: قفل رمزدار فعال است (هش PBKDF2-SHA256 + قفل خودکار در پس‌زمینه + محدودیت نرخ تلاش)"
                            } else {
                                "وضعیت: قفل غیرفعال است"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "قفل فقط برای بخش آزمون‌ساز و نتایج",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(1f)
                            )
                            Switch(
                                checked = lockExamOnlyToggle,
                                onCheckedChange = {
                                    lockExamOnlyToggle = it
                                    if (prefs.pinEnabled) onUpdateLockScope(it)
                                },
                                modifier = Modifier.testTag("lock_scope_switch")
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = pinInput,
                            onValueChange = { if (it.length <= 8 && it.all(Char::isDigit)) pinInput = it },
                            label = { Text("رمز عددی جدید (حداقل ۴ رقم)") },
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_pin_input")
                        )
                        if (!pinError.isNullOrBlank() && !showDisablePinDialog) {
                            Text(pinError, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    onSetupPin(pinInput, lockExamOnlyToggle)
                                    if (pinInput.length >= 4) pinInput = ""
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("save_pin_button")
                            ) {
                                Text(if (prefs.pinEnabled) "تغییر رمز" else "فعال‌سازی قفل")
                            }
                            if (prefs.pinEnabled) {
                                OutlinedButton(
                                    onClick = {
                                        onClearPinError()
                                        verifyCurrentPinInput = ""
                                        showDisablePinDialog = true
                                    },
                                    modifier = Modifier.testTag("disable_pin_button")
                                ) {
                                    Text("حذف قفل")
                                }
                                OutlinedButton(
                                    onClick = onLockNow,
                                    modifier = Modifier.testTag("lock_now_button")
                                ) {
                                    Text("قفل فوری")
                                }
                            }
                        }
                    }
                }
            }

            // 4. Iran Internet & Multi-AI Providers Settings Card
            item {
                ElevatedCard(
                    colors = CardDefaults.elevatedCardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)
                    ),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.SettingsEthernet, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "۴. اینترنت ایران و هوش مصنوعی‌های چندگانه",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "اتصال بدون فیلترشکن در ایران و افزودن کلیدهای رمزنگاری‌شده برای ChatGPT، Claude، DeepSeek، Grok و شورای هوش مصنوعی.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(10.dp))
                        Button(
                            onClick = onOpenAiNetworkSettings,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_open_ai_network")
                        ) {
                            Icon(Icons.Rounded.SettingsEthernet, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("تنظیم درگاه ایران و کلیدهای AI (${prefs.aiNetworkSettings.readyProviderCount.fa()} آماده)")
                        }
                    }
                }
            }

            // 5. Integrity & Tamper-Protection Engineering Card
            item {
                ElevatedCard(
                    colors = CardDefaults.elevatedCardColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f)
                    ),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Shield, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "لایه محافظت از یکپارچگی داده‌ها (Anti-Tamper)",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "• امضای دیجیتال HMAC-SHA256 مبتنی بر AndroidKeyStore (بدون کلید ثابت پشتیبان) روی سوابق و پیشرفت دروس اعمال می‌شود.\n" +
                                "• کارنامه‌ها و امضاها به شناسه یکتای نصب (Installation UUID) متصل‌اند تا امکان بازپخش در نصب‌های دیگر نباشد.\n" +
                                "• ارتباط‌های هوش مصنوعی نیز با Firebase App Check تصدیق می‌شوند.",
                            style = MaterialTheme.typography.bodySmall
                        )
                        if (BuildConfig.DEBUG) {
                            Spacer(Modifier.height(10.dp))
                            OutlinedButton(
                                onClick = onSimulateTamperDebug,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("simulate_tamper_button")
                            ) {
                                Icon(Icons.Rounded.BugReport, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("آزمایش تشخیص دستکاری روی آخرین کارنامه (Debug)")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PinLockGateScreen(
    title: String,
    subtitle: String,
    pinError: String?,
    remainingLockoutSeconds: Int = 0,
    onUnlock: (String) -> Unit
) {
    var pin by remember { mutableStateOf("") }
    val isLockedOut = remainingLockoutSeconds > 0
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        ElevatedCard(
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    Icons.Rounded.Security,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(48.dp)
                )
                Spacer(Modifier.height(12.dp))
                Text(title, style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.height(4.dp))
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(16.dp))
                OutlinedTextField(
                    value = pin,
                    onValueChange = { if (it.length <= 8 && it.all(Char::isDigit)) pin = it },
                    label = { Text("رمز عددی") },
                    enabled = !isLockedOut,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pin_gate_input")
                )
                if (isLockedOut) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "قفل امنیتی موقت فعال است: ${remainingLockoutSeconds.fa()} ثانیه باقی‌مانده",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.testTag("pin_lockout_timer")
                    )
                } else if (!pinError.isNullOrBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Text(pinError, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = { onUnlock(pin) },
                    enabled = !isLockedOut && pin.length >= 4,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pin_gate_unlock_button")
                ) {
                    Text(if (isLockedOut) "در انتظار پایان قفل..." else "باز کردن قفل")
                }
            }
        }
    }
}
