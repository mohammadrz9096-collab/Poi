package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.BudgetCategory
import com.example.model.ExamAttemptRecord
import com.example.model.ExamConfig
import com.example.model.ExamMode
import com.example.model.ExamQuestion
import com.example.model.Lesson
import com.example.util.PersianTextNormalizer.fa
import com.example.util.PersianTextNormalizer.faScore
import com.example.viewmodel.AiTaskState
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExamScreen(
    lessons: List<Lesson>,
    config: ExamConfig,
    activeConfig: ExamConfig,
    activeQuestions: List<ExamQuestion>,
    userAnswers: Map<Int, Int>,
    descriptiveAnswers: Map<Int, String> = emptyMap(),
    examSubmitted: Boolean,
    remainingSeconds: Int,
    latestAttempt: ExamAttemptRecord?,
    examHistory: List<ExamAttemptRecord>,
    hemistichAiState: AiTaskState<ExamQuestion>,
    aiQuestionGenState: AiTaskState<Int>,
    onSelectMode: (ExamMode) -> Unit,
    onToggleLesson: (Int) -> Unit,
    onQuestionCountChange: (Int) -> Unit,
    onPointWeightChange: (Double) -> Unit,
    onToggleBudgetCategory: (BudgetCategory) -> Unit,
    onStartExam: () -> Unit,
    onSelectAnswer: (Int, Int) -> Unit,
    onSelectDescriptiveAnswer: (Int, String) -> Unit = { _, _ -> },
    onSubmitExam: () -> Unit,
    onExitExam: () -> Unit,
    onClearExamHistory: () -> Unit,
    onGenerateAiQuestionsForFirstSelected: (Lesson) -> Unit,
    onCompleteCustomHemistich: (String, String) -> Unit,
    aiGeneratedCount: Int = 0,
    onOpenNetworkSettings: (() -> Unit)? = null
) {
    if (activeQuestions.isNotEmpty()) {
        BackHandler { onExitExam() }
        ExamRunnerAndScorecard(
            questions = activeQuestions,
            userAnswers = userAnswers,
            descriptiveAnswers = descriptiveAnswers,
            submitted = examSubmitted,
            remainingSeconds = remainingSeconds,
            attempt = latestAttempt,
            pointPerQuestion = activeConfig.pointPerQuestion,
            onSelectAnswer = onSelectAnswer,
            onSelectDescriptiveAnswer = onSelectDescriptiveAnswer,
            onSubmit = onSubmitExam,
            onExit = onExitExam
        )
        return
    }

    var hemistichInput by remember { mutableStateOf("") }
    var selectedHemistichChoice by remember { mutableIntStateOf(-1) }
    var showClearHistoryDialog by remember { mutableStateOf(false) }

    val verifiedHistory = remember(examHistory) { examHistory.filter { !it.isTampered } }
    val hasTamperedHistory = remember(examHistory) { examHistory.any { it.isTampered } }

    if (showClearHistoryDialog) {
        AlertDialog(
            onDismissRequest = { showClearHistoryDialog = false },
            title = { Text("تأیید پاک کردن تاریخچه") },
            text = { Text("آیا مطمئن هستید که می‌خواهید تمام کارنامه‌های ثبت‌شده را برای همیشه حذف کنید؟") },
            confirmButton = {
                Button(
                    onClick = {
                        onClearExamHistory()
                        showClearHistoryDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.testTag("confirm_clear_history_button")
                ) {
                    Text("بله، پاک شود")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearHistoryDialog = false }) {
                    Text("انصراف")
                }
            }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "آزمون‌ساز هوشمند و شبیه‌ساز امتحانی",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "انتخاب نوبت امتحانی، بودجه‌بندی ۸ گانه (شامل سوالات تشریحی و تستی در قلمروها و دستور) و زمان‌بندی استاندارد.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // 1. Exam Mode Cards
        item {
            Text("۱. انتخاب نوع آزمون:", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ExamMode.entries.forEach { mode ->
                    FilterChip(
                        selected = config.mode == mode,
                        onClick = { onSelectMode(mode) },
                        label = { Text(mode.titleFa) },
                        modifier = Modifier.testTag("exam_mode_${mode.name}")
                    )
                }
            }
            Text(
                text = config.mode.subtitleFa,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        // 2. Multi-lesson Selector
        item {
            Text(
                text = "۲. انتخاب درس‌ها (${config.selectedLessonIds.size.fa()} درس انتخاب شده):",
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                lessons.forEach { l ->
                    FilterChip(
                        selected = l.id in config.selectedLessonIds,
                        onClick = { onToggleLesson(l.id) },
                        label = { Text("${l.numberLabel}: ${l.title}") },
                        modifier = Modifier.testTag("exam_lesson_chip_${l.id}")
                    )
                }
            }
        }

        // 3. Budget & Weight Controls
        item {
            ElevatedCard(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("۳. تنظیم تعداد سوال و بارم نمره‌دهی", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    Text("تعداد سوالات: ${config.questionCount.fa()} سوال (بارم کل: ${config.totalScore.faScore()} نمره)")
                    Slider(
                        value = config.questionCount.toFloat(),
                        onValueChange = { onQuestionCountChange(it.roundToInt()) },
                        valueRange = 5f..50f,
                        steps = 8,
                        modifier = Modifier.testTag("exam_question_count_slider")
                    )

                    Text("نمره هر سوال:", style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.height(4.dp))
                    val weights = listOf(0.25, 0.5, 1.0, 1.5, 2.0)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        weights.forEach { w ->
                            FilterChip(
                                selected = config.pointPerQuestion == w,
                                onClick = { onPointWeightChange(w) },
                                label = { Text("${w.faScore()} نمره") },
                                modifier = Modifier.testTag("exam_weight_$w")
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    Text("بودجه‌بندی قلمروها و انواع سوال:", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        BudgetCategory.entries.forEach { cat ->
                            FilterChip(
                                selected = cat in config.enabledCategories,
                                onClick = { onToggleBudgetCategory(cat) },
                                label = { Text("${cat.titleFa} (${cat.defaultSharePercent.fa()}٪)") },
                                modifier = Modifier.testTag("exam_budget_${cat.name}")
                            )
                        }
                    }
                }
            }
        }

        // Start Exam + Optional AI Bank Expansion
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onStartExam,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("start_configured_exam_button")
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("شروع آزمون (${config.questionCount.fa()} تست)")
                }
                val firstLesson = lessons.firstOrNull { it.id in config.selectedLessonIds } ?: lessons.first()
                OutlinedButton(
                    onClick = { onGenerateAiQuestionsForFirstSelected(firstLesson) },
                    enabled = aiQuestionGenState !is AiTaskState.Loading,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("exam_expand_ai_bank")
                ) {
                    if (aiQuestionGenState is AiTaskState.Loading) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null)
                    }
                    Spacer(Modifier.width(6.dp))
                    Text(
                        if (aiGeneratedCount > 0) "افزودن تست AI (${aiGeneratedCount.fa()})"
                        else "افزودن تست AI"
                    )
                }
            }
            if (aiQuestionGenState is AiTaskState.Success) {
                Text(
                    text = "${aiQuestionGenState.data.fa()} سوال المپیادی جدید توسط هوش مصنوعی به بانک آزمون اضافه شد.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            } else if (aiQuestionGenState is AiTaskState.Error) {
                Text(
                    text = aiQuestionGenState.message,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
                if (onOpenNetworkSettings != null) {
                    Spacer(Modifier.height(4.dp))
                    OutlinedButton(onClick = onOpenNetworkSettings) {
                        Text("تنظیم درگاه اینترنت ایران و کلیدها")
                    }
                }
            }
        }

        // 4. Hemistich Completion Studio
        item {
            ElevatedCard(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.elevatedCardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "تمرین تکمیل مصرع هوشمند (بده مصرع، بساز ۴ گزینه)",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "یک مصرع از کتاب یا شعر کلاسیک وارد کنید تا Gemini با ۴ گزینهٔ نزدیک و تستی آزمون بسازد.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = hemistichInput,
                        onValueChange = { if (it.length <= 120) hemistichInput = it },
                        placeholder = { Text("مثلاً: به نام کردگارِ هفت افلاک") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("hemistich_input")
                    )
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = {
                            selectedHemistichChoice = -1
                            onCompleteCustomHemistich(hemistichInput, "فارسی دهم")
                        },
                        enabled = hemistichInput.isNotBlank() && hemistichAiState !is AiTaskState.Loading,
                        modifier = Modifier.testTag("hemistich_generate_button")
                    ) {
                        if (hemistichAiState is AiTaskState.Loading) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                            Spacer(Modifier.width(6.dp))
                        }
                        Text("ساخت تست تکمیل مصرع")
                    }

                    when (hemistichAiState) {
                        is AiTaskState.Success -> {
                            val hq = hemistichAiState.data
                            Spacer(Modifier.height(10.dp))
                            Text("مصرع اول: «${hq.givenHemistich}»", fontWeight = FontWeight.Bold)
                            hq.options.forEachIndexed { idx, opt ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { selectedHemistichChoice = idx }
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = selectedHemistichChoice == idx,
                                        onClick = { selectedHemistichChoice = idx }
                                    )
                                    Text(opt, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                            if (selectedHemistichChoice != -1) {
                                val right = selectedHemistichChoice == hq.correctIndex
                                val correctText = hq.options.getOrNull(hq.correctIndex).orEmpty()
                                Text(
                                    text = if (right) "کاملاً درست! ${hq.explanation}" else "گزینه صحیح: «$correctText» — ${hq.explanation}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (right) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                                )
                            }
                        }
                        is AiTaskState.Error -> {
                            Text(
                                text = hemistichAiState.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                            if (onOpenNetworkSettings != null) {
                                Spacer(Modifier.height(4.dp))
                                OutlinedButton(onClick = onOpenNetworkSettings) {
                                    Text("تنظیم درگاه اینترنت ایران و کلیدها")
                                }
                            }
                        }
                        else -> Unit
                    }
                }
            }
        }

        // Verified Exam History & Clear History Action
        if (examHistory.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "کارنامه‌های معتبر (تعداد: ${verifiedHistory.size.fa()})",
                        style = MaterialTheme.typography.titleMedium
                    )
                    OutlinedButton(
                        onClick = { showClearHistoryDialog = true },
                        modifier = Modifier.testTag("clear_exam_history_button")
                    ) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("پاک کردن تاریخچه")
                    }
                }
            }

            if (hasTamperedHistory) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "برخی رکوردها به علت ناسازگاری امضای دیجیتال از محاسبه میانگین و آمار حذف شدند.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }

            if (verifiedHistory.isNotEmpty()) {
                val avgPercent = verifiedHistory
                    .map { if (it.maxScore <= 0.0) 0.0 else (it.earnedScore / it.maxScore) * 100.0 }
                    .average()
                item {
                    Text(
                        text = "میانگین نمرات معتبر شما: ${avgPercent.roundToInt().fa()}٪",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }

            itemsIndexed(verifiedHistory.take(8)) { _, rec ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(rec.modeTitle, style = MaterialTheme.typography.titleSmall)
                            Text(rec.lessonTitlesSummary, style = MaterialTheme.typography.bodySmall)
                        }
                        Text(
                            text = "${rec.earnedScore.faScore()} / ${rec.maxScore.faScore()}",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ExamRunnerAndScorecard(
    questions: List<ExamQuestion>,
    userAnswers: Map<Int, Int>,
    descriptiveAnswers: Map<Int, String>,
    submitted: Boolean,
    remainingSeconds: Int,
    attempt: ExamAttemptRecord?,
    pointPerQuestion: Double,
    onSelectAnswer: (Int, Int) -> Unit,
    onSelectDescriptiveAnswer: (Int, String) -> Unit,
    onSubmit: () -> Unit,
    onExit: () -> Unit
) {
    val isLowTime = !submitted && remainingSeconds <= 60
    val mins = remainingSeconds / 60
    val secs = remainingSeconds % 60
    val minsStr = com.example.util.PersianTextNormalizer.toPersianDigits(mins.toString().padStart(2, '0'))
    val secsStr = com.example.util.PersianTextNormalizer.toPersianDigits(secs.toString().padStart(2, '0'))
    val formattedTimer = "$minsStr:$secsStr"
    val answeredCount = remember(userAnswers, descriptiveAnswers) {
        (userAnswers.keys + descriptiveAnswers.filterValues { it.isNotBlank() }.keys).size
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (submitted) "کارنامه و پاسخنامه تشریحی" else "در حال برگزاری آزمون (${answeredCount.fa()} از ${questions.size.fa()})",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                OutlinedButton(
                    onClick = onExit,
                    modifier = Modifier.testTag("exit_active_exam")
                ) {
                    Text("خروج")
                }
            }
        }

        if (!submitted) {
            item {
                Surface(
                    color = if (isLowTime) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag(if (isLowTime) "exam_timer_warning" else "exam_timer_box")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (isLowTime) Icons.Rounded.WarningAmber else Icons.Rounded.Timer,
                                contentDescription = "زمان باقی‌مانده",
                                tint = if (isLowTime) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (isLowTime) "هشدار! کمتر از یک دقیقه زمان باقی مانده است" else "زمان باقی‌مانده آزمون:",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isLowTime) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            text = formattedTimer,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (isLowTime) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        if (submitted && attempt != null) {
            val percent = if (attempt.totalCount == 0) 0 else (attempt.correctCount * 100) / attempt.totalCount
            item {
                ElevatedCard(
                    colors = CardDefaults.elevatedCardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "نمره نهایی: ${attempt.earnedScore.faScore()} از ${attempt.maxScore.faScore()} (${percent.fa()}٪)",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "${attempt.correctCount.fa()} پاسخ صحیح از ${attempt.totalCount.fa()} سوال • هر سوال ${pointPerQuestion.faScore()} نمره",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                        Text("عملکرد به تفکیک بودجه‌بندی:", fontWeight = FontWeight.Bold)
                        attempt.perCategoryBreakdown.forEach { (cat, pair) ->
                            val ratio = if (pair.second == 0) 0f else pair.first.toFloat() / pair.second.toFloat()
                            Text("$cat: ${pair.first.fa()} از ${pair.second.fa()}", style = MaterialTheme.typography.bodySmall)
                            LinearProgressIndicator(
                                progress = { ratio },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text("عملکرد به تفکیک درس:", fontWeight = FontWeight.Bold)
                        attempt.perLessonBreakdown.forEach { (lesson, pair) ->
                            Text("• $lesson: ${pair.first.fa()} از ${pair.second.fa()}", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }

        itemsIndexed(questions) { qIdx, q ->
            val picked = userAnswers[qIdx]
            val descText = descriptiveAnswers[qIdx].orEmpty()
            val isDescriptiveQ = q.isDescriptive || q.budgetCategory == BudgetCategory.DESCRIPTIVE
            ElevatedCard(
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "سوال ${(qIdx + 1).fa()} • ${q.lessonTitle} • ${q.budgetCategory.titleFa}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Spacer(Modifier.height(6.dp))
                    if (!q.givenHemistich.isNullOrBlank()) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "مصرع داده‌شده: «${q.givenHemistich}»",
                                style = MaterialTheme.typography.titleSmall,
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                    }
                    Text(q.stem, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                    Spacer(Modifier.height(8.dp))
                    if (isDescriptiveQ) {
                        OutlinedTextField(
                            value = descText,
                            onValueChange = { onSelectDescriptiveAnswer(qIdx, it) },
                            enabled = !submitted,
                            minLines = 2,
                            maxLines = 5,
                            label = { Text("پاسخ تشریحی خود را بنویسید") },
                            placeholder = { Text("معنی دقیق، آرایه‌ها یا نقش دستوری را به فارسی بنویسید...") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("exam_q_${qIdx}_desc_input")
                        )
                        if (submitted) {
                            val normAns = com.example.util.PersianTextNormalizer.normalize(descText)
                            val kws = q.gradingKeywords
                                .map { com.example.util.PersianTextNormalizer.normalize(it) }
                                .filter { it.isNotEmpty() }
                            val hits = kws.count { it in normAns }
                            val required = if (kws.size <= 2) 1 else 2
                            val isAcceptable = normAns.length >= 3 && (if (kws.isEmpty()) true else hits >= required)
                            Spacer(Modifier.height(8.dp))
                            Surface(
                                color = if (isAcceptable) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.errorContainer,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        text = if (isAcceptable) "ارزیابی خودکار: پاسخ شما کلیدواژه‌های اصلی جزوه را پوشش داده است."
                                        else "ارزیابی خودکار: نیاز به تکمیل کلیدواژه‌های اصلی در پاسخ تشریحی.",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (isAcceptable) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onErrorContainer
                                    )
                                    if (q.modelAnswer.isNotBlank()) {
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = "پاسخ نمونهٔ تشریحی (کلید جزوه): ${q.modelAnswer}",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        q.options.forEachIndexed { optIdx, opt ->
                            val isSelected = picked == optIdx
                            val isCorrect = optIdx == q.correctIndex
                            Surface(
                                color = when {
                                    submitted && isCorrect -> MaterialTheme.colorScheme.tertiaryContainer
                                    submitted && isSelected && !isCorrect -> MaterialTheme.colorScheme.errorContainer
                                    isSelected -> MaterialTheme.colorScheme.primaryContainer
                                    else -> MaterialTheme.colorScheme.surfaceContainerHigh
                                },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp)
                                    .testTag("exam_q_${qIdx}_opt_$optIdx")
                                    .clickable(enabled = !submitted) { onSelectAnswer(qIdx, optIdx) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = isSelected,
                                        onClick = if (submitted) null else {
                                            { onSelectAnswer(qIdx, optIdx) }
                                        }
                                    )
                                    Text(
                                        text = "${(optIdx + 1).fa()}) $opt",
                                        style = MaterialTheme.typography.bodyMedium,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (submitted && isCorrect) {
                                        Icon(Icons.Rounded.CheckCircle, contentDescription = "پاسخ صحیح", tint = MaterialTheme.colorScheme.tertiary)
                                    } else if (submitted && isSelected && !isCorrect) {
                                        Icon(Icons.Rounded.Close, contentDescription = "پاسخ نادرست", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                    if (submitted) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "توضیح و نکته: ${q.explanation}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        if (!submitted) {
            item {
                Button(
                    onClick = onSubmit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("submit_exam_button")
                ) {
                    Text("ثبت نهایی آزمون و مشاهده کارنامه")
                }
            }
        }
    }
}
