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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Search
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.Lesson
import com.example.model.SearchableWord
import com.example.util.PersianTextNormalizer.fa
import com.example.viewmodel.AiTaskState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GlossaryScreen(
    query: String,
    lessonFilterId: Int?,
    highFreqOnly: Boolean,
    words: List<SearchableWord>,
    lessons: List<Lesson>,
    bookmarkedWordIds: Set<String>,
    aiLookupState: AiTaskState<String>,
    onQueryChange: (String) -> Unit,
    onLessonFilterChange: (Int?) -> Unit,
    onToggleHighFreq: (Boolean) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onRunGroundedSearch: (String) -> Unit,
    onClearAiLookup: () -> Unit,
    onOpenLesson: (Int) -> Unit,
    totalWordCount: Int = words.size,
    onOpenNetworkSettings: (() -> Unit)? = null
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "کلمات قابل جستجو (واژه‌نامه تحلیلی)",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "جستجو با پشتیبانی کامل از نیم‌فاصله و بدون نیاز به اعراب؛ همراه با جایگاه کتاب، ۳+ معنی و هم‌خانواده‌ها.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            OutlinedTextField(
                value = query,
                onValueChange = { if (it.length <= 80) onQueryChange(it) },
                placeholder = { Text("مثلاً: سرگران، پیرایه، شدن، حقه، تمییز...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(
                            onClick = { onQueryChange("") },
                            modifier = Modifier.testTag("clear_glossary_search")
                        ) {
                            Icon(Icons.Rounded.Clear, contentDescription = "پاک کردن جستجو")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("glossary_search_input")
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = highFreqOnly,
                        onClick = { onToggleHighFreq(!highFreqOnly) },
                        label = { Text("پرکاربرد امتحانی") },
                        modifier = Modifier.testTag("glossary_filter_high_freq")
                    )
                }
                item {
                    FilterChip(
                        selected = lessonFilterId == null,
                        onClick = { onLessonFilterChange(null) },
                        label = { Text("همه دروس (${totalWordCount.fa()})") },
                        modifier = Modifier.testTag("glossary_filter_all")
                    )
                }
                items(lessons, key = { it.id }) { l ->
                    FilterChip(
                        selected = lessonFilterId == l.id,
                        onClick = { onLessonFilterChange(if (lessonFilterId == l.id) null else l.id) },
                        label = { Text(l.numberLabel) },
                        modifier = Modifier.testTag("glossary_filter_lesson_${l.id}")
                    )
                }
            }
        }

        if (query.isNotBlank()) {
            item {
                Button(
                    onClick = { onRunGroundedSearch(query) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("glossary_google_search_ai")
                ) {
                    Icon(Icons.Rounded.Public, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("جستجوی آنلاین ریشه و معانی «$query» با گوگل و Gemini")
                }
            }
        }

        if (aiLookupState !is AiTaskState.Idle) {
            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "نتیجه فرهنگ جامع آنلاین (Google Search Grounded)",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            IconButton(onClick = onClearAiLookup) {
                                Icon(Icons.Rounded.Clear, contentDescription = "بستن")
                            }
                        }
                        when (aiLookupState) {
                            is AiTaskState.Loading -> {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                    Spacer(Modifier.width(8.dp))
                                    Text("در حال بررسی فرهنگ لغت و منابع معتبر...")
                                }
                            }
                            is AiTaskState.Success -> {
                                Text(aiLookupState.data, style = MaterialTheme.typography.bodyMedium)
                            }
                            is AiTaskState.Error -> {
                                Text(
                                    aiLookupState.message,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.error
                                )
                                if (onOpenNetworkSettings != null) {
                                    Spacer(Modifier.height(6.dp))
                                    OutlinedButton(onClick = onOpenNetworkSettings) {
                                        Text("تنظیم درگاه اینترنت ایران و کلیدها")
                                    }
                                }
                            }
                            AiTaskState.Idle -> Unit
                        }
                    }
                }
            }
        }

        if (words.isEmpty()) {
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = "واژه‌ای با این مشخصات در لیست پایه یافت نشد.",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "از دکمه «جستجوی آنلاین با گوگل و Gemini» در بالا برای دریافت اطلاعات کامل، ۳ معنی و هم‌خانواده‌ها استفاده کنید.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        items(words, key = { it.id }) { wordItem ->
            val isBookmarked = wordItem.id in bookmarkedWordIds
            ElevatedCard(
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("glossary_card_${wordItem.id}")
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = wordItem.word,
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = wordItem.sectionAndPage,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                        IconButton(
                            onClick = { onToggleBookmark(wordItem.id) },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("bookmark_word_${wordItem.id}")
                        ) {
                            Icon(
                                if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                contentDescription = "نشان‌گذاری واژه",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "معانی دقیق و کاربردی (${wordItem.meanings.size.fa()} معنی):",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(6.dp))
                    wordItem.meanings.forEachIndexed { idx, m ->
                        Surface(
                            color = if (m.isBookContext) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerHigh
                            },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = "${(idx + 1).fa()}. ${m.label}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (m.isBookContext) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
                                )
                                Text(m.definition, style = MaterialTheme.typography.bodyMedium)
                                Text(
                                    text = "شاهد: ${m.example}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))
                    Text(
                        text = "خانوادهٔ هم‌خانواده (${wordItem.cognateRoot}):",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        wordItem.cognates.forEach { cog ->
                            Surface(
                                color = MaterialTheme.colorScheme.tertiaryContainer,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = cog,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    FilterChip(
                        selected = false,
                        onClick = { onOpenLesson(wordItem.lessonId) },
                        label = { Text("مشاهده در ${wordItem.lessonTitle}") },
                        modifier = Modifier.testTag("glossary_goto_lesson_${wordItem.id}")
                    )
                }
            }
        }
    }
}
