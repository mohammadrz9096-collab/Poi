package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.FontDownload
import androidx.compose.material.icons.rounded.HistoryEdu
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.Lesson
import com.example.ui.components.LessonThematicArtwork
import com.example.ui.theme.AppFontOption
import com.example.ui.theme.AppThemeOption
import com.example.util.PersianTextNormalizer.fa

@Composable
fun HomeScreen(
    lessons: List<Lesson>,
    totalLessonCount: Int,
    lessonSearchQuery: String,
    completedLessonIds: Set<Int>,
    totalBankQuestions: Int,
    fontScale: Float,
    currentTheme: AppThemeOption,
    currentFont: AppFontOption,
    tamperDetected: Boolean,
    onLessonSearchChange: (String) -> Unit,
    onAdjustFontScale: (Float) -> Unit,
    onOpenLesson: (Int) -> Unit,
    onNavigateGlossary: () -> Unit,
    onNavigateHistory: () -> Unit,
    onNavigateGrammar: () -> Unit,
    onNavigateVerseSyntax: () -> Unit,
    onNavigateExam: () -> Unit,
    onNavigateTutor: () -> Unit,
    onNavigateSettings: () -> Unit,
    onDismissTamper: () -> Unit
) {
    val completedCount = completedLessonIds.size
    val progress = if (totalLessonCount <= 0) 0f else completedCount.toFloat() / totalLessonCount.toFloat()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (tamperDetected) {
            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Security,
                            contentDescription = "هشدار یکپارچگی",
                            tint = MaterialTheme.colorScheme.onErrorContainer
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "هشدار امنیتی: تغییر غیرمجاز در داده‌های ذخیره شده",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            Text(
                                text = "امضای HMAC سوابق یا شناسه نصب نامعتبر بود و رکوردهای مخدوش از آمار حذف شدند.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                        AssistChip(
                            onClick = onDismissTamper,
                            label = { Text("بازنشانی") },
                            modifier = Modifier.testTag("dismiss_tamper_button")
                        )
                    }
                }
            }
        }

        // Quick Font Size + Font Family + Theme Bar
        item {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "اندازه خط:",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            IconButton(
                                onClick = { onAdjustFontScale(-0.08f) },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("quick_font_decrease")
                            ) {
                                Icon(Icons.Rounded.Remove, contentDescription = "کوچک‌کردن متن")
                            }
                            Text(
                                text = "${(fontScale * 100).toInt().fa()}٪",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            IconButton(
                                onClick = { onAdjustFontScale(0.08f) },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("quick_font_increase")
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = "بزرگ‌کردن متن")
                            }
                        }

                        AssistChip(
                            onClick = onNavigateSettings,
                            label = { Text(currentTheme.titleFa.substringBefore("(").trim(), maxLines = 1) },
                            leadingIcon = {
                                Icon(
                                    Icons.Rounded.Palette,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            modifier = Modifier.testTag("quick_theme_chip")
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AssistChip(
                            onClick = onNavigateSettings,
                            label = { Text("قلم: ${currentFont.titleFa}", maxLines = 1) },
                            leadingIcon = {
                                Icon(
                                    Icons.Rounded.FontDownload,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            modifier = Modifier.testTag("quick_font_chip")
                        )
                        Text(
                            text = "۱۴ تم و ۷ قلم فارسی (از جمله نستعلیق)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }
        }

        // Editorial Persian Hero Banner
        item {
            ElevatedCard(
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.hero_persian_library_1796325981433),
                        contentDescription = "تصویر کتابخانه فارسی پارسی‌بان",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Black.copy(alpha = 0.25f),
                                        MaterialTheme.colorScheme.background.copy(alpha = 0.92f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(18.dp)
                    ) {
                        Text(
                            text = "پارسی‌بان • فارسی دهم",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "مرجع دروس، تجزیه نحوی ابیات، واژه‌نامه، تاریخ ادبیات، جزوه شب آزمون و بانک ${totalBankQuestions.fa()} سوال",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "پیشرفت مطالعه: ${completedCount.fa()} از ${totalLessonCount.fa()} درس تکمیل شده",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Quick Tools Carousel
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    QuickActionTile(
                        title = "نهاد و مفعول ابیات",
                        subtitle = "تجزیه کامل + منبع بیت",
                        icon = Icons.Rounded.AccountTree,
                        tag = "home_tile_verse_syntax",
                        onClick = onNavigateVerseSyntax
                    )
                }
                item {
                    QuickActionTile(
                        title = "کلمات قابل جستجو",
                        subtitle = "معنی، ریشه و هم‌خانواده",
                        icon = Icons.Rounded.Search,
                        tag = "home_tile_glossary",
                        onClick = onNavigateGlossary
                    )
                }
                item {
                    QuickActionTile(
                        title = "تاریخ ادبیات",
                        subtitle = "۱۶ شاعر، لقب و ۳+ اثر",
                        icon = Icons.Rounded.HistoryEdu,
                        tag = "home_tile_history",
                        onClick = onNavigateHistory
                    )
                }
                item {
                    QuickActionTile(
                        title = "آموزش دستور و آرایه",
                        subtitle = "جستجو + مباحث کامل",
                        icon = Icons.Rounded.MenuBook,
                        tag = "home_tile_grammar",
                        onClick = onNavigateGrammar
                    )
                }
                item {
                    QuickActionTile(
                        title = "آزمون‌ساز و مصرع",
                        subtitle = "صحیح/غلط + لغت + نحو",
                        icon = Icons.Rounded.Quiz,
                        tag = "home_tile_exam",
                        onClick = onNavigateExam
                    )
                }
                item {
                    QuickActionTile(
                        title = "استاد هوشمند",
                        subtitle = "چت، شورای چند AI و اینترنت ایران",
                        icon = Icons.Rounded.AutoAwesome,
                        tag = "home_tile_tutor",
                        onClick = onNavigateTutor
                    )
                }
            }
        }

        // Lesson Search Bar (capped at 80 characters)
        item {
            OutlinedTextField(
                value = lessonSearchQuery,
                onValueChange = { if (it.length <= 80) onLessonSearchChange(it) },
                placeholder = { Text("جستجوی سریع درس، شاعر یا واژه کلیدی...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (lessonSearchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { onLessonSearchChange("") },
                            modifier = Modifier.testTag("clear_lesson_search")
                        ) {
                            Icon(Icons.Rounded.Clear, contentDescription = "پاک کردن")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("lesson_search_input")
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "فهرست دروس و جزوه شب آزمون",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "${lessons.size.fa()} بخش",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        items(lessons, key = { it.id }) { lesson ->
            AnimatedVisibility(visible = true, enter = fadeIn()) {
                LessonCard(
                    lesson = lesson,
                    isCompleted = lesson.id in completedLessonIds,
                    onClick = { onOpenLesson(lesson.id) }
                )
            }
        }
    }
}

@Composable
private fun QuickActionTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    tag: String,
    onClick: () -> Unit
) {
    ElevatedCard(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
        ),
        modifier = Modifier
            .width(168.dp)
            .testTag(tag)
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = CircleShape,
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun LessonCard(
    lesson: Lesson,
    isCompleted: Boolean,
    onClick: () -> Unit
) {
    ElevatedCard(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("lesson_card_${lesson.id}")
            .clickable(onClick = onClick)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(112.dp)
            ) {
                LessonThematicArtwork(
                    motif = lesson.motif,
                    lessonNumberLabel = lesson.numberLabel,
                    modifier = Modifier.fillMaxSize()
                )
                if (isCompleted) {
                    Surface(
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        shape = CircleShape,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Rounded.CheckCircle,
                                contentDescription = "مطالعه شده",
                                tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "تکمیل",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }
                    }
                }
            }

            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = lesson.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = lesson.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.Book,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "${lesson.bookPages} • ${lesson.vocabularyStart.size.fa()} واژه آغازین",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "۵۵+ تست پیشرفته",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}
