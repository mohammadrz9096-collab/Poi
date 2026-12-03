package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.BudgetCategory
import com.example.model.ExamQuestion
import com.example.model.GrammarTopic
import com.example.model.Lesson
import com.example.model.VerseSyntaxAnalysis
import com.example.ui.components.LessonThematicArtwork
import com.example.ui.theme.AppFontOption
import com.example.ui.theme.ClassicalPoetryFamily
import com.example.util.CramPrintHelper
import com.example.util.PersianTextNormalizer
import com.example.util.PersianTextNormalizer.fa
import com.example.viewmodel.AiTaskState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LessonDetailScreen(
    lesson: Lesson,
    isCompleted: Boolean,
    selectedFont: AppFontOption = AppFontOption.VAZIRMATN,
    linkedGrammar: List<GrammarTopic>,
    verseSyntaxItems: List<VerseSyntaxAnalysis>,
    lessonQuestions: List<ExamQuestion>,
    deepAnalysisState: AiTaskState<String>,
    ttsState: AiTaskState<String>,
    isAudioPlaying: Boolean,
    activeAudioKey: String?,
    aiQuestionGenState: AiTaskState<Int>,
    onBack: () -> Unit,
    onToggleCompleted: () -> Unit,
    onAnalyzeDeep: (String) -> Unit,
    onClearAnalysis: () -> Unit,
    onToggleTts: (String, String) -> Unit,
    onStartLessonExam: () -> Unit,
    onGenerateAiQuestions: () -> Unit
) {
    val context = LocalContext.current
    var selectedTab by remember(lesson.id) { mutableIntStateOf(0) }
    var selectedPracticeCategory by remember(lesson.id) { mutableStateOf<BudgetCategory?>(null) }
    val selectedPracticeAnswers = remember(lesson.id) { mutableStateMapOf<String, Int>() }
    val practiceDescInputs = remember(lesson.id) { mutableStateMapOf<String, String>() }
    val lockedDescIds = remember(lesson.id) { mutableStateMapOf<String, Boolean>() }

    val tabs = listOf(
        "معانی آغازین",
        "متن و نکات ابیات",
        "دستور و آرایه",
        "نهاد و مفعول ابیات (${verseSyntaxItems.size.fa()})",
        "جزوه شب آزمون",
        "بانک تست و تشریحی (${lessonQuestions.size.fa()})"
    )

    val audioKey = "lesson_${lesson.id}"
    val isThisAudioPlaying = isAudioPlaying && activeAudioKey == audioKey
    val fullNarrationText = remember(lesson) {
        buildString {
            append("${lesson.numberLabel}، ${lesson.title}. ")
            lesson.segments.forEach {
                append("${it.heading}. ${it.content}. ")
            }
        }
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
                    .testTag("lesson_detail_back")
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "بازگشت")
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${lesson.numberLabel}: ${lesson.title}",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "${lesson.authorName} • ${lesson.bookPages}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(
                onClick = onToggleCompleted,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("toggle_lesson_complete")
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = if (isCompleted) "لغو تکمیل درس" else "تکمیل مطالعه درس",
                    tint = if (isCompleted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                )
            }
        }

        PrimaryScrollableTabRow(
            selectedTabIndex = selectedTab,
            edgePadding = 12.dp,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            tabs.forEachIndexed { idx, label ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = { Text(label) },
                    modifier = Modifier.testTag("lesson_tab_$idx")
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                LessonThematicArtwork(
                    motif = lesson.motif,
                    lessonNumberLabel = lesson.numberLabel,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(132.dp)
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilledTonalButton(
                        onClick = { onToggleTts(audioKey, fullNarrationText) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("lesson_tts_button")
                    ) {
                        if (ttsState is AiTaskState.Loading) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(
                                if (isThisAudioPlaying) Icons.Rounded.Stop else Icons.Rounded.GraphicEq,
                                contentDescription = null
                            )
                        }
                        Spacer(Modifier.width(6.dp))
                        Text(if (isThisAudioPlaying) "توقف صوت" else "شنیدن درس (TTS)")
                    }

                    Button(
                        onClick = { onAnalyzeDeep(fullNarrationText) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("lesson_deep_ai_button")
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("تحلیل عمیق AI")
                    }
                }
                if (ttsState is AiTaskState.Error) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = ttsState.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }

            if (deepAnalysisState !is AiTaskState.Idle) {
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
                                    text = "تحلیل ژرف‌نگرانه (Gemini High Thinking)",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                OutlinedButton(onClick = onClearAnalysis) {
                                    Text("بستن")
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            when (deepAnalysisState) {
                                is AiTaskState.Loading -> {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                                        Spacer(Modifier.width(8.dp))
                                        Text("در حال تحلیل قلمروهای سه‌گانه و دام‌های تستی...")
                                    }
                                }
                                is AiTaskState.Success -> {
                                    Text(
                                        text = deepAnalysisState.data,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                }
                                is AiTaskState.Error -> {
                                    Text(
                                        text = deepAnalysisState.message,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                                AiTaskState.Idle -> Unit
                            }
                        }
                    }
                }
            }

            // TAB 0: معانی لغات و عبارات ابتدای هر درس
            if (selectedTab == 0) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "معانی لغات و عبارات درس (پیش‌مطالعه قبل از متن)",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = "مرور این واژگان پیش از خواندن متن یا حل تست‌ها، تسلط امتحانی شما را تضمین می‌کند.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                            )
                        }
                    }
                }
                val grouped = lesson.vocabularyStart.groupBy { it.category }
                grouped.forEach { (category, words) ->
                    item {
                        Text(
                            text = category,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                    items(words) { item ->
                        ElevatedCard(
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = item.word,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    text = item.meaning,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            // TAB 1: ابتدا متن کامل و پیوستهٔ درس، سپس در بخش پایین‌تر نکات هر بیت و بند
            if (selectedTab == 1) {
                item {
                    ElevatedCard(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.elevatedCardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("lesson_full_text_card")
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "متن کامل ${lesson.numberLabel}: ${lesson.title}",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "متن کامل شعر یا نثر درس (نکات تفصیلی قلمروها در بخش پایین‌تر آمده است)",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(10.dp))
                            lesson.segments.forEachIndexed { idx, seg ->
                                if (idx > 0) {
                                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))
                                }
                                Text(
                                    text = seg.heading,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                Spacer(Modifier.height(6.dp))
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceContainerHighest,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    val bodyStyle = MaterialTheme.typography.bodyLarge
                                    Text(
                                        text = seg.content,
                                        style = if (seg.isPoetry && selectedFont == AppFontOption.VAZIRMATN) {
                                            bodyStyle.copy(fontFamily = ClassicalPoetryFamily)
                                        } else {
                                            bodyStyle
                                        },
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(14.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "بخش نکات هر بیت و بند (قلمرو زبانی، ادبی، فکری و کارگاه)",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .testTag("lesson_verse_notes_section")
                    )
                }

                items(lesson.segments) { seg ->
                    ElevatedCard(
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = seg.heading,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.height(8.dp))
                            QalamroBadgeRow("قلمرو زبانی:", seg.qalamroZabani)
                            HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
                            QalamroBadgeRow("قلمرو ادبی:", seg.qalamroAdabi)
                            HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
                            QalamroBadgeRow("قلمرو فکری و مفهوم:", seg.qalamroFekri)
                        }
                    }
                }
            }

            // TAB 2: دستور و آرایه مرتبط با این درس
            if (selectedTab == 2) {
                items(linkedGrammar) { topic ->
                    ElevatedCard(
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = topic.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = topic.category.titleFa,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(topic.explanation, style = MaterialTheme.typography.bodyMedium)
                            Spacer(Modifier.height(8.dp))
                            topic.keyRules.forEach { rule ->
                                Text("• $rule", style = MaterialTheme.typography.bodySmall)
                            }
                            Spacer(Modifier.height(8.dp))
                            Surface(
                                color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.6f),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "دام تستی: ${topic.examTrap}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                    }
                }
            }

            // TAB 3: تجزیه نحوی ابیات (نهاد، مفعول، مسند، متمم، فعل و منبع)
            if (selectedTab == 3) {
                if (verseSyntaxItems.isEmpty()) {
                    item {
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "برای این بخش نثری تحلیلی ارائه شده است؛ تمام ابیات کتاب را می‌توانید از بخش «نهاد و مفعول ابیات» در صفحه اصلی بررسی کنید.",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                } else {
                    items(verseSyntaxItems, key = { it.id }) { analysis ->
                        VerseSyntaxCard(analysis = analysis, onOpenLesson = null)
                    }
                }
            }

            // TAB 4: جزوه شب آزمون + چاپ PDF امن + اشتراک
            if (selectedTab == 4) {
                val sheet = lesson.nightExamSheet
                item {
                    val shareText = buildString {
                        appendLine("جزوه شب آزمون پارسی‌بان — ${lesson.numberLabel}: ${lesson.title}")
                        appendLine("منبع: ${lesson.sourceBook}")
                        appendLine("\nخلاصه مفهومی:\n${sheet.conceptualSummary}")
                        appendLine("\nنکات زبانی:")
                        sheet.keyZabaniPoints.forEach { appendLine("- $it") }
                        appendLine("\nنکات ادبی:")
                        sheet.keyAdabiPoints.forEach { appendLine("- $it") }
                        appendLine("\nدام‌های تستی:")
                        sheet.examTraps.forEach { appendLine("! $it") }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "خلاصه طلایی شب آزمون",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilledTonalButton(
                                onClick = { CramPrintHelper.printNightExamSheet(context, lesson) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("print_night_sheet")
                            ) {
                                Icon(Icons.Rounded.Print, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("چاپ / PDF جزوه")
                            }
                            OutlinedButton(
                                onClick = {
                                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, shareText)
                                    }
                                    context.startActivity(Intent.createChooser(sendIntent, "اشتراک‌گذاری جزوه شب آزمون"))
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("share_night_sheet")
                            ) {
                                Icon(Icons.Rounded.Share, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("اشتراک متنی")
                            }
                        }
                    }
                }
                item {
                    NightSheetSectionCard("خلاصه مفهومی درس", listOf(sheet.conceptualSummary))
                    Spacer(Modifier.height(10.dp))
                    NightSheetSectionCard("نکات کلیدی قلمرو زبانی", sheet.keyZabaniPoints)
                    Spacer(Modifier.height(10.dp))
                    NightSheetSectionCard("نکات کلیدی قلمرو ادبی", sheet.keyAdabiPoints)
                    Spacer(Modifier.height(10.dp))
                    NightSheetSectionCard("نکات کلیدی قلمرو فکری", sheet.keyFekriPoints)
                    Spacer(Modifier.height(10.dp))
                    NightSheetSectionCard("دام‌های پرتکرار امتحانی", sheet.examTraps, isTrap = true)
                }
            }

            // TAB 5: بانک تست تمرینی (گزینه‌ها پس از اولین انتخاب قفل می‌شوند)
            if (selectedTab == 5) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onStartLessonExam,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("start_lesson_quiz_button")
                        ) {
                            Icon(Icons.Rounded.Quiz, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("آزمون ۲۰ سوالی سریع")
                        }
                        FilledTonalButton(
                            onClick = onGenerateAiQuestions,
                            enabled = aiQuestionGenState !is AiTaskState.Loading,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("generate_ai_lesson_questions")
                        ) {
                            if (aiQuestionGenState is AiTaskState.Loading) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                            } else {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null)
                            }
                            Spacer(Modifier.width(6.dp))
                            Text("افزودن ۵ تست AI")
                        }
                    }
                    when (aiQuestionGenState) {
                        is AiTaskState.Success -> {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "${aiQuestionGenState.data.fa()} سوال المپیادی جدید به بانک تست اضافه شد.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        is AiTaskState.Error -> {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = aiQuestionGenState.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                        else -> Unit
                    }
                }

                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = selectedPracticeCategory == null,
                                onClick = { selectedPracticeCategory = null },
                                label = { Text("همه (${lessonQuestions.size.fa()})") }
                            )
                        }
                        items(BudgetCategory.entries) { cat ->
                            val count = lessonQuestions.count { it.budgetCategory == cat }
                            if (count > 0) {
                                FilterChip(
                                    selected = selectedPracticeCategory == cat,
                                    onClick = {
                                        selectedPracticeCategory = if (selectedPracticeCategory == cat) null else cat
                                    },
                                    label = { Text("${cat.titleFa} (${count.fa()})") }
                                )
                            }
                        }
                    }
                }

                val filteredPractice = if (selectedPracticeCategory == null) {
                    lessonQuestions
                } else {
                    lessonQuestions.filter { it.budgetCategory == selectedPracticeCategory }
                }.take(25)

                items(filteredPractice, key = { it.id }) { q ->
                    val chosenOption = selectedPracticeAnswers[q.id]
                    val isDescriptiveQ = q.isDescriptive || q.budgetCategory == BudgetCategory.DESCRIPTIVE
                    val locked = if (isDescriptiveQ) lockedDescIds[q.id] == true else chosenOption != null

                    ElevatedCard(
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("practice_q_${q.id}")
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "${q.budgetCategory.titleFa} • ${q.difficulty.titleFa}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.height(4.dp))
                            if (!q.givenHemistich.isNullOrBlank()) {
                                Surface(
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "مصرع داده‌شده: ${q.givenHemistich}",
                                        style = MaterialTheme.typography.titleSmall,
                                        modifier = Modifier.padding(8.dp)
                                    )
                                }
                                Spacer(Modifier.height(6.dp))
                            }
                            Text(q.stem, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                            Spacer(Modifier.height(8.dp))

                            if (isDescriptiveQ) {
                                val currentDesc = practiceDescInputs[q.id].orEmpty()
                                OutlinedTextField(
                                    value = currentDesc,
                                    onValueChange = { if (!locked) practiceDescInputs[q.id] = it.take(600) },
                                    enabled = !locked,
                                    minLines = 2,
                                    maxLines = 4,
                                    label = { Text("پاسخ تشریحی خود را بنویسید") },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("practice_q_${q.id}_desc_input")
                                )
                                if (!locked) {
                                    Spacer(Modifier.height(6.dp))
                                    FilledTonalButton(
                                        onClick = { lockedDescIds[q.id] = true },
                                        modifier = Modifier.testTag("practice_q_${q.id}_desc_submit")
                                    ) {
                                        Text("ثبت و مشاهدهٔ پاسخ نمونه")
                                    }
                                } else {
                                    val normAns = PersianTextNormalizer.normalize(currentDesc)
                                    val kws = q.gradingKeywords
                                        .map { PersianTextNormalizer.normalize(it) }
                                        .filter { it.isNotEmpty() }
                                    val hits = kws.count { it in normAns }
                                    val required = if (kws.size <= 2) 1 else 2
                                    val matched = normAns.length >= 3 && (if (kws.isEmpty()) true else hits >= required)
                                    Spacer(Modifier.height(6.dp))
                                    Surface(
                                        color = if (matched) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.secondaryContainer,
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            Text(
                                                text = if (matched) "آفرین! نکات کلیدی در پاسخ شما آمده است."
                                                else "پاسخ نمونهٔ کلید جزوه را با نوشتهٔ خود مقایسه کنید:",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                            if (q.modelAnswer.isNotBlank()) {
                                                Spacer(Modifier.height(4.dp))
                                                Text(
                                                    text = "پاسخ نمونهٔ تشریحی: ${q.modelAnswer}",
                                                    style = MaterialTheme.typography.bodySmall
                                                )
                                            }
                                            Spacer(Modifier.height(4.dp))
                                            Text(
                                                text = "توضیح: ${q.explanation}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                }
                            } else {
                                q.options.forEachIndexed { idx, opt ->
                                    val isPicked = chosenOption == idx
                                    val isAnswer = idx == q.correctIndex
                                    Surface(
                                        color = when {
                                            locked && isAnswer -> MaterialTheme.colorScheme.tertiaryContainer
                                            locked && isPicked && !isAnswer -> MaterialTheme.colorScheme.errorContainer
                                            else -> MaterialTheme.colorScheme.surfaceContainerHigh
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 3.dp)
                                            .testTag("practice_q_${q.id}_opt_$idx")
                                            .clickable(enabled = !locked) {
                                                if (selectedPracticeAnswers[q.id] == null) {
                                                    selectedPracticeAnswers[q.id] = idx
                                                }
                                            }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            RadioButton(
                                                selected = isPicked,
                                                enabled = !locked,
                                                onClick = if (locked) null else {
                                                    {
                                                        if (selectedPracticeAnswers[q.id] == null) {
                                                            selectedPracticeAnswers[q.id] = idx
                                                        }
                                                    }
                                                }
                                            )
                                            Text(
                                                text = "${(idx + 1).fa()}) $opt",
                                                style = MaterialTheme.typography.bodySmall,
                                                modifier = Modifier.weight(1f)
                                            )
                                            if (locked && isAnswer) {
                                                Icon(Icons.Rounded.CheckCircle, contentDescription = "پاسخ صحیح", tint = MaterialTheme.colorScheme.tertiary)
                                            } else if (locked && isPicked && !isAnswer) {
                                                Icon(Icons.Rounded.Close, contentDescription = "پاسخ نادرست", tint = MaterialTheme.colorScheme.error)
                                            }
                                        }
                                    }
                                }

                                if (locked) {
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = "پاسخ تشریحی (پاسخ قفل شد): ${q.explanation}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QalamroBadgeRow(label: String, text: String) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.secondary
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun NightSheetSectionCard(
    title: String,
    items: List<String>,
    isTrap: Boolean = false
) {
    ElevatedCard(
        colors = CardDefaults.elevatedCardColors(
            containerColor = if (isTrap) MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f)
            else MaterialTheme.colorScheme.surfaceContainerLow
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = if (isTrap) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(6.dp))
            items.forEach { line ->
                Text(
                    text = "• $line",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(vertical = 2.dp)
                )
            }
        }
    }
}
